package todo.repository;

import java.util.*;
import todo.model.TodoList;

public final class ListStore {
    private final Map<Long, TodoList> rows = new LinkedHashMap<>();
    private long nextId = 1;

    public Optional<TodoList> findById(long id) { return Optional.ofNullable(rows.get(id)); }

    public List<TodoList> findByOwner(long ownerId) {
        return rows.values().stream().filter(l -> l.ownerId() == ownerId).toList();
    }

    public TodoList create(long ownerId, String name) {
        TodoList list = new TodoList(nextId++, ownerId, name);
        rows.put(list.id(), list);
        return list;
    }

    public void delete(long id) { rows.remove(id); }
}
