package client.command;

import client.console.ConsoleReader;
import common.command.Request;

public class RemoveGreaterClientCommand implements ClientCommand {

    @Override
    public Request build(ConsoleReader console, String args) {
        if (args != null && args.startsWith("{")) {
            return Request.removeGreaterFromString(args);
        } else {
            return Request.removeGreater(console.readProduct());
        }
    }

    @Override
    public String getName() { return "remove_greater"; }

    @Override
    public String getDescription() { return "удалить все больше заданного"; }
}