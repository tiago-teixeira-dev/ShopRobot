# [USAC09] Replay a completed delivery trip in the console, with the robot's lights

- **Priority:** P1
- **Story Points:** M (5 h: DEV 4 h + QA 1 h)
- **Sub-issues:** #453 to #457 (#457 is the QA, by João Teixeira)
- **Module / Component:** `ARQCP` / Robot control application (C and RV32IM assembly for Linux)
- **Status:** To do

---

## 👤 User Story Description

**As a** Maintenance Operator,
**I want to** replay a completed delivery trip in the console, with the robot's lights,
**So that** I can follow the robot's moves, stops and reactions to random events.

The replay reads the log of a trip simulated in USAC08 and shows it step by step in the console. Moving steps and stationary steps look different. When a random event happened at the start of a step, the replay shows the event name, the penalty and the action it caused. The light indicators follow the robot (§5.2.1). Each change is sent as an `sli` command built with `format_command`; without a Raspberry Pi Pico, the command is shown in the console.

**Source:** Project statement, Sprint 3, USAC09, §5.2.1, §5.2.5.1, §5.2.6. Persona: "Maintenance Manager" in the statement = Maintenance Operator.

---

## 🚦 Definition of Ready (DoR)

- [x] **Clear User Story:** *As a / I want to / So that* format, persona Maintenance Operator.
- [x] **Acceptance Criteria Defined:** AC1 to AC3, copied from the issue.
- [ ] **Dependencies Identified:** USAC08 (trip simulation and its log, João Teixeira). **The log format must be agreed with USAC08** (see *Contract with USAC08*).
- [x] **Inputs/Outputs Mapped:** see the sections below.
- [x] **Estimation Complete:** Size M, sub-issues #453 to #457 (5 h).
- [ ] **Robot control application menu available** (structure of the Sprint 3 ARQCP application).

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

### Assumptions (to be confirmed with USAC08)

| ID | Assumption | Reason |
| :--- | :--- | :--- |
| A1 | One light at a time: each state turns on its light and turns off the others (only one bit is 1). | §5.2.5.1: a bit at 1 turns its LED on, at 0 turns it off. |
| A2 | Moving steps: moving between two points. Stationary steps: shop visit, waiting for / using an elevator, delivery spot, waiting at the station. | §5.2: "moving between two points", "pausing at stores", "stopping at destinations", "changing levels via elevators". |
| A3 | Light of each moment: during the trip **YB**; an event with action Call António → **RB**; a step after which the robot cannot go on (crash, hardware failure) → **RS**; back at the station with battery below 100% → **GB**; back at the station with 100%, or before the trip → **GS**. | §5.2.1. |
| A4 | Without a Raspberry Pi Pico, "sending" a command prints it: `[LIGHT] sli 0x90 (YB - moving or stopped during a trip)`. | Statement: "the command is shown in the console". Planning risk: no Pico in the team. |

---

## ✅ Acceptance Criteria

- [ ] **AC1 - Moving and stationary steps:** Given I am a Maintenance Operator and a completed trip, When I replay it, Then moving steps and stationary steps are shown in a different way.
- [ ] **AC2 - Random events:** Given I am a Maintenance Operator and a step that started with a random event, When it is shown, Then I see the event name, the penalty and the action it caused, if any.
- [ ] **AC3 - Light indicators:** Given I am a Maintenance Operator, When the state of the robot changes during the replay, Then the light indicators change to match it.

---

## 🤝 Contract with USAC08 (draft, to agree with João)

The replay reads what USAC08 writes. Proposed log: one text line per step, fields separated by `;`.

```
step;type;from;to;level;minutes;battery;event;penalty;action
1;MOVE;S001;Continente;0;3.2;86.8;0;0;3
2;SHOP;Continente;Continente;0;10.0;86.1;2;10;3
3;MOVE;Continente;Elevator 2;0;4.5;85.2;0;0;3
4;ELEVATOR;Elevator 2;Elevator 2;1;5.0;84.9;5;0;2
```

