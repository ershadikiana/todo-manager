package ir.aut.todo.model;

import ir.aut.todo.exception.ValidationException;

/** Value object: a task title of 1 to 80 characters after trimming. */
public record TaskTitle(String value) {

    public static final int MAX_LENGTH = 80;

    public TaskTitle {
        value = value == null ? "" : value.strip();
        int length = value.codePointCount(0, value.length());
        if (length < 1 || length > MAX_LENGTH) {
            throw new ValidationException("عنوان کار باید بین ۱ تا ۸۰ نویسه باشد.");
        }
    }
}
