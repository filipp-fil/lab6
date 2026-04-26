package server.command;

import common.command.Request;
import common.response.Response;
import common.model.Product;
import common.factory.ProductFactory;
import server.collection.CollectionManager;

public class AddCommand implements Command {
    private final CollectionManager collectionManager;

    public AddCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        try {
            Product product = ProductFactory.createProduct(
                    request.getProductString(),
                    request.getProduct()
            );

            long newId = collectionManager.generateId();
            product.setId(newId);
            collectionManager.add(product);

            return Response.success("Продукт добавлен! ID: " + newId);

        } catch (ProductFactory.ProductCreationException e) {
            return Response.error(e.getMessage());
        }
    }

    @Override
    public String getDescription() { return "добавить новый продукт"; }

    @Override
    public String getName() { return "add"; }
}