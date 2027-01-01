package ir.aut.todo.cli;

import ir.aut.todo.service.AuthService;

import java.util.List;

/** Menu options of a guest: user stories 1 and 2. */
public class GuestHandler implements MenuSection {

    private final AuthService authService;
    private final ConsoleIO io;

    public GuestHandler(AuthService authService, ConsoleIO io) {
        this.authService = authService;
        this.io = io;
    }

    @Override
    public List<MenuItem> items() {
        return List.of(
                new MenuItem("ثبت‌نام", this::register),
                new MenuItem("ورود", this::login));
    }

    private void register() {
        String username = io.ask("نام کاربری: ");
        String password = io.ask("رمز عبور (دست‌کم ۸ نویسه): ");
        authService.register(username, password);
        io.print("ثبت‌نام انجام شد. اکنون می‌توانید وارد شوید.");
    }

    private void login() {
        String username = io.ask("نام کاربری: ");
        String password = io.ask("رمز عبور: ");
        authService.login(username, password);
        io.print("خوش آمدید، " + authService.currentUsername() + ".");
    }
}
