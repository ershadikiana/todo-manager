package ir.aut.todo.model;

/** Value object: the completion state of a task. */
public enum TaskStatus {
    UNDONE("انجام‌نشده"),
    DONE("انجام‌شده");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
