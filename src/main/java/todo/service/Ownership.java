package todo.service;

import todo.model.*;
import todo.repository.*;

/** Single location for access checks and indistinguishable not-found messages. */
final class Ownership {
    private final Session session;
    private final ListRepository lists;
    private final TaskRepository tasks;

    Ownership(Session session, ListRepository lists, TaskRepository tasks) {
        this.session = session;
        this.lists = lists;
        this.tasks = tasks;
    }
    long user() { return session.requireUser(); }
    TodoList list(long id) {
        long owner = user();
        return lists.findById(id).filter(l -> l.ownerId() == owner)
            .orElseThrow(() -> new RuleViolation("مورد یافت نشد"));
    }
    Task task(long id) {
        user();
        Task task = tasks.findById(id).orElseThrow(() -> new RuleViolation("مورد یافت نشد"));
        list(task.listId());
        return task;
    }
}
