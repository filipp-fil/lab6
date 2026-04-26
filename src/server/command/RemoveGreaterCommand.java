package server.command;

import common.command.Request;
import common.response.Response;
import common.model.Product;
import common.factory.ProductFactory;
import server.collection.CollectionManager;

public class RemoveGreaterCommand implements Command {
    private final CollectionManager collectionManager;

    public RemoveGreaterCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        try {
            Product threshold = ProductFactory.createProduct(
                    request.getProductString(),
                    request.getProduct()
            );

            int removed = collectionManager.removeGreater(threshold);
            return Response.success("Удалено элементов: " + removed);

        } catch (ProductFactory.ProductCreationException e) {
            return Response.error(e.getMessage());
        }
    }

    @Override
    public String getDescription() { return "удалить все элементы, больше заданного"; }

    @Override
    public String getName() { return "remove_greater"; }
}