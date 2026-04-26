package common.response;

import common.model.Product;
import java.io.Serializable;
import java.util.List;

public class Response implements Serializable {
    private static final long serialVersionUID = 1L;

    private final boolean success;
    private final String message;
    private final List<Product> products;
    private final Product product;

    public Response(boolean success, String message, List<Product> products, Product product) {
        this.success = success;
        this.message = message;
        this.products = products;
        this.product = product;
    }

    public static Response success(String message) {
        return new Response(true, message, null, null);
    }

    public static Response error(String message) {
        return new Response(false, message, null, null);
    }

    public static Response withProducts(List<Product> products) {
        return new Response(true, null, products, null);
    }

    public static Response withProduct(Product product) {
        return new Response(true, null, null, product);
    }

    public boolean isSuccess() { return success; }
    public String getMessage() { return message; }
    public List<Product> getProducts() { return products; }
    public Product getProduct() { return product; }
}