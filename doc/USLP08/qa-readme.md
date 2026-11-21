# 🧪 QA & Test Documentation: [USLP08] Import the initial robot fleet from robots.csv

* **User Story Reference:** [USLP08: Import the initial robot fleet from robots.csv](./readme.md) (issue #112, sub-issues #129 to #134; QA #135)
* **Author (DEV):** Carlos Pires
* **QA Lead / Owner:** Gonçalo Leite
* **Target Environment:** macOS, JDK 21, local Oracle XE 21c in Docker (`gvenzl/oracle-xe:21-slim`, NFR06). A separate schema, `SHOPROBOT_QA`, created **from scratch** with `02-schema.sql`, `03-base-data.sql` and `04-functions.sql`, so that the results do not depend on the data of earlier imports.
* **Build / Release Version:** Sprint 2, `main` at commit `9772354`; re-test at commit `236e290` (after the fix of QA-01)
* **QA Status:** 🟡 **PASS WITH REMARKS.** The five acceptance criteria are met: 15 test cases run, 14 passed, 1 failed (TC-12, an anonymous-block test that depends on the state of the database). The remarks are about an unclear database error, a robot repeated in the file, the empty sequence diagram, the readme and the tests of the PL/SQL functions. A blocking defect of **another story** (USLP10) was found while building the database (QA-01); it was fixed in `37272f3` and re-tested on 2026-11-21.

---

## 🎯 QA Strategy & Scope

### In-Scope
* Only the robots of at most 30 kg and 80 litres imported, limits included (AC1, A2).
* The station of the file ignored: every imported robot without a station (AC2).
* The name "ShopRobot n" built from the id, without the leading zeros (AC3, A1).
* Each invalid line of the file reported with its number and reason, the other lines imported (AC4, A5).
* The list of the imported robots, regular first, then refrigerated (AC5).
* Importing the same file again updates the robots, no duplicates (A3, D2).
* PL/SQL functions `fn_import_robot` and `fn_get_fleet_robots`, with their anonymous-block tests (NFR08, NFR09, NFR10).
* Column `ROBOT.name` (NFR07).
* Back-office option 7 and its feature flag `feature.importRobots`.
* Unit tests isolated from the database with Mockito or a list in memory (NFR11).
* The readme and the sequence diagram, compared with the forum answers.

### Out-of-Scope
* The use of the fleet by USLP12 (estimate of the robots of a cart).
* The ESINF robots of Sprint 1 (`Robot`, USEI01), which are read from the same file in memory.

---

## 🛠️ Test Environment & Setup

* **Database from scratch**, in a separate schema of the local Oracle XE (the `SHOPROBOT` schema of the QA owner was not changed):
  ```
  -- as SYSDBA, in XEPDB1
  CREATE USER SHOPROBOT_QA IDENTIFIED BY "<password>" QUOTA UNLIMITED ON USERS;
  GRANT CREATE SESSION, CREATE TABLE, CREATE PROCEDURE, CREATE SEQUENCE, CREATE VIEW, CREATE TRIGGER TO SHOPROBOT_QA;
  -- as SHOPROBOT_QA, from a copy of the repository folder
  @database/02-schema.sql
  @database/03-base-data.sql
  @database/04-functions.sql
  SET SERVEROUTPUT ON
  @database/tests/test-fn_import_robot.sql
  ```
* **Build and unit tests**, from the `JavaApp` folder: `mvn -B clean verify` (JDK 21, without the `DB_` variables).
* **Back-office**, from the `JavaApp` folder, with `DB_URL` of the local Oracle XE and `DB_USER=SHOPROBOT_QA`:
  ```
  mvn -q -pl shared-library install -DskipTests
  mvn -q -pl app-two exec:java
  ```
  Option **7**, then `Robots file [data/robots.csv]` (Enter = default).
* **File with errors** (`robots-qa.csv`), one case per line:

  | Line | Content | Case |
  | ---: | :--- | :--- |
  | 2 | `R0100,30,80,true,50,READY,S001` | limits included (A2) |
  | 3 | `R0101,30.1,80,false,50,READY,S001` | over the limit, ignored |
  | 4 | `R0102,abc,80,...` | invalid weight |
  | 5 | `R0103,25,80,maybe,50,READY,` | invalid cooling, empty station |
  | 6 | `R0104,25,80,false,101,READY,S001` | battery over 100 |
  | 7 | `R0105,...,FLYING,S001` | invalid status |
  | 8 | `X0106,...` | invalid id |
  | 9 | `R0107,25,80,false,50,READY` | 6 fields |
  | 10 | `R00108,25,80,false,50,READY,S001` | id of 6 characters |
  | 11 | `R0109,25,80,false,50,ready,S999` | status in lower case, station that does not exist |
  | 12 | `R0110,0,80,false,50,READY,S001` | weight 0 |
  | 13 | `R0100,25,40,false,60,BUSY,S001` | the id of line 2 again |

### How the review was run (2026-11-21)

1. `mvn -B clean verify` without the `DB_` variables.
2. `02`, `03` and `04` in the new schema `SHOPROBOT_QA` (QA-01 found here), then `test-fn_import_robot.sql`.
3. In the back-office: option 7 with the provided file, again with the same file, with `robots-qa.csv` and with `nope.csv`; then `-Dfeature.importRobots=false`.
4. SQL queries on `ROBOT`, then `test-fn_import_robot.sql` again.
5. Code review of the classes, the functions, the tests, the readme and the diagram, and reading of the forum threads about USLP08.

### Re-test after the pull (2026-11-21, commit `236e290`)

The pull brought 12 commits; none changes the code, the tests, the functions or the documents of USLP08. Commit `37272f3` (Tiago Teixeira) puts the function back in `fn_find_customer_by_email.sql` (QA-01). Everything was run again on a **new** `SHOPROBOT_QA` schema:

| Check | Result |
| :--- | :--- |
| `02`, `03`, `04` on a new schema | No error; 17 `Function created.`; 17 functions `VALID` (QA-01 fixed) |
| `test-fn_import_robot.sql` on the new schema | 4 `PASS` |
| `test-fn_find_customer_by_email.sql` (USLP10, to check the fix) | 3 `PASS` |
| `mvn -B clean verify` | BUILD SUCCESS: 445, 25, 137 (1 skipped, `MainTest`), 2 tests, 0 failures |
| Option 7: provided file twice, `robots-qa.csv`, `nope.csv`, flag off | The same results as the first run (TC-01, TC-02, TC-05 to TC-11) |
| `test-fn_import_robot.sql` after the imports | 3 `PASS` and the same `FAIL` of the last block (QA-04 still open) |

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1, AC3, AC5) | Import of the provided file | Functional | Database from scratch | 1. Option 7 2. Enter | `Imported 7 robot(s); 23 ignored (more than 30 kg or 80 l).`; 5 regular robots (2, 13, 14, 19, 29) and 2 refrigerated (7, 10), with their details | 🟢 PASS | 2026-11-21 | — |
| **TC-02** (A3, D2) | Import the same file again | Functional + SQL | TC-01 | 1. Option 7, Enter 2. Count the robots | The same output; no new rows in `ROBOT` | 🟢 PASS | 2026-11-21 | — |
| **TC-03** (AC2) | Station ignored | SQL | TC-01 | 1. `SELECT robot_id, station_id FROM ROBOT WHERE name IS NOT NULL;` | Every robot with a name has `station_id` `NULL` | 🟢 PASS | 2026-11-21 | QA-07 |
| **TC-04** (AC3) | Names | SQL | TC-01 | 1. The SQL of TC-03 with `name` | `R0002` is `ShopRobot 2`, `R0010` is `ShopRobot 10`: no leading zeros | 🟢 PASS | 2026-11-21 | — |
| **TC-05** (AC1, A2) | Limits included | Functional | `robots-qa.csv` | 1. Option 7, the file | Line 2 (30 kg, 80 l) imported; line 3 (30.1 kg) ignored: `1 ignored` | 🟢 PASS | 2026-11-21 | QA-03 |
| **TC-06** (AC4, A5) | Invalid lines | Functional | `robots-qa.csv` | 1. Option 7, the file | One `! Line N: <reason>` for lines 4, 5, 6, 7, 8, 9 and 12; the valid lines imported | 🟢 PASS | 2026-11-21 | — |
| **TC-07** (AC4) | Robot refused by the database | Functional | `robots-qa.csv` | 1. Option 7, the file | Line 10 (`R00108`) reported with a clear reason | 🟡 REMARKS | 2026-11-21 | QA-02 |
| **TC-08** (AC2) | Station that does not exist, status in lower case | Functional + SQL | `robots-qa.csv` | 1. Option 7, the file 2. SQL of `R0109` | `R0109` imported as `READY`, without a station | 🟢 PASS | 2026-11-21 | — |
| **TC-09** | Robot repeated in the file | Functional + SQL | `robots-qa.csv` | 1. Option 7, the file 2. SQL of `R0100` | The repeated id is reported, or the summary counts it once | 🟡 REMARKS | 2026-11-21 | QA-03 |
| **TC-10** | File that does not exist | Functional | — | 1. Option 7, `nope.csv` | `Error: could not read the file nope.csv.`; back to the menu | 🟢 PASS | 2026-11-21 | — |
| **TC-11** | Feature flag off | Functional | — | 1. Run with `-Dfeature.importRobots=false` 2. Option 7 | `This feature is not available yet.` | 🟢 PASS | 2026-11-21 | — |
| **TC-12** (NFR10) | Anonymous-block tests | PL/SQL | Scripts run | 1. `test-fn_import_robot.sql` on the new database 2. Again after TC-01 to TC-09 | 4 `PASS`, no `FAIL`, both times | 🔴 FAIL | 2026-11-21 | QA-04 |
| **TC-13** | Unit tests | Automated | — | 1. `mvn -B clean verify` | BUILD SUCCESS; `RobotCsvReaderTest` 4, `RobotImportUITest` 3, `JdbcRobotDaoTest` 3, option 7 in `BackOfficeConsoleUITest` | 🟢 PASS | 2026-11-21 | — |
| **TC-14** (NFR07 to NFR09) | Code review | Code Review | — | 1. Read the classes and the functions | DAO and PL/SQL functions only, no `COMMIT`, no procedures, collections or records; `ROBOT.name` in `02-schema.sql` | 🟢 PASS | 2026-11-21 | QA-05, QA-08 |
| **TC-15** | Readme and diagram | Code Review | — | 1. Compare the readme with the forum 2. Open `sequence-diagram.svg` | The forum answers registered; the diagram visible | 🟡 REMARKS | 2026-11-21 | QA-06 |

