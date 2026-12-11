# 🧪 QA & Test Documentation: [USAC08] Simulate an order delivery trip

* **User Story Reference:** [USAC08: Simulate an order delivery trip](./readme.md) (issue #444, sub-issues #445 to #450; QA #451)
* **Author (DEV):** João Teixeira
* **QA Lead / Owner:** Tiago Teixeira
* **Target Environment:** Linux with the RISC-V toolchain (`riscv32-linux-gcc`, `qemu-riscv32`), the same as the class VM
* **Build / Release Version:** Sprint 3, `main` at `f7bbc36`, tested on 2026-12-11
* **QA Status:** 🟡 **Pass with remarks**

---

## 🎯 QA Strategy & Scope

### In-Scope
* Choice of the order at the console; wrong input refused and asked again (AC1, §5.2.3).
* A table for every step; an order with a step without table does not start (AC2).
* Random event per step from its table, penalty applied (AC3).
* Call António, return to the station, continue (AC4, AC5, AC6).
* Battery use: 8 h at 100%, 40% less when stopped, 110% / 120% for a refrigerated robot (AC7).
* Five sensor readings and their medians for a refrigerated robot (AC8).
* Log of every step and final result: success or failure, real time, expected time and difference (AC9).

### Out-of-Scope
* The menu of the robot control application: the story still runs from its own program (`make trip`).
* The way back to the station after "Return to station" is not simulated (readme, Q6).
* Replaying the log (USAC09, its own QA).

---

## 🛠️ Test Environment & Setup

* **Unit tests**, from the `ARQCP` folder:
  ```bash
  make clean && make run
  ```
* **Trip simulation**, from the `ARQCP` folder (answers: sensors `2` = simulated, order `1` or `2`, log path):
  ```bash
  make trip
  ```
* The runs of this QA were made with a script that types the answers (`printf ... | make -s trip`); the outputs were kept with the QA.

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1 to AC9) | Unit tests | Automated | — | 1. `make clean && make run` | All USAC08 tests pass, no warnings | 🟢 | 2026-12-11 | |
| **TC-02** (AC1) | Choose the order | Functional | — | 1. `make trip` 2. `2` (simulated) | The two orders are listed (order 12, R0002 regular, 6 steps; order 15, R0005 refrigerated, 4 steps) and the order is asked | 🟢 | 2026-12-11 | |
| **TC-03** (AC3, AC6, AC9) | Regular trip with a penalty | Functional | TC-02 | 1. Order `1` 2. Log path | One line per step with event, penalty, action, minutes and battery; `Customer not at the spot, penalty 10` adds 10 min; `SUCCESS`, real 61.5 min, expected 51.5 min, difference +10.0 min | 🟢 | 2026-12-11 | |
| **TC-04** (AC7) | Battery of a regular robot | Functional | TC-03 | 1. Check the battery of each step | Move of 10 min: 90.0% → 87.9% (2.08%: 8 h = 100%); shop of 20 min: 87.9% → 85.4% (2.5%: 40% less) | 🟢 | 2026-12-11 | |
| **TC-05** (AC7, AC8) | Refrigerated robot | Functional | TC-02 | 1. Order `2` (simulated readings, medians 62% and 5 °C) | Move of 8 min uses 1.9% (110% of the 1.67% of a regular robot); `SUCCESS`, real 34.0 min = expected | 🟢 | 2026-12-11 | |
| **TC-06** (AC4) | Call António | Functional | TC-02 | 1. Run order `1` until an immobilising event | `Crash, penalty -1 | Call António` (and in another run `Hardware failure`); `ABORTED at step N (Call António: the robot is immobilised)`; the trip stops at that step | 🟡 | 2026-12-11 | R1, R2 |
| **TC-07** (AC9) | Log file | Functional | TC-03, TC-06 | 1. Open the log files | Header `step;type;from;to;level;minutes;battery;event;penalty;action`, one line per step, last line `RESULT;SUCCESS\|ABORTED;real;expected;difference` | 🟢 | 2026-12-11 | |
| **TC-08** (§5.2.3) | Wrong input | Functional | — | 1. Sensors `3` 2. Order `x`, then `9` 3. Empty log path | `Invalid option: type 1 or 2.`, `Invalid order: type a number from 1 to 2.` (twice), `Invalid path: it cannot be empty.`; each question asked again | 🟢 | 2026-12-11 | |
| **TC-09** (AC5) | Return to the station | Automated | — | 1. `test_action_battery_below_needed_returns_to_station`, `test_trip_low_battery_after_an_event_returns_to_the_station` | Both pass (not seen in the console runs: the random events did not leave the robot short of battery) | 🟢 | 2026-12-11 | |
| **TC-10** (AC2) | Step without table | Automated | — | 1. `test_trip_order_without_table_does_not_start_and_names_the_step`, `test_trip_order_without_steps_does_not_start` | Both pass | 🟢 | 2026-12-11 | |
| **TC-11** (AC8) | Sensors of the Pico | Automated | — | 1. `test_pico_source_*` (5 tests) and `test_sensors_*` (5 tests) | All pass. The trip with the real Pico (option `1`) was not run in this QA | 🟡 | 2026-12-11 | |
| **TC-12** | Feature flag and console | Code Review | — | 1. Read `simulate_trip_from_console` | Checks `FEATURE_TRIP_SIMULATION`; asks the order and the log path, refuses wrong input; writes the log with `write_trip_log` and frees it with `trip_log_free` | 🟢 | 2026-12-11 | |

