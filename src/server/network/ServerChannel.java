package server.network;

import common.command.Request;
import common.response.Response;
import server.command.CommandRegistry;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class ServerChannel {
    private final int port;
    private final CommandRegistry commandRegistry;
    private ServerSocket serverSocket;
    private boolean running;

    public ServerChannel(int port, CommandRegistry commandRegistry) {
        this.port = port;
        this.commandRegistry = commandRegistry;
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        running = true;

        System.out.println("Сервер запущен на порту " + port);
        System.out.println("Ожидание подключений...");

        while (running) {
            Socket clientSocket = serverSocket.accept();
            System.out.println("Клиент подключился: " + clientSocket.getInetAddress());

            // Обрабатываем клиента в отдельном потоке
            new Thread(() -> handleClient(clientSocket)).start();
        }
    }

    private void handleClient(Socket clientSocket) {
        // Используем try-with-resources для автоматического закрытия потоков и сокета
        try (clientSocket;
             ObjectInputStream ois = new ObjectInputStream(clientSocket.getInputStream());
             ObjectOutputStream oos = new ObjectOutputStream(clientSocket.getOutputStream())) {

            // Увеличиваем буферы
            clientSocket.setReceiveBufferSize(65536);
            clientSocket.setSendBufferSize(65536);

            // Цикл обработки команд от одного клиента
            while (true) {
                try {
                    Request request = (Request) ois.readObject();
                    System.out.println("Получена команда: " + request.getCommandType());

                    Response response = commandRegistry.execute(request);

                    oos.writeObject(response);
                    oos.flush();
                    System.out.println("Ответ отправлен");

                    // Если клиент отправил exit, разрываем соединение
                    if (request.getCommandType() == common.command.CommandType.EXIT) {
                        System.out.println("Клиент запросил отключение");
                        break;
                    }

                } catch (EOFException e) {
                    System.out.println("Клиент отключился: " + clientSocket.getInetAddress());
                    break;
                } catch (Exception e) {
                    System.err.println("Ошибка обработки команды: " + e.getMessage());
                    break;
                }
            }

        } catch (IOException e) {
            System.err.println("Ошибка при работе с клиентом: " + e.getMessage());
        }
    }

    public void stop() {
        running = false;
        if (serverSocket != null && !serverSocket.isClosed()) {
            try {
                serverSocket.close();
            } catch (IOException e) {
                System.err.println("Ошибка при закрытии серверного сокета: " + e.getMessage());
            }
        }
    }
}