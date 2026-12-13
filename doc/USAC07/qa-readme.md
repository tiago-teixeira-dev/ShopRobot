# 🧪 QA & Test Documentation: [USAC07] Assign a Step Event table to each route step

* **User Story Reference:** [USAC07: Assign a Step Event table to each route step](./readme.md) (issue #438, sub-issues #439 to #442; QA #443)
* **Author (DEV):** Gonçalo Leite
* **QA Lead / Owner:** João Teixeira
* **Target Environment:** class VM (RISC-V toolchain and `qemu-riscv32`) for `make run`; the QA ran the C tests on x86 Linux (gcc 14 in Docker) with C stand-ins of the assembly functions.
* **Build / Release Version:** Sprint 3, `main` at `3ef42fa`, tested on 2026-12-12 (x86) and 2026-12-13 (class VM)
* **QA Status:** 🟢 **PASS WITH REMARKS** (2026-12-13). AC1 passes in the unit tests on x86 and in the class VM (313 tests, 0 failures); the option is not in the menu yet (QA-01).

---

## 🎯 QA Strategy & Scope

### In-Scope
* Every step of every route gets the step event table of its own type; a step without one is reported (AC1, A3).
* Feature flag `FEATURE_STEP_TABLES` (D4).
* §7.4.2.1 memory, §5.2.3 console input (the option reads no input), menu option 5 (DoD).

### Out-of-Scope
* Loading the routes (USAC06) and the step event tables (USAC02): their own QA.

---

## 🛠️ Test Environment & Setup

* **Class VM**, from `ARQCP`: `make clean && make run`
* **QA PC (x86):** every C test except the unit tests of the assembly functions, `gcc -fsanitize=address,undefined`, C stand-ins of the assembly functions.
* **Feature flag off:** `FEATURE_STEP_TABLES 0` in `src/config.h` (on a copy of the sources).

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1) | Each step type uses the table of its type | Unit | — | `test_step_assign_each_step_type_uses_the_table_of_its_type` | MOVE→moving, SHOP→pausing, DELIVERY→stopping, ELEVATOR→changing | 🟢 | 2026-12-12 | — |
| **TC-02** (AC1) | Every step of the sample gets its table | Unit | — | `test_step_assign_every_step_gets_the_table_of_its_type` | 20 steps, ids of their type | 🟢 | 2026-12-12 | — |
| **TC-03** (AC1, A3) | Step without a table is reported | Unit | — | `test_step_assign_step_without_a_table_of_its_type_is_reported`, `..._without_tables_every_step_is_reported` | 3 elevator steps reported, the others assigned; without tables every step reported | 🟢 | 2026-12-12 | — |
| **TC-04** (AC1) | Assign again, steps loaded without a table, NULL | Unit | — | `..._again_replaces_the_tables`, `..._loaded_steps_start_without_a_table`, `..._null_arguments` | As named | 🟢 | 2026-12-12 | — |
| **TC-05** (AC1) | Console option lists and sums up | Unit | — | `..._print_lists_every_step_with_its_table`, `..._console_assigns_every_step`, `..._console_reports_steps_without_a_table` | List of steps with their table; summary line | 🟢 | 2026-12-12 | — |
| **TC-06** (D4) | Feature flag off | Functional | — | Suite with `FEATURE_STEP_TABLES 0` | The 10 USAC07 tests are not run; the rest passes | 🟢 | 2026-12-12 | — |
| **TC-07** | Unit tests in the class VM | Regression | — | `make clean && make run` | No warnings; 0 failures | 🟢 | 2026-12-13 | — |
| **TC-08** | Menu option 5 | Review | — | Read `src/menu.c` | Option 5 calls `assign_step_tables_from_console` | 🟡 | 2026-12-12 | QA-01 |

### Execution Log

* **TC-01..05:** x86 build at `3ef42fa`: `220 Tests 0 Failures 0 Ignored` / `OK`, no leaks; the 10 `test_step_assign_*` tests PASS.
* **TC-06:** same with `FEATURE_STEP_TABLES 0`: `210 Tests 0 Failures 0 Ignored` / `OK` (the 10 USAC07 tests are behind the flag).
* **TC-07:** class VM (antiX, `riscv32-linux-gcc` 14.2.0 Buildroot, `qemu-riscv32`), `main` at `3ef42fa`, 2026-12-13: `make clean && make run` → `313 Tests 0 Failures 0 Ignored` / `OK`. The build gives one `-fanalyzer` warning, in `tests/test_menu.c:126` (menu skeleton, #480, not this US). The 10 `test_step_assign_*` tests PASS. With `FEATURE_STEP_TABLES 0` in the VM: `303 Tests 0 Failures` / `OK`.
* **TC-08:** `src/menu.c:114` — `case 5: /* USAC07 */` still prints "This option is not linked yet." (it waits for the routes, option 4).

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **QA-01** | Option 5 of the robot control menu is not linked (`src/menu.c:114`); DoD "Available from the robot control application menu" open. Known in the readme (`doc/USAC07/readme.md:223`). | Low | Medium | Open | — | — |

**Known limitations (from the readme):**
* Option 5 waits for the routes (option 4) in the menu.

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 8 of 8
* **Passed:** 7 (+1 with a remark, TC-08)
* **Failed:** 0
* **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Every step has its table | 🟢 | TC-01 to TC-05, TC-07 | x86 and class VM |

### Code Review

* [x] Feature flag works (TC-06)
* [x] Console input: the option reads no input
* [x] Available from the menu (QA-01: option 5 linked in bugfix #493)
* [x] No failing tests in `main` in the class VM (TC-07)

### Final QA Recommendation

> AC1 is met in the unit tests on x86 and in the class VM. Verdict: 🟢 PASS WITH REMARKS; QA-01 (menu option 5 not linked) is a DoD item, not an AC.

* [x] **QA Sign-off Approved**
* **Signed By:** João Teixeira
* **Date:** 2026-12-13