| Field | Meaning |
| :--- | :--- |
| `type` | `MOVE`, `SHOP`, `ELEVATOR`, `DELIVERY`, `STATION` |
| `event` | index in the global event table (`get_event`), `0` = Nothing |
| `penalty` | penalty of the step event (`get_step_event`), in time units |
| `action` | `1` Call António, `2` Return to station, `3` Continue |

If USAC08 keeps the steps in memory instead, the replay receives the same `TripStep` array (see skeletons) and only the reading part changes.

---

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | The log is read into an array of `TripStep` structs **allocated with `malloc` and grown with `realloc`**, and freed with `free` at the end (also on error). | §7.4.2.1: every array dynamically allocated and freed. |
| **D2** | **Moving steps** are printed with `->` and the distance/time (`  -> MOVE  S001 -> Continente   3.2 min  86.8%`); **stationary steps** with `[]` and the place (`  [] SHOP  at Continente  10.0 min  86.1%`). | AC1: two different looks, easy to see in a plain console. |
| **D3** | When `event != 0`, a second line shows the event name (`get_event` on the global table), the penalty and the action (`     ! Delay, penalty 10, action: Continue`). | AC2; Sprint 2 functions used (§7.4.2.1). |
| **D4** | `light_for_step` (C) gives the light of each moment (A3); `light_command(light)` calls **`format_command("sli", arg)`** (Sprint 2 assembly) and returns the byte. A command is sent/printed **only when the light changes**. | AC3; DoD: commands built with `format_command`. |
| **D5** | Console input (log file and trip number) is read with `fgets`, cleaned with **`trim_string`** (Sprint 2 assembly) and validated; wrong input is refused with a message and asked again. | §5.2.3: the UI refuses wrong input. |
| **D6** | Replay speed: one step per Enter ("press Enter for the next step, q to stop"). | The operator follows the trip at their own pace; no timers needed in QEMU. |
| **D7** | Feature flag `FEATURE_TRIP_REPLAY` in `config.h` (1 on, 0 off). Off: the menu option prints "This feature is not available yet." | DoD: unfinished code behind a feature flag. |
| **D8** | New C code follows the RISC-V calling convention when it calls the assembly functions; no new assembly is needed for this story. | §5.2.2. |

---

## 🛠️ Implementation

