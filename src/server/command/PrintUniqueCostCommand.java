package server.command;

import common.request.Request;
import common.response.Response;
import server.collection.CollectionManager;

import java.util.Set;

public class PrintUniqueCostCommand implements Command {
    private final CollectionManager collectionManager;

    public PrintUniqueCostCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        Set<Float> costs = collectionManager.getUniqueCosts();
        if (costs.isEmpty()) {
            return Response.success("Коллекция пуста");
        }

        StringBuilder sb = new StringBuilder();
        costs.stream().sorted().forEach(c -> sb.append(String.format("%.2f\n", c)));
        return Response.success(sb.toString());
    }

    @Override
    public String getDescription() { return "уникальные стоимости производства"; }

    @Override
    public String getName() { return "print_unique_manufacture_cost"; }
}