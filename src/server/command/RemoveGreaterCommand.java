package server.command;

import common.command.Request;
import common.response.Response;
import common.model.Product;
import server.collection.CollectionManager;

public class RemoveGreaterCommand implements Command {
    private final CollectionManager collectionManager;

    public RemoveGreaterCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        Product product = request.getProduct();
        if (product == null && request.getProductString() != null) {
            return Response.error("Для remove_greater нужен продукт для сравнения");
        }

        int removed = collectionManager.removeGreater(product);
        return Response.success("Удалено элементов: " + removed);
    }

    @Override
    public String getDescription() { return "удалить все элементы, больше заданного"; }

    @Override
    public String getName() { return "remove_greater"; }
}