package client;

import client.command.*;
import client.console.ConsoleReader;
import common.command.Request;
import java.util.HashMap;
import java.util.Map;

public class ClientCommandRegistry {
    private final Map<String, ClientCommand> commands = new HashMap<>();

    public ClientCommandRegistry() {
        registerCommands();
    }

    private void registerCommands() {
        register(new SimpleClientCommand("help", "показать справку", Request::help));
        register(new SimpleClientCommand("info", "информация о коллекции", Request::info));
        register(new SimpleClientCommand("show", "показать все продукты", Request::show));
        register(new SimpleClientCommand("clear", "очистить коллекцию", Request::clear));
        register(new SimpleClientCommand("save", "сохранить коллекцию", Request::save));
        register(new SimpleClientCommand("print_descending", "вывести в обратном порядке", Request::printDescending));
        register(new SimpleClientCommand("print_unique_manufacture_cost", "уникальные стоимости", Request::printUniqueCost));

        register(new AddClientCommand());
        register(new UpdateClientCommand());
        register(new RemoveByIdClientCommand());
        register(new AddIfMaxClientCommand());
        register(new AddIfMinClientCommand());
        register(new RemoveGreaterClientCommand());
        register(new FilterByManufacturerClientCommand());
        register(new ExecuteScriptClientCommand());
    }

    private void register(ClientCommand command) {
        commands.put(command.getName(), command);
    }

    public ClientCommand get(String name) {
        return commands.get(name.toLowerCase());
    }

    public Request buildRequest(String cmd, String args, ConsoleReader console) {
        ClientCommand command = get(cmd);
        if (command != null) {
            return command.build(console, args);
        }
        return null;
    }
}