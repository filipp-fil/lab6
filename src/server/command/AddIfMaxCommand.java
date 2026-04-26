package server.command;

import common.command.Request;
import common.response.Response;
import common.model.Product;
import common.factory.ProductFactory;
import server.collection.CollectionManager;

public class AddIfMaxCommand implements Command {
    private final CollectionManager collectionManager;

    public AddIfMaxCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        try {
            Product product = ProductFactory.createProduct(
                    request.getProductString(),
                    request.getProduct()
            );

            product.setId(collectionManager.generateId());

            if (collectionManager.addIfMax(product)) {
                return Response.success("Добавлен (больше максимального)");
            }
            return Response.success("Не добавлен (не больше максимального)");

        } catch (ProductFactory.ProductCreationException e) {
            return Response.error(e.getMessage());
        }
    }

    @Override
    public String getDescription() { return "добавить, если больше максимального"; }

    @Override
    public String getName() { return "add_if_max"; }
}