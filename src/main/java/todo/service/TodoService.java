package todo.service;

import todo.model.*;
import todo.repository.*;
import java.time.*;
import java.util.*;

public final class TodoService {
    public record ListSummary(long id, String name, long remaining) {}
    public record OverdueTask(Task task, String listName) {}
    private final ListStore lists;
    private final TaskStore tasks;
    private final Session session;
    private final Clock clock;

    public TodoService(ListStore lists, TaskStore tasks, Session session, Clock clock) {
        this.lists = lists;
        this.tasks = tasks;
        this.session = session;
        this.clock = clock;
    }

    public TodoList createList(String name) {
        long owner = session.requireUser();
        String normalized = normalize(name, 40, "نام فهرست");
        if (lists.findByOwner(owner).stream().anyMatch(l -> l.name().equals(normalized)))
            throw new RuleViolation("نام فهرست تکراری است");
        return lists.create(owner, normalized);
    }

    public List<ListSummary> listLists() {
        long owner = session.requireUser();
        return lists.findByOwner(owner).stream().map(l -> new ListSummary(l.id(), l.name(),
            tasks.findByList(l.id()).stream().filter(t -> !t.done()).count())).toList();
    }

    public void deleteList(long id) {
        TodoList list = ownedList(id);
        if (!tasks.findByList(list.id()).isEmpty()) throw new RuleViolation("فهرست خالی نیست");
        lists.delete(list.id());
    }

    public Task addTask(long listId, TaskDraft draft) {
        TodoList list = ownedList(listId);
        return tasks.create(list.id(), validate(draft));
    }

    public List<Task> listTasks(long listId) {
        return tasks.findByList(ownedList(listId).id());
    }

    public Task getTask(long id) { return ownedTask(id); }

    public Task editTask(long id, TaskDraft draft) {
        Task task = ownedTask(id);
        if (task.done()) throw new RuleViolation("کار انجام‌شده قابل ویرایش نیست");
        Task updated = task.withDetails(validate(draft));
        tasks.update(updated);
        return updated;
    }

    // An unchanged past deadline may be retained when editing only other fields.
    public Task editFields(long id, String title, Priority priority, LocalDate due, boolean changeDue) {
        Task task = ownedTask(id);
        if (task.done()) throw new RuleViolation("کار انجام‌شده قابل ویرایش نیست");
        String name = normalize(title == null ? task.title() : title, 80, "عنوان");
        Priority p = priority == null ? task.priority() : priority;
        if (changeDue && due != null && due.isBefore(LocalDate.now(clock)))
            throw new RuleViolation("مهلت نباید قبل از امروز باشد");
        Task updated = task.withDetails(new TaskDraft(name, p, changeDue ? due : task.due()));
        tasks.update(updated);
        return updated;
    }

    public Task changeStatus(long id, boolean done) {
        Task task = ownedTask(id);
        if (task.done() == done) throw new RuleViolation("وضعیت جدید با وضعیت فعلی یکسان است");
        Task updated = task.withDone(done);
        tasks.update(updated);
        return updated;
    }

    public boolean deleteTask(long id, boolean confirmed) {
        Task task = ownedTask(id);
        if (!confirmed) return false;
        tasks.delete(task.id());
        return true;
    }

    public List<OverdueTask> overdue() {
        long owner = session.requireUser();
        LocalDate today = LocalDate.now(clock);
        return lists.findByOwner(owner).stream()
            .flatMap(l -> tasks.findByList(l.id()).stream()
                .filter(t -> !t.done() && t.due() != null && t.due().isBefore(today))
                .map(t -> new OverdueTask(t, l.name())))
            .sorted(Comparator.comparing((OverdueTask t) -> t.task().due())
                .thenComparingLong(t -> t.task().id())).toList();
    }

    private TodoList ownedList(long id) {
        long owner = session.requireUser();
        return lists.findById(id).filter(l -> l.ownerId() == owner)
            .orElseThrow(() -> new RuleViolation("مورد یافت نشد"));
    }

    private Task ownedTask(long id) {
        session.requireUser();
        Task task = tasks.findById(id).orElseThrow(() -> new RuleViolation("مورد یافت نشد"));
        ownedList(task.listId());
        return task;
    }

    private TaskDraft validate(TaskDraft draft) {
        if (draft == null) throw new RuleViolation("اطلاعات کار الزامی است");
        String title = normalize(draft.title(), 80, "عنوان");
        if (draft.priority() == null) throw new RuleViolation("اولویت نامعتبر است");
        if (draft.due() != null && draft.due().isBefore(LocalDate.now(clock)))
            throw new RuleViolation("مهلت نباید قبل از امروز باشد");
        return new TaskDraft(title, draft.priority(), draft.due());
    }

    private static String normalize(String value, int max, String label) {
        String result = value == null ? "" : value.strip();
        if (result.isEmpty() || result.codePointCount(0, result.length()) > max)
            throw new RuleViolation(label + " باید بین ۱ تا " + max + " نویسه باشد");
        return result;
    }
}