### Execution Log

* **TC-01:** the output was the one of the readme, robot by robot: `Regular robots (5)` with ShopRobot 2, 13, 14, 19 and 29, and `Refrigerated robots (2)` with ShopRobot 7 and 10, each with `max 25,0 kg, 80,0 l`, the battery and the status. The decimal comma comes from the Portuguese language of the system, as the readme says.
* **TC-02:** the second import printed exactly the same lines. At the end of all the runs `ROBOT` had 32 rows: the 30 of the base data and the 2 new robots of `robots-qa.csv` (`R0100`, `R0109`), so the second import of the provided file added no row.
* **TC-03 / TC-04:** after all the runs, the 9 robots with a name (the 7 of the file and `R0100` and `R0109` of TC-05 to TC-09) had `station_id` `NULL` and the names `ShopRobot 2`, `ShopRobot 7`, `ShopRobot 10`, `ShopRobot 13`, `ShopRobot 14`, `ShopRobot 19`, `ShopRobot 29`, `ShopRobot 100` and `ShopRobot 109`. The 23 robots of the base data over the limits are still in the table with their station (QA-07).
* **TC-05 / TC-06:** with `robots-qa.csv` the summary was `Imported 3 robot(s); 1 ignored (more than 30 kg or 80 l).` and 8 problems:
  ```
  ! Line 4: invalid max_weight_kg 'abc'.
  ! Line 5: has_cooling must be true or false, found 'maybe'.
  ! Line 6: battery_pct must be between 0 and 100.
  ! Line 7: invalid status 'FLYING'.
  ! Line 8: invalid robot id 'X0106'.
  ! Line 9: expected 7 fields, found 6.
  ! Line 12: max_weight_kg must be positive.
  ! R00108: Error calling fn_import_robot
  ```
  The line of 30 kg and 80 l was accepted and the line of 30.1 kg was counted as ignored.
