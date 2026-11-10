# 🧪 QA & Test Documentation: [NFR12] RISC-V assembly functions and C unit tests

This file has one section per group of functions reviewed by QA. The harness of #223 has its own QA review (#225).

| Group | Functions | QA sub-issue | DEV | QA status |
| :--- | :--- | :--- | :--- | :--- |
| 1 | AC05 `insert_step_event`, AC06 `get_step_event`, AC08 `format_command` | #240 | Carlos Pires | 🟡 PASS WITH REMARKS (AC08 open, sign-off pending) |

---

## 🧪 Group 1: Step event and command byte functions (AC05, AC06, AC08)

- **Requirement Reference:** [NFR12: step event and command byte functions](./readme.md) (issue #204, sub-issues #236, #237, #238 and #239; QA #240)
- **Author (DEV):** Carlos Pires
- **QA Lead / Owner:** João Teixeira
- **Target Environment:** static review of the sources on Windows 11 (no RISC-V toolchain on that computer), and `make clean` and `make run` run by the QA owner in their ARQCP class VM (antiX, `riscv32-linux-gcc`, `qemu-riscv32`)
- **Build / Release Version:** Sprint 2, `main` at commit `bd964d8` (the files of this group have not changed since `83c8b65`)
- **QA Status:** 🟡 **PASS WITH REMARKS.** The static review is finished and the VM run was done on 2026-11-10 (10 tests, 0 failures). AC08 is only partly confirmed against the statement: the section reference and the return of 0 agree, but the command table of §5.2.5.1 is still missing (QA-03). The sign-off is not given here: it is up to the QA owner.

---

## 🎯 QA Strategy & Scope

### In-Scope
- Each function against its acceptance criterion, as written in the "Original statement" of issue #204, and against `ARQCP/asm.h` (prototypes unchanged).
- RISC-V calling convention: arguments in `a0` to `a7`, result in `a0`, `ra` and any used `s0` to `s11` saved and restored, no stack misuse.
- Conventions of the pair session §6: one `.s` per function with a header comment, one `tests/test_<function>.c` per function, test names `test_<function>_<case>`, one `RUN_TEST` per test in `tests/main.c`.
- Coverage of the C unit tests: success case, every failure case of the criterion, edge cases. The cases that are missing are listed below.
- The open questions of the readme (command format, valid `op` values, argument ranges, the section reference "Subsection 3.3.1" versus §5.2.5.1) and whether the code assumes an answer.

### Out-of-Scope
- The Unity harness and `callfunc.s` (#223, QA #225) and the other NFR12 functions.
- Changing any code or test: this review only reads.
- The text of §5.2.5.1 of the statement (command byte, Figures 6 and 7). It is **not in the repository, not in the issues and has not been provided**, so the command table of AC08 cannot be checked (QA-03). The text of §5.2.6.3 (step events) was not needed: the criteria of AC05 and AC06 already give the layout of the entry.

---

## 🛠️ Test Environment & Setup

- **Sources read:** the three `ARQCP/src/*.s` files, the three `ARQCP/tests/test_*.c` files, `ARQCP/tests/main.c`, `ARQCP/asm.h`, `ARQCP/Makefile`, `doc/NFR12/readme.md` and `doc/NFR12/pair-session-224.md`.
- **Criteria read:** "Original statement" of issue #204 (NFR12AC05, AC06 and AC08). Issues #236 to #240 have no text besides the standard line. For AC08, the QA owner also pasted its current wording from the statement (`sem3-integrative-project-26-27-v2g.pdf`) on 2026-11-10: the byte is "described in Subsection 5.2.5.1" and the function "must return 0" otherwise. The text in issue #204 still says "Subsection 3.3.1", an older wording.
- **Static review:** done by reading the code on Windows 11, where there is no RISC-V toolchain.
- **VM run:** done by the QA owner on 2026-11-10 (output saved at 15:58) in their ARQCP class VM, on a copy of the `ARQCP/` folder (the 18 files tracked by `git` at commit `bd964d8`) placed in the VM's shared folder, `/media/sf_partilha/ARQCP`. The copy was checked by SHA256 against the repository before the run. The output was saved with `tee` and read by QA (see "Result of the VM run").

### Commands used in the ARQCP class VM

In the `ARQCP/` folder (the copy in the shared folder):

```
make clean
make run 2>&1 | tee qa-run-output.txt
echo "make exit code: ${PIPESTATUS[0]}" | tee -a qa-run-output.txt
```

**Expected output** (the numbers are the lines of the `RUN_TEST` calls in `tests/main.c`):

```
tests/main.c:30:test_example_sum_positive:PASS
tests/main.c:31:test_example_sum_overflow_wraps:PASS
tests/main.c:34:test_get_step_event_unpacks_both_values:PASS
tests/main.c:35:test_get_step_event_invalid_index_sets_both_to_0:PASS
tests/main.c:38:test_insert_step_event_packs_tindex_and_penalty:PASS
tests/main.c:39:test_insert_step_event_keeps_a_negative_penalty_in_16_bits:PASS
tests/main.c:40:test_insert_step_event_returns_0_when_full:PASS
tests/main.c:43:test_format_command_gth:PASS
tests/main.c:44:test_format_command_sli_with_arguments:PASS
tests/main.c:45:test_format_command_invalid_op_or_arg_returns_0:PASS

-----------------------
10 Tests 0 Failures 0 Ignored 
OK
```

**How to read a different result:**
- `FAIL` lines: the name of the test says which function. The file shown is always `tests/main.c`, and the line is the one of the assertion in the `test_<function>.c` file.
- `Please respect the correct register usage on the RISC-V processors!` and `echo $?` giving `33`: a function changed a register that it must preserve. This should not happen, see TC-05.
- A `warning:` from `-Wall -Wextra -fanalyzer` in the files of this group: write it down in the result table below (the Makefile has no `-Werror`, so it does not stop the build).

### Result of the VM run

| Item | Result |
| :--- | :--- |
| Machine and date | QA owner's ARQCP class VM (antiX), 2026-11-10, output saved at 15:58 |
| Build | 11 files assembled or compiled (4 functions, 5 test files, `unity.c`, `callfunc.s`) and linked into `tests.elf`, with no error |
| Warnings in the files of this group | None. The output was captured with `2>&1` and has no `warning:` line |
| Tests | **10 Tests 0 Failures 0 Ignored**, `OK` |
| Message about the register convention | None |
| Exit code of `make run` | 0 |

Output of the tests, as saved (the compilation commands before it are omitted):

```
qemu-riscv32 -L /home/guest/bin/bootlin/riscv32-buildroot-linux-gnu/sysroot ./tests.elf
tests/main.c:30:test_example_sum_positive:PASS
tests/main.c:31:test_example_sum_overflow_wraps:PASS
tests/main.c:34:test_get_step_event_unpacks_both_values:PASS
tests/main.c:35:test_get_step_event_invalid_index_sets_both_to_0:PASS
tests/main.c:38:test_insert_step_event_packs_tindex_and_penalty:PASS
tests/main.c:39:test_insert_step_event_keeps_a_negative_penalty_in_16_bits:PASS
tests/main.c:40:test_insert_step_event_returns_0_when_full:PASS
tests/main.c:43:test_format_command_gth:PASS
tests/main.c:44:test_format_command_sli_with_arguments:PASS
tests/main.c:45:test_format_command_invalid_op_or_arg_returns_0:PASS

-----------------------
10 Tests 0 Failures 0 Ignored 
OK
make exit code: 0
```

It is the output expected above, line by line. It shows that the DEV's own tests pass; the cases of "Missing test cases" were not run because they do not exist yet.

---

## 📋 Test Matrix

Status key: 🟢 OK (static) = checked by reading the code; 🟡 REMARKS (static) = checked, with findings; 🟢 PASS (VM) = confirmed by the run in the class VM; ⏳ PARTIAL = partly verified, the rest needs the text of §5.2.5.1.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC05) | `insert_step_event` against its criterion | Code Review | — | 1. Read `src/insert_step_event.s` 2. Compare with the text of AC05 | Inserts `tindex` (upper 16 bits) and `penalty` (lower 16 bits) in `steps[*index]` if there is room, moves `*index` to the next free entry, returns 1; returns 0 otherwise | 🟢 OK (static) | 2026-11-10 | QA-07 |
| **TC-02** (AC06) | `get_step_event` against its criterion | Code Review | — | 1. Read `src/get_step_event.s` 2. Compare with the text of AC06 | Unpacks the entry into `*tindex` and `*penalty` and returns 1; returns 0 and sets both to 0 on failure | 🟢 OK (static) | 2026-11-10 | QA-07 |
| **TC-03** (AC08) | `format_command` against its criterion | Code Review | Text of §5.2.5.1 | 1. Read `src/format_command.s` 2. Compare with Figures 6 and 7 | The byte is formatted as in the statement; 0 on failure | ⏳ PARTIAL: section and return of 0 confirmed, command table not verifiable | 2026-11-10 | QA-03 |
| **TC-04** | Prototypes in `asm.h` | Code Review | — | 1. Compare `asm.h:13,14,16` with the three criteria 2. `git diff` of `asm.h` since the harness commit `859d219` | Same signatures as the statement; file not changed | 🟢 OK (static) | 2026-11-10 | None |
| **TC-05** | RISC-V calling convention | Code Review | — | 1. Search the three files for `s0`–`s11`, `sp`, `ra`, `gp`, `tp`, `jal` 2. Check which registers are written | Only `a0`–`a4` and `t0`–`t3` are used; no stack, no call, `ra` untouched; result in `a0`; leaf functions, so nothing to save | 🟢 OK (static) | 2026-11-10 | None |
| **TC-06** | One `.s` per function and header comment | Code Review | — | 1. Check the file names, `.globl` and the first lines | Three files named after the functions, each with `.globl`; the header has the signature but not the AC and the author required by pair session §6 | 🟡 REMARKS (static) | 2026-11-10 | QA-05 |
| **TC-07** | Test files, names and `RUN_TEST` | Code Review | — | 1. Check `tests/test_<function>.c` 2. Check the names 3. Check `tests/main.c` | One file per function; all 8 names follow `test_<function>_<case>`; 8 prototypes and 8 `RUN_TEST` (10 with the sample); 3 + 2 + 3 tests as in the readme | 🟢 OK (static) | 2026-11-10 | None |
| **TC-08** (AC05) | Coverage of the AC05 tests | Code Review | — | 1. List the cases of `test_insert_step_event.c` 2. Compare with the cases of the criterion | Success, no room, boundaries and index validity covered | 🟡 REMARKS (static) | 2026-11-10 | QA-01 |
| **TC-09** (AC06) | Coverage of the AC06 tests | Code Review | — | 1. List the cases of `test_get_step_event.c` | Success, failure with both values at 0, boundaries and index validity covered | 🟡 REMARKS (static) | 2026-11-10 | QA-04 |
| **TC-10** (AC08) | Coverage of the AC08 tests | Code Review | — | 1. List the cases of `test_format_command.c` | Both commands, argument limits, invalid strings and null pointer covered | 🟡 REMARKS (static) | 2026-11-10 | QA-02, QA-06 |
| **TC-11** | Null pointers | Code Review | — | 1. Check what each function does with a null pointer 2. Check the readme | Handled, or documented as not handled | 🟡 REMARKS (static) | 2026-11-10 | QA-07 |
| **TC-12** (AC08) | Assumptions of the readme (D8, D9, D10) | Code Review | Text of §5.2.5.1 | 1. Compare the assumptions with the statement | Same command table, `arg` range and section | ⏳ PARTIAL: D10 (section) confirmed; D8 and D9 open | 2026-11-10 | QA-03 |
| **TC-13** | Build in the class VM | Manual | VM | 1. `make clean` 2. `make run` | No compilation or link error | 🟢 PASS (VM) | 2026-11-10 | None |
| **TC-14** (AC05, AC06, AC08) | Unit tests in the class VM | Manual | TC-13 | 1. Read the output of `make run` | The 10 `PASS` lines above and `10 Tests 0 Failures 0 Ignored` | 🟢 PASS (VM) | 2026-11-10 | None |
| **TC-15** | Register convention in the class VM | Manual | TC-13 | 1. Check that the message of `callfunc.s` does not appear (`echo $?` is not 33) | No message, the Unity summary is printed | 🟢 PASS (VM) | 2026-11-10 | None |

### Execution Log

- **TC-01 (AC05, static):**
  `insert_step_event.s:6` reads `*index`. Lines 7 and 8 return 0 if it is negative or not below `n` (the negative case is the DEV's decision D7, not in the criterion). Lines 10 to 13 build the entry: `tindex` shifted 16 bits to the left, and `penalty` shifted left and right by 16 to clear the sign bits, so a negative `penalty` cannot overwrite `tindex`. Lines 15 to 17 store the entry in `steps[*index]`, lines 19 and 20 store `*index + 1` and line 21 returns 1. The "no room" path (lines 24 to 26) returns 0 and leaves `*index` and the array unchanged. Only the lower 16 bits of `a3` and `a4` are used, so it does not depend on how the caller extends a `short`. `n` is read from `a1`, not fixed to 16.
- **TC-02 (AC06, static):**
  `get_step_event.s:6` and `7` return 0 for an index below 0 or not below `n`. Lines 9 to 11 load `steps[index]`. Line 13 shifts the upper half down and line 14 stores it with `sh`, which keeps only the lower 16 bits, so the sign of `tindex` is kept whether the shift is arithmetic or logical. Line 15 stores the lower 16 bits as `penalty`. The failure path (lines 19 to 22) stores 0 in both and returns 0, as the criterion asks.
- **TC-03 and TC-12 (AC08):**
  `format_command.s` accepts only the exact strings `"gth"` (returns `0x40`, lines 14 to 24) and `"sli"` (returns `0x80 | arg` for `arg` from 0 to 63, lines 26 to 40), compares character by character and never reads past the final `\0` (every comparison stops at the first mismatch), and returns 0 for a null pointer, an empty string, any other string or an `arg` out of range for `sli`. A valid result is never 0 (`0x40`, or `0x80` and above), so 0 is not ambiguous. The return type `char` is unsigned on RISC-V and the tests cast the result to `unsigned char`, so the values above `0x7F` are compared correctly. All of this matches the readme (D8, D9), but **whether the table of commands, the bits and the argument range are the ones of the statement cannot be checked** without §5.2.5.1 and Figures 6 and 7. The criterion in the current statement refers to Subsection 5.2.5.1, the section that the DEV used (D10), so that doubt is closed (the "3.3.1" of issue #204 is an older wording), and the failure case agrees with it: "otherwise, it must return 0".
- **TC-04:** `asm.h` lines 13, 14 and 16 are the three signatures of the criteria, with the same types and names. `git diff` of `ARQCP/asm.h` and `ARQCP/Makefile` between the harness commit `859d219` and `main` is empty.
- **TC-05:** the three files use only `a0` to `a4` and `t0` to `t3`. There is no `s` register, no `sp`, no `jal` and no use of `ra`, so the functions are leaves with nothing to save, and `ret` returns through the untouched `ra`. D11 of the readme says the same. `callfunc.s` should therefore not stop the program.
- **TC-06:** the files are `src/insert_step_event.s`, `src/get_step_event.s` and `src/format_command.s`, each with `.globl` and the name of its function. The first line has only the signature. Pair session §6 asks for the signature, the acceptance criterion and the author (QA-05).
- **TC-07:** names: `test_insert_step_event_packs_tindex_and_penalty`, `..._keeps_a_negative_penalty_in_16_bits`, `..._returns_0_when_full`, `test_get_step_event_unpacks_both_values`, `..._invalid_index_sets_both_to_0`, `test_format_command_gth`, `..._sli_with_arguments`, `..._invalid_op_or_arg_returns_0`. `tests/main.c` declares them and runs them in lines 30, 31, 34, 35, 38, 39, 40, 43, 44 and 45. Every test goes through `callfunc` with the signature of its function.
- **TC-08 to TC-10 (coverage):** see "Missing test cases" below.
- **TC-11:** a null `index` or `steps` in `insert_step_event` (lines 6 and 17), a null `steps`, `tindex` or `penalty` in `get_step_event` (lines 11, 14, 15, 20 and 21) make the program crash. The criteria do not mention null pointers and the readme does not say that valid pointers are assumed. `format_command` is the only one that checks (line 6), and the readme says so (D8), but no test covers it.
- **TC-13 to TC-15 (VM run, 2026-11-10):**
  The build assembled and compiled the 11 files and linked `tests.elf` with no error and no `warning:` line (the output was captured with `2>&1`). `qemu-riscv32` ran the 10 tests, all `PASS`, with the line numbers expected in `tests/main.c`, and printed `10 Tests 0 Failures 0 Ignored` and `OK`. The exit code of `make run` was 0 and the message of `callfunc.s` about the register convention did not appear, so none of the three functions changed a register that it must preserve, which agrees with TC-05.

---

## 🔎 Missing test cases

None of these is needed to pass what is already written; they are the cases of the criteria and of the DEV's decisions that no test covers. Expected values come from reading the code and, for AC08, from the DEV's assumptions (D8, D9), which are not confirmed (QA-03).

**AC05 `insert_step_event`** (QA-01), with `n = 16`:

| Case | Setup | Expected |
| :--- | :--- | :--- |
| Last free entry | `*index = 15`, `tindex = 2`, `penalty = 4` | returns 1, `steps[15] = 0x00020004`, `*index = 16` |
| Full right after | repeat the call above | returns 0, `*index = 16`, `steps` unchanged |
| Array untouched when full | `*index = 16`, `steps` all zero | returns 0 and no entry of `steps` is changed (the current test only checks `*index`) |
| Negative index (D7) | `*index = -1` | returns 0, `*index` and `steps` unchanged |
| Index above `n` | `*index = 17` | returns 0, `*index` and `steps` unchanged |
| Two inserts in a row | (1, 2) then (3, 4), from `*index = 0` | `steps[0] = 0x00010002`, `steps[1] = 0x00030004`, `*index = 2` |
| Negative `tindex` | `tindex = -1`, `penalty = 0` | `steps[0] = 0xFFFF0000` |
| Extreme values | `tindex = 32767`, `penalty = -32768` | `steps[0] = 0x7FFF8000` |
| Empty array | `n = 0` | returns 0 |

**AC06 `get_step_event`** (QA-04), with `n = 16`:

| Case | Setup | Expected |
| :--- | :--- | :--- |
| First entry | `steps[0] = 0x00010002`, `index = 0` | returns 1, `tindex = 1`, `penalty = 2` |
| Last entry | `steps[15] = 0x00030004`, `index = 15` | returns 1, `tindex = 3`, `penalty = 4` |
| Negative index (D7) | `index = -1`, values set to 9 | returns 0, both values 0 |
| Index above `n` | `index = 17`, values set to 9 | returns 0, both values 0 |
| Negative `tindex` | `steps[1] = 0xFFFE0005` | returns 1, `tindex = -2`, `penalty = 5` |
| Entry with both values 0 | `steps[3] = 0`, values set to 9 | returns 1 (success is not the same as a zero entry), both 0 |
| Round trip | `insert_step_event` then `get_step_event` with (-7, -9) and (32767, -32768) | the same two values |

**AC08 `format_command`** (QA-02 and QA-06):

| Case | Setup | Expected |
| :--- | :--- | :--- |
| Null pointer (D8) | `op = NULL`, `arg = 0` | 0 |
| Empty string | `op = ""` | 0 |
| `sli` lower limit | `"sli"`, 0 | `0x80` |
| `sli` upper limit | `"sli"`, 63 | `0xBF` |
| `gth` ignores `arg` (D9) | `"gth"`, 5 | `0x40` |
| Case-sensitive (D8) | `"GTH"`, `"Sli"` | 0 |
| Shorter and longer `sli` | `"sl"`, `"slix"`, `"sli "` | 0 |

The last three groups depend on the statement: the DEV's tests already cover `"gth"`, `"sli"` with 5, `"abc"`, `"gt"`, `"gthx"`, `"sli"` with 64 and with -1.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **QA-01** | The AC05 tests cover only `*index = 0` (success) and `*index = 16` (full). The boundary of the criterion, the last free entry (`*index = n - 1`) followed by a call that fails, a negative or too large `*index`, two inserts in a row, a negative `tindex` and the fact that the array is not touched when full are not tested. Code not exercised: `src/insert_step_event.s:7-8` and `:19-20`. File: `tests/test_insert_step_event.c:7-38`. See "Missing test cases". | Medium | P2 | Open | — | — |
| **QA-02** | The AC08 tests do not cover the null pointer (the readme says it returns 0, D8, `doc/NFR12/readme.md:260`; code in `src/format_command.s:6`), `"sli"` with 0 and 63, `"gth"` with an `arg` other than 0 (D9), the empty string and upper-case strings. File: `tests/test_format_command.c:6-23`. | Medium | P2 | Open | — | — |
| **QA-03** | AC08 is only partly verified against the statement. **Confirmed** by the current wording of AC08 (statement v2g, pasted by the QA owner): the byte is described in Subsection 5.2.5.1, the section the DEV used (D10, `doc/NFR12/readme.md:262`), and the function returns 0 otherwise. The "Subsection 3.3.1" of issue #204 is an older wording. **Still not confirmed:** the content of §5.2.5.1 and Figures 6 and 7, which is not in the repository, in the issues or in the AC08 text. Assumed by the code: only `"gth"` and `"sli"` are valid (`src/format_command.s:8-11`), `"gth"` is `0x40` (`:23`), `"sli"` is `0x80 | arg` with `arg` from 0 to 63 (`:35-39`), and `"gth"` ignores `arg` (D9). Action: the QA owner provides §5.2.5.1 (text and what Figures 6 and 7 show) and the command table is checked again. | Medium | P2 | Partly resolved (section); open (command table) | — | — |
| **QA-04** | The AC06 tests cover one valid index (2) and one invalid index (16). Missing: first and last entry, a negative or too large index, a negative `tindex`, an entry whose two values are 0, and a round trip with `insert_step_event`. File: `tests/test_get_step_event.c:7-32`. | Low | P3 | Open | — | — |
| **QA-05** | The first line of the three `.s` files has only the signature. Pair session §6 asks for the signature, the NFR12 acceptance criterion and the author. Files: `src/insert_step_event.s:1`, `src/get_step_event.s:1`, `src/format_command.s:1`. | Low | P3 | Open | — | — |
| **QA-06** | `test_format_command_invalid_op_or_arg_returns_0` has five assertions. In Unity the first one that fails ends the test, so the others are not run and the failing input is not clear from the name. Suggestion: one test per case (invalid `op`, `arg` out of range, null pointer). File: `tests/test_format_command.c:16-23`. | Low | P3 | Open | — | — |
| **QA-07** | A null pointer makes the program crash in `insert_step_event` (`steps`, `index`: `src/insert_step_event.s:6,17`) and in `get_step_event` (`steps`, `tindex`, `penalty`: `src/get_step_event.s:11,14,15,20,21`). The criteria say nothing about null pointers, but the readme does not say that valid pointers are assumed, while it documents the null case of `format_command` (D8). Suggestion: add one line to D7 of `doc/NFR12/readme.md` saying that the pointers must be valid. | Low | P3 | Open | — | — |
| **QA-08** | Information, not a defect: the Red phase of AC05 and AC08 cannot be verified by QA. Each commit has the function and its test together (`c790f78`, `d90a354`), and `doc/NFR12/readme.md:284` states that the tests failed first. The pair session §10 documents it for AC06 only. | Info | — | Noted | — | — |
| **QA-09** | Information, not a defect: `format_command` returns `char`, which is unsigned on RISC-V. The tests cast to `unsigned char`, so the results above `0x7F` (`0x80`–`0xBF`) are compared correctly. | Info | — | Noted | — | — |
| **QA-10** | Information, not a defect: D10 of `doc/NFR12/readme.md:262` and §9 of the pair session still describe the "Subsection 3.3.1" reference as a pending forum question, but the current statement already says §5.2.5.1. The DEV can close the point and update both. | Info | — | Noted | — | — |

**Known limitations:** the `make` target does not build the tests (documented in `doc/NFR12/readme.md`).

**Not verified:** the command table of AC08 (`"gth"`, `"sli"`, the bits and the range of `arg`) against §5.2.5.1 (TC-03, TC-12). The cases of "Missing test cases" were not run, because those tests do not exist yet.

---

## 🤖 Unit Tests

- **Related App:** `ARQCP` (RISC-V assembly)
- **Related Code:** `src/insert_step_event.s`, `src/get_step_event.s`, `src/format_command.s`
- **Automated Tests:** `tests/test_insert_step_event.c` (3), `tests/test_get_step_event.c` (2), `tests/test_format_command.c` (3); with the 2 sample tests, 10 in `tests/main.c`
- **Execution:** `make clean` and `make run` in the class VM
- **Author result (readme):** `10 Tests 0 Failures 0 Ignored`, no message about the register convention
- **QA result:** `10 Tests 0 Failures 0 Ignored`, `OK`, exit code 0, no warning and no message about the register convention (VM run of 2026-11-10).

---

## 📊 Summary & QA Sign-Off

### Execution Results
- **Total test cases:** 15
- **Static review finished:** 12 (TC-01 to TC-12): 5 OK, 5 with remarks, 2 partly verified (TC-03, TC-12): the command table of §5.2.5.1 is missing
- **VM run:** 3 passed (TC-13 to TC-15)
- **Failed:** 0
- **Partly blocked by the missing text of §5.2.5.1:** 2 (TC-03, TC-12)

### Verdict per acceptance criterion (static review)

| AC | Function | Verdict | Remarks |
| :--- | :--- | :--- | :--- |
| AC05 | `insert_step_event` | 🟡 Pass with remarks: meets the criterion (code review) and its 3 tests pass in the VM | QA-01, QA-07 |
| AC06 | `get_step_event` | 🟡 Pass with remarks: meets the criterion (code review) and its 2 tests pass in the VM | QA-04, QA-07 |
| AC08 | `format_command` | ⏳ Open: its 3 tests pass in the VM, and the section reference and the return of 0 agree with the criterion, but the command table cannot be verified until §5.2.5.1 is available | QA-02, QA-03, QA-06 |

### Code Review

- [x] Prototypes of `asm.h` unchanged and equal to the criteria
- [x] Calling convention: only `a0`–`a4` and `t0`–`t3`, no stack, no call, result in `a0`
- [x] One `.s` per function, one `test_<function>.c` per function, names `test_<function>_<case>`, `RUN_TEST` in `tests/main.c`
- [ ] Header comment with signature, AC and author in the `.s` files (QA-05)
- [ ] Tests cover the success case, the failure cases and the edge cases (QA-01, QA-02, QA-04)
- [ ] Command table of AC08 checked against §5.2.5.1 and Figures 6 and 7 (QA-03); the section reference and the return of 0 are confirmed
- [x] `make clean` and `make run` in the class VM: 10 tests, 0 failures, no warning, no message about the register convention (TC-13 to TC-15)

### Final QA Recommendation

> 🟡 **Pass with remarks.** By reading the code, AC05 and AC06 meet their criteria, the three functions respect the calling convention (leaf functions that use only temporary and argument registers) and the file and test conventions are followed. In the class VM on 2026-11-10 the build had no error and no warning and the 10 tests passed (`10 Tests 0 Failures 0 Ignored`, exit code 0, no message about the register convention). The remarks are about missing tests, mainly the boundary of the "room" criterion in AC05 and the null pointer and limits in AC08 (QA-01, QA-02), and about the header comments (QA-05). **AC08 stays open:** its tests pass, and the text of AC08 confirms the section that the DEV used (§5.2.5.1) and the return of 0 on failure, but the command table (`"gth"`, `"sli"`, the bits and the range of `arg`) cannot be confirmed without the text of §5.2.5.1, and if the statement differs from the DEV's assumptions (D8 and D9) the verdict of AC08 changes. The VM run only shows that the DEV's own tests pass.

- [ ] **QA Sign-off Approved**
- **Signed By:** João Teixeira
- **Date:** 10/11
