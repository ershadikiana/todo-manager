package ir.aut.todo.exception;

/** The login failed, or the operation needs a logged-in user. */
public class AuthenticationException extends TodoException {

    public AuthenticationException(String message) {
        super(message);
    }
}
