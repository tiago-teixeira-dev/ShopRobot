# 🧪 QA & Test Documentation: [USAC01] Populate the Event Table

* **User Story Reference:** [USAC01: Populate the Event Table](./readme.md) (issue #404, sub-issues #405 to #408; QA #409)
* **Author (DEV):** Gonçalo Leite
* **QA Lead / Owner:** Carlos Pires
* **Target Environment:** class VM (antiX), `riscv32-linux-gcc` and `qemu-riscv32` (bootlin RV32 toolchain), repository folder shared with the PC (`/media/sf_repo/ARQCP`)
* **Build / Release Version:** Sprint 3, `main` at `73699c5`, tested on 2026-12-11
* **QA Status:** 🟢 **Passed**

---

## 🎯 QA Strategy & Scope

### In-Scope
* Event table with every event of a trip, at least the six of the statement, and room for 50 events (AC1).
* Event names stored without extra spaces (AC2).
* Global variable in a `.s` file, filled with `insert_event`, names cleaned with `trim_string` and read with `get_event` (§7.4.2.1).
* Names in dynamic memory and freed (§7.4.2.1).
* Option 9 of the Robot Control App and the refusal of wrong input (§5.2.3).
* Indexes agreed with USAC02 (A1).

### Out-of-Scope
* The use of the events in a simulated trip (USAC07 and USAC08).
* Options of the menu that are not linked yet (1 to 6 and 8).

---

## 🛠️ Test Environment & Setup

In the class VM, from the `ARQCP` folder:

```bash
make clean && make run                          # every Unity test
make run | grep -E "test_events|option_9"       # only the tests of USAC01
make app                                        # Robot Control App
```

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** | Every test of the project | Automated | Class VM | 1. `make clean && make run` | Every test `PASS`, 0 failures | 🟢 | 2026-12-11 | |
| **TC-02** (AC1, AC2) | Tests of USAC01 | Automated | TC-01 | 1. `make run \| grep -E "test_events\|option_9"` | The 11 tests of `test_events.c` and `test_menu_option_9_lists_the_events`, all `PASS` | 🟢 | 2026-12-11 | |
| **TC-03** (AC1) | List the events | Functional | `make app` | 1. Option `9` | `Event table (10 of 50):` and `0 - Nothing` to `9 - Elevator full`; the six events of the statement at 0 to 5 | 🟢 | 2026-12-11 | |
| **TC-04** (D3) | List the events twice | Functional | TC-03 | 1. Option `9` again | Still `10 of 50`, no event repeated | 🟢 | 2026-12-11 | |
| **TC-05** (§5.2.3) | Wrong input in the menu | Functional | `make app` | 1. Type `abc` | `Invalid option: type a number from 0 to 9.` and the question again | 🟢 | 2026-12-11 | |
| **TC-06** | Exit | Functional | `make app` | 1. Option `0` | The application ends and the shell comes back | 🟢 | 2026-12-11 | |
| **TC-07** (AC1) | Room for 50 events | Code Review | — | 1. Read `src/event_table.s` | `event_table`: `.space 50 * 4` in `.bss` (50 pointers), `event_count`: one `int`, both global and aligned to 4 bytes | 🟢 | 2026-12-11 | |
| **TC-08** (AC2, §7.4.2.1) | Fill, clean and free | Code Review | — | 1. Read `src/events.c` | `add_event`: `malloc` copy, `trim_string`, `insert_event(event_table, 50, &event_count, copy)`; empty name or full table frees the copy; `free_event_table` frees every name and sets the entries to `NULL`; names read with `get_event` | 🟢 | 2026-12-11 | |
| **TC-09** (A1) | Indexes agreed with USAC02 | Code Review | — | 1. Compare `default_events` in `src/events.c` with `EVENT_*` in `src/step_events.h` | 0 Nothing, 1 Crash, 2 Delay, 3 Flat tire, 4 Hardware failure, 5 Out-of-service elevator, 6 Obstacle, 7 Order not ready, 8 Customer not at the spot, 9 Elevator full in both | 🟢 | 2026-12-11 | |

### Execution Log

* `make clean && make run` in the class VM: **290 tests, 0 failures, 0 ignored, OK**; every test `PASS`.
* `make run | grep -E "test_events|option_9"`: 12 lines, all `PASS` (`test_menu_option_9_lists_the_events` and the 11 `test_events_*`).
* `make app`: option `9` listed `Event table (10 of 50):` with the 10 events in the order of A1; option `9` again gave the same 10 events; `abc` gave `Invalid option: type a number from 0 to 9.`; option `0` ended the application.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| — | No defects found | | | | | |

**Remarks (not defects):**
* The readme says 269 tests in the class VM; there are now 290 because other stories added tests. The tests of USAC01 are the same 12.
* `FEATURE_EVENT_TABLE 0` (option 9 shows "This feature is not available yet.") was not run again: it would mean changing `src/config.h` in the shared folder. The readme records it with 257 tests, 0 failures.

---

## 🤖 Unit Tests

* **Related App:** ARQCP, Robot Control App
* **Related Code:** `src/event_table.s`, `src/events.h`, `src/events.c`, option 9 of `src/menu.c`
* **Automated Tests:** `tests/test_events.c` (11), `tests/test_menu.c` (`test_menu_option_9_lists_the_events`)
* **Execution:** `make clean && make run` in the class VM
* **Author result:** 269 tests, 0 failures (readme)
* **QA result:** 290 tests, 0 failures, 0 ignored; the 12 tests of USAC01 `PASS`

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 9 of 9
* **Passed:** 9
* **Failed:** 0
* **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Every event, room for 50 | 🟢 Pass | TC-02, TC-03, TC-04, TC-07, TC-09 | 10 events, the six of the statement at 0 to 5; 50 entries |
| AC2 - Trimmed names | 🟢 Pass | TC-02, TC-08 | `test_events_name_is_trimmed`: `"   Flat    tire  "` is stored as `"Flat tire"` |

### Code Review

* [x] C and RV32IM assembly for Linux, RISC-V calling convention
* [x] Global variable in a `.s` file with room for 50 events (TC-07)
* [x] Sprint 2 functions used: `insert_event`, `trim_string`, `get_event` (TC-08)
* [x] Names in dynamic memory and freed (TC-08)
* [x] Wrong input refused in the menu (TC-05)
* [x] Indexes agreed with USAC02 (TC-09)

### Final QA Recommendation

> **Pass.** Both acceptance criteria are met in the class VM: the 12 tests of USAC01 pass and option 9 lists the 10 events with clean names, in the order agreed with USAC02, without repeating them when it is chosen twice. No defects found.

* [x] **QA Sign-off Approved**
* **Signed By:** Carlos Pires
* **Date:** 2026-12-11
