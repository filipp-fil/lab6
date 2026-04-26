package server.command;

import common.command.Request;
import common.response.Response;
import common.model.Product;
import server.collection.CollectionManager;

import java.util.List;

public class FilterByManufacturerCommand implements Command {
    private final CollectionManager collectionManager;

    public FilterByManufacturerCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        String name = request.getArgs()[0];
        List<Product> products = collectionManager.filterByManufacturer(name);

        if (products.isEmpty()) {
            return Response.success("Продукты не найдены");
        }
        return Response.withProducts(products);
    }

    @Override
    public String getDescription() { return "фильтр по производителю"; }

    @Override
    public String getName() { return "filter_by_manufacturer"; }
}