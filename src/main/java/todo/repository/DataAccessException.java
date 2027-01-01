package todo.repository;

/** Storage failure, not an absent record or an empty successful query. */
public class DataAccessException extends todo.model.StorageFailure {
    public DataAccessException(String message) { super(message); }
    public DataAccessException(String message, Throwable cause) { super(message, cause); }
}
