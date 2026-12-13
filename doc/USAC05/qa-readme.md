# 🧪 QA & Test Documentation: [USAC05] Get the orders from export-orders-robot.csv

* **User Story Reference:** [USAC05: Get the orders from export-orders-robot.csv](./readme.md) (issue #427, sub-issues #428 to #430; QA #431)
* **Author (DEV):** João Teixeira
* **QA Lead / Owner:** Gonçalo Leite
* **Target Environment:** class VM "ARQCP Linux" (UTM), `riscv32-linux-gcc` (Buildroot), `qemu-riscv32`
* **Build / Release Version:** Sprint 3, `main` at `756e4bb`, tested on 2026-12-12
* **QA Status:** 🟢 **Pass with remarks** (all three ACs); one DoD item still open (menu option 3, see R1)

---

## 🎯 QA Strategy & Scope

### In-Scope
* Reading a valid orders file in the format of USLP18 into a dynamic array and showing the list (AC1).
* Rejecting the whole file on a wrong format or missing data, with an error message (AC2, A1 to A4, A9).
* Refusing a sub-order whose robot is not in the fleet of USAC04, and a file read with no fleet loaded (AC3, A8).
* The console: default path, a path that is too long, a new file replacing the old orders, a rejected file keeping them (A6, A7, §5.2.3).
* Dynamic memory: the array grows with `realloc` and is freed, also when the file is rejected or an allocation fails (§7.4.2.1).
* Use of the Sprint 2 assembly function `trim_string` (§7.4.2.1).
* The file written by the back-office of USLP18 (integration).

### Out-of-Scope
* The robots file (USAC04) and the routes file (USAC06), verified in their own QA.
* The robot control application menu option 3, not linked yet (see R1).

### Method
* `make clean` and `make run` in the class VM on a clean copy of `main` (`git archive`), not on a working folder.
* A QA program (throw-away, not committed) linked with `src/orders.c`, `src/csv_line.c` and the assembly, and with `-Wl,--wrap=malloc,--wrap=realloc,--wrap=calloc,--wrap=free`, to count every allocation and free and to make the 1st, 2nd, … allocation fail on purpose. It runs 29 files (7 valid, 22 wrong), 12 allocation failures and 4 console cases.
* Code review of `src/orders.h`, `src/orders.c` and `tests/test_orders.c`; check of the commit order (tests before code).

---

## 🛠️ Test Environment & Setup

In the class VM, from the `ARQCP` folder:

```bash
make clean && make run
```

The QA program is compiled in the same folder with:

```bash
riscv32-linux-gcc -Wall -Wextra -g -march=rv32imd -mabi=ilp32d -I . -I src \
  -Wl,--wrap=malloc,--wrap=realloc,--wrap=calloc,--wrap=free \
  -o qa05.elf qa05.c src/orders.c src/csv_line.c src/*.s
qemu-riscv32 -L /home/guest/bin/bootlin/riscv32-buildroot-linux-gnu/sysroot ./qa05.elf
```

Test files: `doc/USLP18/samples/export-orders-robot.csv` and the `export-orders-robot.csv` written by option 15 of the back-office in the USLP18 QA (orders O91001 to O91003, robots R0002 and R0013). The fleet of the QA program has R0002, R0003, R0005 and R0013.

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Actual Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** | Build | Automated | Class VM | 1. `make clean` 2. `make run` | Builds with no warnings in the USAC05 files (`-Wall -Wextra -fanalyzer`) | Exit 0; no warning in `orders.c` or `test_orders.c` (the only warning is in `tests/test_menu.c:126`, another story) | 🟢 | 2026-12-12 | |
| **TC-02** (AC1 to AC3) | Unit tests | Automated | TC-01 | 1. Run `tests.elf` with `qemu-riscv32` | All tests pass, the 27 of USAC05 included | `302 Tests 0 Failures 0 Ignored`, `OK`; the 27 `test_orders_*` PASS | 🟢 | 2026-12-12 | |
| **TC-03** (AC1) | Sample file of USLP18 | Functional | QA program | 1. `load_orders` of `doc/USLP18/samples/export-orders-robot.csv` (no final line break) | 3 sub-orders loaded | Loaded, 3 sub-orders | 🟢 | 2026-12-12 | |
| **TC-04** (AC1) | File written by the back-office | Integration | USLP18 QA | 1. `load_orders` of the file exported by option 15 | 4 sub-orders loaded | Loaded, 4 sub-orders (O91001 with 6 and 7, O91002 with 8, O91003 with 9) | 🟢 | 2026-12-12 | |
| **TC-05** (AC1) | The list | Functional | TC-03 | 1. Console, path of the sample | One block per order with its sub-orders | `2 orders, 3 sub-orders`, `Order O0012` with 31 and 32, `Order O0015` with 33, each line with robot, start, delivery and `name <email>` | 🟢 | 2026-12-12 | |
| **TC-06** (AC1, A9) | CRLF, spaces, many lines | Functional | QA program | 1. CRLF file 2. Spaces around the fields 3. 100 sub-orders | All loaded; spaces removed; the array grows | 2, 1 and 100 sub-orders loaded | 🟢 | 2026-12-12 | |
| **TC-07** (A3, A5) | Dates | Functional | QA program | 1. Start after delivery 2. 29 Feb 2028 3. 29 Feb 2026 4. `24:00` 5. With seconds 6. `05/12/2026` | 1 and 2 accepted; 3 to 6 rejected | 1 and 2 loaded; 3 and 4: `start time is not a valid date and time`; 5 and 6: `start time must be YYYY-MM-DD HH:MM` | 🟢 | 2026-12-12 | |
| **TC-08** (AC2, A9) | Missing, empty and header-only file | Functional | QA program | 1. Missing file 2. Empty file 3. Header only | Rejected with a message | `cannot open the file missing.csv`, `the file is empty`, `the file has no sub-orders` | 🟢 | 2026-12-12 | |
| **TC-09** (AC2) | Wrong format | Functional | QA program | 1. Header with commas 2. 6 fields 3. 8 fields 4. Line of 300 characters | Rejected with the line number | `line 1: wrong header (expected "...")`, `line 2: wrong number of fields (7 expected)` twice, `line 2: the line is too long (254 characters at most)` | 🟢 | 2026-12-12 | |
| **TC-10** (AC2, A2, A4) | Missing or wrong data | Functional | QA program | 1. Empty email 2. Empty order id 3. `O-1` 4. Sub-order `0` and `abc` 5. Email without `@` and with a space | Rejected with a message | `empty customer email`, `empty order id`, `order id must have only letters and digits`, `sub-order id must be a whole number greater than 0` (twice), `invalid customer email` (twice) | 🟢 | 2026-12-12 | |
| **TC-11** (A1, A2) | Repeated sub-order; nothing kept | Functional | QA program | 1. Same line twice 2. A good line, then a wrong one | Rejected; nothing returned | `line 3: repeated sub-order 31 of order O0012`; `line 3: invalid customer email`; in both `orders = NULL`, `count = 0` | 🟢 | 2026-12-12 | |
| **TC-12** (AC3) | Robot not registered | Functional | QA program | 1. Robot `R0009` 2. No fleet loaded | Refused with a message | `line 2: robot R0009 is not registered`; `load the robots first (USAC04)` | 🟢 | 2026-12-12 | |
| **TC-13** (A6, A7, §5.2.3) | Console | Functional | QA program | 1. A path of 300 characters, then a good path 2. A rejected file 3. A new valid file 4. End of input | 1 refused and asked again; 2 keeps the orders; 3 replaces them; 4 returns 0 | `Invalid path: too long.` then the list (3); `The file was rejected: line 2: robot R0009 is not registered` and still 3; then 100; end of input returns 0 and keeps 100 | 🟢 | 2026-12-12 | |
| **TC-14** (§7.4.2.1) | Memory freed | Functional | QA program with the wrappers | 1. Count the blocks before and after each of the 29 files and the console cases | Every block freed, also after a rejected file | 0 blocks left after every case and at the end | 🟢 | 2026-12-12 | |
| **TC-15** (§7.4.2.1) | No memory | Functional | QA program with the wrappers | 1. Make allocation 1, 2, …, 12 fail in turn while reading a file of 100 sub-orders | Rejected (`not enough memory` or cannot open), nothing left allocated, no crash | 12 of 12 with no leak and no crash | 🟢 | 2026-12-12 | |
| **TC-16** (§7.4.2.1) | Sprint 2 assembly function | Code Review | — | 1. Read `parse_line` | `trim_string` on every field | `trim_string(f[i])` on the 7 fields, before the empty-field check | 🟢 | 2026-12-12 | |
| **TC-17** | Tests written first | Code Review | — | 1. `git log` of the USAC05 files | Tests committed before the code | `86c72e9` tests behind `FEATURE_USAC05` (#428), then `7118163` code (#429), both on 2026-12-10 | 🟢 | 2026-12-12 | |
| **TC-18** (DoD) | Readme | Documentation | — | 1. Read `readme.md` and compare with the code | ACs, forum answers, assumptions, design, tests | Complete and equal to the code; the messages of the readme are the ones seen. It still says "247 tests" (now 302 with the later stories) | 🟡 | 2026-12-12 | R2 |
| **TC-19** (DoD) | Robot control application menu | Functional | — | 1. Read case 3 of `src/menu.c` | `import_orders_from_console` from option 3 | Option 3 prints `This option is not linked yet.` | 🟡 | 2026-12-12 | R1 |

### Execution Log

* **TC-01, TC-02:** clean copy of `main` (`git archive`, `756e4bb`) in `/home/guest/qa05-…`; `make clean`, `make run`: `302 Tests 0 Failures 0 Ignored`, `OK`. The only analyzer warning is `tests/test_menu.c:126:26: warning: use of NULL where non-null expected`, not in a USAC05 file.
* **QA program:** `34 PASS, 0 FAIL`; `memory still allocated at the end: 0 blocks`. The messages quoted in the matrix are copied from its output.
* **TC-05:** the listing printed by the console:
  ```
  Path of export-orders-robot.csv [export-orders-robot.csv]: 2 orders, 3 sub-orders
  Order O0012
    sub-order | robot   | start            | delivery         | customer
    31        | R0002   | 2026-12-05 13:41 | 2026-12-05 15:00 | Ana Silva <ana.silva@mail.com>
    32        | R0005   | 2026-12-05 14:05 | 2026-12-05 15:00 | Ana Silva <ana.silva@mail.com>
  Order O0015
    sub-order | robot   | start            | delivery         | customer
    33        | R0003   | 2026-12-05 16:20 | 2026-12-05 17:30 | Rui Costa <rui.costa@mail.com>
  ```
* **Code review:** `read_rows` keeps the result of `realloc` in a temporary pointer (`grown`), so the old array is not lost when it fails; `load_orders` frees the array on any error and returns `NULL` / 0; a line longer than the buffer is detected with `strchr(line, '\n') == NULL && !feof(f)`; the robot is looked up with `strcmp` (D3); the repeated pair is found with a loop over the lines read before.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| — | No defects found. | | | | | |

**Remarks (not defects):**

| ID | Remark | Who |
| :--- | :--- | :--- |
| R1 | Option 3 of the robot control application menu still says `This option is not linked yet.` The fleet is already in `AppState` (option 2, USAC04), so `import_orders_from_console(in, out, state->robots, state->robot_count, &orders, &count)` can be linked now, with the orders kept in `AppState` and freed in `app_state_free`. Until then the DoD item "Available from the menu" stays open, as the readme says. | João Teixeira, with Tiago Teixeira (menu) |
| R2 | The readme says `247 Tests 0 Failures` (10/12); with the later stories `make run` now gives 302 tests, 0 failures. Only the number is out of date. | João Teixeira |

---

## 🤖 Unit Tests

* **Related App:** ARQCP robot control application
* **Related Code:** `src/orders.h`, `src/orders.c`
* **Automated Tests:** `tests/test_orders.c` (27 tests)
* **Execution:** `make clean && make run` in the class VM
* **Author result:** 247 tests, 0 failures (2026-12-10)
* **QA result:** 302 tests, 0 failures, the 27 of USAC05 included (2026-12-12)

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 19 of 19
* **Passed:** 19 (TC-18 and TC-19 with remarks R2 and R1)
* **Failed:** 0
* **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Orders loaded | 🟢 Pass | TC-02 to TC-07, TC-13 | The sample of USLP18 and the file written by the back-office are both loaded and listed. |
| AC2 - Wrong format or missing data | 🟢 Pass | TC-02, TC-07 to TC-11 | 20 different wrong files, each rejected with its line and reason; nothing is kept. |
| AC3 - Registered robot | 🟢 Pass | TC-02, TC-12 | Unknown robot and no fleet loaded are both refused. |

### Code Review

* [x] C and RV32IM assembly for Linux, RISC-V calling convention (§5.2.2)
* [x] Every array dynamically allocated and freed, also on errors and with no memory (TC-14, TC-15)
* [x] Sprint 2 assembly function used: `trim_string` (TC-16)
* [x] Console input refuses wrong input (TC-13)
* [x] Tests written first (TC-17)
* [x] No failing tests in `main` (TC-02)
* [x] Available from the robot control application menu (R1: option 3 linked in bugfix #493, after this QA)

### Final QA Recommendation

> **Pass with remarks.** The three acceptance criteria are met: the 27 unit tests pass, the QA program confirms every rule of the readme with 29 files, the console cases and the memory checks, and the file written by the back-office of USLP18 is read with no change. R1 (menu option 3) is a DoD item that can be done now that the fleet is in the menu; R2 is only an old number in the readme.

* [x] **QA Sign-off Approved**
* **Signed By:** Gonçalo Leite
* **Date:** 2026-12-12
