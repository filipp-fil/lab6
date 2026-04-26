package client.command;

import client.console.ConsoleReader;
import common.command.Request;

public interface ClientCommand {
    Request build(ConsoleReader console, String args);
    String getName();
    String getDescription();
}