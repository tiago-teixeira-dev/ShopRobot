# [NFR12] Set up the RISC-V assembly build and C unit tests: the Unity harness

* **Area:** ARQCP
* **Sprint:** Sprint 2
* **Issue:** #201 (sub-issues #222 to #225). This readme and the harness are sub-issue #223.
* **Module / Component:** `ARQCP/`
* **Status:** In progress. Written, but not yet built or run (see "Validation").

---

## 👤 Description

Technical task (no persona). Traces to NFR12 (statement §6.2.7).

The twelve NFR12 functions are written in RISC-V assembly and tested with C unit tests, in the same way as in the ARQCP lab classes. This task adds the unit-test harness to the `ARQCP/` folder created in #222: the Unity framework, `callfunc.s` (which checks the register convention), `tests/main.c` and one sample test, so that every member adds the test of a function in the same way. It follows the decisions of the [pair session #224](./pair-session-224.md).

**Acceptance criteria:** they are in issue #223. They are not copied here, because the text of the issue was not available when this readme was written.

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
│   └── example_sum.s        sample function
└── tests/
    ├── unity.c, unity.h, unity_internals.h    Unity 2.6.1 (D1)
    ├── callfunc.s                              register convention check (D2)
    ├── main.c                                  setUp, tearDown, RUN_TEST of every test
    └── test_example_sum.c                      the sample tests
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

In the ARQCP class virtual machine (antiX), in the `ARQCP/` folder of the repository (through the shared folder, `/media/sf_partilha/...`):

| Command | What it does |
| :--- | :--- |
| `make` | Assembles the functions of `src/`. It does **not** build the tests (see "Known Limitations"). |
| `make run` | Builds `tests.elf` (functions, tests, Unity and `callfunc.s`) and runs it in QEMU. |
| `make debug` | Builds `tests.elf` and starts QEMU waiting for gdb. In a second terminal, run the command that it prints, `cd <ARQCP folder> ; riscv32-linux-gdb --tui ./tests.elf`. The generated `.gdbinit` connects to QEMU and stops at `main`. |
| `make clean` | Removes `build/`, `tests.elf` and `.gdbinit`. |

### Expected output of the sample tests

```
tests/main.c:22:test_example_sum_positive:PASS
tests/main.c:23:test_example_sum_overflow_wraps:PASS

-----------------------
2 Tests 0 Failures 0 Ignored 
OK
```

The numbers are the lines of the `RUN_TEST` calls in `tests/main.c`.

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

Written on Windows, where there is no `riscv32-linux-gcc`, `qemu-riscv32` or `make`. **Nothing was compiled or run.**

| Check | Result |
| :--- | :--- |
| Size and CRC32 of `unity.c`, `unity.h`, `unity_internals.h` and `callfunc.s` against the class files | All four identical (table above) |
| `unity.c` calls `setUp` and `tearDown` without defining them | Confirmed in the source; they are defined in `tests/main.c` (D4) |
| The file in the Unity messages is the one of `UNITY_BEGIN` | Confirmed in the source (`Unity.TestFile`), it is `tests/main.c` |
| The `Makefile` compiles the new files without changes | Checked by reading it: `wildcard tests/*.c` and `tests/*.s`, `-I . -I tests` |
| Build, link and run with `riscv32-linux-gcc` and QEMU | **Not tested** |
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

* **`make` does not build the tests:** the `all` target only assembles the functions of `src/`. The pair session (§5) says that `make` builds the tests too. Only `make run` and `make debug` build `tests.elf`. The Makefile was not changed (sub-issue #222).
* **The file in a Unity message is always `tests/main.c`:** Unity prints the file of `UNITY_BEGIN`. For a failed assertion, the line is the one in the `test_<function>.c` file, so use the name of the test to find it.
* **At most 7 arguments:** `callfunc` does not support more. The functions of `asm.h` have at most 5.
* **Flags:** the statement asks for RV32IM and the class flags are `rv32imd` and `ilp32d` (pair session §2).
* **`unity.h` has one line that the official file does not have**, `UNITY_SUPPORT_64`, as in the class file (D1).
* **Not run yet:** see "Validation".

---

## 🔗 Dependencies

* **Upstream:** #222 (`ARQCP/` folder and `Makefile`, done).
* **Downstream:** #224 (first run in the class VM), #225 (QA), and the twelve functions AC01 to AC12.

---

## 🧩 Related Modules & Classes

* **Code:** `ARQCP/tests/main.c`, `ARQCP/tests/test_example_sum.c`, `ARQCP/tests/callfunc.s`, `ARQCP/tests/unity.c`, `unity.h`, `unity_internals.h`
* **Docs:** [pair session #224](./pair-session-224.md)

---

## 🧪 QA & Test Documentation

QA is sub-issue #225 (Gonçalo Leite): build and run the sample tests on another computer, and register the result in `qa-readme.md`.

---

## 🤖 Generative AI Use

* **Tool:** Claude (Claude Code).
* **Purpose:** Support for the harness files, the sample tests and this readme. The Unity and `callfunc.s` files come from the class and from the official Unity project, checked by size and CRC32.

---

## 🏁 Definition of Done (DoD)

* [x] **Unity, `callfunc.s`, `tests/main.c` and the sample tests** are in `ARQCP/tests/`.
* [x] **`doc/NFR12/readme.md` complete:** build, run, debug, how to add a test and the rule.
* [ ] **Built and run in the class VM** with `2 Tests 0 Failures 0 Ignored` (#224).
* [ ] **Verified by someone other than the author** on another computer (QA sub-issue #225).
* [ ] **Sub-issue #223 closed.**
