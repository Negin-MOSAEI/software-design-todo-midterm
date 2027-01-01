package todo.model;

import java.time.LocalDate;

public record Task(long id, long listId, String title, Priority priority, LocalDate due, boolean done) {
    public Task withDetails(TaskDraft draft) {
        return new Task(id, listId, draft.title(), draft.priority(), draft.due(), done);
    }

    public Task withDone(boolean status) {
        return new Task(id, listId, title, priority, due, status);
    }
}
