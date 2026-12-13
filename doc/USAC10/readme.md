# [USAC10] Run a batch simulation of a set of trips with statistics

- **Priority:** P2
- **Story Points:** M (3.5 h of sub-issues #459 to #462 + QA by Carlos Pires, #463)
- **Sub-issues:** #459 to #462 (QA #463)
- **Module / Component:** `ARQCP` / Robot control application (C for Linux, RV32IM)
- **Status:** Implemented (behind `FEATURE_BATCH_SIMULATION 1`); `make run` in the class VM: 313 tests, 0 failures (2026-12-13)

---

## 👤 User Story Description

**As a** Maintenance Operator,
**I want** to simulate a chosen set of delivery trips one after the other and get their statistics,
**so that** I can see how often deliveries succeed and why they fail.

The Maintenance Operator chooses the orders (`all`, or order numbers separated by commas). Each trip is simulated in turn with `simulate_trip` (USAC08), without asking anything between trips. At the end the console shows the trips simulated and the success rate, the average and maximum difference between the real and the expected duration, and the aborted trips by action (Call António, Return to Robot Base Station).

---

## 🚦 Definition of Ready (DoR)

- [x] **Clear User Story and Acceptance Criteria** AC1 to AC5 (copied from the issue).
- [x] **Estimation complete:** #459 (1 h), #460 (1 h), #461 (1 h), #462 (0.5 h).
- [x] **Dependency USAC08:** `simulate_trip` runs a trip without keyboard or printing, so it can be called many times.
- [x] **Forum:** no USAC10 topic in the ARQCP forum (checked 2026-12-12). d=8514 (USAC08) is listed under *Known Limitations*.

---

## ✅ Acceptance Criteria

- [ ] **AC1 - Set of orders:** when I start a batch simulation, I choose the set of orders to simulate.
- [ ] **AC2 - Trips one after the other:** each trip is simulated in turn with the rules of USAC08 and nothing is asked between runs.
- [ ] **AC3 - Trips and success rate:** I see the number of trips simulated and the percentage of completed deliveries against aborted trips.
- [ ] **AC4 - Duration differences:** I see the average and the maximum difference between the real and the expected duration.
- [ ] **AC5 - Aborted trips by action:** I see the number and the percentage of aborted trips by action: Call António and Return to Robot Base Station.

---

## 🧭 Decisions

| # | Decision | Why |
| :--- | :--- | :--- |
| D1 | The set is typed as `all` or `12, 15`; unknown, repeated or non-numeric numbers are refused and asked again. | Simplest input that still lets the operator choose any subset (§5.2.3). |
| D2 | Duration differences use **completed trips only**. | An aborted trip stops early: its real time covers only part of the route, while the expected time covers all of it. |
| D3 | "Return to Robot Base Station" counts low-battery **and** sensor-failure aborts; "Call António" counts immobilised robots. | In both cases USAC08 logs the action Return to the station. |
| D4 | Percentages by action are **of the aborted trips** (they add up to 100%). | The statement asks "count and percentage of aborted trips by action". |
| D5 | An order that cannot start (no steps, step without table) is reported and not counted as a trip; the batch goes on. | It was never simulated, so it is neither a success nor an abort. |
| D6 | Refrigerated robots use simulated sensor readings in the batch. | AC2 asks for no intervention, and the Pico needs a pause between readings. |
| D7 | Option 8 of the robot control menu (`make app`) runs the batch on the routes loaded with options 1 to 5: each route becomes one trip (`build_trip_orders` of `src/menu.c`, the same conversion as option 6, #493), numbered with its sub-order. `make batch` (5 sample orders) is kept to try the story alone. | The menu is the application of the statement; the routes of USAC06 with the tables of USAC07 are the trips of USAC08. |
| D8 | No new assembly function. | The story needs no new low-level work; it reuses `simulate_trip` (with `get_step_event`, `get_rnd_value`, `update_battery`) and `trim_string`. |

---

## 🛠️ Implementation

| File | Responsibility |
| :--- | :--- |
| `src/batch_sim.h` / `src/batch_sim.c` | `BatchStats`, `parse_order_selection`, `run_batch`, `batch_stats_add`, `print_batch_stats`, `batch_simulation_from_console` |
| `app/batch_sim_main.c` | Program of the story (`make batch`): 5 sample orders, simulated sensors |
| `tests/test_batch_sim.c` | 11 Unity tests (AC1 to AC5 and edge cases) |
| `src/config.h` | `FEATURE_BATCH_SIMULATION` |
| `Makefile` | `batch` target |
| `src/menu.c` | Option 8: `batch_simulation_option` (needs the routes of option 4 and the step tables of option 5) |
| `tests/test_menu.c` | 3 Unity tests of option 8: without routes, without step tables, batch on the loaded routes |

Memory (§7.4.2.1): the chosen set is a dynamic array (`malloc` of at most n indexes, freed at the end); each trip log is freed with `trip_log_free` before the next trip.

---

## 📥 Input & Output Data

```
Orders:
  order 12, robot R0002 (regular), battery 90%, 6 steps
  ...
Orders to simulate (all, or order numbers separated by commas): abc
Invalid set: "abc" is not the number of an order of the list.
Orders to simulate (all, or order numbers separated by commas): 12,12
Invalid set: An order cannot be chosen twice.
Orders to simulate (all, or order numbers separated by commas): all
Simulating 5 trips, one after the other...
Trip 1/5: order 12, robot R0002: completed, real 54.5 min, expected 51.5 min
Trip 2/5: order 15, robot R0005: completed, real 37.0 min, expected 34.0 min
Trip 3/5: order 18, robot R0001: aborted (Call António), real 22.0 min, expected 24.0 min
Trip 4/5: order 21, robot R0003: aborted (Return to Robot Base Station), real 0.0 min, expected 50.0 min
Trip 5/5: order 24, robot R0006: aborted (Call António), real 30.0 min, expected 42.0 min

=== Batch simulation statistics ===
Trips simulated: 5
Completed: 2 (40.0%)
Aborted: 3 (60.0%)
Real - expected duration of the completed trips: average 3.0 min, maximum 3.0 min
Aborted trips by action:
  Call António: 2 (66.7% of the aborted trips)
  Return to Robot Base Station: 1 (33.3% of the aborted trips)
```

(Output of `make batch` in the class VM, 2026-12-13. The values change on each run: the events come from `get_rnd_value`.)

---

## ⚠️ Edge Cases

- Empty line, `abc`, `5` (not in the list), `1,1`, `1,`, `1,,2`, `-1`, `2x`: refused, asked again.
- No completed trip: "Real - expected duration: no completed trip".
- No aborted trip: both actions show 0 (0.0%).
- End of the input while asking the set: returns without running.

---

## 🚧 Known Limitations

- Forum d=8514 (2026-12-11, USAC08): "You do not need to go back". USAC08 still counts the way back when deciding Return to the station, so the batch may show more Return aborts than the professor expects. To be decided with the team (USAC08 change, not USAC10).

---

## 🧪 Functional Tests / Validation

| AC | Unity test (`tests/test_batch_sim.c`) |
| :--- | :--- |
| AC1 | `test_batch_givenAllOrIdList_whenSelectionParsed_thenChosenOrdersAreKept`, `test_batch_givenUnknownRepeatedOrTextId_whenSelectionParsed_thenItIsRefused`, `test_batch_givenWrongSelectionThenValid_whenRunFromConsole_thenItAsksAgainAndRuns` |
| AC2 | `test_batch_givenThreeOrders_whenBatchRuns_thenEachTripIsSimulatedInTurn`, `test_batch_givenConsoleRun_whenBatchRuns_thenNothingIsAskedBetweenTrips` |
| AC3 | `test_batch_givenTwoCompletedTwoAborted_whenBatchEnds_thenTripsAndSuccessRateAreShown` |
| AC4 | `test_batch_givenCompletedTripsWithPenalties_whenBatchEnds_thenAverageAndMaxDifferenceAreShown`, `test_batch_givenNoCompletedTrip_whenBatchEnds_thenDifferencesSayNoCompletedTrips` |
| AC5 | `test_batch_givenImmobilisedAndLowBatteryAborts_whenBatchEnds_thenCountAndPercentByActionAreShown` |
| — | `test_batch_givenOrderWithoutSteps_whenBatchRuns_thenItIsReportedAndNotCounted`, `test_batch_givenNullArguments_whenCalled_thenReturns0` |

The random values come from a fixed list, so every test is repeatable.

### How to run (in the class VM, from `ARQCP`)

```
make run      # unit tests
make app      # the menu: options 1 to 5, then 8
make batch    # the batch simulation alone, with 5 sample orders
```

Result in the class VM (`main` at `3ef42fa`, 2026-12-13): `make run` → `313 Tests 0 Failures 0 Ignored` / `OK`, the 11 `test_batch_*` tests PASS; with `FEATURE_BATCH_SIMULATION 0`: `302 Tests 0 Failures`. `make batch` with `abc`, `12,12`, `all`: the two wrong sets are refused and asked again, then 5 trips run (2 completed, 40.0%; average and maximum difference 3.0 min; Call António 2, Return to Robot Base Station 1).

Option 8 of the menu, in the class VM (2026-12-13): `make run` → `326 Tests 0 Failures`, the 3 `test_menu_option_8_*` tests PASS. `make app` with `doc/USLP18/samples`: option 8 before option 4 says "Load the routes first (option 4).", before option 5 "Assign the step event tables first (option 5)."; after options 1 to 5, `31,31` is refused and `all` runs the 3 routes with the statistics.

---

## 🔄 Sequence Diagram

`sequence-diagram.puml` (below, also in the file) + `sequence-diagram.svg` (NFR05).

```plantuml
@startuml
actor "Maintenance Operator" as MO
participant "run_menu (option 8)" as App
participant "build_trip_orders (menu.c)" as Conv
participant "batch_simulation_from_console" as UI
participant "parse_order_selection" as Sel
participant "run_batch" as Run
participant "simulate_trip (USAC08)" as Sim
participant "print_batch_stats" as Stats

MO -> App : option 8
App -> App : routes (option 4) with their step tables (option 5)?
App -> Conv : routes, robots
Conv --> App : one trip per route
App -> UI : trips, step tables by type, config, get_rnd_value, simulated sensors
loop until the set is valid
  UI -> MO : list of orders, "Orders to simulate"
  MO -> UI : all / 12,15
  UI -> Sel : text
  Sel --> UI : indexes or error
end
UI -> Run : chosen orders
loop each chosen order (no input)
  Run -> Sim : order
  Sim --> Run : TripLog (SUCCESS / ABORTED + reason)
  Run -> Run : batch_stats_add, trip_log_free
  Run -> MO : "Trip i/n: ..."
end
UI -> Stats : BatchStats
Stats -> MO : trips, success rate, differences, aborts by action
@enduml
```

---

## 🧩 Related Modules & Classes

`trip_sim.h` (USAC08), `step_events.h` (USAC02), `csv_line.h`, `asm.h` (`trim_string`, `get_rnd_value`), `config.h`, `batch_sim.h` (new).

---

## 🤖 Generative AI Use

Claude Code wrote the plan, the tests and the code from the issue; João chose the decisions D1 to D8. Checked by compiling and running the 29 Unity tests (USAC10 + USAC08) on x86 with C stand-ins of the assembly functions and AddressSanitizer (no leaks), then `make run` and `make batch` in the class VM (313 tests, 0 failures).

---

## 🏁 Definition of Done (DoD)

- [ ] AC1 to AC5 verified by someone other than the author (`qa-readme.md`, #463)
- [x] C unit tests written first (#459, behind the feature flag) and passing on x86 and in the class VM (`make run`, 313 tests, 0 failures)
- [x] C for Linux following the RISC-V calling convention (no new assembly needed, D8)
- [x] Every array dynamically allocated and freed (§7.4.2.1)
- [x] Sprint 2 assembly functions used where they apply (`trim_string`, and through USAC08 `get_step_event`, `get_rnd_value`, `update_battery`)
- [x] Console input refuses wrong input (§5.2.3)
- [ ] `readme.md` and `qa-readme.md` complete; Assigned Work table in `doc/readme.md` updated
- [x] Available from the robot control application menu (option 8, D7)
- [x] Images and figures in SVG (NFR05): `sequence-diagram.svg`
- [ ] Estimate (h) and Spent (h) filled in the story and its sub-issues
