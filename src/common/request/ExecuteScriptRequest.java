package common.request;

public class ExecuteScriptRequest implements Request {
    private static final long serialVersionUID = 1L;

    private final String content;

    public ExecuteScriptRequest(String content) {
        this.content = content;
    }

    public String getContent() { return content; }

    @Override
    public CommandType getCommandType() {
        return CommandType.EXECUTE_SCRIPT;
    }
}