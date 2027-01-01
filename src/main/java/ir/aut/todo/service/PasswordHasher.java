package ir.aut.todo.service;

import ir.aut.todo.model.Password;
import ir.aut.todo.model.PasswordHash;

/** Turns passwords into hashes, so the services do not depend on one algorithm. */
public interface PasswordHasher {

    PasswordHash hash(Password password);

    boolean matches(String rawPassword, PasswordHash hash);
}
