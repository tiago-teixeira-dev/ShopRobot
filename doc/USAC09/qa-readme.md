# 🧪 QA & Test Documentation: [USAC09] Replay a completed delivery trip in the console, with the robot's lights

* **User Story Reference:** [USAC09: Replay a completed delivery trip in the console, with the robot's lights](./readme.md) (issue #452, sub-issues #453 to #456; QA #457)
* **Author (DEV):** Tiago Teixeira
* **QA Lead / Owner:** João Teixeira
* **Target Environment:** class VM (or Linux with the RISC-V toolchain `riscv32-linux-gcc` and `qemu-riscv32`); Raspberry Pi Pico W with the firmware `ARQCP/pico/pico_shoprobot` and the three LEDs of doc/PICO (only for TC-14)
* **Build / Release Version:** Sprint 3, `main` at `3ef42fa`, tested on 2026-12-12 (x86 Linux, gcc 14 in Docker, with C stand-ins of the assembly functions) and on 2026-12-13 in the class VM (real assembly) and on the Pico W
* **QA Status:** 🟢 **PASS WITH REMARKS** (2026-12-13). Every AC passes in the class VM (`make run`, 313 tests, 0 failures) and the six light bytes were seen on the Pico LEDs; one documentation remark (QA-01).

---

## 🎯 QA Strategy & Scope

### In-Scope
* Moving steps (`MOVE`) shown with `->` and stationary steps (`SHOP`, `DELIVERY`, `ELEVATOR`) with `[]` (AC1, D2).
* Event of a step: name from the global table (`get_event`), penalty and action; unknown index (AC2, D3).
* Light indicators: YB during the trip, RB when António is called, RS / GB / GS at the end, a command only when the light changes; byte built with `format_command("sli", …)` (AC3, A3, D4).
* Reading the log written by USAC08 (`write_trip_log`) into a dynamic array (D1); whole log rejected on any wrong line (D9).
* Console: path read with `fgets` + `trim_string`, wrong input refused and asked again (D5, §5.2.3); Enter / `q` (D6).
* Feature flag `FEATURE_TRIP_REPLAY` (D7).
* The `sli` bytes on the Pico LEDs (A4).

### Out-of-Scope
* The trip simulation and how the log is produced (USAC08, its own QA).
* The menu of the robot control application: it does not exist yet; the option is `replay_trip_from_console` (readme, Known Limitations).
* Sending the bytes from the replay to the Pico: the replay prints them (A4).

---

## 🛠️ Test Environment & Setup

* **Build and unit tests**, from the `ARQCP` folder:
  ```bash
  make clean && make run
  ```
* **Only look at the USAC09 lines** of the output:
  ```bash
  make run 2>&1 | grep -E "test_trip_replay|Tests|OK|FAIL"
  ```
* **Pico LEDs (TC-14)**, on the PC with the Pico on USB (doc/PICO §5.2). Terminal 1:
  ```bash
  stty -F /dev/ttyACM0 115200 raw -echo
  cat /dev/ttyACM0
  ```
  Terminal 2, one byte at a time: `printf '\x90' > /dev/ttyACM0` (then `\x81`, `\x82`, `\x84`, `\x88`, `\x80`).
* **Feature flag off (TC-13):** in `src/config.h` set `FEATURE_TRIP_REPLAY 0`, run `make clean && make run`, then set it back to `1`.

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** | Unit tests | Automated | — | 1. `make clean && make run` | Builds with no warnings; `219 Tests 0 Failures`, `OK`; the 19 `test_trip_replay_*` tests PASS | 🟢 | 2026-12-13 | |
| **TC-02** (AC1) | Moving and stationary steps | Automated | TC-01 | 1. Look at `is_moving_step`, `format_step_moving`, `format_step_stationary` | PASS: `-> MOVE … S001 -> Continente`, `[] SHOP at Continente`, `[] ELEVATOR … (level 1)` | 🟢 | 2026-12-12 |  |
| **TC-03** (AC1) | Whole replay | Automated | TC-01 | 1. Look at `replay_shows_steps_events_and_lights` | PASS: two `-> MOVE` lines, `[] SHOP`, `[] DELIVERY`, "End of the replay." | 🟢 | 2026-12-12 |  |
| **TC-04** (AC2) | Event name, penalty and action | Automated | TC-01 | 1. Look at `format_event_name_penalty_action`, `format_event_each_action` | PASS: `Delay, penalty 10, action: Continue`; `Call António`; `Return to the robot base station` | 🟢 | 2026-12-12 |  |
| **TC-05** (AC2) | Event outside the table | Automated | TC-01 | 1. Look at `format_event_unknown_index` | PASS: `Unknown event 42` | 🟢 | 2026-12-12 |  |
| **TC-06** (AC3) | Bytes of the lights | Automated | TC-01 | 1. Look at `light_command_each_light` | PASS: RB `0x81`, RS `0x82`, GB `0x84`, GS `0x88`, YB `0x90` | 🟢 | 2026-12-12 |  |
| **TC-07** (AC3, A3) | Light of each moment | Automated | TC-01 | 1. Look at `light_for_step_rules`, `light_at_end_rules` | PASS: YB, RB with Call António; GB below 100%, GS at 100%, GB after a return, RS after Call António | 🟢 | 2026-12-12 |  |
| **TC-08** (AC3, D4) | Light only when it changes | Automated | TC-01 | 1. Look at `replay_shows_steps_events_and_lights`, `aborted_trip_lights` | PASS: `sli 0x90` once, then `sli 0x84`; aborted trip `0x90` → `0x81` → `0x82` | 🟢 | 2026-12-12 |  |
| **TC-09** (D1) | Log of USAC08 read into a dynamic array | Automated | TC-01 | 1. Look at `load_valid_log`, `reads_what_usac08_writes`, `load_many_steps_grow_the_array` | PASS: fields read; what `write_trip_log` writes is read back; 50 steps | 🟢 | 2026-12-12 |  |
| **TC-10** (D9) | Wrong log rejected | Automated | TC-01 | 1. Look at `load_invalid_line_is_rejected`, `load_missing_or_empty_log` | PASS: "Invalid line 3 in the log.", "File not found.", "The trip has no steps."; nothing kept | 🟢 | 2026-12-12 |  |
| **TC-11** (D5, §5.2.3) | Console refuses wrong input | Automated | TC-01 | 1. Look at `console_refuses_wrong_input_and_asks_again` | PASS: "The path is required.", "File not found.", then the path with spaces is trimmed and replayed | 🟢 | 2026-12-12 |  |
| **TC-12** (D6) | `q` stops; end of input | Automated | TC-01 | 1. Look at `q_stops_the_replay`, `end_of_input_and_null_arguments` | PASS: "Replay stopped." after one step; end of input returns 0; NULL arguments do not crash | 🟢 | 2026-12-12 |  |
| **TC-13** (D7) | Feature flag off | Functional | — | 1. `FEATURE_TRIP_REPLAY 0` in `src/config.h` 2. `make clean && make run` 3. Set it back to 1 | Only `console_refuses_wrong_input_and_asks_again` fails, because the option answers "This feature is not available yet." | 🟢 | 2026-12-12 |  |
| **TC-14** (A4) | LEDs on the Pico | Hardware | Pico with the firmware and the three LEDs | 1. Send `\x90`, `\x81`, `\x82`, `\x84`, `\x88`, `\x80` (setup) | Yellow blinking; red blinking; red steady; green blinking; green steady; all off | 🟢 | 2026-12-13 | |
| **TC-15** (§7.4.2.1) | Dynamic memory | Code Review | — | 1. Read `load_trip_log`, `add_line`, `replay_trip_from_console` | Array grown with `realloc`; freed with `trip_log_free` at the end and on every error; no fixed-size array of steps | 🟢 | 2026-12-12 |  |
| **TC-16** (§5.2.2) | Sprint 2 assembly used | Code Review | — | 1. Read `trip_replay.c` | `format_command` in `light_command`, `get_event` in `format_event`, `trim_string` in `replay_trip_from_console` | 🟢 | 2026-12-12 |  |
| **TC-17** (NFR05) | Readme matches the code | Code Review | — | 1. Compare `doc/USAC09/readme.md` with `src/trip_replay.h` and `src/trip_replay.c` | Functions, decisions, messages and contract match the code | 🟡 | 2026-12-12 | QA-01 |

### Execution Log

* **TC-01:** class VM (antiX, `riscv32-linux-gcc` 14.2.0 Buildroot, `qemu-riscv32`), `main` at `3ef42fa`, 2026-12-13: `make clean && make run` → `313 Tests 0 Failures 0 Ignored` / `OK`. The build gives one `-fanalyzer` warning, in `tests/test_menu.c:126` (menu skeleton, #480, not this US). The 20 `test_trip_replay_*` tests PASS (there are 20 now, see QA-01). With `FEATURE_TRIP_REPLAY 0` in the VM: `313 Tests 1 Failures`, only `test_trip_replay_console_refuses_wrong_input_and_asks_again` (as in TC-13).
* **TC-02 to TC-12 (x86 equivalent of TC-01):** every C test of `ARQCP` except the unit tests of the assembly functions themselves, built with gcc 14 (`-fsanitize=address,undefined`) and C stand-ins of the assembly functions, `main` at `3ef42fa`: `220 Tests 0 Failures 0 Ignored` / `OK`, no memory leaks reported. The 20 `test_trip_replay_*` tests PASS, including `test_trip_replay_sends_the_light_bytes_to_the_pico` (#479).
* **TC-13:** same build with `FEATURE_TRIP_REPLAY 0` (on a copy of the sources): `220 Tests 1 Failures` — only `test_trip_replay_console_refuses_wrong_input_and_asks_again: Expected 1 Was 0`, as expected.
* **TC-14:** Pico W attached to the class VM (`/dev/ttyACM0`, `stty 115200 raw -echo`), one byte every 5 s: `0x90`, `0x81`, `0x82`, `0x84`, `0x88`, `0x80` (00:23:11 to 00:23:36). The LEDs showed yellow blinking, red blinking, red steady, green blinking, green steady and all off, in this order (seen by the QA).
* **TC-15:** `add_line` grows the array with `realloc` (`src/trip_replay.c:168-173`); ASan reported no leaks in TC-02..12.
* **TC-16:** `get_event` (`src/trip_replay.c:305`), `format_command` (`:343`), `trim_string` (`:443`).
* **TC-17:** readme matches the code (option 7 of the menu, bytes sent to the Pico, A4), except the number of tests (QA-01).

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **QA-01** | `doc/USAC09/readme.md:117` and `:247` still say 19 tests / 219 tests; after #479 there are 20 `test_trip_replay_*` tests (`tests/main.c`). | Low | Low | Open | — | — |

**Known limitations (from the readme):**
* The menu of the robot control application does not exist yet; the option is `replay_trip_from_console`.
* The replay prints the `sli` byte; it does not send it to the Pico (A4).
* The log of USAC08 has no step for the way back; the light at the end comes from the last action and battery (A3).

---

## 🤖 Unit Tests

* **Related App:** `ARQCP` (robot control application)
* **Related Code:** `src/trip_replay.h`, `src/trip_replay.c`, `src/config.h` (`FEATURE_TRIP_REPLAY`); uses `src/trip_sim.h` and `src/trip_log.c` (USAC08), `src/csv_line.c` (USAC03)
* **Automated Tests:** `tests/test_trip_replay.c` (19 tests), registered in `tests/main.c`
* **Execution:** `make clean && make run`
* **Author result:** 219 tests, 0 failures (2026-12-10)
* **QA result:** 20/20 `test_trip_replay_*` PASS on x86 (TC-02..12) and in the class VM, `313 Tests 0 Failures` (TC-01)

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 17 of 17
* **Passed:** 16 (+1 with a remark, TC-17)
* **Failed:** 0
* **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Moving and stationary steps | 🟢 | TC-01, TC-02, TC-03 | x86 and class VM |
| AC2 - Random events | 🟢 | TC-01, TC-04, TC-05 | x86 and class VM |
| AC3 - Light indicators | 🟢 | TC-06, TC-07, TC-08, TC-14 | LEDs seen on the Pico |

### Code Review

* [x] Comments on the functions of `trip_replay.h`
* [x] Every array dynamically allocated and freed (TC-15)
* [x] Sprint 2 assembly functions used where they apply (TC-16)
* [x] RISC-V calling convention respected (C calling the assembly functions; real assembly in the VM, TC-01)
* [x] Console input refuses wrong input (TC-11)
* [x] Feature flag works (TC-13)
* [ ] Readme matches the code (TC-17)
* [x] No failing tests in `main` (TC-01)

### Final QA Recommendation

> AC1, AC2 and AC3 are met: unit tests on x86 and in the class VM (313 tests, 0 failures) and the LEDs on the Pico. Verdict: 🟢 PASS WITH REMARKS; QA-01 (number of tests in the readme) and the readme item of the code review are documentation fixes only.

* [x] **QA Sign-off Approved**
* **Signed By:** João Teixeira
* **Date:** 2026-12-13
* **Date:**