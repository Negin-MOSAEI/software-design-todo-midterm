# Domain stories

Actors: Guest, Member. Work objects: Account, Session, TodoList, Task, TaskDraft, Confirmation. Each row is a numbered domain story (the actor performs an activity on a work object). Alternative scenarios are explicitly separated.

| # | Main story (numbered activities) | Alternative path |
|---|---|---|
| 1 | Guest → 1. enter credentials → Account; System → 2. trim username, validate and hash secret → Account; System → 3. register Account | 2a. invalid input / username occupied → reject, no account |
| 2 | Guest → 1. submit credentials → Account; System → 2. verify hash; System → 3. open Session | 2a. invalid credentials → remain Guest |
| 3 | Member → 1. request logout → Session; System → 2. close Session | 2a. guest → no session to close |
| 4 | Member → 1. enter list name → TodoList; System → 2. trim, validate uniqueness; System → 3. create list | 2a. invalid/duplicate → reject |
| 5 | Member → 1. request lists; System → 2. find own TodoLists; System → 3. count unfinished Tasks and show | 2a. no lists → empty message |
| 6 | Member → 1. select list by ID; System → 2. check ownership and no Tasks; System → 3. remove TodoList | 2a. missing/foreign → not found; 2b. any task → reject |
| 7 | Member → 1. select list and supply TaskDraft; System → 2. check owner and draft; System → 3. create unfinished Task | 2a. missing/foreign; 2b. invalid draft → reject |
| 8 | Member → 1. select list; System → 2. check ownership; System → 3. show Tasks incl. due/status | 2a. missing/foreign → not found; 3a. empty → empty message |
| 9 | Member → 1. select Task and propose edits; System → 2. check owner, unfinished, validate proposed fields; System → 3. replace Task | 2a. missing/foreign; 2b. completed; 2c. invalid edit → no mutation |
| 10 | Member → 1. select Task and desired status; System → 2. check owner and different status; System → 3. replace status | 2a. missing/foreign; 2b. same status → reject |
| 11 | Member → 1. select Task; System → 2. check owner; Member → 3. answer Confirmation; System → 4. delete Task | 2a. missing/foreign; 3a. decline → retain Task |
| 12 | Member → 1. request overdue Tasks; System → 2. find own unfinished Tasks with due date before today; System → 3. sort by due date and ID, show list name | 2a. no overdue tasks → empty message |

Shared alternative 4–12 (before step 1): Guest attempts operation → System requires login → no change.
