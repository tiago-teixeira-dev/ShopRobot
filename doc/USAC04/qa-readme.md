# 🧪 QA & Test Documentation: [USAC04] Define the initial fleet of robots from export-robots.csv

* **User Story Reference:** [USAC04: Define the initial fleet of robots from export-robots.csv](./readme.md) (issue #421, sub-issues #422 to #425; QA #426)
* **Author (DEV):** Carlos Pires
* **QA Lead / Owner:** João Teixeira
* **Target Environment:** class VM (RISC-V toolchain and `qemu-riscv32`) for `make run` and `count_robots_in_station.s`; the QA ran the C tests on x86 Linux (gcc 14 in Docker) with C stand-ins of the assembly functions.
* **Build / Release Version:** Sprint 3, `main` at `3ef42fa`, tested on 2026-12-12 (x86) and 2026-12-13 (class VM)
* **QA Status:** 🟢 **PASS WITH REMARKS** (2026-12-13). AC1 to AC4 pass in the unit tests on x86 and in the class VM with the real `count_robots_in_station.s` (313 tests, 0 failures); one documentation remark (QA-01).

---

## 🎯 QA Strategy & Scope

### In-Scope
* Valid file loads every robot and shows the fleet (AC1).
* Wrong format or missing data rejects the file with a message (AC2).
* Robot of a station that was not loaded is refused (AC3).
* Station capacity not exceeded (AC4), counted with `count_robots_in_station` (assembly).
* §7.4.2.1 (dynamic array), §5.2.3 (console path), menu option 2.

### Out-of-Scope
* Loading the stations (USAC03) and the export of the file (USLP18).

---

## 🛠️ Test Environment & Setup

* **Class VM**, from `ARQCP`: `make clean && make run`; `make app` → option 1 (stations), option 2 (robots).
* **QA PC (x86):** every C test except the unit tests of the assembly functions, `gcc -fsanitize=address,undefined`, C stand-ins of the assembly functions (`count_robots_in_station` rewritten in C for the run).

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1) | Valid file loads the fleet | Unit | — | `test_robots_valid_file_loads_every_robot`, `..._every_status_and_the_limits_are_accepted`, `..._text_fields_are_cleaned_with_trim_string`, `..._crlf_lines_...`, `..._many_robots_grow_the_array`, `..._print_lists_the_fleet` | Every robot loaded and listed | 🟢 | 2026-12-12 | — |
| **TC-02** (AC2) | Wrong format or missing data | Unit | — | `..._wrong_header_...`, `..._missing_empty_or_header_only_file_...`, `..._wrong_number_of_fields_...`, `..._empty_field_...`, `..._value_that_is_not_a_number_...`, `..._value_out_of_range_...`, `..._unknown_status_or_cooling_...`, `..._wrong_or_repeated_id_...`, `..._line_too_long_...`, `..._valid_lines_before_a_wrong_line_are_not_kept` | File rejected, message, nothing kept | 🟢 | 2026-12-12 | — |
| **TC-03** (AC3) | Station not loaded | Unit | — | `..._station_not_loaded_rejects_the_file`, `..._no_stations_loaded_rejects_the_file`, `test_menu_option_2_without_stations_asks_for_them_first` | Refused with a message | 🟢 | 2026-12-12 | — |
| **TC-04** (AC4) | Station capacity | Unit | — | `..._full_station_rejects_the_file`, `..._station_exactly_full_is_accepted` | Over capacity rejected; exactly full accepted | 🟢 | 2026-12-12 | — |
| **TC-05** (§5.2.3) | Console option | Unit | — | `test_robots_console_*` (5), `test_menu_option_2_loads_the_robots` | Empty path refused and asked again; new file replaces the fleet; rejected file keeps it | 🟢 | 2026-12-12 | — |
| **TC-06** | Unit tests in the class VM (real assembly) | Regression | — | `make clean && make run` | 0 failures, `test_count_robots_in_station_*` PASS | 🟢 | 2026-12-13 | — |
| **TC-07** | Code and documents | Review | — | Read `src/robots.c`, readme | `realloc` growth, capacity via `count_robots_in_station`, readme matches | 🟡 | 2026-12-12 | QA-01 |

### Execution Log

* **TC-01..05:** x86 build at `3ef42fa`: `220 Tests 0 Failures 0 Ignored` / `OK`, no leaks; the 26 `test_robots_*` and the 2 `test_menu_option_2_*` tests PASS.
* **TC-06:** class VM (antiX, `riscv32-linux-gcc` 14.2.0 Buildroot, `qemu-riscv32`), `main` at `3ef42fa`, 2026-12-13: `make clean && make run` → `313 Tests 0 Failures 0 Ignored` / `OK`. The build gives one `-fanalyzer` warning, in `tests/test_menu.c:126` (menu skeleton, #480, not this US). The 26 `test_robots_*` and the 5 `test_count_robots_in_station_*` tests PASS with the real assembly.
* **TC-07:** `src/robots.c:201` grows the array with `realloc`; `:226` checks the capacity with `count_robots_in_station`; `trim_string` on the text fields (`:101-103`). Option 2 is linked in `src/menu.c` without a feature flag, while the readme (D9) says the menu option must be behind a flag (QA-01).

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **QA-01** | `doc/USAC04/readme.md:209` (D9): "The menu option must be behind a flag until the robot control application exists", but option 2 is linked without a flag (`src/menu.c`, case 2). The menu exists now (#480), so D9 is out of date. | Low | Low | Open | — | — |

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 7 of 7
* **Passed:** 6 (+1 with a remark, TC-07)
* **Failed:** 0
* **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Robots loaded | 🟢 | TC-01, TC-06 | x86 and class VM |
| AC2 - Wrong format or missing data | 🟢 | TC-02, TC-06 | x86 and class VM |
| AC3 - Existing station | 🟢 | TC-03, TC-06 | x86 and class VM |
| AC4 - Station capacity | 🟢 | TC-04, TC-06 | class VM with the real `count_robots_in_station.s` |

### Code Review

* [x] Every array dynamically allocated and freed (TC-07, no leaks under ASan)
* [x] Sprint 2 assembly used (`trim_string`) and a new assembly function (`count_robots_in_station`)
* [x] Console input refuses wrong input (TC-05)
* [x] Available from the menu (option 2)
* [x] No failing tests in `main` in the class VM (TC-06)

### Final QA Recommendation

> AC1 to AC4 are met in the unit tests on x86 and in the class VM with the real assembly. Verdict: 🟢 PASS WITH REMARKS; QA-01 is a documentation fix only.

* [x] **QA Sign-off Approved**
* **Signed By:** João Teixeira
* **Date:** 2026-12-13
