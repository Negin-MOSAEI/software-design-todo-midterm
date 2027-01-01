package todo.service;

import todo.model.*;
import java.time.LocalDate;
import java.util.List;

/** Stable facade for CLI; delegates to cohesive use-case services. */
public final class TodoService {
    public record ListSummary(long id, String name, long remaining) {}
    public record OverdueTask(Task task, String listName) {}
    private final ListService lists;
    private final TaskService tasks;

    public TodoService(ListService lists, TaskService tasks) {
        this.lists = lists;
        this.tasks = tasks;
    }
    public TodoList createList(String name) { return lists.create(name); }
    public List<ListSummary> listLists() { return lists.all(); }
    public void deleteList(long id) { lists.delete(id); }
    public Task addTask(long listId, TaskDraft draft) { return tasks.add(listId, draft); }
    public List<Task> listTasks(long listId) { return tasks.all(listId); }
    public Task getTask(long id) { return tasks.get(id); }
    public Task editTask(long id, TaskDraft draft) { return tasks.edit(id, draft); }
    public Task editFields(long id, String title, Priority priority, LocalDate due, boolean changeDue) {
        return tasks.editFields(id, title, priority, due, changeDue);
    }
    public Task changeStatus(long id, boolean done) { return tasks.changeStatus(id, done); }
    public boolean deleteTask(long id, boolean confirmed) { return tasks.delete(id, confirmed); }
    public List<OverdueTask> overdue() { return tasks.overdue(); }
}
