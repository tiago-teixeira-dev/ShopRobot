# 🧪 QA & Test Documentation: [USLP14] Register a new robot station of the mall

* **User Story Reference:** [USLP14: Register a new robot station of the mall](./readme.md) (issue #308, sub-issues #309 to #314; QA #315)
* **Author (DEV):** Gonçalo Leite
* **QA Lead / Owner:** Tiago Teixeira
* **Target Environment:** JDK 21; Oracle XE 21c in Docker (`oracle-xe`, user `SHOPROBOT`, `XEPDB1`) with the base data (stations S001 to S006, 30 robots) and the map of USLP07 imported; the `DB_` variables set (NFR06).
* **Build / Release Version:** Sprint 3, `main` at `4c5ac01`, tested on 2026-12-08
* **QA Status:** 🟢 **Passed** (TC-20 with a remark)

---

## 🎯 QA Strategy & Scope

### In-Scope
* ID and name are required (AC1).
* ID with the pattern of `stations.csv`, "S" and three digits; the next free ID is suggested (AC2, D5).
* An ID that exists updates the station (forum 24/11, D4).
* The name is unique, whatever the case (forum 27/11, D6).
* Location chosen as in USLP13: level first, then a place of that level, without elevators, toilets and the food court (AC3, D12).
* Capacity: only an even number from 6 to 12 (AC4, D8).
* The station is saved with the level and the place, so robots can be placed in it (AC5, D1).
* Warning, not an error, for another station near the same place (D7).
* The database refuses a capacity below the robots of the station, or fewer spots than robots in the mall (`-20010`, D9).
* Back-office option 16 and its feature flag `feature.registerStation` (D13).
* The PL/SQL functions and their anonymous-block tests (NFR08, NFR09, NFR10); the new column `ROBOT_STATION.area_id` (NFR07).
* Mockito in the DAO tests (NFR11).

### Out-of-Scope
* The level and place choice itself (USLP13, verified in its own QA).
* The import of the places (USLP07, already verified).
* Placing robots in the station during the fleet import (USLP15, not done yet).
* The point of the station versus the point of the place: open question in the forum (d=8318, A1 of the readme).

---

## 🛠️ Test Environment & Setup

* **Database**, from the repository folder:
  ```bash
  docker start oracle-xe
  docker cp database/. oracle-xe:/tmp/database/
  docker exec -it -w /tmp oracle-xe sqlplus SHOPROBOT@XEPDB1
  ```
  On a database created before USLP14, change the table first:
  ```sql
  ALTER TABLE ROBOT_STATION MODIFY (pos_x NULL, pos_y NULL);
  ALTER TABLE ROBOT_STATION ADD (area_id NUMBER(10));
  ALTER TABLE ROBOT_STATION ADD CONSTRAINT FK_ROBOT_STATION_AREA
      FOREIGN KEY (area_id) REFERENCES AREA (area_id);
  ```
  Then compile the functions and run the tests:
  ```sql
  @database/04-functions.sql
  @database/tests/test-fn_save_robot_station.sql
  ```
* **Build and unit tests**, from the `JavaApp` folder, with JDK 21:
  ```bash
  mvn -B clean verify
  ```
* **Only the USLP14 tests:**
  ```bash
  mvn -B -pl shared-library test -Dtest='RobotStationServiceTest,JdbcRobotStationDaoTest'
  mvn -q -pl shared-library install -DskipTests
  mvn -B -pl app-two test -Dtest='RobotStationUITest,BackOfficeConsoleUITest'
  ```
* **Run the back-office**, from the `JavaApp` folder:
  ```bash
  mvn -q clean install -DskipTests
  mvn -q -pl app-two exec:java
  ```
  Option **16 - Register a robot station**. The order of the questions is: ID (Enter accepts the suggested one), name, level, place number, capacity. A wrong answer stops the flow with its message and `Station not registered.`; choose 16 again.
* **Feature flag off:** `mvn -q -pl app-two exec:java -Dfeature.registerStation=false`.
* **Check the saved station** in sqlplus:
  ```sql
  SELECT station_id, name, max_capacity, level_id, area_id, pos_x, pos_y FROM ROBOT_STATION ORDER BY station_id;
  SELECT station_id, COUNT(*) FROM ROBOT GROUP BY station_id ORDER BY station_id;
  ```
* **Clean up after the tests** (removes the stations created in the QA):
  ```sql
  DELETE FROM ROBOT_STATION WHERE station_id NOT IN ('S001','S002','S003','S004','S005','S006');
  COMMIT;
  ```

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** | List of stations | Functional | Base data | 1. Option 16 | `Robot stations:` with S001 to S006, each `… \| n spots \| location not set` | 🟢 | 2026-12-08 | |
| **TC-02** (AC2, D5) | Next ID suggested | Functional | TC-01 | 1. Look at the ID question | `Station ID [S00n]: ` with the highest ID + 1 | 🟢 | 2026-12-08 | |
| **TC-03** (AC1, AC3, AC4, AC5) | Register a new station | Functional | TC-02 | 1. Enter 2. `Entrada Oeste` 3. Level `0` 4. A place number 5. `8` | `Station S00n registered: S00n Entrada Oeste \| 8 spots \| level 0, near <place> (<lon>, <lat>)` | 🟢 | 2026-12-08 | |
| **TC-04** (AC5, D1) | Station saved in the database | Functional | TC-03 | 1. Queries of the setup 2. Option 16 again | Row with `max_capacity` 8, `area_id` of the place, `level_id` of level 0, `pos_x` and `pos_y` null; the station is in the list | 🟢 | 2026-12-08 | |
| **TC-05** (AC1) | ID and name required | Functional | — | 1. Option 16, ID `S099`, empty name | `The name is required.` and `Station not registered.` | 🟢 | 2026-12-08 | |
| **TC-06** (AC2) | ID out of the pattern | Functional | — | 1. ID `7` 2. ID `ST07` 3. ID `S0007` | `The ID must be S followed by three digits, for example S007.` each time; nothing saved | 🟢 | 2026-12-08 | |
| **TC-07** (D4) | Existing ID updates the station | Functional | Base data | 1. ID `S001` 2. `Entrada Norte` 3. Level `0` 4. A place 5. `10` | `Station S001 exists (…): its data will be updated.`, then `Station S001 updated: …`; S001 no longer shows `location not set` | 🟢 | 2026-12-08 | |
| **TC-08** (D6) | Name already used | Functional | Base data | 1. New ID 2. Name `cinema` | `The name Cinema is already used by station S005.`; nothing saved | 🟢 | 2026-12-08 | |
| **TC-09** (AC3) | Level first, then places | Functional | — | 1. New ID and name 2. Look at the screen | `Levels: …` and `Level:` before the numbered list of places | 🟢 | 2026-12-08 | |
| **TC-10** (AC3, D12) | Places without elevators, toilets and food court | Functional | TC-09 | 1. Level `0` 2. Look for `elevator`, `toilets`, `food_court` in the list | None in the list; the same places as USLP13 option 5 for level 0 | 🟢 | 2026-12-08 | |
| **TC-11** | Wrong level or place | Functional | TC-09 | 1. Level `7` (or `abc`) 2. Option 16 again, level `0`, place `999` | `Invalid level.`; `Invalid choice.`; nothing saved | 🟢 | 2026-12-08 | |
| **TC-12** (AC4) | Capacity refused | Functional | TC-09 | 1. Capacity `7` 2. `14` 3. `4` 4. `abc` | `The capacity must be an even number from 6 to 12.` each time; nothing saved | 🟢 | 2026-12-08 | |
| **TC-13** (AC4) | Capacity accepted | Functional | TC-09 | 1. Capacities `6`, `10`, `12` (one station each) | Each station registered | 🟢 | 2026-12-08 | |
| **TC-14** (D7) | Two stations near the same place | Functional | TC-03 | 1. New station on the same place as TC-03 | `Warning: Station S00n Entrada Oeste is already near <place>.` and the station is registered | 🟢 | 2026-12-08 | |
| **TC-15** (D9) | Capacity below the robots of the station | Functional | Base data (S005 has 7 robots) | 1. ID `S005` 2. `Cinema` 3. Level `0`, a place 4. `6` | `Error: The station S005 has 7 robots, more than 6 spots.` and `Station not registered.`; S005 unchanged | 🟢 | 2026-12-08 | |
| **TC-16** (D13) | Feature flag off | Functional | — | 1. Run with `-Dfeature.registerStation=false` 2. Option 16 | `This feature is not available yet.` | 🟢 | 2026-12-08 | |
| **TC-17** (NFR10) | Rules in the database | SQL | — | 1. Run `test-fn_save_robot_station.sql` | 10 `PASS` (new, update, `-20004` ID and capacity, `-20003` place, `-20009` name, `-20010` twice, `-20002`, list) | 🟢 | 2026-12-08 | |
| **TC-18** | Unit tests | Automated | — | 1. `mvn -B clean verify` | BUILD SUCCESS; 30 USLP14 tests pass (14 + 5 + 8 + 3) | 🟢 | 2026-12-08 | |
| **TC-19** (NFR08, NFR09, NFR11) | Data access | Code Review | — | 1. Read `JdbcRobotStationDao`, `RobotStationService` and the two functions | Java only calls the functions through `PlsqlDao`; no procedures, collections or records; **no `COMMIT` in the functions**; Mockito in `JdbcRobotStationDaoTest` | 🟢 | 2026-12-08 | |
| **TC-20** | PL/SQL taught in BDDAD | Code Review | — | 1. Read the two functions and their tests | Only constructs of the classes (`SYS_REFCURSOR`, `RAISE_APPLICATION_ERROR`, `LEFT JOIN`, `COUNT`, `SUM`, `NVL`, `LENGTH`, `SUBSTR`, `TRANSLATE`, `MOD`, `SQLERRM LIKE`); no `REGEXP_LIKE`, no `CASE` in the tests | 🟡 | 2026-12-08 | |
| **TC-21** | No rules in the UI | Code Review | — | 1. Read `RobotStationUI` | Only reads, calls `RobotStationService` and prints | 🟢 | 2026-12-08 | |
| **TC-22** (NFR07) | Data model | Code Review | — | 1. Read `02-schema.sql`, `doc/USBD04/ddl.sql` and readme, `doc/NFR08/readme.md`, the glossary | `ROBOT_STATION.area_id`, `FK_ROBOT_STATION_AREA`, `pos_x` and `pos_y` nullable, codes `-20009` and `-20010`, glossary entry Robot Station | 🟢 | 2026-12-08 | |
| **TC-23** (NFR05) | Readme and diagram | Code Review | — | 1. Compare `sequence-diagram.svg` and the readme with the code | They match the code | 🟢 | 2026-12-08 | |

### Execution Log

* TC-01 to TC-16: run in the back-office (option 16) with the base data; every output matched the expected result. The stations created in the QA were removed at the end (clean-up of the setup).
* TC-07 changed S001 (name `Entrada Norte`, capacity 10, a place of level 0); it is not removed by the clean-up.
* TC-17: `test-fn_save_robot_station.sql` gave 10 `PASS`.
* TC-18: `mvn -B clean verify` BUILD SUCCESS; the USLP14 tests pass.
* TC-19: `JdbcRobotStationDao` extends `PlsqlDao` and only calls `fn_get_robot_stations` (`callForList`) and `fn_save_robot_station` (`callForInt`); the functions have no `COMMIT`; `JdbcRobotStationDaoTest` mocks `DataSource`, `Connection` and `CallableStatement` with Mockito.
* TC-20: `fn_save_robot_station` uses `SUBSTR` and `TRANSLATE` to check the ID (S and three digits). Both are in the expected list of this test, but `SUBSTR` may not have been taught in BDDAD; to confirm with the BDDAD teacher. No `REGEXP_LIKE`, `SQLCODE` or `CASE` in the tests.
* TC-21: `RobotStationUI` only reads, calls `RobotStationService` (`checkId`, `checkName`, `checkCapacity`, `register`, ...) and prints.
* TC-22: `ROBOT_STATION.area_id` and `FK_ROBOT_STATION_AREA` in `02-schema.sql` and `doc/USBD04/ddl.sql`; `pos_x` and `pos_y` nullable; `-20009` and `-20010` in `doc/NFR08/readme.md`; glossary entry Robot Station.
* TC-23: the participants and calls of `sequence-diagram.puml` (`stations`, `suggestId`, `checkId`, `checkName`, `levels`, `placesOf`, `register`, `fn_get_robot_stations`, `fn_save_robot_station`) match the code.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| | | | | | | |

**Known limitations (from the readme):**
* AC2 says an ID already used is refused; the client answered (forum 24/11) that it updates the station, which is what was done (D4).
* The station takes the point of the place until the forum answers d=8318 (A1).
* The stations of `stations.csv` show `location not set` until they are updated.
* One wrong answer stops the flow; option 16 has to be chosen again (D14).
* The ER diagram (SVG) of USBD04 does not show `ROBOT_STATION.area_id` yet.

---

## 🤖 Unit Tests

* **Related App:** JavaApp (`shared-library`, `app-two`), `database/`
* **Related Code:** `RobotStation`, `StationRegistration`, `RobotStationService`, `RobotStationDao`, `JdbcRobotStationDao`, `RobotStationUI`, `BackOfficeConsoleUI` (option 16); `fn_get_robot_stations`, `fn_save_robot_station`
* **Automated Tests:** `RobotStationServiceTest` (14), `JdbcRobotStationDaoTest` (5), `RobotStationUITest` (8), `BackOfficeConsoleUITest` (3 of USLP14); anonymous blocks: 10
* **Execution:** `mvn -B clean verify` (JDK 21); `test-fn_save_robot_station.sql` in sqlplus
* **Author result:** all the tests above passing (2026-12-03; full build 892 tests, 0 failures)
* **QA result:** anonymous blocks 10 `PASS` (TC-17); `mvn -B clean verify` BUILD SUCCESS (TC-18)

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 23 of 23
* **Passed:** 22 (+ 1 with a remark, TC-20)
* **Failed:** 0
* **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - ID and name | 🟢 PASS | TC-03, TC-05 | |
| AC2 - ID pattern | 🟢 PASS | TC-02, TC-06, TC-07 | An existing ID updates the station (D4, forum 24/11) |
| AC3 - Location chosen by level and place | 🟢 PASS | TC-09, TC-10, TC-11 | |
| AC4 - Capacity | 🟢 PASS | TC-12, TC-13 | |
| AC5 - Station available for robots | 🟢 PASS | TC-03, TC-04, TC-15 | |

### Code Review

* [x] Javadoc on classes and public methods
* [x] Java access through DAO and PL/SQL API only; no procedures, collections or records; no `COMMIT` in the functions (TC-19)
* [x] PL/SQL only with constructs taught in BDDAD (TC-20): remark on `SUBSTR`, see the log
* [x] No business rules in the UI (TC-21)
* [x] Feature flag works (TC-16)
* [x] Data model and data dictionary updated (TC-22)
* [x] Diagram in SVG matches the code (NFR05, TC-23)
* [x] No failing tests in `main` (TC-18)

### Final QA Recommendation

> All five acceptance criteria pass and the code review found no problem. Approved, with one remark: the use of `SUBSTR` in `fn_save_robot_station` is to be confirmed with the BDDAD teacher.

* [x] **QA Sign-off Approved** (with the remark above)
* **Signed By:** Tiago Teixeira
* **Date:** 2026-12-08
