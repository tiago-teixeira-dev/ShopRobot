# [USAC09] Replay a completed delivery trip in the console, with the robot's lights

- **Priority:** P1
- **Story Points:** M (5 h: DEV 4 h + QA 1 h)
- **Sub-issues:** #453 to #457 (#457 is the QA, by João Teixeira)
- **Module / Component:** `ARQCP` / Robot control application (C and RV32IM assembly for Linux)
- **Status:** Done (QA #457 by João Teixeira on 2026-12-13: Pass with remarks; see [qa-readme.md](./qa-readme.md))

---

## 👤 User Story Description

**As a** Maintenance Operator,
**I want to** replay a completed delivery trip in the console, with the robot's lights,
**So that** I can follow the robot's moves, stops and reactions to random events.

The replay reads the log of a trip simulated in USAC08 and shows it step by step in the console. Moving steps and stationary steps look different. When a random event happened at the start of a step, the replay shows the event name, the penalty and the action it caused. The light indicators follow the robot (§5.2.1). Each change is built as an `sli` command with `format_command`; the byte is sent to the Raspberry Pi Pico when it is connected (#479) and is always shown in the console.

**Source:** Project statement, Sprint 3, USAC09, §5.2.1, §5.2.5.1, §5.2.6. Persona: "Maintenance Manager" in the statement = Maintenance Operator.

---

## 🚦 Definition of Ready (DoR)

- [x] **Clear User Story:** *As a / I want to / So that* format, persona Maintenance Operator.
- [x] **Acceptance Criteria Defined:** AC1 to AC3, copied from the issue.
- [x] **Dependencies Identified:** USAC08 (trip simulation and its log, João Teixeira). The log format is the one written by `write_trip_log` of USAC08 (see *Contract with USAC08*).
- [x] **Inputs/Outputs Mapped:** see the sections below.
- [x] **Estimation Complete:** Size M, sub-issues #453 to #457 (5 h).
- [x] **Robot control application menu available:** `replay_trip_from_console` is option 7 of the menu (`src/menu.c`, #480).

---

## 💬 Customer Specifications & Clarifications

Lights (§5.2.1) and their `sli` argument bits (§5.2.5.1, Figure 7):

| Light | Meaning | Bit | `sli` argument | Byte from `format_command("sli", arg)` |
| :--- | :--- | :---: | :---: | :---: |
| RB - red blinking | alert (emitting an alert) | 0 | `0x01` | `0x81` |
| RS - red steady | out of service | 1 | `0x02` | `0x82` |
| GB - green blinking | charging at the base station | 2 | `0x04` | `0x84` |
| GS - green steady | ready | 3 | `0x08` | `0x88` |
| YB - yellow blinking | moving or stopped during a trip | 4 | `0x10` | `0x90` |

Actions after an event (§5.2): 1 Call António (emergency alert), 2 Return to the robot base station, 3 Continue.

### Assumptions

| ID | Assumption | Reason |
| :--- | :--- | :--- |
| A1 | One light at a time: each state turns on its light and turns off the others (only one bit is 1). | §5.2.5.1: a bit at 1 turns its LED on, at 0 turns it off. |
| A2 | Moving steps: `MOVE` (moving between two points). Stationary steps: `SHOP` (pausing at a shop), `DELIVERY` (stopping at the delivery spot), `ELEVATOR` (changing level). These are the four step kinds of USAC08. | §5.2: "moving between two points", "pausing at stores", "stopping at destinations", "changing levels via elevators". |
| A3 | Light of each moment: before the trip **GS**; during the trip **YB**; a step with action Call António → **RB**; after the last step: Call António (the robot is immobilised) → **RS**, otherwise the robot is back at the station → **GB** with battery below 100%, **GS** at 100%. | §5.2.1. The log of USAC08 has no step for the way back, so the light at the end comes from the last action and the last battery value. |
| A4 | The `sli` byte is sent to the Pico when it is connected (`/dev/ttyACM0`, #479) and is always printed: `[LIGHT] sli 0x90 (YB - moving or stopped during a trip)`. Without a Pico, it is only printed. | Statement: "the command is shown in the console". The Pico firmware (`pico/pico_shoprobot`, doc/PICO) already accepts these bytes. |

---

## ✅ Acceptance Criteria

- [x] **AC1 - Moving and stationary steps:** Given I am a Maintenance Operator and a completed trip, When I replay it, Then moving steps and stationary steps are shown in a different way.
- [x] **AC2 - Random events:** Given I am a Maintenance Operator and a step that started with a random event, When it is shown, Then I see the event name, the penalty and the action it caused, if any.
- [x] **AC3 - Light indicators:** Given I am a Maintenance Operator, When the state of the robot changes during the replay, Then the light indicators change to match it.

---

## 🤝 Contract with USAC08

The replay reads the file written by `write_trip_log` (USAC08, `src/trip_log.c`) into the `TripLog` / `TripLogLine` structs of `src/trip_sim.h`, the same structs USAC08 keeps in memory. The test `test_trip_replay_reads_what_usac08_writes` writes a log with `write_trip_log` and reads it back with `load_trip_log`.

```
step;type;from;to;level;minutes;battery;event;penalty;action
1;MOVE;S001;Continente;0;3.2;86.8;0;0;3
2;SHOP;Continente;Continente;0;10.0;86.1;2;10;3
3;MOVE;Continente;Spot 7;0;4.5;85.2;0;0;3
4;DELIVERY;Spot 7;Spot 7;0;2.0;85.0;0;0;3
RESULT;SUCCESS;19.7;9.7;10.0
```

| Field | Meaning |
| :--- | :--- |
| `type` | `MOVE`, `SHOP`, `DELIVERY`, `ELEVATOR` (`step_kind_name` of USAC08) |
| `minutes` | real time of the step, one decimal (kept as seconds: 0.1 min = 6 s) |
| `battery` | battery after the step, one decimal (kept as tenths of %) |
| `event` | index in the global event table (`get_event`), `0` = Nothing |
| `penalty` | penalty of the step event, minutes; negative = immobilised |
| `action` | `1` Call António, `2` Return to the robot base station, `3` Continue |
| `RESULT` | last line: `SUCCESS` or `ABORTED`, real, expected and difference in minutes |

---

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | The log is read into the `TripLog` of USAC08: its lines are a dynamic array **allocated and grown with `realloc`** (first 8 lines, then the double), and freed with `trip_log_free` (USAC08) at the end and on any error. | §7.4.2.1: every array dynamically allocated and freed. The same struct as USAC08, so no second copy of the format. |
| **D2** | **Moving steps** are printed with `->` and from → to (`  1 -> MOVE      S001 -> Continente  3.2 min  86.8%`); **stationary steps** with `[]` and the place (`  2 [] SHOP      at Continente  10.0 min  86.1%`); an elevator step also shows its level. | AC1: two different looks, easy to see in a plain console. |
| **D3** | When `event != 0`, a second line shows the event name (`get_event` on the global table), the penalty and the action (`     ! Delay, penalty 10, action: Continue`). An index outside the table is shown as `Unknown event N`. | AC2; Sprint 2 function `get_event` (§7.4.2.1). |
| **D4** | `light_for_step` gives the light during a step and `light_at_end` the light after the last step (A3); `light_command(light)` calls **`format_command("sli", light)`** (Sprint 2 assembly) and returns the byte. A command is printed **only when the light changes**. | AC3; DoD: commands built with `format_command`. |
| **D5** | The log path is read with `fgets`, cleaned with **`trim_string`** (Sprint 2 assembly) and checked; an empty path ("The path is required.") or a log that cannot be read ("File not found.", "Invalid line N in the log.", "The trip has no steps.") is refused and asked again. | §5.2.3: the UI refuses wrong input. |
| **D6** | Replay speed: one step per Enter; `q` stops ("Replay stopped."). A line longer than the key buffer counts as one key (the rest of the line is discarded). | The operator follows the trip at their own pace; no timers needed in QEMU. |
| **D7** | Feature flag `FEATURE_TRIP_REPLAY` in `src/config.h` (1 on, 0 off). Off: the option prints "This feature is not available yet." It was 0 during #453 and #454 and is 1 since #455. | DoD: unfinished code behind a feature flag. |
| **D8** | The console functions receive `FILE *in` and `FILE *out` (as `import_robots_from_console` and `simulate_trip_from_console`), so the tests use `tmpfile()` instead of the keyboard. | Unit tests of the console without a person typing. |
| **D9** | The whole log is rejected when one line is wrong (header, number of fields, unknown type, value that is not a number or is out of range, battery above 100%, action outside 1 to 3, line after `RESULT`, no `RESULT` line). A number has digits only, at most 7, with no sign and no space (so it always fits an `int`). | A half-read trip would show a wrong replay. |
| **D10** | No new assembly is needed: the C code calls the Sprint 2 functions following the RISC-V calling convention. | §5.2.2. |

---

## 🛠️ Implementation

| File | Responsibility |
| :--- | :--- |
| `src/trip_replay.h` | `Light` enum and the prototypes. |
| `src/trip_replay.c` | `load_trip_log`, `is_moving_step`, `format_step`, `format_event`, `light_for_step`, `light_at_end`, `light_command`, `light_name`, `replay_trip`, `replay_trip_from_console`. |
| `src/config.h` | `FEATURE_TRIP_REPLAY` (D7). |
| `tests/test_trip_replay.c` | 21 Unity tests (TDD, #453; 2 added in #509 and #510). |
| `tests/main.c` | Prototypes and `RUN_TEST` of the 21 tests. |

Used from other stories: `TripLog`, `TripLogLine`, `StepKind`, `step_kind_name`, `trip_log_free`, `write_trip_log` (USAC08); `csv_split`, `csv_strip_eol` (USAC03); `EVENT_*` indexes (USAC02).

Sprint 2 assembly used: `format_command` (lights), `get_event` (event names), `trim_string` (console input).

### Main functions

```c
int  load_trip_log(const char *path, TripLog *log, char *error, int error_size);
int  is_moving_step(const TripLogLine *line);
void format_step(const TripLogLine *line, char *out, int size);
void format_event(const TripLogLine *line, char *event_table[], int n_events, char *out, int size);
Light light_for_step(const TripLogLine *line);
Light light_at_end(const TripLog *log);
unsigned char light_command(Light light);       /* format_command("sli", light) */
int  replay_trip(FILE *in, FILE *out, const TripLog *log, char *event_table[], int n_events);
int  replay_trip_from_console(FILE *in, FILE *out, char *event_table[], int n_events);
```

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USAC08:** simulated trip, its log and its structs (contract above).
- **USAC03:** CSV line reader (`csv_split`, `csv_strip_eol`).
- **NFR12 (Sprint 2):** `format_command`, `get_event`, `trim_string`.

### Downstream Dependencies (Impacted by this story)
- **None** in Sprint 3.

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| Log file | text path | Yes | Console | written by USAC08; must exist and follow the contract |
| Next / stop | Enter / `q` | Yes | Console | D6 |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| Steps | text | Console | `  1 -> MOVE      S001 -> Continente  3.2 min  86.8%` / `  2 [] SHOP      at Continente  10.0 min  86.1%` |
| Events | text | Console | `     ! Delay, penalty 10, action: Continue` |
| Lights | `sli` byte | Pico and console (A4) | `[LIGHT] sli 0x90 (YB - moving or stopped during a trip)` |
| Messages | text | Console | "The path is required.", "File not found.", "Invalid line N in the log.", "The trip has no steps.", "Replay stopped.", "End of the replay.", "This feature is not available yet." |

Example of a replay (the log of the contract):

```
Replay of the trip (4 steps). Enter = next, q = stop.
[LIGHT] sli 0x90 (YB - moving or stopped during a trip)
  1 -> MOVE      S001 -> Continente  3.2 min  86.8%
  2 [] SHOP      at Continente  10.0 min  86.1%
     ! Delay, penalty 10, action: Continue
  3 -> MOVE      Continente -> Spot 7  4.5 min  85.2%
  4 [] DELIVERY  at Spot 7  2.0 min  85.0%
[LIGHT] sli 0x84 (GB - charging at the base station)
End of the replay.
```

An aborted trip (step 2: Crash, penalty -1, Call António) shows `sli 0x90` (YB), then `sli 0x81` (RB) with step 2, and `sli 0x82` (RS) at the end.

---

## ⚠️ Edge Cases

- **Empty path:** "The path is required."; asked again.
- **File missing:** "File not found."; asked again.
- **Log with only the header and RESULT:** "The trip has no steps."; asked again.
- **Invalid line (wrong header, wrong number of fields, unknown type, value that is not a number or is out of range (more than 7 digits, sign, space, bigger than an `int`), battery above 100%, action outside 1 to 3, text after RESULT, no RESULT):** "Invalid line N in the log."; nothing is kept; memory freed.
- **Many steps:** the array grows with `realloc` (tested with 50 steps).
- **Event index outside the table:** shown as "Unknown event N".
- **Call António (action 1):** RB with that step; RS after the last step.
- **Same light in two steps:** no new command (D4).
- **Typed path with spaces at the ends:** trimmed with `trim_string` (D5).
- **`q` in the middle, or the input ends:** "Replay stopped."; memory freed.
- **NULL arguments:** the functions return 0 without crashing.

---

## 🚧 Known Limitations

- **One light at a time (A1):** two lights on at once are not used.
- **The way back to the station is not in the log of USAC08:** the light at the end is deduced from the last action and battery (A3).
- **Depends on the log format of USAC08:** a change there means a change in `load_trip_log`; the round-trip test catches it.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC1) | Replay a log with MOVE, SHOP and DELIVERY steps | `->` lines for moving, `[]` lines for stationary |
| **TC-02** (AC2) | Step with event 2 (Delay), penalty 10, action 3 | `! Delay, penalty 10, action: Continue` |
| **TC-03** (AC3) | Start of the trip | `[LIGHT] sli 0x90 (YB ...)`, only once |
| **TC-04** (AC3) | Step with action 1 (Call António) | `[LIGHT] sli 0x81 (RB ...)`, then `sli 0x82 (RS ...)` at the end |
| **TC-05** (AC3) | Trip that ends with battery below 100% | `[LIGHT] sli 0x84 (GB ...)` at the end |
| **TC-06** (§5.2.3) | Type an empty path, a missing file, a path with spaces | Refused / refused / trimmed and accepted |
| **TC-07** (D6) | `q` after the first step | "Replay stopped." and no more steps |
| **TC-08** (D7) | Build with `FEATURE_TRIP_REPLAY 0` | "This feature is not available yet." |
| **TC-09** (A4) | Send the bytes of the light table to the Pico | Each LED as in the table |

### Automated tests (Unity, `tests/test_trip_replay.c`)

| Test | Checks |
| :--- | :--- |
| `test_trip_replay_light_command_each_light` | RB `0x81`, RS `0x82`, GB `0x84`, GS `0x88`, YB `0x90` |
| `test_trip_replay_is_moving_step` | MOVE is moving; SHOP, DELIVERY, ELEVATOR are not |
| `test_trip_replay_format_step_moving` | `-> MOVE`, from -> to, minutes, battery |
| `test_trip_replay_format_step_stationary` | `[] SHOP at ...`, elevator level |
| `test_trip_replay_format_event_name_penalty_action` | name from the table, penalty, action |
| `test_trip_replay_format_event_each_action` | Call António, Return to the robot base station |
| `test_trip_replay_format_event_unknown_index` | "Unknown event N" |
| `test_trip_replay_light_for_step_rules` | YB, RB |
| `test_trip_replay_light_at_end_rules` | GB, GS, GB after a return, RS after Call António |
| `test_trip_replay_load_valid_log` | number of steps, fields, status |
| `test_trip_replay_reads_what_usac08_writes` | `write_trip_log` → `load_trip_log` |
| `test_trip_replay_load_many_steps_grow_the_array` | 50 steps (realloc) |
| `test_trip_replay_load_invalid_line_is_rejected` | wrong line, type, action, header; "Invalid line 3 in the log." |
| `test_trip_replay_load_refuses_numbers_out_of_range` | 8 digits, sign, space, `+`, bigger than an `int`; `9999999.9` accepted (#509) |
| `test_trip_replay_load_missing_or_empty_log` | "File not found.", "The trip has no steps." |
| `test_trip_replay_replay_shows_steps_events_and_lights` | whole replay; YB once, GB at the end |
| `test_trip_replay_aborted_trip_lights` | YB → RB → RS |
| `test_trip_replay_q_stops_the_replay` | `q` stops after one step |
| `test_trip_replay_long_key_line_counts_as_one_key` | 200 characters then `q`: 2 steps shown, not more (#510) |
| `test_trip_replay_console_refuses_wrong_input_and_asks_again` | empty path, missing file, trimmed path |
| `test_trip_replay_end_of_input_and_null_arguments` | end of input returns 0; NULL arguments |

Result: 0 failures (`make run`, 2026-12-17, after the hardening of #509).

### How to run

In the class VM (or with the RISC-V toolchain and QEMU), from the `ARQCP` folder:

```
make clean && make run
```

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USAC09 Trip replay](./qa-readme.md)

---

## 🧩 Related Modules & Classes

- **New:** `src/trip_replay.h`, `src/trip_replay.c`, `tests/test_trip_replay.c`
- **Changed:** `src/config.h` (`FEATURE_TRIP_REPLAY`), `tests/main.c`
- **Sprint 2 assembly:** `format_command.s`, `get_event.s`, `trim_string.s`
- **Depends on:** USAC08 (`trip_sim.h`, `trip_log.c`), USAC03 (`csv_line.c`)

### Flow of a replay

```
replay_trip_from_console(in, out, event_table, n)      ← menu option (FEATURE_TRIP_REPLAY)
└─ asks the path (fgets + trim_string)                  ← D5, §5.2.3
   ├─ load_trip_log(path, &log, error)                  ← realloc (D1), whole log or nothing (D9)
   ├─ replay_trip(in, out, &log, event_table, n)
   │  ├─ for each step:
   │  │  ├─ light_for_step → light_command → print if it changed   ← AC3 (format_command "sli")
   │  │  ├─ format_step                                            ← AC1
   │  │  ├─ format_event (get_event) if event != 0                 ← AC2
   │  │  └─ wait for Enter (q stops)                               ← D6
   │  └─ light_at_end → light_command → print if it changed       ← AC3
   └─ trip_log_free(&log)                               ← free
```

---

## 🤖 Generative AI Use

- **Tool:** Claude, used as support for the documentation and the design.

---

## 🏁 Definition of Done (DoD)

- [x] Acceptance Criteria verified by someone other than the author (`doc/USAC09/qa-readme.md`, #457)
- [x] C unit tests written first and passing (`make run`), no failing tests in `main`; unfinished code behind a feature flag (D7)
- [x] C and RV32IM assembly for Linux, following the RISC-V calling convention (§5.2.2)
- [x] Every array dynamically allocated and freed when no longer used (§7.4.2.1)
- [x] Sprint 2 assembly functions used where they apply (`format_command`, `get_event`, `trim_string`)
- [x] Console input refuses wrong input (§5.2.3)
- [x] Light indicator commands built with `format_command` (`sli`)
- [x] `doc/USAC09/readme.md` and `qa-readme.md` complete (readme done; QA in #457)
- [x] Assigned Work table in `doc/readme.md` updated (DEV and QA)
- [x] Available from the robot control application menu (option 7)
- [x] Images and figures in SVG (NFR05): no images in this story
- [x] Estimate (h) and Spent (h) filled in the story and its sub-issues