# [USLP15] Import the robot fleet with its stations from robots.csv

* **Priority:** P1
* **Story Points:** Size M
* **Issue:** #316 (sub-issues #317 to #323)
* **Module / Component:** Back-office application / `app-two`, `shared-library`, `database/`
* **Status:** Done (QA #323 by Carlos Pires on 2026-12-07: Passed with remarks; BUG-02, the missing SVG, fixed on 2026-12-19; the others are in the report; see [qa-readme.md](./qa-readme.md))

---

## 👤 User Story Description

**As a** Retailer Administrator  
**I want** to import the initial fleet of robots from the robots file, each in its registered station  
**So that** the mall starts with the robots it can use for deliveries, each one parked in a known station

This story replaces the robot import of [USLP08](../USLP08/readme.md) in the same back-office option (7). The rules of USLP08 stay: only robots that carry at most 30 kg and 80 litres are kept, and each robot is named from its id ("R0002" becomes "ShopRobot 2"). What changes is the station: a robot is imported in its station only if the station is registered (USLP14) and has a free spot. Otherwise the robot is not imported and is shown as an error. At the end, the Retailer Administrator sees the errors and the imported robots, split into regular and refrigerated and grouped by station.

**Source:** Project statement V2f, §7.1.2, USLP15.

---

## 💬 Customer Specifications & Clarifications

Forum "LAPR3 - Client Questions", topic *USLP15 - Robots already in the database and full stations* (question of 27/11/2026, answer of Alexandre Bragança, 30/11/2026):

| Question | Answer | What we did |
| :--- | :--- | :--- |
| 1 and 2. A robot already in the database (USLP08) appears with a station that does not exist, or the station exists but is full: what happens? | "You should maintain the system consistent. For this sprint robots should have a station. If the station is full, that robot import should fail." | The robot is not imported and is shown as an error (D2, D3). A robot already in the database is never deleted (D4). |
| Topic *USLP08 - Available robots* (`d=7515`, 03/11/2026): import only the robots with status READY? | "You should import all the data from the csv file with the exception of station" (the station came in USLP15). With the answer of 30/11 above, a robot is only refused if it has no station or its station is full. | Robots in any state (`READY`, `BUSY`, `CHARGING`, `MAINTENANCE`) are imported with their state (D8). The Sprint 3 bugfix #473 that imported only the `READY` robots was undone. |
| 3. List only the robots of this import, or all the robots of each station? | The answer repeats the statement: "The list and details of imported robots must be displayed, divided into regular and refrigerated, and for each station." | Only the robots of this import (D5). |

### Assumptions

| ID | Assumption | Reason |
| :--- | :--- | :--- |
| A1 | The limits are inclusive (30 kg and 80 litres are imported). | "support up to a maximum of 30 kg and 80 liters", same as USLP08. |
| A2 | Only the robots of the station count for its capacity (`ROBOT_STATION.max_capacity`); the robot being imported does not count against itself. | Forum answer: a robot already in a full station can be imported again as an update. |
| A3 | A robot already in the database that fails the new rules stays as it is. | "Maintain the system consistent" does not say to delete it; deleting would break orders that use it. |

---

## ✅ Acceptance Criteria

* [x] **AC1 - Replaces the import of USLP08:** the robots are imported or updated by the new rules and none is duplicated.
* [x] **AC2 - Only robots within the limits:** only the robots that carry at most 30 kg and 80 litres are imported.
* [x] **AC3 - Robot in its station:** a robot whose station is registered is imported in that station.
* [x] **AC4 - Missing station:** a robot whose station is not registered (or is full) is not imported and is shown as an error with its station.
* [x] **AC5 - Robot name:** the id "R0002" gives the name "ShopRobot 2".
* [x] **AC6 - Import errors:** each missing or invalid value is clearly shown.
* [x] **AC7 - Robots by type and by station:** at the end I see the imported robots, split into regular and refrigerated, and for each station.

---

## 🔗 Found Out Dependencies

* **Upstream:** USLP08 (robot import, replaced here), USLP14 (stations registered), NFR06 and NFR08 (Oracle XE and `PlsqlDao`).
* **Downstream:** USLP16 and USLP17 (they use the robots with a station).

---

## 📥 Input & Output Data

### Input: `data/robots.csv`

Same columns as USLP08. The change is `station_id` (column 7): it is now **required** and is kept. An empty `station_id` is an error of the line.

The provided file has 30 robots: **7** are within the limits (R0002, R0007, R0010, R0013, R0014, R0019, R0029) and **23** are ignored. The 7 are imported whatever their state (D8): 2 `READY`, 1 `BUSY`, 3 `CHARGING`, 1 `MAINTENANCE`. Their stations (S001, S003, S005) are in the base data and have free spots.

**Note:** the provided file gives 2 refrigerated robots (R0007 and R0010), so the fleet has both kinds.

### Mapping to the database

Same as USLP08, and now `station_id` of the file goes to `ROBOT.station_id` (before it was always `NULL`).

### Output (back-office console, option 7)

```
Imported 7 robot(s); 23 ignored (more than 30 kg or 80 l).

Regular robots (5):
  Station S001 - Entrada Norte (1):
    - ShopRobot 29 (R0029) | max 25.0 kg, 80.0 l | battery 82% | CHARGING
  Station S003 - Praca Central (1):
    - ShopRobot 13 (R0013) | max 25.0 kg, 80.0 l | battery 78% | READY
  Station S005 - Cinema (3):
    - ShopRobot 2 (R0002) | max 25.0 kg, 80.0 l | battery 72% | READY
    - ShopRobot 14 (R0014) | max 25.0 kg, 80.0 l | battery 45% | MAINTENANCE
    - ShopRobot 19 (R0019) | max 25.0 kg, 80.0 l | battery 91% | CHARGING

Refrigerated robots (2):
  Station S001 - Entrada Norte (1):
    - ShopRobot 10 (R0010) | max 25.0 kg, 80.0 l | battery 44% | BUSY
  Station S005 - Cinema (1):
    - ShopRobot 7 (R0007) | max 25.0 kg, 80.0 l | battery 47% | CHARGING
```

Problems are listed at the end, one per line: `! Line N: <reason>` (file), `! R0xxx: station S999 is not registered.` (station) or `! R0xxx: The station S003 is full.` (database rule).

---

## 🧱 Design

| Class | Module / package | Change in USLP15 |
| :--- | :--- | :--- |
| `FleetRobot` | `shared-library`, `domain` | New field `stationId`; the constructor of USLP08 (7 values) stays and sets it to `null` |
| `RobotCsvReader` | `app-two`, `importer` | Reads `station_id`; empty is an error |
| `RobotImportUI` | `app-two`, `ui` | Receives `RobotStationDao`; refuses a robot with an unregistered station; lists by type and by station |
| `JdbcRobotDao` | `shared-library`, `dao` | Sends the station to `fn_import_robot`, reads `station_id`, and gives the rule message of the database (without `ORA-`) |
| `BackOfficeConsoleUI` | `app-two`, `ui` | Passes `JdbcRobotStationDao` to option 7 |

### Database changes

No schema change: `ROBOT.station_id` already existed (foreign key to `ROBOT_STATION`). Only two functions change (`CREATE OR REPLACE`):

| Function | Parameters | Returns | Errors |
| :--- | :--- | :--- | :--- |
| `fn_import_robot` | the 7 of USLP08 + `p_station_id VARCHAR2` | `NUMBER`: 1 created, 0 updated; saves the station. No commit | `-20002` missing value (station included), `-20004` over 30 kg or 80 l, `-20005` station not registered, `-20006` station full |
| `fn_get_fleet_robots` | — | `SYS_REFCURSOR` as before + `station_id`; ordered by type, station, id | — |

### Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| D1 | The station is checked in Java (against `RobotStationDao.findAll()`) before saving, and again in `fn_import_robot` (`-20005`). | The error shows the station without a call per robot; the database never accepts a robot without a registered station, whoever calls it. |
| D2 | A full station is refused by `fn_import_robot` (`-20006`), counting the other robots of the station. | Forum. The count must be in the database to be right when earlier lines of the same file are already saved. |
| D3 | A robot already in a full station can be imported again (it is an update). | The robot is not counted against itself; otherwise importing the file twice would fail. |
| D4 | A robot that is already in the database is never deleted, even if the file gives a bad station. | A3; it may have sub-orders. |
| D5 | The list shows only the robots of this import, filtered in `RobotImportUI`. | Forum answer 3. `fn_get_fleet_robots` still returns every robot with a name. |
| D6 | `FleetRobot` keeps a constructor without station. | The tests of `app-one` (other stories) build robots with 7 values and are not changed. |
| D8 | The state does not refuse a robot: robots within the limits are imported in any state (`READY`, `BUSY`, `CHARGING`, `MAINTENANCE`), and keep it. Only a missing or full station refuses a robot (D2). | Clarifications of 03/11 and 30/11/2026. Undoes the bugfix #473 (only `READY`), which had no basis in the forum. |
| D7 | No `DROP` script: `fn_import_robot` is a schema function, so the new signature replaces the old one. | Oracle does not overload functions outside packages. |

---

## ⚠️ Edge Cases

* **Robot not READY:** imported with its state, like the others (D8).
* **Empty or missing `station_id`:** "Line N: station_id is required." and the next line is read.
* **Unregistered station:** the robot is not saved; "R0xxx: station S999 is not registered."
* **Full station:** the robot is not saved; the message of the database is shown.
* **Same file twice:** robots updated, none duplicated; the robots of a full station are updated, not refused (D3).
* **Stations of USLP14 and of the base data:** both are in `ROBOT_STATION`, so both are valid.
* **Station that cannot be read:** "Error: could not read the stations from the database." and nothing is imported.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| VAL-01 | Option 7, Enter (base data) | 7 imported, 23 ignored, the list above |
| VAL-02 | Option 7, Enter (again) | Same result, none duplicated |
| VAL-03 | File with a robot in station `S999` | `! R0xxx: station S999 is not registered.`; the others are imported |
| VAL-04 | File with a robot in a station without free spots | `! R0xxx: The station ... is full.` |
| VAL-05 | File with an empty `station_id` | `! Line N: station_id is required.` |

### Automated tests (`DB_URL` empty)

| Class / script | Tests | What is verified |
| :--- | :---: | :--- |
| `RobotCsvReaderTest` | 7 | Limits, robots in every state imported (D8), station kept, empty station is an error, name "ShopRobot 2", invalid lines |
| `RobotImportUITest` | 8 | Robots not READY saved with their state (D8); AC1 to AC7: update without duplicate, station saved, unregistered station, full station (message of the database, simulated), errors, missing file, list by type and station |
| `JdbcRobotDaoTest` | 6 | Call with 8 parameters, rule message of `-20006`, mapping with `station_id` (Mockito) |
| `database/tests/test-fn_import_robot.sql` | 8 | Anonymous blocks, all `PASS` on Oracle XE: new robot, update, `-20004`, `-20002`, `-20005`, update in a full station, `-20006`, fleet order |

The tests were written first (#317). Tests of USLP08 that changed with the rule: `ac2ImportsTheRobotWhateverItsStation` (replaced: the station is now kept and required), the two UI tests `ac5…` and `ac4…` (renamed and extended), the call of `fn_import_robot` in `JdbcRobotDaoTest` (8 parameters) and the first blocks of `test-fn_import_robot.sql`.

**Limit of the Java tests:** the database is a list in memory, so "full station" and "update without duplicate" are proved against the real database only by the SQL blocks.

### How to run

Database (SQL*Plus, as `SHOPROBOT`, in the repository folder):

```
@database/functions/fn_import_robot.sql
@database/functions/fn_get_fleet_robots.sql
SET SERVEROUTPUT ON
@database/tests/test-fn_import_robot.sql
```

Expected: 8 `PASS` and no `FAIL`.

Java (from `JavaApp`, with `DB_URL` empty so no test uses Oracle):

```
mvn -B test -pl app-two -am -Dtest=RobotCsvReaderTest,RobotImportUITest,JdbcRobotDaoTest -Dsurefire.failIfNoSpecifiedTests=false
```

---

## 🧪 QA & Test Documentation

QA #323 done by Carlos Pires on 2026-12-07 (Passed with remarks): see [qa-readme.md](./qa-readme.md).

---

## 🔄 Sequence Diagram

![Sequence diagram](./sequence-diagram.svg)

Source: [sequence-diagram.puml](./sequence-diagram.puml).

---

## 🤖 Generative AI Use

* **Tool:** Claude (Anthropic), in the individual assessment of 04/12/2026.
* **Purpose:** support for the code, the tests and this documentation. The author reviewed each step, ran the tests (Maven and the anonymous blocks on Oracle XE) and decided the options. The conversation is in `management/individual-assessment/1241932-2026-12-04/ai-chat.md`.

---

### 🏁 Definition of Done (DoD)

* [x] Acceptance Criteria verified by someone other than the author (`qa-readme.md`, #323).
* [x] Javadoc and unit tests (TDD) written and passing for this story.
* [x] Runs on the local Oracle XE; the functions are tested with anonymous blocks (NFR10).
* [x] Java access through DAO and PL/SQL functions only (NFR08, NFR09); Mockito in the DAO tests (NFR11).
* [x] Available from the back-office menu (option 7, flag `feature.importRobots`).
* [x] Sequence diagram in SVG.
* [x] Data dictionary and Assigned Work table (`doc/readme.md`) updated.
* [x] Estimate and Spent filled in the issues.
