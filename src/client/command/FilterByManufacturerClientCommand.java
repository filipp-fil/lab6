package client.command;

import client.console.ConsoleReader;
import common.request.FilterByManufacturerRequest;
import common.request.Request;

public class FilterByManufacturerClientCommand implements ClientCommand {

    @Override
    public Request build(ConsoleReader console, String args) {
        if (args == null || args.isEmpty()) {
            System.err.println("Укажите имя производителя");
            return null;
        }
        return new FilterByManufacturerRequest(args);
    }

    @Override
    public String getName() { return "filter_by_manufacturer"; }

    @Override
    public String getDescription() { return "фильтр по производителю"; }
}