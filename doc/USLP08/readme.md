# [USLP08] Import the initial robot fleet from robots.csv

* **Priority:** P1
* **Story Points:** Size M
* **Issue:** #112 (sub-issues #129 to #135)
* **Module / Component:** Back-office application / `app-two`, `shared-library`, `database/`
* **Status:** Done (QA #135 by Gonçalo Leite: PASS WITH REMARKS, 21/11/2026; see [qa-readme.md](./qa-readme.md))

---

## 👤 User Story Description

**As a** Retailer Administrator  
**I want** to import the initial fleet of robots from the robots file  
**So that** the shopping centre starts with the robots it can use for deliveries

The robots file (`data/robots.csv`) was given in Sprint 1 and was only read in memory by the ESINF stories. This story imports it into the shared Oracle XE database from the back-office (option 7). Only the robots that carry at most 30 kg and 80 litres are kept, the station is ignored and each robot gets a name made from its id. At the end, the Retailer Administrator sees the errors of the file and the imported robots, split into regular and refrigerated.

**Source:** Project statement V2f, §7.1.2, USLP08.

---

## 💬 Customer Specifications & Clarifications

* No clarifications registered yet. Add here each answer from the teachers, with its date.

### Assumptions (to be confirmed in the forum)

| ID | Assumption | Reason |
| :--- | :--- | :--- |
| A1 | The name is "**ShopRobot** n". The statement writes "ShotRobot " in the rule, but its example gives "ShopRobot 2". | "ShopRobot" is the name of the system and of the example. |
| A2 | The limits are inclusive: a robot of 30 kg and 80 litres is imported. | "support up to a maximum of 30 kg and 80 liters". |
| A3 | Importing the file again does not duplicate robots: an existing robot is updated (name set, station removed), except its cooling, weight and volume when it already has deliveries (A6). | The base data (`03-base-data.sql`) already has the 30 robots of the file. |
| A4 | The imported fleet is the robots with a name. | Only this story gives a name to the robots. |
| A5 | A line with a missing or invalid value is reported and skipped; the other lines are still imported. | AC4, and the same rule as USEI01 (A-13 of the requirements). |
| A6 | A robot that already has deliveries keeps its cooling, weight and volume when the file is imported again; its battery, state and name are still updated. | Client, forum 25/11: the attributes of an existing record are updated, but a record already in use must not become inconsistent (a robot with cooling that already delivers keeps it). |

---

## ✅ Acceptance Criteria

* [x] **AC1 - Only robots within the limits:** Given I am a Retailer Administrator and the robots file has robots of several sizes, when I import it, then only the robots that carry at most 30 kg and 80 litres are imported.
* [x] **AC2 - Station ignored:** Given the robots in the file are linked to a station, when I import them, then the robots are imported without a station.
* [x] **AC3 - Robot name:** Given a robot with the id "R0002" in the file, when it is imported, then its name is "ShopRobot 2".
* [x] **AC4 - Import errors:** Given a file with missing or invalid values, when I import it, then each error is clearly shown.
* [x] **AC5 - List of imported robots:** Given the import is completed, then I see the list and the details of the imported robots, split into regular and refrigerated.

---

## 🚦 Definition of Ready (DoR)

* [x] User story, acceptance criteria and DoD written in the issue (#112).
* [x] Work split into sub-issues with estimates (#129 to #135).
* [x] Input file available (`data/robots.csv`).
* [x] **Upstream done:** Oracle XE shared by all applications (NFR06) and the `PlsqlDao` helper (NFR08).
* [x] Assumptions A1 to A6 confirmed in the forum (can start without; update this readme if they change).

---

## 🔒 Non-Functional Requirements

* **NFR06:** local Oracle XE, the same database for every application.
* **NFR07:** the data model is updated (new column `ROBOT.name`).
* **NFR08:** all database work goes through PL/SQL functions, called by a DAO that extends `PlsqlDao`.
* **NFR09:** only functions (no stored procedures), no Oracle collections or records.
* **NFR10:** every function is tested with anonymous blocks.
* **NFR11:** the Java unit tests of the DAO use Mockito instead of the database.
* **NFR04 / NFR05:** reading, saving and showing are separate classes; Javadoc; diagrams in SVG.

---

## 🔗 Found Out Dependencies

### Upstream (required before starting)
* **NFR06** Oracle XE (`database/02-schema.sql`, `03-base-data.sql`, `04-functions.sql`).
* **NFR08** `PlsqlDao` (`callForInt`, `callForList`) and its conventions (`doc/NFR08/readme.md`).

### Downstream (impacted by this story)
* **USLP12** The estimate of the robots needed for a cart uses the robots of this fleet (up to 30 kg and 80 litres).

---

## 📥 Input & Output Data

### Input: `data/robots.csv`

| Column (index) | Used for |
| :--- | :--- |
| `robot_id` (0) | Id (`R` followed by digits) and the name (AC3) |
| `max_weight_kg` (1) | Maximum weight; must be positive and at most 30 to be imported (AC1) |
| `max_volume_l` (2) | Maximum volume; must be positive and at most 80 to be imported (AC1) |
| `has_cooling` (3) | `true` or `false`: refrigerated or regular robot (AC5) |
| `battery_pct` (4) | Battery level, a whole number from 0 to 100 |
| `status` (5) | `READY`, `BUSY`, `CHARGING` or `MAINTENANCE` |
| `station_id` (6) | **Ignored** (AC2) |

The provided file has 30 robots: **7** are within the limits (all of 25 kg and 80 litres) and **23** are ignored.

### Mapping to the database

| Value | Column of `ROBOT` |
| :--- | :--- |
| `robot_id` | `robot_id` |
| "ShopRobot " + number of the id | `name` (**new column**) |
| `max_weight_kg`, `max_volume_l` | `max_weight`, `max_volume` |
| `has_cooling` | `refrigerated` (1 or 0) |
| `battery_pct`, `status` | `battery_level`, `robot_state` |
| — | `station_id` = `NULL` |

### Output (back-office console)

With the provided file:

```
Robots file [data/robots.csv]:

Imported 7 robot(s); 23 ignored (more than 30 kg or 80 l).

Regular robots (5):
  - ShopRobot 2 (R0002) | max 25.0 kg, 80.0 l | battery 72% | READY
  - ShopRobot 13 (R0013) | max 25.0 kg, 80.0 l | battery 78% | READY
  - ShopRobot 14 (R0014) | max 25.0 kg, 80.0 l | battery 45% | MAINTENANCE
  - ShopRobot 19 (R0019) | max 25.0 kg, 80.0 l | battery 91% | CHARGING
  - ShopRobot 29 (R0029) | max 25.0 kg, 80.0 l | battery 82% | CHARGING

Refrigerated robots (2):
  - ShopRobot 7 (R0007) | max 25.0 kg, 80.0 l | battery 47% | CHARGING
  - ShopRobot 10 (R0010) | max 25.0 kg, 80.0 l | battery 44% | BUSY
```

When there are problems, they are listed at the end, one per line: `N problem(s) found:` followed by `! Line N: <reason>` (file) or `! <robot id>: <reason>` (database). The decimal separator follows the language of the system (`25,0` in Portuguese).

---

## 🧱 Design

| Class | Module / package | Role |
| :--- | :--- | :--- |
| `FleetRobot` | `shared-library`, `com.example.domain` | Record with the data of a robot of the fleet; `nameFor(id)` builds the name (AC3) |
| `RobotDao` | `shared-library`, `com.example.dao` | Interface: `save(robot)` and `findFleet()` |
| `JdbcRobotDao` | `shared-library`, `com.example.dao` | Extends `PlsqlDao`; calls `fn_import_robot` and `fn_get_fleet_robots` |
| `RobotCsvReader` | `app-two`, `com.example.apptwo.importer` | Reads and validates the file, applies the limits, ignores the station and builds the name. Does not use the database |
| `RobotImportResult` | `app-two`, `com.example.apptwo.importer` | Robots to save, number of ignored robots and errors |
| `RobotImportUI` | `app-two`, `com.example.apptwo.ui` | Option 7: asks for the file, saves the robots, shows the fleet and the problems |
| `BackOfficeConsoleUI` | `app-two`, `com.example.apptwo.ui` | Menu: option 7 and its feature flag |

### Database changes (NFR07)

In `database/02-schema.sql`, table `ROBOT`: new column `name VARCHAR2(50)`, optional (the robots of the base data have no name).

### PL/SQL functions (contract)

| Function | Parameters | Returns | Errors |
| :--- | :--- | :--- | :--- |
| `fn_import_robot` | `p_robot_id VARCHAR2`, `p_name VARCHAR2`, `p_max_weight NUMBER`, `p_max_volume NUMBER`, `p_refrigerated NUMBER` (0/1), `p_battery_level NUMBER`, `p_robot_state VARCHAR2` | `NUMBER`: 1 if the robot was created, 0 if it existed and was updated; `station_id` is always `NULL`. No commit. | `-20002` missing value, `-20004` over 30 kg or 80 l, `-20007` the robot has deliveries and the call changes its cooling, weight or volume |
| `fn_get_fleet_robots` | — | `SYS_REFCURSOR`: `robot_id`, `name`, `max_weight`, `max_volume`, `refrigerated`, `battery_level`, `robot_state`; robots with a name, regular first, then by id | — |

Both are also in the contract table of `doc/NFR08/readme.md`.

### Feature flag

`feature.importRobots`, enabled by default. Run with `-Dfeature.importRobots=false` to hide option 7.

### Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| D1 | The 30 kg / 80 l filter is done in Java and checked again in `fn_import_robot` (`-20004`). | AC1 says those robots are not considered; the database never accepts a robot over the limits, whatever the caller. |
| D2 | Importing twice updates the robot instead of creating it again (the function returns 0). | A3. |
| D3 | The fleet is the robots with a name (`fn_get_fleet_robots`). | A4. |
| D4 | An invalid line does not stop the import; a robot that fails to be saved does not stop the others. All problems are shown at the end. | AC4. |
| D5 | A new record, `FleetRobot`, instead of the `Robot` class of Sprint 1. | The ESINF `Robot` has a station and no name; the Sprint 1 code is not changed. |
| D6 | Option **7** of the back-office, behind a feature flag. | Option 6 is USLP09; feature flags are required (§3.2). |
| D7 | `JdbcRobotDao` is created only when option 7 is chosen. | `DatabaseConfig.getDataSource()` fails without the `DB_` variables, so the other options and their tests do not need the database. |
| D8 | The fleet is read from the database after the import (`findFleet`), not from the list read from the file. | Shows that the robots were really saved (AC5). |
| D9 | A robot that already has sub-orders keeps its cooling, weight and volume: `fn_import_robot` raises `-20007` if the file changes them. Battery, state and name are still updated. | A6. The error is shown with the robot id like any other database error (D4); the other robots are saved. |

---

## ⚠️ Edge Cases

* **File missing or unreadable:** "Error: could not read the file ..." and back to the menu.
* **Line with fewer or more than 7 fields:** "Line N: expected 7 fields, found M." and the next line is read.
* **Invalid id, weight, volume, cooling, battery or status:** "Line N: <reason>" and the next line is read.
* **Robot of exactly 30 kg and 80 litres:** imported (A2).
* **Station that does not exist, or no station:** the robot is imported without a station (AC2).
* **Same file imported twice:** the same 7 robots, updated, not duplicated (D2).
* **Robot with deliveries and a different cooling, weight or volume in the file:** that robot is not changed and appears in the problems with `-20007` (D9); the other robots are saved.
* **Database error for one robot:** "<id>: <message>" in the problems; the other robots are saved (D4).

---

## ⚠️ Known Limitations

* **Replaced by [USLP15](../USLP15/readme.md) (Sprint 3):** the station is no longer ignored. Option 7 now imports each robot in its registered station, refuses a robot whose station is not registered or is full, and lists the robots by type and by station. AC2 ("Station ignored") and the edge case "Station that does not exist, or no station" above describe only the Sprint 2 behaviour.
* The robots imported by this story have no station (`ROBOT.station_id` is `NULL`); importing the file again with USLP15 sets it.
* `fn_import_robot` now has 8 parameters (the station). The 7-parameter contract above is the Sprint 2 one.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| VAL-01 | Option 7, Enter | "Imported 7 robot(s); 23 ignored", 5 regular and 2 refrigerated robots, as in the output above |
| VAL-02 | Option 7, Enter (again) | The same result: robots updated, not duplicated |
| VAL-03 | Option 7, `nope.csv` | "Error: could not read the file nope.csv." |
| VAL-04 | Run with `-Dfeature.importRobots=false`, option 7 | "This feature is not available yet." |

### Automated tests

| Class / script | Tests | What is verified |
| :--- | :---: | :--- |
| `RobotCsvReaderTest` | 4 | AC1 limits (inclusive), AC2 station ignored, AC3 name without leading zeros, AC4 one error per invalid line with its number while the valid lines are kept |
| `RobotImportUITest` | 3 | AC5 summary and the two groups (regular first), AC4 errors of the file and of the database, file not found. The database is a list in memory |
| `JdbcRobotDaoTest` | 3 | Exact call and order of the parameters of `fn_import_robot`, mapping of the rows of `fn_get_fleet_robots`, SQL error becomes `DaoException` (Mockito) |
| `BackOfficeConsoleUITest` | 1 new | Option 7 in the menu and hidden by the feature flag |
| `database/tests/test-fn_import_robot.sql` | 5 | New robot inserted without a station; existing robot updated (name set, station removed); `-20004` over the limits; fleet with the regular robots first; robot with deliveries keeps its cooling (`-20007`) and its battery is still updated |

The acceptance tests were written first (#129) and kept with `@Disabled` until the code was done (#130, #133).

### How to run

Database (SQL*Plus, connected as `SHOPROBOT`, in the repository folder):

```
@database/02-schema.sql
@database/03-base-data.sql
@database/04-functions.sql
SET SERVEROUTPUT ON
@database/tests/test-fn_import_robot.sql
```

Expected: 4 `PASS` and no `FAIL`.

Java (from the `JavaApp` folder):

```
mvn clean verify
mvn -pl app-two -am compile exec:java "-Dexec.mainClass=com.example.apptwo.Main"
```

The application needs the `DB_URL`, `DB_USER` and `DB_PASSWORD` variables (see `doc/NFR06/setup-guide.md`) and must run from the `JavaApp` folder, so that `data/robots.csv` is found.

---

## 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USLP08](./qa-readme.md) (#135).

---

## 🧩 Related Modules & Classes

* `app-two`: `RobotCsvReader`, `RobotImportResult`, `RobotImportUI`, `BackOfficeConsoleUI`
* `shared-library`: `FleetRobot`, `RobotDao`, `JdbcRobotDao`, `PlsqlDao`
* `database/`: `02-schema.sql` (`ROBOT.name`), `functions/fn_import_robot.sql`, `functions/fn_get_fleet_robots.sql`, `tests/test-fn_import_robot.sql`, `04-functions.sql`
* `data/robots.csv`

---

## 🔄 Sequence Diagram

![Sequence diagram](sequence-diagram.svg)

(Source: `sequence-diagram.puml`)

---

## 🤖 Generative AI Use

* **Tool:** Claude (Anthropic).
* **Purpose:** support for the code, the tests and this documentation of USLP08. The author ran the tests (`mvn clean verify` and the anonymous blocks on Oracle XE), reviewed the code and corrected it.

---

### 🏁 Definition of Done (DoD)

* [x] **Acceptance Criteria verified** by someone other than the author, and the result registered in `qa-readme.md` (#135).
* [x] **Javadoc and unit tests (TDD)** written and passing (`mvn clean verify`).
* [x] **Unfinished code behind a feature flag**, no failing tests in `main`.
* [x] **Available from the back-office menu** (option 7).
* [x] **Runs on the local Oracle XE** with no errors; every PL/SQL function tested with an anonymous block (NFR10).
* [x] **Java access through DAO and PL/SQL API only**: no stored procedures, no Oracle collections or records (NFR08, NFR09).
* [x] **Java unit tests isolate the database with Mockito** (NFR11).
* [x] **Data model updated** (`ROBOT.name`, NFR07).
* [x] **`readme.md` and `qa-readme.md`** complete, with diagrams (`.puml` + SVG).
* [x] **Assigned Work** table in `doc/readme.md` updated (DEV and QA).
* [x] **Images and figures in SVG** (NFR05).
* [x] **Generative AI use declared** (§3.6).
* [x] **Status updated** to *Done* and the issue closed.
