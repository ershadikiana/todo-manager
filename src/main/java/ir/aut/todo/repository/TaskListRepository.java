package ir.aut.todo.repository;

import ir.aut.todo.exception.DataAccessException;
import ir.aut.todo.model.ListName;
import ir.aut.todo.model.TaskList;

import java.util.List;
import java.util.Optional;

/** Stores the lists of all users. It does not check access rights; that is the job of the services. */
public interface TaskListRepository {

    /**
     * Returns an id that was never returned before, even if the list with that id is deleted.
     *
     * @return a positive, unique and increasing id
     * @throws DataAccessException if the storage is not available
     */
    long nextId();

    /**
     * Stores the list. A stored list with the same id is replaced.
     *
     * @param list the list to store, not null
     * @throws DataAccessException if the list could not be stored; the stored data is then unchanged
     */
    void save(TaskList list);

    /**
     * Finds a list by its id, whoever the owner is.
     *
     * @return the list, or an empty Optional if the id does not exist; never null
     * @throws DataAccessException if the search itself failed, so it is unknown whether the list exists
     */
    Optional<TaskList> findById(long id);

    /**
     * Finds all lists of one user.
     *
     * @return the lists in ascending order of id, or an empty list if the user has none; never null
     * @throws DataAccessException if the search itself failed
     */
    List<TaskList> findByOwnerId(long ownerId);

    /**
     * Finds the list of one user that has exactly this name (case-sensitive).
     *
     * @return the list, or an empty Optional if this user has no list with this name; never null
     * @throws DataAccessException if the search itself failed
     */
    Optional<TaskList> findByOwnerIdAndName(long ownerId, ListName name);

    /**
     * Deletes the list. Does nothing if the id does not exist. Tasks are not touched,
     * so the caller must make sure that the list is empty.
     *
     * @throws DataAccessException if the list could not be deleted; the stored data is then unchanged
     */
    void deleteById(long id);
}
