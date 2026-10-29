# [USEI02] Parking Station Monitoring and Control Console

- **Priority:** P2
- **Story Points:** S
- **Module / Component:** `ESINF`
- **Status:** Done

---

## 👤 User Story Description

**As a** Maintenance Operator,
**I want to** see the status of the parking stations and the robots parked in them, with their battery levels from highest to lowest,  
**So that** I can monitor the parking stations and their robots.

**Source:** Project statement, USEI02.

---

## 🚦 Definition of Ready (DoR)

- [x] **Clear User Story:** Story follows the standard *As a / I want to / So that* format.
- [x] **Acceptance Criteria Defined:** Clear, testable ACs agreed upon by Product and Engineering.
- [x] **Dependencies Identified:** Depends on USEI01.
- [x] **Inputs/Outputs Mapped:** Required data fields and error states are documented.
- [x] **Estimation Complete:** Story has been refined and estimated by the dev team.
- [x] **Small & Actionable:** Story is scoped down enough to be completed within a single sprint.

---

## 💬 Customer Specifications & Clarifications

- The operator sees the status of every parking station: its maximum capacity, the occupied spots and the free spots.
- For a station chosen by the operator, the robots parked there are listed with their operational status and battery level, from the highest battery to the lowest.
- The stations and robots are the ones loaded in USEI01.

### Assumptions (to be confirmed)

- A robot is **parked** in a station when its `stationId` is that station and its status is **not BUSY**. A BUSY robot is delivering an order, so it does not take a spot, even if the file still has the station it left from.
- When two robots have the same battery level, they are sorted by id, so the result is always the same.

---

## ✅ Acceptance Criteria

- [x] **AC1 - Station status:** Given the parking stations are loaded in the system, When the operator asks for their status, Then each station shows its maximum capacity, occupied spots and free spots.
- [x] **AC2 - Parked robots:** Given a station chosen by the operator, When the operator asks for its robots, Then the parked robots are listed with their operational status (READY, CHARGING or MAINTENANCE) and battery level.
- [x] **AC3 - Sorted by battery:** Given the list of robots parked in a station, When it is shown, Then the robots are sorted by a custom `Comparator` (battery level, highest first; robot id on a tie).

---

## 🔒 Non-Functional Requirements & Security

- **Rule Enforcement:** No heap-based structure (such as `PriorityQueue`) used, as required in Sprint 1.
- **Performance:** The status of all stations is calculated in a single pass over the robots.
- **OOP:** The logic is in `StationService`; the console only shows the result.

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USEI01** Data Import and System Initialization (`SystemData`, `Robot`, `Station`).

### Downstream Dependencies (Impacted by this story)
- **None** in Sprint 1.

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| `systemData` | SystemData | Yes | USEI01 | Robots and stations loaded from the CSV files |
| `stationId` | String | Yes (AC2) | Console | Id of an existing station, Enter to go back |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| Station status | `List<StationStatus>` | Console | `S001 - Entrada Norte \| capacity 10 \| occupied 4 \| free 6` |
| Parked robots | `List<Robot>` | Console | `R0018 \| READY \| 100%`, highest battery first |
| Messages | String | Console | "No parking stations loaded.", "Station not found: X", "No robots parked in X." |

---

## ⚠️ Edge Cases

- **No stations loaded:** "No parking stations loaded."
- **Station without robots:** occupied 0, free = capacity; "No robots parked in X."
- **Unknown station id:** "Station not found: X" (the service returns an empty list).
- **BUSY robot with a station id:** not counted and not listed.
- **Same battery level:** sorted by robot id.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** | Run the app, choose 2 | Every station with capacity, occupied and free spots |
| **TC-02** | Type the id of a station with robots | Its parked robots with status and battery, highest first |
| **TC-03** | Type the id of a station without robots | "No robots parked in X." |
| **TC-04** | Type an unknown id | "Station not found: X" |
| **TC-05** | Press Enter | Back to the main menu |

### Automated tests (`StationServiceTest`)

| Test | What is verified |
| :--- | :--- |
| `returnsOneStatusPerStation` | One status per station |
| `countsOccupiedAndFreeSpots` | Capacity 5, 3 occupied, 2 free (the BUSY robot is not counted) |
| `emptyStationHasAllSpotsFree` | Station without robots: 0 occupied, all free |
| `busyRobotIsNotParked` | BUSY robot not listed |
| `parkedRobotsKeepStatusAndBattery` | Status and battery of the robots |
| `emptyStationHasNoParkedRobots` | Empty list for a station without robots |
| `unknownStationReturnsEmptyList` | Empty list for an unknown station |
| `parkedRobotsSortedByBatteryHighestFirst` | Order 95, 80, 30 |
| `sameBatteryIsSortedById` | Same battery: R8 before R9 |

### How to run

From the `JavaApp` folder:

```
mvn -pl shared-library clean verify
mvn -pl app-two -am compile exec:java "-Dexec.mainClass=com.example.apptwo.Main"
```

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USEI02 Parking Stations Status and Parked Robots](./qa-readme.md)

