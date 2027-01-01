package ir.aut.todo.cli;

import ir.aut.todo.model.TaskList;
import ir.aut.todo.service.ListSummary;
import ir.aut.todo.service.TaskListService;

import java.util.List;

/** Menu options for lists: user stories 4 to 6. */
public class TaskListHandler implements MenuSection {

    private final TaskListService taskListService;
    private final ConsoleIO io;

    public TaskListHandler(TaskListService taskListService, ConsoleIO io) {
        this.taskListService = taskListService;
        this.io = io;
    }

    @Override
    public List<MenuItem> items() {
        return List.of(
                new MenuItem("ایجاد فهرست", this::createList),
                new MenuItem("مشاهدهٔ فهرست‌ها", this::viewLists),
                new MenuItem("حذف فهرست", this::deleteList));
    }

    private void createList() {
        TaskList list = taskListService.createList(io.ask("نام فهرست: "));
        io.print("فهرست «" + list.name().value() + "» با شناسهٔ " + list.id() + " ساخته شد.");
    }

    private void viewLists() {
        List<ListSummary> lists = taskListService.getLists();
        if (lists.isEmpty()) {
            io.print("هنوز فهرستی ندارید.");
        }
        for (ListSummary list : lists) {
            io.print("شناسه: " + list.id() + " | نام: " + list.name()
                    + " | کارهای انجام‌نشده: " + list.undoneCount());
        }
    }

    private void deleteList() {
        taskListService.deleteList(InputParser.parseId(io.ask("شناسهٔ فهرست: ")));
        io.print("فهرست حذف شد.");
    }
}
