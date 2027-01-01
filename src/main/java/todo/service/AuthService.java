package todo.service;

import todo.model.Account;
import todo.repository.AccountRepository;

public final class AuthService {
    private final AccountRepository accounts;
    private final Session session;
    private final PasswordHasher hasher;

    public AuthService(AccountRepository accounts, Session session, PasswordHasher hasher) {
        this.accounts = accounts;
        this.session = session;
        this.hasher = hasher;
    }

    public void register(String username, String password) {
        if (session.loggedIn()) throw new RuleViolation("ابتدا خارج شوید");
        String name = username == null ? "" : username.strip();
        if (name.isEmpty() || password == null || password.codePointCount(0, password.length()) < 8)
            throw new RuleViolation("نام کاربری الزامی و رمز حداقل ۸ نویسه است");
        if (accounts.findByUsername(name).isPresent()) throw new RuleViolation("نام کاربری تکراری است");
        accounts.create(name, hasher.hash(password));
    }

    public void login(String username, String password) {
        if (session.loggedIn()) throw new RuleViolation("ابتدا خارج شوید");
        Account account = accounts.findByUsername(username == null ? "" : username.strip())
                .orElseThrow(() -> new RuleViolation("نام کاربری یا رمز عبور نادرست است"));
        if (!hasher.matches(password, account.passwordHash()))
            throw new RuleViolation("نام کاربری یا رمز عبور نادرست است");
        session.open(account.id());
    }

    public void logout() { session.close(); }
    public boolean loggedIn() { return session.loggedIn(); }
}
