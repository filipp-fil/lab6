package client.command;

import client.console.ConsoleReader;
import common.request.RemoveByIdRequest;
import common.request.Request;

public class RemoveByIdClientCommand implements ClientCommand {

    @Override
    public Request build(ConsoleReader console, String args) {
        if (args == null || args.isEmpty()) {
            System.err.println("Укажите ID");
            return null;
        }
        try {
            return new RemoveByIdRequest(Long.parseLong(args));
        } catch (NumberFormatException e) {
            System.err.println("Неверный формат ID");
            return null;
        }
    }

    @Override
    public String getName() { return "remove_by_id"; }

    @Override
    public String getDescription() { return "удалить по ID"; }
}