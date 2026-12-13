# [USAC07] Assign a Step Event table to each route step

* **Priority:** P1
* **Story Points:** Size S (estimate 2.5 h: DEV 2 h + QA 0.5 h)
* **Spent:** DEV 1.2 h (#439 0.5 h, #441 0.5 h, #442 0.2 h); QA #443 not done yet
* **Issue:** #438 (sub-issues #439, #441, #442, #443; #443 is the QA, by João Teixeira)
* **Module / Component:** ARQCP / Robot control application (C and RV32IM assembly for Linux)
* **Status:** In progress (DEV done: #439, #441 and #442; `make run` in the class VM: 300 tests, 0 failures; waiting for QA #443, by João Teixeira, and for the routes in the robot control application menu)

---

## 👤 User Story Description

**As a** Maintenance Operator  
**I want** every step of each route linked to the step event table of its type  
**So that** the simulation knows which events can happen in each step

Each step of a route loaded by USAC06 (moving, pausing at a shop, stopping at the delivery spot, changing level) is linked to a step event table of the same type (USAC02). A step for which no table of its type exists is reported.

**Source:** Project statement V3, §5.2.6.3, §5.2.6.4, USAC07; issue #438.

---

## 💬 Customer Specifications & Clarifications

* §5.2.6.3: there is at least one step event table for each type of step: moving to a place, pausing at a shop to collect order items, stopping at the delivery spot to deliver order items, changing level by elevator.
* No forum answers about USAC07 registered yet. Add here each answer from the teachers, with its date.

### Assumptions (to be confirmed with the team)

| ID | Assumption | Reason |
| :--- | :--- | :--- |
| A1 | Step type → table type: Move → moving to a place (table 1), Shop → pausing at a shop (2), Delivery → stopping at the delivery spot (3), Elevator → changing level by elevator (4). | §5.2.6.3; the four types of USAC02 and of USAC06. |
| A2 | When there is more than one table of a type, the first one of the array is used. | USAC02 creates one table per type; `find_step_event_table` returns the first. |
| A3 | A step without a table of its type is reported (order, sub-order, step number and type) and keeps `table_id = 0`; the other steps still get their table. The option ends with the number of steps without a table. | AC1: "any step without one is reported". The simulation (USAC08) must not start a trip with such a step. |
| A4 | Assigning again (for example after loading other routes or tables) replaces the ids of the first time. | A step never keeps the id of a table that is no longer there. |

---

## ✅ Acceptance Criteria

* **AC1 - Every step has its table:** Given I am a Maintenance Operator and the loaded routes and step event tables, When the tables are assigned, Then every step of every route has a step event table of its own type, and any step without one is reported.

---

## 🚦 Definition of Ready (DoR)

* **Clear User Story:** As a / I want / So that, persona Maintenance Operator.
* **Acceptance Criteria Defined:** AC1, copied from the issue.
* **Dependencies Identified:** USAC06 (routes and steps), USAC02 (step event tables).
* **Inputs/Outputs Mapped:** see below.
* **Estimation Complete:** sub-issues #439 to #443 (2.5 h).

---

## 🔒 Non-Functional Requirements

* C for Linux, RISC-V calling convention (§5.2.2).
* No new array: the id is written in the steps of USAC06, which are already in dynamic memory and freed by `free_routes` (§7.4.2.1).
* Sprint 2 assembly functions: none applies here (no event is inserted or read; the tables of USAC02 are already filled with `insert_step_event`).
* C unit tests (Unity), written first (§5.2.2), behind the feature flag `FEATURE_STEP_TABLES` until #441 was done (now 1).

---

## 🔗 Found Out Dependencies

### Upstream (required before starting)

* **USAC06** (Gonçalo Leite): `Route` and `RouteStep` (the field `table_id` was added for this story).
* **USAC02** (Carlos Pires): `StepEventTable`, `create_step_event_tables`, `find_step_event_table`.

### Downstream (impacted by this story)

* **USAC08** (João Teixeira): draws the event of each step from the table `step_table_of(step, tables, n)`; a step with `table_id = 0` must stop the simulation (its AC2).
* **Robot control application menu** (#480, Tiago Teixeira): option 5, once the routes (option 4) are linked.

---

## 📥 Input & Output Data

### Input

The routes loaded by USAC06 and the step event tables of USAC02. Nothing is typed.

### Output (console option)

```
Order O0012, sub-order 31, robot R0002 (10 steps)
   1. Move S001 -> Continente: table 1 (Moving to a place)
   2. Shop Continente: table 2 (Pausing at a shop to collect order items)
   3. Move Continente -> elevator -2: table 1 (Moving to a place)
   4. Elevator elevator -2: table 4 (Changing level by elevator)
   ...
  10. Delivery FNAC: table 3 (Stopping at the delivery spot to deliver order items)
...
Every step has its step event table: 3 routes, 20 steps.
```

Without the table of the elevator:

```
Order O0012, sub-order 31, step 4 (Elevator): no step event table for changing level
Order O0012, sub-order 31, step 8 (Elevator): no step event table for changing level
Order O0015, sub-order 33, step 4 (Elevator): no step event table for changing level
...
   4. Elevator elevator -2: no step event table
...
3 steps have no step event table.
```

---

## 🧱 Design

```c
typedef struct {
    RouteStepType type;
    char from[64], to[64];
    double level;
    int minutes;
    int table_id;           /* USAC07: id of the step event table of its type, 0 = none */
} RouteStep;                /* src/routes.h (USAC06) */
```

| Function (`src/step_assign.c`) | Responsibility |
| :--- | :--- |
| `route_step_table_type(type)` | Table type of a step type (A1). |
| `assign_step_tables(routes, n, tables, n, report)` | For every step: `find_step_event_table` of its type; `table_id` = its id, or 0 and a line in the report (AC1, A3). Returns the number of steps without a table, -1 on bad arguments. |
| `step_table_of(step, tables, n)` | The table of a step, found by its id (for USAC08). |
| `print_route_step_tables(out, ...)` | Every step with its table. |
| `assign_step_tables_from_console(out, ...)` | Console option: assigns, lists, sums up; 1 if every step has its table. |

![Sequence diagram](./sequence-diagram.svg)

### Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| D1 | The step keeps the **id** of its table, not a pointer. | If the tables are freed and created again, a pointer would point to freed memory; the id stays valid and `step_table_of` finds the table again. |
| D2 | The table is found with `find_step_event_table` of USAC02. | No second search for the same thing. |
| D3 | The report is written to a `FILE *` given by the caller (`NULL` = no report). | The console writes it on the screen; the tests read it from a temporary file. |
| D4 | Tests behind `FEATURE_STEP_TABLES` while the code was not done (#439); now 1. | DoD: no failing tests in `main`. |

---

## ⚠️ Edge Cases

* No routes loaded: "Load the routes first (USAC06)."
* No tables at all: every step is reported.
* A type without a table: only the steps of that type are reported; the others get their table.
* Assigned twice: the second time replaces the first (A4).
* `routes == NULL` with a positive count, or a negative count: -1.

---

## 🧪 Functional Tests / Validation

| Scenario | Steps | Expected result |
| :--- | :--- | :--- |
| TC-01 (AC1) | USLP18 sample routes and the four tables of USAC02 | 20 steps, each with the table of its type; "Every step has its step event table: 3 routes, 20 steps." |
| TC-02 (AC1) | Same without the table of the elevator | The 3 elevator steps reported; "3 steps have no step event table." |
| TC-03 | No routes loaded | "Load the routes first (USAC06)." |

### Automated tests (`tests/test_step_assign.c`, 10 tests)

| Test | Checks |
| :--- | :--- |
| `test_step_assign_each_step_type_uses_the_table_of_its_type` | A1 |
| `test_step_assign_every_step_gets_the_table_of_its_type` | AC1: 20 steps of the sample, ids 1, 2, 4, 3 |
| `test_step_assign_step_without_a_table_of_its_type_is_reported` | AC1, A3: 3 elevator steps reported, the others assigned |
| `test_step_assign_without_tables_every_step_is_reported` | AC1: 20 reported |
| `test_step_assign_again_replaces_the_tables` | A4 |
| `test_step_assign_loaded_steps_start_without_a_table` | USAC06 starts with `table_id = 0` |
| `test_step_assign_null_arguments` | Bad arguments |
| `test_step_assign_print_lists_every_step_with_its_table` | Listing |
| `test_step_assign_console_assigns_every_step` | Console, summary |
| `test_step_assign_console_reports_steps_without_a_table` | Console: missing tables, no routes, no output |

Result in the class VM (2026-12-11): **300 tests, 0 failures**, no warnings from the code of this story (`-Wall -Wextra -fanalyzer`).

### How to run

In the class VM, from the `ARQCP` folder:

```
make clean && make run
```

---

## 🧪 QA & Test Documentation

See [qa-readme.md](./qa-readme.md) (#443, João Teixeira).

---

## 🧩 Related Modules & Classes

* New: `src/step_assign.h`, `src/step_assign.c`, `tests/test_step_assign.c`
* Changed: `src/routes.h` and `src/routes.c` (`table_id` of a step), `src/config.h` (`FEATURE_STEP_TABLES`), `tests/main.c` (10 `RUN_TEST`)
* Used: `find_step_event_table`, `create_step_event_tables` (USAC02), `route_step_name`, `load_routes` (USAC06)
* Used by: USAC08 (`step_table_of`), robot control application menu (option 5)

---

## 🤖 Generative AI Use

* **Tool:** Claude (Claude Code).
* **Purpose:** the tests, the C code and this documentation of USAC07 were written with Claude Code and explained to the author. The author ran the tests in the class VM, reviewed the code and is able to explain it. See the [AI usage log](../ai-usage-log.md).

---

### 🏁 Definition of Done (DoD)

* [ ] **Acceptance Criteria verified** by someone other than the author (`qa-readme.md`, #443).
* [x] **C unit tests written first** (#439) and passing (`make run` in the class VM), no failing tests in `main`; unfinished code was behind `FEATURE_STEP_TABLES`.
* [x] **C and RV32IM assembly for Linux**, RISC-V calling convention (§5.2.2).
* [x] **Every array dynamically allocated and freed** (§7.4.2.1): no new array; the steps are freed by `free_routes`.
* [x] **Sprint 2 assembly functions used where they apply**: none applies (see the NFR).
* [x] **Console input refuses wrong input** (§5.2.3): the option reads no input.
* [ ] **`readme.md` and `qa-readme.md` complete** (readme done; QA in #443).
* [x] **Assigned Work table** in `doc/readme.md` updated (DEV).
* [x] **Available from the robot control application menu** (option 5, #493: needs the routes of option 4; creates the USAC02 tables the first time).
* [x] **Images and figures in SVG** (NFR05): `sequence-diagram.svg`.
* [ ] **Estimate (h) and Spent (h)** filled in the story and its sub-issues (sub-issues of DEV filled: 1.2 h; Spent of the story to fill in after QA #443).
