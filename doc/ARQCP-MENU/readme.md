# [#480] Robot Control App menu (skeleton)

- **Type:** Task (ARQCP), Sprint 3
- **Estimate:** 1.5h
- **Author (DEV):** Tiago Teixeira
- **Status:** Done; every option is linked (#493 options 1, 3, 4, 5 and 6; USAC10 option 8)

---

## Why

Every ARQCP user story has "Available from the robot control application menu" in its DoD, but no story creates the menu. The statement (§5.2.3 UI) asks for a console user interface that handles wrong input. This task created the menu with every option "not linked yet"; each author linked their own story (options 2, 7 and 9), the bugfix #493 linked options 1, 3, 4, 5 and 6, and USAC10 option 8.

---

## What it does

- Shows the options of the robot control application and reads the choice.
- Reads the option with `fgets` + `trim_string` (Sprint 2 assembly). Text, numbers out of the list and empty lines are refused with "Invalid option: type a number from 0 to 9." and asked again (§5.2.3).
- Keeps the data shared by the options in an `AppState` (stations, robots, orders, routes, step event tables), so one option can use what another loaded. An option without what it needs says which option to run first (for example "Load the robots first (option 2)."). The event table (USAC01) is the global `event_table` of `src/event_table.s`, also freed when the menu ends.
- `0` (or the end of the input) leaves the menu; everything in `AppState` is freed.

```
=== Robot Control App ===
1) Load the robot stations (USAC03)
2) Load the robots (USAC04)
3) Load the orders (USAC05)
4) Load the routes (USAC06)
5) Assign step event tables (USAC07)
6) Simulate a trip (USAC08)
7) Replay a trip (USAC09)
8) Batch simulation (USAC10)
9) List the events (USAC01)
0) Exit
Option (0 to 9):
```

---

## Where it is

| File | Responsibility |
| :--- | :--- |
| `src/menu.h` | `AppState`, `MENU_LAST_OPTION` and the prototypes |
| `src/menu.c` | `app_state_init`, `app_state_free`, `show_menu`, `read_menu_option`, `run_menu` |
| `app/robot_control_main.c` | The program: creates the state, runs the menu, frees the state |
| `tests/test_menu.c` | 10 Unity tests |
| `Makefile` | `make app` |

How to run, from the `ARQCP` folder:

```
make app        # the menu
make run        # the unit tests
```

---

## Options and what each one needs

| Option | Story | Console function | Needs |
| :---: | :--- | :--- | :--- |
| 1 | USAC03 | `import_stations_from_console(in, out, &state->stations, &state->station_count)` | — |
| 2 | USAC04 | `import_robots_from_console(...)` | the stations (option 1) |
| 3 | USAC05 | `import_orders_from_console(...)` | the robots (option 2) |
| 4 | USAC06 | `import_routes_from_console(...)` | the orders (option 3) |
| 5 | USAC07 | `assign_step_tables_from_console(...)`; the step event tables of USAC02 are created the first time | the routes (option 4) |
| 6 | USAC08 | `simulate_trip_from_console(...)` on the routes turned into trips (`build_trip_orders`); sensors of the Pico or simulated | the routes (4) with their step tables (5) |
| 7 | USAC09 | `replay_trip_from_console(in, out, event_table, event_count)` | a log written by option 6 |
| 8 | USAC10 | `batch_simulation_from_console(...)` on the same trips, with simulated readings | the routes (4) with their step tables (5) |
| 9 | USAC01 | `show_event_table_from_console(out)` | — |

`build_trip_orders` (`src/menu.c`) turns each route of USAC06 into one `TripOrder` of USAC08: number = sub-order id, robot, refrigerated and battery from the fleet, and one trip step per route step (minutes of USAC06 as planned seconds). The event table (USAC01) is the global `event_table` (`src/events.h`), loaded with `load_event_table` when it is empty.

`app/trip_sim_main.c` (`make trip`), `app/trip_replay_main.c` (`make replay`) and `app/batch_sim_main.c` (`make batch`) are still there to try each story alone with its sample data.

---

## Tests

| Test | Checks |
| :--- | :--- |
| `test_menu_reads_a_valid_option` | 0, 2 and 9 are accepted |
| `test_menu_refuses_text_and_asks_again` | `abc`, `1x` refused |
| `test_menu_refuses_out_of_range_and_empty_lines` | `10`, `-1`, empty line refused |
| `test_menu_trims_the_spaces` | `   4   ` is 4 |
| `test_menu_end_of_input_returns_minus_1` | end of the input |
| `test_menu_shows_the_options_and_0_exits` | the options and 0 |
| `test_menu_end_of_input_leaves_the_menu` | end of the input leaves |
| `test_menu_app_state_starts_empty_and_is_freed` | empty state, freed twice and NULL |
| `test_menu_null_arguments` | NULL arguments |
| `test_menu_option_2_without_stations_asks_for_them_first`, `test_menu_option_2_loads_the_robots` | USAC04: option 2 |
| `test_menu_option_1_rejects_a_missing_file`, `test_menu_option_1_loads_the_stations` | USAC03: option 1 (#493) |
| `test_menu_option_3_without_robots_asks_for_them_first`, `test_menu_option_3_loads_the_orders` | USAC05: option 3 (#493) |
| `test_menu_option_4_without_orders_asks_for_them_first`, `test_menu_option_4_loads_the_routes` | USAC06: option 4 (#493) |
| `test_menu_option_5_without_routes_asks_for_them_first`, `test_menu_option_5_assigns_the_step_tables` | USAC07: option 5 (#493) |
| `test_menu_option_6_without_routes_asks_for_them_first`, `test_menu_option_6_without_tables_asks_for_option_5`, `test_menu_option_6_simulates_a_trip` | USAC08: option 6 (#493) |
| `test_menu_option_8_without_routes_asks_for_them_first`, `test_menu_option_8_without_tables_asks_for_option_5`, `test_menu_option_8_runs_the_batch_with_statistics` | USAC10: option 8; a wrong set is asked again and the statistics are shown |
| `test_menu_option_9_lists_the_events` | USAC01: option 9 loads and lists the event table; `app_state_free` empties it |

Result: 326 tests, 0 failures, no warnings (`make run` in the class VM, 2026-12-13). `make app` with the files of `doc/USLP18/samples`: options 1 to 5, then 6 (sub-order 31) and 8 (`31,31` refused, then `all`: 3 trips with statistics), and 0 exits.

---

## Done when

- [x] `make app` shows the menu; wrong input is refused; `0` exits without leaks
- [x] Tests pass (`make run`), no failing tests in `main`
- [x] Readme lists every option and what it needs
- [ ] QA by someone else