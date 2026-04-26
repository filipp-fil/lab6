package client.command;

import client.console.ConsoleReader;
import common.command.Request;

public class AddIfMaxClientCommand implements ClientCommand {

    @Override
    public Request build(ConsoleReader console, String args) {
        if (args != null && args.startsWith("{")) {
            return Request.addIfMaxFromString(args);
        } else {
            return Request.addIfMax(console.readProduct());
        }
    }

    @Override
    public String getName() { return "add_if_max"; }

    @Override
    public String getDescription() { return "добавить если больше максимального"; }
}