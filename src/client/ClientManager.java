package client;

import client.console.ConsoleReader;
import client.network.TcpClient;
import common.request.HelpRequest;
import common.request.Request;
import common.response.Response;

public class ClientManager {
    private final TcpClient client;
    private final ConsoleReader console;
    private final ClientCommandRegistry commandRegistry;
    private boolean running;
    private String cachedHelp;

    public ClientManager(String host, int port) {
        this.client = new TcpClient(host, port);
        this.console = new ConsoleReader();
        this.commandRegistry = new ClientCommandRegistry();
        this.running = true;
    }

    public void start() {
        System.out.println("Клиент запущен. Подключение к " + client.getHost() + ":" + client.getPort());

        try {
            client.connect();
            System.out.println("Подключено к серверу");
            loadHelpFromServer();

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
            if (cmd.equals("help")) {
                if (cachedHelp != null) {
                    System.out.println(cachedHelp);
                } else {
                    loadHelpFromServer();
                }
                return;
            }

            Request request = commandRegistry.buildRequest(cmd, args, console);
            if (request == null) {
                System.err.println("Неизвестная команда. Введите 'help'");
                return;
            }

            Response response = client.sendRequest(request);
            handleResponse(response);

        } catch (Exception e) {
            System.err.println("Ошибка при выполнении команды: " + e.getMessage());
            e.printStackTrace();
        }
    }


    private void loadHelpFromServer() {
        try {
            Response response = client.sendRequest(new HelpRequest());
            if (response.isSuccess() && response.getMessage() != null) {
                cachedHelp = response.getMessage();
                System.out.println(cachedHelp);
            }
        } catch (Exception e) {
            System.err.println("Не удалось получить справку: " + e.getMessage());
        }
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
            response.getProducts().forEach(System.out::println);
        }

        if (response.getProduct() != null) {
            System.out.println(response.getProduct());
        }
    }
}