package todo.service;

import todo.model.*;
import todo.repository.*;
import java.util.List;

/** List use cases, including remaining-task count and safe removal. */
public final class ListService {
    private final ListRepository lists;
    private final TaskRepository tasks;
    private final Ownership access;

    public ListService(ListRepository lists, TaskRepository tasks, Session session) {
        this.lists = lists;
        this.tasks = tasks;
        this.access = new Ownership(session, lists, tasks);
    }

    public TodoList create(String name) {
        long owner = access.user();
        String normalized = Validation.normalize(name, 40, "نام فهرست");
        if (lists.findByOwner(owner).stream().anyMatch(l -> l.name().equals(normalized)))
            throw new RuleViolation("نام فهرست تکراری است");
        return lists.create(owner, normalized);
    }
    public List<TodoService.ListSummary> all() {
        long owner = access.user();
        return lists.findByOwner(owner).stream().map(l -> new TodoService.ListSummary(l.id(), l.name(),
            tasks.findByList(l.id()).stream().filter(t -> !t.done()).count())).toList();
    }
    public void delete(long id) {
        TodoList list = access.list(id);
        if (!tasks.findByList(list.id()).isEmpty()) throw new RuleViolation("فهرست خالی نیست");
        lists.delete(list.id());
    }
}
