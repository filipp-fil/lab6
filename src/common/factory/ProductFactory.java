package common.factory;

import common.model.Product;
import common.parser.ProductParser;

public class ProductFactory {


    public static Product createProduct(String productString, Product product) throws ProductCreationException {
        if (productString != null && !productString.isEmpty()) {
            try {
                return ProductParser.parseFromString(productString);
            } catch (ProductParser.ParseException e) {
                throw new ProductCreationException("Ошибка парсинга: " + e.getMessage());
            }
        } else if (product != null) {
            return product;
        } else {
            throw new ProductCreationException("Не указан продукт");
        }
    }

    public static class ProductCreationException extends Exception {
        public ProductCreationException(String message) {
            super(message);
        }
    }
}