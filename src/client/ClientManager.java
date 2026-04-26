package client;

import client.console.ConsoleReader;
import client.network.TcpClient;
import common.command.Request;
import common.response.Response;
import common.model.Product;

public class ClientManager {
    private final TcpClient client;
    private final ConsoleReader console;
    private boolean running;

    public ClientManager(String host, int port) {
        this.client = new TcpClient(host, port);
        this.console = new ConsoleReader();
        this.running = true;
    }

    public void start() {
        System.out.println("Клиент запущен. Подключение к " + client.getHost() + ":" + client.getPort());

        try {
            client.connect();
            System.out.println("Подключено к серверу");
            printHelp();

            while (running) {
                System.out.print("\n> ");
                String input = console.readLine();
                if (input == null) continue;
                input = input.trim();
                if (input.isEmpty()) continue;

                if (input.equalsIgnoreCase("exit")) {
                    running = false;
                    System.out.println("До свидания!");
                    break;
                }

                processCommand(input);
            }
        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
            e.printStackTrace();
        } finally {
            client.disconnect();
            console.close();
        }
    }

    private void processCommand(String input) {
        String[] parts = input.split(" ", 2);
        String cmd = parts[0].toLowerCase();
        String args = parts.length > 1 ? parts[1] : "";

        try {
            Request request = buildRequest(cmd, args);
            if (request == null) return;

            Response response = client.sendRequest(request);
            handleResponse(response);

        } catch (Exception e) {
            System.err.println("Ошибка при выполнении команды: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Request buildRequest(String cmd, String args) {
        switch (cmd) {
            case "help": return Request.help();
            case "info": return Request.info();
            case "show": return Request.show();

            case "add":
                if (args.startsWith("{")) {
                    return Request.addFromString(args);
                } else {
                    return Request.add(console.readProduct());
                }

            case "update":
                if (args.isEmpty()) {
                    System.err.println("Укажите ID продукта");
                    return null;
                }

                int firstSpace = args.indexOf(" ");
                long id;
                String productData;

                if (firstSpace > 0) {
                    try {
                        id = Long.parseLong(args.substring(0, firstSpace));
                        productData = args.substring(firstSpace + 1).trim();
                    } catch (NumberFormatException e) {
                        System.err.println("Неверный формат ID");
                        return null;
                    }
                } else {
                    try {
                        id = Long.parseLong(args);
                        System.out.println("Введите новые данные для продукта (ID " + id + " будет сохранён):");
                        Product product = console.readProduct();
                        return Request.update(id, product);
                    } catch (NumberFormatException e) {
                        System.err.println("Неверный формат ID");
                        return null;
                    }
                }

                if (productData.startsWith("{")) {
                    return Request.updateFromString(id, productData);
                } else {
                    System.out.println("Введите новые данные для продукта (ID " + id + " будет сохранён):");
                    Product product = console.readProduct();
                    return Request.update(id, product);
                }

            case "remove_by_id":
                if (args.isEmpty()) {
                    System.err.println("Укажите ID");
                    return null;
                }
                try {
                    return Request.removeById(Long.parseLong(args));
                } catch (NumberFormatException e) {
                    System.err.println("Неверный формат ID");
                    return null;
                }

            case "clear": return Request.clear();
            case "save": return Request.save();

            case "add_if_max":
                if (args.startsWith("{")) {
                    return Request.addIfMaxFromString(args);
                } else {
                    return Request.addIfMax(console.readProduct());
                }

            case "add_if_min":
                if (args.startsWith("{")) {
                    return Request.addIfMinFromString(args);
                } else {
                    return Request.addIfMin(console.readProduct());
                }

            case "remove_greater":
                if (args.startsWith("{")) {
                    return Request.removeGreaterFromString(args);
                } else {
                    return Request.removeGreater(console.readProduct());
                }

            case "filter_by_manufacturer":
                if (args.isEmpty()) {
                    System.err.println("Укажите имя производителя");
                    return null;
                }
                return Request.filterByManufacturer(args);

            case "print_descending": return Request.printDescending();
            case "print_unique_manufacture_cost": return Request.printUniqueCost();

            case "execute_script":
                if (args.isEmpty()) {
                    System.err.println("Укажите имя файла");
                    return null;
                }
                return Request.executeScript(readScriptFile(args));

            default:
                System.err.println("Неизвестная команда. Введите 'help'");
                return null;
        }
    }

    private String readScriptFile(String fileName) {
        StringBuilder content = new StringBuilder();
        try (java.util.Scanner fileScanner = new java.util.Scanner(new java.io.File(fileName))) {
            while (fileScanner.hasNextLine()) {
                content.append(fileScanner.nextLine()).append("\n");
            }
        } catch (java.io.FileNotFoundException e) {
            System.err.println("Файл не найден: " + fileName);
            return "";
        }
        return content.toString();
    }

    private void handleResponse(Response response) {
        if (!response.isSuccess()) {
            System.err.println("Ошибка: " + response.getMessage());
            return;
        }

        if (response.getMessage() != null) {
            System.out.println(response.getMessage());
        }

        if (response.getProducts() != null) {
            for (common.model.Product p : response.getProducts()) {
                System.out.println(p);
            }
        }

        if (response.getProduct() != null) {
            System.out.println(response.getProduct());
        }
    }

    private void printHelp() {
        System.out.println("\nДоступные команды:");
        System.out.println("  help                                    - показать справку");
        System.out.println("  info                                    - информация о коллекции");
        System.out.println("  show                                    - показать все продукты");
        System.out.println("  add                                     - добавить продукт (интерактивно)");
        System.out.println("  add {name='...', price=...}             - добавить продукт (строкой)");
        System.out.println("  update <id>                             - обновить продукт (интерактивно)");
        System.out.println("  update <id> {name='...', price=...}     - обновить продукт (строкой)");
        System.out.println("  remove_by_id <id>                       - удалить по ID");
        System.out.println("  clear                                   - очистить коллекцию");
        System.out.println("  save                                    - сохранить коллекцию");
        System.out.println("  add_if_max                              - добавить если больше максимального");
        System.out.println("  add_if_min                              - добавить если меньше минимального");
        System.out.println("  remove_greater                          - удалить все больше заданного");
        System.out.println("  filter_by_manufacturer <name>           - фильтр по производителю");
        System.out.println("  print_descending                        - вывести в обратном порядке");
        System.out.println("  print_unique_manufacture_cost           - уникальные стоимости");
        System.out.println("  execute_script <file>                   - выполнить скрипт");
        System.out.println("  exit                                    - выход");
    }
}