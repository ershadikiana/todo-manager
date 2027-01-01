package ir.aut.todo.model;

import ir.aut.todo.exception.OperationRejectedException;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/** Entity: a task that belongs to exactly one list. It protects its own state rules. */
public class Task {

    private final long id;
    private final long listId;
    private TaskTitle title;
    private Priority priority;
    private Deadline deadline;
    private TaskStatus status;

    /** Creates a new, undone task. A null deadline means "no deadline". */
    public Task(long id, long listId, TaskTitle title, Priority priority, Deadline deadline) {
        this.id = id;
        this.listId = listId;
        this.title = Objects.requireNonNull(title, "title");
        this.priority = Objects.requireNonNull(priority, "priority");
        this.deadline = deadline;
        this.status = TaskStatus.UNDONE;
    }

    /** Returns an independent task with the same values, so a repository can protect its stored state. */
    public Task copy() {
        Task copy = new Task(id, listId, title, priority, deadline);
        copy.status = status;
        return copy;
    }

    /** Replaces the editable values together. A null deadline removes the deadline. */
    public void edit(TaskTitle newTitle, Priority newPriority, Deadline newDeadline) {
        ensureEditable();
        Objects.requireNonNull(newTitle, "newTitle");
        Objects.requireNonNull(newPriority, "newPriority");
        this.title = newTitle;
        this.priority = newPriority;
        this.deadline = newDeadline;
    }

    public void ensureEditable() {
        if (status == TaskStatus.DONE) {
            throw new OperationRejectedException("کار انجام‌شده قابل ویرایش نیست.");
        }
    }

    public void changeStatus(TaskStatus newStatus) {
        Objects.requireNonNull(newStatus, "newStatus");
        if (newStatus == status) {
            throw new OperationRejectedException("وضعیت کار از قبل «" + status.label() + "» است.");
        }
        this.status = newStatus;
    }

    public boolean isUndone() {
        return status == TaskStatus.UNDONE;
    }

    public boolean isOverdue(LocalDate today) {
        return isUndone() && deadline != null && deadline.hasPassed(today);
    }

    public long id() {
        return id;
    }

    public long listId() {
        return listId;
    }

    public TaskTitle title() {
        return title;
    }

    public Priority priority() {
        return priority;
    }

    public Optional<Deadline> deadline() {
        return Optional.ofNullable(deadline);
    }

    public TaskStatus status() {
        return status;
    }
}
