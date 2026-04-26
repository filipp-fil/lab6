package client.command;

import client.console.ConsoleReader;
import common.command.Request;

public class AddIfMinClientCommand implements ClientCommand {

    @Override
    public Request build(ConsoleReader console, String args) {
        if (args != null && args.startsWith("{")) {
            return Request.addIfMinFromString(args);
        } else {
            return Request.addIfMin(console.readProduct());
        }
    }

    @Override
    public String getName() { return "add_if_min"; }

    @Override
    public String getDescription() { return "добавить если меньше минимального"; }
}