# [USAC03] Set up the robot stations from export-stations.csv

* **Priority:** P1
* **Issue:** #416 (sub-issues #417 to #420; #420 is the QA)
* **Module / Component:** ARQCP / Robot control application (C and RV32IM assembly for Linux)
* **Status:** In progress (DEV done, 30 tests pass on the PC; `make run` with the RISC-V toolchain still to be run in the class VM; waiting for QA #420 and for the robot control application menu)

---

## 👤 User Story Description

**As a** Maintenance Operator  
**I want** to set up the robot stations by importing the stations file exported by the back-office  
**So that** the robot and station applications know every station

The file `export-stations.csv` is written by the back-office in USLP18. It is read line by line with a CSV line reader into a dynamic array of stations. If any line does not follow the format, the whole file is rejected with an error message.

**Source:** Project statement V3, USAC03 ("Each line in the CSV file must follow the data structure defined in USLP18"; "The system must reject the file and display an error message if the format is incorrect").

---

## 💬 Customer Specifications & Clarifications

* The format is the one of the CSV contract of USLP18 (`doc/USLP18/readme.md`, sample in `doc/USLP18/samples/export-stations.csv`): UTF-8, separator `;`, `.` as decimal point, first line with the column names, one station per line.
* "Reject the file": nothing is kept from a wrong file, not even the lines that were right.

### Forum answers (ARQCP forum, Prof. Paulo Baltarejo Sousa)

| Date | Thread | Answer | Used in |
| :--- | :--- | :--- | :--- |
| 03/12 | "USAC03" (d=8321) | "You have to perform **syntax and semantic validations**": besides the format, the capacity must follow the USLP14 rule (even number from 6 to 12) and the id must follow it too ("S" and three digits). | A2, A4, A7, D9 |
| 03/12 | "USAC03" (d=8321) | "Each file specifies a scenario. Therefore, if a new file is imported, it **should replace the existing one**." | A8, D8 |
| 02/12 | "USAC03-USAC06 - CSV Files" (d=8180) | Sample files were attached (`ARQCP-Sample-Files-Sprint3.zip`); "feel free to create your own files as well". This story uses the sample of USLP18. | |
| 02/12 | "USAC03-USAC06 - CSV import files format" (d=8282) | Questions about the format of the coordinates, dates, separator and header "should be redirected to the LAPR3 course": the format is the one of USLP18. | A1 |

### Assumptions (to be confirmed with the team)

| ID | Assumption | Reason |
| :--- | :--- | :--- |
| A1 | The **level is a decimal number**, not a whole number (`-1`, `0`, `0.5`). | `CsvExportWriter.levelText` writes "without useless zeros" (0.0 → `0`, 0.5 → `0.5`). |
| A2 | The **capacity is a whole number, even, from 6 to 12** (the rule of USLP14). | Forum 03/12: syntax **and** semantic validations. The USLP18 text says "capacities with 2 decimals", but its sample and its writer give `10`: to confirm with the USLP18 developer. |
| A3 | `longitude` is from -180 to 180 and `latitude` from -90 to 90. | A value outside is not a place on Earth, so the line is wrong. |
| A4 | The station id is "S" and three digits (`S001`); the name has 1 to 63 characters after `trim_string`. Ids are unique in the file. | Forum 03/12 and USLP14 (id pattern). A station that appears twice is a wrong file. |
| A7 | The station **name is unique** in the file, ignoring upper and lower case. | USLP14 forum answer F3 (the name is unique). |
| A8 | Importing a new file **replaces** the stations already loaded; a rejected file leaves them as they were. | Forum 03/12. |
| A5 | A file with the header only (no station), an empty file and a missing file are rejected. | Nothing would be set up; the operator should know. |
| A6 | A line with more than 254 characters is wrong (it is not cut). Lines may end with `\n` or `\r\n`; the last line may have no line break. | The line buffer has a fixed size; a cut line could look valid. |

---

## ✅ Acceptance Criteria

* **AC1 - Stations loaded:** Given I am a Maintenance Operator and a stations file whose lines follow the format defined in USLP18, When I import it, Then every station is loaded and I see the list of stations.
* **AC2 - Wrong format:** Given I am a Maintenance Operator and a stations file with a line in a wrong format, When I import it, Then the whole file is rejected and I see an error message.

---

## 🚦 Definition of Ready (DoR)

* **Clear User Story:** As a / I want / So that, persona Maintenance Operator.
* **Acceptance Criteria Defined:** AC1 and AC2, copied from the issue.
* **Dependencies Identified:** none (the format of USLP18 is the contract with its sample file).
* **Inputs/Outputs Mapped:** see below.
* **Estimation Complete:** sub-issues #417 to #420 (3 h).

---

## 🔒 Non-Functional Requirements

* C and RV32IM assembly for Linux, RISC-V calling convention (§5.2.2).
* Every array dynamically allocated and freed when no longer used (§7.4.2.1): the array of stations grows with `realloc` (8, 16, 32, …) and is freed by `free_stations`.
* Sprint 2 assembly function used (§7.4.2.1): `trim_string` cleans the name of each station.
* Console input refuses wrong input (§5.2.3): an empty path is refused and asked again.
* C unit tests (Unity), written first (§5.2.2).

---

## 🔗 Found Out Dependencies

### Upstream (required before starting)

* **USLP18** (Tiago Teixeira): the file format. Until it is Done, the sample file of the contract is used (the tests contain the same two lines).
* **NFR12** (Sprint 2): `trim_string`.

### Downstream (impacted by this story)

* **USAC04** (Carlos Pires): can use `Station`, `csv_split` and `csv_strip_eol` for the robots file, and the loaded stations to check the station of each robot.
* **USAC05, USAC06:** can reuse `csv_split` and `csv_strip_eol`.

---

## 📥 Input & Output Data

### Input

The path of `export-stations.csv`, typed in the console.

```
station_id;name;level;longitude;latitude;max_capacity
S001;Station North;0;-8.65600000;41.18000000;10
S002;Station South;1;-8.65300000;41.18200000;8
```

| Column | Type in C | Rule |
| :--- | :--- | :--- |
| `station_id` | `char id[8]` | "S" and three digits, unique in the file |
| `name` | `char name[64]` | 1 to 63 characters after `trim_string`, unique in the file (case ignored) |
| `level` | `double` | decimal number (`-1`, `0`, `0.5`) |
| `longitude` | `double` | decimal number, -180 to 180 |
| `latitude` | `double` | decimal number, -90 to 90 |
| `max_capacity` | `int` | whole number, even, from 6 to 12 |

A number is `[-]digits` or `[-]digits.digits`: no spaces, no exponent (`1e3`), no `nan` or `inf`.

### Output

```
Path of export-stations.csv: ../doc/USLP18/samples/export-stations.csv
2 stations
id     | name                     | level | longitude    | latitude     | capacity
S001   | Station North            |     0 |  -8.65600000 |  41.18000000 | 10
S002   | Station South            |     1 |  -8.65300000 |  41.18200000 | 8
```

A wrong file:

```
The file was rejected: line 3: longitude is not a number
```

| Message | When |
| :--- | :--- |
| `cannot open the file X` | the file does not exist or cannot be read |
| `the file is empty` / `the file has no stations` | no header / header only |
| `line 1: wrong header (expected "...")` | the first line is not the header of the contract |
| `line N: wrong number of fields (6 expected)` | fewer or more than six values (a blank line too) |
| `line N: empty station id` / `station id must be S and three digits (for example S001)` | id |
| `line N: empty station name` / `station name too long (63 characters at most)` | name |
| `line N: level is not a number` | level |
| `line N: longitude is not a number` / `longitude out of range (-180 to 180)` | longitude |
| `line N: latitude is not a number` / `latitude out of range (-90 to 90)` | latitude |
| `line N: capacity is not a whole number` / `capacity must be an even number from 6 to 12` | capacity |
| `line N: repeated station id X` / `repeated station name X` | the same id or name twice |
| `line N: the line is too long (254 characters at most)` | line longer than the buffer |
| `Invalid path: type the path of the file.` / `Invalid path: too long.` | console: empty or too long path; asked again |
| `The N station(s) loaded before are replaced.` | console: a new file was imported over a loaded one |
| `The file was rejected: ...` | console: the message of the rule that failed; the stations loaded before stay |

---

## 🧱 Design

```c
typedef struct {
    char id[16];
    char name[64];
    double level;
    double longitude;
    double latitude;
    int max_capacity;
} Station;
```

| Function | File | Responsibility |
| :--- | :--- | :--- |
| `csv_split(line, sep, fields, max)` | `src/csv_line.c` | The CSV line reader: cuts a line in place at each separator; -1 if there are more fields than `max`. Shared with the next imports. |
| `csv_strip_eol(line)` | `src/csv_line.c` | Removes `\n` or `\r\n` at the end of the line. |
| `load_stations(path, &stations, &count, error, size)` | `src/stations.c` | Reads the file into a dynamic array (AC1). On any wrong line, frees what was read, returns 0 and writes the message with the line number (AC2). |
| `free_stations(stations)` | `src/stations.c` | Frees the array (accepts `NULL`). |
| `print_stations(out, stations, count)` | `src/stations.c` | Writes the list of stations (AC1). |
| `import_stations_from_console(in, out, &stations, &count)` | `src/stations.c` | Console option: asks the path (refuses an empty one), imports, shows the list or the error. A new file replaces the stations already in `*stations` (A8); a rejected one leaves them. For the menu of the robot control application. |

### Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| D1 | The line is read with `fgets` into a fixed buffer and cut with `csv_split`; the numbers are read with `strtol` / `strtod` after checking the characters. | Simple C code that is easy to explain; `atoi` and `atof` would accept `10x` and `abc` as numbers. |
| D2 | `csv_split` and `csv_strip_eol` are in their own file. | USAC04, USAC05 and USAC06 read the same kind of file; they do not need to copy the reader. |
| D3 | The whole file is read into the array first; the caller only gets the array if every line was right. | AC2: the whole file is rejected. |
| D4 | The array starts with 8 stations and doubles with `realloc` when full. | The number of stations is not known before reading; no fixed limit. |
| D5 | `trim_string` (Sprint 2) is applied to the name before it is checked. | Reuses the Sprint 2 function; "Station   East " and "Station East" are the same name. |
| D6 | `import_stations_from_console` receives the input and output streams. | The console option is tested with temporary files, without a keyboard. |
| D7 | No feature flag inside the module: the code is complete. The menu option must be behind a flag until the robot control application exists. | Same as USAC02 (D5): there is no menu to add the option to yet. |
| D8 | The stations loaded are owned by the caller (`Station *` and `count`); a successful import frees the old array and stores the new one, a rejected file changes nothing. | Forum 03/12: each file is a scenario and replaces the previous one; the operator does not lose the working scenario because of a typo in the new file. |
| D9 | The semantic rules are checked in `parse_line`: id "S" + 3 digits, capacity even from 6 to 12, name unique (case ignored). | Forum 03/12: syntax **and** semantic validations; the rules are the ones of USLP14. |

---

## ⚠️ Edge Cases

* File that does not exist, empty file, header only: rejected with a message (A5).
* Wrong header (for example `id;name;...`): rejected at line 1.
* Blank line in the middle of the file: "wrong number of fields".
* Valid lines before a wrong one: not kept.
* Level `1e3`, capacity `8.5`, capacity `10x`, longitude empty: rejected.
* Capacity `7`, `4` or `14` (not an even number from 6 to 12), id `A001`, `s001`, `S1` or `S0001`: rejected.
* Same name twice, even with other letter case (`Station North` and `station NORTH`): rejected.
* A second file imported: replaces the stations of the first; if the second is wrong, the first stays.
* Capacity larger than a 32-bit integer: rejected (does not fit).
* Windows line breaks (`\r\n`) and a last line without line break: accepted.
* More stations than the first size of the array (8): the array grows (tested with 40).
* No memory: "not enough memory", everything freed.
* Console input that ends before a path is typed: the option stops and returns 0.

---

## 🧪 Functional Tests / Validation

| Scenario | Steps | Expected result |
| :--- | :--- | :--- |
| TC-01 (AC1) | Import the sample file of USLP18 | "2 stations" and the two lines of the list |
| TC-02 (AC1) | Import a file with level `-1` and `0.5` | Both stations loaded |
| TC-03 (AC2) | Change the header | "line 1: wrong header" |
| TC-04 (AC2) | Remove a value of a line | "line N: wrong number of fields (6 expected)" |
| TC-05 (AC2) | Type `west` as longitude | "line N: longitude is not a number" |
| TC-06 (AC2) | Repeat a station id | "line N: repeated station id S001" |
| TC-08 (AC2) | Capacity `7`, or id `A001` | "capacity must be an even number from 6 to 12" / "station id must be S and three digits" |
| TC-09 | Import a second valid file | "The 2 station(s) loaded before are replaced." and the new list |
| TC-07 | Press Enter without a path | "Invalid path: type the path of the file." and the question again |

### Automated tests (`tests/test_stations.c`, 30 tests)

| Test | Checks |
| :--- | :--- |
| `test_stations_valid_file_loads_every_station` | AC1: the sample file, every value of both stations |
| `test_stations_level_may_be_negative_or_a_decimal` | AC1, A1 |
| `test_stations_name_is_cleaned_with_trim_string` | D5 |
| `test_stations_crlf_lines_and_last_line_without_line_break_are_accepted` | A6 |
| `test_stations_many_stations_grow_the_array` | D4: 40 stations |
| `test_stations_print_lists_every_station` | AC1: the list |
| `test_stations_wrong_header_rejects_the_file` | AC2 |
| `test_stations_missing_empty_or_header_only_file_is_rejected` | AC2, A5 |
| `test_stations_wrong_number_of_fields_rejects_the_file` | AC2: too few, too many, blank line |
| `test_stations_value_that_is_not_a_number_rejects_the_file` | AC2: level, longitude, latitude, capacity (`8.5`, `ten`, `10x`, `1e3`) |
| `test_stations_value_out_of_range_rejects_the_file` | AC2, A2, A3 |
| `test_stations_empty_id_or_name_rejects_the_file` | AC2 |
| `test_stations_capacity_outside_the_rule_of_uslp14_rejects_the_file` | AC2, A2: `7`, `4`, `14`, `11` |
| `test_stations_id_outside_the_rule_of_uslp14_rejects_the_file` | AC2, A4: `A001`, `s001`, `S1`, `S0001`, `S00A` |
| `test_stations_repeated_name_rejects_the_file` | AC2, A7 |
| `test_stations_id_or_name_too_long_rejects_the_file` | AC2, A4 |
| `test_stations_repeated_id_rejects_the_file` | AC2, A4 |
| `test_stations_line_too_long_rejects_the_file` | AC2, A6 |
| `test_stations_valid_lines_before_a_wrong_line_are_not_kept` | AC2: the whole file is rejected |
| `test_stations_null_arguments_return_0_and_free_stations_accepts_null` | NULL input |
| `test_stations_console_*` (6 tests) | Import and list, empty path asked again, new file replaces the loaded stations (A8), rejected file keeps them, error shown, end of input |
| `test_csv_split_*` and `test_csv_strip_eol_*` (4 tests) | The CSV line reader |

Result on 03/12/2026: **30 tests, 0 failures**, compiled with `-Wall -Wextra` without warnings. The tests were written before the code.

This run was made **on a PC** (C compiler of the host, Unity, `tests/test_stations.c`, `src/stations.c`, `src/csv_line.c`), with a C copy of `trim_string` standing in for the RISC-V one, because the PC has no RISC-V toolchain. `make clean && make run` in the class VM (95 tests of Sprint 2 and USAC02 + the 30 of USAC03 = 125 expected) is **still to be run**.

### How to run

In the class VM, from the `ARQCP` folder:

```
make clean && make run
```

The tests write a temporary file `test_stations_tmp.csv` in the working folder and remove it at the end.

---

## 🧪 QA & Test Documentation

See `qa-readme.md` (#420, to be done by another team member).

---

## 🧩 Related Modules & Classes

* New: `src/csv_line.h`, `src/csv_line.c`, `src/stations.h`, `src/stations.c`, `tests/test_stations.c`
* Changed: `tests/main.c` (30 `RUN_TEST`)
* Sprint 2 assembly used: `trim_string.s`
* Used by: USAC04 to USAC06 (`csv_split`, `csv_strip_eol`), robot control application menu (`import_stations_from_console`)

---

## 🤖 Generative AI Use

* **Tool:** Claude (Anthropic).
* **Purpose:** support for the tests, the C code and this documentation of USAC03. The author reviewed the code and is able to explain it.

---

### 🏁 Definition of Done (DoD)

* [ ] **Acceptance Criteria verified** by someone other than the author (`qa-readme.md`, #420).
* [ ] **C unit tests written first** and passing (`make run` in the class VM), no failing tests in `main`: written first; 30 tests pass on the PC (stand-in `trim_string`); `make run` in the VM still to be run.
* [x] **C and RV32IM assembly for Linux**, RISC-V calling convention (§5.2.2).
* [x] **Every array dynamically allocated and freed** (§7.4.2.1).
* [x] **Sprint 2 assembly functions used** (`trim_string`).
* [x] **Console input refuses wrong input** (§5.2.3).
* [ ] **Available from the robot control application menu** (`import_stations_from_console`, when the application exists).
* [ ] **Assigned Work table** in `doc/readme.md` updated (DEV and QA).
* [ ] **Estimate (h) and Spent (h)** filled in the story and its sub-issues.
* [x] **Generative AI use declared** (§3.6).
