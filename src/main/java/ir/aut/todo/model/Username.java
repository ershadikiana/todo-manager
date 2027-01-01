package ir.aut.todo.model;

import ir.aut.todo.exception.ValidationException;

/** Value object: a non-empty username without leading or trailing spaces. */
public record Username(String value) {

    public Username {
        value = value == null ? "" : value.strip();
        if (value.isEmpty()) {
            throw new ValidationException("نام کاربری الزامی است.");
        }
    }
}
