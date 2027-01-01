package todo.repository;

import java.util.*;
import todo.model.*;

public final class TaskStore {
    private final Map<Long, Task> rows = new LinkedHashMap<>();
    private long nextId = 1;

    public Optional<Task> findById(long id) { return Optional.ofNullable(rows.get(id)); }

    public List<Task> findByList(long listId) {
        return rows.values().stream().filter(t -> t.listId() == listId).toList();
    }

    public Task create(long listId, TaskDraft draft) {
        Task task = new Task(nextId++, listId, draft.title(), draft.priority(), draft.due(), false);
        rows.put(task.id(), task);
        return task;
    }

    public void update(Task task) { rows.put(task.id(), task); }
    public void delete(long id) { rows.remove(id); }
}