### Execution Log

* `make clean && make run`: **290 Tests 0 Failures 0 Ignored, OK**; no compiler warnings (`-Wall -Wextra -fanalyzer`). USAC08 tests: `test_update_battery.c` 10, `test_trip_sim.c` 29, `test_pico_sensors.c` 5 (44).
* Order 12 (regular): 6 steps; step 6 `Customer not at the spot, penalty 10`; `SUCCESS`, `Real time 61.5 min | expected 51.5 min | difference +10.0 min | battery 80.5%`.
* Order 15 (refrigerated, simulated readings): 4 steps, no events; `SUCCESS`, `Real time 34.0 min | expected 34.0 min | difference +0.0 min | battery 74.0%`.
* Order 12, other run: step 2 `Order not ready, penalty 10`, step 3 `Crash, penalty -1 | Call António`; `ABORTED at step 3`, `Real time 40.0 min | expected 51.5 min | difference -11.5 min`.
* Order 12, other run: step 1 `Hardware failure, penalty -1 | Call António`; `ABORTED at step 1`, `Real time 0.0 min | expected 51.5 min | difference -51.5 min`.
* The random sequence changes between runs, as expected.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| R1 | For an aborted trip the result shows a negative difference (`difference -11.5 min`, `-51.5 min`): it compares the time until the abort with the time of the whole trip, so it reads as if the robot was early. Suggestion: show the difference only for a successful trip, or say "trip not finished". | Low | Low | Open (remark) | | |
| R2 | The step of an immobilising event counts 0.0 min (`Crash, penalty -1 | Call António | 0.0 min`), so the minutes the robot spent on that step before the event are not in the real time. To confirm with the team whether this is the intended rule. | Low | Low | Open (remark) | | |
| R3 | The readme still says `Status: Planned (readme written before the code; nothing implemented yet)` and the ACs are not ticked. | Low | Medium | Open (remark) | | |

**Known limitations (from the readme):**
* The way back to the station after "Return to station" is not simulated (Q6).
* The orders of `make trip` are built in the program until the import of USAC05 and USAC06 is linked.

---

## 🤖 Unit Tests

* **Related App:** ARQCP robot control application (C and RV32IM assembly)
* **Related Code:** `trip_sim.c`, `trip_log.c`, `update_battery.s`, `pico_sensors.c`, `app/trip_sim_main.c`
* **Automated Tests:** `test_update_battery.c` (10), `test_trip_sim.c` (29), `test_pico_sensors.c` (5)
* **Execution:** `make clean && make run` (RISC-V toolchain, `qemu-riscv32`)
* **QA result:** 290 tests, 0 failures (44 of USAC08)

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 12 of 12
* **Passed:** 10
* **Passed with remarks:** 2 (TC-06, TC-11)
* **Failed:** 0
* **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Choose the order | 🟢 Pass | TC-02, TC-08 | |
| AC2 - Every step has its table | 🟢 Pass | TC-10 | Unit tests only |
| AC3 - Random event at each step | 🟢 Pass | TC-03, TC-06 | |
| AC4 - Call António | 🟡 Pass with remarks | TC-06 | R1, R2 |
| AC5 - Return to the station | 🟢 Pass | TC-09 | Unit tests only; the way back is not simulated (Q6) |
| AC6 - Continue | 🟢 Pass | TC-03, TC-05 | |
| AC7 - Battery use | 🟢 Pass | TC-04, TC-05 | |
| AC8 - Sensors of a refrigerated robot | 🟡 Pass with remarks | TC-05, TC-11 | Real Pico not used in this QA |
| AC9 - Log and result | 🟢 Pass | TC-03, TC-07 | R1 |

### Code Review

* [x] Feature flag checked by the console option (`FEATURE_TRIP_SIMULATION`)
* [x] Console input refused and asked again (§5.2.3)
* [x] Log written and freed (`write_trip_log`, `trip_log_free`)
* [ ] Readme updated to the code (R3)

### Final QA Recommendation

> **Pass with remarks.** Every acceptance criterion works and all 290 tests pass. The remarks do not block the story: the result of an aborted trip (R1, R2) can be clearer, and the readme must be brought up to date (R3).

* [x] **QA Sign-off Approved**
* **Signed By:** Tiago Teixeira
* **Date:** 2026-12-11
