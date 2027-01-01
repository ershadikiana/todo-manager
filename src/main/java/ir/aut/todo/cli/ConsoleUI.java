package ir.aut.todo.cli;

import ir.aut.todo.exception.TodoException;
import ir.aut.todo.exception.ValidationException;
import ir.aut.todo.model.Deadline;
import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.model.TaskStatus;
import ir.aut.todo.service.ListSummary;
import ir.aut.todo.service.OverdueTask;
import ir.aut.todo.service.TaskEdit;
import ir.aut.todo.service.TodoService;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/** The command line interface: shows the menus, reads the input and prints the results. */
public class ConsoleUI implements Runnable {

    private static final String REMOVE_DEADLINE = "-";

    private final TodoService service;
    private final BufferedReader in;
    private final PrintStream out;
    private boolean running = true;

    public ConsoleUI(TodoService service, BufferedReader in, PrintStream out) {
        this.service = service;
        this.in = in;
        this.out = out;
    }

    @Override
    public void run() {
        out.println("به برنامهٔ مدیریت کارها خوش آمدید.");
        while (running) {
            try {
                if (service.isLoggedIn()) {
                    showUserMenu();
                } else {
                    showGuestMenu();
                }
            } catch (TodoException e) {
                out.println("خطا: " + e.getMessage());
            }
        }
        out.println("خدانگهدار.");
    }

    private void showGuestMenu() {
        out.println();
        out.println("=== منوی مهمان ===");
        out.println("1) ثبت‌نام");
        out.println("2) ورود");
        out.println("0) بستن برنامه");
        String choice = ask("انتخاب شما: ");
        if (choice == null) {
            return;
        }
        switch (normalize(choice)) {
            case "1" -> register();
            case "2" -> login();
            case "0" -> running = false;
            default -> out.println("خطا: گزینهٔ نامعتبر است.");
        }
    }

    private void showUserMenu() {
        out.println();
        out.println("=== منوی کاربر: " + service.currentUsername() + " ===");
        out.println("1) ایجاد فهرست");
        out.println("2) مشاهدهٔ فهرست‌ها");
        out.println("3) حذف فهرست");
        out.println("4) افزودن کار");
        out.println("5) مشاهدهٔ کارهای یک فهرست");
        out.println("6) ویرایش کار");
        out.println("7) تغییر وضعیت کار");
        out.println("8) حذف کار");
        out.println("9) مشاهدهٔ کارهای عقب‌افتاده");
        out.println("10) خروج از حساب");
        out.println("0) بستن برنامه");
        String choice = ask("انتخاب شما: ");
        if (choice == null) {
            return;
        }
        switch (normalize(choice)) {
            case "1" -> createList();
            case "2" -> viewLists();
            case "3" -> deleteList();
            case "4" -> addTask();
            case "5" -> viewTasks();
            case "6" -> editTask();
            case "7" -> changeStatus();
            case "8" -> deleteTask();
            case "9" -> viewOverdueTasks();
            case "10" -> logout();
            case "0" -> running = false;
            default -> out.println("خطا: گزینهٔ نامعتبر است.");
        }
    }

    // ----- Account -----

    private void register() {
        String username = ask("نام کاربری: ");
        String password = ask("رمز عبور (دست‌کم ۸ نویسه): ");
        if (running) {
            service.register(username, password);
            out.println("ثبت‌نام انجام شد. اکنون می‌توانید وارد شوید.");
        }
    }

    private void login() {
        String username = ask("نام کاربری: ");
        String password = ask("رمز عبور: ");
        if (running) {
            service.login(username, password);
            out.println("خوش آمدید، " + service.currentUsername() + ".");
        }
    }

    private void logout() {
        service.logout();
        out.println("از حساب خود خارج شدید.");
    }

    // ----- Lists -----

    private void createList() {
        String name = ask("نام فهرست: ");
        if (running) {
            TaskList list = service.createList(name);
            out.println("فهرست «" + list.name().value() + "» با شناسهٔ " + list.id() + " ساخته شد.");
        }
    }

    private void viewLists() {
        List<ListSummary> lists = service.getLists();
        if (lists.isEmpty()) {
            out.println("هنوز فهرستی ندارید.");
            return;
        }
        for (ListSummary list : lists) {
            out.println("شناسه: " + list.id() + " | نام: " + list.name()
                    + " | کارهای انجام‌نشده: " + list.undoneCount());
        }
    }

    private void deleteList() {
        String id = ask("شناسهٔ فهرست: ");
        if (running) {
            service.deleteList(parseId(id));
            out.println("فهرست حذف شد.");
        }
    }

    // ----- Tasks -----

    private void addTask() {
        String id = ask("شناسهٔ فهرست: ");
        if (!running) {
            return;
        }
        TaskList list = service.getList(parseId(id));
        String title = ask("عنوان کار: ");
        String priority = ask("اولویت (1: کم، 2: متوسط، 3: زیاد): ");
        String deadline = ask("مهلت به میلادی (YYYY-MM-DD، خالی = بدون مهلت): ");
        if (!running) {
            return;
        }
        LocalDate date = deadline.isBlank() ? null : parseDate(deadline);
        Task task = service.addTask(list.id(), title, parsePriority(priority), date);
        out.println("کار با شناسهٔ " + task.id() + " به فهرست «" + list.name().value() + "» اضافه شد.");
    }

