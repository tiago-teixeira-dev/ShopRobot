# NFR12 – Pair session decisions (#224)

**Issue:** #224 – NFR12 - Pair session: run the first function test with the harness
**Parent:** #201 – NFR12 - Set up the RISC-V assembly build and C unit tests
**Participants:** Carlos Pires, João Teixeira
**Date:** 04/11/2026
**Status:** Confirmed in the pair session. First run done in the class VM on 06/11/2026 (#224 closed)

The setup follows the environment, the Makefile and the unit tests used in the ARQCP lab classes, so that every member can build and test the twelve NFR12 functions (statement §6.2.7) in the same way.

---

## 1. Environment

| Item | Decision |
| :--- | :--- |
| Machine | The ARQCP class virtual machine (antiX on VirtualBox) |
| Compiler | `riscv32-linux-gcc` (Bootlin toolchain installed in the VM) |
| Emulator | `qemu-riscv32 -L ${HOME}/bin/bootlin/riscv32-buildroot-linux-gnu/sysroot` |
| Debugger | `riscv32-linux-gdb` through `make debug`, as in the classes |
| Where the code is edited | In the repository; the VM reaches it through the shared folder (`/media/sf_partilha`) |

## 2. Build flags

| Variable | Value |
| :--- | :--- |
| `CFLAGS` | `-Wall -Wextra -fanalyzer -g` |
| `ARCHFLAGS` | `-march=rv32imd -mabi=ilp32d` |

Note: the statement asks for RV32IM (§5.2.2). The class toolchain and sysroot are built for the `ilp32d` ABI, so the class flags are used. The functions only use RV32IM instructions (no floating-point instructions).

## 3. Unit tests

- Framework: **Unity** (`unity.c`, `unity.h`, `unity_internals.h`), the same files given in the lab classes.
- Every assembly function is called in the tests through **`callfunc.s`** from the class unit tests, which checks that the function respects the RISC-V register convention.
- Assertions: Unity macros such as `TEST_ASSERT_EQUAL_INT` and `TEST_ASSERT_EQUAL_STRING`.

## 4. Folder structure

Until the forum answer FQ25 (folder and framework) arrives, one `ARQCP/` folder at the repository root:

```
ARQCP/
├── Makefile
├── asm.h                 prototypes of the twelve functions (exactly as in the statement)
├── src/                  one .s file per function, named after the function
│   └── example_sum.s     sample function used only to check the setup
└── tests/
    ├── unity.c, unity.h, unity_internals.h
    ├── callfunc.s
    ├── main.c            runs every test
    └── test_example_sum.c
doc/NFR12/readme.md       how to build, run and debug
```

If FQ25 asks for another structure, the files are moved and this document and the readme are updated.

## 5. Makefile

One Makefile in `ARQCP/`, based on the ARQCP class Makefile:

| Command | What it does |
| :--- | :--- |
| `make` | Builds every function and every test into `tests.elf` |
| `make run` | Builds and runs the tests in QEMU |
| `make debug` | Starts QEMU waiting for gdb, as in the classes |
| `make clean` | Removes the generated files |

## 6. Code conventions

- One function per `.s` file, with the same name as the function (`encrypt_data.s`, `sort_array.s`, ...).
- Each `.s` starts with a header comment: function signature, NFR12 acceptance criterion and author.
- RISC-V calling convention: arguments in `a0` to `a7`, result in `a0`, `ra` and any used `s0` to `s11` saved on the stack and restored.
- The prototypes in `asm.h` are never changed (they are the ones in the statement).
- One test file per function: `tests/test_<function>.c`, with test cases named `test_<function>_<case>` (for example `test_sort_array_descending`), covering the success case and the failure cases of the acceptance criterion.
- A new test file is added to `tests/main.c` with `RUN_TEST(...)`.

## 7. Sample test

`example_sum.s` (`int example_sum(int a, int b)`) and `test_example_sum.c` exist only to prove that the build, Unity and `callfunc.s` work. They are not one of the twelve functions.

## 8. Split

| Sub-issue | Owner |
| :--- | :--- |
| #222 ARQCP folder and Makefile | Carlos Pires |
| #223 Unity harness, sample test and doc/NFR12/readme.md | João Teixeira (after #222) |
| #224 Pair session and first test run in the class VM | Carlos Pires, João Teixeira |
| #225 QA review: build and run the sample test on another computer | Gonçalo Leite |

Function groups after the setup (Sprint Planning #110):

| Functions | Owner |
| :--- | :--- |
| AC01 encrypt_data, AC02 decrypt_data, AC12 trim_string | Tiago Teixeira |
| AC03 insert_event, AC04 get_event, AC07 get_rnd_value | Gonçalo Leite |
| AC05 insert_step_event, AC06 get_step_event, AC08 format_command | Carlos Pires |
| AC09 extract_data, AC10 sort_array, AC11 median | João Teixeira |

## 9. Open points

- FQ25 on the forum: folder and test framework for NFR12.
- NFR12 AC08 refers to "Subsection 3.3.1", but the command format is described in §5.2.5.1. To confirm on the forum. Until then, §5.2.5.1 is used (decision D10 in [readme.md](./readme.md)).

## 10. Result of the first run

Run with `make clean` and `make run` in the `ARQCP/` folder of the class VM.

| Item | Result |
| :--- | :--- |
| Machine | ARQCP class VM (antiX on VirtualBox), on Carlos Pires's computer, 06/11/2026 |
| First function tested | `get_step_event` (AC06, #237), with the harness of #223 |
| Without the function (Red) | `make run` stops with `undefined reference to 'get_step_event'` |
| With the function (Green) | `example_sum` (2) and `get_step_event` (2) tests pass |
| Tests | 4 Tests 0 Failures 0 Ignored, `OK` |
| Register convention | No "Please respect the correct register usage" message |

The harness works as planned: a new function only needs its `.s`, its `test_<function>.c` and its `RUN_TEST` lines in `tests/main.c`, with no change to the `Makefile`. After AC05 (#236) and AC08 (#238), the same run gives `10 Tests 0 Failures 0 Ignored`.
