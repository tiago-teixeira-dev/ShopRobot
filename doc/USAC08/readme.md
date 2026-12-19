# [USAC08] Simulate an order delivery trip

- **Priority:** P1
- **Story Points:** L (8 h of sub-issues #445 to #450 + QA by Tiago Teixeira, 17.5 h in the plan)
- **Sub-issues:** #445 to #450
- **Module / Component:** `ARQCP` / Robot control application (C and RV32IM assembly for Linux)
- **Status:** Done (QA #451 by Tiago Teixeira on 2026-12-11: Pass with remarks; see [qa-readme.md](./qa-readme.md))

---

## 👤 User Story Description

**As a** Maintenance Operator,
**I want to** simulate the delivery trip of an order step by step, with random events, battery use and sensor readings,
**So that** I can see whether the trip would succeed and how long it would really take.

The Maintenance Operator chooses the order; every step of its route must already have its step event table (USAC07). At the start of each step a random value 0 to 15 (`get_rnd_value`) picks an entry of that step's table (`get_step_event`) and the event and the penalty are applied. Then one action follows: **Call António** (the event immobilises the robot, trip aborted), **Return to the robot base station** (the battery is not enough to finish and come back, trip aborted) or **Continue**. Every event goes to a log (read by USAC09 and USAC10). At the end the result shows success or abort, the real total time and the difference to the expected time.

---

## 🚦 Definition of Ready (DoR)

- [x] **Clear User Story and Acceptance Criteria** AC1 to AC9 (copied from the issue).
- [x] **Estimation complete:** #445 (1.5 h), #446 (2 h), #447 (2.5 h), #448 (1 h), #449 (1 h), #450 (1 h).
- [x] **Dependency USAC07** (table of each route step): not in the repository yet. Until then the tests build the trip in memory (see *Decisions* D2).
- [x] **Dependency ARQCP-BASE:** the menu (`menu.c`, option 6) and the CSV reader (`csv_line.c`) are in the repository; the assembly function that takes a struct is the battery update of this story (`update_battery`, D4).
- [x] **Log format agreed with USAC09 (Tiago) and USAC10 (me):** see *Contract with USAC09*.
- [x] **Forum answers:** Q1 to Q4 and Q6 answered (see *Open questions*); Q5 had no question in the forum and keeps its default.

---

## 💬 Customer Specifications & Clarifications

From the statement and the issue (§5.2, §5.2.2, §5.2.3, §7.4.2.1):

- Random value: `get_rnd_value()` returns 0 to 15 (4 bits of the cycle counter) and indexes the 16 entries of the step event table.
- Entry of a table: `event index << 16 | penalty`, read with `get_step_event(steps, n, index, &tindex, &penalty)`; the event name comes from `get_event` on the global table (USAC01).
- Penalty (USAC02): `0` no penalty, `< 0` (`PENALTY_IMMOBILISED = -1`) immobilised, `> 0` extra minutes of use.
- At 100% a robot travels **30 km or works 8 hours**; stopped it uses **40% less**; refrigerated uses **110%** of the base power, **120%** when the median temperature is outside 2 °C to 6 °C **and** the median humidity is outside 50% to 70% (as the issue says).
- Sensors, per step of a refrigerated robot: **5 readings** of temperature and humidity, each a text `{"hum":xx, "temp":xx}` read with `extract_data`, and the **median** of each (`median`). The readings come from a Raspberry Pi Pico on a serial port (D11) or from a simulated source; the menu asks which one.
- Table of the step type: moving → `STEP_TABLE_MOVING`, shop → `PAUSING`, delivery spot → `STOPPING`, elevator → `CHANGING` (USAC02).

### Open questions (ARQCP forum, checked on 2026-12-19)

| ID | Question | What the code does | Answer |
| :--- | :--- | :--- | :--- |
| Q1 | The battery use of a moving step: by distance (30 km = 100%) or by time (8 h = 100%)? They only agree at 3.75 km/h. | By **time**: a step has minutes and a penalty is in minutes, so one unit serves both. | 17/12 (d=8661): without a scale in metres, use the time. |
| Q2 | "Less battery than needed to finish the delivery and go back": how is "go back" measured? | Return time = the moving time already done (the robot retraces its route); the cost of the remaining steps at the current rate; a safety margin of 0%. All three are parameters. | 11/12 (d=8514): no minimum reserve is needed (margin 0%) and "You do not need to go back", with a pointer to §7.4.2.1. That section still says "complete the delivery and safely travel back to the base station", so the way back stays in the **decision** only; see *Known Limitations*. |
| Q3 | Sensors at 120%: temperature out of range **and** humidity out of range, or **or**? | **And**, as written in the issue. One constant in code. | 07/12 (d=8401): it is a conjunction, both have to be out of range. |
| Q4 | Is a penalty `> 0` extra time of the step (and so extra battery) or only extra battery? | Both: the minutes are added to the real time and used as battery, at the rate of the step. | 27/11 (d=8221): the penalty is a delay in minutes, which implies higher power consumption. |
| Q5 | Does the step "waiting at the station" (start and end) have a table and an event? | No: only the steps of the route (MOVE, SHOP, ELEVATOR, DELIVERY) draw an event. | No question in the forum. |
| Q6 | After "Return to the station", is the trip log kept for USAC09 and USAC10? Is the way back simulated? | Kept; the way back is **not** simulated, one last log line marks the return. | 11/12 (d=8514): the way back does not have to be simulated. |

### Assumptions (to be confirmed with the team)

| ID | Assumption | Reason |
| :--- | :--- | :--- |
| A1 | The expected time of the trip is the sum of the planned minutes of its steps (without events). | The result has to compare "real" with "expected". |
| A2 | The real time is the expected time plus the positive penalties (in minutes). If the trip is aborted, the real time is the time until the abort. | AC9. |
| A3 | A step type is read from the route (USAC06/USAC07); the mapping to the table is fixed (see above). | §5.2. |
| A4 | The robot starts with its battery of the file (`export-robots.csv`, USAC04); if it is already too low for the whole trip, the trip still starts and the first step decides (Return). | The story has no rule for it; asked in Q2. |
| A5 | `Call António` has priority over `Return`: an event that immobilises ends the trip even if the battery is also low. | A robot that cannot move cannot return. |

---

## ✅ Acceptance Criteria

- [x] **AC1 - Choose the order:** when I start a simulation I choose the order.
- [x] **AC2 - Every step has its table:** an order with a step without table does not start and I am told which step.
- [x] **AC3 - Random event at each step:** at the start of each step an event of its table is chosen at random and the penalty applied.
- [x] **AC4 - Call António:** an event that immobilises calls the emergency team and aborts the trip.
- [x] **AC5 - Return to the station:** an event whose extra use leaves less battery than needed to finish and go back makes the robot return and aborts the trip.
- [x] **AC6 - Continue:** if the robot can still finish, the trip continues.
- [x] **AC7 - Battery use:** 30 km or 8 h at 100%, 40% less when stopped, 110% for a refrigerated robot.
- [x] **AC8 - Sensors of a refrigerated robot:** five readings, medians, 120% when both medians are out of range.
- [x] **AC9 - Log and result:** every event is in the log; I see success or failure, the real total time and the difference to the expected time.

---

## 🧭 Decisions

| ID | Decision | Reason (one sentence, to explain at the defence) |
| :--- | :--- | :--- |
| **D1** | The random value comes from a **function pointer** `unsigned char (*rnd)(void)`; the real one is `get_rnd_value`, tests pass a fixed sequence. | In QEMU `get_rnd_value` gives almost always the same values (0 and 8), so a test with it is not repeatable; the pointer makes every test deterministic. |
| **D2** | The trip is a `TripStep` array **allocated with `malloc`** (freed with `free`, also on error) filled by an adapter; tests build it in memory, the menu fills it from the routes of USAC06 (`build_trip_orders`). | The simulation does not depend on the CSV files, and §7.4.2.1 asks for dynamic arrays. |
| **D3** | Battery in **integer units**: 100% = 28 800 000 units, moving = 1000 units per second, stopped = 600 (40% less), refrigerated factor 110 or 120 in percent. Percentage shown = units / 288 000. | RV32IM has no floating point in the assembly function and these rates are exact integers (8 h = 28 800 s), so no rounding errors. |
| **D4** | **Assembly function with a struct** `int update_battery(BatteryUse *use)` (RV32IM): reads `charge`, `moving_seconds`, `stopped_seconds`, `factor_percent`, subtracts `(moving*1000 + stopped*600) * factor / 100`, writes `charge` (never below 0), returns 1 if charge > 0 else 0. | DoD: at least one assembly function that takes a struct (the battery update); uses `mul` and `div`. |
| **D5** | The action is chosen in C by a pure function `choose_action(penalty, charge_after, units_needed)` → `CALL_ANTONIO` (1), `RETURN_TO_STATION` (2), `CONTINUE` (3), with A5 (Antonio first). | Easy to unit-test each AC (4, 5, 6) with numbers, no simulation. |
| **D6** | Sensors: a `SensorSource` function pointer returns one text `{"hum":xx, "temp":xx}`; the simulated source reads a list of lines and the Pico source asks the Pico for each line (D11). Per step: 5 calls, `extract_data` for each, two `int[5]` arrays, `median` for each. A failed reading (`extract_data` = 0) is repeated up to 3 times, then the trip is aborted with an error log line. | AC8; uses the Sprint 2 functions (`extract_data`, `median`, which calls `sort_array`). |
| **D7** | The log has the format of USAC09 (`step;type;from;to;level;minutes;battery;event;penalty;action`) plus a header line and a last line `RESULT;<SUCCESS or ABORTED>;<real_min>;<expected_min>;<difference_min>`. Written to a text file chosen by the operator and kept in memory for USAC10. | One format for the three stories; USAC09 reads it. |
| **D8** | Console input (order number, log path) read with `fgets`, cleaned with `trim_string` and validated; wrong input is refused and asked again (§5.2.3). | Same rule as USAC03. |
| **D9** | Feature flag `FEATURE_TRIP_SIMULATION` in `config.h`; off → the menu option says "This feature is not available yet." | DoD: unfinished code behind a feature flag. |
| **D10** | The simulation takes the parameters in one struct `SimConfig` (rates, margin, temperature and humidity ranges, retries). | Q1 to Q3 can change in the forum; changing a number is a small rework. |
| **D11** | The Pico source (`src/pico_sensors.c`) sends the `gth` byte (`0x40`) and reads one line `{"hum":xx, "temp":xx}` (115200 baud, raw mode). Before each reading the unread input is discarded (`tcflush`). The reply has **one deadline for the whole line** (`reply_timeout_ms`), not one per byte, so a device that sends bytes without a line break cannot block the simulation: the reading fails after the deadline and D6 repeats it up to 3 times. The port is only accepted if its terminal settings can be read (`tcgetattr`), so `/dev/null` or a regular file are refused. The settings of the port are saved on open and put back on close, so a terminal typed by mistake as the port is not left in raw mode (#509). | Hardening after stress-testing the Pico input; a wrong or silent device must not hang or break the application. |

---

## 🤝 Contract with USAC09 and USAC10

Same as `doc/USAC09/readme.md`. Example of a log (the trip of R0002 with a delay at the shop):

```
step;type;from;to;level;minutes;battery;event;penalty;action
1;MOVE;S005;Continente;0;3.2;86.8;0;0;3
2;SHOP;Continente;Continente;0;20.0;85.1;2;10;3
...
RESULT;SUCCESS;48.2;38.2;10.0
```

`action`: 1 Call António, 2 Return to station, 3 Continue. `minutes` = planned minutes + positive penalty. To agree with Tiago before coding (#453): the RESULT line and whether `battery` is in % with one decimal.

---

## 🛠️ Implementation

| File | Responsibility |
| :--- | :--- |
| `src/update_battery.s` | RV32IM function with a struct (D4). |
| `src/trip_sim.h`, `src/trip_sim.c` | `TripStep`, `TripOrder`, `SimConfig`, `BatteryUse`, `choose_action`, `read_step_factor`, `check_step_tables`, `simulate_trip`, `simulate_trip_from_console`. |
| `src/trip_log.c` | `write_trip_log`, `print_trip_steps`, `print_trip_result`, `trip_log_free`. |
| `src/pico_sensors.h`, `src/pico_sensors.c` | Sensor readings from the Pico (D11). |
| `tests/test_update_battery.c`, `tests/test_trip_sim.c`, `tests/test_pico_sensors.c` | Unity tests (below), registered in `tests/main.c`. |
| `src/menu.c` (option 6) | Option "Simulate an order delivery trip" (behind `FEATURE_TRIP_SIMULATION`). |

Order (TDD): #445 tests (red) → #447 `update_battery` + its tests → #446 events and actions → #448 sensors → #449 log and result → #450 readme.

---

## 🔗 Found Out Dependencies

### Upstream
- USAC01 (global event table), USAC02 (step event tables, `step_events.h`), USAC07 (table of each step), USAC04 (robot, battery), USAC05/06 (order and route).
- Sprint 2 assembly: `get_rnd_value`, `get_step_event`, `get_event`, `extract_data`, `median` (+ `sort_array`), `trim_string`.

### Downstream
- USAC09 (replay, reads the log), USAC10 (batch statistics; calls `simulate_trip` many times, so `simulate_trip` must not print or read the keyboard).

---

## 📥 Input & Output Data

**Input:** the order chosen (number in a list), the trip (`TripStep[]`: type, from, to, level, planned seconds, table), the robot (battery, refrigerated), `SimConfig`, the random and sensor sources.

**Output (console):** one line per step (event, penalty, action, battery) and the result block:

```
Trip of order 12 with robot R0002: SUCCESS
Real time 48.2 min | expected 38.2 min | difference +10.0 min | battery 71.4%
```

**Output (file):** the log of D7.

---

## ⚠️ Edge Cases

- Order with no steps → refused; order with a step without table → AC2 names the step (e.g. "step 4 (SHOP, Continente) has no step event table").
- Random value 0 to 15 only; value outside → impossible by design, tested with 0 and 15.
- Entry of the table with event 0 ("Nothing") and penalty 0 → no change, action Continue.
- `penalty < 0` → Call António, even with enough battery (A5).
- Battery exactly equal to the needed units → Continue (the rule is "less than needed").
- Battery reaching 0 during a step → trip aborted (Return, or António if immobilised), never negative (D4).
- Refrigerated robot with a broken reading (`extract_data` = 0) → retried, then abort with a clear line.
- Medians on a tie of temperature in range / humidity out (only one out) → 110%, not 120%.
- Non-refrigerated robot → no sensor reading at all, factor 100%.
- Memory: allocation failure → clean error, nothing leaked (checked by reading the code, `-fanalyzer`).
- Same seed (same sequence) → same trip (needed by USAC10).

---

## 🚧 Known Limitations

- The way back after "Return to the station" is not simulated (Q6).
- The Pico must be on the serial port chosen in the menu (default `/dev/ttyACM0`); without it, the simulated source is used.
- The decision Return to the station counts the way back (the moving time already done), as §7.4.2.1 says; the answer d=8514 can also be read as leaving it out. The way back is 0 at the first step and grows along the route, so it only changes the result of a trip whose battery is almost at the limit.

---

## 🧪 Functional Tests / Validation

### Automated tests (TDD #445, Unity; the main ones of each AC)

**`test_update_battery.c`** (AC7)
- `test_battery_moving_60_seconds_uses_60000_units`
- `test_battery_stopped_uses_40_percent_less`
- `test_battery_refrigerated_uses_110_percent`
- `test_battery_refrigerated_out_of_range_uses_120_percent`
- `test_battery_never_goes_below_zero_and_returns_0`
- `test_battery_null_pointer_returns_0`

**`test_trip_sim.c`**
- `test_trip_order_without_table_does_not_start_and_names_the_step` (AC2)
- `test_trip_random_value_picks_the_entry_of_the_step_table` (AC3)
- `test_trip_positive_penalty_adds_minutes_to_the_real_time` (AC3, Q4)
- `test_action_immobilised_calls_antonio_even_with_battery` (AC4)
- `test_action_battery_below_needed_returns_to_station` (AC5)
- `test_action_battery_equal_to_needed_continues` (AC6)
- `test_trip_stops_at_the_first_abort_and_logs_it` (AC4, AC5)
- `test_trip_regular_robot_has_factor_100` (AC7)
- `test_sensors_five_readings_median_in_range_gives_110` (AC8)
- `test_sensors_both_medians_out_of_range_gives_120` (AC8)
- `test_sensors_only_one_median_out_of_range_gives_110` (AC8)
- `test_sensors_bad_reading_is_retried`, `test_sensors_bad_reading_is_retried_then_aborts` (AC8)
- `test_log_has_one_line_per_step_with_the_usac09_format` (AC9)
- `test_result_shows_success_real_expected_and_difference` (AC9)
- `test_trip_same_random_sequence_gives_same_trip` (USAC10)
- `test_trip_with_many_steps_grows_the_log_without_leaks` (§7.4.2.1)

### How to run (in the class VM)

```
cd ARQCP
make clean && make run
```

Result in the class VM (QA #451, 2026-12-11): `290 Tests 0 Failures 0 Ignored`, `OK`; 44 of this story (`test_trip_sim.c` 29, `test_update_battery.c` 10, `test_pico_sensors.c` 5).

---

## 🔄 Sequence Diagram

![Sequence diagram](./sequence-diagram.svg)

Source: [sequence-diagram.puml](./sequence-diagram.puml).

`Menu → choose order → simulate_trip(trip, robot, cfg, rnd, sensors)` → for each step: `rnd()` → `get_step_event` → `get_event` → (refrigerated: 5 × `sensors` → `extract_data` → `median`) → `update_battery(struct)` → `choose_action` → log line → stop on António/Return → `RESULT` line.

---

## 🧩 Related Modules & Classes

`step_events.h` (USAC02), `stations.h`, `csv_line.h`, `asm.h`, `config.h`, `trip_sim.h` (new), `update_battery.s` (new).

---

## 🤖 Generative AI Use

Fill in at the end of the story: what was asked, what the AI proposed, what we changed or rejected, how we checked it, what we can explain without the AI (the choice of integer units and of the function pointers are the two decisions to be able to defend).

---

## 🏁 Definition of Done (DoD)

- [x] AC1 to AC9 verified by someone other than the author (`qa-readme.md`)
- [x] C unit tests written first and passing (`make run` in the class VM); unfinished code behind a feature flag
- [x] C and RV32IM assembly following the RISC-V calling convention (§5.2.2)
- [x] Every array dynamically allocated and freed (§7.4.2.1)
- [x] Sprint 2 assembly functions used where they apply
- [x] Console input refuses wrong input (§5.2.3)
- [x] At least one assembly function that takes a struct (`update_battery`)
- [ ] `readme.md` and `qa-readme.md` complete; Assigned Work table updated
- [x] Available from the robot control application menu (option 6: the routes of option 4 with the step tables of option 5, #493)
