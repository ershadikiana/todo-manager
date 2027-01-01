package ir.aut.todo.service;

import ir.aut.todo.exception.AuthenticationException;
import ir.aut.todo.exception.NotFoundException;
import ir.aut.todo.exception.OperationRejectedException;
import ir.aut.todo.exception.ValidationException;
import ir.aut.todo.model.Deadline;
import ir.aut.todo.model.ListName;
import ir.aut.todo.model.Password;
import ir.aut.todo.model.PasswordHash;
import ir.aut.todo.model.Priority;
import ir.aut.todo.model.Task;
import ir.aut.todo.model.TaskList;
import ir.aut.todo.model.TaskStatus;
import ir.aut.todo.model.TaskTitle;
import ir.aut.todo.model.User;
import ir.aut.todo.model.Username;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** All use cases of the application, with the data kept in memory. */
public class TodoService {

    private static final String HASH_ALGORITHM = "PBKDF2WithHmacSHA512";
    private static final int HASH_ITERATIONS = 210_000;
    private static final int HASH_BITS = 256;
    private static final int SALT_BYTES = 16;

    private final Map<Long, User> users = new TreeMap<>();
    private final Map<Long, TaskList> lists = new TreeMap<>();
    private final Map<Long, Task> tasks = new TreeMap<>();
    private final SecureRandom random = new SecureRandom();
    private final Clock clock;

    private long lastUserId;
    private long lastListId;
    private long lastTaskId;
    private User currentUser;

    public TodoService(Clock clock) {
        this.clock = clock;
    }

    // ----- Account -----

    public void register(String rawUsername, String rawPassword) {
        Username username = new Username(rawUsername);
        Password password = new Password(rawPassword);
        if (findUser(username) != null) {
            throw new OperationRejectedException("این نام کاربری قبلاً ثبت شده است.");
        }
        PasswordHash hash = hash(password.value());
        User user = new User(++lastUserId, username, hash);
        users.put(user.id(), user);
    }

    public void login(String rawUsername, String rawPassword) {
        User user = findUser(new Username(rawUsername));
        if (user == null || !matches(rawPassword, user.passwordHash())) {
            throw new AuthenticationException("نام کاربری یا رمز عبور نادرست است.");
        }
        currentUser = user;
    }

