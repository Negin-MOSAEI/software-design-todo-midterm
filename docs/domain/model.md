# Domain model
Account (entity): id: long, username: String, passwordHash: String.
TodoList (entity): id: long, ownerId: long, name: String.
Task (entity): id: long, listId: long, title: String, priority: Priority, due: LocalDate?, done: boolean.
TaskDraft (value): title, priority, due; validated as a whole before creation/replacement.
Priority (value enum): LOW, MEDIUM, HIGH.
Session: optional account ID, open(long), close(), requireUser(): long.
Account 1 — 0..* TodoList; TodoList 1 — 0..* Task. Task has exactly one Priority and 0..1 due date.
Task.withDetails(TaskDraft): Task; Task.withDone(boolean): Task.
Uniqueness: normalized username globally, normalized list name within owner; repeated task titles allowed.
Entity identity is an immutable ID; dates and priorities are values. No identity is shared across users.
