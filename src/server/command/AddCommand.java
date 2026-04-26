package server.command;

import common.command.Request;
import common.response.Response;
import common.model.*;
import server.collection.CollectionManager;

import java.time.LocalDate;

public class AddCommand implements Command {
    private final CollectionManager collectionManager;

    public AddCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        try {
            Product product;

            // Если строковое представление продукта
            if (request.getProductString() != null && !request.getProductString().isEmpty()) {
                product = parseProductFromString(request.getProductString());
                if (product == null) {
                    return Response.error("Ошибка парсинга продукта из строки. Используйте формат: {name='название', price=100, cost=50.0, uom=KILOGRAMS, manufacturer=OrgName, manufacturer_turnover=1000, manufacturer_type=COMMERCIAL, street='Street', location_x=10, location_y=20.5, location_z=30.7, location_name='City'}");
                }
            }
            // Иначе используем объект продукта
            else if (request.getProduct() != null) {
                product = request.getProduct();
            }
            else {
                return Response.error("Не указан продукт для добавления");
            }

            long newId = collectionManager.generateId();
            product.setId(newId);
            collectionManager.add(product);

            return Response.success("Продукт добавлен! ID: " + newId);

        } catch (Exception e) {
            return Response.error("Ошибка добавления: " + e.getMessage());
        }
    }

    /**
     * Формат: {name='Название', price=100, cost=50.0, uom=KILOGRAMS, manufacturer=OrgName, ...}
     */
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
            System.err.println("Ошибка парсинга: " + e.getMessage());
            return null;
        }
    }

    @Override
    public String getDescription() { return "добавить новый продукт (интерактивно или строкой)"; }

    @Override
    public String getName() { return "add"; }
}