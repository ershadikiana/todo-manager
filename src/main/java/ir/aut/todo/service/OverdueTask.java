package ir.aut.todo.service;

import ir.aut.todo.model.Task;

/** One row of the "overdue tasks" result: a task with the name of its list. */
public record OverdueTask(Task task, String listName) {
}
