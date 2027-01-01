package ir.aut.todo.service;

/** One row of the "view lists" result: a list with its number of undone tasks. */
public record ListSummary(long id, String name, long undoneCount) {
}
