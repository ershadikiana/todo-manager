package ir.aut.todo.exception;

/**
 * The id does not exist or belongs to another user.
 * Both cases share one message, so the existence of other users' data is not revealed.
 */
public class NotFoundException extends TodoException {

    public NotFoundException() {
        super("مورد یافت نشد");
    }
}