| File | Responsibility |
| :--- | :--- |
| `src/trip_replay.h` | `TripStep`, `Light` enum, function prototypes. |
| `src/trip_replay.c` | `load_trip_log`, `is_moving_step`, `format_step`, `format_event`, `light_for_step`, `light_command`, `replay_trip`, `free_trip`. |
| `src/config.h` | `FEATURE_TRIP_REPLAY` (D7). |
| Robot control application menu (C) | Option "Replay a completed trip" (asks the log and calls `replay_trip`). |
| `tests/test_trip_replay.c` | Unity tests (TDD #453). |

Sprint 2 assembly used: `format_command` (lights), `get_event` and `get_step_event` (events), `trim_string` (input).

### Skeletons

```c
/* src/trip_replay.h */
#ifndef TRIP_REPLAY_H
#define TRIP_REPLAY_H

typedef enum { STEP_MOVE, STEP_SHOP, STEP_ELEVATOR, STEP_DELIVERY, STEP_STATION } StepType;
typedef enum { LIGHT_RB = 0x01, LIGHT_RS = 0x02, LIGHT_GB = 0x04,
               LIGHT_GS = 0x08, LIGHT_YB = 0x10 } Light;

typedef struct {
    int number;
    StepType type;
    char from[64];
    char to[64];
    float level;
    float minutes;
    float battery;
    short event;     /* index in the event table, 0 = Nothing */
    short penalty;
    int action;      /* 1 Call António, 2 Return to station, 3 Continue */
} TripStep;

/* Reads the log; *steps is allocated with malloc/realloc. Returns the number of steps, -1 on error. */
int load_trip_log(const char *path, TripStep **steps);

int  is_moving_step(const TripStep *step);                        /* AC1 */
void format_step(const TripStep *step, char *out, int size);       /* AC1 */
void format_event(const TripStep *step, char *table[], int n,
                  char *out, int size);                            /* AC2 */
Light light_for_step(const TripStep *step, int last);              /* AC3, A3 */
unsigned char light_command(Light light);                          /* AC3: format_command("sli", light) */
void replay_trip(TripStep *steps, int count, char *table[], int n);
void free_trip(TripStep *steps);

#endif
```

```c
/* src/trip_replay.c (part) */
unsigned char light_command(Light light)
{
    /* TODO: return (unsigned char) format_command("sli", (int) light); */
    return 0;
}

void replay_trip(TripStep *steps, int count, char *table[], int n)
{
    Light current = LIGHT_GS;
    /* TODO for each step:
     *   light = light_for_step(&steps[i], i == count - 1);
     *   if (light != current) { print "[LIGHT] sli 0x.. (..)"; current = light; }
     *   format_step → print; if (steps[i].event != 0) format_event → print
     *   wait for Enter (q stops)
     */
}
```

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USAC08:** simulated trip and its log (contract above).
- **NFR12 (Sprint 2):** `format_command`, `get_event`, `get_step_event`, `trim_string`.

### Downstream Dependencies (Impacted by this story)
- **None** in Sprint 3.

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| Log file | text path | Yes | Console | `trips/R0002-31.log`; must exist and be readable |
| Next / stop | Enter / `q` | Yes | Console | D6 |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| Steps | text | Console | `  -> MOVE  S001 -> Continente   3.2 min  86.8%` / `  [] SHOP  at Continente  10.0 min  86.1%` |
| Events | text | Console | `     ! Delay, penalty 10, action: Continue` |
| Lights | `sli` byte | Console (Pico later) | `[LIGHT] sli 0x90 (YB - moving or stopped during a trip)` |
| Messages | text | Console | "File not found.", "Invalid line 7 in the log.", "The trip has no steps.", "This feature is not available yet." |

Example of a replay:

```
Replay of trip R0002-31 (6 steps). Enter = next, q = stop.
[LIGHT] sli 0x90 (YB - moving or stopped during a trip)
  1 -> MOVE      S001 -> Continente          3.2 min   86.8%
  2 [] SHOP      at Continente              10.0 min   86.1%
     ! Delay, penalty 10, action: Continue
  3 -> MOVE      Continente -> Elevator 2    4.5 min   85.2%
  4 [] ELEVATOR  at Elevator 2 (level 1)     5.0 min   84.9%
     ! Out-of-service elevator, penalty 0, action: Return to Robot Base Station
  5 -> MOVE      Elevator 2 -> S001          4.1 min   84.0%
  6 [] STATION   at S001                     0.0 min   84.0%
[LIGHT] sli 0x84 (GB - charging at the base station)
End of the replay.
```

---

## ⚠️ Edge Cases

- **File missing or empty:** "File not found." / "The trip has no steps."; back to the menu.
- **Invalid line (wrong number of fields, unknown type, event outside the table):** "Invalid line N in the log."; nothing is replayed; memory freed.
- **Event index outside the table:** shown as "Unknown event N".
- **Call António (action 1):** RB, and the replay goes on to the end of the log.
- **Crash / hardware failure as the last step:** RS at the end.
- **Same light in two steps:** no new command (D4).
- **Typed text with spaces at the ends:** trimmed with `trim_string` (D5).
- **`q` in the middle:** stops; memory freed.

---

## 🚧 Known Limitations

- **No Raspberry Pi Pico:** the `sli` byte is printed, not sent (A4).
- **One light at a time (A1):** two lights on at once are not used.
- **Depends on the log format of USAC08:** a change there means a change in `load_trip_log`.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC1) | Replay a log with MOVE and SHOP steps | `->` lines for moving, `[]` lines for stationary |
| **TC-02** (AC2) | Step with event 2 (Delay), penalty 10, action 3 | "! Delay, penalty 10, action: Continue" |
| **TC-03** (AC3) | Start of the trip | `[LIGHT] sli 0x90 (YB ...)` |
| **TC-04** (AC3) | Action 1 (Call António) | `[LIGHT] sli 0x81 (RB ...)` |
| **TC-05** (AC3) | End at the station, battery below 100% | `[LIGHT] sli 0x84 (GB ...)` |
| **TC-06** (§5.2.3) | Type a missing file or text with spaces | Refused / trimmed; asked again |
| **TC-07** (D7) | Build with `FEATURE_TRIP_REPLAY 0` | "This feature is not available yet." |

