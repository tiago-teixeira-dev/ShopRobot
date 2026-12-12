# [USAC01] Populate the Event Table

* **Priority:** P1
* **Story Points:** Size S (estimate 3 h: DEV 2.5 h + QA 0.5 h)
* **Spent:** 1.9 h = DEV 1.4 h (#405 0.2 h, #406 0.5 h, #407 0.5 h, #408 0.2 h) + QA 0.5 h (#409)
* **Issue:** #404 (sub-issues #405 to #409; #409 is the QA, by Carlos Pires)
* **Module / Component:** ARQCP / Robot control application (C and RV32IM assembly for Linux)
* **Status:** Done (QA #409 by Carlos Pires on 2026-12-11: Passed)

---

## 👤 User Story Description

**As a** Maintenance Operator  
**I want** one table with every event that can happen to a robot during a trip, each with a clean name  
**So that** every step of a simulated trip can refer to an event by its number

The robot control application keeps one table of events (§5.2.6.1): "Nothing", "Crash", "Delay", "Flat tire", "Hardware failure", "Out-of-service elevator" and the other events the team defines. Each event is referred to by its position in the table. The step event tables of USAC02 keep only that position (16 most significant bits of each entry), and USAC08 and USAC09 read the name with `get_event`.

The table is a global variable defined in an assembly file, with room for 50 events. It is filled with the Sprint 2 function `insert_event`, and every name is cleaned with `trim_string` before it is stored.

**Source:** Project statement V3, §5.2.6.1, §7.4.2.1, USAC01; issue #404.

---

## 💬 Customer Specifications & Clarifications

* Events of the statement (§5.2.6.1, Figure 8): Nothing, Crash, Delay, Flat tire, Hardware failure, Out-of-service elevator.
* Issue #404: global variable in a `.s` file with room for 50 events, filled with `insert_event`, every name trimmed with `trim_string`.
* No forum answers registered yet. Add here each answer from the teachers, with its date.

### Assumptions (to be confirmed with the team / forum)

| ID | Assumption | Reason |
| :--- | :--- | :--- |
| A1 | Indexes: 0 Nothing, 1 Crash, 2 Delay, 3 Flat tire, 4 Hardware failure, 5 Out-of-service elevator, 6 Obstacle, 7 Order not ready, 8 Customer not at the spot, 9 Elevator full. | 0 to 5 are the events of Figure 8, in its order; 6 to 9 are the events of the team. Agreed with USAC02 (Carlos Pires), whose constants are in `src/step_events.h`. |
| A2 | The 10 events are written in the code (`load_event_table`), not read from a file. | The statement gives no events file; the step event tables (USAC02) are also written in the code. |
| A3 | A name that is empty after `trim_string` (for example only spaces) is not an event and is refused. | An empty name cannot be shown in a trip. |
| A4 | `trim_string` only removes spaces (character 32), as written in Sprint 2. | It is the Sprint 2 function the issue asks for; tabs are not expected in the names. |

---

## ✅ Acceptance Criteria

* **AC1 - Every event, room for 50:** Given I am a Maintenance Operator, When I list the event table, Then it has every event that can happen to a robot during a trip, at least the six events of the statement, and room for 50 events.
* **AC2 - Trimmed names:** Given I am a Maintenance Operator and an event name with spaces at the start, at the end or several spaces between words, When it is stored in the table, Then its name has no extra spaces.

---

## 🚦 Definition of Ready (DoR)

* **Clear User Story:** As a / I want / So that, persona Maintenance Operator.
* **Acceptance Criteria Defined:** AC1 and AC2, copied from the issue.
* **Dependencies Identified:** none upstream besides Sprint 2 (`insert_event`, `get_event`, `trim_string`); the indexes are agreed with USAC02 (A1).
* **Inputs/Outputs Mapped:** see below.
* **Estimation Complete:** sub-issues #405 to #409 (3 h).

---

## 🔒 Non-Functional Requirements

* C and RV32IM assembly for Linux, RISC-V calling convention (§5.2.2).
* The table is a global variable of `src/event_table.s` (`.bss`, 50 pointers of 4 bytes).
* Every name is a copy in dynamic memory (`malloc`), freed by `free_event_table` (§7.4.2.1).
* Sprint 2 assembly functions used (§7.4.2.1): `insert_event` (fill), `trim_string` (clean), `get_event` (read).
* C unit tests (Unity), written first (§5.2.2), behind the feature flag `FEATURE_EVENT_TABLE` until the code was done.

---

## 🔗 Found Out Dependencies

### Upstream (required before starting)

* **NFR12** (Sprint 2): `insert_event`, `get_event` (Gonçalo Leite), `trim_string` (Tiago Teixeira).
* **#480** (Tiago Teixeira): robot control application menu, where option 9 was added.

### Downstream (impacted by this story)

* **USAC02** (Carlos Pires): its entries keep the index of an event of this table (A1).
* **USAC07** (Gonçalo Leite): links each step to a step event table.
* **USAC08** (João Teixeira) and **USAC09** (Tiago Teixeira): show the name of an event with `get_event`. Option 7 of the menu (USAC09) now uses `event_table`; `app/trip_sim_main.c` and `app/trip_replay_main.c` still keep their own copy until they are linked to the menu.

---

## 📥 Input & Output Data

### Input

None from the user: the events are defined in `load_event_table` (`src/events.c`). Other code can add an event with `add_event(name)`.

### Output (option 9 of the robot control application)

```
=== Robot Control App ===
...
9) List the events (USAC01)
0) Exit
Option (0 to 9): 9
Event table (10 of 50):
0 - Nothing
1 - Crash
2 - Delay
3 - Flat tire
4 - Hardware failure
5 - Out-of-service elevator
6 - Obstacle
7 - Order not ready
8 - Customer not at the spot
9 - Elevator full
```

With `FEATURE_EVENT_TABLE 0` (`src/config.h`) option 9 prints "This feature is not available yet."

---

## 🧱 Design

```asm
# src/event_table.s
    .section .bss
    .globl  event_table
event_table:  .space TABLE_SIZE * 4     # char *event_table[50]
    .globl  event_count
event_count:  .space 4                  # int event_count (next free entry)
```

| Function (`src/events.c`) | Responsibility |
| :--- | :--- |
| `add_event(name)` | Copies the name (`malloc` + `strcpy`), cleans it with `trim_string`, saves it with `insert_event(event_table, 50, &event_count, copy)`. Frees the copy and returns 0 if the name is `NULL`, empty or the table is full. |
| `load_event_table()` | Empties the table and adds the 10 events of A1 in order; all or nothing. |
| `free_event_table()` | Frees every name, sets the entries to `NULL` and `event_count` to 0. |
| `print_event_table(out)` | One line `index - name` per event, read with `get_event`. |
| `show_event_table_from_console(out)` | Console option: loads the table if it is empty and prints it with its size. |

![Sequence diagram](./sequence-diagram.svg)

### Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| D1 | `event_count` is passed as the `index` of `insert_event`. | The Sprint 2 function already saves in the next free entry, moves the index and refuses a 51st event. |
| D2 | The table keeps a copy of every name in dynamic memory. | `trim_string` changes the string, and a text like `"Crash"` in the code cannot be changed; the copy also makes the table independent of the caller's buffer (§7.4.2.1). |
| D3 | `load_event_table` empties the table first. | Loading twice (option 9 and option 7) does not add the events twice. |
| D4 | The table is not part of `AppState`; `app_state_free` calls `free_event_table`. | The issue asks for a global variable in a `.s` file; the menu frees it when it ends. |
| D5 | Tests and menu option behind `FEATURE_EVENT_TABLE` (now 1). | DoD: no failing tests in `main` while the code of #406 and #407 was not done. |

---

## ⚠️ Edge Cases

* 51st event: `insert_event` returns 0, the copy is freed and the table is not changed.
* `NULL`, `""` or only spaces: refused, nothing is stored.
* No memory for a copy: `add_event` returns 0; `load_event_table` empties the table and the option prints "The event table could not be prepared."
* `free_event_table` twice or on an empty table: does nothing.
* `print_event_table(NULL)`: returns 0.

---

## 🧪 Functional Tests / Validation

| Scenario | Steps | Expected result |
| :--- | :--- | :--- |
| TC-01 (AC1) | `make app`, option 9 | "Event table (10 of 50):" and the 10 events, with the six of the statement at 0 to 5 |
| TC-02 (AC1) | Add events until the table is full (test) | 50 events accepted, the 51st refused |
| TC-03 (AC2) | Add `"   Flat    tire  "` (test) | Stored as `"Flat tire"` |
| TC-04 | Option 9, then 0 | The names are freed when the menu ends |

### Automated tests (`tests/test_events.c`, 11 tests, and 1 in `tests/test_menu.c`)

| Test | Checks |
| :--- | :--- |
| `test_events_load_puts_every_event_at_its_index` | AC1: the 10 events at the indexes of `step_events.h`, the rest free |
| `test_events_load_twice_keeps_one_copy` | D3 |
| `test_events_table_has_room_for_50_events` | AC1: 50 events, the 51st refused, nothing changed |
| `test_events_name_is_trimmed` | AC2: `"   Flat    tire  "` → `"Flat tire"`, the original not changed |
| `test_events_clean_name_is_kept` | AC2: a clean name is kept |
| `test_events_name_is_a_copy` | D2 |
| `test_events_invalid_names_are_refused` | `NULL`, `""`, only spaces (A3) |
| `test_events_free_empties_the_table` | Every entry `NULL`, count 0, second free |
| `test_events_print_lists_every_event` | `index - name` lines |
| `test_events_print_empty_table_or_null_output` | Empty table, `NULL` output |
| `test_events_console_loads_and_lists_the_table` | Console option |
| `test_menu_option_9_lists_the_events` | Option 9 of the menu; `app_state_free` empties the table |

Result in the class VM (2026-12-11): **269 tests, 0 failures**, no warnings from the code of this story (`-Wall -Wextra -fanalyzer`). With `FEATURE_EVENT_TABLE 0`: 257 tests, 0 failures.

### How to run

In the class VM, from the `ARQCP` folder:

```
make clean && make run
make app
```

---

## 🧪 QA & Test Documentation

See [qa-readme.md](./qa-readme.md) (#409, Carlos Pires).

---

## 🧩 Related Modules & Classes

* New: `src/event_table.s`, `src/events.h`, `src/events.c`, `tests/test_events.c`
* Changed: `src/config.h` (`FEATURE_EVENT_TABLE`), `tests/main.c`, `src/menu.h` and `src/menu.c` (option 9, option 7 uses `event_table`, `AppState` without its own event table), `tests/test_menu.c`, `doc/ARQCP-MENU/readme.md`
* Sprint 2 assembly used: `insert_event.s`, `get_event.s`, `trim_string.s`
* Used by: USAC02 (indexes), USAC09 (option 7 of the menu)

---

## 🤖 Generative AI Use

* **Tool:** Claude (Claude Code).
* **Purpose:** the tests, the C and assembly code, the link to the menu and this documentation of USAC01 were written with Claude Code and explained to the author. The author agreed the event indexes with USAC02, ran the tests in the class VM, reviewed the code and is able to explain it. See the [AI usage log](../ai-usage-log.md).

---

### 🏁 Definition of Done (DoD)

* [x] **Acceptance Criteria verified** by someone other than the author (`qa-readme.md`, #409, Carlos Pires: Passed).
* [x] **C unit tests written first** (#405) and passing (`make run` in the class VM), no failing tests in `main`; unfinished code was behind `FEATURE_EVENT_TABLE`.
* [x] **C and RV32IM assembly for Linux**, RISC-V calling convention (§5.2.2).
* [x] **Every array dynamically allocated and freed** (§7.4.2.1): the names (`malloc` / `free_event_table`).
* [x] **Sprint 2 assembly functions used** (`insert_event`, `trim_string`, `get_event`).
* [x] **Console input refuses wrong input** (§5.2.3): the menu refuses text, numbers out of 0 to 9 and empty lines.
* [x] **Event table defined as a global variable in a `.s` file**, with room for 50 events, filled with `insert_event` and `trim_string`.
* [x] **`readme.md` and `qa-readme.md` complete**.
* [x] **Assigned Work table** in `doc/readme.md` updated (DEV).
* [x] **Available from the robot control application menu** (option 9).
* [x] **Images and figures in SVG** (NFR05): `sequence-diagram.svg`.
* [x] **Estimate (h) and Spent (h)** filled in the story and its sub-issues (3 h estimated, 1.9 h spent).
