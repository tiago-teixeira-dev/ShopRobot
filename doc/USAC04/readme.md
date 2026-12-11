# [USAC04] Define the initial fleet of robots from export-robots.csv

* **Priority:** P1
* **Issue:** #421 (sub-issues #422 to #426; #426 is the QA)
* **Module / Component:** ARQCP / Robot control application (C and RV32IM assembly for Linux)
* **Status:** In progress (DEV done: #422 to #425; 31 tests pass on the PC and `count_robots_in_station` was run on RV32 with QEMU; `make run` in the class VM: 292 tests, 0 failures after the link to option 2; linked to option 2 of the robot control application menu; waiting for QA #426)

---

## 👤 User Story Description

**As a** Maintenance Operator  
**I want** to define the initial fleet of robots by importing the robots file exported by the back-office, each robot in a known station  
**So that** the robot and station applications start with the real fleet

The file `export-robots.csv` is written by the back-office in USLP18. It is read line by line with the CSV line reader of USAC03 into a dynamic array of robots. Each robot must be in a station loaded by USAC03, and no station may get more robots than its maximum capacity. If any line is wrong, the whole file is rejected with an error message.

**Source:** Project statement V3, USAC04 ("Each line in the CSV file must follow the data structure defined in USLP18"; "The system must reject the file and display an error message if the format is incorrect or some data is missing"; "Each robot has to be assigned to one existing station"; "The maximum capacity of each robot station cannot be exceeded").

---

## 💬 Customer Specifications & Clarifications

* The format is the one of the CSV contract of USLP18 (`doc/USLP18/readme.md`, sample in `doc/USLP18/samples/export-robots.csv`): UTF-8, separator `;`, `.` as decimal point, first line with the column names, one robot per line, booleans `0` / `1`.
* "Reject the file": nothing is kept from a wrong file, not even the lines that were right.
* Statement §7.4.2.1: every array is dynamically allocated and freed, the Sprint 2 assembly functions are used, and at least one assembly function takes a struct as a parameter.

### Forum answers (ARQCP forum, Prof. Paulo Baltarejo Sousa)

The answers given in the USAC03 threads apply to every import of Sprint 3 (USAC03 to USAC06):

| Date | Thread | Answer | Used in |
| :--- | :--- | :--- | :--- |
| 03/12 | "USAC03" (d=8321) | "You have to perform **syntax and semantic validations**." | A3, A4, A5, D4 |
| 03/12 | "USAC03" (d=8321) | "Each file specifies a scenario. Therefore, if a new file is imported, it **should replace the existing one**." | A7, D8 |
| 02/12 | "USAC03-USAC06 - CSV import files format" (d=8282) | Questions about the format "should be redirected to the LAPR3 course": the format is the one of USLP18. | |

### Assumptions (to be confirmed with the team)

| ID | Assumption | Reason |
| :--- | :--- | :--- |
| A1 | Any error, also a station that was not loaded (AC3) or a full station (AC4), **rejects the whole file**. | Same rule as USAC03; each file is a scenario (forum 03/12), so a half-loaded fleet would be a different scenario. Decided with the team. |
| A2 | A robot **without a station** (empty `station_id`) is an error ("missing data"), even if it is `BUSY`. | AC3: each robot is in one existing station. Agreed with the USLP18 developer (Tiago Teixeira): since the bugfix #470, the export writes every robot with the station it belongs to, so a robot without a station only comes from a wrong file. |
| A3 | The robot id is "R" and four digits (`R0002`) and is unique in the file. The station id follows USAC03 ("S" and three digits). | Semantic validation (forum); ids of the database and of USLP15. |
| A4 | `battery` from 0 to 100; `status` is one of `READY`, `BUSY`, `CHARGING`, `MAINTENANCE`; `cooling` is `0` or `1`. | The values of the database (`ROBOT` table) and of the contract. |
| A5 | `max_weight_kg` greater than 0 and at most 30; `max_volume_l` greater than 0 and at most 80. | The limits of the fleet in USLP15 (AC2). |
| A6 | `level`, `longitude` and `latitude` are required numbers (longitude -180 to 180, latitude -90 to 90), but they are **not compared** with the point of the station. | USLP18 writes the point of the station; the statement does not ask to compare them. |
| A7 | The stations must be loaded first (USAC03). Importing a new robots file **replaces** the fleet already loaded; a rejected file leaves it as it was. | Forum 03/12. Without stations no robot can be in an existing station. |
| A8 | A file with the header only, an empty file and a missing file are rejected. A line with more than 254 characters is wrong. Lines may end with `\n` or `\r\n`; the last line may have no line break. | Same rules as USAC03 (A5, A6). |

---

## ✅ Acceptance Criteria

* **AC1 - Robots loaded:** Given I am a Maintenance Operator and a robots file whose lines follow the format defined in USLP18, When I import it, Then every robot is loaded and I see the fleet.
* **AC2 - Wrong format or missing data:** Given I am a Maintenance Operator and a robots file with a wrong format or missing data, When I import it, Then the file is rejected and I see an error message.
* **AC3 - Existing station:** Given I am a Maintenance Operator and a robot whose station was not loaded, When I import the file, Then the robot is refused with an error message, because each robot must be in one existing station.
* **AC4 - Station capacity:** Given I am a Maintenance Operator and more robots for a station than its maximum capacity, When I import the file, Then the station capacity is not exceeded and I see an error message.

---

## 🚦 Definition of Ready (DoR)

* **Clear User Story:** As a / I want / So that, persona Maintenance Operator.
* **Acceptance Criteria Defined:** AC1 to AC4, copied from the issue.
* **Dependencies Identified:** USAC03 (stations and CSV line reader), USLP18 (format), NFR12 (`trim_string`).
* **Inputs/Outputs Mapped:** see below.
* **Estimation Complete:** sub-issues #422 to #426 (4 h).

---

## 🔒 Non-Functional Requirements

* C and RV32IM assembly for Linux, RISC-V calling convention (§5.2.2).
* Every array dynamically allocated and freed when no longer used (§7.4.2.1): the array of robots grows with `realloc` and is freed by `free_robots`.
* Sprint 2 assembly function used (§7.4.2.1): `trim_string` cleans the text fields.
* At least one assembly function with a struct as a parameter (§7.4.2.1): `count_robots_in_station` receives the array of `Robot`.
* Console input refuses wrong input (§5.2.3): an empty path is refused and asked again.
* C unit tests (Unity), written first (§5.2.2).

---

## 🔗 Found Out Dependencies

### Upstream (required before starting)

* **USAC03** (João Teixeira): `Station`, `load_stations`, `csv_split`, `csv_strip_eol`.
* **USLP18** (Tiago Teixeira): the file format; every robot exported with its station since the bugfix #470 (A2).
* **NFR12** (Sprint 2): `trim_string`.

### Downstream (impacted by this story)

* **USAC05:** "The robot has to be registered in the system": uses the loaded fleet to check the robot of each order.
* **USAC06** and the simulation: start from the robots and their stations.

---

## 📥 Input & Output Data

### Input

The path of `export-robots.csv`, typed in the console, and the stations already loaded by USAC03.

```
robot_id;battery;status;station_id;level;longitude;latitude;max_weight_kg;max_volume_l;cooling
R0002;87.00;READY;S001;0;-8.65600000;41.18000000;25.00;80.00;0
R0005;64.50;READY;S002;1;-8.65300000;41.18200000;25.00;80.00;1
```

| Column | Type in C | Rule |
| :--- | :--- | :--- |
| `robot_id` | `char id[8]` | "R" and four digits, unique in the file |
| `battery` | `double` | decimal number, 0 to 100 |
| `status` | `char status[12]` | `READY`, `BUSY`, `CHARGING` or `MAINTENANCE` |
| `station_id` | `char station_id[8]` | required; a station loaded by USAC03 (AC3); the station is not full (AC4) |
| `level` | `double` | decimal number (`-1`, `0`, `0.5`) |
| `longitude` | `double` | decimal number, -180 to 180 |
| `latitude` | `double` | decimal number, -90 to 90 |
| `max_weight_kg` | `double` | greater than 0, at most 30 |
| `max_volume_l` | `double` | greater than 0, at most 80 |
| `cooling` | `int` | `0` or `1` |

A number is `[-]digits` or `[-]digits.digits`, as in USAC03. Every field is required ("missing data").

### Output

```
Path of export-robots.csv: ../doc/USLP18/samples/export-robots.csv
2 robots
id     | station | status      | battery | level | max kg | max l | cooling
R0002  | S001    | READY       |   87.00 |     0 |  25.00 | 80.00 | no
R0005  | S002    | READY       |   64.50 |     1 |  25.00 | 80.00 | yes
```

A wrong file:

```
The file was rejected: line 3: station S009 was not loaded
```

| Message | When |
| :--- | :--- |
| `load the stations first (USAC03)` | no station is loaded |
| `cannot open the file X` | the file does not exist or cannot be read |
| `the file is empty` / `the file has no robots` | no header / header only |
| `line 1: wrong header (expected "...")` | the first line is not the header of the contract |
| `line N: wrong number of fields (10 expected)` | fewer or more than ten values (a blank line too) |
| `line N: empty X` | any empty field, for example `empty station id` (A2) |
| `line N: robot id must be R and four digits (for example R0002)` | id |
| `line N: battery is not a number` / `battery must be from 0 to 100` | battery |
| `line N: unknown status X` | status |
| `line N: X is not a number` / `X out of range (...)` | level, longitude, latitude, maximum weight and volume |
| `line N: cooling must be 0 or 1` | cooling |
| `line N: repeated robot id X` | the same robot twice |
| `line N: station X was not loaded` | AC3 |
| `line N: station X is full (capacity C)` | AC4 |
| `line N: the line is too long (254 characters at most)` | line longer than the buffer |
| `Invalid path: type the path of the file.` / `Invalid path: too long.` | console: empty or too long path; asked again |
| `The N robot(s) loaded before are replaced.` | console: a new file was imported over a loaded fleet |
| `The file was rejected: ...` | console: the message of the rule that failed; the fleet loaded before stays |

---

## 🧱 Design

```c
typedef struct {
    char id[8];             /* offset 0:  robot_id, "R" and four digits */
    char station_id[8];     /* offset 8:  station of the robot (USAC03) */
    char status[12];        /* offset 16: READY, BUSY, CHARGING or MAINTENANCE */
    int cooling;            /* offset 28: 0 or 1 */
    double battery;         /* offset 32: 0 to 100 */
    double level;           /* offset 40 */
    double longitude;       /* offset 48 */
    double latitude;        /* offset 56 */
    double max_weight;      /* offset 64: kg */
    double max_volume;      /* offset 72: litres */
} Robot;                    /* 80 bytes */
```

The offsets are written in the struct because the assembly function reads `station_id` at offset 8 and moves 80 bytes from one robot to the next.

| Function | File | Responsibility |
| :--- | :--- | :--- |
| `load_robots(path, stations, station_count, &robots, &count, error, size)` | `src/robots.c` | Reads the file into a dynamic array (AC1). Checks the format and the data (AC2), the station of each robot (AC3) and the capacity (AC4). On any error, frees what was read, returns 0 and writes the message with the line number. |
| `count_robots_in_station(robots, count, station_id)` | `src/count_robots_in_station.s` | Assembly, with a struct as a parameter: counts the robots of the array whose `station_id` is the given one. Used for AC4. |
| `free_robots(robots)` | `src/robots.c` | Frees the array (accepts `NULL`). |
| `print_robots(out, robots, count)` | `src/robots.c` | Writes the fleet (AC1). |
| `import_robots_from_console(in, out, stations, station_count, &robots, &count)` | `src/robots.c` | Console option: asks the path (refuses an empty one), imports, shows the fleet or the error. A new file replaces the fleet in `*robots` (A7); a rejected one leaves it. For the menu of the robot control application. |

### Sequence diagram

![Sequence diagram of USAC04](./sequence-diagram.svg)

Source: [sequence-diagram.puml](./sequence-diagram.puml)

### Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| D1 | The lines are read with `fgets` and cut with `csv_split` of USAC03; the numbers with `strtol` / `strtod` after checking the characters. | Same reader as USAC03 (its D2); `atoi` and `atof` would accept `10x`. |
| D2 | The whole file is read into the array first; the caller only gets the array if every line was right. | AC2 and A1: the whole file is rejected. |
| D3 | The array starts with 8 robots and doubles with `realloc` when full. | The number of robots is not known before reading. |
| D4 | The station of a robot is searched in the stations of USAC03 by id; then `count_robots_in_station` counts the robots already read for that station, and the robot is refused if that number is already the `max_capacity`. | AC3 and AC4; the check is done line by line, so the message says which line went over the capacity. |
| D5 | `count_robots_in_station` is written in assembly and receives the array of `Robot`. | §7.4.2.1 asks for at least one assembly function with a struct as a parameter; counting by station is small and easy to test. |
| D6 | `trim_string` (Sprint 2) is applied to `robot_id`, `status` and `station_id` before they are checked. | Reuses the Sprint 2 function (§7.4.2.1). |
| D7 | `import_robots_from_console` receives the input and output streams. | Tested with temporary files, without a keyboard (as USAC03, D6). |
| D8 | The fleet loaded is owned by the caller (`Robot *` and `count`); a successful import frees the old array and stores the new one, a rejected file changes nothing. | Forum 03/12: each file is a scenario and replaces the previous one. |
| D9 | The tests were written before the code (#422) behind `#ifdef FEATURE_USAC04`, so that `main` kept building; the flag was removed in #424, when the code was complete. The menu option must be behind a flag until the robot control application exists. | No failing tests in `main` (DoD); same idea as USAC02 (D5) and USAC03 (D7). |

---

## ⚠️ Edge Cases

* No stations loaded: rejected before the file is opened (A7).
* File that does not exist, empty file, header only: rejected (A8).
* Wrong header, blank line, a field missing or one too many: rejected.
* Robot with empty station, level and point (as USLP18 wrote a `BUSY` robot before the bugfix #470): rejected as missing data (A2).
* Station `S009` not loaded: rejected at that line (AC3).
* Station with capacity 6 and 7 robots in the file: the 7th robot is the line rejected (AC4).
* Same robot id twice: rejected.
* Battery `-1`, `100.5`, `abc`; status `ready` or `OFF`; cooling `2` or `yes`; weight `0` or `30.5`; volume `81`: rejected.
* Valid lines before a wrong one: not kept.
* A second file imported: replaces the fleet; if the second is wrong, the first stays.
* Windows line breaks and a last line without line break: accepted.
* More robots than the first size of the array (8): the array grows.
* No memory: "not enough memory", everything freed.
* Console input that ends before a path is typed: the option stops and returns 0.

---

## 🧪 Functional Tests / Validation

| Scenario | Steps | Expected result |
| :--- | :--- | :--- |
| TC-01 (AC1) | Load the stations sample, then the robots file with R0002 and R0005 | "2 robots" and the fleet |
| TC-02 (AC2) | Change the header | "line 1: wrong header" |
| TC-03 (AC2) | Remove a value of a line, or leave the station empty | "wrong number of fields" / "empty station id" |
| TC-04 (AC2) | Type `abc` as battery, `OFF` as status, `2` as cooling | The message of the field |
| TC-05 (AC3) | A robot in `S009` | "line N: station S009 was not loaded" |
| TC-06 (AC4) | A station with capacity 6 and 7 robots | "line N: station S001 is full (capacity 6)" |
| TC-07 | Import robots before the stations | "load the stations first (USAC03)" |
| TC-08 | Import a second valid file | "The 2 robot(s) loaded before are replaced." and the new fleet |
| TC-09 | Press Enter without a path | "Invalid path: type the path of the file." and the question again |

### Automated tests (`tests/test_robots.c` 26 tests and `tests/test_count_robots_in_station.c` 5 tests, written first, #422)

| Test | Checks |
| :--- | :--- |
| `test_robots_valid_file_loads_every_robot` | AC1: every value of both robots |
| `test_robots_print_lists_the_fleet` | AC1 |
| `test_robots_every_status_and_the_limits_are_accepted` | AC1, A4, A5: the four states, battery 0 and 100, 30 kg and 80 l |
| `test_robots_text_fields_are_cleaned_with_trim_string` | D6 |
| `test_robots_crlf_lines_and_last_line_without_line_break_are_accepted` | A8 |
| `test_robots_many_robots_grow_the_array` | D3 |
| `test_robots_wrong_header_rejects_the_file` | AC2 |
| `test_robots_missing_empty_or_header_only_file_is_rejected` | AC2, A8 |
| `test_robots_wrong_number_of_fields_rejects_the_file` | AC2 |
| `test_robots_empty_field_rejects_the_file` | AC2, A2 (empty station of a `BUSY` robot) |
| `test_robots_value_that_is_not_a_number_rejects_the_file` | AC2 |
| `test_robots_value_out_of_range_rejects_the_file` | AC2, A4, A5 |
| `test_robots_unknown_status_or_cooling_rejects_the_file` | AC2, A4 |
| `test_robots_wrong_or_repeated_id_rejects_the_file` | AC2, A3 |
| `test_robots_station_not_loaded_rejects_the_file` | AC3 |
| `test_robots_full_station_rejects_the_file` | AC4 |
| `test_robots_station_exactly_full_is_accepted` | AC4: capacity 6 and 6 robots |
| `test_robots_no_stations_loaded_rejects_the_file` | A7 |
| `test_robots_line_too_long_rejects_the_file` | A8 |
| `test_robots_valid_lines_before_a_wrong_line_are_not_kept` | AC2, A1 |
| `test_robots_null_arguments_return_0_and_free_robots_accepts_null` | NULL input |
| `test_robots_console_*` (5 tests) | Import and list, empty path asked again, new file replaces the fleet, rejected file keeps it, end of input |
| `test_count_robots_in_station_*` (5 tests) | Assembly: offsets of the struct, robots of one station, only the first `count`, whole id compared, empty or invalid arguments |

### How to run

In the class VM, from the `ARQCP` folder:

```
make clean && make run
```

The prototype of the assembly function is in `src/robots.h`, next to the `Robot` struct it uses.

Result on 08/12/2026: **31 tests, 0 failures** on a PC (host C compiler, Unity, `-Wall -Wextra -fanalyzer`, AddressSanitizer without errors), with C stand-ins for `trim_string` and `count_robots_in_station`, because the PC has no RISC-V toolchain. `count_robots_in_station.s` itself was assembled for RV32IMD and run with `qemu-riscv32` on the cases of `test_count_robots_in_station.c` (12 checks, 0 failures). On 11/12/2026, `make clean && make run` in the class VM (RISC-V toolchain, `qemu-riscv32`): **290 tests, 0 failures, 0 ignored, OK**, every test `PASS`, including the 31 tests of USAC04. `make app` builds and starts the Robot Control App.

---

## 🧪 QA & Test Documentation

See `qa-readme.md` (#426, to be done by another team member).

---

## 🧩 Related Modules & Classes

* New: `src/robots.h`, `src/robots.c`, `src/count_robots_in_station.s`, `tests/test_robots.c`, `tests/test_count_robots_in_station.c`, `doc/USAC04/sequence-diagram.puml` and `.svg`
* Changed: `tests/main.c` (31 `RUN_TEST`, plus 2 of the menu), `src/menu.c` (option 2), `tests/test_menu.c` (`test_menu_option_2_without_stations_asks_for_them_first`, `test_menu_option_2_loads_the_robots`)
* Used from USAC03: `Station`, `load_stations`, `csv_split`, `csv_strip_eol`
* Sprint 2 assembly used: `trim_string.s`
* Used by: USAC05 (robot registered), robot control application menu (`import_robots_from_console`)

---

## 🤖 Generative AI Use

* **Tool:** Claude (Anthropic).
* **Purpose:** support for this documentation of USAC04. The author chose the rules and the design and is able to explain them.

---

### 🏁 Definition of Done (DoD)

* [ ] **Acceptance Criteria verified** by someone other than the author (`qa-readme.md`, #426).
* [x] **C unit tests written first** and passing (`make run` in the class VM), no failing tests in `main`: written first; `make run` in the class VM on 11/12/2026: 292 tests (with the 2 menu tests of option 2), 0 failures, 0 ignored.
* [x] **C and RV32IM assembly for Linux**, RISC-V calling convention (§5.2.2).
* [x] **Every array dynamically allocated and freed** (§7.4.2.1).
* [x] **Sprint 2 assembly functions used** (`trim_string`) and one assembly function with a struct (`count_robots_in_station`).
* [x] **Console input refuses wrong input** (§5.2.3).
* [x] **Available from the robot control application menu**: option 2 calls `import_robots_from_console` with the stations and the robots of `AppState`; without stations it says "Load the robot stations first (option 1)." Option 1 (USAC03) still has to be linked to load the stations from the menu.
* [x] **Assigned Work table** in `doc/readme.md` updated (DEV and QA).
* [x] **Images and figures in SVG** (NFR05): `sequence-diagram.svg`.
* [ ] **Estimate (h) and Spent (h)** filled in the story and its sub-issues.
* [x] **Generative AI use declared** (§3.6).
