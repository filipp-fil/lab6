package common.request;

public class PrintDescendingRequest implements Request {
    private static final long serialVersionUID = 1L;

    @Override
    public CommandType getCommandType() {
        return CommandType.PRINT_DESCENDING;
    }
}