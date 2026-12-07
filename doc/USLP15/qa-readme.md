# 🧪 QA & Test Documentation: [USLP15] Import the robot fleet with its stations from robots.csv

* **User Story Reference:** [USLP15: Import the robot fleet with its stations from robots.csv](./readme.md) (issue #316, sub-issues #317 to #323; QA #323)
* **Author (DEV):** João Teixeira
* **QA Lead / Owner:** Carlos Pires
* **Target Environment:** Windows 11, JDK 21 (IntelliJ IDEA 2025.3); Oracle XE 21c installed locally (`localhost:1521/XEPDB1`, user `SHOPROBOT`), database recreated with `02-schema.sql`, `03-base-data.sql` and `04-functions.sql`; the `DB_` variables set (NFR06).
* **Build / Release Version:** Sprint 3, `main` at `222e81a`, tested on 2026-12-07
* **QA Status:** 🟡 **Passed** (all acceptance criteria pass; the SVG diagram and the Assigned Work table are missing)

---

## 🎯 QA Strategy & Scope

### In-Scope
* Import of the robots of `robots.csv` into their stations, replacing the import of USLP08 (AC1, AC3).
* Only robots of at most 30 kg and 80 litres; the limits are inclusive (AC2, A1).
* Robot with an unregistered station: not imported, shown as an error (AC4, D1).
* Full station: the new robot is refused; a robot already in the station is updated (AC4, D2, D3, A2).
* Robot names "ShopRobot n" (AC5) and the errors of the file (AC6).
* List of the imported robots by type and by station (AC7, D5).
* Importing the same file twice: robots updated, none duplicated (AC1, D3).
* Back-office option 7 and its feature flag `feature.importRobots`.
* The PL/SQL functions `fn_import_robot` and `fn_get_fleet_robots` and their anonymous-block tests (NFR08, NFR09, NFR10); Mockito in the DAO tests (NFR11).

### Out-of-Scope
* Registering stations (USLP14, verified in its own QA).
* The robot import rules of USLP08 that did not change (verified in the USLP08 QA).

---

## 🛠️ Test Environment & Setup

* **Database** (SQL*Plus as `SHOPROBOT`, from the repository folder):
  ```sql
  @database/02-schema.sql
  @database/03-base-data.sql
  @database/04-functions.sql
  SET SERVEROUTPUT ON
  @database/tests/test-fn_import_robot.sql
  ```
* **Build and unit tests:** IntelliJ, Maven goal `clean verify` on `JavaApp`.
* **Back-office:** `com.example.apptwo.Main`, option **7**. Enter uses `data/robots.csv`; otherwise the path of a test file.
* **Test files** (outside the repository, header `robot_id,max_weight_kg,max_volume_l,has_cooling,battery_pct,status,station_id`):

  | File | Lines |
  | :--- | :--- |
  | `tc03.csv` | `R9001,20,50,false,90,READY,S999` and `R9003,20,50,false,90,READY,S001` |
  | `tc04.csv` | `R0013,25,80,false,78,READY,S003` and `R9002,20,50,false,90,READY,S003` |
  | `tc05.csv` | `R9004,20,50,false,90,READY,` |
  | `tc06.csv` | `R9005,30,80,false,90,READY,S002` and `R9006,30.1,80,false,90,READY,S002` |

* **Full station (TC-04):** the capacity of S003 is set to the number of robots it has (5), and restored to 10 afterwards:
  ```sql
  SELECT COUNT(*) FROM ROBOT WHERE station_id = 'S003';
  UPDATE ROBOT_STATION SET max_capacity = 5 WHERE station_id = 'S003';
  COMMIT;
  ```
* **Feature flag off (TC-07):** VM option `-Dfeature.importRobots=false` in the run configuration of `com.example.apptwo.Main`.
* **Clean up:**
  ```sql
  DELETE FROM ROBOT WHERE robot_id LIKE 'R9%';
  UPDATE ROBOT_STATION SET max_capacity = 10 WHERE station_id = 'S003';
  COMMIT;
  ```

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1, AC2, AC3, AC5, AC7) | Normal import | Functional | Base data | 1. Option 7 2. Enter | `Imported 7 robot(s); 23 ignored`; regular (5): S001 ShopRobot 29, S003 ShopRobot 13, S005 ShopRobot 2, 14, 19; refrigerated (2): S001 ShopRobot 10, S005 ShopRobot 7 | 🟢 | 2026-12-07 | — |
| **TC-02** (AC1, D3) | Same file twice | Functional | TC-01 | 1. Option 7, Enter again 2. Query of duplicates | Same result; `SELECT robot_id, COUNT(*) … HAVING COUNT(*) > 1` returns no rows | 🟢 | 2026-12-07 | — |
| **TC-03** (AC4, D1) | Unregistered station | Functional | TC-01 | 1. Option 7, `tc03.csv` 2. Query R9001, R9003 | `! R9001: station S999 is not registered.`; R9003 imported in S001 | 🟢 | 2026-12-07 | — |
| **TC-04** (AC4, D2, D3) | Full station | Functional | S003 capacity = its 5 robots | 1. Option 7, `tc04.csv` 2. Query R0013, R9002 | R0013 updated (`Imported 1 robot(s)`); `! R9002: The station S003 is full.`; only R0013 in the database | 🟢 | 2026-12-07 | — |
| **TC-05** (AC6) | Empty station in the file | Functional | — | 1. Option 7, `tc05.csv` | `! Line 2: station_id is required.`; nothing imported | 🟢 | 2026-12-07 | — |
| **TC-06** (AC2, A1) | Limits of 30 kg and 80 l | Functional | — | 1. Option 7, `tc06.csv` 2. Query R9005, R9006 | R9005 (30 kg, 80 l) imported in S002; R9006 (30.1 kg) ignored; only R9005 in the database | 🟢 | 2026-12-07 | — |
| **TC-07** | Feature flag off | Functional | VM option `-Dfeature.importRobots=false` | 1. Option 7 | `This feature is not available yet.` | 🟢 | 2026-12-07 | — |
| **TC-08** (NFR10) | Rules in the database | SQL | Database recreated | 1. Run `test-fn_import_robot.sql` | 8 `PASS`, no `FAIL` | 🟢 | 2026-12-07 | BUG-01 (setup) |
| **TC-09** | Unit tests | Automated | — | 1. `clean verify` | USLP15 tests pass: `RobotCsvReaderTest` 6, `RobotImportUITest` 7, `JdbcRobotDaoTest` 6 | 🟡 | 2026-12-07 | BUG-03 |
| **TC-10** (NFR08, NFR09, NFR11) | Data access | Code Review | — | 1. Read `JdbcRobotDao`, `JdbcRobotDaoTest` and the two functions | Java only calls the functions through `PlsqlDao`; no procedures, collections, records or `COMMIT`; Mockito in the DAO test | 🟢 | 2026-12-07 | — |
| **TC-11** | PL/SQL taught in BDDAD; no rules in the UI | Code Review | — | 1. Read the two functions, `test-fn_import_robot.sql` and `RobotImportUI` | Only constructs of the classes; the UI only reads, calls and prints | 🟡 | 2026-12-07 | BUG-04, BUG-05 |
| **TC-12** (NFR05) | Sequence diagram | Code Review | — | 1. Look in `doc/USLP15/` | `sequence-diagram.svg` generated from the `.puml` | 🔴 | 2026-12-07 | BUG-02 |
| **TC-13** (NFR07) | Data dictionary and Assigned Work | Code Review | — | 1. Read `doc/glossary/readme.md` and `doc/readme.md` | Glossary covers the robot name and station; USLP15 in the Assigned Work table | 🟡 | 2026-12-07 | BUG-06 |

