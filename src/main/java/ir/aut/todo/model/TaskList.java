package ir.aut.todo.model;

import java.util.Objects;

/** Entity: a named list that belongs to exactly one user. */
public class TaskList {

    private final long id;
    private final long ownerId;
    private final ListName name;

    public TaskList(long id, long ownerId, ListName name) {
        this.id = id;
        this.ownerId = ownerId;
        this.name = Objects.requireNonNull(name, "name");
    }

    public long id() {
        return id;
    }

    public long ownerId() {
        return ownerId;
    }

    public ListName name() {
        return name;
    }

    public boolean isOwnedBy(long userId) {
        return ownerId == userId;
    }
}
