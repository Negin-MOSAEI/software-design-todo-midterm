package todo.repository;

import java.util.*;
import todo.model.*;

/** Task persistence. Storage errors throw DataAccessException. */
public interface TaskRepository {
    /** Empty only for a successful lookup with no matching ID. */
    Optional<Task> findById(long id);
    /** Non-null immutable snapshot ordered by ID; empty when list has no tasks. */
    List<Task> findByList(long listId);
    /** Creates an unfinished task with fresh ID from validated inputs. */
    Task create(long listId, TaskDraft draft);
    /** Replaces existing task by ID. Must not insert a missing ID. */
    void update(Task task);
    /** Deletes existing task; service has checked ownership and confirmation. */
    void delete(long id);
}
