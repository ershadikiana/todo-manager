package ir.aut.todo.service;

import ir.aut.todo.exception.DataAccessException;
import ir.aut.todo.exception.NotFoundException;
import ir.aut.todo.model.Task;
import ir.aut.todo.repository.TaskRepository;
import ir.aut.todo.repository.memory.InMemoryTaskRepository;
import org.junit.Test;

import java.time.Clock;
import java.util.Optional;

import static org.junit.Assert.assertThrows;

/** A failed search and a search without a result must not look the same. */
public class DataAccessFailureTest extends ServiceTestBase {

    @Test
    public void failedSearchIsNotReportedAsNotFound() {
        session.start(sara);
        TaskRepository broken = new InMemoryTaskRepository() {
            @Override
            public Optional<Task> findById(long id) {
                throw new DataAccessException("Storage is not available", null);
            }
        };
        TaskService service = new TaskService(broken, listRepository, session, Clock.systemUTC());

        assertThrows(DataAccessException.class, () -> service.getTask(1));
        assertThrows(NotFoundException.class, () -> taskService.getTask(1));
    }
}
