# 🧪 QA & Test Documentation: [USAC03] Set up the robot stations from export-stations.csv

* **User Story Reference:** [USAC03: Set up the robot stations from export-stations.csv](./readme.md) (issue #416, sub-issues #417 to #419; QA #420)
* **Author (DEV):** João Teixeira
* **QA Lead / Owner:** Tiago Teixeira
* **Target Environment:** Linux with the RISC-V toolchain (`riscv32-linux-gcc`, `qemu-riscv32`), the same as the class VM
* **Build / Release Version:** Sprint 3, `main` at `f7bbc36`, tested on 2026-12-11
* **QA Status:** 🟢 **Pass**

---

## 🎯 QA Strategy & Scope

### In-Scope
* A stations file in the format of USLP18 is loaded and listed (AC1, A1).
* A file with a wrong line is rejected as a whole, with an error message (AC2, A2 to A7).
* A new valid file replaces the stations; a rejected file keeps them (A8).
* Console: empty path refused and asked again; end of the input (§5.2.3).

### Out-of-Scope
* Option 1 of the robot control application menu: not linked yet. The console option `import_stations_from_console` was called directly (see setup).

---

## 🛠️ Test Environment & Setup

* **Unit tests**, from the `ARQCP` folder:
  ```bash
  make clean && make run
  ```
* **Console option with real files:** the menu option is not linked yet, so a small QA program (`qa-console.c`, kept outside the project) calls `import_stations_from_console(stdin, stdout, &stations, &count)` exactly as the menu will, linked with the objects of `make`. The files used: the sample of USLP18 (`doc/USLP18/samples/export-stations.csv`) and copies of it with one change each.

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1) | Sample file of USLP18 | Functional | — | 1. Import `export-stations.csv` | `2 stations` and the list with S001 Station North (level 0, capacity 10) and S002 Station South (level 1, capacity 8) | 🟢 | 2026-12-11 | |
| **TC-02** (AC1, A1) | Levels -1 and 0.5 | Functional | TC-01 | 1. Import a file with levels `-1` and `0.5` | Both stations loaded, levels `-1` and `0.5` in the list | 🟢 | 2026-12-11 | |
| **TC-03** (AC2) | Wrong header | Functional | TC-02 | 1. Import a file with header `station;...` | `The file was rejected: line 1: wrong header (expected "station_id;name;level;longitude;latitude;max_capacity")` | 🟢 | 2026-12-11 | |
| **TC-04** (AC2) | Missing value | Functional | TC-02 | 1. Remove the capacity of line 3 | `line 3: wrong number of fields (6 expected)` | 🟢 | 2026-12-11 | |
| **TC-05** (AC2) | Longitude not a number | Functional | TC-02 | 1. Longitude `west` on line 3 | `line 3: longitude is not a number` | 🟢 | 2026-12-11 | |
| **TC-06** (AC2, A4) | Repeated id | Functional | TC-02 | 1. S001 on lines 2 and 3 | `line 3: repeated station id S001` | 🟢 | 2026-12-11 | |
| **TC-07** (§5.2.3) | Enter without a path | Functional | — | 1. Enter 2. The sample file | `Invalid path: type the path of the file.`, the question again, then the file is imported | 🟢 | 2026-12-11 | |
| **TC-08** (AC2, A2, A4) | Rules of USLP14 | Functional | TC-02 | 1. Capacity `7` 2. Id `A001` | `line 3: capacity must be an even number from 6 to 12`; `line 2: station id must be S and three digits (for example S001)` | 🟢 | 2026-12-11 | |
| **TC-09** (A8) | Second valid file | Functional | TC-02 | 1. Import a file with S003 and S004 | `The 2 station(s) loaded before are replaced.` and the new list | 🟢 | 2026-12-11 | |
| **TC-10** (AC2, A5) | Missing file | Functional | TC-02 | 1. Path of a file that does not exist | `The file was rejected: cannot open the file ...` | 🟢 | 2026-12-11 | |
| **TC-11** (A8) | Rejected file keeps the stations | Functional | TC-03 to TC-08, TC-10 | 1. Check the stations after each rejected file | Still 2 stations loaded after every rejected file | 🟢 | 2026-12-11 | |
| **TC-12** | End of the input | Functional | — | 1. End the input at the path question | The option returns 0 and nothing changes | 🟢 | 2026-12-11 | |
| **TC-13** (AC1, AC2) | Unit tests | Automated | — | 1. `make clean && make run` | The 30 USAC03 tests pass (26 of `test_stations.c`, 4 of the CSV reader), no warnings | 🟢 | 2026-12-11 | |

### Execution Log

* `make clean && make run`: **290 Tests 0 Failures 0 Ignored, OK**; no compiler warnings (`-Wall -Wextra -fanalyzer`). USAC03: 30 tests, all passing.
* The console runs gave exactly the messages in the table. After each rejected file the program still had the 2 stations of the file before (`loaded: 2 stations`).
* The first import has no "replaced" message; the next valid imports show `The 2 station(s) loaded before are replaced.`

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| | No defects found. | | | | | |

**Remarks:**
* The readme still says that `make run` in the class VM is to be run; it was run in this QA (290 tests, 0 failures).
* Option 1 of the robot control application menu still says "This option is not linked yet." (#480).

---

## 🤖 Unit Tests

* **Related App:** ARQCP robot control application (C and RV32IM assembly)
* **Related Code:** `stations.c`, `csv_line.c`, `trim_string.s`
* **Automated Tests:** `test_stations.c` (26), CSV reader (4)
* **Execution:** `make clean && make run` (RISC-V toolchain, `qemu-riscv32`)
* **QA result:** 290 tests, 0 failures (30 of USAC03)

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 13 of 13
* **Passed:** 13
* **Failed:** 0
* **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Stations loaded | 🟢 Pass | TC-01, TC-02, TC-09, TC-13 | |
| AC2 - Wrong format | 🟢 Pass | TC-03 to TC-06, TC-08, TC-10, TC-11, TC-13 | |

### Final QA Recommendation

> **Pass.** Valid files are loaded and listed, every wrong file is rejected as a whole with a clear message, and the loaded stations are kept or replaced as decided (A8). All 290 tests pass.

* [x] **QA Sign-off Approved**
* **Signed By:** Tiago Teixeira
* **Date:** 2026-12-11
