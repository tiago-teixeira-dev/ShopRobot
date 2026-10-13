# 🧪 QA & Test Documentation: [USLP03] Shopping Front-Office Skeleton (Console UI)

* **User Story Reference:** [USLP03: Shopping Front-Office Skeleton](./readme.md)
* **Author (DEV):** Gonçalo Leite
* **QA Lead / Owner:** João Teixeira
* **Target Environment:** Local, JDK 21, terminal
* **Build / Release Version:** Sprint 1, `main` at commit `90ecfe7` (menu checks first run at `3b255f4`; `ShoppingConsoleUI.java` and `Main.java` are the same in both)
* **QA Status:** 🟢 Passed with observations 


---

## 🎯 QA Strategy & Scope

### In-Scope

* AC1: the text menu is shown at start and the user chooses an option by typing it.
* Edge cases of the readme: text instead of a number, unknown option.
* Automated tests of `app-one` and the build (`mvn -B clean verify`, the same command as the nightly build).

### Out-of-Scope

* **Connection to the database.** The first version of the US had an AC2 ("Database ready"). The team decided on 2026-10-13 that the connection to the database is not part of this US (it comes later), so AC2 was removed from the readme and is not tested here. The first text of issue #7 (before the rewrite) only asked for the application to be "prepared to use JDBC to access a relational database"; the structure for that exists (`DatabaseConfig` and the JDBC DAOs in `shared-library`, used by option 1 since USLP04) and was only read, not executed. The official statement was not available to this QA run to double check it.
* Listing the stores (USLP04) and placing orders (not delivered yet). Option 2 is only checked as a placeholder.

---

## 🛠️ Test Environment & Setup

* **Code under test:** `JavaApp/app-one` (`Main`, `ShoppingConsoleUI`) at `main` (`ShoppingConsoleUI.java` SHA-1 `e1ec03e`).
* **How the menu was executed (TC-01 to TC-08):** the sources of `app-one` and `shared-library` were compiled with `javac` (JDK 21.0.12) and `com.example.appone.Main` was started with input piped to the terminal. Maven and the H2 library could not be downloaded in the QA environment, so two H2 classes were replaced by an empty stub. This is valid because none of the tested paths uses the database (only option 1 does, and it is not part of this US).
* **Maven (TC-09, TC-10):** run by the QA owner on his machine (Windows) with the Maven bundled with IntelliJ IDEA 2024.2.4 (`mvn` is not on the PATH) and Temurin JDK 21.0.7.
* **Test data:** terminal input `0`, `abc`, `9`, `2`, empty line, `99999999999`, end of input.

---

## 📋 Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** | AC1: menu is shown at start | Functional | App not running | 1. Start the application | Welcome banner and a text menu (1, 2, 0) are shown | 🟢 PASS | 2026-10-13 | None |
| **TC-02** | AC1: choose an option by typing (exit) | Functional | App running | 1. Type `0`, Enter | Prints *"Thank you for using ShopRobot. See you soon!"*, exit code 0 | 🟢 PASS | 2026-10-13 | None |
| **TC-03** | Text instead of a number | Negative | App running | 1. Type `abc`, Enter | *"Error: Please enter a valid number."* and the menu again | 🟢 PASS | 2026-10-13 | None |
| **TC-04** | Unknown option | Negative | App running | 1. Type `9`, Enter | *"Invalid option! Please try again."* and the menu again | 🟢 PASS | 2026-10-13 | None |
| **TC-05** | Empty line, extra spaces, number too large | Negative | App running | 1. Empty line<br>2. `  0  `<br>3. `99999999999` | Error message for 1 and 3, then the menu again; `  0  ` exits | 🟢 PASS | 2026-10-13 | None |
| **TC-06** | Option 2 (placeholder) | Functional | App running | 1. Type `2`, Enter | Placeholder message, back to the menu | 🟢 PASS | 2026-10-13 | BUG-05 |
| **TC-07** | Option 1 with the USLP04 feature flag off (`-Dfeature.listShops=false`) | Functional | App started with the flag | 1. Type `1`, Enter | *"This feature is not available yet."*, back to the menu | 🟢 PASS | 2026-10-13 | None |
| **TC-08** | Input ends without choosing `0` | Negative | Input closed (Ctrl+Z / Ctrl+D or empty stdin) | 1. Close the input at the prompt | Application ends cleanly | 🟡 MINOR (non-blocking) | 2026-10-13 | BUG-03 |
| **TC-09** | Build and all tests (`mvn -B clean verify` in `JavaApp`) | Regression | Maven, JDK 21 | 1. Run the command | BUILD SUCCESS, no failing test | 🟢 PASS | 2026-10-13 | None |
| **TC-10** | Documented run command (`mvn compile exec:java -pl app-one`) | Functional | Fresh clone | 1. Run the command | Menu appears | 🟡 MINOR (non-blocking) | 2026-10-13 | BUG-06 |