### Execution Log

* **TC-08:** the first run of `02-schema.sql` stopped with `ORA-00904: : invalid identifier` in `CREATE TABLE ROBOT_STATION` (BUG-01, from USLP14). After removing the `;` at the end of a comment inside that table (local change only), the three scripts ran: 23 tables, 31 foreign keys, all functions created with `No errors.`; `test-fn_import_robot.sql` gave 8 `PASS` (new robot, update without duplicate, `-20004`, `-20002`, `-20005`, update in a full station, `-20006`, fleet order).
* **TC-09:** `RobotCsvReaderTest` 6/6, `RobotImportUITest` 7/7, `JdbcRobotDaoTest` 6/6. `shared-library`: 754 tests, 0 failures (14 skipped, USEI12); `app-one`: 69, 0 failures; `app-two`: 174, **1 failure** outside USLP15 (BUG-03), so `app-three` was skipped and the build ended in `BUILD FAILURE`.
* **TC-01 and TC-02:** the output matches the readme exactly, except that the numbers use a comma (`25,0 kg`) because of the Windows locale (BUG-05).
* **TC-03:** `Imported 1 robot(s); 0 ignored`; `ShopRobot 9003 (R9003)` in S001; `1 problem(s) found: ! R9001: station S999 is not registered.`; the database has only `R9003 S001`.
* **TC-04:** a first attempt with the capacity of S003 at 4 also refused R0013. This is right: S003 has 5 robots, so the 4 other robots already fill 4 spots (A2). With the capacity at 5 (its 5 robots), R0013 was updated and R9002 refused (`! R9002: The station S003 is full.`), as D2 and D3 say. Capacity restored to 10.
* **TC-05:** `Imported 0 robot(s)`; `! Line 2: station_id is required.`
* **TC-06:** `Imported 1 robot(s); 1 ignored`; `ShopRobot 9005 (R9005) | max 30,0 kg, 80,0 l` in S002; the database has only R9005.
* **TC-07:** with `-Dfeature.importRobots=false` on the command line, option 7 printed `This feature is not available yet.`
* **Clean up:** `2 rows deleted.` (R9003, R9005); S003 back to `max_capacity` 10.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| BUG-01 | `database/02-schema.sql` does not run in SQL*Plus: in `CREATE TABLE ROBOT_STATION` a comment ends with `;` (`… stations.csv (Sprint 1);`), so SQL*Plus ends the statement there and gives `ORA-00904`. Not USLP15: it came with USLP14 (`45287d1`). Fix: remove the `;` at the end of the comment. Reported to Gonçalo Leite. | High (nobody can create the database) | High | Open | — | ⏳ |
| BUG-02 | `doc/USLP15/sequence-diagram.svg` is missing; only the `.puml` exists (NFR05). The readme says it still has to be generated. | Medium | Medium | Open | — | ⏳ |
| BUG-03 | `BackOfficeConsoleUITest.option10SearchesTheLoadedMap` fails on Windows with `JAVA_TOOL_OPTIONS=-Dfile.encoding=IBM850`: the search for "O Boticário" finds no place, probably because of the accent and the encoding. Not USLP15 (option 10). Reported to the author of that test. | Medium | Medium | Open | — | ⏳ |
| BUG-04 | `database/tests/test-fn_import_robot.sql` (line 158) uses `CASE WHEN … END`, which was not taught in BDDAD. Only in the test script, not in the functions. | Low | Low | Open | — | ⏳ |
| BUG-05 | `RobotImportUI` prints the limits with `printf` without a `Locale`, so on a Portuguese Windows they show `25,0 kg` instead of `25.0 kg` (readme). Cosmetic. | Low | Low | Open | — | ⏳ |
| BUG-06 | USLP15 is not in the Assigned Work table of `doc/readme.md` (DoD item still open in the readme). | Low | Medium | Open | — | ⏳ |

