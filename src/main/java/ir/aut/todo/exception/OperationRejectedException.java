package ir.aut.todo.exception;

/** The input is valid, but the current state of the data does not allow the operation. */
public class OperationRejectedException extends TodoException {

    public OperationRejectedException(String message) {
        super(message);
    }
}
