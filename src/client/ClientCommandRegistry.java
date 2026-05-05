package client;

import client.command.*;
import client.console.ConsoleReader;
import common.request.*;
import java.util.*;


public class ClientCommandRegistry {
    private final Map<String, ClientCommand> commands = new HashMap<>();

    public ClientCommandRegistry() {
        registerCommands();
    }

    private void registerCommands() {

        register(new SimpleClientCommand("help", "показать справку", HelpRequest::new));
        register(new SimpleClientCommand("info", "информация о коллекции", InfoRequest::new));
        register(new SimpleClientCommand("show", "показать все продукты", ShowRequest::new));
        register(new SimpleClientCommand("clear", "очистить коллекцию", ClearRequest::new));
        register(new SimpleClientCommand("save", "сохранить коллекцию", SaveRequest::new));
        register(new SimpleClientCommand("print_descending", "вывести в обратном порядке", PrintDescendingRequest::new));
        register(new SimpleClientCommand("print_unique_manufacture_cost", "уникальные стоимости", PrintUniqueCostRequest::new));
        register(new SimpleClientCommand("exit", "выход", ExitRequest::new));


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