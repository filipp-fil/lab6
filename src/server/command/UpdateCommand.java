package server.command;

import common.request.Request;
import common.request.UpdateRequest;
import common.response.Response;
import common.model.Product;
import server.factory.ProductFactory;
import server.collection.CollectionManager;

import java.util.Optional;

public class UpdateCommand implements Command {
    private final CollectionManager collectionManager;

    public UpdateCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        if (!(request instanceof UpdateRequest req)) {
            return Response.error("Неверный тип запроса для update");
        }

        long id = req.getId();

        Optional<Product> oldProductOpt = collectionManager.findById(id);

        if (oldProductOpt.isEmpty()) {
            return Response.error("Продукт с ID " + id + " не найден");
        }

        try {
            Product newProductData = ProductFactory.createProduct(request);

            Product oldProduct = oldProductOpt.get();


            oldProduct.setName(newProductData.getName());
            oldProduct.setCoordinates(newProductData.getCoordinates());
            oldProduct.setPrice(newProductData.getPrice());
            oldProduct.setManufactureCost(newProductData.getManufactureCost());
            oldProduct.setUnitOfMeasure(newProductData.getUnitOfMeasure());
            oldProduct.setManufacturer(newProductData.getManufacturer());

            return Response.success("Продукт с ID " + id + " обновлён");

        } catch (ProductFactory.ProductCreationException e) {
            return Response.error(e.getMessage());
        }
    }

    @Override
    public String getDescription() { return "обновить продукт по ID"; }

    @Override
    public String getName() { return "update"; }
}