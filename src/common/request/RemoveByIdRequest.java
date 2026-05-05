package common.request;

public class RemoveByIdRequest implements Request {
    private static final long serialVersionUID = 1L;

    private final long id;

    public RemoveByIdRequest(long id) {
        this.id = id;
    }

    public long getId() { return id; }

    @Override
    public CommandType getCommandType() {
        return CommandType.REMOVE_BY_ID;
    }
}