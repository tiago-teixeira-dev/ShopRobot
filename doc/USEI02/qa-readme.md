# 🧪 QA & Test Documentation: [USEI02] Parking Stations Status and Parked Robots

- **User Story Reference:** [USEI02: Parking Stations Status and Parked Robots](./readme.md)
- **Author (DEV):** Tiago Teixeira
- **QA Lead / Owner:** Carlos Pires
- **Target Environment:** Local, In-memory data structures (JCF)
- **QA Status:**  PASS

---

## 🎯 QA Strategy & Scope

### In-Scope
- Status of every parking station: capacity, occupied and free spots (AC1).
- Robots parked in a chosen station, with status and battery (AC2).
- Robots sorted by battery, highest first (AC3).
- BUSY robots not counted as parked.
- Report: operations, data structures, complexity and empirical study.
- No heap-based structures (`PriorityQueue`).

### Out-of-Scope
- Loading the robots and stations from the CSV files (USEI01).
- Changing the state of a robot or moving it between stations.

---

## 🛠️ Test Environment & Setup

- **Run from:** `JavaApp` folder
- **Commands:**
  * Build and tests: `mvn -B clean verify`
  * Run the app: `mvn -pl app-two -am compile exec:java -Dexec.mainClass=com.example.apptwo.Main`
- **Test data:** `data/robots.csv` and `data/stations.csv` (loaded by USEI01). The automated tests build their own stations and robots.

---

## 📋 Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1) | Status of the stations | Functional | App running | 1. Choose 2 | Each station shows capacity, occupied and free spots; occupied + free = capacity | 🟢 PASS | 2026-10-22 | |
| **TC-02** (AC1) | BUSY robot not counted | Automated | — | 1. Run `StationServiceTest.countsOccupiedAndFreeSpots` | Station with 4 robots (one BUSY) shows 3 occupied | 🟢 PASS | 2026-10-22 | |
| **TC-03** (AC2) | Robots of a station | Functional | TC-01 done | 1. Type the id of a station with robots | Robots listed with status (READY, CHARGING or MAINTENANCE) and battery; no BUSY robot | 🟢 PASS | 2026-10-22 | |
| **TC-04** (AC3) | Sorted by battery | Functional / Automated | TC-03 done | 1. Check the list<br>2. Run `parkedRobotsSortedByBatteryHighestFirst` and `sameBatteryIsSortedById` | Highest battery first; same battery sorted by id | 🟢 PASS | 2026-10-22 | |
| **TC-05** | Station without robots | Functional | TC-01 done | 1. Type the id of an empty station | "No robots parked in X." | 🟢 PASS | 2026-10-22 | |
| **TC-06** | Unknown station | Negative | TC-01 done | 1. Type an id that does not exist | "Station not found: X" | 🟢 PASS | 2026-10-22 | |
| **TC-07** | Report and Sprint 1 rule | Code Review | — | 1. Read the report in `readme.md`<br>2. Search the code for `PriorityQueue` | Operations, structures, complexity and empirical study present; no heap-based structure | 🟡 Partial | 2026-10-22 | OBS-01 |

### Execution Log

- `mvn -B clean verify`: BUILD SUCCESS, `StationServiceTest` 9/9 passed.
- App run with `data/robots.csv` and `data/stations.csv`: option 2 lists the stations, asks for an id and shows the parked robots sorted by battery.
- No `PriorityQueue` found in the code.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| OBS-01 | Empirical study table in `readme.md` still without measured times | Low | Medium | Open | — | ⏳ |

**Known limitations:**
- In memory: the data is the one loaded by USEI01 and is lost when the app closes.
- The app must run from the `JavaApp` folder (working directory), or the CSV files are not found.

---

## 🤖 Unit Tests

- **Related App:** JavaApp (`shared-library`, `app-two`)
- **Related Code:** `StationService`, `StationStatus`, `BackOfficeConsoleUI` (option 2), `Main`
- **Automated Tests:** `StationServiceTest` (9)
- **Execution:** `mvn -B clean verify`
- **Author result:** BUILD SUCCESS
- **QA result:** BUILD SUCCESS (9/9)

---

## 📊 Summary & QA Sign-Off

### Execution Results
- **Total Executed:** 7
- **Passed:** 6
- **Failed:** 0
- **Blocked:** 0
- **Partial:** 1 (TC-07, OBS-01)

### Code Review

- [x] Javadoc on classes and methods
- [x] No `PriorityQueue` or heap-based structures used
- [x] Logic in `StationService`, the console only shows the result
- [x] Complexity in the report matches the code
- [x] No failing tests in `main`

### Final QA Recommendation

> All acceptance criteria (AC1, AC2, AC3) verified and passing. Approval once the empirical study times are added to the report (OBS-01).

**QA Sign-off Approved**
- **Signed By:** Carlos Pires
- **Date:** 22/10/2026