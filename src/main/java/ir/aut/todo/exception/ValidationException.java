package ir.aut.todo.exception;

/** An input value breaks a rule of the domain. */
public class ValidationException extends TodoException {

    public ValidationException(String message) {
        super(message);
    }
}
