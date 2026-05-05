package common.request;

public class ClearRequest implements Request {
    private static final long serialVersionUID = 1L;

    @Override
    public CommandType getCommandType() {
        return CommandType.CLEAR;
    }
}