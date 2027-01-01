package ir.aut.todo.cli;

import ir.aut.todo.exception.DataAccessException;
import ir.aut.todo.exception.TodoException;
import ir.aut.todo.service.AuthService;

import java.util.List;

/** The main loop: shows the right menu, runs the chosen option and prints the errors. */
public class ConsoleApp implements Runnable {

    private static final String EXIT = "0";

    private final AuthService authService;
    private final ConsoleIO io;
    private final List<MenuItem> guestItems;
    private final List<MenuItem> userItems;

    public ConsoleApp(AuthService authService, ConsoleIO io,
                      List<MenuSection> guestSections, List<MenuSection> userSections) {
        this.authService = authService;
        this.io = io;
        this.guestItems = itemsOf(guestSections);
        this.userItems = itemsOf(userSections);
    }

    @Override
    public void run() {
        io.print("به برنامهٔ مدیریت کارها خوش آمدید.");
        boolean running = true;
        while (running) {
            try {
                running = showMenu();
            } catch (TodoException e) {
                io.printError(e.getMessage());
            } catch (DataAccessException e) {
                io.printError("دسترسی به داده‌ها ممکن نشد. دوباره تلاش کنید.");
            } catch (InputClosedException e) {
                running = false;
            }
        }
        io.print("خدانگهدار.");
    }

    /** Shows one menu and runs one option. Returns false if the user wants to exit. */
    private boolean showMenu() {
        boolean loggedIn = authService.isLoggedIn();
        List<MenuItem> items = loggedIn ? userItems : guestItems;
        io.print("");
        io.print(loggedIn
                ? "=== منوی کاربر: " + authService.currentUsername() + " ==="
                : "=== منوی مهمان ===");
        for (int i = 0; i < items.size(); i++) {
            io.print((i + 1) + ") " + items.get(i).label());
        }
        io.print(EXIT + ") بستن برنامه");

        String choice = InputParser.normalize(io.ask("انتخاب شما: "));
        if (choice.equals(EXIT)) {
            return false;
        }
        for (int i = 0; i < items.size(); i++) {
            if (choice.equals(String.valueOf(i + 1))) {
                items.get(i).action().run();
                return true;
            }
        }
        io.printError("گزینهٔ نامعتبر است.");
        return true;
    }

    private static List<MenuItem> itemsOf(List<MenuSection> sections) {
        return sections.stream().flatMap(section -> section.items().stream()).toList();
    }
}
