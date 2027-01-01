package todo.repository;

import java.util.Optional;
import todo.model.Account;

/** Account persistence. Storage errors throw DataAccessException. */
public interface AccountRepository {
    /** Exact normalized username; empty only when the query succeeds with no match. */
    Optional<Account> findByUsername(String username);
    /** Persists a new account with a fresh ID; inputs are prevalidated by service. */
    Account create(String username, String passwordHash);
}
