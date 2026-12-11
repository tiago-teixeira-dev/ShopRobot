# 🧪 QA & Test Documentation: [USAC06] Get the order delivery routes from export-route.csv

* **User Story Reference:** [USAC06: Get the order delivery routes from export-route.csv](./readme.md) (issue #432, sub-issues #433 to #436; QA #437)
* **Author (DEV):** Gonçalo Leite
* **QA Lead / Owner:** Tiago Teixeira
* **Target Environment:** Linux with the RISC-V toolchain (`riscv32-linux-gcc`, `qemu-riscv32`), the same as the class VM
* **Build / Release Version:** Sprint 3, `main` at `f7bbc36`, tested on 2026-12-11
* **QA Status:** 🟡 **Pass with remarks**

---

## 🎯 QA Strategy & Scope

### In-Scope
* A routes file in the format of USLP18 is loaded (AC1, A1).
* Wrong format or missing data rejects the file with a message (AC2, A2, A3, A6).
* Order, sub-order and robot of every line must be loaded (AC3).
* Every route ends at the delivery spot (AC4).
* Steps of a route: start at the station, each move followed by its stop: shop 10 min, level change 5 min, delivery 10 min (AC5, A4, A5).
* A new valid file replaces the routes; a rejected file keeps them (A8); end of the input.

### Out-of-Scope
* Option 4 of the robot control application menu: not linked yet. The console option `import_routes_from_console` was called directly (see setup).
* The Enter = `export-route.csv` default (A9): covered by `test_routes_console_empty_path_uses_the_default_file`.

---

## 🛠️ Test Environment & Setup

* **Unit tests**, from the `ARQCP` folder:
  ```bash
  make clean && make run
  ```
* **Console option with real files:** the menu options are not linked yet, so a small QA program (`qa-console.c`, kept outside the project) calls the console options of USAC03, USAC04, USAC05 and USAC06 in a row, exactly as the menu will, linked with the objects of `make`. Files: the samples of USLP18 (`doc/USLP18/samples/`) and copies of `export-route.csv` with one change each.
* **Robots file:** the sample `export-robots.csv` of USLP18 is rejected by USAC04 (`line 3: empty station id`: R0003 is `BUSY` with no station, see R1). The routes were tested with the same robots and R0003 parked in S001.

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1) | Sample routes of USLP18 | Functional | Stations, robots and orders loaded | 1. Import `export-route.csv` | `Routes loaded: 3` and the steps of each route | 🟡 | 2026-12-11 | R1 |
| **TC-02** (AC2) | Wrong format | Functional | TC-01 | 1. Wrong header 2. Missing field 3. Type `cinema` 4. Date `2026-13-45` | `line 1: wrong header (...)`; `line 4: wrong number of fields (9 expected)`; `line 5: location_type must be shop, elevator or delivery`; `line 9: expected_time must be a real date and time YYYY-MM-DD HH:MM` | 🟢 | 2026-12-11 | |
| **TC-03** (AC3) | Order or robot not loaded | Functional | TC-01 | 1. Lines of order `O9999` 2. Load a fleet without R0005, then the sample routes | `line 15: sub-order 1 of order O9999 is not loaded`; `line 9: robot R0005 of sub-order 32 is not loaded` | 🟢 | 2026-12-11 | |
| **TC-04** (AC4) | Route that ends at a shop | Functional | TC-01 | 1. Last stop of sub-order 32 as `shop` | `line 10: the route of sub-order 32 of order O0012 does not end at the delivery spot` | 🟢 | 2026-12-11 | |
| **TC-05** (AC5) | Steps of sub-order 31 | Functional | TC-01 | 1. Look at sub-order 31 | 10 steps from S001: Move 11 min, Shop 10, Move 7, Elevator 5 (to level 1), Move 8, Shop 10, Move 8, Elevator 5 (to level 0), Move 15, Delivery 10; the move times match the `expected_time` of the file | 🟢 | 2026-12-11 | |
| **TC-06** (AC2) | Missing file | Functional | TC-01 | 1. Path of a file that does not exist | `The file was rejected: cannot open the file ...` | 🟢 | 2026-12-11 | |
| **TC-07** (A8) | Rejected file keeps the routes | Functional | TC-02 to TC-06 | 1. Check the routes after each rejected file | Still 3 routes loaded after every rejected file | 🟢 | 2026-12-11 | |
| **TC-08** | End of the input | Functional | — | 1. End the input at the path question | The option returns 0 and nothing changes | 🟢 | 2026-12-11 | |
| **TC-09** (AC1 to AC5) | Unit tests | Automated | — | 1. `make clean && make run` | The 21 USAC06 tests pass, no warnings | 🟢 | 2026-12-11 | |

### Execution Log

* `make clean && make run`: **290 Tests 0 Failures 0 Ignored, OK**; no compiler warnings (`-Wall -Wextra -fanalyzer`). USAC06: 21 tests, all passing.
* With the sample robots of USLP18: `Path of export-robots.csv: The file was rejected: line 3: empty station id`; then the orders (`load the robots first (USAC04)`) and the routes (`load the orders first (USAC05)`) cannot be loaded either.
* With R0003 in S001: 3 robots, 2 orders, 3 sub-orders, then `Routes loaded: 3`: sub-order 31 with 10 steps, 32 with 4 steps (Move 25, Shop 10, Move 20, Delivery 10), 33 with 6 steps.
* Every wrong file gave the message in the table and the 3 routes stayed loaded.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| R1 | **Not a defect of USAC06 (USAC04 and USLP18).** The robots file exported by USLP18 has busy robots with no station (`R0003;54.50;BUSY;;;;;...`), and USAC04 rejects the whole file (`line 3: empty station id`). With the real files, no robot, order or route can be loaded, so the routes of USAC06 cannot be used end to end. To agree between USAC04 and USLP18: either a busy robot is accepted without a station, or USLP18 does not export it. | Medium | High | Open (to USAC04 / USLP18) | | |

**Remarks:**
* Option 4 of the robot control application menu still says "This option is not linked yet." (#480).

---

## 🤖 Unit Tests

* **Related App:** ARQCP robot control application (C and RV32IM assembly)
* **Related Code:** `routes.c`, `csv_line.c`, `trim_string.s`
* **Automated Tests:** `test_routes.c` (21)
* **Execution:** `make clean && make run` (RISC-V toolchain, `qemu-riscv32`)
* **QA result:** 290 tests, 0 failures (21 of USAC06)

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 9 of 9
* **Passed:** 8
* **Passed with remarks:** 1 (TC-01, R1)
* **Failed:** 0
* **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Routes loaded | 🟡 Pass with remarks | TC-01, TC-09 | R1: needs a robots file that USAC04 accepts |
| AC2 - Wrong format or missing data | 🟢 Pass | TC-02, TC-06, TC-07 | |
| AC3 - Known order, sub-order and robot | 🟢 Pass | TC-03 | |
| AC4 - Ends at the delivery spot | 🟢 Pass | TC-04 | |
| AC5 - Steps of the trip | 🟢 Pass | TC-05 | |

### Final QA Recommendation

> **Pass with remarks.** USAC06 does what its acceptance criteria ask: the sample routes are loaded with the right steps and times, and every wrong file is rejected with a clear message while the loaded routes are kept. The remark R1 is outside this story: with the real robots file of USLP18, USAC04 rejects the fleet, so the chain stations → robots → orders → routes stops before USAC06.

* [x] **QA Sign-off Approved**
* **Signed By:** Tiago Teixeira
* **Date:** 2026-12-11
