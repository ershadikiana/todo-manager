package ir.aut.todo.app;

import ir.aut.todo.cli.ConsoleUI;
import ir.aut.todo.service.TodoService;

import java.io.BufferedReader;
import java.io.PrintStream;
import java.time.Clock;

/** Creates the objects of the application and connects them. */
public final class AppConfig {

    private AppConfig() {
    }

    public static Runnable create(Clock clock, BufferedReader in, PrintStream out) {
        return new ConsoleUI(new TodoService(clock), in, out);
    }
}
