package ir.aut.todo.service;

import ir.aut.todo.model.Priority;

import java.time.LocalDate;

/**
 * The requested changes of a task.
 * A null title, priority or deadline means "keep the current value".
 * Removing the deadline is asked for explicitly with removeDeadline.
 */
public record TaskEdit(String title, Priority priority, LocalDate deadline, boolean removeDeadline) {

    public boolean isEmpty() {
        return title == null && priority == null && deadline == null && !removeDeadline;
    }
}
