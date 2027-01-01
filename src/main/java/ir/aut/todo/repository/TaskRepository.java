package ir.aut.todo.repository;

import ir.aut.todo.exception.DataAccessException;
import ir.aut.todo.model.Task;

import java.util.List;
import java.util.Optional;

/**
 * Stores the tasks of all lists. It does not check access rights; that is the job of the services.
 * Returned tasks are independent copies: a change is stored only after save is called.
 */
public interface TaskRepository {

    /**
     * Returns an id that was never returned before, even if the task with that id is deleted.
     *
     * @return a positive, unique and increasing id
     * @throws DataAccessException if the storage is not available
     */
    long nextId();

    /**
     * Stores the current values of the task. A stored task with the same id is replaced.
     *
     * @param task the task to store, not null
     * @throws DataAccessException if the task could not be stored; the stored data is then unchanged
     */
    void save(Task task);

    /**
     * Finds a task by its id, whoever the owner is.
     *
     * @return the task, or an empty Optional if the id does not exist; never null
     * @throws DataAccessException if the search itself failed, so it is unknown whether the task exists
     */
    Optional<Task> findById(long id);

    /**
     * Finds all tasks of one list, in any status.
     *
     * @return the tasks in ascending order of id, or an empty list if there is none; never null
     * @throws DataAccessException if the search itself failed
     */
    List<Task> findByListId(long listId);

    /**
     * Deletes the task. Does nothing if the id does not exist.
     *
     * @throws DataAccessException if the task could not be deleted; the stored data is then unchanged
     */
    void deleteById(long id);
}
