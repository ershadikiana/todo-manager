package ir.aut.todo.service;

import ir.aut.todo.exception.AuthenticationException;
import ir.aut.todo.exception.NotFoundException;
import ir.aut.todo.exception.OperationRejectedException;
import ir.aut.todo.exception.ValidationException;
import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskStatus;
import org.junit.Before;
import org.junit.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class TaskServiceTest extends ServiceTestBase {

    private long listId;

    @Before
    public void logInAndCreateList() {
        session.start(sara);
        listId = listService.createList("shop").id();
    }

    @Test
    public void newTaskIsUndoneAndDuplicateTitlesAreAllowed() {
        Task first = taskService.addTask(listId, " bread ", Priority.LOW, null);
        Task second = taskService.addTask(listId, "bread", Priority.LOW, TODAY);
        assertEquals("bread", first.title().value());
        assertEquals(TaskStatus.UNDONE, first.status());
        assertEquals(first.id() + 1, second.id());
        assertEquals(2, taskService.getTasks(listId).size());
    }

    @Test
    public void rejectedTaskIsNotStored() {
        assertThrows(ValidationException.class,
                () -> taskService.addTask(listId, "bread", Priority.LOW, TODAY.minusDays(1)));
        assertThrows(ValidationException.class, () -> taskService.addTask(listId, "bread", null, null));
        assertThrows(ValidationException.class, () -> taskService.addTask(listId, " ", Priority.LOW, null));
        assertTrue(taskService.getTasks(listId).isEmpty());
    }

    @Test
    public void editWithOneWrongValueChangesNothing() {
        long id = taskService.addTask(listId, "bread", Priority.LOW, TODAY).id();
        assertThrows(ValidationException.class, () -> taskService.editTask(id,
                new TaskEdit("milk", Priority.HIGH, TODAY.minusDays(1), false)));
        Task task = taskService.getTask(id);
        assertEquals("bread", task.title().value());
        assertEquals(Priority.LOW, task.priority());
        assertEquals(TODAY, task.deadline().orElseThrow().date());
    }

    @Test
    public void deadlineCanBeRemovedAndAnOldOneCanStay() {
        long id = taskService.addTask(listId, "bread", Priority.LOW, TODAY).id();
        taskServiceOn(TODAY.plusDays(5)).editTask(id, new TaskEdit("milk", null, null, false));
        assertEquals(TODAY, taskService.getTask(id).deadline().orElseThrow().date());
        taskService.editTask(id, new TaskEdit(null, null, null, true));
        assertTrue(taskService.getTask(id).deadline().isEmpty());
    }

    @Test
    public void doneTaskIsNotEditableButCanBeDeleted() {
        long id = taskService.addTask(listId, "bread", Priority.LOW, null).id();
        taskService.changeStatus(id, TaskStatus.DONE);
        assertThrows(OperationRejectedException.class,
                () -> taskService.editTask(id, new TaskEdit("milk", null, null, false)));
        assertThrows(OperationRejectedException.class, () -> taskService.changeStatus(id, TaskStatus.DONE));
        taskService.deleteTask(id);
        assertThrows(NotFoundException.class, () -> taskService.getTask(id));
    }

    @Test
    public void overdueTasksAreSortedByDeadlineAndThenById() {
        long otherList = listService.createList("home").id();
        long a = add(listId, TODAY.plusDays(3));
        long b = add(otherList, TODAY.plusDays(1));
        long c = add(listId, TODAY.plusDays(1));
        add(listId, null);
        add(listId, TODAY.plusDays(4));
        taskService.changeStatus(add(listId, TODAY), TaskStatus.DONE);

        List<OverdueTask> overdue = taskServiceOn(TODAY.plusDays(4)).getOverdueTasks();

        assertEquals(List.of(b, c, a), overdue.stream().map(row -> row.task().id()).toList());
        assertEquals("home", overdue.get(0).listName());
    }

    @Test
    public void tasksOfAnotherUserLookLikeMissingTasks() {
        long id = add(listId, TODAY);
        session.start(reza);
        assertThrows(NotFoundException.class, () -> taskService.addTask(listId, "x", Priority.LOW, null));
        assertThrows(NotFoundException.class, () -> taskService.getTasks(listId));
        assertThrows(NotFoundException.class,
                () -> taskService.editTask(id, new TaskEdit("x", null, null, false)));
        assertThrows(NotFoundException.class, () -> taskService.changeStatus(id, TaskStatus.DONE));
        assertThrows(NotFoundException.class, () -> taskService.deleteTask(id));
        assertTrue(taskServiceOn(TODAY.plusDays(9)).getOverdueTasks().isEmpty());
        assertTrue(taskRepository.findById(id).orElseThrow().isUndone());
    }

    @Test
    public void everyOperationNeedsALogin() {
        long id = add(listId, TODAY);
        session.end();
        assertThrows(AuthenticationException.class,
                () -> taskService.addTask(listId, "x", Priority.LOW, null));
        assertThrows(AuthenticationException.class, () -> taskService.getTasks(listId));
        assertThrows(AuthenticationException.class,
                () -> taskService.editTask(id, new TaskEdit("x", null, null, false)));
        assertThrows(AuthenticationException.class, () -> taskService.changeStatus(id, TaskStatus.DONE));
        assertThrows(AuthenticationException.class, () -> taskService.deleteTask(id));
        assertThrows(AuthenticationException.class, () -> taskService.deleteTask(99));
        assertThrows(AuthenticationException.class, taskService::getOverdueTasks);
    }

    private long add(long list, LocalDate deadline) {
        return taskService.addTask(list, "task", Priority.LOW, deadline).id();
    }
}