    private void viewTasks() {
        String id = ask("شناسهٔ فهرست: ");
        if (!running) {
            return;
        }
        List<Task> tasks = service.getTasks(parseId(id));
        if (tasks.isEmpty()) {
            out.println("این فهرست خالی است.");
            return;
        }
        for (Task task : tasks) {
            out.println(format(task));
        }
    }

    private void editTask() {
        String id = ask("شناسهٔ کار: ");
        if (!running) {
            return;
        }
        Task task = service.getEditableTask(parseId(id));
        out.println("مقادیر فعلی: " + format(task));
        out.println("برای حفظ هر مقدار، فقط Enter بزنید.");
        String title = ask("عنوان جدید: ");
        String priority = ask("اولویت جدید (1: کم، 2: متوسط، 3: زیاد): ");
        String deadline = ask("مهلت جدید (YYYY-MM-DD، علامت - برای حذف مهلت): ");
        if (!running) {
            return;
        }
        boolean remove = deadline.strip().equals(REMOVE_DEADLINE);
        service.editTask(task.id(), new TaskEdit(
                title.isEmpty() ? null : title,
                priority.isBlank() ? null : parsePriority(priority),
                deadline.isBlank() || remove ? null : parseDate(deadline),
                remove));
        out.println("کار ویرایش شد.");
    }

    private void changeStatus() {
        String id = ask("شناسهٔ کار: ");
        String status = ask("وضعیت جدید (1: انجام‌شده، 2: انجام‌نشده): ");
        if (running) {
            TaskStatus newStatus = parseStatus(status);
            service.changeStatus(parseId(id), newStatus);
            out.println("وضعیت کار به «" + newStatus.label() + "» تغییر کرد.");
        }
    }

    private void deleteTask() {
        String id = ask("شناسهٔ کار: ");
        if (!running) {
            return;
        }
        Task task = service.getTask(parseId(id));
        String answer = ask("کار «" + task.title().value() + "» حذف شود؟ (بله/خیر): ");
        if (!running) {
            return;
        }
        if (answer.strip().equals("بله")) {
            service.deleteTask(task.id());
            out.println("کار حذف شد.");
        } else {
            out.println("حذف لغو شد.");
        }
    }

    private void viewOverdueTasks() {
        List<OverdueTask> overdue = service.getOverdueTasks();
        if (overdue.isEmpty()) {
            out.println("کار عقب‌افتاده‌ای ندارید.");
            return;
        }
        for (OverdueTask row : overdue) {
            out.println(format(row.task()) + " | فهرست: " + row.listName());
        }
    }

    // ----- Input and output helpers -----

    /** Reads one line. At the end of the input it stops the program and returns null. */
    private String ask(String prompt) {
        if (!running) {
            return null;
        }
        out.print(prompt);
        out.flush();
        try {
            String line = in.readLine();
            if (line == null) {
                running = false;
                out.println();
            }
            return line;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private String format(Task task) {
        return "شناسه: " + task.id()
                + " | عنوان: " + task.title().value()
                + " | اولویت: " + task.priority().label()
                + " | مهلت: " + task.deadline().map(Deadline::date).map(LocalDate::toString).orElse("بدون مهلت")
                + " | وضعیت: " + task.status().label();
    }

    private long parseId(String text) {
        try {
            return Long.parseLong(normalize(text));
        } catch (NumberFormatException e) {
            throw new ValidationException("شناسه باید عدد صحیح باشد.");
        }
    }

    private LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(normalize(text));
        } catch (DateTimeParseException e) {
            throw new ValidationException("تاریخ نامعتبر است؛ نمونهٔ درست: 2027-03-21");
        }
    }

    private Priority parsePriority(String text) {
        return switch (normalize(text)) {
            case "1" -> Priority.LOW;
            case "2" -> Priority.MEDIUM;
            case "3" -> Priority.HIGH;
            default -> throw new ValidationException("اولویت باید یکی از گزینه‌های 1، 2 یا 3 باشد.");
        };
    }

    private TaskStatus parseStatus(String text) {
        return switch (normalize(text)) {
            case "1" -> TaskStatus.DONE;
            case "2" -> TaskStatus.UNDONE;
            default -> throw new ValidationException("وضعیت باید یکی از گزینه‌های 1 یا 2 باشد.");
        };
    }

    /** Trims the text and turns Persian and Arabic digits into ASCII digits. */
    private String normalize(String text) {
        StringBuilder result = new StringBuilder();
        for (char c : text.strip().toCharArray()) {
            result.append(Character.isDigit(c) ? (char) ('0' + Character.digit(c, 10)) : c);
        }
        return result.toString();
    }
}
