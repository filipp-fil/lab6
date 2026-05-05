package server.command;

import common.request.Request;
import common.response.Response;
import server.collection.CollectionManager;

public class ClearCommand implements Command {
    private final CollectionManager collectionManager;

    public ClearCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        collectionManager.clear();
        return Response.success("Коллекция очищена");
    }

    @Override
    public String getDescription() { return "очистить коллекцию"; }

    @Override
    public String getName() { return "clear"; }
}