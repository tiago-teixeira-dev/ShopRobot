# 🧪 QA & Test Documentation: [USAC10] Run a batch simulation of a set of trips with statistics

* **User Story Reference:** [USAC10: Run a batch simulation of a set of trips with statistics](./readme.md) (issue #458, sub-issues #459 to #462; QA #463)
* **Author (DEV):** João Teixeira
* **QA Lead / Owner:** Carlos Pires
* **Target Environment:** class VM (antiX), `riscv32-linux-gcc` and `qemu-riscv32` (bootlin RV32 toolchain), repository folder shared with the PC (`/media/sf_repo`)
* **Build / Release Version:** Sprint 3, `main` at `abbecd6`, tested on 2026-12-13
* **QA Status:** 🟢 **Passed with remarks** (every acceptance criterion passes; four small remarks, no defect)

---

## 🎯 QA Strategy & Scope

### In-Scope
* Choice of the set of orders, `all` or a list of numbers, and refusal of wrong sets (AC1, D1, §5.2.3).
* Trips simulated one after the other with `simulate_trip` (USAC08), with no input between them (AC2).
* Statistics: trips, success rate, average and maximum difference of the completed trips, aborted trips by action (AC3 to AC5, D2 to D4).
* Option 8 of the Robot Control App on the routes loaded with options 1 to 5 (D7).
* Memory: the chosen set and each trip log freed (§7.4.2.1); no new assembly (D8).

### Out-of-Scope
* The rules of a single trip (USAC08, verified in its own QA) and the forum point d=8514 (Known Limitations of the readme).
* `FEATURE_BATCH_SIMULATION 0`: not run again, because it means changing `src/config.h` in the shared folder (the readme records 302 tests, 0 failures).

---

## 🛠️ Test Environment & Setup

In the class VM, from the `ARQCP` folder:

```bash
make clean && make run      # every Unity test
make batch                  # the batch simulation alone, 5 sample orders
make app                    # Robot Control App, options 1 to 5 and 8, files of doc/USLP18/samples
```

The events come from `get_rnd_value`, so the trips of `make batch` and `make app` change on each run: the statistics were checked against the trip lines of each run.

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** | Every test of the project | Automated | Class VM | 1. `make clean && make run` | Every test `PASS`, 0 failures; the 11 `test_batch_*` and the 3 `test_menu_option_8_*` among them | 🟢 | 2026-12-13 | |
| **TC-02** (AC1, D1) | Wrong sets are refused | Functional | `make batch` | 1. Empty line 2. `abc` 3. `5` 4. `12,12` 5. `12,` 6. `-1` | Each one gives `Invalid set: ...` and the question again; nothing is simulated | 🟢 | 2026-12-13 | |
| **TC-03** (AC1) | One order | Functional | `make batch` | 1. `12` | `Simulating 1 trips`; only order 12 | 🟡 | 2026-12-13 | R3 |
| **TC-04** (AC1, AC2) | Two orders of the list | Functional | `make batch` | 1. `12,15` | Only orders 12 and 15, one after the other, nothing asked between them | 🟢 | 2026-12-13 | |
| **TC-05** (AC2 to AC5) | All the orders | Functional | `make batch` | 1. `all` | 5 trips with no input between them; counts, percentages, differences and actions match the trip lines | 🟢 | 2026-12-13 | |
| **TC-06** (AC4, D2) | Differences of the completed trips only | Functional | TC-04, TC-05 | 1. Compute real - expected of each completed trip | TC-04: 3.0 and 18.0 → average 10.5, maximum 18.0. TC-05: 30.0, 10.0 and 15.0 → average 18.3, maximum 30.0; the two aborted trips are left out | 🟢 | 2026-12-13 | |
| **TC-07** (AC5, D3, D4) | Aborted trips by action | Functional | TC-05 | 1. Read the aborted trips and the statistics | Order 15 Call António, order 21 (battery 5%) Return to Robot Base Station → 1 (50.0%) and 1 (50.0%) of the aborted trips | 🟢 | 2026-12-13 | |
| **TC-08** (D7) | Option 8 without routes or tables | Functional | `make app` | 1. Option `8` 2. Options 1 to 4 with the sample files 3. Option `8` | 1. `Load the routes first (option 4).` 3. `Assign the step event tables first (option 5).` | 🟢 | 2026-12-13 | |
| **TC-09** (D7, AC1 to AC5) | Option 8 on the loaded routes | Functional | TC-08, option `5` | 1. Option `8` 2. `31,31` 3. `all` 4. Option `0` | `31,31` refused; 3 trips (sub-orders 31, 32, 33); statistics; `0` ends the app | 🟡 | 2026-12-13 | R1 |
| **TC-10** | No completed trip | Functional | TC-09 | 1. Read the statistics | All 3 trips aborted: `Real - expected duration: no completed trip`; Call António 3 (100.0%), Return 0 (0.0%) | 🟢 | 2026-12-13 | |
| **TC-11** | End of the input | Functional | `make batch` | 1. Ctrl+D at `Orders to simulate` | Ends without simulating anything | 🟡 | 2026-12-13 | R4 |
| **TC-12** (§7.4.2.1, D8) | Memory and assembly | Code Review | — | 1. Read `src/batch_sim.c` and option 8 of `src/menu.c` | `chosen` (`malloc` of n indexes) freed on every error and at the end; `trip_log_free` after each trip; `free_trip_orders` after option 8; no new `.s` file, `trim_string` and `get_rnd_value` reused | 🟢 | 2026-12-13 | |

### Execution Log

* `make clean && make run`: **326 tests, 0 failures, 0 ignored, OK**; every `test_batch_*` test `PASS`.
* `make batch`, empty line, `abc`, `5`: refused (`Type all or at least one order number.`, `"abc" is not the number of an order of the list.`, `"5" is not ...`); `12`: 1 trip, completed, real 61.5, expected 51.5 → average and maximum 10.0 min.
* `make batch`, `12,12`: `An order cannot be chosen twice.`; `12,`: `"" is not the number ...`; `-1`: refused; `12,15`: 2 trips completed (54.5/51.5 and 52.0/34.0) → 2 (100.0%), average 10.5, maximum 18.0.
* `make batch`, `all`: 5 trips; orders 12, 18 and 24 completed (81.5/51.5, 34.0/24.0, 57.0/42.0), order 15 aborted (Call António), order 21 aborted (Return to Robot Base Station, real 0.0) → completed 3 (60.0%), aborted 2 (40.0%), average 18.3, maximum 30.0, Call António 1 (50.0%), Return 1 (50.0%).
* `make app`: option 8 → `Load the routes first (option 4).`; options 1 to 4 with `doc/USLP18/samples`: 2 stations, 3 robots, 2 orders with 3 sub-orders, 3 routes with 20 steps; option 8 → `Assign the step event tables first (option 5).`; option 5 → `Every step has its step event table: 3 routes, 20 steps.`; option 8, `31,31` refused, `all`: 3 trips, all aborted (Call António) → `no completed trip`, Call António 3 (100.0%); option 0 ended the app.
* `make batch`, Ctrl+D: the program ended without simulating; `make` showed `[Makefile:75: batch] Error 1`.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| — | No defects found | | | | | |

**Remarks (not defects):**
* **R1:** in option 8 the list says `order 31`, but 31 is the number of the sub-order (orders `O00012` and `O00015`). The readme explains it (D7), but a user may read it as the order number. Suggestion: `sub-order 31 (order O00012)`.
* **R2:** `all` and `ALL` are accepted, `All` is refused. Suggestion: compare without case.
* **R3:** with one trip the text is `Simulating 1 trips` (plural).
* **R4:** after Ctrl+D the program ends with exit code 1 (`batch_simulation_from_console` returns 0), so `make batch` shows `Error 1`. Nothing is simulated and no memory is left; only the message of `make` may look like a failure.
* The readme records 313 tests for the story and 326 with option 8; the QA got 326, the same.

---

## 🤖 Unit Tests

* **Related App:** ARQCP, Robot Control App (option 8) and `make batch`
* **Related Code:** `src/batch_sim.h`, `src/batch_sim.c`, `app/batch_sim_main.c`, option 8 of `src/menu.c`
* **Automated Tests:** `tests/test_batch_sim.c` (11), `tests/test_menu.c` (3 `test_menu_option_8_*`)
* **Execution:** `make clean && make run` in the class VM
* **Author result:** 326 tests, 0 failures (readme)
* **QA result:** 326 tests, 0 failures, 0 ignored; the 14 tests of USAC10 `PASS`

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 12 of 12
* **Passed:** 12 (3 with remarks)
* **Failed:** 0
* **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Set of orders | 🟢 Pass | TC-02, TC-03, TC-04, TC-09 | Wrong, repeated and unknown numbers refused; R1, R2, R3 |
| AC2 - Trips one after the other | 🟢 Pass | TC-04, TC-05, TC-09 | No input between trips |
| AC3 - Trips and success rate | 🟢 Pass | TC-05, TC-09, TC-10 | Percentages add up to 100% |
| AC4 - Duration differences | 🟢 Pass | TC-06, TC-10 | Completed trips only (D2); checked by hand |
| AC5 - Aborted trips by action | 🟢 Pass | TC-07, TC-10 | Percentages of the aborted trips (D4) |

### Code Review

* [x] C for Linux, RISC-V calling convention; no new assembly needed (D8)
* [x] Sprint 2 functions used: `trim_string`, and through USAC08 `get_step_event`, `get_rnd_value`, `update_battery`
* [x] Every array dynamically allocated and freed (TC-12)
* [x] Wrong input refused and asked again (TC-02, §5.2.3)
* [x] Behind `FEATURE_BATCH_SIMULATION`
* [x] Available from the menu, option 8 (TC-08, TC-09)
* [x] Sequence diagram in SVG (`sequence-diagram.svg`)

### Final QA Recommendation

> **Pass with remarks.** The five acceptance criteria are met in the class VM, with `make batch` and with option 8 of the menu on the sample files: wrong sets are refused, the chosen trips run one after the other with no input, and every statistic matches the trips shown. The four remarks are about texts and the exit code after Ctrl+D; none changes a result.

* [x] **QA Sign-off Approved**
* **Signed By:** Carlos Pires
* **Date:** 2026-12-13
