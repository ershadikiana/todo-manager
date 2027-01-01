package ir.aut.todo.service;

import ir.aut.todo.model.PasswordHash;
import ir.aut.todo.model.User;
import ir.aut.todo.model.Username;
import ir.aut.todo.repository.TaskListRepository;
import ir.aut.todo.repository.TaskRepository;
import ir.aut.todo.repository.memory.InMemoryTaskListRepository;
import ir.aut.todo.repository.memory.InMemoryTaskRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;

/** Two users, empty repositories and a fixed date for the service tests. */
abstract class ServiceTestBase {

    static final LocalDate TODAY = LocalDate.of(2027, 1, 1);

    final User sara = new User(1, new Username("sara"), new PasswordHash("x"));
    final User reza = new User(2, new Username("reza"), new PasswordHash("x"));

    final Session session = new Session();
    final TaskListRepository listRepository = new InMemoryTaskListRepository();
    final TaskRepository taskRepository = new InMemoryTaskRepository();
    final TaskListService listService = new TaskListService(listRepository, taskRepository, session);
    final TaskService taskService = taskServiceOn(TODAY);

    TaskService taskServiceOn(LocalDate date) {
        Clock clock = Clock.fixed(date.atStartOfDay(ZoneOffset.UTC).toInstant(), ZoneOffset.UTC);
        return new TaskService(taskRepository, listRepository, session, clock);
    }
}
