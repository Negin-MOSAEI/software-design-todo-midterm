# Layered architecture and contracts

Dependencies: CLI -> application services -> repository interfaces + domain; in-memory stores implement the interfaces. Main is the composition root and is the only production code responsible for selecting concrete storage. CLI never accesses a store or collection; it parses input, asks confirmation and renders service output.

| Story | CLI responsibility | Service responsibility | Repository responsibility |
|---|---|---|---|
| 1 | Read username/password, feedback | AuthService: normalize, validate, unique, hash | AccountRepository.findByUsername/create |
| 2 | Read credentials, feedback | AuthService: verify hash, open Session | AccountRepository.findByUsername |
| 3 | Receive logout | AuthService closes Session | None |
| 4 | Read name | ListService: login, bounds, uniqueness | ListRepository.findByOwner/create |
| 5 | Display ID/name/count; empty message | ListService counts unfinished tasks for own lists | ListRepository.findByOwner; TaskRepository.findByList |
| 6 | Read ID, display result | ListService: ownership and empty check | ListRepository.findById/delete; TaskRepository.findByList |
| 7 | Parse ID/title/priority/date | TaskService: ownership, validate fields | ListRepository.findById; TaskRepository.create |
| 8 | Read list ID and render rows | TaskService: ownership | ListRepository.findById; TaskRepository.findByList |
| 9 | Read ID; show current values; parse edits | TaskService: own unfinished task, validate all changes before update | TaskRepository.findById/update; ListRepository.findById |
| 10 | Parse desired status | TaskService: owner, reject unchanged status | TaskRepository.findById/update; ListRepository.findById |
| 11 | Read ID, display task, request y/N | TaskService: verify owner, honor confirmation | TaskRepository.findById/delete; ListRepository.findById |
| 12 | Display overdue task + list name | TaskService: filter, sort due then ID | ListRepository.findByOwner; TaskRepository.findByList |

## Repository contracts
In each method, a storage failure throws DataAccessException. A successful findById/findByUsername query returns Optional.empty only on absence; a collection query returns an empty immutable list only on successful absence, never null. Records are immutable, so results cannot mutate storage indirectly. Write inputs are prevalidated by services. This is a single-threaded CLI; concurrent uniqueness and cross-repository transactions are out of scope.

- AccountRepository.findByUsername(String): Optional<Account>; exact normalized match. create(String,String): Account; allocate fresh ID, store username and hash.
- ListRepository.findById(long): Optional<TodoList>; findByOwner(long): List<TodoList>, ID order; create(long,String): TodoList, fresh ID; delete(long): void, existing row required.
- TaskRepository.findById(long): Optional<Task>; findByList(long): List<Task>, ID order; create(long,TaskDraft): Task, fresh ID and unfinished; update(Task): void, existing ID required; delete(long): void, existing ID required.
- Memory implementations: AccountStore, ListStore, TaskStore use separate LinkedHashMaps and monotonic counters. Missing write target raises DataAccessException. A storage error is not reported as "not found".

## SOLID
- SRP: AuthService handles account/session; ListService list use cases; TaskService tasks; Ownership access checks; Validation rules; CLI presentation; stores data; Main composition.
- OCP: an alternative repository implementation can be supplied without changing use-case logic.
- LSP: each store obeys its interface's empty-result, immutable result and write semantics; a failing substitute must throw DataAccessException (tested).
- ISP: separate account/list/task interfaces; consumers are not required to implement a generic all-entity repository.
- DIP: services depend on repository interfaces supplied by constructors. Clock is injected to test time-dependent rules. Main wires implementations.
- Facade: TodoService keeps the initial public behavior while delegating to focused services.

## Design decisions
- Java 17 or newer; no third-party dependencies. Data disappears on process exit, as required.
- User/list names use case-sensitive exact matching after String.strip; task titles may repeat.
- Passwords are salted PBKDF2-HMAC-SHA256 (210,000 iterations), not plaintext. The CLI reads password from standard input (may echo).
- Date input is strict YYYY-MM-DD; LocalDate/Clock make today and sorting deterministic. Edits may retain an existing overdue deadline if that field is not changed; newly assigned deadlines must be today or later.
- Domain entities are immutable records. All new values are validated prior to replace; deletion never cascades. Ownership is established via parent list ID; foreign and missing IDs return the same Persian message.
- Account creation does not automatically log in. IDs are numeric and unique within each entity kind.
