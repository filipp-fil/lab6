package server;

import server.collection.CollectionManager;
import server.command.CommandRegistry;
import server.network.ServerChannel;
import server.storage.FileManager;

public class ServerApp {
    private static final int DEFAULT_PORT = 8080;

    public static void main(String[] args) {
        System.out.println("=== СЕРВЕР ЗАПУЩЕН ===");

        String fileName = System.getenv("PRODUCT_FILE");
        if (fileName == null || fileName.isEmpty()) {
            fileName = "products.csv";
        }

        System.out.println("Файл коллекции: " + fileName);

        FileManager fileManager = new FileManager(fileName);
        CollectionManager collectionManager = new CollectionManager(fileManager.load());
        System.out.println("Загружено продуктов: " + collectionManager.size());

        CommandRegistry commandRegistry = new CommandRegistry(collectionManager, fileManager);

        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        ServerChannel server = new ServerChannel(port, commandRegistry);

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nСохранение коллекции...");
            fileManager.save(collectionManager.getCollection());
        }));

        try {
            server.start();
        } catch (Exception e) {
            System.err.println("Ошибка сервера: " + e.getMessage());
            e.printStackTrace();
        }
    }
}