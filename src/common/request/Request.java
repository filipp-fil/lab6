package common.request;

import java.io.Serializable;

public interface Request extends Serializable {
    CommandType getCommandType();
}