### Execution Log

Commands used for TC-01 to TC-08 (from the folder with the sources, input piped to the application):

```text
javac -d out --release 21 <H2 stub classes> app-one/src/main/**/*.java shared-library/src/main/**/*.java
printf '0\n'                  | java -cp out com.example.appone.Main    # TC-01, TC-02
printf 'abc\n0\n'             | java -cp out com.example.appone.Main    # TC-03
printf '9\n0\n'               | java -cp out com.example.appone.Main    # TC-04
printf '\n  0  \n'            | java -cp out com.example.appone.Main    # TC-05 (empty line, spaces)
printf '99999999999\n0\n'     | java -cp out com.example.appone.Main    # TC-05 (too large)
printf '2\n0\n'               | java -cp out com.example.appone.Main    # TC-06
printf '1\n0\n'               | java -Dfeature.listShops=false -cp out com.example.appone.Main   # TC-07
java -cp out com.example.appone.Main < /dev/null                          # TC-08
```

**TC-02 output (all runs start with the same banner and menu):**

```text
=========================================
       WELCOME TO SHOPROBOT
=========================================

--- Main Menu ---
1. View Stores
2. Place Order
0. Exit
Choose an option:
Thank you for using ShopRobot. See you soon!
[exit code: 0]
```

**TC-03 output (after the first menu):** `Choose an option: Error: Please enter a valid number.` followed by the menu again.  
**TC-04 output:** `Invalid option! Please try again.` followed by the menu again.  
**TC-06 output:** `[Executing: Place Order...]` followed by the menu again.  
**TC-07 output:** `This feature is not available yet.` followed by the menu again.

**TC-08 (minor issue).** With the input closed, the application stops with an error and exit code 1:

```text
Choose an option: Exception in thread "main" java.util.NoSuchElementException: No line found
	at java.base/java.util.Scanner.nextLine(Scanner.java:1660)
	at com.example.appone.ui.ShoppingConsoleUI.start(ShoppingConsoleUI.java:44)
	at com.example.appone.Main.main(Main.java:19)
[exit code: 1]
```

The loop only catches `NumberFormatException`.

**Automated tests of `app-one` (executed in TC-09):**

| Module | Test class | Tests | Observation |
| :--- | :--- | :---: | :--- |
| `app-one` | `ShoppingConsoleUITest` | 1 | Only `testMenuExitOption` (input `0`). No test for invalid input or unknown option, which are in the edge cases of the readme. |
| `app-one` | `MainTest` | 1 | `startsShoppingMenuAndExits` (since `3cc01d8`): starts `Main` with input `0` and checks that the menu is printed. Covers AC1. At `3b255f4` it was a template test that could not pass (BUG-01). |
| `app-one` | `ListShopsUITest` | 5 | USLP04, not part of this US. |

**TC-10 (minor issue).** Run in `JavaApp` on 2026-10-13, as written in the old report:

```text
> mvn compile exec:java -pl app-one
[WARNING] The POM for com.example:shared-library:jar:1.0.0 is missing, no dependency information available
[ERROR] Failed to execute goal on project app-one: Could not resolve dependencies for project com.example:app-one:jar:1.0.0
[ERROR] dependency: com.example:shared-library:jar:1.0.0 (compile)
[ERROR]         Could not find artifact com.example:shared-library:jar:1.0.0 in central (https://repo.maven.apache.org/maven2)
BUILD FAILURE
```

`-pl app-one` builds only `app-one`, and `shared-library` is not installed in the local Maven repository. The documented command does not work on a machine that has not installed the library first (BUG-06).

**TC-09.** Run in `JavaApp` on 2026-10-13 (21:38) by the QA owner, JDK Temurin 21.0.7, at commit `90ecfe7`. The first try (JDK 17 in the terminal) stopped with `release version 21 not supported`, an environment problem; it was repeated with JDK 21:

