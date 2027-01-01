package ir.aut.todo.model;

import ir.aut.todo.exception.OperationRejectedException;
import ir.aut.todo.exception.ValidationException;
import org.junit.Test;

import java.time.LocalDate;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

public class ModelRulesTest {

    private static final LocalDate TODAY = LocalDate.of(2027, 1, 1);

    @Test
    public void namesAreTrimmedBeforeTheyAreChecked() {
        assertEquals("sara", new Username("  sara ").value());
        assertEquals("a".repeat(40), new ListName(" " + "a".repeat(40) + " ").value());
        assertEquals("a".repeat(80), new TaskTitle(" " + "a".repeat(80) + " ").value());
    }

    @Test
    public void emptyAndTooLongValuesAreRejected() {
        assertThrows(ValidationException.class, () -> new Username("   "));
        assertThrows(ValidationException.class, () -> new ListName("   "));
        assertThrows(ValidationException.class, () -> new ListName("a".repeat(41)));
        assertThrows(ValidationException.class, () -> new TaskTitle("   "));
        assertThrows(ValidationException.class, () -> new TaskTitle("a".repeat(81)));
    }

    @Test
    public void passwordNeedsEightCharacters() {
        assertThrows(ValidationException.class, () -> new Password("1234567"));
        assertEquals("12345678", new Password("12345678").value());
        assertFalse(new Password("12345678").toString().contains("12345678"));
    }

    @Test
    public void deadlineIsTodayOrLaterWhenRecorded() {
        assertEquals(TODAY, Deadline.recordedOn(TODAY, TODAY).date());
        assertThrows(ValidationException.class, () -> Deadline.recordedOn(TODAY, TODAY.minusDays(1)));
    }

    @Test
    public void onlyUndoneTasksWithPassedDeadlineAreOverdue() {
        Task task = newTask(new Deadline(TODAY));
        assertFalse(task.isOverdue(TODAY));
        assertTrue(task.isOverdue(TODAY.plusDays(1)));
        task.changeStatus(TaskStatus.DONE);
        assertFalse(task.isOverdue(TODAY.plusDays(1)));
        assertFalse(newTask(null).isOverdue(TODAY.plusYears(1)));
    }

    @Test
    public void statusChangesInBothDirectionsButNotToItself() {
        Task task = newTask(null);
        assertThrows(OperationRejectedException.class, () -> task.changeStatus(TaskStatus.UNDONE));
        task.changeStatus(TaskStatus.DONE);
        assertThrows(OperationRejectedException.class, () -> task.changeStatus(TaskStatus.DONE));
        task.changeStatus(TaskStatus.UNDONE);
        assertTrue(task.isUndone());
    }

    @Test
    public void doneTaskIsNotEditable() {
        Task task = newTask(null);
        task.changeStatus(TaskStatus.DONE);
        assertThrows(OperationRejectedException.class,
                () -> task.edit(new TaskTitle("new"), Priority.HIGH, null));
        assertEquals("title", task.title().value());
    }

    private static Task newTask(Deadline deadline) {
        return new Task(1, 1, new TaskTitle("title"), Priority.LOW, deadline);
    }
}
