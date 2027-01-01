package ir.aut.todo.service;

import ir.aut.todo.exception.AuthenticationException;
import ir.aut.todo.model.User;

/** Remembers the logged-in user of this run of the program. */
public class Session implements CurrentUser {

    private User user;

    public void start(User loggedInUser) {
        this.user = loggedInUser;
    }

    public void end() {
        this.user = null;
    }

    public boolean isActive() {
        return user != null;
    }

    @Override
    public User require() {
        if (user == null) {
            throw new AuthenticationException("ابتدا وارد حساب خود شوید.");
        }
        return user;
    }
}
