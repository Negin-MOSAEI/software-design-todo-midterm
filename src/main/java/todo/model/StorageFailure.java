package todo.model;

/** Shared application error: a persistence operation could not complete. */
public class StorageFailure extends RuntimeException {
    public StorageFailure(String message) { super(message); }
    public StorageFailure(String message, Throwable cause) { super(message, cause); }
}
