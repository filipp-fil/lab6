package server.command;

import common.request.Request;
import common.response.Response;
import common.model.Product;
import server.factory.ProductFactory;
import server.collection.CollectionManager;

public class AddIfMinCommand implements Command {
    private final CollectionManager collectionManager;

    public AddIfMinCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        try {
            Product product = ProductFactory.createProduct(request);

            product.setId(collectionManager.generateId());

            if (collectionManager.addIfMin(product)) {
                return Response.success("Добавлен (меньше минимального)");
            }
            return Response.success("Не добавлен (не меньше минимального)");

        } catch (ProductFactory.ProductCreationException e) {
            return Response.error(e.getMessage());
        }
    }

    @Override
    public String getDescription() { return "добавить, если меньше минимального"; }

    @Override
    public String getName() { return "add_if_min"; }
}