    public void logout() {
        currentUser = null;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public String currentUsername() {
        return requireUser().username().value();
    }

    // ----- Lists -----

    public TaskList createList(String rawName) {
        User user = requireUser();
        ListName name = new ListName(rawName);
        for (TaskList list : lists.values()) {
            if (list.isOwnedBy(user.id()) && list.name().equals(name)) {
                throw new OperationRejectedException("فهرستی با این نام دارید.");
            }
        }
        TaskList list = new TaskList(++lastListId, user.id(), name);
        lists.put(list.id(), list);
        return list;
    }

    public List<ListSummary> getLists() {
        User user = requireUser();
        List<ListSummary> summaries = new ArrayList<>();
        for (TaskList list : lists.values()) {
            if (list.isOwnedBy(user.id())) {
                long undone = tasksOf(list.id()).stream().filter(Task::isUndone).count();
                summaries.add(new ListSummary(list.id(), list.name().value(), undone));
            }
        }
        return summaries;
    }

    public TaskList getList(long listId) {
        User user = requireUser();
        TaskList list = lists.get(listId);
        if (list == null || !list.isOwnedBy(user.id())) {
            throw new NotFoundException();
        }
        return list;
    }

    public void deleteList(long listId) {
        TaskList list = getList(listId);
        if (!tasksOf(list.id()).isEmpty()) {
            throw new OperationRejectedException("فهرست خالی نیست؛ ابتدا همهٔ کارهای آن را حذف کنید.");
        }
        lists.remove(list.id());
    }

    // ----- Tasks -----

    public Task addTask(long listId, String rawTitle, Priority priority, LocalDate deadline) {
        TaskList list = getList(listId);
        TaskTitle title = new TaskTitle(rawTitle);
        if (priority == null) {
            throw new ValidationException("اولویت الزامی است.");
        }
        Deadline validDeadline = deadline == null ? null : Deadline.recordedOn(today(), deadline);
        Task task = new Task(++lastTaskId, list.id(), title, priority, validDeadline);
        tasks.put(task.id(), task);
        return task;
    }

    public List<Task> getTasks(long listId) {
        return tasksOf(getList(listId).id());
    }

    public Task getTask(long taskId) {
        User user = requireUser();
        Task task = tasks.get(taskId);
        if (task == null || !lists.get(task.listId()).isOwnedBy(user.id())) {
            throw new NotFoundException();
        }
        return task;
    }

    public Task getEditableTask(long taskId) {
        Task task = getTask(taskId);
        task.ensureEditable();
        return task;
    }

    public void editTask(long taskId, TaskEdit edit) {
        Task task = getEditableTask(taskId);
        if (edit.isEmpty()) {
            throw new ValidationException("هیچ مقدار جدیدی وارد نشده است.");
        }
        TaskTitle title = edit.title() == null ? task.title() : new TaskTitle(edit.title());
        Priority priority = edit.priority() == null ? task.priority() : edit.priority();
        Deadline deadline = task.deadline().orElse(null);
        if (edit.removeDeadline()) {
            deadline = null;
        } else if (edit.deadline() != null) {
            deadline = Deadline.recordedOn(today(), edit.deadline());
        }
        task.edit(title, priority, deadline);
    }

    public void changeStatus(long taskId, TaskStatus newStatus) {
        getTask(taskId).changeStatus(newStatus);
    }

    public void deleteTask(long taskId) {
        tasks.remove(getTask(taskId).id());
    }

    public List<OverdueTask> getOverdueTasks() {
        User user = requireUser();
        LocalDate today = today();
        List<OverdueTask> overdue = new ArrayList<>();
        for (Task task : tasks.values()) {
            TaskList list = lists.get(task.listId());
            if (list.isOwnedBy(user.id()) && task.isOverdue(today)) {
                overdue.add(new OverdueTask(task, list.name().value()));
            }
        }
        overdue.sort(Comparator
                .comparing((OverdueTask row) -> row.task().deadline().orElseThrow().date())
                .thenComparing(row -> row.task().id()));
        return overdue;
    }

    // ----- Helpers -----

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private User requireUser() {
        if (currentUser == null) {
            throw new AuthenticationException("ابتدا وارد حساب خود شوید.");
        }
        return currentUser;
    }

    private User findUser(Username username) {
        for (User user : users.values()) {
            if (user.username().equals(username)) {
                return user;
            }
        }
        return null;
    }

    private List<Task> tasksOf(long listId) {
        List<Task> result = new ArrayList<>();
        for (Task task : tasks.values()) {
            if (task.listId() == listId) {
                result.add(task);
            }
        }
        return result;
    }

    private PasswordHash hash(String rawPassword) {
        byte[] salt = new byte[SALT_BYTES];
        random.nextBytes(salt);
        Base64.Encoder encoder = Base64.getEncoder();
        return new PasswordHash(encoder.encodeToString(salt) + ":"
                + encoder.encodeToString(derive(rawPassword, salt)));
    }

    private boolean matches(String rawPassword, PasswordHash hash) {
        String[] parts = hash.value().split(":");
        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] expected = Base64.getDecoder().decode(parts[1]);
        return MessageDigest.isEqual(expected, derive(rawPassword, salt));
    }

    private byte[] derive(String rawPassword, byte[] salt) {
        PBEKeySpec spec = new PBEKeySpec(rawPassword.toCharArray(), salt, HASH_ITERATIONS, HASH_BITS);
        try {
            return SecretKeyFactory.getInstance(HASH_ALGORITHM).generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing is not available", e);
        } finally {
            spec.clearPassword();
        }
    }
}
