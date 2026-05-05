package server.command;

import common.request.*;
import common.response.Response;
import common.model.*;
import server.parser.ProductParser;

public class ExecuteScriptCommand implements Command {
    private final CommandRegistry registry;

    public ExecuteScriptCommand(CommandRegistry registry) {
        this.registry = registry;
    }

    @Override
    public Response execute(Request request) {
        if (!(request instanceof ExecuteScriptRequest req)) {
            return Response.error("Неверный тип запроса");
        }

        String scriptContent = req.getContent();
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
                    System.err.println("  Ошибка: не удалось разобрать команду");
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
            case "help":
                return new HelpRequest();
            case "info":
                return new InfoRequest();
            case "show":
                return new ShowRequest();
            case "add":
                if (args.startsWith("{")) {
                    return new AddRequest(args);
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
                        try {
                            Product product = ProductParser.parseFromString(updateParts[1]);
                            return new UpdateRequest(id, product);
                        } catch (ProductParser.ParseException e) {
                            System.err.println("  Ошибка парсинга: " + e.getMessage());
                        }
                    }
                } catch (NumberFormatException e) {
                    System.err.println("  Неверный ID для update");
                }
                return null;
            case "remove_by_id":
                try {
                    return new RemoveByIdRequest(Long.parseLong(args));
                } catch (NumberFormatException e) {
                    System.err.println("  Неверный ID для remove_by_id");
                    return null;
                }
            case "clear":
                return new ClearRequest();
            case "save":
                return new SaveRequest();
            case "add_if_max":
                if (args.startsWith("{")) {
                    return new AddIfMaxRequest(args);
                }
                return null;
            case "add_if_min":
                if (args.startsWith("{")) {
                    return new AddIfMinRequest(args);
                }
                return null;
            case "remove_greater":
                if (args.startsWith("{")) {
                    return new RemoveGreaterRequest(args);
                }
                return null;
            case "filter_by_manufacturer":
                if (args.isEmpty()) {
                    System.err.println("  Укажите имя производителя");
                    return null;
                }
                return new FilterByManufacturerRequest(args);
            case "print_descending":
                return new PrintDescendingRequest();
            case "print_unique_manufacture_cost":
                return new PrintUniqueCostRequest();
            case "exit":
                return new ExitRequest();
            default:
                System.err.println("  Неизвестная команда: " + cmd);
                return null;
        }
    }

    @Override
    public String getDescription() {
        return "выполнить скрипт из файла";
    }

    @Override
    public String getName() {
        return "execute_script";
    }
}