package server.command;

import common.command.Request;
import common.response.Response;

public interface Command {
    Response execute(Request request);
    String getDescription();
    String getName();
}