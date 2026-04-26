package server.command;

import common.command.Request;
import common.response.Response;
import common.model.Product;
import server.collection.CollectionManager;

public class AddIfMinCommand implements Command {
    private final CollectionManager collectionManager;

    public AddIfMinCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        Product product = request.getProduct();
        if (product == null) {
            return Response.error("Не указан продукт для добавления");
        }

        product.setId(collectionManager.generateId());

        if (collectionManager.addIfMin(product)) {
            return Response.success("Добавлен (меньше минимального)");
        }
        return Response.success("Не добавлен (не меньше минимального)");
    }

    @Override
    public String getDescription() { return "добавить, если меньше минимального"; }

    @Override
    public String getName() { return "add_if_min"; }
}