### Automated tests (planned, TDD #453, Unity)

| Test | Checks |
| :--- | :--- |
| `test_light_command_each_light` | YB → `0x90`, RB → `0x81`, RS → `0x82`, GB → `0x84`, GS → `0x88` |
| `test_is_moving_step` | MOVE is moving; SHOP, ELEVATOR, DELIVERY, STATION are not |
| `test_format_step_moving_and_stationary` | `->` and `[]` texts |
| `test_format_event_name_penalty_action` | name from the table, penalty, action text |
| `test_format_event_unknown_index` | "Unknown event N" |
| `test_light_for_step_rules` | the rules of A3 |
| `test_load_trip_log_valid` | number of steps and fields of a small log |
| `test_load_trip_log_invalid_line` | returns -1 |
| `test_load_trip_log_missing_file` | returns -1 |

### How to run

In the class VM, from the `ARQCP` folder:

```
make clean && make run
```

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USAC09 Trip replay](./qa-readme.md)

---

## 🧩 Related Modules & Classes

- **New:** `src/trip_replay.h`, `src/trip_replay.c`, `src/config.h`, `tests/test_trip_replay.c`
- **Sprint 2 assembly:** `format_command.s`, `get_event.s`, `get_step_event.s`, `trim_string.s`
- **Depends on:** USAC08 trip log, robot control application menu

### Flow of a replay

```
Robot control app: "Replay a completed trip"
└─ asks the log (fgets + trim_string)          ← §5.2.3
   ├─ load_trip_log(path, &steps)              ← malloc / realloc
   ├─ replay_trip(steps, count, table, n)
   │  └─ for each step:
   │     ├─ light_for_step → light_command     ← AC3 (format_command "sli")
   │     ├─ format_step                         ← AC1
   │     └─ format_event (get_event)            ← AC2
   └─ free_trip(steps)                          ← free
```

---

## 🤖 Generative AI Use

---

## 🏁 Definition of Done (DoD)

- [ ] Acceptance Criteria verified by someone other than the author (`doc/USAC09/qa-readme.md`, #457)
- [ ] C unit tests written first and passing (`make run` in the class VM), no failing tests in `main`; unfinished code behind a feature flag (D7)
- [ ] C and RV32IM assembly for Linux, following the RISC-V calling convention (§5.2.2)
- [ ] Every array dynamically allocated and freed when no longer used (§7.4.2.1)
- [ ] Sprint 2 assembly functions used where they apply (§5.2.2, §7.4.2.1)
- [ ] Console input refuses wrong input (§5.2.3)
- [ ] Light indicator commands built with `format_command` (`sli`)
- [ ] `doc/USAC09/readme.md` and `qa-readme.md` complete
- [ ] Assigned Work table in `doc/readme.md` updated (DEV and QA)
- [ ] Available from the robot control application menu
- [ ] Images and figures in SVG (NFR05)
- [ ] Estimate (h) and Spent (h) filled in the story and its sub-issues
