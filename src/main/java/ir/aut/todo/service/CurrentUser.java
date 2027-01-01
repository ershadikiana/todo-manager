package ir.aut.todo.service;

import ir.aut.todo.model.User;

/** Tells a service who is logged in. Services that only need this cannot log anyone in or out. */
public interface CurrentUser {

    /**
     * Returns the logged-in user.
     *
     * @throws ir.aut.todo.exception.AuthenticationException if nobody is logged in
     */
    User require();
}
