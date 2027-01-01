package ir.aut.todo.model;

import ir.aut.todo.exception.ValidationException;

/** Value object: an acceptable raw password. It is only used at registration and is never stored. */
public record Password(String value) {

    public static final int MIN_LENGTH = 8;

    public Password {
        if (value == null || value.isBlank()) {
            throw new ValidationException("رمز عبور الزامی است.");
        }
        if (value.codePointCount(0, value.length()) < MIN_LENGTH) {
            throw new ValidationException("رمز عبور باید دست‌کم ۸ نویسه داشته باشد.");
        }
    }

    /** Hides the raw value, so it cannot leak through logs. */
    @Override
    public String toString() {
        return "Password[****]";
    }
}
