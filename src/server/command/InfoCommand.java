package server.command;

import common.command.Request;
import common.response.Response;
import server.collection.CollectionManager;

public class InfoCommand implements Command {
    private final CollectionManager collectionManager;

    public InfoCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        String info = String.format("Тип коллекции: LinkedHashSet\nКоличество элементов: %d",
                collectionManager.size());
        return Response.success(info);
    }

    @Override
    public String getDescription() { return "информация о коллекции"; }

    @Override
    public String getName() { return "info"; }
}