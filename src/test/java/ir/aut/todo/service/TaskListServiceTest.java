package ir.aut.todo.service;

import ir.aut.todo.exception.AuthenticationException;
import ir.aut.todo.exception.NotFoundException;
import ir.aut.todo.exception.OperationRejectedException;
import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskStatus;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class TaskListServiceTest extends ServiceTestBase {

    @Before
    public void logIn() {
        session.start(sara);
    }

    @Test
    public void nameIsUniqueOnlyForEachUser() {
        listService.createList("shop");
        assertThrows(OperationRejectedException.class, () -> listService.createList(" shop "));
        session.start(reza);
        listService.createList("shop");
        assertEquals(1, listService.getLists().size());
    }

    @Test
    public void undoneCountFollowsTheStatus() {
        long listId = listService.createList("shop").id();
        assertEquals(List.of(new ListSummary(listId, "shop", 0)), listService.getLists());
        Task task = taskService.addTask(listId, "bread", Priority.LOW, null);
        assertEquals(1, listService.getLists().get(0).undoneCount());
        taskService.changeStatus(task.id(), TaskStatus.DONE);
        assertEquals(0, listService.getLists().get(0).undoneCount());
        taskService.changeStatus(task.id(), TaskStatus.UNDONE);
        assertEquals(1, listService.getLists().get(0).undoneCount());
    }

    @Test
    public void onlyAnEmptyListIsDeleted() {
        long listId = listService.createList("shop").id();
        Task task = taskService.addTask(listId, "bread", Priority.LOW, null);
        taskService.changeStatus(task.id(), TaskStatus.DONE);
        assertThrows(OperationRejectedException.class, () -> listService.deleteList(listId));
        assertEquals(1, listService.getLists().size());
        taskService.deleteTask(task.id());
        listService.deleteList(listId);
        assertTrue(listService.getLists().isEmpty());
    }

    @Test
    public void listOfAnotherUserLooksLikeAMissingList() {
        long listId = listService.createList("shop").id();
        session.start(reza);
        assertThrows(NotFoundException.class, () -> listService.deleteList(listId));
        assertThrows(NotFoundException.class, () -> listService.deleteList(99));
        assertTrue(listRepository.findById(listId).isPresent());
    }

    @Test
    public void everyOperationNeedsALogin() {
        long listId = listService.createList("shop").id();
        session.end();
        assertThrows(AuthenticationException.class, () -> listService.createList("other"));
        assertThrows(AuthenticationException.class, listService::getLists);
        assertThrows(AuthenticationException.class, () -> listService.deleteList(listId));
    }
}
