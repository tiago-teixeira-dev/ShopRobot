# [#480] Robot Control App menu (skeleton)

- **Type:** Task (ARQCP), Sprint 3
- **Estimate:** 1.5h
- **Author (DEV):** Tiago Teixeira
- **Status:** Done (skeleton); each story links its own option

---

## Why

Every ARQCP user story has "Available from the robot control application menu" in its DoD, but no story creates the menu. The statement (§5.2.3 UI) asks for a console user interface that handles wrong input. This task creates the menu with every option still "not linked yet"; each author links their own story.

---

## What it does

- Shows the options of the robot control application and reads the choice.
- Reads the option with `fgets` + `trim_string` (Sprint 2 assembly). Text, numbers out of the list and empty lines are refused with "Invalid option: type a number from 0 to 9." and asked again (§5.2.3).
- Keeps the data shared by the options in an `AppState` (stations, robots, step event tables), so one option can use what another loaded. The event table (USAC01) is the global `event_table` of `src/event_table.s`, also freed when the menu ends.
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

## How to link your story (one change per story)

1. **`src/menu.c`, `run_menu`:** take your number out of the "not linked yet" cases and add your own case calling your console function, e.g. USAC09:
   ```c
   case 7:
       replay_trip_from_console(in, out, event_table, event_count);
       break;
   ```
2. **`src/menu.h`, `AppState`** (only if your story keeps data for other options): add your fields, and free them in `app_state_free` (`src/menu.c`).
3. **Your readme:** tick "Available from the robot control application menu" in the DoD.
4. When USAC08 and USAC09 are linked, remove `app/trip_sim_main.c`, `app/trip_replay_main.c` and the `trip` / `replay` targets of the `Makefile`.

| Option | Story | Console function to call |
| :---: | :--- | :--- |
| 1 | USAC03 | `import_stations_from_console(in, out, &state->stations, &state->station_count)` |
| 2 | USAC04 | `import_robots_from_console(in, out, state->stations, state->station_count, &state->robots, &state->robot_count)` (linked; without stations: "Load the robot stations first (option 1).") |
| 3 | USAC05 | to be created by the story |
| 4 | USAC06 | to be created by the story |
| 5 | USAC07 | to be created by the story |
| 6 | USAC08 | `simulate_trip_from_console(...)`: needs the orders (USAC05/06) |
| 7 | USAC09 | `replay_trip_from_console(in, out, event_table, event_count)` |
| 8 | USAC10 | to be created by the story |
| 9 | USAC01 | `show_event_table_from_console(out)` (linked) |

The event table (USAC01) is the global `event_table` (`src/events.h`): option 9 lists it and option 7 loads it with `load_event_table` when it is empty. The step event tables (USAC02) are filled by that story when it links.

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
| `test_menu_option_not_linked_yet_comes_back_to_the_menu` | "This option is not linked yet." and the menu again |
| `test_menu_end_of_input_leaves_the_menu` | end of the input leaves |
| `test_menu_app_state_starts_empty_and_is_freed` | empty state, freed twice and NULL |
| `test_menu_null_arguments` | NULL arguments |
| `test_menu_option_9_lists_the_events` | USAC01: option 9 loads and lists the event table; `app_state_free` empties it |

Result: 230 tests, 0 failures (`make run`, 2026-12-10).

---

## Done when

- [x] `make app` shows the menu; wrong input is refused; `0` exits without leaks
- [x] Tests pass (`make run`), no failing tests in `main`
- [x] Readme explains how to link a story
- [ ] QA by someone else