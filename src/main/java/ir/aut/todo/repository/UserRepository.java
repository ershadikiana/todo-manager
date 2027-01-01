package ir.aut.todo.repository;

import ir.aut.todo.exception.DataAccessException;
import ir.aut.todo.model.User;
import ir.aut.todo.model.Username;

import java.util.Optional;

/** Stores the registered users. */
public interface UserRepository {

    /**
     * Returns an id that was never returned before.
     *
     * @return a positive, unique and increasing id
     * @throws DataAccessException if the storage is not available
     */
    long nextId();

    /**
     * Stores the user. A stored user with the same id is replaced.
     *
     * @param user the user to store, not null
     * @throws DataAccessException if the user could not be stored; the stored data is then unchanged
     */
    void save(User user);

    /**
     * Finds the user with exactly this username (case-sensitive).
     *
     * @param username the username to look for, not null
     * @return the user, or an empty Optional if no user has this username; never null
     * @throws DataAccessException if the search itself failed, so it is unknown whether the user exists
     */
    Optional<User> findByUsername(Username username);
}
