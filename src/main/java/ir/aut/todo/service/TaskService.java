package ir.aut.todo.service;

import ir.aut.todo.exception.NotFoundException;
import ir.aut.todo.exception.ValidationException;
import ir.aut.todo.model.Deadline;
import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.model.TaskStatus;
import ir.aut.todo.model.TaskTitle;
import ir.aut.todo.repository.TaskListRepository;
import ir.aut.todo.repository.TaskRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** User stories 7 to 12: manage the tasks of the logged-in user. */
public class TaskService {

    private static final Comparator<OverdueTask> OLDEST_DEADLINE_FIRST = Comparator
            .comparing((OverdueTask row) -> row.task().deadline().orElseThrow().date())
            .thenComparing(row -> row.task().id());

    private final TaskRepository taskRepository;
    private final TaskListRepository taskListRepository;
    private final CurrentUser currentUser;
    private final Clock clock;

    public TaskService(TaskRepository taskRepository, TaskListRepository taskListRepository,
                       CurrentUser currentUser, Clock clock) {
        this.taskRepository = taskRepository;
        this.taskListRepository = taskListRepository;
        this.currentUser = currentUser;
        this.clock = clock;
    }

    public Task addTask(long listId, String rawTitle, Priority priority, LocalDate deadline) {
        TaskList list = findOwnedList(listId).orElseThrow(NotFoundException::new);
        TaskTitle title = new TaskTitle(rawTitle);
        if (priority == null) {
            throw new ValidationException("اولویت الزامی است.");
        }
        Deadline validDeadline = deadline == null ? null : Deadline.recordedOn(today(), deadline);
        Task task = new Task(taskRepository.nextId(), list.id(), title, priority, validDeadline);
        taskRepository.save(task);
        return task;
    }

    public List<Task> getTasks(long listId) {
        TaskList list = findOwnedList(listId).orElseThrow(NotFoundException::new);
        return taskRepository.findByListId(list.id());
    }

    public Task getTask(long taskId) {
        currentUser.require();
        return taskRepository.findById(taskId)
                .filter(task -> findOwnedList(task.listId()).isPresent())
                .orElseThrow(NotFoundException::new);
    }

    public Task getEditableTask(long taskId) {
        Task task = getTask(taskId);
        task.ensureEditable();
        return task;
    }

    /** Checks every new value before the task is changed, so a wrong value leaves the task untouched. */
    public void editTask(long taskId, TaskEdit edit) {
        Task task = getEditableTask(taskId);
        if (edit.isEmpty()) {
            throw new ValidationException("هیچ مقدار جدیدی وارد نشده است.");
        }
        TaskTitle title = edit.title() == null ? task.title() : new TaskTitle(edit.title());
        Priority priority = edit.priority() == null ? task.priority() : edit.priority();
        Deadline deadline = newDeadline(task, edit);
        task.edit(title, priority, deadline);
        taskRepository.save(task);
    }

    public void changeStatus(long taskId, TaskStatus newStatus) {
        Task task = getTask(taskId);
        task.changeStatus(newStatus);
        taskRepository.save(task);
    }

    public void deleteTask(long taskId) {
        taskRepository.deleteById(getTask(taskId).id());
    }

    public List<OverdueTask> getOverdueTasks() {
        LocalDate today = today();
        return taskListRepository.findByOwnerId(currentUser.require().id()).stream()
                .flatMap(list -> taskRepository.findByListId(list.id()).stream()
                        .filter(task -> task.isOverdue(today))
                        .map(task -> new OverdueTask(task, list.name().value())))
                .sorted(OLDEST_DEADLINE_FIRST)
                .toList();
    }

    private Deadline newDeadline(Task task, TaskEdit edit) {
        if (edit.removeDeadline()) {
            return null;
        }
        if (edit.deadline() != null) {
            return Deadline.recordedOn(today(), edit.deadline());
        }
        return task.deadline().orElse(null);
    }

    private Optional<TaskList> findOwnedList(long listId) {
        long userId = currentUser.require().id();
        return taskListRepository.findById(listId).filter(list -> list.isOwnedBy(userId));
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }
}
