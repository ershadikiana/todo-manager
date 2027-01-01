package ir.aut.todo.repository.memory;

import ir.aut.todo.model.Task;
import ir.aut.todo.repository.TaskRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Keeps the tasks in memory until the program ends. Copies protect the stored tasks. */
public class InMemoryTaskRepository implements TaskRepository {

    private final Map<Long, Task> tasks = new TreeMap<>();
    private long lastId;

    @Override
    public long nextId() {
        return ++lastId;
    }

    @Override
    public void save(Task task) {
        tasks.put(task.id(), task.copy());
    }

    @Override
    public Optional<Task> findById(long id) {
        return Optional.ofNullable(tasks.get(id)).map(Task::copy);
    }

    @Override
    public List<Task> findByListId(long listId) {
        return tasks.values().stream()
                .filter(task -> task.listId() == listId)
                .map(Task::copy)
                .toList();
    }

    @Override
    public void deleteById(long id) {
        tasks.remove(id);
    }
}
