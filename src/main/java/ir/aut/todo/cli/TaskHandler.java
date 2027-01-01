package ir.aut.todo.cli;

import ir.aut.todo.model.Deadline;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.model.TaskStatus;
import ir.aut.todo.service.OverdueTask;
import ir.aut.todo.service.TaskEdit;
import ir.aut.todo.service.TaskListService;
import ir.aut.todo.service.TaskService;

import java.time.LocalDate;
import java.util.List;

/** Menu options for tasks: user stories 7 to 12. */
public class TaskHandler implements MenuSection {

    private static final String REMOVE_DEADLINE = "-";

    private final TaskService taskService;
    private final TaskListService taskListService;
    private final ConsoleIO io;

    public TaskHandler(TaskService taskService, TaskListService taskListService, ConsoleIO io) {
        this.taskService = taskService;
        this.taskListService = taskListService;
        this.io = io;
    }

    @Override
    public List<MenuItem> items() {
        return List.of(
                new MenuItem("افزودن کار", this::addTask),
                new MenuItem("مشاهدهٔ کارهای یک فهرست", this::viewTasks),
                new MenuItem("ویرایش کار", this::editTask),
                new MenuItem("تغییر وضعیت کار", this::changeStatus),
                new MenuItem("حذف کار", this::deleteTask),
                new MenuItem("مشاهدهٔ کارهای عقب‌افتاده", this::viewOverdueTasks));
    }

    private void addTask() {
        TaskList list = taskListService.getList(InputParser.parseId(io.ask("شناسهٔ فهرست: ")));
        String title = io.ask("عنوان کار: ");
        String priority = io.ask("اولویت (1: کم، 2: متوسط، 3: زیاد): ");
        String deadline = io.ask("مهلت به میلادی (YYYY-MM-DD، خالی = بدون مهلت): ");
        LocalDate date = deadline.isBlank() ? null : InputParser.parseDate(deadline);
        Task task = taskService.addTask(list.id(), title, InputParser.parsePriority(priority), date);
        io.print("کار با شناسهٔ " + task.id() + " به فهرست «" + list.name().value() + "» اضافه شد.");
    }

    private void viewTasks() {
        List<Task> tasks = taskService.getTasks(InputParser.parseId(io.ask("شناسهٔ فهرست: ")));
        if (tasks.isEmpty()) {
            io.print("این فهرست خالی است.");
        }
        for (Task task : tasks) {
            io.print(format(task));
        }
    }

    private void editTask() {
        Task task = taskService.getEditableTask(InputParser.parseId(io.ask("شناسهٔ کار: ")));
        io.print("مقادیر فعلی: " + format(task));
        io.print("برای حفظ هر مقدار، فقط Enter بزنید.");
        String title = io.ask("عنوان جدید: ");
        String priority = io.ask("اولویت جدید (1: کم، 2: متوسط، 3: زیاد): ");
        String deadline = io.ask("مهلت جدید (YYYY-MM-DD، علامت - برای حذف مهلت): ");
        boolean remove = deadline.strip().equals(REMOVE_DEADLINE);
        taskService.editTask(task.id(), new TaskEdit(
                title.isEmpty() ? null : title,
                priority.isBlank() ? null : InputParser.parsePriority(priority),
                deadline.isBlank() || remove ? null : InputParser.parseDate(deadline),
                remove));
        io.print("کار ویرایش شد.");
    }

    private void changeStatus() {
        String id = io.ask("شناسهٔ کار: ");
        TaskStatus newStatus = InputParser.parseStatus(io.ask("وضعیت جدید (1: انجام‌شده، 2: انجام‌نشده): "));
        taskService.changeStatus(InputParser.parseId(id), newStatus);
        io.print("وضعیت کار به «" + newStatus.label() + "» تغییر کرد.");
    }

    private void deleteTask() {
        Task task = taskService.getTask(InputParser.parseId(io.ask("شناسهٔ کار: ")));
        String answer = io.ask("کار «" + task.title().value() + "» حذف شود؟ (بله/خیر): ");
        if (answer.strip().equals("بله")) {
            taskService.deleteTask(task.id());
            io.print("کار حذف شد.");
        } else {
            io.print("حذف لغو شد.");
        }
    }

    private void viewOverdueTasks() {
        List<OverdueTask> overdue = taskService.getOverdueTasks();
        if (overdue.isEmpty()) {
            io.print("کار عقب‌افتاده‌ای ندارید.");
        }
        for (OverdueTask row : overdue) {
            io.print(format(row.task()) + " | فهرست: " + row.listName());
        }
    }

    private String format(Task task) {
        return "شناسه: " + task.id()
                + " | عنوان: " + task.title().value()
                + " | اولویت: " + task.priority().label()
                + " | مهلت: " + task.deadline().map(Deadline::date).map(LocalDate::toString).orElse("بدون مهلت")
                + " | وضعیت: " + task.status().label();
    }
}