---

## 🧩 Related Modules & Classes

- **Domain (`shared-library`):** `StationService.java`, `StationStatus.java`, `RobotBatteryComparator.java`, and from USEI01 `Robot.java`, `Station.java`, `SystemData.java`
- **UI (`app-two`):** `BackOfficeConsoleUI.java` (option 2), `Main.java`
- **Tests (`shared-library`):** `StationServiceTest.java` (unit tests), `StationServiceBenchmark.java` (empirical study)

---

## 🔄 Sequence Diagram

![Sequence diagram](sequence-diagram.svg)

(Source: `sequence-diagram.puml`)

---

## 📊 Report: Operations, Data Structures, Complexity and Empirical Study

### 1. Operations

| Operation | Description |
| :--- | :--- |
| `getStationsStatus()` | Counts the parked robots of each station and returns, for every station, its capacity, occupied spots and free spots (AC1). |
| `getParkedRobots(stationId)` | Returns the robots parked in a station, sorted by battery level, highest first, and by id on a tie (AC2, AC3). |

### 2. Data Structures Justification

* **`HashMap<String, Integer>` (parked robots per station):** built in one pass over the robots. Each insertion and lookup by station id is **O(1)** on average, so the robots do not have to be scanned once per station.
* **`ArrayList<StationStatus>` / `ArrayList<Robot>` (results):** keep the order of the elements, which is needed to show the robots sorted (AC3). Adding at the end is O(1) amortized.
* **`StationStatus`:** groups the station with its occupied and free spots, so one method can return the three values together. It is calculated each time, so it is always up to date.
* **Sorting:** `List.sort` with the custom `RobotBatteryComparator` (battery descending, then id). Java uses TimSort, which is not heap-based, so the Sprint 1 rule is respected (no `PriorityQueue`).

### 3. Theoretical Complexity Analysis

With **R** robots, **S** stations and **k** robots parked in the chosen station:

| Operation | Time | Space |
| :--- | :--- | :--- |
| `getStationsStatus()` | **O(R + S)**: one pass over the robots to count, one pass over the stations | O(S) |
| `getParkedRobots(stationId)` | **O(R + k log k)**: one pass over the robots to filter, then sorting the k robots | O(k) |

In the worst case (all robots in the same station, k = R) `getParkedRobots` is **O(R log R)**.

### 4. Empirical Study

Execution time measured with `System.nanoTime()` in `StationServiceBenchmark` (test folder): 6 stations, robots generated with a fixed seed, 5 warm-up runs and the average of 10 runs. `getParkedRobots` is measured on station S1, which has about 1/8 of the robots parked (k ≈ R/8).

| Robots (R) | `getStationsStatus()` | `getParkedRobots()` |
| :--- | :--- | :--- |
| 1 000 | 0.342 ms | 0.415 ms |
| 10 000 | 2.842 ms | 2.268 ms |
| 100 000 | 8.683 ms | 12.791 ms |
| 1 000 000 | 57.149 ms | 131.083 ms |

How to run (from `JavaApp`):

```
mvn -pl shared-library test-compile
java -cp shared-library/target/classes:shared-library/target/test-classes com.example.domain.StationServiceBenchmark
```

*Conclusion:* the results agree with the theoretical analysis. From 100 000 to 1 000 000 robots, `getStationsStatus()` grows about 6.6 times, close to linear (O(R + S)). In the same range `getParkedRobots()` grows about 10 times and becomes slower than `getStationsStatus()`, because it also sorts the k robots of the station (O(R + k log k)). Below 10 000 robots the times are under 3 ms and are dominated by JVM warm-up and cache effects, so they are irregular.

*Bottlenecks and trade-offs:* both operations scan every robot, because the parked robots are calculated on each request instead of being stored per station. A map from station to robots would make `getParkedRobots()` O(k), but it would have to be updated every time a robot changes state (USEI04). We kept the simpler solution, which is always up to date and fast enough for the real data (30 robots and 6 stations).

---

## 🤖 Generative AI Use

- **Tool:** Claude, used as support for the implementation and documentation.

---

## 🏁 Definition of Done (DoD)

- [ ] Acceptance Criteria verified by someone other than the author (`doc/USEI02/qa-readme.md`)
- [ ] Report written and included in `doc/USEI02/` (operations, data structures, complexity, empirical study)
- [ ] No heap-based structure (such as `PriorityQueue`) used, as required in Sprint 1
- [ ] Javadoc and unit tests (TDD) written and passing (`mvn clean verify`)
- [ ] Unfinished code behind a feature flag, no failing tests in `main`
- [ ] Merged into `main` through a reviewed PR linked to this issue
- [ ] `doc/USEI02/readme.md` and `qa-readme.md` complete, with diagrams (.puml + SVG) if any
- [ ] Assigned Work table in `doc/readme.md` updated (DEV and QA)
- [ ] Generative AI use declared, if used (§3.6)
- [ ] Hours registered, sub-issues closed, Status set to Done