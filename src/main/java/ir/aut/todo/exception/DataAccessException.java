package ir.aut.todo.exception;

/**
 * The stored data could not be read or written (for example, the connection is lost).
 * It never means "no result": an empty result is a normal return value of the repositories.
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
