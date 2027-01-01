package todo.repository;

import java.util.*;
import todo.model.TodoList;

/** List persistence. Storage errors throw DataAccessException. */
public interface ListRepository {
    /** Empty only for a successful lookup with no matching ID. */
    Optional<TodoList> findById(long id);
    /** Non-null immutable snapshot ordered by ID; empty when owner has no lists. */
    List<TodoList> findByOwner(long ownerId);
    /** Creates a list with fresh ID for a validated owner/name. */
    TodoList create(long ownerId, String name);
    /** Deletes an existing list; service has checked ownership and emptiness. */
    void delete(long id);
}
