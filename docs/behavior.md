# Behavior equivalence (initial vs final)

Both versions compiled with javac --release 17 and ran BehaviorTest. The same 59 assertions passed in each. The final version additionally checks the repository failure contract. See baseline-tests.txt and final-tests.txt; the initial Git tag is v0.1-initial.

| Story | Tested observable outcome | Initial | Final |
|---|---|---|---|
| 1 | Invalid/duplicate rejected; normalized username; hash stored | PASS | PASS |
| 2 | Wrong password stays guest; valid opens session | PASS | PASS |
| 3 | Logout denies all nine member operations | PASS | PASS |
| 4 | Boundaries 1/40; duplicate per owner; normalization | PASS | PASS |
| 5 | Empty list collection; zero and updated counts | PASS | PASS |
| 6 | Empty deletion; missing and nonempty (even done-only) rejected | PASS | PASS |
| 7 | Bounds, priority, dates, duplicates, unique ID, initial state | PASS | PASS |
| 8 | Empty list, own task contents, missing/foreign rejected | PASS | PASS |
| 9 | Valid edit, remove due, atomic invalid edits, completed blocked | PASS | PASS |
| 10 | Complete/reopen, same-state refusal, refreshed count | PASS | PASS |
| 11 | Cancel retains; both states deletable; foreign blocked | PASS | PASS |
| 12 | Fixed clock, today excluded, done and no due excluded, ordering | PASS | PASS |

Cross-user tests verify foreign list/task operations all reject without changing Alice's data; Bob can use the same list name. Final additional test simulates storage outage and confirms no empty success is returned.
