# To Do List - Software Design Midterm

**Student:** Negin Mosaei  
Amirkabir University of Technology — Principles of Software Design

Java 17+ command-line application with in-memory storage. This project implements all twelve user stories from the assignment.

## Run

Requires JDK 17 or newer. No Maven, external library, database or network is needed.

On macOS/Linux:

```sh
./run.sh
./test.sh
```

On Windows PowerShell:

```powershell
New-Item -ItemType Directory -Force out/main
$src = Get-ChildItem src/main/java -Recurse -Filter *.java | ForEach-Object FullName
javac --release 17 -encoding UTF-8 -d out/main $src
java -cp out/main todo.Main
```

Register, log in, create a list, add a task, and use the numbered Persian menu. Enter the displayed IDs. Priorities: 1 low, 2 medium, 3 high; Gregorian due date YYYY-MM-DD or blank. Edit: blank keeps current field, "-" removes due date. Delete: y confirms; every other input cancels. 0 exits. All data in RAM is discarded upon exit.

## Structure

- `src/main/java/todo/model`: entities, value types and shared error.
- `src/main/java/todo/repository`: repository interfaces and in-memory adapters.
- `src/main/java/todo/service`: use cases, session, ownership, validation, password hashing.
- `src/main/java/todo/cli`: interactive console interface.
- `src/main/java/todo/Main.java`: dependency wiring.
- `src/test/java/todo/BehaviorTest.java`: no-dependency acceptance test suite.
- `docs/domain`: domain model and separate numbered story diagrams.
- `docs/uml`: all requested UML source diagrams plus sequence.
- `docs/architecture.md`: responsibilities, repository contracts, SOLID.
- `docs/behavior.md`: before/after acceptance behavior.
- `docs/report.pdf`: final report.

## Versions

The initial implementation is retained on `stage/initial` (also tagged `v0.1-initial` in the local Git history). Inspect it via `git show stage/initial` or create a separate worktree with `git worktree add ../todo-initial origin/stage/initial`, then run its tests. The final version preserves 59 acceptance checks and adds a data-access failure test. Dates are tested with a controllable Clock, never by changing the system date.

The final version uses constructor injection, repository ports, domain records and focused services. See the report for assumptions and the design rationale.
