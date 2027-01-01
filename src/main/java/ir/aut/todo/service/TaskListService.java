package ir.aut.todo.service;

import ir.aut.todo.exception.NotFoundException;
import ir.aut.todo.exception.OperationRejectedException;
import ir.aut.todo.model.ListName;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.repository.TaskListRepository;
import ir.aut.todo.repository.TaskRepository;

import java.util.List;

/** User stories 4 to 6: create, view and delete the lists of the logged-in user. */
public class TaskListService {

    private final TaskListRepository taskListRepository;
    private final TaskRepository taskRepository;
    private final CurrentUser currentUser;

    public TaskListService(TaskListRepository taskListRepository, TaskRepository taskRepository,
                           CurrentUser currentUser) {
        this.taskListRepository = taskListRepository;
        this.taskRepository = taskRepository;
        this.currentUser = currentUser;
    }

    public TaskList createList(String rawName) {
        long ownerId = currentUser.require().id();
        ListName name = new ListName(rawName);
        if (taskListRepository.findByOwnerIdAndName(ownerId, name).isPresent()) {
            throw new OperationRejectedException("فهرستی با این نام دارید.");
        }
        TaskList list = new TaskList(taskListRepository.nextId(), ownerId, name);
        taskListRepository.save(list);
        return list;
    }

    /** The number of undone tasks is counted on every call, so it is always up to date. */
    public List<ListSummary> getLists() {
        return taskListRepository.findByOwnerId(currentUser.require().id()).stream()
                .map(list -> new ListSummary(list.id(), list.name().value(), countUndone(list.id())))
                .toList();
    }

    public TaskList getList(long listId) {
        long userId = currentUser.require().id();
        return taskListRepository.findById(listId)
                .filter(list -> list.isOwnedBy(userId))
                .orElseThrow(NotFoundException::new);
    }

    public void deleteList(long listId) {
        TaskList list = getList(listId);
        if (!taskRepository.findByListId(list.id()).isEmpty()) {
            throw new OperationRejectedException("فهرست خالی نیست؛ ابتدا همهٔ کارهای آن را حذف کنید.");
        }
        taskListRepository.deleteById(list.id());
    }

    private long countUndone(long listId) {
        return taskRepository.findByListId(listId).stream().filter(Task::isUndone).count();
    }
}
