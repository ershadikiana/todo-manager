package ir.aut.todo.cli;

import ir.aut.todo.service.AuthService;

import java.util.List;

/** The log out option of a user: user story 3. */
public class LogoutHandler implements MenuSection {

    private final AuthService authService;
    private final ConsoleIO io;

    public LogoutHandler(AuthService authService, ConsoleIO io) {
        this.authService = authService;
        this.io = io;
    }

    @Override
    public List<MenuItem> items() {
        return List.of(new MenuItem("خروج از حساب", this::logout));
    }

    private void logout() {
        authService.logout();
        io.print("از حساب خود خارج شدید.");
    }
}
