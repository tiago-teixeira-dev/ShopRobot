# [USLP14] Register a new robot station of the mall

- **Priority:** P0
- **Story Points:** M (7 h: DEV 6 h + QA 1 h)
- **Spent:** 3.7 h = DEV 3.2 h (#309 0.3 h, #310 0.2 h, #311 1.3 h, #312 0.5 h, #313 0.4 h, #314 0.5 h) + QA 0.5 h (#315)
- **Sub-issues:** #309 to #315 (#315 is the QA, by Tiago Teixeira)
- **Module / Component:** Back-office application / `app-two`, `shared-library`, `database/`
- **Status:** Done (QA #315 by Tiago Teixeira on 2026-12-08: Passed, TC-20 with a remark)

---

## 👤 User Story Description

**As a** Retailer Administrator,
**I want to** register a robot station that was installed in the mall, with its ID, name, location and number of robot spots,
**So that** robots can use the new station.

From the back-office (option 16), the Retailer Administrator sees the stations that exist and registers one with an ID and a name. The ID follows the pattern of the stations file (`stations.csv`): "S" and three digits, for example "S007"; the next free ID is suggested. The location is chosen as the customer's delivery spot in USLP13: first the level, then a place of that level. The station keeps that level and the location point of the place. The capacity is the number of robot spots, an even number from 6 to 12. Once saved, the station can be given to robots in the fleet import (USLP15).

**Source:** Project statement, Sprint 3, USLP14; issue #308.

---

## 🚦 Definition of Ready (DoR)

- [x] **Clear User Story:** *As a / I want to / So that* format, persona Retailer Administrator.
- [x] **Acceptance Criteria Defined:** AC1 to AC5, copied from the issue.
- [x] **Dependencies Identified:** USLP13 (level and place choice, done), USLP07 (places with their point, done), NFR08 (`PlsqlDao`, done).
- [x] **Inputs/Outputs Mapped:** see the sections below.
- [x] **Estimation Complete:** Size M, sub-issues #309 to #315 (7 h).
- [x] **Small & Actionable:** fits in Sprint 3; unblocks USLP15.
- [x] **Open questions asked in the forum:** ID, name, update, capacity, point, level and parking rules; all answered (F1 to F8 below).

---

## 💬 Customer Specifications & Clarifications

### Client answers (forum)

| ID | Date | Thread | Answer | Used in |
| :--- | :--- | :--- | :--- | :--- |
| F1 | 24/11 | d=8144 | Typing the ID of a station that exists **updates** it. The ID never changes. The capacity cannot go below the robots that are in the station, and the spots of all the stations cannot go below the number of robots. | D4, D9 |
| F2 | 25/11, 30/11 | d=8146 | The stations of `stations.csv` are not persistent and use another referential (`pos_x`, `pos_y`). They can be updated with this story to get a place of the map. | D2, D3 |
| F3 | 27/11 | d=8222 | The system suggests the next free ID, but the administrator may type another one. The **name is unique**. A station near the same place as another gives a **warning**, but is allowed. | D5, D6, D7 |
| F4 | 02/12 | d=8281 | Two stations at the same location are OK. | D7 |
| F5 | 03/12 | d=8318 | A station near a place gets the **coordinates of the centre of that place**; no own coordinates (the sample `export-stations.csv` is not fully in line with this). | A1 |
| F6 | 03/12 | d=8222 | The name is the **complete string**, for example "Estação Entrada Norte, near FNAC". The system should **suggest** it after the place is chosen (the user types the first part) and the user **confirms or edits** it. | D15 |
| F7 | 26/11, 03/12, 13/12 | d=8177 | The places to be "near" are the same as in USLP13, with the coordinates of the place. **Avoid unnamed places** (03/12). The level chosen first is the level of the spot (13/12). | D12, Known Limitations |
| F8 | 11/12 | d=8497 | Any number of stations per level is allowed, but the system should **alert** if the level already has a station (or stations). A customers' parking level is allowed, but the system should **alert that it is not a usual location and ask for confirmation**. USLP14 is about **registering new** stations. | D4, D16, D17 |

### Assumptions

| ID | Assumption | Reason |
| :--- | :--- | :--- |
| A1 | The point of the station is the point of the chosen place (`AREA.latitude`, `AREA.longitude`); no new coordinates are typed. | The issue says "The station keeps that level and the location point of the place". **Confirmed by F5 (03/12).** |
| A2 | The places offered are the same as in USLP13: no elevators, toilets or food court. | AC3: "as for the delivery spot of a customer". |

---

## ✅ Acceptance Criteria

- [x] **AC1 - ID and name:** Given I am a Retailer Administrator, When I register a station, Then I must give its ID and its name.
- [x] **AC2 - ID pattern:** Given I am a Retailer Administrator, When I enter an ID that does not follow the pattern of the stations file (for example "7" or "ST07") or that is already used, Then the station is refused with a clear message. *An ID that is already used updates that station (F1, D4).*
- [x] **AC3 - Location chosen by level and place:** Given I am a Retailer Administrator, When I set the location of the station, Then I first choose the level and then a place of that level, as for the delivery spot of a customer.
- [x] **AC4 - Capacity:** Given I am a Retailer Administrator, When I enter the capacity of the station, Then only an even number from 6 to 12 is accepted (for example 6, 8, 10 or 12).
- [x] **AC5 - Station available for robots:** Given I am a Retailer Administrator and all the data is valid, When I confirm the registration, Then the station is saved and robots can be placed in it.

Verified by the DEV (see Validation). QA in #315 (Tiago Teixeira).

---

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | New column `ROBOT_STATION.area_id NUMBER(10)`, nullable, with the foreign key `FK_ROBOT_STATION_AREA` to `AREA`. The level (`level_id`) is copied from the area when the station is saved. | The location is a place, which already has its name, level and point (A1). Same idea as USLP13 D1; it is also what USLP17 reads (`doc/USLP17/readme.md`). |
| **D2** | `pos_x` and `pos_y` become **nullable**. A new station leaves them null; the stations of `stations.csv` keep them. | Another referential (F2): they cannot be turned into a place. |
| **D3** | A station without a place (from `stations.csv`) is listed as "location not set". Typing its ID gives it a place (update, F2). | The administrator sees which stations still need a place. |
| **D4** | An ID that exists **updates** the name, capacity and place; the screen says "Station S005 exists (...): its data will be updated." before asking the rest. `fn_save_robot_station` returns 1 for a new station and 0 for an update. | F1. The text of AC2 ("already used ... refused") was written before this answer. F8 (11/12) says USLP14 is about registering new stations: registering is the main flow, the update is kept as extra because of F1 and F2. |
| **D5** | The ID is checked in Java (`checkId`) and again in PL/SQL: `S` and three digits. In PL/SQL: `LENGTH = 4`, `SUBSTR(id, 1, 1) = 'S'` and `TRANSLATE(SUBSTR(id, 2), 'X0123456789', 'X') IS NULL`. The next ID (highest + 1, `S%03d`) is suggested; Enter accepts it. | F3. `REGEXP_LIKE` was not taught in BDDAD, so only `LENGTH`, `SUBSTR` and `TRANSLATE` are used. |
| **D6** | The name is **unique** (case is ignored); the station's own name can be kept on an update. Checked in Java (`checkName`) and in PL/SQL (`-20009`). | F3. |
| **D7** | Another station near the same place gives "Warning: Station S002 Entrada Sul is already near Fnac." and the station is saved. | F3, F4. |
| **D8** | Capacity: an even number from 6 to 12, checked in Java (`checkCapacity`) and in PL/SQL (`-20004`). Text or an empty answer is refused with the same message. | AC4. |
| **D9** | On an update, the capacity cannot go below the robots in the station, and the spots of all the stations cannot go below all the robots: `-20010`, checked only in PL/SQL, because only the database knows the robots. | F1. |
| **D10** | The PL/SQL functions **do not COMMIT**. Each call of `JdbcRobotStationDao` runs in its own connection with auto-commit, so the DAO decides when the change is saved. | NFR09, and the remark of the BDDAD teacher. |
| **D11** | An error raised by the functions (`-20000` to `-20999`) becomes a `DaoException` with **only the text of the rule** (for example "The station S005 has 7 robots, more than 6 spots."), without "ORA-20010:". Other errors keep "Error calling ...". | The administrator sees a clear message (AC2). |
| **D12** | The levels and places come from USLP13: `DeliverySpotDao.findLevels()`, `findPlacesByLevel(level)`, `MallPlaceOption` and `fn_get_places_by_level`. No new DAO for places. | AC3 ("as for the delivery spot of a customer"); no copied code. |
| **D13** | Back-office option **16 - Register a robot station**, behind the feature flag `feature.registerStation` (default `true`, `BackOfficeConsoleUI.REGISTER_STATION_FLAG`). Off, or without a database: "This feature is not available yet." | Trunk-based development, same as USLP13 D10. Options 14 and 15 are USLP17 and USLP18. |
| **D14** | A wrong value stops the registration: the message and "Station not registered."; nothing is saved. The administrator chooses option 16 again. | Short flow, one message per error; the same as the other back-office options. |
| **D15** | The order is ID, level, place, then the name: the administrator types the first part ("Entrada Este") and the system shows the complete name "Entrada Este, near A Caldeira" (`suggestName`, `NEAR = ", near "`); Enter accepts it, or another name is typed. The name has at most **50 characters** (`ROBOT_STATION.name VARCHAR2(50)`). | F6. The place must be known before the name can be suggested. The limit gives a clear message instead of a database error. |
| **D16** | After the level, the other stations of that level are shown: "Warning: level 0 already has 2 stations: S001 Entrada Norte, S002 Entrada Sul." (`stationsOnLevel`). The station being registered is not counted. It is only a warning. The level of a station is its own `ROBOT_STATION.level_id` (`fn_get_robot_stations` joins the level through the station, not through the place), so the stations of `stations.csv` without a place are counted too. | F8. |
| **D17** | A level with a car park (a place `amenity` / `parking`: levels -4 to -1 in the map) is a customers' parking level (`isParkingLevel`). Before the places are listed: "Warning: level -1 is a customers' parking level, which is not a usual location for a robot station." and "Register the station on this level? (y/n): ". Only `y` or `yes` goes on; any other answer gives "Not confirmed on the parking level." and "Station not registered.", nothing is saved. | F8. The places of the level are already read for the list, so no new query is needed. |

---

## 🗄️ PL/SQL API (NFR08)

No `COMMIT` inside the functions; no procedures, collections or records (NFR09). One file per function in `database/functions/`, added to `database/04-functions.sql`; tested with anonymous blocks in `database/tests/test-fn_save_robot_station.sql`, each ending with `ROLLBACK` (NFR10). Only constructs taught in BDDAD.

| Function | Parameters (in this order) | Returns | Errors |
| :--- | :--- | :--- | :--- |
| `fn_get_robot_stations` | – | `SYS_REFCURSOR`: `station_id`, `name`, `max_capacity`, `area_id`, `place_name`, `category`, `type`, `level_number`, `longitude`, `latitude`; ordered by `station_id`; `level_number` is the level of the station (D16); the place columns are null for a station without a place | – |
| `fn_save_robot_station` | station ID, name, capacity, area id | `NUMBER`: 1 created, 0 updated | `-20002` value missing; `-20004` ID not `S` + 3 digits, or capacity not even from 6 to 12; `-20003` place not found, without a point, elevator, toilets or food court; `-20009` name of another station; `-20010` capacity below the robots of the station, or total spots below total robots |
| `fn_get_levels` (USLP04), `fn_get_places_by_level` (USLP13) | | reused (D12) | |

Change to the schema (`database/02-schema.sql`, NFR07):

```sql
-- in CREATE TABLE ROBOT_STATION
pos_x   NUMBER(10,2),          -- now nullable (D2)
pos_y   NUMBER(10,2),          -- now nullable (D2)
area_id NUMBER(10),            -- the place near the station (D1)

-- foreign keys
ALTER TABLE ROBOT_STATION ADD CONSTRAINT FK_ROBOT_STATION_AREA
    FOREIGN KEY (area_id) REFERENCES AREA (area_id);
```

The data model (`doc/USBD04/ddl.sql` and the "Sprint 3 changes" of `doc/USBD04/readme.md`) and the contract of `doc/NFR08/readme.md` (functions and the codes `-20009` and `-20010`) are updated.

---

## 🛠️ Implementation

| Class / file | Module | Responsibility |
| :--- | :--- | :--- |
| `RobotStation` (record) | `shared-library`, `com.example.station` | ID, name, capacity, place (null = no place) and level (null = not known; D16); `describe()`: `S007 Entrada Este \| 8 spots \| level 0, near A Caldeira (lon, lat)` or `location not set`. |
| `StationRegistration` (record) | `shared-library`, `com.example.station` | Result of a registration: the station, created or updated, and the warnings (D7). |
| `RobotStationService` | `shared-library`, `com.example.station` | `stations()`, `suggestId()`, `find(id)`, `checkId` (AC1, AC2), `checkName` (AC1, D6), `checkCapacity` (AC4), `levels()` and `placesOf(level)` (AC3, D12), `suggestName` (D15), `stationsOnLevel` (D16), `isParkingLevel` (D17), `register(...)` (AC5, D7). |
| `RobotStationDao` / `JdbcRobotStationDao` | `shared-library`, `com.example.dao` | `findAll()` and `save(id, name, capacity, areaId)`; the message of the rule (D10, D11). |
| `RobotStationUI` | `app-two`, `com.example.apptwo.ui` | Lists the stations, asks the ID, level, place, name and capacity, shows the warnings of D16 and asks the confirmation of D17, and prints the result. Only reads and prints. |
| `BackOfficeConsoleUI` | `app-two`, `com.example.apptwo.ui` | Option 16 behind `feature.registerStation` (D13). |
| `fn_get_robot_stations.sql`, `fn_save_robot_station.sql` | `database/functions/` | PL/SQL API above. |
| `02-schema.sql` | `database/` | `ROBOT_STATION.area_id`, its foreign key, `pos_x` and `pos_y` nullable (D1, D2). |

### Main code

```java
// RobotStationService.register (AC5, D7)
public StationRegistration register(String id, String name, int capacity, MallPlaceOption place) {
    String stationId = checkId(id);
    String stationName = checkName(stationId, name);
    checkCapacity(capacity);
    if (place == null) {
        throw new IllegalArgumentException("The location is required.");
    }
    List<String> warnings = new ArrayList<>();
    for (RobotStation other : stations.findAll()) {
        if (!other.id().equals(stationId) && other.place() != null
                && other.place().areaId() == place.areaId()) {
            warnings.add("Station " + other.id() + " " + other.name() + " is already near " + place.name() + ".");
        }
    }
    boolean created = stations.save(stationId, stationName, capacity, place.areaId());
    return new StationRegistration(new RobotStation(stationId, stationName, capacity, place), created, warnings);
}

// JdbcRobotStationDao.save (D10, D11)
public boolean save(String id, String name, int capacity, int areaId) {
    try {
        return callForInt("fn_save_robot_station", id, name, capacity, areaId) == 1;
    } catch (DaoException e) {
        if (e.getCause() instanceof SQLException sql
                && sql.getErrorCode() >= FIRST_APPLICATION_ERROR
                && sql.getErrorCode() <= LAST_APPLICATION_ERROR) {
            throw new DaoException(ruleMessage(sql), sql);
        }
        throw e;
    }
}
```

```sql
-- fn_save_robot_station: the robots must fit (D9)
SELECT COUNT(*) INTO v_robots FROM ROBOT WHERE station_id = p_station_id;
IF p_capacity < v_robots THEN
    RAISE_APPLICATION_ERROR(-20010, 'The station ' || p_station_id || ' has ' || v_robots
        || ' robots, more than ' || p_capacity || ' spots.');
END IF;
```

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USLP13:** `DeliverySpotDao.findLevels`, `findPlacesByLevel`, `MallPlaceOption` and `fn_get_places_by_level` (D12).
- **USLP07:** the places with their category, type, level and point (`AREA`).
- **NFR08:** `PlsqlDao`, `callForList`, `callForInt`.

### Downstream Dependencies (Impacted by this story)
- **USLP15:** the fleet import can place robots in the registered stations.
- **USLP17:** reads `ROBOT_STATION.area_id` to know where a robot starts and ends its route.

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| ID | String | Yes (Enter = suggested) | Console | `S007`: `S` and three digits |
| Name | String | Yes | Console | first part `Entrada Este`, then the complete name (Enter = `Entrada Este, near A Caldeira`); unique, case ignored, at most 50 characters (D15) |
| Level | number | Yes | Console | one of the listed levels, for example `0` or `0.5` |
| Place | number shown in the list | Yes | Console | `1` → `A Caldeira (amenity, cafe)` |
| Parking confirmation | `y` / other | Only on a parking level | Console | `y` or `yes` goes on (D17) |
| Capacity | int | Yes | Console | `6`, `8`, `10` or `12` |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| Station | `ROBOT_STATION` row | Oracle XE | `station_id`, `name`, `max_capacity`, `level_id` and `area_id` of the place |
| Messages | String | Console | "Station S007 registered: S007 Entrada Este \| 8 spots \| level 0, near A Caldeira (-8.65584650, 41.18001070)", "Station S005 updated: ...", "Warning: Station S002 Entrada Sul is already near Fnac.", "Warning: level 0 already has 2 stations: ...", "Warning: level -1 is a customers' parking level, ...", "The ID must be S followed by three digits, for example S007.", "The name Cinema is already used by station S005.", "The capacity must be an even number from 6 to 12.", "Invalid level.", "Invalid choice.", "No places on level X.", "Error: The station S005 has 7 robots, more than 6 spots.", "Station not registered.", "This feature is not available yet." |

---

## ⚠️ Edge Cases

- **ID of `stations.csv` (S001 to S006):** shown as "location not set"; typing its ID gives it a place (D3).
- **ID out of the pattern (`7`, `ST07`, `S07`, `S0007`):** refused with the pattern message.
- **Name used by another station, in any case (`cinema`):** refused; the station's own name is allowed on an update.
- **Capacity odd, out of 6 to 12, or text:** refused with the capacity message.
- **Level not in the list, or text:** "Invalid level."; level with no place: "No places on level X.".
- **Place number outside the list, or text:** "Invalid choice.".
- **Capacity below the robots of the station (S005 has 7 robots, capacity 6):** refused by the database, "Error: The station S005 has 7 robots, more than 6 spots."
- **Fewer spots in the mall than robots:** refused by the database (`-20010`).
- **Place removed between the list and the save:** refused by the database (`-20003`).
- **Two stations near the same place:** warning, saved (D7).
- **Level that already has stations:** warning with how many and which, saved (D16); the station being updated is not counted.
- **Customers' parking level (-4 to -1):** warning and (y/n); not confirmed: nothing saved (D17).
- **Name longer than 50 characters:** "The name must have at most 50 characters." (D15).
- **Option 16 with the flag off, or without a database:** "This feature is not available yet."

---

## 🚧 Known Limitations

- **Unnamed places (F7, 03/12):** the client asked to avoid unnamed places. The places come from `fn_get_places_by_level` of USLP13 (Tiago Teixeira), which still lists the car parks of levels -4, -2 and -1 with a name made by the import ("parking underground -1"). They are the places that make D17 work on those levels, so a change must be agreed with USLP13.
- **Stations of `stations.csv`:** their `pos_x` and `pos_y` are kept but not used by the place; the list says "location not set" until they are updated.
- **One error stops the flow (D14):** the administrator starts option 16 again; nothing is saved in between.
- **The fleet import (USLP15) is not done yet:** AC5 is verified by the saved row and the `ROBOT.station_id` foreign key, not by USLP15 itself.
- **ER diagram (SVG) of USBD04** not updated for the new column (the same remark as the Sprint 2 QA of NFR07).

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC1, AC3, AC4, AC5) | Option 16, Enter (S007), `Entrada Este`, level `0`, place `1`, capacity `8` | "Station S007 registered: S007 Entrada Este \| 8 spots \| level 0, near A Caldeira (-8.65584650, 41.18001070)"; S007 shown in the list next time |
| **TC-02** (AC2) | ID `ST07` | "The ID must be S followed by three digits, for example S007." |
| **TC-03** (AC4) | Capacity `7`, then `14` | "The capacity must be an even number from 6 to 12." |
| **TC-04** (D6) | New ID, name `cinema` | "The name Cinema is already used by station S005." |
| **TC-05** (D4, D9) | ID `S005`, capacity `6` | "Station S005 exists (...)", then "Error: The station S005 has 7 robots, more than 6 spots." |
| **TC-06** (D7) | A station near the same place as another | "Warning: ..." and the station is saved |
| **TC-07** (D13) | Run with `-Dfeature.registerStation=false`, option 16 | "This feature is not available yet." |
| **TC-08** (D15) | Level `0`, place `1`, name `Entrada Este`, Enter | "Complete name [Entrada Este, near A Caldeira]: ", saved with that name; another typed name is saved as typed |
| **TC-09** (D16) | Enter (new ID), level `0` | "Warning: level 0 already has N stations: S001 ..., ..." before the places; the station is saved |
| **TC-10** (D17) | New ID, level `-1`, answer `n` | Warning, "Not confirmed on the parking level.", "Station not registered."; nothing saved |
| **TC-11** (D17) | New ID, level `-1`, answer `y`, place, name, capacity `6` | The places of level -1 are listed and the station is saved |

TC-01, TC-04 and TC-05 were run in the back-office on Oracle XE on 2026-12-03, with the results above.

### Automated tests

Run on 2026-12-03, on Gonçalo Leite's computer (JDK 21, Oracle XE 21c in Docker).

| Test class | Tests | Result |
| :--- | :--- | :--- |
| `RobotStationServiceTest` (fake DAOs) | `newStationIsSaved`, `idAndNameAreRequired`, `placeIsRequired`, `idPatternIsChecked`, `existingIdUpdatesTheStation`, `nextIdIsSuggested`, `stationIsFoundById`, `evenCapacityFrom6To12IsAccepted`, `otherCapacityIsRefused`, `nameIsUnique`, `samePlaceGivesAWarning`, `ownPlaceGivesNoWarning`, `databaseRefusalIsGiven`, `levelsAndPlacesComeFromUslp13` | 14 passed |
| `JdbcRobotStationDaoTest` (Mockito) | `findAllMapsEveryStation`, `saveCallsTheFunctionInOrder`, `saveTellsCreatedOrUpdated`, `sqlErrorBecomesDaoException`, `ruleOfTheFunctionKeepsItsMessage` | 5 passed |
| `RobotStationUITest` (fake DAOs, `app-two`) | `registersANewStation`, `refusesAnInvalidId`, `refusesAnInvalidCapacity`, `refusesAUsedName`, `refusesAnInvalidLocation`, `warnsAboutTheSamePlace`, `updatesAnExistingStation`, `showsARefusalOfTheDatabase` | 8 passed |
| `BackOfficeConsoleUITest` | `menuShowsOption16`, `option16HiddenByTheFlag`, `option16NotAvailableWithoutService` | 3 passed |
| `database/tests/test-fn_save_robot_station.sql` | new station near its place (level from the area, no `pos_x`); existing ID updates and keeps its robots; `ST07` `-20004`; capacities 7 and 14 `-20004`; elevator, toilets and missing place `-20003`; name of S001 in other case `-20009`; 6 spots for 7 robots `-20010`; fewer spots than robots in the mall `-20010`; missing name `-20002`; `fn_get_robot_stations` ordered and with the place | 10 `PASS` |

30 Java tests and 10 PL/SQL tests; `mvn -B clean verify`: BUILD SUCCESS (892 tests, 0 failures).

**Forum answers of 03/12 and 11/12 (D15 to D17), run on 2026-12-18:** `RobotStationServiceTest` 21 (new: `completeNameIsSuggested`, `namePrefixIsRequired`, `nameHasAtMost50Characters`, `stationsOnALevelAreListed`, `stationItselfIsNotCountedOnItsLevel`, `stationWithoutLevelIsNotCounted`, `levelWithACarParkIsAParkingLevel`), `JdbcRobotStationDaoTest` 5 (the level of each station), `RobotStationUITest` 15 (new: `anotherCompleteNameCanBeTyped`, `refusesAnEmptyName`, `warnsAboutTheStationsOfTheLevel`, `levelWarningLeavesOutTheStationItself`, `parkingLevelIsConfirmed`, `parkingLevelNotConfirmed`, `otherLevelAsksNoConfirmation`), all passed. `test-fn_save_robot_station.sql`: 11 `PASS` (new: a station without a place keeps its level). `mvn -B clean verify`: BUILD SUCCESS (shared-library 892, app-one 69, app-two 183 with 1 skipped, app-three 56; 0 failures).

### How to run

From the `JavaApp` folder:

```
mvn -B clean verify
mvn -q -pl shared-library install -DskipTests
mvn -q -pl app-two exec:java
```

PL/SQL, from the repository folder:

```
docker cp database/. oracle-xe:/tmp/database/
docker exec -it -w /tmp oracle-xe sqlplus SHOPROBOT@XEPDB1
```

Then, in sqlplus:

```
@database/04-functions.sql
@database/tests/test-fn_save_robot_station.sql
```

On a database created before this story, change the table first:

```sql
ALTER TABLE ROBOT_STATION MODIFY (pos_x NULL, pos_y NULL);
ALTER TABLE ROBOT_STATION ADD (area_id NUMBER(10));
ALTER TABLE ROBOT_STATION ADD CONSTRAINT FK_ROBOT_STATION_AREA
    FOREIGN KEY (area_id) REFERENCES AREA (area_id);
```

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USLP14 Register a robot station](./qa-readme.md) (#315, Tiago Teixeira).

---

## 🧩 Related Modules & Classes

- **Domain (`shared-library`):** `RobotStation`, `StationRegistration`, `RobotStationService`; reused `MallPlaceOption` (USLP13)
- **DAO (`shared-library`):** `RobotStationDao`, `JdbcRobotStationDao`; reused `DeliverySpotDao`, `JdbcDeliverySpotDao` (USLP13)
- **UI (`app-two`):** `RobotStationUI` (new), `BackOfficeConsoleUI` (option 16, `REGISTER_STATION_FLAG`)
- **Database:** `ROBOT_STATION.area_id`, `fn_get_robot_stations`, `fn_save_robot_station`
- **Tests:** `RobotStationServiceTest`, `JdbcRobotStationDaoTest`, `RobotStationUITest`, `BackOfficeConsoleUITest`, `test-fn_save_robot_station.sql`

### Flow of option 16

```
Back-office option 16
└─ BackOfficeConsoleUI.registerStation()        ← flag + database
   └─ RobotStationUI.run()
      ├─ service.stations()                     ← fn_get_robot_stations
      ├─ service.suggestId() / checkId()        ← AC1, AC2
      ├─ service.levels()                       ← AC3 (USLP13)
      ├─ service.stationsOnLevel(level, id)     ← warning, D16
      ├─ service.placesOf(level)                ← AC3 (USLP13)
      ├─ service.isParkingLevel(places)         ← warning and (y/n), D17
      ├─ service.suggestName() / checkName()    ← AC1, D15, unique name
      ├─ service.checkCapacity()                ← AC4
      └─ service.register(...)                  ← AC5 (fn_save_robot_station)
```

---

## 🔄 Sequence Diagram

![Sequence diagram](sequence-diagram.svg)

(Source: `sequence-diagram.puml`)

Every arrow is a call in the current code, for option 16: the list of stations, the ID check, the level with its warnings (D16, D17) and the place choice of USLP13, the suggested name (D15), the capacity and the save.

---

## 🤖 Generative AI Use

* **Tool:** Claude (Claude Code).
* **Purpose:** analysis of the statement and of the forum answers; design, code, unit tests, PL/SQL functions with their anonymous-block tests, sequence diagram and this readme, written with Claude Code and explained to the author.
* **Checked by the author:** each sub-issue built with `mvn clean verify` (JDK 21) before its commit; the 10 anonymous blocks run on Oracle XE (all `PASS`); option 16 run in the back-office on Oracle XE; committed by Gonçalo Leite. On 2026-12-17 and 2026-12-18 Claude Code also read the forum again and helped with D15 to D17 (code, tests, diagram and this readme); the author reviewed each change and committed it. See the [AI usage log](../ai-usage-log.md).

---

## 🏁 Definition of Done (DoD)

- [x] Acceptance Criteria verified by someone other than the author (`doc/USLP14/qa-readme.md`, #315, Tiago Teixeira: Passed)
- [x] Javadoc and unit tests (TDD) written and passing (`mvn clean verify`)
- [x] Unfinished code behind a feature flag, no failing tests in `main` (D13)
- [x] `doc/USLP14/readme.md` and `qa-readme.md` complete, with diagrams (.puml + SVG)
- [x] Assigned Work table in `doc/readme.md` updated (DEV and QA)
- [x] Available from the back-office menu (option 16)
- [x] Runs on the local Oracle XE with no errors; every PL/SQL function tested with an anonymous block (NFR10)
- [x] Java access through DAO and PL/SQL API only: no stored procedures, no Oracle collections or records (NFR08, NFR09)
- [x] Java unit tests isolate the database with Mockito (NFR11)
- [x] Data model and data dictionary updated (NFR07): `ROBOT_STATION.area_id` (ER diagram SVG still to update)
- [x] Images and figures in SVG (NFR05)
- [x] Estimate (h) and Spent (h) filled in the story and its sub-issues (7 h estimated, 3.7 h spent)
