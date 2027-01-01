package ir.aut.todo.repository;

import ir.aut.todo.model.ListName;
import ir.aut.todo.model.PasswordHash;
import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.model.TaskStatus;
import ir.aut.todo.model.TaskTitle;
import ir.aut.todo.model.User;
import ir.aut.todo.model.Username;
import ir.aut.todo.repository.memory.InMemoryTaskListRepository;
import ir.aut.todo.repository.memory.InMemoryTaskRepository;
import ir.aut.todo.repository.memory.InMemoryUserRepository;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/** Checks the contract of the repository interfaces on the in-memory implementations. */
public class InMemoryRepositoriesTest {

    private final UserRepository users = new InMemoryUserRepository();
    private final TaskListRepository lists = new InMemoryTaskListRepository();
    private final TaskRepository tasks = new InMemoryTaskRepository();

    @Test
    public void searchWithoutResultIsEmptyAndNotAnError() {
        assertTrue(users.findByUsername(new Username("sara")).isEmpty());
        assertTrue(lists.findById(1).isEmpty());
        assertTrue(lists.findByOwnerId(1).isEmpty());
        assertTrue(lists.findByOwnerIdAndName(1, new ListName("a")).isEmpty());
        assertTrue(tasks.findById(1).isEmpty());
        assertTrue(tasks.findByListId(1).isEmpty());
    }

    @Test
    public void userIsFoundByUsername() {
        users.save(new User(users.nextId(), new Username("sara"), new PasswordHash("x")));
        assertEquals(1, users.findByUsername(new Username(" sara ")).orElseThrow().id());
        assertTrue(users.findByUsername(new Username("Sara")).isEmpty());
    }

    @Test
    public void listsAreSeparatedByOwnerAndOrderedById() {
        lists.save(new TaskList(2, 1, new ListName("b")));
        lists.save(new TaskList(1, 1, new ListName("a")));
        lists.save(new TaskList(3, 2, new ListName("a")));
        assertEquals(List.of(1L, 2L), lists.findByOwnerId(1).stream().map(TaskList::id).toList());
        assertEquals(3, lists.findByOwnerIdAndName(2, new ListName("a")).orElseThrow().id());
    }

    @Test
    public void deletedIdsAreNotReusedAndUnknownIdsAreIgnored() {
        long first = tasks.nextId();
        tasks.save(newTask(first));
        tasks.deleteById(first);
        tasks.deleteById(99);
        lists.deleteById(99);
        assertTrue(tasks.findById(first).isEmpty());
        assertEquals(first + 1, tasks.nextId());
    }

    @Test
    public void taskChangesAreStoredOnlyBySave() {
        tasks.save(newTask(1));
        Task task = tasks.findById(1).orElseThrow();
        task.changeStatus(TaskStatus.DONE);
        assertTrue(tasks.findById(1).orElseThrow().isUndone());
        tasks.save(task);
        assertEquals(TaskStatus.DONE, tasks.findById(1).orElseThrow().status());
        assertEquals(1, tasks.findByListId(1).size());
    }

    private static Task newTask(long id) {
        return new Task(id, 1, new TaskTitle("title"), Priority.LOW, null);
    }
}
