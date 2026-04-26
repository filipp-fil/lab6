package client.command;

import client.console.ConsoleReader;
import common.command.Request;

public class FilterByManufacturerClientCommand implements ClientCommand {

    @Override
    public Request build(ConsoleReader console, String args) {
        if (args == null || args.isEmpty()) {
            System.err.println("Укажите имя производителя");
            return null;
        }
        return Request.filterByManufacturer(args);
    }

    @Override
    public String getName() { return "filter_by_manufacturer"; }

    @Override
    public String getDescription() { return "фильтр по производителю"; }
}