# [USAC02] Populate the Step Event tables

* **Priority:** P1
* **Story Points:** Size S (4.5 h: DEV 4 h + QA 0.5 h)
* **Issue:** #410 (sub-issues #411 to #415; #415 is the QA)
* **Module / Component:** ARQCP / Robot control application (C and RV32IM assembly for Linux)
* **Status:** Done (DEV #411 to #414; QA #415 passed by Gonçalo Leite on 10/12/2026, see [qa-readme.md](./qa-readme.md)); only the menu option is still open, because the step event tables are used when option 5 (USAC07) is linked

---

## 👤 User Story Description

**As a** Maintenance Operator  
**I want** a table of the 16 events that can happen in each type of step of a trip, with their penalty in minutes  
**So that** each step of a simulated trip can draw a realistic event

A trip has four types of step: moving to a place, pausing at a shop to collect the order items, stopping at the delivery spot to deliver them, and changing level by elevator. Each step type has a step event table with an identifier, a description and 16 entries. An entry holds the index of an event of the global event table (USAC01) in its 16 most significant bits and a penalty in its 16 least significant bits (§5.2.6.3). In USAC08, `get_rnd_value` gives a number from 0 to 15 that chooses one of the 16 entries, so an event that fills more entries is more likely.

**Source:** Project statement V3, §5.2.6.1 to §5.2.6.4, §7.4.2.1, USAC02.

---

## 💬 Customer Specifications & Clarifications

* "consider minutes as time unit" (USAC02 statement): the penalty is in minutes.
* Penalty (§5.2.6.3): zero is no penalty, a value below zero immobilises the robot (it cannot go on), a value above zero is extra battery use.
* No forum answers registered yet. Add here each answer from the teachers, with its date.

### Assumptions (to be confirmed with the team / forum)

| ID | Assumption | Reason |
| :--- | :--- | :--- |
| A1 | Indexes of the event table (USAC01): 0 Nothing, 1 Crash, 2 Delay, 3 Flat tire, 4 Hardware failure, 5 Out-of-service elevator, 6 Obstacle, 7 Order not ready, 8 Customer not at the spot, 9 Elevator full. | 0 to 5 are the events of Figure 8; 6 to 9 are events of the team. Agreed with USAC01 (Gonçalo Leite). The indexes are constants in `step_events.h`, so a change only touches that file. |
| A2 | A positive penalty is the number of extra minutes of the step; USAC08 turns those minutes into battery use. | "a value greater than zero specifies additional battery consumption" + "consider minutes as time unit". |
| A3 | Every immobilising event has penalty -1 (`0xFFFF`), as in Figure 9. | Only the sign matters: the robot cannot go on. |
| A4 | Crash and Flat tire only happen while moving. Hardware failure can happen in any step. | A stopped robot does not crash nor get a flat tire. |
| A5 | An out-of-service elevator does not immobilise the robot: it waits for another elevator (+15 min). | The robot itself is not damaged; the extra time can still lead to "Return to Robot Base Station" in USAC08 if the battery gets low. |

---

## ✅ Acceptance Criteria

* **AC1 - Table contents:** Given I am a Maintenance Operator, When I look at a step event table, Then it has an identifier, a description and 16 entries, each with an event of the event table and its penalty in minutes.
* **AC2 - One table per step type:** Given I am a Maintenance Operator, When the step event tables are loaded, Then there is at least one table for moving, for pausing at a shop, for stopping at the delivery spot and for changing level by elevator.
* **AC3 - All the events of each step type:** Given I am a Maintenance Operator and a step type, When I look at its table, Then it has every event that can happen in that type of step.
* **AC4 - Full tables:** Given I am a Maintenance Operator, When the tables are loaded, Then all 16 entries of every table are filled.

---

## 🚦 Definition of Ready (DoR)

* **Clear User Story:** As a / I want / So that, persona Maintenance Operator.
* **Acceptance Criteria Defined:** AC1 to AC4, copied from the issue.
* **Dependencies Identified:** USAC01 (only the event indexes, A1); Sprint 2 functions `insert_step_event`, `get_step_event`, `get_event`.
* **Inputs/Outputs Mapped:** see below.
* **Estimation Complete:** sub-issues #411 to #415 (4.5 h).

---

## 🔒 Non-Functional Requirements

* C and RV32IM assembly for Linux, RISC-V calling convention (§5.2.2).
* Every array dynamically allocated and freed when no longer used (§7.4.2.1): the array of tables (`calloc`) and the 16 entries of each table (`malloc`), freed by `free_step_event_tables`.
* Sprint 2 assembly functions used (§7.4.2.1): `insert_step_event` (fill), `get_step_event` (read), `get_event` (event name).
* C unit tests (Unity), written first (§5.2.2).

---

## 🔗 Found Out Dependencies

### Upstream (required before starting)

* **USAC01** (Gonçalo Leite): event table. Only the indexes are needed (A1); the names are read with `get_event` when the tables are listed.
* **NFR12** (Sprint 2): `insert_step_event`, `get_step_event`, `get_event`.

### Downstream (impacted by this story)

* **USAC07** (Gonçalo Leite): links each route step to the table of its type with `find_step_event_table`.
* **USAC08** (João Teixeira): draws an entry with `get_rnd_value` and reads it with `get_step_event(table->events, STEP_EVENTS_SIZE, rnd, &event, &penalty)`.
* **USAC09** (Tiago Teixeira): shows the event name and penalty of a step.

---

## 📥 Input & Output Data

### Input

None from the user: the events and penalties of each table are defined in `step_events.c` (one `fill_*` function per step type).

### Tables

| Id | Step type | Entries (event × number of entries, penalty) |
| :--- | :--- | :--- |
| 1 | Moving to a place (`STEP_TABLE_MOVING`) | Nothing ×8 (0); Delay ×2 (+5) and ×1 (+10); Obstacle ×2 (+3); Crash ×1 (-1); Flat tire ×1 (-1); Hardware failure ×1 (-1) |
| 2 | Pausing at a shop to collect order items (`STEP_TABLE_PAUSING`) | Nothing ×9 (0); Order not ready ×2 (+10) and ×1 (+15); Delay ×3 (+5); Hardware failure ×1 (-1) |
| 3 | Stopping at the delivery spot to deliver order items (`STEP_TABLE_STOPPING`) | Nothing ×10 (0); Customer not at the spot ×1 (+5) and ×2 (+10); Delay ×2 (+5); Hardware failure ×1 (-1) |
| 4 | Changing level by elevator (`STEP_TABLE_CHANGING`) | Nothing ×8 (0); Elevator full ×3 (+5); Delay ×2 (+5); Out-of-service elevator ×2 (+15); Hardware failure ×1 (-1) |

Probability of an event = entries / 16. For example, a moving step has 8/16 = 50 % of no event and 3/16 ≈ 19 % of being immobilised.

### Output (console option of the robot control application)

```
Step event table 1 - Moving to a place (16 entries)
 # | entry      | event                    | penalty
 0 | 0x00000000 | Nothing                  | 0 (no penalty)
 ...
 8 | 0x00020005 | Delay                    | +5 min
10 | 0x0002000A | Delay                    | +10 min
11 | 0x00060003 | Obstacle                 | +3 min
13 | 0x0001FFFF | Crash                    | -1 (immobilised)
14 | 0x0003FFFF | Flat tire                | -1 (immobilised)
15 | 0x0004FFFF | Hardware failure         | -1 (immobilised)
```

---

## 🧱 Design

```c
typedef enum { STEP_TABLE_MOVING, STEP_TABLE_PAUSING,
               STEP_TABLE_STOPPING, STEP_TABLE_CHANGING } StepTableType;

typedef struct {
    int id;                    /* identifier */
    StepTableType type;        /* step type */
    const char *description;   /* description */
    int *events;               /* 16 entries in dynamic memory: event << 16 | penalty */
    int count;                 /* filled entries = next free entry for insert_step_event */
} StepEventTable;
```

| Function | Responsibility |
| :--- | :--- |
| `create_step_event_tables(&n)` | `calloc` of the 4 tables, `malloc` of 16 entries each, fills them; checks that every table has 16 entries (AC4). Frees everything and returns `NULL` on failure. |
| `add_step_events(t, event, penalty, times)` | Calls `insert_step_event` `times` times; returns 0 when the table is full. |
| `find_step_event_table(tables, n, type)` | Table of a step type (for USAC07). |
| `count_step_event(t, event)` | Entries that hold an event, read with `get_step_event` (tests of AC3). |
| `format_step_event(...)` | One entry as text: `get_step_event` + `get_event` (name). |
| `print_step_event_tables(...)` / `show_step_event_tables(...)` | Console listing; `show_` creates, prints and frees (menu option). |

### Sequence diagram

![Sequence diagram of USAC02](./sequence-diagram.svg)

Source: [sequence-diagram.puml](./sequence-diagram.puml)

### Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| D1 | The tables are filled by code (`add_step_events(t, EVENT_DELAY, 5, 2)`), not from a file and not from a static array. | Easy to read ("2 entries of Delay +5"); no constant arrays, so every array of the story is in dynamic memory (§7.4.2.1). |
| D2 | `count` of the table is passed as the `index` of `insert_step_event`. | The Sprint 2 function already moves the index to the next free entry and refuses a 17th entry. |
| D3 | `StepTableType` (and not `StepType`) for the step type of a table. | `StepType` is already planned in USAC09 for the steps of a trip log; a different name avoids a clash. |
| D4 | The event names are not copied into the tables; the listing reads them with `get_event` from the event table of USAC01. | One place for the names; an index outside the event table is shown as "Unknown event N". |
| D5 | No feature flag inside the module: the code is complete. The menu option must be behind a flag until the robot control application exists. | DoD: unfinished code behind a feature flag. |

---

## ⚠️ Edge Cases

* No memory for the tables: `create_step_event_tables` frees what it allocated and returns `NULL`; the option prints "The step event tables could not be created."
* More than 16 entries: `add_step_events` returns 0 and `create_step_event_tables` fails (cannot happen with the current data; tested).
* Event not in the event table: "Unknown event N".
* Entry index outside 0..15: `format_step_event` returns 0.
* `free_step_event_tables(NULL, 0)`: does nothing.

---

## 🧪 Functional Tests / Validation

| Scenario | Steps | Expected result |
| :--- | :--- | :--- |
| TC-01 (AC1) | List the tables | 4 tables, each with id, description and 16 lines |
| TC-02 (AC2) | List the tables | One table of each step type |
| TC-03 (AC3) | Check each table against the table above | Every event of the step type appears |
| TC-04 (AC4) | List the tables | "(16 entries)" in every table, no free entry |

### Automated tests (`tests/test_step_events.c`, 17 tests)

| Test | Checks |
| :--- | :--- |
| `test_step_events_each_table_has_id_description_and_16_entries` | AC1: 4 tables, distinct ids, description, entries allocated |
| `test_step_events_every_entry_is_an_event_of_the_event_table` | AC1: every event index is 0..9 |
| `test_step_events_penalties_match_the_kind_of_event` | AC1: Nothing 0, Crash/Flat tire/Hardware failure -1, others > 0 |
| `test_step_events_one_table_per_step_type` | AC2 |
| `test_step_events_*_table_has_all_its_events` (4 tests) | AC3 for each step type |
| `test_step_events_stationary_tables_have_no_crash_or_flat_tire` | A4 |
| `test_step_events_all_16_entries_are_filled` | AC4 |
| `test_add_step_events_*` (2 tests) | Packing `0x0001FFFF`; a 17th entry is refused |
| `test_find_step_event_table_without_tables_returns_null` | NULL input |
| `test_format_step_event_*` (3 tests) | Name and penalty, unknown event, invalid index |
| `test_free_step_event_tables_accepts_null` | NULL input |

Result: **95 tests, 0 failures** (78 of Sprint 2 + 17 of USAC02). The module was also checked with AddressSanitizer (no leaks after creating and freeing the tables three times) and with `-fanalyzer` (no warnings).

### How to run

In the class VM, from the `ARQCP` folder:

```
make clean && make run
```

The `Makefile` now also compiles the C files of `src/` (`src/*.c`), so the Sprint 3 modules are linked with the tests.

---

## 🧪 QA & Test Documentation

See [qa-readme.md](./qa-readme.md) (#415, to be done by another team member).

---

## 🧩 Related Modules & Classes

* New: `src/step_events.h`, `src/step_events.c`, `tests/test_step_events.c`, `doc/USAC02/sequence-diagram.puml` and `.svg`
* Changed: `tests/main.c` (17 `RUN_TEST`), `Makefile` (C files of `src/`)
* Sprint 2 assembly used: `insert_step_event.s`, `get_step_event.s`, `get_event.s`
* Used by: USAC07 (`find_step_event_table`), USAC08 (`events` + `get_step_event`), robot control application menu (`show_step_event_tables`)

---

## 🤖 Generative AI Use

* **Tool:** Claude (Anthropic).
* **Purpose:** support for the tests, the C code and this documentation of USAC02. The author chose the events and penalties, ran the tests, reviewed the code and is able to explain it.

---

### 🏁 Definition of Done (DoD)

* [x] **Acceptance Criteria verified** by someone other than the author (`qa-readme.md`, #415): passed (all four ACs), by Gonçalo Leite.
* [x] **C unit tests written first** and passing (`make run`), no failing tests in `main`.
* [x] **C and RV32IM assembly for Linux**, RISC-V calling convention (§5.2.2).
* [x] **Every array dynamically allocated and freed** (§7.4.2.1).
* [x] **Sprint 2 assembly functions used** (`insert_step_event`, `get_step_event`, `get_event`).
* [ ] **Available from the robot control application menu** (`show_step_event_tables`, when the application exists): the menu exists, but the step event tables are only used when option 5 (USAC07) is linked.
* [x] **Assigned Work table** in `doc/readme.md` updated (DEV and QA).
* [x] **Images and figures in SVG** (NFR05): `sequence-diagram.svg`.
* [ ] **Estimate (h) and Spent (h)** filled in the story and its sub-issues.
* [x] **Generative AI use declared** (§3.6).
