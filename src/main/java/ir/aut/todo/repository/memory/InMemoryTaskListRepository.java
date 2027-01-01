package ir.aut.todo.repository.memory;

import ir.aut.todo.model.ListName;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.repository.TaskListRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

/** Keeps the lists in memory until the program ends. The TreeMap keeps them in order of id. */
public class InMemoryTaskListRepository implements TaskListRepository {

    private final Map<Long, TaskList> lists = new TreeMap<>();
    private long lastId;

    @Override
    public long nextId() {
        return ++lastId;
    }

    @Override
    public void save(TaskList list) {
        lists.put(list.id(), list);
    }

    @Override
    public Optional<TaskList> findById(long id) {
        return Optional.ofNullable(lists.get(id));
    }

    @Override
    public List<TaskList> findByOwnerId(long ownerId) {
        return lists.values().stream()
                .filter(list -> list.isOwnedBy(ownerId))
                .toList();
    }

    @Override
    public Optional<TaskList> findByOwnerIdAndName(long ownerId, ListName name) {
        return lists.values().stream()
                .filter(list -> list.isOwnedBy(ownerId) && list.name().equals(name))
                .findFirst();
    }

    @Override
    public void deleteById(long id) {
        lists.remove(id);
    }
}
