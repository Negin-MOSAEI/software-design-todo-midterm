package todo.service;

public final class Session {
    private Long userId;

    public boolean loggedIn() { return userId != null; }
    public void open(long id) { userId = id; }
    public void close() { userId = null; }
    public long requireUser() {
        if (userId == null) throw new RuleViolation("ابتدا وارد حساب شوید");
        return userId;
    }
}