```text
> mvn -B clean verify
[INFO] shared-library: Tests run: 17, Failures: 0, Errors: 0, Skipped: 0
[INFO] app-one:        Tests run: 7,  Failures: 0, Errors: 0, Skipped: 0
         MainTest 1, ListShopsUITest 5, ShoppingConsoleUITest 1
[INFO] app-two:        Tests run: 11, Failures: 0, Errors: 0, Skipped: 0
[INFO] app-three:      Tests run: 2,  Failures: 0, Errors: 0, Skipped: 0
[INFO] java-apps .......... SUCCESS
[INFO] shared-library ..... SUCCESS
[INFO] app-one ............ SUCCESS
[INFO] app-two ............ SUCCESS
[INFO] app-three .......... SUCCESS
[INFO] BUILD SUCCESS   (Total time: 01:12 min)
```

**Note on `MainTest`.** At commit `3b255f4` it was still the template test (`runsUserManagementWorkflow`, expecting *"Saved users:"*), which could not pass. It was replaced in commit `3cc01d8` (USLP05) by `startsShoppingMenuAndExits`, which types `0` and checks that the menu (*"View Stores"*) is printed. This is why the build is green (BUG-01, fixed).

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **BUG-01** | `MainTest` was a leftover from the template and could not pass (it expected output the application does not produce), which would break `mvn -B clean verify`, the DoD item "no failing tests in `main`" and the nightly build. Found by reading the code at `3b255f4`. | High | High | Fixed in `3cc01d8` (USLP05, Tiago Teixeira) | `3cc01d8` | 🟢 Passed (TC-09) |
| **BUG-02** | Test gap: `ShoppingConsoleUITest` only tests the exit option. The edge cases written in the readme (text instead of a number, unknown option) have no automated test, and test names do not refer to the acceptance criterion. Sub-issue #28 is "Unit tests for menu and connection". | Low | Low | Open (non-blocking) | - | ⏳ Pending |
| **BUG-03** | If the input is closed before the customer types `0`, the application stops with `NoSuchElementException` and a stack trace (exit code 1). | Low | Low | Open (non-blocking) | - | ⏳ Pending |
| **BUG-04** | Documentation of the US was not in order: Status *Done* and DoD items ticked without evidence, link text "USLP03 Feature Title", DoD link pointing to a wrong URL, sequence diagram section in Portuguese ("A definir"), and AC2 and the database description still in the text after the team decided to drop them. | Medium | Medium | Fixed in `readme.md` on 2026-10-13 (to be reviewed). The text of issue #7 on GitHub still has AC2. | - | ⏳ Pending |
| **BUG-05** | Option 2 prints *"[Executing: Place Order...]"* although nothing is executed, and the code has a TODO comment in Portuguese. Out of scope of this US, but the message can mislead the customer. | Low | Low | Open (non-blocking) | - | ⏳ Pending |
| **BUG-06** | The command in the old report, `mvn compile exec:java -pl app-one`, does not work: it builds only `app-one` and `shared-library` is not installed in the local Maven repository (confirmed by TC-10). The readme asks to run "via `exec-maven-plugin`", so the working steps must be documented (for example `mvn install -DskipTests` first, then `mvn -pl app-one exec:java`). | Low | Low | Open (non-blocking) | - | ⏳ Pending |

---

## 🤖 Unit Tests

* **Related App:** `app-one`
* **Related Code:** `com.example.appone.Main`, `com.example.appone.ui.ShoppingConsoleUI`
* **Automated Tests:** `com.example.appone.ui.ShoppingConsoleUITest`, `com.example.appone.MainTest`
* **Execution:** `mvn -B clean verify` (in `JavaApp`), same command as the nightly build (`.github/workflows/nightly-build.yml`)
* **Result:** 🟢 BUILD SUCCESS, 37 tests, 0 failures (TC-09)

---

## 📊 Summary & QA Sign-Off

### Execution Results

* **Total Tests:** 10
* **Passed:** 8 (TC-01 to TC-07, TC-09)
* **Minor issues (non-blocking):** 2 (TC-08, TC-10)
* **Failed:** 0
* **Blocked:** 0

### Acceptance Criteria

| Criterion | Result | Basis |
| :--- | :---: | :--- |
| AC1 - Text menu | 🟢 Met | TC-01 to TC-07, executed |

### Final QA Recommendation

> 🟢 **Approved with observations.** AC1 is met and the build is green (37 tests, 0 failures). The observations (BUG-02, BUG-03, BUG-05, BUG-06) are small and do not block the US. They can be handled later, for example the documented run command (BUG-06) and a few more tests for the menu (BUG-02).

* [ ] **QA Sign-off Approved**
* **Signed By:** João Teixeira (QA Lead)
* **Date:** 13/10/2026
