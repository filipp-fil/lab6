package server.command;

import common.command.Request;
import common.response.Response;
import common.model.Product;
import server.collection.CollectionManager;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class ShowCommand implements Command {
    private final CollectionManager collectionManager;

    public ShowCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        // Сортируем по ID
        List<Product> products = collectionManager.getCollection().stream()
                .sorted(Comparator.comparingLong(Product::getId))
                .collect(Collectors.toList());

        if (products.isEmpty()) {
            return Response.success("Коллекция пуста");
        }
        return Response.withProducts(products);
    }

    @Override
    public String getDescription() { return "показать все продукты"; }

    @Override
    public String getName() { return "show"; }
}