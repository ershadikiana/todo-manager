package ir.aut.todo.app;

import ir.aut.todo.cli.ConsoleApp;
import ir.aut.todo.cli.ConsoleIO;
import ir.aut.todo.cli.GuestHandler;
import ir.aut.todo.cli.LogoutHandler;
import ir.aut.todo.cli.TaskHandler;
import ir.aut.todo.cli.TaskListHandler;
import ir.aut.todo.repository.TaskListRepository;
import ir.aut.todo.repository.TaskRepository;
import ir.aut.todo.repository.UserRepository;
import ir.aut.todo.repository.memory.InMemoryTaskListRepository;
import ir.aut.todo.repository.memory.InMemoryTaskRepository;
import ir.aut.todo.repository.memory.InMemoryUserRepository;
import ir.aut.todo.service.AuthService;
import ir.aut.todo.service.Pbkdf2PasswordHasher;
import ir.aut.todo.service.Session;
import ir.aut.todo.service.TaskListService;
import ir.aut.todo.service.TaskService;

import java.io.BufferedReader;
import java.io.PrintStream;
import java.time.Clock;
import java.util.List;

/** Creates the objects of the application and connects them. Only this class knows the implementations. */
public final class AppConfig {

    private AppConfig() {
    }

    public static Runnable create(Clock clock, BufferedReader in, PrintStream out) {
        UserRepository userRepository = new InMemoryUserRepository();
        TaskListRepository taskListRepository = new InMemoryTaskListRepository();
        TaskRepository taskRepository = new InMemoryTaskRepository();

        Session session = new Session();
        AuthService authService = new AuthService(userRepository, new Pbkdf2PasswordHasher(), session);
        TaskListService taskListService = new TaskListService(taskListRepository, taskRepository, session);
        TaskService taskService = new TaskService(taskRepository, taskListRepository, session, clock);

        ConsoleIO io = new ConsoleIO(in, out);
        return new ConsoleApp(authService, io,
                List.of(new GuestHandler(authService, io)),
                List.of(new TaskListHandler(taskListService, io),
                        new TaskHandler(taskService, taskListService, io),
                        new LogoutHandler(authService, io)));
    }
}
