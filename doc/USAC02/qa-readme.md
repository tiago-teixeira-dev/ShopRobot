# 🧪 QA & Test Documentation: [USAC02] Populate the Step Event tables

* **User Story Reference:** [USAC02: Populate the Step Event tables](./readme.md) (issue #410, sub-issues #411 to #414; QA #415)
* **Author (DEV):** Carlos Pires
* **QA Lead / Owner:** Gonçalo Leite
* **Target Environment:** class VM "ARQCP Linux" (UTM), `riscv32-linux-gcc` 14.2.0 (Buildroot), `qemu-riscv32`
* **Build / Release Version:** Sprint 3, `origin/main` at `399d618`, tested on 2026-12-10
* **QA Status:** 🟢 **Passed** (all four ACs); one DoD item still open (menu option, see Remarks)

---

## 🎯 QA Strategy & Scope

### In-Scope
* Identifier, description and 16 entries per table; each entry an event of the event table with a penalty in minutes (AC1).
* One table for each of the four step types (AC2).
* Every event that can happen in each step type (AC3).
* All 16 entries of every table filled (AC4).
* Use of the Sprint 2 assembly functions `insert_step_event`, `get_step_event`, `get_event` (§7.4.2.1).
* Dynamic memory: every array allocated and freed, also when an allocation fails (§7.4.2.1).
* The C unit tests, the readme and the console listing.

### Out-of-Scope
* The event table itself (USAC01) and the use of the tables in a trip (USAC07, USAC08, USAC09), verified in their own QA.
* The robot control application menu, which does not exist yet (see Remarks).

### Method
* `make clean` and the unit tests in the class VM, on a clean copy of `origin/main` (`git archive`), not on a working folder.
* A QA program (throw-away, not committed) linked with the module and with `-Wl,--wrap=malloc,--wrap=calloc,--wrap=free`, to count every allocation and free and to make the 1st, 2nd, … allocation fail on purpose.
* Code review of `src/step_events.h`, `src/step_events.c` and `tests/test_step_events.c`; check of the commit order (tests before code).

---

## 🛠️ Test Environment & Setup

In the class VM, from the `ARQCP` folder:

```bash
make clean && make run
```

The step event tables can be listed from C with `show_step_event_tables(event_table, n_events)`, which creates, prints and frees them. Until the robot control application menu exists, the QA program called it with the 10 event names of A1 (`Nothing`, `Crash`, `Delay`, `Flat tire`, `Hardware failure`, `Out-of-service elevator`, `Obstacle`, `Order not ready`, `Customer not at the spot`, `Elevator full`).

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Actual Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** | Build | Automated | Class VM | 1. `make clean` 2. `make tests.elf` | Builds with no warnings (`-Wall -Wextra -fanalyzer`) | Exit 0, 0 warnings | 🟢 | 2026-12-10 | |
| **TC-02** (AC1 to AC4) | Unit tests | Automated | TC-01 | 1. Run `tests.elf` with `qemu-riscv32` | All tests pass, the 17 of USAC02 included | `247 Tests 0 Failures 0 Ignored`, `OK`; the 17 USAC02 tests and the 5 Sprint 2 tests of `insert_step_event` / `get_step_event` PASS | 🟢 | 2026-12-10 | |
| **TC-03** (AC1) | Table contents | Functional | QA program | 1. `show_step_event_tables(names, 10)` | 4 tables, each with id, description and 16 lines with event and penalty | Tables 1 to 4, each "(16 entries)", with entry in hex, event name and penalty | 🟢 | 2026-12-10 | |
| **TC-04** (AC1) | Packing of an entry (§5.2.6.3) | Functional | TC-03 | 1. Read the hex of the entries | Event in the 16 upper bits, penalty in the 16 lower bits; negative penalty as `0xFFFF` | `0x00020005` Delay +5; `0x0002000A` Delay +10; `0x0001FFFF` Crash -1; `0x0005000F` Out-of-service elevator +15 | 🟢 | 2026-12-10 | |
| **TC-05** (AC1) | Penalty in minutes | Functional | TC-03 | 1. Check each penalty | 0 for Nothing, -1 for the events that immobilise, positive minutes for the others | As expected; shown as "0 (no penalty)", "-1 (immobilised)", "+N min" | 🟢 | 2026-12-10 | |
| **TC-06** (AC2) | One table per step type | Functional | QA program | 1. Read the type of each table 2. `find_step_event_table` for each type | Moving, pausing, stopping and changing level, one each | Types 0, 1, 2, 3 (moving, pausing at a shop, stopping at the delivery spot, changing level by elevator); `find_step_event_table` for type 7 returns NULL | 🟢 | 2026-12-10 | |
| **TC-07** (AC3) | Events of each step type | Functional | QA program | 1. `count_step_event` for each event in each table | The events of the readme, with the readme counts | Moving: Nothing 8, Delay 3, Obstacle 2, Crash 1, Flat tire 1, Hardware failure 1. Pausing: Nothing 9, Order not ready 3, Delay 3, Hardware failure 1. Stopping: Nothing 10, Customer not at the spot 3, Delay 2, Hardware failure 1. Elevator: Nothing 8, Elevator full 3, Delay 2, Out-of-service elevator 2, Hardware failure 1. All equal to the readme | 🟢 | 2026-12-10 | |
| **TC-08** (AC3) | Events make sense for the step | Review | TC-07 | 1. Compare with the step types | Crash and flat tire only while moving; elevator events only in the elevator table; order and customer events only at the shop and the delivery spot | As expected (A4, A5 of the readme) | 🟢 | 2026-12-10 | |
| **TC-09** (AC4) | All 16 entries filled | Functional | QA program | 1. `count` of each table 2. Insert a 17th entry | 16 in every table; a 17th entry is refused | 16, 16, 16, 16; `add_step_events` of a 17th entry returns 0 and `count` stays 16 | 🟢 | 2026-12-10 | |
| **TC-10** (§7.4.2.1) | Memory freed | Functional | QA program with the wrappers | 1. `show_step_event_tables` 2. Create and free 3 times | Every allocation freed | 5 allocations and 5 frees (1 `calloc` + 4 `malloc`); 15 and 15 after three rounds | 🟢 | 2026-12-10 | |
| **TC-11** (§7.4.2.1) | No memory | Functional | QA program with the wrappers | 1. Make allocation 1, 2, 3, 4 and 5 fail in turn 2. `show_step_event_tables` with no memory | NULL, `n = 0`, nothing left allocated; a message in the listing | In each case `NULL`, `n = 0`, allocations = frees (0/0, 1/1, 2/2, 3/3, 4/4); "The step event tables could not be created.", return 0 | 🟢 | 2026-12-10 | |
| **TC-12** | Invalid input to the functions | Functional | QA program | 1. `format_step_event` with index 16 and -1 2. `add_step_events` with `times = -1` and a NULL table 3. `find_step_event_table(NULL, …)` 4. `free_step_event_tables(NULL, 0)` 5. `print_step_event_tables(NULL, …)` 6. `create_step_event_tables(NULL)` 7. Buffer of 10 characters | 0 / NULL / nothing done, no crash | 0, 0, 0, 0, NULL, nothing, "There are no step event tables.", tables created; the line is cut to 9 characters with no overflow | 🟢 | 2026-12-10 | |
| **TC-13** | Event not in the event table | Automated | TC-02 | 1. `test_format_step_event_unknown_event` | "Unknown event N" | PASS | 🟢 | 2026-12-10 | |
| **TC-14** (§7.4.2.1) | Sprint 2 assembly functions | Code Review | — | 1. Read `step_events.c` | Filled with `insert_step_event`, read with `get_step_event`, names with `get_event` | `add_step_events` calls `insert_step_event` with `count` as the index; `count_step_event` and `format_step_event` call `get_step_event`; `format_step_event` calls `get_event` | 🟢 | 2026-12-10 | |
| **TC-15** | Tests written first | Code Review | — | 1. `git log` of the USAC02 files | Tests committed before the code | `71e3f8f` tests (#411), then `6d578d0` (#412), `0bf8d10` (#413), `68094c0` readme (#414), all on 2026-11-29 | 🟢 | 2026-12-10 | |
| **TC-16** | Used by the next stories | Code Review | — | 1. Look for the callers | The tables are used by USAC08 | `app/trip_sim_main.c` creates the tables, finds one per type with `find_step_event_table` and frees them; `trip_sim.c` reads them | 🟢 | 2026-12-10 | |
| **TC-17** (DoD) | Readme | Documentation | — | 1. Read `readme.md` | ACs, assumptions, tables, design, tests | Complete and equal to the code. Remarks: it says "95 tests" (now 247 with the later stories); no forum answer registered | 🟡 | 2026-12-10 | |
| **TC-18** (DoD) | Robot control application menu | Functional | — | 1. Look for a call to `show_step_event_tables` | A menu option | No menu yet: `show_step_event_tables` is not called by any program. The readme says so (D5, DoD unchecked) | 🟡 | 2026-12-10 | |

### Execution Log

* 2026-12-10 14:02, class VM: `riscv32-linux-gcc` 14.2.0, `make clean`, `make tests.elf` exit 0 with 0 warnings; `tests.elf` 247 tests, 0 failures.
* The QA program (`qa_usac02.c`) and its script were run in a new folder of the VM, from a `git archive` of `origin/main` (`399d618`); they are not committed.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| — | No defects found. | | | | | |

**Remarks (not defects):**
* **Menu option (DoD):** "Available from the robot control application menu" is still open: `show_step_event_tables` is ready but no program calls it. To do when the menu exists.
* **Assigned Work table (DoD):** USAC02 is not in the Sprint 3 DEV row of Carlos Pires in `doc/readme.md` (ARQCP shows only USAC04).
* **Readme:** the test count "95 tests, 0 failures" is from when the story was done; today there are 247.
* **Assumptions A1 to A5:** they are choices of the team (event indexes 6 to 9, penalties, events per step). They match the event names of `trip_sim_main.c`; the event table of USAC01 must use the same indexes.

---

## 🤖 Unit Tests

* **Related App:** ARQCP (C and RV32IM assembly)
* **Related Code:** `src/step_events.h`, `src/step_events.c`; Sprint 2 `insert_step_event.s`, `get_step_event.s`, `get_event.s`
* **Automated Tests:** `tests/test_step_events.c` (17 tests, in `tests/main.c` lines 405 to 421)
* **Execution:** `make clean && make run` in the class VM
* **QA result:** 17 of 17 passing; full run 247 tests, 0 failures (2026-12-10)

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 18 of 18
* **Passed:** 16
* **Passed with remarks:** 2 (TC-17, TC-18)
* **Failed:** 0
* **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Table contents | 🟢 PASS | TC-02 to TC-05 | |
| AC2 - One table per step type | 🟢 PASS | TC-02, TC-06 | |
| AC3 - All the events of each step type | 🟢 PASS | TC-02, TC-07, TC-08 | |
| AC4 - Full tables | 🟢 PASS | TC-02, TC-09 | |

### Code Review

* [x] C and RV32IM assembly for Linux, RISC-V calling convention (Sprint 2 functions called from C)
* [x] Every array dynamically allocated and freed, also on failure (TC-10, TC-11)
* [x] Sprint 2 assembly functions used (TC-14)
* [x] Unit tests written first (TC-15)
* [x] No warnings with `-Wall -Wextra -fanalyzer` (TC-01)
* [x] No failing tests in `main` (TC-02)
* [x] Available from the robot control application menu (TC-18: option 5 linked in bugfix #493, after this QA)

### Final QA Recommendation

> USAC02 meets AC1 to AC4: four tables, one per step type, each with an identifier, a description and 16 filled entries packed as the statement asks, built with the Sprint 2 functions and with all their memory freed, also when an allocation fails. No defects were found. The menu option and the Assigned Work row are still to do; they do not block the acceptance criteria.

* [x] **QA Sign-off Approved**
* **Signed By:** Gonçalo Leite
* **Date:** 2026-12-10
