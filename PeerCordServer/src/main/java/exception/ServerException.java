package exception;

/**
 * For when shit goes wrong, and you don't want to tell the user about it
 */
public class ServerException extends Exception {
    public ServerException(String message) {
        super(message);
    }
    public ServerException(Throwable cause) {
        super(cause);
    }
    public ServerException(String message, Throwable cause) {
        super(message, cause);
    }
}
