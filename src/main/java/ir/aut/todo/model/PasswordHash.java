package ir.aut.todo.model;

import java.util.Objects;

/** Value object: a salted password hash. The raw password cannot be recovered from it. */
public record PasswordHash(String value) {

    public PasswordHash {
        Objects.requireNonNull(value, "value");
    }
}
