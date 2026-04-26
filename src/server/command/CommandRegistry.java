package server.command;

import common.command.Request;
import common.command.CommandType;
import common.response.Response;
import server.collection.CollectionManager;
import server.storage.FileManager;

import java.util.HashMap;
import java.util.Map;

public class CommandRegistry {
    private final Map<CommandType, Command> commands = new HashMap<>();
    private final CollectionManager collectionManager;
    private final FileManager fileManager;

    public CommandRegistry(CollectionManager collectionManager, FileManager fileManager) {
        this.collectionManager = collectionManager;
        this.fileManager = fileManager;
        registerCommands();
    }

    private void registerCommands() {
        commands.put(CommandType.HELP, new HelpCommand(this));
        commands.put(CommandType.INFO, new InfoCommand(collectionManager));
        commands.put(CommandType.SHOW, new ShowCommand(collectionManager));
        commands.put(CommandType.ADD, new AddCommand(collectionManager));
        commands.put(CommandType.UPDATE, new UpdateCommand(collectionManager));
        commands.put(CommandType.REMOVE_BY_ID, new RemoveByIdCommand(collectionManager));
        commands.put(CommandType.CLEAR, new ClearCommand(collectionManager));
        commands.put(CommandType.ADD_IF_MAX, new AddIfMaxCommand(collectionManager));
        commands.put(CommandType.ADD_IF_MIN, new AddIfMinCommand(collectionManager));
        commands.put(CommandType.REMOVE_GREATER, new RemoveGreaterCommand(collectionManager));
        commands.put(CommandType.FILTER_BY_MANUFACTURER, new FilterByManufacturerCommand(collectionManager));
        commands.put(CommandType.PRINT_DESCENDING, new PrintDescendingCommand(collectionManager));
        commands.put(CommandType.PRINT_UNIQUE_COST, new PrintUniqueCostCommand(collectionManager));
        commands.put(CommandType.EXECUTE_SCRIPT, new ExecuteScriptCommand(collectionManager, this));
        commands.put(CommandType.SAVE, new SaveCommand(fileManager, collectionManager));
        // EXIT не регистрируем, он обрабатывается на клиенте
    }

    public Response execute(Request request) {
        Command command = commands.get(request.getCommandType());
        if (command != null) {
            try {
                return command.execute(request);
            } catch (Exception e) {
                return Response.error("Ошибка выполнения команды: " + e.getMessage());
            }
        }
        return Response.error("Неизвестная команда: " + request.getCommandType());
    }

    public CollectionManager getCollectionManager() { return collectionManager; }
}