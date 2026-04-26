package common.command;

import common.model.Product;
import java.io.Serializable;

public class Request implements Serializable {
    private static final long serialVersionUID = 1L;

    private final CommandType commandType;
    private final String[] args;
    private final Product product;
    private final Long id;
    private final String scriptContent;
    private final String productString;

    public Request(CommandType commandType, String[] args, Product product, Long id, String scriptContent, String productString) {
        this.commandType = commandType;
        this.args = args;
        this.product = product;
        this.id = id;
        this.scriptContent = scriptContent;
        this.productString = productString;
    }

    public static Request help() {
        return new Request(CommandType.HELP, null, null, null, null, null);
    }

    public static Request info() {
        return new Request(CommandType.INFO, null, null, null, null, null);
    }

    public static Request show() {
        return new Request(CommandType.SHOW, null, null, null, null, null);
    }

    public static Request add(Product product) {
        return new Request(CommandType.ADD, null, product, null, null, null);
    }

    public static Request addFromString(String productString) {
        return new Request(CommandType.ADD, null, null, null, null, productString);
    }

    public static Request update(long id, Product product) {
        return new Request(CommandType.UPDATE, null, product, id, null, null);
    }

    public static Request updateFromString(long id, String productString) {
        return new Request(CommandType.UPDATE, null, null, id, null, productString);
    }

    public static Request removeById(long id) {
        return new Request(CommandType.REMOVE_BY_ID, null, null, id, null, null);
    }

    public static Request clear() {
        return new Request(CommandType.CLEAR, null, null, null, null, null);
    }

    public static Request addIfMax(Product product) {
        return new Request(CommandType.ADD_IF_MAX, null, product, null, null, null);
    }

    public static Request addIfMaxFromString(String productString) {
        return new Request(CommandType.ADD_IF_MAX, null, null, null, null, productString);
    }

    public static Request addIfMin(Product product) {
        return new Request(CommandType.ADD_IF_MIN, null, product, null, null, null);
    }

    public static Request addIfMinFromString(String productString) {
        return new Request(CommandType.ADD_IF_MIN, null, null, null, null, productString);
    }

    public static Request removeGreater(Product product) {
        return new Request(CommandType.REMOVE_GREATER, null, product, null, null, null);
    }

    public static Request removeGreaterFromString(String productString) {
        return new Request(CommandType.REMOVE_GREATER, null, null, null, null, productString);
    }

    public static Request filterByManufacturer(String name) {
        return new Request(CommandType.FILTER_BY_MANUFACTURER, new String[]{name}, null, null, null, null);
    }

    public static Request printDescending() {
        return new Request(CommandType.PRINT_DESCENDING, null, null, null, null, null);
    }

    public static Request printUniqueCost() {
        return new Request(CommandType.PRINT_UNIQUE_COST, null, null, null, null, null);
    }

    public static Request executeScript(String content) {
        return new Request(CommandType.EXECUTE_SCRIPT, null, null, null, content, null);
    }

    public static Request save() {
        return new Request(CommandType.SAVE, null, null, null, null, null);
    }

    public static Request exit() {
        return new Request(CommandType.EXIT, null, null, null, null, null);
    }

    public CommandType getCommandType() { return commandType; }
    public String[] getArgs() { return args; }
    public Product getProduct() { return product; }
    public Long getId() { return id; }
    public String getScriptContent() { return scriptContent; }
    public String getProductString() { return productString; }
}