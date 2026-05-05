package server.command;

import common.request.Request;
import common.response.Response;
import server.collection.CollectionManager;
import server.storage.FileManager;

public class SaveCommand implements Command {
    private final FileManager fileManager;
    private final CollectionManager collectionManager;

    public SaveCommand(FileManager fileManager, CollectionManager collectionManager) {
        this.fileManager = fileManager;
        this.collectionManager = collectionManager;
    }

    @Override
    public Response execute(Request request) {
        fileManager.save(collectionManager.getCollection());
        return Response.success("Коллекция сохранена в файл");
    }

    @Override
    public String getDescription() { return "сохранить коллекцию в файл (только сервер)"; }

    @Override
    public String getName() { return "save"; }
}