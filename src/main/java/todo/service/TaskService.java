package todo.service;

import todo.model.*;
import todo.repository.*;
import java.time.*;
import java.util.*;

/** Task use cases; validates all new values before any write. */
public final class TaskService {
    private final ListRepository lists;
    private final TaskRepository tasks;
    private final Ownership access;
    private final Validation validation;
    private final Clock clock;

    public TaskService(ListRepository lists, TaskRepository tasks, Session session, Clock clock) {
        this.lists = lists;
        this.tasks = tasks;
        this.access = new Ownership(session, lists, tasks);
        this.validation = new Validation(clock);
        this.clock = clock;
    }

    public Task add(long listId, TaskDraft draft) {
        TodoList list = access.list(listId);
        return tasks.create(list.id(), validation.draft(draft));
    }
    public List<Task> all(long listId) { return tasks.findByList(access.list(listId).id()); }
    public Task get(long id) { return access.task(id); }
    public Task edit(long id, TaskDraft draft) {
        Task task = editable(id);
        Task updated = task.withDetails(validation.draft(draft));
        tasks.update(updated);
        return updated;
    }
    public Task editFields(long id, String title, Priority priority, LocalDate due, boolean changeDue) {
        Task task = editable(id);
        String name = Validation.normalize(title == null ? task.title() : title, 80, "عنوان");
        Priority p = priority == null ? task.priority() : priority;
        if (changeDue) validation.dueDate(due);
        Task updated = task.withDetails(new TaskDraft(name, p, changeDue ? due : task.due()));
        tasks.update(updated);
        return updated;
    }
    private Task editable(long id) {
        Task task = access.task(id);
        if (task.done()) throw new RuleViolation("کار انجام‌شده قابل ویرایش نیست");
        return task;
    }
    public Task changeStatus(long id, boolean done) {
        Task task = access.task(id);
        if (task.done() == done) throw new RuleViolation("وضعیت جدید با وضعیت فعلی یکسان است");
        Task updated = task.withDone(done);
        tasks.update(updated);
        return updated;
    }
    public boolean delete(long id, boolean confirmed) {
        Task task = access.task(id);
        if (!confirmed) return false;
        tasks.delete(task.id());
        return true;
    }
    public List<TodoService.OverdueTask> overdue() {
        long owner = access.user();
        LocalDate today = LocalDate.now(clock);
        return lists.findByOwner(owner).stream()
            .flatMap(l -> tasks.findByList(l.id()).stream()
                .filter(t -> !t.done() && t.due() != null && t.due().isBefore(today))
                .map(t -> new TodoService.OverdueTask(t, l.name())))
            .sorted(Comparator.comparing((TodoService.OverdueTask t) -> t.task().due())
                .thenComparingLong(t -> t.task().id())).toList();
    }
}
