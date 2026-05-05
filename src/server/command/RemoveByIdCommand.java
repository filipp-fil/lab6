package server.command;

import common.request.RemoveByIdRequest;
import common.request.Request;
import common.response.Response;
import server.collection.CollectionManager;

public class RemoveByIdCommand implements Command {
    private final CollectionManager collectionManager;

    public RemoveByIdCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        if (!(request instanceof RemoveByIdRequest req)) {
            return Response.error("Неверный тип запроса");
        }

        long id = req.getId();
        boolean removed = collectionManager.removeById(id);
        if (removed) {
            return Response.success("Продукт с ID " + id + " удалён");
        }
        return Response.error("Продукт с ID " + id + " не найден");
    }

    @Override
    public String getDescription() { return "удалить продукт по ID"; }

    @Override
    public String getName() { return "remove_by_id"; }
}