**Known limitations (from the readme):**
* The Java tests keep the database in memory, so "full station" and "update without duplicate" are only proved against Oracle by the SQL blocks (TC-08) and by TC-02 and TC-04.
* A robot already in the database that fails the new rules stays as it is (A3, D4).
* The station is checked in Java before saving and again in `fn_import_robot` (D1); the check in `RobotImportUI` is a rule in the UI, accepted because the database repeats it (`-20005`).

---

## 🤖 Unit Tests

* **Related App:** JavaApp (`shared-library`, `app-two`), `database/`
* **Related Code:** `FleetRobot`, `RobotCsvReader`, `RobotImportUI`, `RobotDao`, `JdbcRobotDao`, `BackOfficeConsoleUI` (option 7); `fn_import_robot`, `fn_get_fleet_robots`
* **Automated Tests:** `RobotCsvReaderTest` (6), `RobotImportUITest` (7), `JdbcRobotDaoTest` (6); anonymous blocks: 8
* **Execution:** `clean verify` (JDK 21); `test-fn_import_robot.sql` in SQL*Plus
* **Author result:** all the tests above passing (readme)
* **QA result:** 19 of 19 Java tests and 8 of 8 anonymous blocks passing (TC-08, TC-09); the full build fails on one test of another story (BUG-03)

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 13 of 13
* **Passed:** 9
* **Passed with remarks:** 3 (TC-09, TC-11, TC-13)
* **Failed:** 1 (TC-12, documentation)
* **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Replaces the import of USLP08 | 🟢 PASS | TC-01, TC-02, TC-08 | No duplicates after two imports |
| AC2 - Only robots within the limits | 🟢 PASS | TC-01, TC-06 | 30 kg and 80 l are accepted, 30.1 kg is not |
| AC3 - Robot in its station | 🟢 PASS | TC-01, TC-03 | |
| AC4 - Missing or full station | 🟢 PASS | TC-03, TC-04, TC-08 | Robot already in a full station is updated (D3) |
| AC5 - Robot name | 🟢 PASS | TC-01, TC-03, TC-06 | R0002 → "ShopRobot 2", R9003 → "ShopRobot 9003" |
| AC6 - Import errors | 🟢 PASS | TC-03, TC-04, TC-05 | One line per problem, with the line or the robot |
| AC7 - Robots by type and by station | 🟢 PASS | TC-01 | Decimal comma on a Portuguese Windows (BUG-05) |

### Code Review

* [x] Javadoc on classes and public methods (`JdbcRobotDao.findFleet` has none; the class comment of `RobotImportUI` still says only USLP08)
* [x] Java access through DAO and PL/SQL API only; no procedures, collections or records; no `COMMIT` in the functions (TC-10)
* [ ] PL/SQL only with constructs taught in BDDAD: `CASE` in the test script (TC-11, BUG-04)
* [x] No business rules in the UI, except the station check justified by D1 (TC-11)
* [x] Feature flag works (TC-07)
* [ ] Data model and data dictionary updated: glossary yes, Assigned Work table no (TC-13, BUG-06)
* [ ] Diagram in SVG matches the code (NFR05, TC-12, BUG-02)
* [ ] No failing tests in `main`: one failure in another story (TC-09, BUG-03)

### Final QA Recommendation

> USLP15 works as specified: the seven acceptance criteria pass on Oracle XE and in the back-office, and the 19 Java tests and 8 anonymous blocks of the story pass. I approve it with remarks. Before the story is closed, the author should generate `sequence-diagram.svg` (BUG-02) and add USLP15 to the Assigned Work table (BUG-06); BUG-04 and BUG-05 are optional. BUG-01 and BUG-03 belong to other stories and were reported to their authors.

* [x] **QA Sign-off Approved** (with remarks)
* **Signed By:** Carlos Pires
* **Date:** 2026-12-07
