package client.command;

import client.console.ConsoleReader;
import common.command.Request;

public class AddClientCommand implements ClientCommand {

    @Override
    public Request build(ConsoleReader console, String args) {
        if (args != null && args.startsWith("{")) {
            return Request.addFromString(args);
        } else {
            return Request.add(console.readProduct());
        }
    }

    @Override
    public String getName() { return "add"; }

    @Override
    public String getDescription() { return "добавить продукт"; }
}