package todo.repository;

import java.util.*;
import todo.model.Account;

public final class AccountStore implements AccountRepository {
    private final Map<Long, Account> rows = new LinkedHashMap<>();
    private long nextId = 1;

    public Optional<Account> findByUsername(String username) {
        return rows.values().stream().filter(a -> a.username().equals(username)).findFirst();
    }

    public Account create(String username, String passwordHash) {
        Account account = new Account(nextId++, username, passwordHash);
        rows.put(account.id(), account);
        return account;
    }
}
