package ir.aut.todo.exception;

/** Base type of every expected business error. Its message is shown to the user. */
public abstract class TodoException extends RuntimeException {

    protected TodoException(String message) {
        super(message);
    }
}
