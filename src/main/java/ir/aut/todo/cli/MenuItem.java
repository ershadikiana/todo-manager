package ir.aut.todo.cli;

/** One option of a menu and the action that runs when it is chosen. */
public record MenuItem(String label, Runnable action) {
}