* **TC-07:** `R00108` passes the check of the file (`R\d+`) but has 6 characters and `ROBOT.robot_id` is `VARCHAR2(5)`. The problem shown was only `R00108: Error calling fn_import_robot`, without the reason (QA-02).
* **TC-08:** `R0109` (`ready`, station `S999`) was saved as `READY`, without a station.
* **TC-09:** `R0100` is on lines 2 and 13. Both were saved, so the summary says `Imported 3 robot(s)` for 2 different robots, and the values of line 2 (30 kg, 80 l, refrigerated) were replaced by the ones of line 13 (25 kg, 40 l, regular) with no message (QA-03).
* **TC-10 / TC-11:** the messages of the matrix.
* **TC-12:** on the new database the script printed 4 `PASS`. After the imports of TC-01 to TC-09 the last block printed `FAIL fn_get_fleet_robots: returned R0002,R0013,R0014,R0019,R0029,R0100,R0109,R0007,R0010`: it expects only `R0002,R0007`, so it fails whenever the fleet was imported before (QA-04).
* **TC-13:** `mvn -B clean verify` BUILD SUCCESS: shared-library 445 tests, app-two 137 (1 skipped, `MainTest`, as before), 0 failures.
* **TC-14 / TC-15:** see QA-05, QA-06 and QA-08.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **QA-01** | **Not of USLP08, blocking for a new database.** `database/functions/fn_find_customer_by_email.sql` (USLP10) contains the **anonymous-block tests** of the function instead of the function (since commit `bc21a4f`, #288). On a new database `04-functions.sql` stops there with `PLS-00201: identifier 'FN_FIND_CUSTOMER_BY_EMAIL' must be declared` (`WHENEVER SQLERROR EXIT`), so only 8 of the 17 functions are created: none of USLP09, USLP10, USLP11 and USLP12. The two functions of USLP08 come before it and were created. A database created before that commit still works, which hides the problem. Suggestion: restore the function from commit `1e21f4a` (or the version of #288) in that file and keep the tests in `database/tests/`. Reported to the author of USLP10. | High | P1 | Fixed | `37272f3` (Tiago Teixeira) | 🟢 PASS (17 functions, 2026-11-21) |
| **QA-02** | A robot refused by the database is shown only as `R00108: Error calling fn_import_robot`, without the reason (AC4 asks that each error is clearly shown). The cause is `ORA-12899` (the id has 6 characters and `ROBOT.robot_id` is `VARCHAR2(5)`). Files: `RobotImportUI.java` (`robot.id() + ": " + e.getMessage()`), `PlsqlDao` (message `Error calling ...`). Suggestion: check the id in `RobotCsvReader` as `R` and 1 to 4 digits, and show the message of the cause of the `DaoException` (same remark as QA-02 of USLP10). | Low | P3 | Open | — | — |
| **QA-03** | A robot repeated in the file is saved twice: the second line replaces the first with no message, and the summary counts it twice (`Imported 3 robot(s)` for 2 robots). Suggestion: report the repeated id as a problem of the file (`Line 13: robot R0100 repeated, only the first line is kept.`), or count the robots saved once. | Low | P3 | Open | — | — |
| **QA-04** | The last block of `test-fn_import_robot.sql` depends on the state of the database: it expects the fleet to be exactly `R0002,R0007`, so it prints `FAIL` after any import of option 7 (TC-12). Suggestion: check only that `R0002` comes before `R0007` (or that every regular robot comes before every refrigerated one), whatever other robots have a name. | Low | P3 | Open | — | — |
| **QA-05** | The PL/SQL tests do not cover the limits included (30 kg and 80 l accepted) or a missing value (`-20002`), and `fn_import_robot` does not check the cooling (0/1), the battery (0 to 100), the status or a weight or volume of 0: those cases end in `ORA-02290` (check constraint of `ROBOT`) instead of `-20002`/`-20004`. The Java reader checks them before, so it does not happen from option 7. Suggestion: one test for 30/80 and one for `-20002`; the other checks are optional. | Low | P4 | Open | — | — |
| **QA-06** | Documentation: `doc/USLP08/sequence-diagram.svg` is **empty (0 bytes)**, so the readme shows no diagram (NFR05, DoD). The `.puml` is correct: `plantuml -tsvg sequence-diagram.puml` makes a valid SVG of 22 KB. The readme also says "No clarifications registered yet" and keeps A1 to A5 "to be confirmed in the forum", but the client answered them: d=7569 (05/11, 30 kg and 80 l), d=7639 (09/11, update the existing robots, A3) and d=7640 (09/11, import the battery and the status as in the file, and the name is "ShopRobot", A1). The status says *Done* while the ACs are not ticked and the QA is open. | Low | P3 | Open | — | — |
| **QA-07** | Information, not a defect of the code: the base data (`03-base-data.sql`) has the 30 robots of the file with their station, so the 23 robots over the limits stay in `ROBOT` with a station after the import. The fleet is the robots with a name (A4), so option 7 shows only the 7, as expected. USLP12 must use the fleet (`fn_get_fleet_robots`), not every row of `ROBOT`. | Info | — | Noted | — | — |
| **QA-08** | Javadoc: the public constructors of `RobotImportUI` and `JdbcRobotDao` have no Javadoc, and `RobotCsvReader.read` has no `@param`, `@return` and `@throws`. | Low | P4 | Open | — | — |

**Known limitations (from the readme):**
* The decimal separator of the list follows the language of the system (`25,0` in Portuguese).
* The fleet shown after the import is read from the database (D8), so it also shows the robots of earlier imports.

---

## 🤖 Unit Tests

* **Related App:** JavaApp (`shared-library`, `app-two`) and `database/`
* **Related Code:** `FleetRobot`, `RobotDao`, `JdbcRobotDao`, `RobotCsvReader`, `RobotImportResult`, `RobotImportUI`, `BackOfficeConsoleUI` (option 7), `fn_import_robot`, `fn_get_fleet_robots`
* **Automated Tests:** `RobotCsvReaderTest` (4), `RobotImportUITest` (3, list in memory), `JdbcRobotDaoTest` (3, Mockito), `BackOfficeConsoleUITest` (option 7); anonymous blocks: 4
* **Execution:** `mvn -B clean verify` and `test-fn_import_robot.sql`
* **QA result:** BUILD SUCCESS, all the tests above passing (2026-11-21); 4 `PASS` on a new database, 3 `PASS` and 1 `FAIL` after an import (QA-04)

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 15
* **Passed:** 11
* **Passed with remarks:** 3 (TC-07, TC-09, TC-15)
* **Failed:** 1 (TC-12, QA-04)
* **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Only robots within the limits | 🟢 Met | TC-01, TC-05 | — |
| AC2 - Station ignored | 🟢 Met | TC-03, TC-08 | QA-07 |
| AC3 - Robot name | 🟢 Met | TC-01, TC-04 | — |
| AC4 - Import errors | 🟡 Met with remarks | TC-06, TC-07, TC-09, TC-10 | QA-02, QA-03 |
| AC5 - List of imported robots | 🟢 Met | TC-01, TC-02 | — |

### Code Review

* [ ] Javadoc on classes and public methods (QA-08)
* [x] DAO pattern and PL/SQL API only: no SQL in Java, no procedures, collections or records (NFR08, NFR09)
* [x] No `COMMIT` inside the functions
* [x] No business rules in the UI: the reader checks the file, the UI saves and prints
* [x] Unit tests isolate the database (NFR11)
* [x] Feature flag works (TC-11)
* [x] Data model updated: `ROBOT.name` (NFR07)
* [x] No failing tests in `main` (TC-13)
* [ ] Database errors show their cause (QA-02)
* [ ] Anonymous-block tests independent of the state of the database (QA-04)
* [ ] Sequence diagram in SVG visible and forum answers registered (QA-06)

### Final QA Recommendation

> 🟡 **Pass with remarks.** The five acceptance criteria are met. On a database created from scratch, option 7 imports the 7 robots of at most 30 kg and 80 litres (limits included), ignores the other 23, saves every robot without a station and with the name `ShopRobot n`, lists them split into regular and refrigerated, updates them without duplicates when the file is imported again, reports each invalid line with its number and reason, and is hidden by its flag. The unit tests and the anonymous blocks pass on a new database. To fix: the message of a robot refused by the database (QA-02), a robot repeated in the file (QA-03), the last anonymous block that fails after an import (QA-04) and the empty SVG and the forum answers in the readme (QA-06). QA-01, of USLP10, blocked every new database; it was fixed in `37272f3` and the re-test on a new database passed (17 functions).

* [ ] **QA Sign-off Approved**
* **Signed By:** Gonçalo Leite
* **Date:** 21-11-2026
