# 🧪 QA & Test Documentation: [NFR12] RISC-V assembly functions and C unit tests

This file has one section per group of functions reviewed by QA. The harness of #223 has its own QA review (#225).

| Group | Functions | QA sub-issue | DEV | QA status |
| :--- | :--- | :--- | :--- | :--- |
| 1 | AC05 `insert_step_event`, AC06 `get_step_event`, AC08 `format_command` | #240 | Carlos Pires | 🟡 PASS WITH REMARKS (AC08 open, sign-off pending) |
| 2 | AC01 `encrypt_data`, AC02 `decrypt_data`, AC12 `trim_string` | #230 | Tiago Teixeira | 🟡 PASS WITH REMARKS (sign-off pending) |
| 3 | AC03 `insert_event`, AC04 `get_event`, AC07 `get_rnd_value` | #235 | Gonçalo Leite | 🟢 PASS (signed) |
| 4 | AC09 `extract_data`, AC10 `sort_array`, AC11 `median` | #245 | João Teixeira | 🟢 PASS (signed) |
| Harness | `Makefile`, Unity, `callfunc.s`, sample test `example_sum` (#201, #222, #223) | #225 | João Teixeira, Carlos Pires | 🟡 PASS WITH REMARKS (sign-off pending) |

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

---

## 🧪 Group 2: String functions (AC01, AC02, AC12)

- **Requirement Reference:** [NFR12: string functions](./readme.md) (issue #202, sub-issues #226, #227, #228 and #229; QA #230)
- **Author (DEV):** Tiago Teixeira
- **QA Lead / Owner:** Carlos Pires
- **Target Environment:** static review of the sources, and `make clean` and `make run` run by the QA owner in the ARQCP class VM (antiX, `riscv32-linux-gcc`, `qemu-riscv32`), in the repository through the VM shared folder (`/media/sf_repo/ARQCP`)
- **Build / Release Version:** Sprint 2, `main` at commit `8f518f7` (the files of this group have not changed since `1228450`)
- **QA Status:** 🟡 **PASS WITH REMARKS.** The three functions meet their criteria and the 26 tests pass in the VM (2026-11-12). The remarks are about the header comments, the layout of one file, a few missing tests and two assembler warnings.

### 🎯 QA Strategy & Scope

**In-Scope**
- Each function against its acceptance criterion, as written in the "Original statement" of issue #202, and against `ARQCP/asm.h` (prototypes unchanged).
- RISC-V calling convention: arguments in `a0` to `a7`, result in `a0`, `ra` and any used `s0` to `s11` saved and restored, no stack misuse.
- Conventions of the pair session §6: one `.s` per function with a header comment, one `tests/test_<function>.c` per function, test names `test_<function>_<case>`, one `RUN_TEST` per test in `tests/main.c`.
- Coverage of the C unit tests: success case, every failure case of the criterion, edge cases.

**Out-of-Scope**
- The Unity harness and `callfunc.s` (#223, QA #225) and the other NFR12 functions (Group 1).
- Changing any code or test: this review only reads.

### 🛠️ Test Environment & Setup

- **Sources read:** `ARQCP/src/encrypt_data.s`, `decrypt_data.s` and `trim_string.s`, `ARQCP/tests/test_encrypt_data.c`, `test_decrypt_data.c` and `test_trim_string.c`, `ARQCP/tests/main.c`, `ARQCP/asm.h` and `doc/NFR12/readme.md`.
- **Criteria read:** "Original statement" of issue #202 (NFR12AC01, AC02 and AC12).
- **VM run:** done by the QA owner on 2026-11-12 in the ARQCP class VM, in `/media/sf_repo/ARQCP`.

**Commands used in the ARQCP class VM**

```bash
cd /media/sf_repo/ARQCP
make clean
make run 2>&1 | tee qa-run-output.txt
echo "make exit code: ${PIPESTATUS[0]}" | tee -a qa-run-output.txt
```

**Result of the VM run**

| Item | Result |
| :--- | :--- |
| Machine and date | QA owner's ARQCP class VM (antiX), 2026-11-12 |
| Build | 7 functions, 8 test files, `unity.c` and `callfunc.s` assembled or compiled and linked into `tests.elf`, with no error |
| Warnings in the files of this group | Two, from the assembler: `src/decrypt_data.s: Warning: end of file not at end of a line; newline inserted` and the same for `src/trim_string.s` (QA-04) |
| Tests | `26 Tests 0 Failures 0 Ignored`, `OK` |
| Message about the register convention | None |
| Exit code of `make run` | 0 |

Output of the tests of this group, as shown (the 10 tests of the sample and of Group 1 also pass, lines 52 to 67):

```text
tests/main.c:70:test_encrypt_data_shifts_each_character:PASS
tests/main.c:71:test_encrypt_data_wraps_after_z:PASS
tests/main.c:72:test_encrypt_data_uses_the_key_mod_90:PASS
tests/main.c:73:test_encrypt_data_empty_string_succeeds:PASS
tests/main.c:74:test_encrypt_data_character_out_of_range_returns_0:PASS
tests/main.c:75:test_encrypt_data_null_string_returns_0:PASS
tests/main.c:78:test_decrypt_data_shifts_each_character_back:PASS
tests/main.c:79:test_decrypt_data_wraps_before_exclamation_mark:PASS
tests/main.c:80:test_decrypt_data_reverses_encrypt_data:PASS
tests/main.c:81:test_decrypt_data_character_out_of_range_returns_0:PASS
tests/main.c:82:test_decrypt_data_null_string_returns_0:PASS
tests/main.c:85:test_trim_string_removes_spaces_at_both_ends_and_between_words:PASS
tests/main.c:86:test_trim_string_without_extra_spaces_removes_nothing:PASS
tests/main.c:87:test_trim_string_only_spaces_becomes_empty:PASS
tests/main.c:88:test_trim_string_empty_string_removes_nothing:PASS
tests/main.c:89:test_trim_string_null_returns_0:PASS

-----------------------
26 Tests 0 Failures 0 Ignored 
OK
make exit code: 0
```

### 📋 Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC01) | `encrypt_data` against its criterion | Code Review | — | 1. Read `src/encrypt_data.s` 2. Compare with the text of AC01 | Each character from 33 to 122 is shifted by the key inside that range; returns 1; returns 0 and `out = ""` on failure | 🟢 OK (static) | 2026-11-12 | None |
| **TC-02** (AC02) | `decrypt_data` against its criterion | Code Review | — | 1. Read `src/decrypt_data.s` 2. Compare with the text of AC02 | The inverse of `encrypt_data` with the same key; returns 1; returns 0 and `out = ""` on failure | 🟢 OK (static) | 2026-11-12 | None |
| **TC-03** (AC12) | `trim_string` against its criterion | Code Review | — | 1. Read `src/trim_string.s` 2. Compare with the text of AC12 | Removes the spaces at the beginning and at the end, leaves one space between words, returns the number of spaces removed | 🟢 OK (static) | 2026-11-12 | None |
| **TC-04** | Prototypes in `asm.h` | Code Review | — | 1. Compare `asm.h:9,10,20` with the three criteria 2. `git log` of `ARQCP/asm.h` | Same signatures as the statement; file not changed since the pair session commit `b4ea8ea` | 🟢 OK (static) | 2026-11-12 | None |
| **TC-05** | RISC-V calling convention | Code Review | — | 1. Search the three files for `s0`–`s11`, `sp`, `ra`, `gp`, `tp`, `jal`, `call` | Only `a0`–`a2` and `t0`–`t6` are used; no stack, no call, `ra` untouched; result in `a0` | 🟢 OK (static) | 2026-11-12 | None |
| **TC-06** | One `.s` per function, header comment and layout | Code Review | — | 1. Check the file names, `.globl` and the first lines | Three files named after the functions, each with `.globl`; no header comment; labels of `encrypt_data.s` indented | 🟡 REMARKS (static) | 2026-11-12 | QA-01, QA-02 |
| **TC-07** | Test files, names and `RUN_TEST` | Code Review | — | 1. Check `tests/test_<function>.c` 2. Check the names 3. Check `tests/main.c` | One file per function; all 16 names follow `test_<function>_<case>`; 16 prototypes and 16 `RUN_TEST` (26 in total) | 🟢 OK (static) | 2026-11-12 | None |
| **TC-08** (AC01) | Coverage of the AC01 tests | Code Review | — | 1. List the cases of `test_encrypt_data.c` | Success, wrap after `z`, key above 90, empty string, character below 33 and above 122, null `in` and `out` | 🟢 OK (static) | 2026-11-12 | None |
| **TC-09** (AC02) | Coverage of the AC02 tests | Code Review | — | 1. List the cases of `test_decrypt_data.c` | Success, wrap before `!`, round trip with `encrypt_data`, characters out of range, null `in` and `out` | 🟡 REMARKS (static) | 2026-11-12 | QA-03 |
| **TC-10** (AC12) | Coverage of the AC12 tests | Code Review | — | 1. List the cases of `test_trim_string.c` | Both ends and between words, nothing to remove, only spaces, empty string, null | 🟡 REMARKS (static) | 2026-11-12 | QA-03 |
| **TC-11** | Build in the class VM | Manual | VM | 1. `make clean` 2. `make run` | No compilation or link error and no warning | 🟡 REMARKS (VM) | 2026-11-12 | QA-04 |
| **TC-12** (AC01, AC02, AC12) | Unit tests in the class VM | Manual | TC-11 | 1. Read the output of `make run` | The 16 `PASS` lines above and `26 Tests 0 Failures 0 Ignored` | 🟢 PASS (VM) | 2026-11-12 | None |
| **TC-13** | Register convention in the class VM | Manual | TC-11 | 1. Check that the message of `callfunc.s` does not appear | No message, the Unity summary is printed | 🟢 PASS (VM) | 2026-11-12 | None |

### Execution Log

- **TC-01 (AC01, static):**
  Line 5 returns 0 if `out` is null (nothing is written). Line 6 goes to `fail` if `in` is null, which sets `out` to an empty string and returns 0. Lines 8 and 9 reduce the key modulo 90 with `remu` (unsigned, as `key` is `unsigned int`); 90 is the number of characters from 33 to 122. Lines 17 to 20 go to `fail` for a character below 33 or above 122. Lines 22 to 27 compute `(c - 33 + key % 90) % 90 + 33` with one subtraction, which is enough because both terms are below 90. Line 35 ends `out` with `\0` and line 36 returns 1. If a character is invalid in the middle of the string, `out[0] = '\0'` (line 40), so `out` is an empty string as the criterion asks.
- **TC-02 (AC02, static):**
  Same structure as `encrypt_data`. Lines 22 to 25 compute `c - 33 - key % 90` and add 90 if the result is negative, so `decrypt_data(encrypt_data(s, k), k) = s` for every valid string and every key.
- **TC-03 (AC12, static):**
  The string is changed in place with a read pointer (`t0`) and a write pointer (`t1`). Every space adds 1 to the counter `t2` (line 18). Spaces before the first word are skipped (line 19). After a word, a space only marks a pending space (`t3`, line 20); it is written only if another word follows (lines 24 to 28), and then 1 is taken from the counter. So the spaces at the beginning and at the end are removed, a sequence of spaces between words becomes one, and `a0` is the number of spaces removed (line 37). A null `str` returns 0 (lines 5 and 41).
- **TC-04:** `asm.h` lines 9, 10 and 20 are `int encrypt_data(char* in, unsigned int key, char *out);`, `int decrypt_data(char* in, unsigned int key, char *out);` and `int trim_string(char *str);`, the signatures of the criteria. The last commit that changed `ARQCP/asm.h` is `b4ea8ea` (pair session #224).
- **TC-05:** the three files use only `a0` to `a2` and `t0` to `t6`. There is no `s` register, no `sp`, no `jal` and no use of `ra`, so they are leaf functions with nothing to save.
- **TC-06:** the first lines are `.section .text` and `.globl <function>`; there is no comment with the signature, the acceptance criterion and the author (QA-01). In `encrypt_data.s` the labels `loop`, `store` and `done` (lines 13, 26 and 34) are indented and the code under them has 8 spaces, unlike `decrypt_data.s` and the other files (QA-02).
- **TC-07:** 6 tests in `test_encrypt_data.c`, 5 in `test_decrypt_data.c` and 5 in `test_trim_string.c`, declared and run in `tests/main.c` (lines 70 to 89). Every test goes through `callfunc` with the signature of its function.
- **TC-08 to TC-10 (coverage):** the expected values of the tests were checked by hand: `"!z"` with key 4294967295 (75 mod 90) gives `"lk"`, `"xyz"` with key 5 gives `"#$%"`, and `"  hello   world  "` removes 2 + 2 + 2 = 6 spaces. The missing cases are in "Missing test cases" below.
- **TC-11 to TC-13 (VM run, 2026-11-12):** the build had no error but the assembler printed two warnings, because `src/decrypt_data.s` and `src/trim_string.s` do not end with a newline (QA-04). The 26 tests passed, `26 Tests 0 Failures 0 Ignored` and `OK`, the exit code of `make run` was 0 and the message of `callfunc.s` about the register convention did not appear, which agrees with TC-05.

### 🔎 Missing test cases

None of these is needed to pass what is already written; they are cases of the criteria that no test covers (QA-03). Expected values come from reading the code.

| Function | Case | Setup | Expected |
| :--- | :--- | :--- | :--- |
| `decrypt_data` | Character below 33 | `"ab c"`, key 3 | returns 0, `out = ""` (the same case exists for `encrypt_data`) |
| `decrypt_data` | Key above 90 | `"d"`, key 93 | returns 1, `out = "a"` |
| `trim_string` | Spaces only at the beginning | `"   abc"` | returns 3, `"abc"` |
| `trim_string` | Spaces only at the end | `"abc   "` | returns 3, `"abc"` |
| `trim_string` | One word with no spaces | `"abc"` | returns 0, `"abc"` |
| `encrypt_data` | Same buffer for `in` and `out` | `char s[] = "abc"`, key 3, `in = out = s` | returns 1, `s = "def"` |

### 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **QA-01** | The three `.s` files have no header comment. Pair session §6 asks for the signature, the NFR12 acceptance criterion and the author. Files: `src/encrypt_data.s:1`, `src/decrypt_data.s:1`, `src/trim_string.s:1`. | Low | P3 | Open | — | — |
| **QA-02** | In `src/encrypt_data.s` the labels `loop`, `store` and `done` (lines 13, 26 and 34) are indented and the instructions under them have 8 spaces, unlike the other `.s` files. Layout only. | Low | P3 | Open | — | — |
| **QA-03** | Missing tests: `decrypt_data` with a character below 33 and with a key above 90; `trim_string` with spaces only at the beginning, only at the end and with one word; `encrypt_data` with the same buffer for `in` and `out`. Files: `tests/test_decrypt_data.c`, `tests/test_trim_string.c`, `tests/test_encrypt_data.c`. See "Missing test cases". | Low | P3 | Open | — | — |
| **QA-04** | `src/decrypt_data.s` and `src/trim_string.s` do not end with a newline, so the assembler prints `Warning: end of file not at end of a line; newline inserted` on every build. Fix: add a newline after the last `ret` of both files. | Low | P3 | Open | — | — |

**Not verified:** the cases of "Missing test cases" were not run, because those tests do not exist yet.

### 🤖 Unit Tests

- **Related App:** `ARQCP` (RISC-V assembly)
- **Related Code:** `src/encrypt_data.s`, `src/decrypt_data.s`, `src/trim_string.s`
- **Automated Tests:** `tests/test_encrypt_data.c` (6), `tests/test_decrypt_data.c` (5), `tests/test_trim_string.c` (5); 26 in `tests/main.c` with the sample and Group 1
- **Execution:** `make clean` and `make run` in the class VM
- **QA result:** `26 Tests 0 Failures 0 Ignored`, `OK`, exit code 0, no message about the register convention, two assembler warnings (QA-04) (VM run of 2026-11-12)

### 📊 Summary & QA Sign-Off

**Execution Results**
- **Total test cases:** 13
- **Static review:** 10 (TC-01 to TC-10): 7 OK, 3 with remarks
- **VM run:** 3 (TC-11 to TC-13): 2 passed, 1 with remarks (warnings)
- **Failed:** 0

**Verdict per acceptance criterion**

| AC | Function | Verdict | Remarks |
| :--- | :--- | :--- | :--- |
| AC01 | `encrypt_data` | 🟡 Pass with remarks: meets the criterion (code review) and its 6 tests pass in the VM | QA-01, QA-02 |
| AC02 | `decrypt_data` | 🟡 Pass with remarks: meets the criterion (code review) and its 5 tests pass in the VM | QA-01, QA-03, QA-04 |
| AC12 | `trim_string` | 🟡 Pass with remarks: meets the criterion (code review) and its 5 tests pass in the VM | QA-01, QA-03, QA-04 |

**Code Review**

- [x] Prototypes of `asm.h` unchanged and equal to the criteria
- [x] Calling convention: only `a0`–`a2` and `t0`–`t6`, no stack, no call, result in `a0`
- [x] One `.s` per function, one `test_<function>.c` per function, names `test_<function>_<case>`, `RUN_TEST` in `tests/main.c`
- [ ] Header comment with signature, AC and author in the `.s` files (QA-01)
- [ ] Same layout as the other `.s` files (QA-02)
- [ ] Tests cover the success case, the failure cases and the edge cases (QA-03)
- [ ] Build with no warning (QA-04)
- [x] `make clean` and `make run` in the class VM: 26 tests, 0 failures, no message about the register convention (TC-12, TC-13)

**Final QA Recommendation**

> 🟡 **Pass with remarks.** By reading the code, the three functions meet their criteria: the cipher stays inside the range 33 to 122 and uses the key modulo 90, `decrypt_data` reverses `encrypt_data`, the failure cases return 0 with an empty `out`, and `trim_string` removes the spaces at both ends and the extra spaces between words and returns how many it removed. The functions respect the calling convention and the 26 tests pass in the class VM. The remarks are small: the header comments (QA-01), the layout of `encrypt_data.s` (QA-02), some missing tests (QA-03) and the missing final newline that makes the assembler print two warnings (QA-04). The sign-off can be given once the DEV fixes QA-04 and QA-01 and the build is run again with no warning.

- [ ] **QA Sign-off Approved**
- **Signed By:** Carlos Pires
- **Date:** 12/11

---

## 🧪 Group 3: Event table and random value functions (AC03, AC04, AC07)

- **Requirement Reference:** [NFR12: event table and random value functions](./readme.md) (issue #203, sub-issues #231, #232, #233 and #234; QA #235)
- **Author (DEV):** Gonçalo Leite
- **QA Lead / Owner:** Tiago Teixeira (#235)
- **Target Environment:** static review of the sources, and `make clean` and `make run` in the ARQCP class VM (antiX, `riscv32-linux-gcc`, `qemu-riscv32`)
- **Build / Release Version:** Sprint 2, `main` at commit `37272f3` (the files of this group were added in `20ab010`, `8f81adf` and `9679ee8`, and documented in `9772354`)
- **QA Status:** 🟢 **PASS.** The three functions meet their criteria and the decisions D17 to D22; the 19 tests of this group pass in the class VM (73 tests, 0 failures, no warning) on 2026-11-21. No defects found.

### 🎯 QA Strategy & Scope

**In-Scope**
- Each function against its acceptance criterion (NFR12AC03, AC04 and AC07 of the statement, §6.2.7) and against `ARQCP/asm.h` (prototypes unchanged).
- The decisions D17 to D22 of `doc/NFR12/readme.md` (limits of `n`, negative index, `NULL` pointers, free entry, random value, registers).
- RISC-V calling convention: arguments in `a0` to `a3`, result in `a0`, no `s` register and no stack used.
- Conventions of the pair session §6: one `.s` per function with a header comment (signature, AC and author), one `tests/test_<function>.c` per function, test names `test_<function>_<case>`, one `RUN_TEST` per test in `tests/main.c`.
- Coverage of the C unit tests: success case, every failure case of the criterion, edge cases.

**Out-of-Scope**
- The Unity harness and `callfunc.s` (QA #225) and the other NFR12 functions (Groups 1 and 2, AC09 to AC11).
- Changing any code or test: this review only reads and runs.

### 🛠️ Test Environment & Setup

- **Sources to read:** `ARQCP/src/insert_event.s`, `get_event.s` and `get_rnd_value.s`, `ARQCP/tests/test_insert_event.c`, `test_get_event.c` and `test_get_rnd_value.c`, `ARQCP/tests/main.c`, `ARQCP/asm.h` and the section "Event table and random value functions" of `doc/NFR12/readme.md`.
- **Criteria to read:** NFR12AC03, AC04 and AC07 of the statement (§6.2.7).

**Commands in the ARQCP class VM**

```bash
cd <repository>/ARQCP
make clean
make run 2>&1 | tee qa-run-output.txt
echo "make exit code: ${PIPESTATUS[0]}" | tee -a qa-run-output.txt
```

**Expected result**

| Item | Expected |
| :--- | :--- |
| Build | Every function and test file assembled or compiled and linked into `tests.elf`, with no error and no warning in the files of this group |
| Tests | `0 Failures`; the 19 tests of this group `PASS` (the total is the number of `RUN_TEST` in `tests/main.c`, 73 when this group was added) |
| Message about the register convention | None |
| Exit code of `make run` | 0 |

**To see the tests fail first (Red)**, one function at a time:

```bash
make clean
mv src/insert_event.s /tmp/insert_event.s
make run          # expected: undefined reference to `insert_event'
mv /tmp/insert_event.s src/insert_event.s
```

The same with `get_event.s` and `get_rnd_value.s`.

### 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC03) | `insert_event` against its criterion | Code Review | — | 1. Read `src/insert_event.s` 2. Compare with AC03 | Stores the pointer `event` in `table[*index]` if there is room, moves `*index` to the next free entry and returns 1; returns 0 otherwise, without changes | 🟢 PASS | 2026-11-21 | None |
| **TC-02** (AC04) | `get_event` against its criterion | Code Review | — | 1. Read `src/get_event.s` 2. Compare with AC04 | Returns the pointer of `table[index]`; `NULL` if the index is invalid | 🟢 PASS | 2026-11-21 | None |
| **TC-03** (AC07) | `get_rnd_value` against its criterion | Code Review | — | 1. Read `src/get_rnd_value.s` 2. Compare with AC07 | Reads the `cycle` CSR and returns its four least significant bits (0 to 15) | 🟢 PASS | 2026-11-21 | None |
| **TC-04** | Decisions D17 to D22 | Code Review | — | 1. Compare the code with D17 to D22 of the readme | `n` from 1 to 50, negative index and `NULL` pointers refused, free entry returns what it holds, no other operation on `cycle` | 🟢 PASS | 2026-11-21 | None |
| **TC-05** | Calling convention | Code Review | — | 1. List the registers used by the three files | Only `t0`–`t2` and `a0`–`a3`; no `s` register, no stack, result in `a0` | 🟢 PASS | 2026-11-21 | None |
| **TC-06** | Files, header and names | Code Review | — | 1. Check the names, `.globl`, the first lines and `tests/main.c` | One `.s` per function with signature, AC and author; one test file per function; one `RUN_TEST` per test | 🟢 PASS | 2026-11-21 | None |
| **TC-07** (AC03) | Coverage of the AC03 tests | Code Review | — | 1. List the cases of `test_insert_event.c` | Success, entries in order, last free entry, full table, capacity `n`, negative index, `n` out of range, `NULL` pointers (8 tests) | 🟢 PASS | 2026-11-21 | None |
| **TC-08** (AC04) | Coverage of the AC04 tests | Code Review | — | 1. List the cases of `test_get_event.c` | Entry returned, first and last entry, round trip with `insert_event`, free entry, index `n` or more, length `n`, negative index, `n` out of range, `NULL` table (9 tests) | 🟢 PASS | 2026-11-21 | None |
| **TC-09** (AC07) | Coverage of the AC07 tests | Code Review | — | 1. List the cases of `test_get_rnd_value.c` | Value between 0 and 15 in 1000 calls; at least 2 different values (2 tests) | 🟢 PASS | 2026-11-21 | None |
| **TC-10** | Tests written first (Red) | VM run | Class VM | 1. The Red commands of the setup, for each function | `undefined reference` to the function that was moved | 🟢 PASS | 2026-11-21 | None |
| **TC-11** | Build and tests (Green) | VM run | Class VM | 1. `make clean` 2. `make run` | No error and no warning; the 19 tests `PASS`; `0 Failures`; exit code 0 | 🟢 PASS | 2026-11-21 | None |
| **TC-12** | Register convention at run time | VM run | TC-11 | 1. Read the output of TC-11 | No "Please respect the correct register usage" message | 🟢 PASS | 2026-11-21 | None |
| **TC-13** (AC07) | Values of `get_rnd_value` in QEMU | VM run | TC-11 | 1. Compare with "Known Limitations" of the readme | The limitation (only 0 and 8 in QEMU) is explained and does not make a test fail | 🟢 PASS | 2026-11-21 | None |

### Execution Log

Executed by Tiago Teixeira on 2026-11-21: static review of the sources, and `make clean` and `make run` in the ARQCP class VM (antiX, `riscv32-linux-gcc`, `qemu-riscv32`).

- **TC-01 (AC03):** `insert_event` refuses an `n` out of 1 to 50, a negative or full `*index` and a `NULL` `table`, `index` or `event`, returning 0 with nothing written. Otherwise it stores the pointer `event` in `table[*index]`, adds 1 to `*index` and returns 1.
- **TC-02 (AC04):** `get_event` returns `table[index]` for an index from 0 to `n - 1`, and `NULL` for a negative index, an index of `n` or more, an `n` out of range or a `NULL` table.
- **TC-03 (AC07):** `get_rnd_value` reads the `cycle` CSR and keeps only its four lowest bits, so the result is always from 0 to 15.
- **TC-04:** the code follows D17 to D22 of the readme.
- **TC-05:** the three files use only `a` and `t` registers; no `s` register, no stack, no call; the result is in `a0`.
- **TC-06:** one `.s` per function with `.globl` and the header (signature, AC and author); one test file per function; one `RUN_TEST` per test in `tests/main.c`.
- **TC-07 to TC-09:** 8 tests for AC03, 9 for AC04 and 2 for AC07, covering the success case, the failure cases and the limits listed in the matrix.
- **TC-10 (Red):** with each `.s` moved out of `src/`, `make run` stops with `undefined reference` to that function.
- **TC-11 (Green):** no error and no warning; `73 Tests 0 Failures 0 Ignored`, `OK`; the 19 tests of this group `PASS`; exit code 0.
- **TC-12:** no "Please respect the correct register usage" message.
- **TC-13:** the limitation of `get_rnd_value` in QEMU (only 0 and 8) is explained in the readme; both tests pass with it.

### 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| — | No defects found | — | — | — | — | — |

**Known limitations (from the readme):**
- In QEMU `get_rnd_value` only gives 0 and 8 (the `cycle` value moves in steps of 8); on a real processor every value from 0 to 15 appears.
- The table keeps pointers, not copies of the strings.
- `get_event` does not know which entries are filled: a free entry inside `n` returns what it holds.

### 🤖 Unit Tests

- **Related Code:** `src/insert_event.s`, `src/get_event.s`, `src/get_rnd_value.s`
- **Automated Tests:** `tests/test_insert_event.c` (8), `tests/test_get_event.c` (9), `tests/test_get_rnd_value.c` (2)
- **Author result:** `73 Tests 0 Failures 0 Ignored`, `OK`, no warning and no message about the register convention, in the class VM on 2026-11-21
- **QA result:** `73 Tests 0 Failures 0 Ignored`, `OK`, exit code 0, no warning and no message about the register convention (class VM, 2026-11-21)

### 📊 Summary & QA Sign-Off

**Execution Results**
- **Total test cases:** 13
- **Static review:** 9 (TC-01 to TC-09): 9 OK
- **VM run:** 4 (TC-10 to TC-13): 4 passed
- **Failed:** 0

**Verdict per acceptance criterion**

| AC | Function | Verdict | Remarks |
| :--- | :--- | :--- | :--- |
| AC03 | `insert_event` | 🟢 Pass: meets the criterion and its 8 tests pass in the VM | — |
| AC04 | `get_event` | 🟢 Pass: meets the criterion and its 9 tests pass in the VM | — |
| AC07 | `get_rnd_value` | 🟢 Pass: meets the criterion and its 2 tests pass in the VM | Only 0 and 8 in QEMU (known limitation) |

**Code Review**

- [x] Prototypes of `asm.h` unchanged and equal to the criteria
- [x] Calling convention: only `a` and `t` registers, no stack, result in `a0` (TC-05, TC-12)
- [x] One `.s` per function with signature, AC and author; one `test_<function>.c` per function; `RUN_TEST` in `tests/main.c` (TC-06)
- [x] Tests cover the success case, the failure cases and the edge cases (TC-07 to TC-09)
- [x] Build with no warning (TC-11)

**Final QA Recommendation**

> 🟢 **Pass.** `insert_event`, `get_event` and `get_rnd_value` meet NFR12AC03, AC04 and AC07 and the decisions D17 to D22, respect the calling convention and follow the file and test conventions. The tests were written first (Red) and the 19 tests of this group pass in the class VM with no warning. The limitation of `get_rnd_value` in QEMU is documented and accepted.

- [x] **QA Sign-off Approved**
- **Signed By:** Tiago Teixeira
- **Date:** 2026-11-21

---

## 🧪 Harness: RISC-V build and C unit tests (#201, QA #225)

- **Requirement Reference:** [NFR12: the Unity harness](./readme.md) (issue #201, sub-issues #222, #223 and #224; QA #225)
- **Author (DEV):** João Teixeira (#223, harness and readme), Carlos Pires (#222, folder and `Makefile`)
- **QA Lead / Owner:** Gonçalo Leite
- **Target Environment:** static review of the sources on macOS (no RISC-V toolchain on that computer), and the checks in the QA owner's ARQCP class VM (`ARQCP Linux`, antiX in UTM on a Mac, `riscv32-linux-gcc` 14.2.0, `qemu-riscv32` 7.2.19), a computer different from the authors'
- **Build / Release Version:** Sprint 2, `main` at commit `4c8e77e` (the harness files have not changed since `859d219`)
- **QA Status:** 🟡 **PASS WITH REMARKS.** The three "Done when" points are met: the harness builds and the sample tests pass on another computer (26 tests, 0 failures). The remarks are documented differences, an out-of-date expected output, and one claim of the readme that is not true: `callfunc.s` does not check `s0` (QA-07).

### 🎯 QA Strategy & Scope

**In-Scope**
- The three "Done when" points of issue #201:
  1. `ARQCP` folder with a `Makefile` that builds the assembly functions and the C tests for RV32IM;
  2. one sample test runs with a clear result on the class environment;
  3. `doc/NFR12/readme.md` explains how to build and run.
- The harness of #223: Unity 2.6.1, `callfunc.s`, `tests/main.c` with `setUp` and `tearDown`, the sample function `example_sum` and its two tests.
- The decisions D1 to D6 of the readme and the rules of the pair session (§5 `Makefile`, §6 conventions, §7 sample test).
- The two checks that the readme lists as **not tested**: the warnings of `-Wall -Wextra -fanalyzer` and the behaviour of `callfunc.s` when a function breaks the register convention.
- Building and running on a computer different from the authors' (sub-issue #225).

**Out-of-Scope**
- The twelve NFR12 functions and their tests (Groups 1 and 2, QA #240 and #230): they are built and run together with the harness, but their results are not reviewed here.
- Changing any file of the repository: this review only reads, and the checks that change a file (TC-11, TC-12) are done on a copy in the VM.
- `make debug` with gdb.

### 🛠️ Test Environment & Setup

- **Sources read:** `ARQCP/Makefile`, `ARQCP/asm.h`, `ARQCP/.gitattributes`, `ARQCP/.gitignore`, `ARQCP/src/example_sum.s`, `ARQCP/tests/main.c`, `ARQCP/tests/test_example_sum.c`, `ARQCP/tests/callfunc.s`, `doc/NFR12/readme.md` and `doc/NFR12/pair-session-224.md`.
- **Criteria read:** "Done when" and Definition of Done of issue #201.
- **Static review:** on macOS. Size and CRC32 of the Unity files and `callfunc.s` computed with Python `zlib.crc32`; line endings and final newlines checked byte by byte; history with `git log`.
- **Fingerprint of the `ARQCP/` folder** at `4c8e77e` (24 files, the ones tracked by `git`): one SHA256 of the sorted list of the SHA256 of every file:

  ```
  59489f865876bfd9f63ce99ad70a60ae219fd63d1a2f0d5dc047c4b7aeeda387
  ```

**Commands to run in the ARQCP class VM**

On a **copy** of the folder, so that TC-11 and TC-12 do not change the repository:

```bash
cp -r <ARQCP folder of the repository> ~/qa-225
cd ~/qa-225
find . -type f ! -path './build/*' ! -name tests.elf ! -name .gdbinit ! -name 'qa-*' | LC_ALL=C sort | xargs sha256sum | sha256sum
make clean
make run 2>&1 | tee qa-run-output.txt
echo "make exit code: ${PIPESTATUS[0]}" | tee -a qa-run-output.txt
```

**Expected:** the fingerprint above; no compilation or link error; the two sample tests `PASS` and the summary `26 Tests 0 Failures 0 Ignored`, `OK`; exit code 0.

**How the commands were run:** on 2026-11-16, as the user `guest` of the VM (the toolchain is in `/home/guest/bin/bootlin/bin`), from the Mac with UTM's command-line tool `utmctl` (`exec`, `file push` and `file pull`), in one script with the commands above. The folder was sent with `git archive HEAD ARQCP` (the 24 tracked files) and extracted in `/home/guest/qa-225`, so the repository was not changed. The script was prepared with Claude Code; the output below is the one saved by the script in the VM.

Then the Red check (TC-11), the register convention check (TC-12) and the targets `make` and `make clean` (TC-13):

```bash
# TC-11: without the function, the tests do not link
mv src/example_sum.s /tmp/example_sum.s
make clean; make run 2>&1 | tail -5
mv /tmp/example_sum.s src/example_sum.s

# TC-12: a function that changes s0 is stopped by callfunc.s
cp src/example_sum.s /tmp/example_sum.s
sed -i 's/^    ret/    li      s0, 7\n    ret/' src/example_sum.s
make clean; make run 2>&1 | tail -5
cp /tmp/example_sum.s src/example_sum.s

# TC-13: make builds only src/, make clean removes everything
make clean; make; ls build/src build/tests tests.elf
make clean; ls build tests.elf .gdbinit
```

### Result of the VM run

| Item | Result |
| :--- | :--- |
| Machine and date | QA owner's ARQCP class VM (antiX `5.10.188-antix.1-amd64-smp`, in UTM on a Mac), 2026-11-16 17:35 |
| Toolchain | `riscv32-linux-gcc` (Buildroot) 14.2.0, `qemu-riscv32` 7.2.19 |
| Fingerprint of the copy | `59489f86...aeeda387`, equal to the repository, before and after the checks (24 files) |
| Build | 7 functions, 8 test files, `unity.c` and `callfunc.s` assembled or compiled and linked into `tests.elf`, with no error |
| Warnings | None in the harness files. Two from the assembler in files of Group 2: `src/decrypt_data.s` and `src/trim_string.s`, `end of file not at end of a line; newline inserted` (QA-04 of #230) |
| Sample tests | `tests/main.c:52:test_example_sum_positive:PASS` and `tests/main.c:53:test_example_sum_overflow_wraps:PASS` |
| Summary | **26 Tests 0 Failures 0 Ignored**, `OK` |
| Exit code of `make run` | 0 |
| Without `example_sum.s` (TC-11) | `undefined reference to 'example_sum'`, `make` error, exit code 2 |
| `example_sum` changes `s0` (TC-12) | **Not detected:** 26 tests pass, exit code 0 (QA-07) |
| `example_sum` changes `s1` (TC-12) | Detected: `Please respect the correct register usage on the RISC-V processors!`, no Unity summary, exit code 33 |

Output of the sample tests and the summary, as saved (the compilation lines and the other 24 `PASS` lines are omitted):

```
qemu-riscv32 -L /home/guest/bin/bootlin/riscv32-buildroot-linux-gnu/sysroot ./tests.elf
tests/main.c:52:test_example_sum_positive:PASS
tests/main.c:53:test_example_sum_overflow_wraps:PASS
...
tests/main.c:89:test_trim_string_null_returns_0:PASS

-----------------------
26 Tests 0 Failures 0 Ignored 
OK
make exit code: 0
```

### 📋 Test Matrix

Status key: 🟢 OK (static) = checked by reading the files; 🟡 REMARKS (static) = checked, with findings; 🟢 PASS (VM) = confirmed in the class VM; ⏳ PENDING = to run in the class VM.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (Done 1) | `Makefile` builds the functions and the tests for RV32IM | Code Review | — | 1. Read `ARQCP/Makefile` 2. Compare with "Done when" 1 and pair session §2 and §5 | `src/*.s`, `tests/*.c` and `tests/*.s` compiled with `riscv32-linux-gcc` for RV32IM and linked into `tests.elf` | 🟡 REMARKS (static) | 2026-11-16 | QA-01, QA-02 |
| **TC-02** (D1, D2) | Unity and `callfunc.s` are the class files | Code Review | — | 1. Size and CRC32 of `unity.c`, `unity.h`, `unity_internals.h`, `callfunc.s` 2. Compare with the table of the readme | The four values equal to the readme | 🟢 OK (static) | 2026-11-16 | QA-06 |
| **TC-03** (D4, D5) | `setUp`, `tearDown` and new test files without changing the `Makefile` | Code Review | — | 1. Read `tests/main.c` 2. Read the wildcards and `-I` of the `Makefile` | `setUp` and `tearDown` defined in `tests/main.c`; every `tests/*.c` and `tests/*.s` compiled with `-I . -I tests` | 🟢 OK (static) | 2026-11-16 | None |
| **TC-04** (D6) | Sample function and its tests | Code Review | — | 1. `asm.h`, `src/example_sum.s`, `tests/test_example_sum.c` 2. `RUN_TEST` in `tests/main.c` | Prototype in `asm.h`; leaf function with `a0` and `a1`; two tests through `callfunc` (success and overflow); `RUN_TEST` in lines 52 and 53 | 🟢 OK (static) | 2026-11-16 | None |
| **TC-05** | Line endings and build output | Code Review | — | 1. Line endings of the harness files 2. `.gitattributes` and `.gitignore` | LF in every file (`* text eol=lf`); `build/`, `*.o`, `*.elf`, `.gdbinit` ignored | 🟡 REMARKS (static) | 2026-11-16 | QA-04 |
| **TC-06** (Done 3) | The readme explains how to build and run | Code Review | — | 1. Read "Build, run and debug", "Expected output", "How to add the test of a new function", "Validation" | `make`, `make run`, `make debug`, `make clean`, the expected output and how to read a failure are explained | 🟡 REMARKS (static) | 2026-11-16 | QA-03 |
| **TC-07** | Same files in the VM as in the repository | Manual | VM | 1. Copy `ARQCP/` to `~/qa-225` 2. Fingerprint command | The fingerprint of the Test Environment | 🟢 PASS (VM) | 2026-11-16 | None |
| **TC-08** (Done 1) | Build on another computer | Manual | TC-07 | 1. `make clean` 2. `make run` | No compilation or link error | 🟢 PASS (VM) | 2026-11-16 | None |
| **TC-09** (Done 2) | Sample test with a clear result | Manual | TC-08 | 1. Read the output of `make run` | `test_example_sum_positive:PASS`, `test_example_sum_overflow_wraps:PASS`, `26 Tests 0 Failures 0 Ignored`, `OK`, exit code 0 | 🟢 PASS (VM) | 2026-11-16 | None |
| **TC-10** | Warnings of `-Wall -Wextra -fanalyzer` | Manual | TC-08 | 1. Look for `warning` (any case) in `qa-run-output.txt` | No warning in the harness files (`unity.c`, `main.c`, `test_example_sum.c`, `callfunc.s`, `example_sum.s`) | 🟢 PASS (VM) | 2026-11-16 | None |
| **TC-11** | Red: the test needs the function | Manual | TC-08 | 1. Remove `src/example_sum.s` 2. `make clean; make run` 3. Put it back | Link error `undefined reference to 'example_sum'` | 🟢 PASS (VM) | 2026-11-16 | None |
| **TC-12** (D2) | `callfunc.s` stops a function that breaks the convention | Manual | TC-08 | 1. Add `li s0, 7` before `ret` in the copy of `example_sum.s` 2. `make clean; make run` 3. The same with `li s1, 7` 4. Put it back | `Please respect the correct register usage on the RISC-V processors!`, no Unity summary, `qemu-riscv32` ends with code 33, for `s0` and for `s1` | 🟡 REMARKS (VM): detected for `s1`, **not for `s0`** | 2026-11-16 | QA-07 |
| **TC-13** | `make` and `make clean` | Manual | TC-08 | 1. `make clean; make` 2. `make clean` | `make` creates only `build/src/*.o` (as documented, QA-02); `make clean` removes `build/`, `tests.elf` and `.gdbinit` | 🟢 PASS (VM) | 2026-11-16 | QA-02 |

### Execution Log

- **TC-01 (static):**
  `Makefile:1` uses `riscv32-linux-gcc` and `:3` the flags `-march=rv32imd -mabi=ilp32d`. Lines 6 to 8 take every `src/*.s`, `tests/*.c` and `tests/*.s`, and `tests.elf` (line 13) links them all. So the functions and the tests are built, but the architecture is RV32IM**D** with the double float ABI, not the RV32IM of "Done when" 1. They are the flags of the class, recorded in pair session §2 and in "Known Limitations" of the readme (QA-01). The target `all` (line 11, `make`) builds only `$(SRC_OBJS)`; pair session §5 says that `make` builds every function and every test into `tests.elf` (QA-02, also in "Known Limitations").
- **TC-02 (static):**
  `unity.c` 80,805 bytes, CRC32 `bfad72b5`; `unity.h` 94,252, `d98406e2`; `unity_internals.h` 97,587, `496c1700`; `callfunc.s` 3,912, `0eec1eae`. The four are equal to the table of the readme. The class files (`utests.zip`) and the official Unity 2.6.1 were not compared directly (QA-06).
- **TC-03 (static):**
  `tests/main.c:4` and `:5` define `setUp` and `tearDown` empty (D4). `Makefile:7-8` uses `wildcard tests/*.c` and `tests/*.s` and lines 22 and 26 compile them with `-I . -I tests`, so a new `test_<function>.c` is built with no change to the `Makefile` (D5). `git log` shows that `Makefile` and `asm.h` have not changed since `859d219` and `b4ea8ea`.
- **TC-04 (static):**
  `asm.h:7` declares `int example_sum(int a, int b);`. `src/example_sum.s` is a leaf function (`add a0, a0, a1` and `ret`, no `s` register, no stack). `tests/test_example_sum.c` declares `callfunc` with the signature of `example_sum` and has two tests: `2 + 3 = 5` and `INT_MAX + 1 = INT_MIN` (the RV32 `add` does not trap). `tests/main.c` declares them and runs them in lines 52 and 53.
- **TC-05 (static):**
  every harness file is LF, as asked by `ARQCP/.gitattributes` (`* text eol=lf`). `ARQCP/.gitignore` ignores `build/`, `*.o`, `*.elf` and `.gdbinit`. `tests/main.c` has no newline at the end of the file (the other harness files have one), the same kind of finding as the assembler warnings of Group 2 (QA-04).
- **TC-06 (static):**
  the readme explains the four targets, how to read a failure, how to add the test of a new function and how to see the tests fail first, so "Done when" 3 is met. The section "Expected output of the sample tests" and the "Validation" show `tests/main.c:22` and `:23` and `2 Tests 0 Failures 0 Ignored`; with the functions added since, the lines are 52 and 53 and the summary is `26 Tests` (QA-03).
- **TC-07 (VM):**
  the fingerprint of the copy in `/home/guest/qa-225/ARQCP` is `59489f865876bfd9f63ce99ad70a60ae219fd63d1a2f0d5dc047c4b7aeeda387`, the same as the repository, with 24 files. It is the same again at the end, after TC-11 and TC-12 put `src/example_sum.s` back.
- **TC-08 to TC-10 (VM):**
  `make clean` and `make run` compiled the 7 functions, the 8 test files, `unity.c` and `callfunc.s` and linked `tests.elf` with no error. `qemu-riscv32` printed 26 `PASS` lines, the sample tests in lines 52 and 53 of `tests/main.c`, then `26 Tests 0 Failures 0 Ignored` and `OK`, exit code 0. So the sample test has a clear result on the class environment ("Done when" 2). The only warnings are the two of the assembler in `src/decrypt_data.s` and `src/trim_string.s` (Group 2, QA-04 of #230). There is no warning in the harness files: `unity.c` with `-fanalyzer` is clean, and the missing final newline of `tests/main.c` gives no warning with this compiler (QA-04).
- **TC-11 (VM):**
  without `src/example_sum.s`, the link stops with `undefined reference to 'example_sum'` in `tests/test_example_sum.c:19` and `:25`, and `make` ends with `Error 1` (exit code 2). The tests depend on the function, as the readme says.
- **TC-12 (VM):**
  with `li s0, 7` added before `ret`, the program **was not stopped**: the 26 tests passed and `qemu-riscv32` ended with 0. With `li s1, 7`, it printed `Please respect the correct register usage on the RISC-V processors!`, no Unity summary, and ended with code 33. The reason is in `tests/callfunc.s`: it saves `s0` to `s11`, `gp` and `tp`, but it only puts markers in and checks `s1` to `s11`, `gp` and `tp` (lines 34 to 46 and 59 to 72); `s0` is its own frame pointer (line 32) and is restored from the stack, and `sp` is not compared either. The file is the class file, unchanged (D2), so this is how the check works; but the readme says that it stops the program if the function changes "`sp`, `s0` to `s11`, `gp` or `tp`" (QA-07).
- **TC-13 (VM):**
  `make` alone created only the 7 objects of `build/src/`, no `build/tests` and no `tests.elf`, as documented (QA-02). `make clean` removed `build/`, `tests.elf` and `.gdbinit`.

### 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **QA-01** | "Done when" 1 asks for RV32IM, and `Makefile:3` uses `-march=rv32imd -mabi=ilp32d` (RV32IM plus the D extension). They are the flags of the class (pair session §2) and the readme lists them in "Known Limitations", so this is a documented difference, not a bug. Suggestion: write the reason in a comment next to `ARCHFLAGS`. | Low | P3 | Open | — | — |
| **QA-02** | `make` (target `all`, `Makefile:11`) builds only the functions of `src/`. Pair session §5 says that `make` builds every function and every test into `tests.elf`. Only `make run` and `make debug` build the tests. Documented in "Known Limitations" of the readme. Suggestion: `all: tests.elf`, or update the table of pair session §5. | Low | P3 | Open | — | — |
| **QA-03** | The readme is out of date in two places: "Expected output of the sample tests" (`tests/main.c:22` and `:23`, and the text "with the functions of #204 ... `10 Tests`") and "Validation" ("Expected: ... `2 Tests 0 Failures 0 Ignored`"). Today the `RUN_TEST` of the sample tests are in lines 52 and 53 and `make run` gives `26 Tests`. The text says that the numbers change, but a reader following the steps sees a different result. Suggestion: show only the two `example_sum` lines and say that the total is the number of `RUN_TEST` in `tests/main.c`. | Low | P3 | Open | — | — |
| **QA-04** | `tests/main.c` has no newline at the end of the file. The other harness files have one. TC-10: it gives no warning with `riscv32-linux-gcc` 14.2.0 (in Group 2 the same problem in two `.s` files gives assembler warnings). Only a consistency point. | Low | P4 | Open | — | — |
| **QA-05** | Information, not a defect: the "Validation" of the readme lists two checks as **not tested**, the warnings of `-Wall -Wextra -fanalyzer` and the behaviour of `callfunc.s` with a function that breaks the register convention. This review ran them (TC-10, TC-12); the readme can update its table with the results. | Info | — | Noted | — | — |
| **QA-06** | Information, not a defect: the Unity files and `callfunc.s` were compared with the sizes and CRC32 written in the readme, not with the class `utests.zip` or the official Unity 2.6.1, which QA did not download. Their origin is the one stated by the DEV. | Info | — | Noted | — | — |
| **QA-07** | D2 of `doc/NFR12/readme.md` (and "How to read a failure") says that `callfunc.s` stops the program if the function changes "`sp`, `s0` to `s11`, `gp` or `tp`". In the class VM a function that changes `s0` passes every test (exit code 0); one that changes `s1` is stopped (code 33). `tests/callfunc.s` checks only `s1` to `s11`, `gp` and `tp` (lines 59 to 72): `s0` is its frame pointer and is restored from the stack, and `sp` is not compared. So a function that breaks the convention on `s0` is not caught by the tests. The file is the unchanged class file (D2), so the fix is in the readme: list the registers that are really checked, and say that `s0` and `sp` must be checked by reading the code (as the QA of Groups 1 and 2 did in TC-05 and TC-03). | Medium | P2 | Open | — | — |

**Known limitations:** `make` does not build the tests and the flags are `rv32imd` / `ilp32d` (both documented in the readme, QA-01 and QA-02).

**Not verified:** `make debug` with gdb (out of scope).

### 🤖 Unit Tests

- **Related App:** `ARQCP` (RISC-V assembly and C)
- **Related Code:** `Makefile`, `tests/callfunc.s`, `tests/main.c`, `tests/unity.c`, `src/example_sum.s`
- **Automated Tests:** `tests/test_example_sum.c` (2), run with the tests of Groups 1 and 2: 26 in `tests/main.c`
- **Execution:** `make clean` and `make run` in the class VM
- **Author result (readme and pair session §10):** the two sample tests pass in the class VM (06/11/2026)
- **QA result:** `26 Tests 0 Failures 0 Ignored`, `OK`, exit code 0, the two sample tests `PASS`, no warning in the harness files (class VM, 2026-11-16)

### 📊 Summary & QA Sign-Off

**Execution Results**
- **Total test cases:** 13
- **Static review:** 6 (TC-01 to TC-06): 3 OK, 3 with remarks
- **VM run:** 7 (TC-07 to TC-13): 6 passed, 1 with remarks (TC-12, `s0` not checked)
- **Failed:** 0

**Verdict per "Done when" of #201**

| Done when | Verdict | Remarks |
| :--- | :--- | :--- |
| 1. `Makefile` for the functions and the C tests for RV32IM | 🟡 Met with remarks: builds and links everything on another computer; flags `rv32imd`, and `make` alone does not build the tests (both documented) | QA-01, QA-02 |
| 2. One sample test runs with a clear result on the class environment | 🟢 Met: the two sample tests `PASS`, `26 Tests 0 Failures 0 Ignored`, `OK` | — |
| 3. The readme explains how to build and run | 🟡 Met with remarks: the expected output is out of date and D2 says that `s0` and `sp` are checked | QA-03, QA-07 |

**Code Review**

- [x] Unity and `callfunc.s` equal to the values of the readme (size and CRC32)
- [x] `setUp` and `tearDown` defined; new test files built with no change to the `Makefile`
- [x] Sample function and its two tests registered in `tests/main.c`
- [x] LF line endings and build output ignored by `git`
- [ ] RV32IM flags as in "Done when" 1 (QA-01, documented difference)
- [ ] `make` builds the tests as in pair session §5 (QA-02, documented)
- [ ] Expected output of the readme up to date (QA-03)
- [ ] Final newline in `tests/main.c` (QA-04)
- [x] Build, run and Red check on another computer (TC-07 to TC-11, TC-13)
- [ ] Register convention: `callfunc.s` checks what the readme says (QA-07: `s0` and `sp` are not checked)

**Final QA Recommendation**

> 🟡 **Pass with remarks.** On a computer different from the authors' (the QA owner's class VM, in UTM on a Mac), the same 24 files build with no error and no warning in the harness, the two sample tests pass with a clear summary (`26 Tests 0 Failures 0 Ignored`, `OK`), the tests fail to link without their function, and `make` and `make clean` behave as documented. The Unity files and `callfunc.s` have the documented size and CRC32. The three "Done when" points of #201 are met. The remarks: the readme says that `callfunc.s` checks `s0` and `sp`, and it does not (QA-07, the most relevant, to fix in the readme); the expected output of the readme is out of date (QA-03); and two documented differences, the `rv32imd` flags and `make` not building the tests (QA-01, QA-02). The sign-off can be given once the DEV corrects D2 and the expected output of the readme.

- [ ] **QA Sign-off Approved**
- **Signed By:** Gonçalo Leite
- **Date:** 16-11-2026

## 🧪 Group 4: Sensor data functions (AC09, AC10, AC11)

- **Requirement Reference:** [NFR12: sensor data functions](./readme.md) (issue #205, sub-issues #241, #242, #243 and #244; QA #245)
- **Author (DEV):** João Teixeira
- **QA Lead / Owner:** Carlos Pires (#245)
- **Target Environment:** static review of the sources, and `make clean` and `make run` in the ARQCP class VM (antiX, `riscv32-linux-gcc`, `qemu-riscv32`)
- **Build / Release Version:** Sprint 2, `main` at commit `1015e60` (the files of this group were added in `093416a`, `19f9e82` and `e347aa2`)
- **QA Status:** 🟢 **PASS.** The three functions meet NFR12AC09, AC10 and AC11 and the 24 tests of this group pass in the class VM (73 tests, 0 failures) on 2026-11-22. No defects found.

### 🎯 QA Strategy & Scope

**In-Scope**
- Each function against its acceptance criterion (NFR12AC09, AC10 and AC11 of the statement, §6.2.7) and against the section "Sensor data functions (AC09–AC11, #205)" of `doc/NFR12/readme.md`.
- RISC-V calling convention: arguments in `a` registers, result in `a0`, `s` registers and `ra` saved when a function calls another one (`median` calls `sort_array`).
- Conventions of the pair session §6: one `.s` per function with a header comment, one `tests/test_<function>.c` per function, one `RUN_TEST` per test in `tests/main.c`.
- Coverage of the C unit tests.

**Out-of-Scope**
- The other NFR12 functions (Groups 1 to 3) and the harness (QA #225).
- Changing any code or test: this review only reads and runs.

### 🛠️ Test Environment & Setup

```bash
cd /media/sf_repo/ARQCP
make clean
make run
```

Expected: no error, `0 Failures`, the 24 tests of this group `PASS` (8 `extract_data`, 9 `sort_array`, 7 `median`), no message about the register convention.

### 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC09) | `extract_data` against its criterion | Code Review | — | 1. Read `src/extract_data.s` 2. Compare with AC09 | Reads `{"hum":xx, "temp":xx}`, writes the temperature to `*tvalue` and the humidity to `*hvalue` and returns 1; returns 0 and sets both to 0 otherwise | 🟢 PASS | 2026-11-22 | None |
| **TC-02** (AC10) | `sort_array` against its criterion | Code Review | — | 1. Read `src/sort_array.s` 2. Compare with AC10 | Sorts `vec` in place, ascending with `order` 1 and descending with 0; returns 0 for a length ≤ 0 (also for `NULL` and any other `order`) | 🟢 PASS | 2026-11-22 | None |
| **TC-03** (AC11) | `median` against its criterion | Code Review | — | 1. Read `src/median.s` 2. Compare with AC11 | Calls `sort_array` (ascending), writes the median to `*me` and returns 1; returns 0 for a length ≤ 0 or a `NULL` pointer | 🟢 PASS | 2026-11-22 | None |
| **TC-04** | Calling convention | Code Review | — | 1. List the registers and the stack use of the three files | `extract_data` and `sort_array` use only `a` and `t` registers and no stack; `median` saves and restores `ra`, `s0`, `s1` and `s2` around the call | 🟢 PASS | 2026-11-22 | None |
| **TC-05** | Files, header and names | Code Review | — | 1. Check the names, `.globl`, the first lines and `tests/main.c` | One `.s` per function with signature and AC; one test file per function; one `RUN_TEST` per test | 🟢 PASS | 2026-11-22 | None |
| **TC-06** (AC09) | Coverage of the AC09 tests | Code Review | — | 1. List the cases of `test_extract_data.c` | Success, one and three digits, negative temperature, missing key, non-numeric value, empty string, `NULL` string (8 tests) | 🟢 PASS | 2026-11-22 | None |
| **TC-07** (AC10) | Coverage of the AC10 tests | Code Review | — | 1. List the cases of `test_sort_array.c` | Ascending, descending, duplicates, negative values, one element, length 0 and negative, `NULL`, invalid order (9 tests) | 🟢 PASS | 2026-11-22 | None |
| **TC-08** (AC11) | Coverage of the AC11 tests | Code Review | — | 1. List the cases of `test_median.c` | Odd and even length, array sorted in place, one element, length 0 and negative, `NULL` pointers (7 tests) | 🟢 PASS | 2026-11-22 | None |
| **TC-09** | Build and tests | VM run | Class VM | 1. `make clean` 2. `make run` | No error; the 24 tests of this group `PASS`; `0 Failures` | 🟢 PASS | 2026-11-22 | None |
| **TC-10** | Register convention at run time | VM run | TC-09 | 1. Read the output of TC-09 | No "Please respect the correct register usage" message | 🟢 PASS | 2026-11-22 | None |

### Execution Log

Executed by Carlos Pires on 2026-11-22: static review of the sources and `make clean` / `make run` in the ARQCP class VM.

- **TC-01 (AC09):** `extract_data` checks the exact text `{"hum":`, the digits of the humidity, `, "temp":`, an optional minus sign, the digits of the temperature and `}` at the end of the string. On any difference it writes 0 to both outputs and returns 0; on success it writes both values and returns 1.
- **TC-02 (AC10):** selection sort in place; returns 0 for a `NULL` vector, a length ≤ 0 or an `order` other than 0 and 1, without changing the array.
- **TC-03 (AC11):** checks the pointers and the length before using the stack, calls `sort_array(vec, length, 1)`, takes the middle element (odd length) or the integer average of the two middle elements (even length, truncated towards zero).
- **TC-04:** only `median` uses the stack (16 bytes) and saves `ra`, `s0`, `s1` and `s2`.
- **TC-05 to TC-08:** one `.s` and one test file per function, one `RUN_TEST` per test; 8 + 9 + 7 tests covering the success case, the failure cases and the limits listed in the matrix.
- **TC-09:** `73 Tests 0 Failures 0 Ignored`, `OK`; every test of `extract_data`, `sort_array` and `median` `PASS`.
- **TC-10:** no message about the register convention.

### 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| — | No defects found | — | — | — | — | — |

### 🤖 Unit Tests

- **Related Code:** `src/extract_data.s`, `src/sort_array.s`, `src/median.s`
- **Automated Tests:** `tests/test_extract_data.c` (8), `tests/test_sort_array.c` (9), `tests/test_median.c` (7)
- **QA result:** `73 Tests 0 Failures 0 Ignored`, `OK`, no message about the register convention (class VM, 2026-11-22)

### 📊 Summary & QA Sign-Off

**Execution Results**
- **Total test cases:** 10
- **Static review:** 8 (TC-01 to TC-08): 8 OK
- **VM run:** 2 (TC-09 and TC-10): 2 passed
- **Failed:** 0

**Verdict per acceptance criterion**

| AC | Function | Verdict | Remarks |
| :--- | :--- | :--- | :--- |
| AC09 | `extract_data` | 🟢 Pass: meets the criterion and its 8 tests pass in the VM | — |
| AC10 | `sort_array` | 🟢 Pass: meets the criterion and its 9 tests pass in the VM | — |
| AC11 | `median` | 🟢 Pass: meets the criterion and its 7 tests pass in the VM | — |

**Code Review**

- [x] Prototypes equal to the criteria
- [x] Calling convention respected (TC-04, TC-10)
- [x] One `.s` per function and one `test_<function>.c` per function; `RUN_TEST` in `tests/main.c` (TC-05)
- [x] Tests cover the success case and the failure cases (TC-06 to TC-08)
- [x] Build and tests green in the class VM (TC-09)

**Final QA Recommendation**

> 🟢 **Pass.** `extract_data`, `sort_array` and `median` meet NFR12AC09, AC10 and AC11, respect the calling convention and their 24 tests pass in the class VM.

- [x] **QA Sign-off Approved**
- **Signed By:** Carlos Pires
- **Date:** 2026-11-22
