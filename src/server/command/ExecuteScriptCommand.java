package server.command;

import common.command.Request;
import common.response.Response;
import common.model.*;
import server.collection.CollectionManager;

import java.time.LocalDate;

public class ExecuteScriptCommand implements Command {
    private final CollectionManager collectionManager;
    private final CommandRegistry registry;

    public ExecuteScriptCommand(CollectionManager collectionManager, CommandRegistry registry) {
        this.collectionManager = collectionManager;
        this.registry = registry;
    }

    @Override
    public Response execute(Request request) {
        String scriptContent = request.getScriptContent();
        if (scriptContent == null || scriptContent.isEmpty()) {
            return Response.error("Содержимое скрипта пусто");
        }

        String[] lines = scriptContent.split("\n");
        int executed = 0;
        int errors = 0;

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty() || line.startsWith("#")) continue;

            System.out.println("[script:" + (i + 1) + "] > " + line);

            try {
                Request scriptRequest = parseScriptLine(line);
                if (scriptRequest != null) {
                    Response resp = registry.execute(scriptRequest);
                    if (!resp.isSuccess()) {
                        System.err.println("  Ошибка: " + resp.getMessage());
                        errors++;
                    } else if (resp.getMessage() != null) {
                        System.out.println("  " + resp.getMessage());
                    }
                    executed++;
                } else {
                    System.err.println("  Ошибка: не удалось распарсить команду");
                    errors++;
                }
            } catch (Exception e) {
                System.err.println("  Ошибка выполнения: " + e.getMessage());
                errors++;
            }
        }

        return Response.success(String.format("Скрипт выполнен. Команд: %d, Ошибок: %d", executed, errors));
    }

    private Request parseScriptLine(String line) {
        String[] parts = line.split(" ", 2);
        String cmd = parts[0].toLowerCase();
        String args = parts.length > 1 ? parts[1] : "";

        switch (cmd) {
            case "help": return Request.help();
            case "info": return Request.info();
            case "show": return Request.show();
            case "add":
                if (args.startsWith("{")) {
                    return Request.addFromString(args);
                }
                System.err.println("  В скрипте add поддерживается только строковый формат: add {name='...', ...}");
                return null;
            case "update":
                String[] updateParts = args.split(" ", 2);
                if (updateParts.length < 2) {
                    System.err.println("  Неверный формат update. Используйте: update <id> {name='...', ...}");
                    return null;
                }
                try {
                    long id = Long.parseLong(updateParts[0]);
                    if (updateParts[1].startsWith("{")) {
                        Product product = parseProductFromString(updateParts[1]);
                        if (product != null) {
                            return Request.update(id, product);
                        }
                    }
                } catch (NumberFormatException e) {
                    System.err.println("  Неверный ID для update");
                }
                return null;
            case "remove_by_id":
                try {
                    return Request.removeById(Long.parseLong(args));
                } catch (NumberFormatException e) {
                    System.err.println("  Неверный ID для remove_by_id");
                    return null;
                }
            case "clear": return Request.clear();
            case "save": return Request.save();
            case "add_if_max":
                if (args.startsWith("{")) {
                    Product product = parseProductFromString(args);
                    if (product != null) {
                        return Request.addIfMax(product);
                    }
                }
                return null;
            case "add_if_min":
                if (args.startsWith("{")) {
                    Product product = parseProductFromString(args);
                    if (product != null) {
                        return Request.addIfMin(product);
                    }
                }
                return null;
            case "remove_greater":
                if (args.startsWith("{")) {
                    Product product = parseProductFromString(args);
                    if (product != null) {
                        return Request.removeGreater(product);
                    }
                }
                return null;
            case "filter_by_manufacturer":
                if (args.isEmpty()) {
                    System.err.println("  Укажите имя производителя");
                    return null;
                }
                return Request.filterByManufacturer(args);
            case "print_descending": return Request.printDescending();
            case "print_unique_manufacture_cost": return Request.printUniqueCost();
            case "exit": return Request.exit();
            default:
                System.err.println("  Неизвестная команда: " + cmd);
                return null;
        }
    }

    private Product parseProductFromString(String input) {
        try {
            String content = input.trim();
            if (content.startsWith("{") && content.endsWith("}")) {
                content = content.substring(1, content.length() - 1);
            }

            String name = null;
            Integer price = null;
            Float cost = null;
            UnitOfMeasure uom = null;
            String manufacturerName = null;
            Float manufacturerTurnover = null;
            OrganizationType manufacturerType = null;
            String street = null;
            Long locationX = null;
            Double locationY = null;
            Double locationZ = null;
            String locationName = null;

            String[] pairs = content.split(",(?=(?:[^']*'[^']*')*[^']*$)");
            for (String pair : pairs) {
                String[] kv = pair.split("=", 2);
                if (kv.length < 2) continue;
                String key = kv[0].trim().toLowerCase();
                String value = kv[1].trim();

                if (value.startsWith("'") && value.endsWith("'")) {
                    value = value.substring(1, value.length() - 1);
                }

                switch (key) {
                    case "name": name = value; break;
                    case "price": price = Integer.parseInt(value); break;
                    case "cost": cost = Float.parseFloat(value); break;
                    case "uom":
                        if (!value.isEmpty() && !"null".equals(value)) {
                            uom = UnitOfMeasure.valueOf(value.toUpperCase());
                        }
                        break;
                    case "manufacturer": manufacturerName = value; break;
                    case "manufacturer_turnover": manufacturerTurnover = Float.parseFloat(value); break;
                    case "manufacturer_type": manufacturerType = OrganizationType.valueOf(value.toUpperCase()); break;
                    case "street": street = value; break;
                    case "location_x": locationX = Long.parseLong(value); break;
                    case "location_y": locationY = Double.parseDouble(value); break;
                    case "location_z": locationZ = Double.parseDouble(value); break;
                    case "location_name": locationName = value; break;
                }
            }

            if (name == null || price == null || cost == null || manufacturerName == null) {
                System.err.println("  Обязательные поля: name, price, cost, manufacturer");
                return null;
            }

            Coordinates coordinates = new Coordinates(0.0f, 0.0);

            if (manufacturerTurnover == null) manufacturerTurnover = 1.0f;
            if (manufacturerType == null) manufacturerType = OrganizationType.COMMERCIAL;
            if (street == null) street = "Default Street";
            if (locationX == null) locationX = 0L;
            if (locationY == null) locationY = 0.0;
            if (locationZ == null) locationZ = 0.0;
            if (locationName == null) locationName = "Default City";

            Location location = new Location(locationX, locationY, locationZ, locationName);
            Address address = new Address(street, location);
            Organization manufacturer = new Organization(0, manufacturerName, manufacturerTurnover, manufacturerType, address);

            return new Product(0, name, coordinates, LocalDate.now(), price, cost, uom, manufacturer);

        } catch (Exception e) {
            System.err.println("  Ошибка парсинга продукта: " + e.getMessage());
            return null;
        }
    }

    @Override
    public String getDescription() { return "выполнить скрипт из файла (с защитой от рекурсии)"; }

    @Override
    public String getName() { return "execute_script"; }
}