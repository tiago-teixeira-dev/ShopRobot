3# [NFR12] Set up the RISC-V assembly build and C unit tests: the Unity harness

* **Area:** ARQCP
* **Sprint:** Sprint 2
* **Issue:** #201 (sub-issues #222 to #225). This readme and the harness are sub-issue #223.
* **Module / Component:** `ARQCP/`
* **Status:** Done (#201 and #223 closed). Built and run in the class VM; QA review done (#225): 🟡 PASS WITH REMARKS, sign-off pending.

---

## 👤 Description

Technical task (no persona). Traces to NFR12 (statement §6.2.7).

The twelve NFR12 functions are written in RISC-V assembly and tested with C unit tests, in the same way as in the ARQCP lab classes. This task adds the unit-test harness to the `ARQCP/` folder created in #222: the Unity framework, `callfunc.s` (which checks the register convention), `tests/main.c` and one sample test, so that every member adds the test of a function in the same way. It follows the decisions of the [pair session #224](./pair-session-224.md).

**Acceptance criteria** ("Done when" of issue #201):

* `ARQCP` folder with a `Makefile` that builds the assembly functions and the C tests for RV32IM.
* One sample test runs with a clear result on the class environment.
* `doc/NFR12/readme.md` explains how to build and run.

---

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | Unity **2.6.1**, the version of the lab classes (`utests.zip` of the ARQCP Moodle). `unity.c` and `unity_internals.h` are the official ones; `unity.h` is the official one with one extra line, `#define UNITY_SUPPORT_64 `, as in the class file. | Pair session §3: "the same files given in the lab classes". Unity is MIT licensed (ThrowTheSwitch). |
| **D2** | `callfunc.s` is the file of the lab classes, not changed. It calls a function with up to 7 arguments, and stops the program with code 33 if the function changes `sp`, `s0` to `s11`, `gp` or `tp`. | Pair session §3: the register convention is checked in every test. |
| **D3** | **One `.s` per function, one `test_<function>.c` per function, and one `RUN_TEST` per test in `tests/main.c`.** | Pair session §6: every member adds a function in the same way. |
| **D4** | `setUp` and `tearDown` (empty) are defined in `tests/main.c`. | `unity.c` calls them and does not define them. |
| **D5** | The `Makefile` and `asm.h` of #222 are not changed. | The `Makefile` already compiles every `tests/*.c` and `tests/*.s` and uses `-I tests`, so the new files are found without changes. |
| **D6** | The sample test uses `example_sum` (a sum of two `int`). It is not one of the twelve functions. | Pair session §7: it only proves that the build, Unity and `callfunc.s` work. |

---

## 🗂️ Folder structure

```
ARQCP/
├── Makefile
├── asm.h                    prototypes (not changed by this task)
├── src/
│   ├── example_sum.s        sample function
│   ├── insert_event.s       AC03 (#203)
│   ├── get_event.s          AC04 (#203)
│   ├── get_rnd_value.s      AC07 (#203)
│   ├── get_step_event.s     AC06 (#204)
│   ├── insert_step_event.s  AC05 (#204)
│   └── format_command.s     AC08 (#204)
└── tests/
    ├── unity.c, unity.h, unity_internals.h    Unity 2.6.1 (D1)
    ├── callfunc.s                              register convention check (D2)
    ├── main.c                                  setUp, tearDown, RUN_TEST of every test
    ├── test_example_sum.c                      the sample tests
    ├── test_insert_event.c                     AC03 tests (#203)
    ├── test_get_event.c                        AC04 tests (#203)
    ├── test_get_rnd_value.c                    AC07 tests (#203)
    ├── test_get_step_event.c                   AC06 tests (#204)
    ├── test_insert_step_event.c                AC05 tests (#204)
    └── test_format_command.c                   AC08 tests (#204)
```

Where the harness files come from, with the size and CRC32 checked after copying:

| File | Source | Bytes | CRC32 |
| :--- | :--- | ---: | :--- |
| `unity.c` | Official Unity v2.6.1 (`src/unity.c`), identical to the class file | 80,805 | `bfad72b5` |
| `unity.h` | Official Unity v2.6.1 plus the line `#define UNITY_SUPPORT_64 ` and a blank line after line 16, identical to the class file | 94,252 | `d98406e2` |
| `unity_internals.h` | Official Unity v2.6.1, identical to the class file | 97,587 | `496c1700` |
| `callfunc.s` | Class file `utests/module2/ex01/callfunc.s` (the same in every exercise of modules 2 and 3) | 3,912 | `0eec1eae` |

---

## 🛠️ Build, run and debug

In the ARQCP class virtual machine (antiX), in the `ARQCP/` folder of the repository, through the VirtualBox shared folder (`/media/sf_<shared folder name>/...`, for example `/media/sf_repo/ARQCP`):

| Command | What it does |
| :--- | :--- |
| `make` | Assembles the functions of `src/`. It does **not** build the tests (see "Known Limitations"). |
| `make run` | Builds `tests.elf` (functions, tests, Unity and `callfunc.s`) and runs it in QEMU. |
| `make debug` | Builds `tests.elf` and starts QEMU waiting for gdb. In a second terminal, run the command that it prints, `cd <ARQCP folder> ; riscv32-linux-gdb --tui ./tests.elf`. The generated `.gdbinit` connects to QEMU and stops at `main`. |
| `make clean` | Removes `build/`, `tests.elf` and `.gdbinit`. |

### Expected output of the sample tests (excerpt)

```
tests/main.c:22:test_example_sum_positive:PASS
tests/main.c:23:test_example_sum_overflow_wraps:PASS

-----------------------
2 Tests 0 Failures 0 Ignored 
OK
```

These two lines are an excerpt for `example_sum`; they are not the full run summary. The full summary count is the number of `RUN_TEST` calls currently registered in `tests/main.c` (54 at the time AC09–AC11 were added). Each registered test adds one `PASS` line.

### How to read a failure

* **A test fails:** Unity prints `FAIL` with what it expected and what it got, for example `tests/main.c:14:test_example_sum_positive:FAIL: Expected 5 Was 6`. The name of the test says where to look. The file shown is always `tests/main.c` and the line is the one of the assertion in the `test_<function>.c` file (see "Known Limitations").
* **A function breaks the register convention:** `callfunc.s` prints `Please respect the correct register usage on the RISC-V processors!` and the program ends with code 33 (`echo $?`) **without** the Unity summary. Check that the function restores `ra` and every `s0` to `s11` that it uses.

---

## ➕ How to add the test of a new function

**The rule: one `.s` per function (`src/<function>.s`), one `test_<function>.c` per function (`tests/test_<function>.c`), and one `RUN_TEST` per test in `tests/main.c`.**

1. Write the function in `src/<function>.s`, with the same name as the function. The prototype is already in `asm.h` and must not change.
2. Create `tests/test_<function>.c` with one test function for each case of the acceptance criterion, named `test_<function>_<case>`. Declare `callfunc` with the signature of the function under test (copied from `asm.h`), and call the function through it:

   ```c
   #include "asm.h"
   #include "unity.h"

   /* signature of the function under test, with callfunc's function pointer first */
   int callfunc(int (*f)(int a, int b), int a, int b);

   void test_<function>_<case>(void)
   {
       TEST_ASSERT_EQUAL_INT(<expected>, callfunc(<function>, <arguments>));
   }
   ```

   The return type of the `callfunc` declaration must be the return type of the function (for example `char*` or `unsigned char`). `callfunc` takes at most 7 arguments, and pointers, `int`, `char` and `short` arguments are passed in registers as usual. Unity macros such as `TEST_ASSERT_EQUAL_INT` and `TEST_ASSERT_EQUAL_STRING` check the result.
3. In `tests/main.c`, add the prototypes of the new tests in a section named after the file, and one `RUN_TEST(...)` line for each of them, in the same section of `main`.
4. Run `make run` and check that the summary shows the new number of tests and `0 Failures`.

---

## 🧪 Validation

The harness was written on Windows and then built and run in the class VM (06/11/2026).

| Check | Result |
| :--- | :--- |
| Size and CRC32 of `unity.c`, `unity.h`, `unity_internals.h` and `callfunc.s` against the class files | All four identical (table above) |
| `unity.c` calls `setUp` and `tearDown` without defining them | Confirmed in the source; they are defined in `tests/main.c` (D4) |
| The file in the Unity messages is the one of `UNITY_BEGIN` | Confirmed in the source (`Unity.TestFile`), it is `tests/main.c` |
| The `Makefile` compiles the new files without changes | Checked by reading it: `wildcard tests/*.c` and `tests/*.s`, `-I . -I tests` |
| Build, link and run with `riscv32-linux-gcc` and QEMU | Done in the class VM with `make run`: the two sample tests pass, together with the tests of #204 (`10 Tests 0 Failures 0 Ignored`) |
| Warnings of `-Wall -Wextra -fanalyzer` in the Unity files | **Not tested** (the `Makefile` has no `-Werror`, so warnings do not stop the build) |
| Behaviour of `callfunc.s` when a function breaks the convention | **Not tested** |

**To run in the class VM** (this is also the first run of #224; write the result in §10 of the pair session):

```
cd <repository>/ARQCP
make clean
make run
```

Expected: no compilation error, the output shown above, and `2 Tests 0 Failures 0 Ignored`.

**To see the tests fail first** (the test needs the function):

```
make clean
mv src/example_sum.s /tmp/example_sum.s
make run          # expected: link error, undefined reference to `example_sum'
mv /tmp/example_sum.s src/example_sum.s
make clean
make run          # expected: 2 Tests 0 Failures 0 Ignored
```

---

## 🚧 Known Limitations
### Sensor data functions (AC09–AC11, #205)

The sensor data functions are declared in `ARQCP/asm.h`, implemented in RV32IM assembly and covered by Unity C tests:

| Function | Behaviour | Failure behaviour |
| :--- | :--- | :--- |
| `extract_data(str, tvalue, hvalue)` | Parses `{"hum":N, "temp":M}` as the ARQCP teacher said in the forum (31/10, thread "Assembly Functions"): the two keys can come in any order, with extra spaces (spaces, tabs and line breaks) or none, and both values accept an optional leading minus sign. A decimal value fails. Returns `1` and writes temperature to `*tvalue` and humidity to `*hvalue`. | Returns `0` and sets both outputs to `0`; a NULL output pointer returns `0` without writing. |
| `sort_array(vec, length, order)` | Sorts in place using selection sort. `order == 1` is ascending; `order == 0` is descending. | Returns `0` for a NULL vector, non-positive length, or any other order value; otherwise returns `1`. |
| `median(vec, length, me)` | Sorts `vec` ascending through `sort_array`, then writes the middle value to `*me`. For even lengths, writes the integer average of the two middle values, truncated toward zero. | Returns `0` for NULL pointers or non-positive length and leaves `*me` unchanged. |

The C tests are in `tests/test_extract_data.c`, `tests/test_sort_array.c` and `tests/test_median.c`; `tests/main.c` registers them. Run `make clean && make run` in the class VM. The exact total is the number of `RUN_TEST` calls currently registered in `tests/main.c`; a successful run ends with `0 Failures` and `OK`.

Inputs with a missing field, a repeated key, an unknown key, a non-numeric or decimal value, or any text after the closing brace are rejected (return `0`, both outputs `0`). The tests of the new cases (any order, extra spaces, negative humidity, decimals, repeated key, trailing text) are in `tests/test_extract_data.c`.

* **`make` does not build the tests:** the `all` target only assembles the functions of `src/`. The pair session (§5) says that `make` builds the tests too. Only `make run` and `make debug` build `tests.elf`. The Makefile was not changed (sub-issue #222).
* **The file in a Unity message is always `tests/main.c`:** Unity prints the file of `UNITY_BEGIN`. For a failed assertion, the line is the one in the `test_<function>.c` file, so use the name of the test to find it.
* **At most 7 arguments:** `callfunc` does not support more. The functions of `asm.h` have at most 5.
* **Flags:** the statement asks for RV32IM and the class flags are `rv32imd` and `ilp32d` (pair session §2).
* **`unity.h` has one line that the official file does not have**, `UNITY_SUPPORT_64`, as in the class file (D1).

---

## 🔗 Dependencies

* **Upstream:** #222 (`ARQCP/` folder and `Makefile`, done).
* **Downstream:** #224 (first run in the class VM, done), #225 (QA), and the twelve functions AC01 to AC12 (AC05, AC06 and AC08 done in #204; AC03, AC04 and AC07 done in #203).

---

## 🧩 Related Modules & Classes

* **Code:** `ARQCP/tests/main.c`, `ARQCP/tests/test_example_sum.c`, `ARQCP/tests/callfunc.s`, `ARQCP/tests/unity.c`, `unity.h`, `unity_internals.h`
* **Docs:** [pair session #224](./pair-session-224.md)

---

## 🧪 QA & Test Documentation

QA is sub-issue #225 (Gonçalo Leite), registered in [`qa-readme.md`](./qa-readme.md), section "Harness" (16/11/2026, commit `7b751a2`).

* **Verdict:** 🟡 **PASS WITH REMARKS.** The three "Done when" points of #201 are met: on another computer (the QA owner's class VM, antiX in UTM on a Mac) the harness builds with no error, the two sample tests pass (`26 Tests 0 Failures 0 Ignored`, `OK`), the tests do not link without their function, and `make` and `make clean` behave as documented. The Unity files and `callfunc.s` have the size and CRC32 of the table above.
* **13 test cases:** 6 of static review (3 OK, 3 with remarks) and 7 in the VM (6 passed, 1 with remarks), 0 failed.
* **Remarks:**

  | ID | Remark |
  | :--- | :--- |
  | QA-07 | D2 says that `callfunc.s` checks `sp` and `s0`; it does not (a change of `s0` was not detected, a change of `s1` was, with exit code 33). |
  | QA-03 | The expected output of "Build, run and debug" is out of date. |
  | QA-01, QA-02 | Documented differences: the flags are `rv32imd` and `make` does not build the tests. |
  | QA-04 | `tests/main.c` has no final newline. |

* **Sign-off:** pending until D2 and the expected output are corrected.

---

## 🤖 Generative AI Use

* **Tool:** Claude (Claude Code).
* **Purpose:** Support for the harness files, the sample tests and this readme. The Unity and `callfunc.s` files come from the class and from the official Unity project, checked by size and CRC32.

---

## 🏁 Definition of Done (DoD)

* [x] **Unity, `callfunc.s`, `tests/main.c` and the sample tests** are in `ARQCP/tests/`.
* [x] **`doc/NFR12/readme.md` complete:** build, run, debug, how to add a test and the rule.
* [x] **Built and run in the class VM:** the sample tests pass (#224).
* [x] **Verified by someone other than the author** on another computer (QA sub-issue #225): 🟡 PASS WITH REMARKS, sign-off pending (see "QA & Test Documentation").
* [x] **Sub-issue #223 closed.**

---

# [NFR12] Step event and command byte functions (AC05, AC06, AC08)

* **Issue:** #204 (sub-issues #236, #237, #238 and #239; QA #240)
* **Author:** Carlos Pires
* **Statement:** §6.2.7 (NFR12AC05, AC06 and AC08), §5.2.6.3 (step events) and §5.2.5.1 (command byte)
* **Status:** Done, waiting for QA (#240)

## 👤 Description

Three functions in RISC-V assembly, to be used by the Robot Control App in Sprint 3:

| AC | Function | File | Tests |
| :--- | :--- | :--- | :---: |
| AC05 | `int insert_step_event(int *steps, int n, int *index, short int tindex, short int penalty)` | `src/insert_step_event.s` | 3 |
| AC06 | `int get_step_event(int *steps, int n, int index, short int *tindex, short int *penalty)` | `src/get_step_event.s` | 2 |
| AC08 | `char format_command(char *op, int arg)` | `src/format_command.s` | 3 |

The tests are in `tests/test_<function>.c` and are registered in `tests/main.c`, following the rule of this readme.

## 🔢 How they work

### Step event (§5.2.6.3)

Each entry of a step event array is one 32-bit `int` with two 16-bit values:

```
 bits 31 ............ 16 | 15 ............. 0
 [   tindex (event)    ] [      penalty      ]
```

* **insert_step_event** shifts `tindex` 16 bits to the left and clears the 16 upper bits of `penalty` before joining both halves with `or`. A negative `short` arrives sign-extended (-1 is `0xFFFFFFFF`), so without this step it would overwrite `tindex`. The value is stored in `steps[*index]` and `*index` moves to the next free entry.
* **get_step_event** reads `steps[index]` and moves the upper half down (`srai 16`) for `tindex`. `penalty` needs no operation: `sh` stores only the 16 lower bits, so the sign is kept (`0xFFFE` is -2).

### Command byte (§5.2.5.1)

```
 bits 7 6 | 5 4 3 2 1 0
 [ cmd  ] [ arguments  ]
```

* `"gth"` is `01` and has no arguments: `0x40`.
* `"sli"` is `10` and the six lower bits are the LEDs: `0x80 | arg`.
* The string is compared character by character (`lbu`), including the final `\0`.

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D7** | A negative `*index` (AC05) or `index` (AC06) is invalid: the function returns 0, and `get_step_event` also sets `tindex` and `penalty` to 0. | The statement only defines the "no room" and "invalid index" cases. A negative index would write or read outside the array. |
| **D8** | `format_command` only accepts the exact strings `"gth"` and `"sli"` (case-sensitive). Any other string, a longer one such as `"gthx"`, or a null pointer returns 0. | They are the only two commands of §5.2.5.1. |
| **D9** | `gth` ignores `arg`. For `sli`, `arg` must be between 0 and 63; otherwise the function returns 0. | `gth` takes no arguments, and the arguments have six bits (§5.2.5.1). |
| **D10** | AC08 says the byte is formatted "as described in Subsection 3.3.1", but the command format is in §5.2.5.1, so that section is used. | Section 3.3.1 does not exist in the statement. Forum question pending. |
| **D11** | Only the registers `t0` to `t6` and `a0` to `a7` are used, so nothing is saved on the stack. | RISC-V calling convention, checked by `callfunc.s`. |

## 🧪 Tests

| Test | What it checks |
| :--- | :--- |
| `test_insert_step_event_packs_tindex_and_penalty` | 3 and 7 give `0x00030007`, it returns 1 and `*index` becomes 1 |
| `test_insert_step_event_keeps_a_negative_penalty_in_16_bits` | 1 and -1 give `0x0001FFFF` (the upper bits of `penalty` are cleared) |
| `test_insert_step_event_returns_0_when_full` | With `*index` at 16 it returns 0 and `*index` does not change |
| `test_get_step_event_unpacks_both_values` | `0x0005FFFE` gives `tindex` 5 and `penalty` -2, and it returns 1 |
| `test_get_step_event_invalid_index_sets_both_to_0` | Index 16 returns 0 and sets both values to 0 |
| `test_format_command_gth` | `"gth"` gives `0x40` |
| `test_format_command_sli_with_arguments` | `"sli"` with 5 gives `0x85` |
| `test_format_command_invalid_op_or_arg_returns_0` | `"abc"`, `"gt"`, `"gthx"`, and `"sli"` with 64 or -1 return 0 |

## ✅ Validation

Run in the class VM (antiX), in the `ARQCP/` folder:

| Check | Result |
| :--- | :--- |
| Tests written before each function (Red) | `make run` without the function gave `undefined reference` to it |
| `make run` with the three functions (Green) | `10 Tests 0 Failures 0 Ignored` (2 of `example_sum` and 8 of these functions) |
| Register convention (`callfunc.s`) | No "Please respect the correct register usage" message |

## 🤖 Generative AI Use

* **Tool:** Claude (Anthropic).
* **Purpose:** support for the assembly functions, the tests and this section. The author ran the tests in the class VM and corrected the code.

## 🏁 Definition of Done (#204)

* [x] RISC-V RV32IM assembly following the statement signature and calling convention
* [x] C unit tests written first and passing, including failure cases
* [ ] Verified by someone other than the author (QA sub-issue #240)
* [x] `doc/NFR12/readme.md` updated (#239)

---

# [NFR12] String functions (AC01, AC02, AC12)

* **Issue:** #202 (sub-issues #226, #227, #228 and #229; QA #230)
* **Author:** Tiago Teixeira
* **Statement:** §6.2.7 (NFR12AC01, AC02 and AC12)
* **Status:** Done, QA remarks of #230 fixed

## 👤 Description

Three functions in RISC-V assembly, to be used by the UI and File components in Sprint 3:

| AC | Function | File | Tests |
| :--- | :--- | :--- | :---: |
| AC01 | `int encrypt_data(char* in, unsigned int key, char *out)` | `src/encrypt_data.s` | 6 |
| AC02 | `int decrypt_data(char* in, unsigned int key, char *out)` | `src/decrypt_data.s` | 7 |
| AC12 | `int trim_string(char *str)` | `src/trim_string.s` | 7 |

Each `.s` file starts with a header comment with the signature, the AC and the author. The tests are in `tests/test_<function>.c` and are registered in `tests/main.c`, following the rule of this readme.

## 🔢 How they work

### Caesar cipher on "!" (33) to "z" (122)

The range has 90 characters. Each character `c` is moved to a position from 0 to 89, shifted by the key, and moved back to a character:

```
 encrypt:  c' = 33 + ((c - 33 + key) mod 90)
 decrypt:  c' = 33 + ((c - 33 - key) mod 90)
```

* The key is reduced once, before the loop: `remu t5, a1, t4` with `t4 = 90`. After that the position is always between 0 and 178 (encrypt) or between -89 and 89 (decrypt), so one subtraction or one addition of 90 is enough to wrap around.
* The loop reads each byte of `in` with `lbu`, checks that it is between 33 and 122, ciphers it and writes it to `out` with `sb`. It ends at the `\0` and writes a `\0` at the end of `out`.
* Example: `"xyz"` with key 5 gives `"#$%"`, and `decrypt_data` gives `"xyz"` back.

### Trim (AC12)

`trim_string` changes the string in place with two pointers: one reads every character, the other writes only the ones that stay.

* Spaces and tabs before the first word are never written.
* After a word, a space is only written when the next word starts, so several spaces become one and the spaces at the end are dropped.
* Each space or tab read is counted, and the one that is kept between two words is taken off the count. The function returns that count.
* Example: `"  hello   world  "` becomes `"hello world"` and returns 6.

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D12** | The key is used as `key mod 90`. | Moving 90 positions in a 90-character range is a full turn; any `unsigned int` key works. |
| **D13** | `encrypt_data` and `decrypt_data` return 0 when `in` is NULL, `out` is NULL or a character is outside 33–122 (for example a space or `~`). `out` is then set to an empty string, if it is not NULL. | The statement asks to return 0 and set `out` to an empty string on failure. |
| **D14** | An empty input string is a success: both functions return 1 and `out` is an empty string. | There is nothing invalid to cipher. |
| **D15** | `trim_string` removes the space character (`' '`, 32) and the tab (`'\t'`, 9), not new lines. A tab between words becomes one space. A NULL `str` returns 0. | The statement only mentions spaces; a tab typed in the console is treated the same way (#510). |
| **D16** | Only the registers `t0` to `t6` and `a0` to `a7` are used, so nothing is saved on the stack. | RISC-V calling convention, checked by `callfunc.s`. |

## 🧪 Tests

| Test | What it checks |
| :--- | :--- |
| `test_encrypt_data_shifts_each_character` | `"abc"` with key 3 gives `"def"` and returns 1 |
| `test_encrypt_data_wraps_after_z` | `"z"` with 1 gives `"!"`; `"xyz"` with 5 gives `"#$%"` |
| `test_encrypt_data_uses_the_key_mod_90` | Key 93 works as 3; key 4294967295 works as 75 (`"!z"` gives `"lk"`) |
| `test_encrypt_data_empty_string_succeeds` | `""` returns 1 and `out` is `""` |
| `test_encrypt_data_character_out_of_range_returns_0` | `"ab c"` and `"ab~"` return 0 and `out` is `""` |
| `test_encrypt_data_null_string_returns_0` | NULL `in` returns 0 and `out` is `""`; NULL `out` returns 0 |
| `test_decrypt_data_shifts_each_character_back` | `"def"` with key 3 gives `"abc"` |
| `test_decrypt_data_wraps_before_exclamation_mark` | `"!"` with 1 gives `"z"`; `"#$%"` with 5 gives `"xyz"` |
| `test_decrypt_data_uses_the_key_mod_90` | `"def"` with key 93 works as 3 and gives `"abc"` |
| `test_decrypt_data_reverses_encrypt_data` | Encrypting and decrypting `"HelloWorld!z09"` with key 1000 gives the same string |
| `test_decrypt_data_character_out_of_range_returns_0` | `"ab~"` returns 0 and `out` is `""` |
| `test_decrypt_data_character_below_33_returns_0` | `"ab c"` returns 0 and `out` is `""` |
| `test_decrypt_data_null_string_returns_0` | NULL `in` or NULL `out` return 0 |
| `test_trim_string_removes_spaces_at_both_ends_and_between_words` | `"  hello   world  "` gives `"hello world"` and returns 6 |
| `test_trim_string_removes_spaces_only_at_the_start` | `"   abc"` gives `"abc"` and returns 3 |
| `test_trim_string_removes_spaces_only_at_the_end` | `"abc   "` gives `"abc"` and returns 3 |
| `test_trim_string_without_extra_spaces_removes_nothing` | `"one two"` stays the same and returns 0 |
| `test_trim_string_only_spaces_becomes_empty` | `"   "` gives `""` and returns 3 |
| `test_trim_string_empty_string_removes_nothing` | `""` returns 0 |
| `test_trim_string_null_returns_0` | NULL returns 0 |
| `test_trim_string_treats_tabs_like_spaces` | `"\t hello \t\t world\t"` gives `"hello world"` and returns 6 |

## ✅ Validation

Run on Linux Mint with the class toolchain (`riscv32-linux-gcc` and `qemu-riscv32` in `~/bin/bootlin`), in the `ARQCP/` folder:

| Check | Result |
| :--- | :--- |
| Tests written before each function (Red) | `make run` without the function gave `undefined reference` to it |
| `make run` with the three functions (Green) | `26 Tests 0 Failures 0 Ignored` (10 before these functions and 16 of them) |
| `make run` after the QA remarks of #230 (four new tests) | `30 Tests 0 Failures 0 Ignored` (10 before these functions and 20 of them), no assembler warning |
| Register convention (`callfunc.s`) | No "Please respect the correct register usage" message |

## 🤖 Generative AI Use

* **Tool:** Claude (Anthropic).
* **Purpose:** support to learn RISC-V assembly step by step while writing `encrypt_data`, and for `decrypt_data`, `trim_string`, the tests and this section. The author ran the tests and checked the results.

## 🏁 Definition of Done (#202)

* [x] RISC-V RV32IM assembly following the statement signature and calling convention
* [x] C unit tests written first and passing, including failure cases
* [x] Verified by someone other than the author (QA sub-issue #230)
* [x] `doc/NFR12/readme.md` updated (#229)

---

# [NFR12] Event table and random value functions (AC03, AC04, AC07)

* **Issue:** #203 (sub-issues #231, #232, #233 and #234; QA #235)
* **Author:** Gonçalo Leite
* **Statement:** §6.2.7 (NFR12AC03, AC04 and AC07)
* **Status:** Done, waiting for QA (#235)

## 👤 Description

Three functions in RISC-V assembly, to be used by the Robot Control App in Sprint 3: the event table keeps the names of the events of a robot, and the random value is used for the simulated values.

| AC | Function | File | Tests |
| :--- | :--- | :--- | :---: |
| AC03 | `int insert_event(char *table[TABLE_SIZE], int n, int *index, char *event)` | `src/insert_event.s` | 8 |
| AC04 | `char* get_event(char *table[TABLE_SIZE], int n, int index)` | `src/get_event.s` | 9 |
| AC07 | `unsigned char get_rnd_value()` | `src/get_rnd_value.s` | 2 |

Each `.s` file starts with a header comment with the signature, the AC and the author, and each instruction has its C equivalent as a comment. The tests are in `tests/test_<function>.c` and are registered in `tests/main.c`, following the rule of this readme.

## 🔢 How they work

### Event table (AC03, AC04)

`TABLE_SIZE` is 50 (`asm.h`). Each entry of the table is a pointer to a string, 4 bytes in RV32:

```
 table:  [ ptr 0 ][ ptr 1 ][ ptr 2 ][  NULL  ] ... [  NULL  ]
             │        │        │        ▲
             ▼        ▼        ▼        └── *index = 3, the first free entry
        "started" "loaded" "moving"
```

* **insert_event** checks the arguments, reads `*index` and, if `0 <= *index < n`, stores the pointer `event` in `table[*index]` (`sw` at `table + *index * 4`), adds 1 to `*index` and returns 1. Otherwise it returns 0 and changes nothing.
* **get_event** checks the arguments and, if `0 <= index < n`, returns `table[index]` (`lw` at `table + index * 4`, straight into `a0`). Otherwise it returns `NULL`.
* Only the **pointer** is stored, not a copy of the characters: the string must stay in memory while the table is used. This is what AC04 asks: it returns "the string pointer at the specified index position".

### Random value (AC07)

```
 cycle CSR:  ... 1011 0110 1101 0110
 & 0x0F:     ... 0000 0000 0000 1111
 result:                       0110   = 6   (0 to 15)
```

* `rdcycle a0` (the same as `csrr a0, cycle`) reads the cycle counter, which counts the clock cycles since the processor started.
* `andi a0, a0, 0x0F` keeps its four least significant bits, so the result is between 0 and 15.

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D17** | `insert_event` and `get_event` take `n` as the length of the table, but `n` must be between 1 and `TABLE_SIZE` (50); otherwise they return 0 or `NULL`. | The table is declared with `TABLE_SIZE` entries: a bigger `n` would write or read outside it. |
| **D18** | A negative `*index` (AC03) or `index` (AC04) is invalid. | The same rule as D7 of AC05 and AC06: a negative index would write or read outside the table. |
| **D19** | A `NULL` `table`, `index` or `event` (AC03) or a `NULL` `table` (AC04) is invalid: 0 or `NULL`, nothing written. A `NULL` event is refused because it could not be told apart from a free entry. | Like the `NULL` checks of D8, D13 and D15. |
| **D20** | `get_event` returns what the entry holds, even when the entry is free: `NULL` in a table started with `NULL`. | The statement only defines an invalid index; the free entries are not known by the function (only `n` is received, not `*index`). |
| **D21** | `get_rnd_value` returns the four lowest bits of `cycle` as they are, with no other operation. | It is what AC07 asks. |
| **D22** | Only the registers `t0` to `t2` and `a0` to `a3` are used, so nothing is saved on the stack. | RISC-V calling convention, checked by `callfunc.s`. |

## 🧪 Tests

| Test | What it checks |
| :--- | :--- |
| `test_insert_event_stores_the_event_and_moves_the_index` | The pointer is stored in `table[0]`, it returns 1 and `*index` becomes 1 |
| `test_insert_event_fills_the_entries_in_order` | Three events go to entries 0, 1 and 2; entry 3 stays `NULL`; `*index` is 3 |
| `test_insert_event_last_free_entry` | With `*index` at 49 it still fits; `*index` becomes 50 |
| `test_insert_event_returns_0_when_full` | With `*index` at 50 it returns 0 and `*index` does not change |
| `test_insert_event_uses_n_as_the_capacity` | With `n` 2, the third event returns 0 and entry 2 stays `NULL` |
| `test_insert_event_negative_index_returns_0` | `*index` -1 returns 0 and does not change |
| `test_insert_event_n_out_of_range_returns_0` | `n` 0 and `n` 51 return 0 and write nothing |
| `test_insert_event_null_pointer_returns_0` | `NULL` `table`, `index` or `event` return 0 and write nothing |
| `test_get_event_returns_the_pointer_of_the_entry` | Index 1 returns the pointer of the second event |
| `test_get_event_first_and_last_entry` | Indexes 0 and 49 work |
| `test_get_event_reads_what_insert_event_saved` | The three events saved by `insert_event` are read back in order |
| `test_get_event_free_entry_returns_null` | A free entry returns `NULL` (D20) |
| `test_get_event_index_n_or_more_returns_null` | Indexes 50 and 60 return `NULL` |
| `test_get_event_uses_n_as_the_length` | With `n` 2, index 1 works and index 2 returns `NULL` |
| `test_get_event_negative_index_returns_null` | Index -1 returns `NULL` |
| `test_get_event_n_out_of_range_returns_null` | `n` 0 and `n` 51 return `NULL` |
| `test_get_event_null_table_returns_null` | A `NULL` table returns `NULL` |
| `test_get_rnd_value_is_between_0_and_15` | 1000 calls, every value is at most 15 |
| `test_get_rnd_value_changes_between_calls` | In 1000 calls there are at least 2 different values |

The exact value of `get_rnd_value` cannot be checked, so its tests check the two things that are always true: the range and that it changes.

## ✅ Validation

Run in the class VM (antiX, toolchain in `~/bin/bootlin`), in the `ARQCP/` folder, on 21/11/2026:

| Check | Result |
| :--- | :--- |
| Tests written before each function (Red) | `make run` without the function gave `undefined reference` to `insert_event`, `get_event` and `get_rnd_value` |
| `make run` with `insert_event` (Green) | `62 Tests 0 Failures 0 Ignored` (54 before and 8 of AC03) |
| `make run` with `get_event` (Green) | `71 Tests 0 Failures 0 Ignored` (9 of AC04) |
| `make run` with `get_rnd_value` (Green) | `73 Tests 0 Failures 0 Ignored` (2 of AC07), no assembler or compiler warning |
| Register convention (`callfunc.s`) | No "Please respect the correct register usage" message |
| Values of `get_rnd_value` in QEMU (a small program, not in the repository, with 10000 calls) | Only **0** (5007 times) and **8** (4993 times); see Known Limitations |

## 🚧 Known Limitations

* **`get_rnd_value` in QEMU only gives 0 and 8.** `qemu-riscv32` does not count the cycles one by one: it fills `cycle` from the clock of the computer, and in the class VM that value moves in steps of 8, so its three lowest bits are always 0. On a real RISC-V processor the counter adds 1 per cycle and every value from 0 to 15 appears. The function does what AC07 asks (D21); the test only asks for 2 different values so that it passes in QEMU.
* **The table keeps pointers:** if the string of an event is changed or freed after the insertion, the table shows the new content or an invalid pointer (D20 and the description).
* **`get_event` does not know which entries are filled:** it only receives `n`, so a free entry inside `n` returns what it holds (D20).

## 🤖 Generative AI Use

* **Tool:** Claude (Claude Code).
* **Purpose:** support for the three assembly functions, their tests and this section, written with Claude Code and explained to the author.
* **Checked by the author:** each sub-issue run with `make clean` and `make run` in the class VM before its commit (62, 71 and 73 tests, 0 failures).

## 🏁 Definition of Done (#203)

* [x] RISC-V RV32IM assembly following the statement signature and calling convention
* [x] C unit tests written first and passing, including failure cases
* [ ] Verified by someone other than the author (QA sub-issue #235)
* [x] `doc/NFR12/readme.md` updated (#234)
