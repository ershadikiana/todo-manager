package ir.aut.todo.model;

import ir.aut.todo.exception.ValidationException;

/** Value object: a list name of 1 to 40 characters after trimming. */
public record ListName(String value) {

    public static final int MAX_LENGTH = 40;

    public ListName {
        value = value == null ? "" : value.strip();
        int length = value.codePointCount(0, value.length());
        if (length < 1 || length > MAX_LENGTH) {
            throw new ValidationException("نام فهرست باید بین ۱ تا ۴۰ نویسه باشد.");
        }
    }
}
