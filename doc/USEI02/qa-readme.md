# 🧪 QA & Test Documentation: [USEI02] Parking Stations Status and Parked Robots

- **User Story Reference:** [USEI02: Parking Stations Status and Parked Robots](./readme.md)
- **Author (DEV):** Tiago Teixeira
- **QA Lead / Owner:** Carlos Pires
- **Target Environment:** Local, In-memory data structures (JCF)
- **Commit under test:** (hash)
- **Build / Release Version:** N/A
- **QA Status:** 🟡 In Progress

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
    * Run the app: `mvn -pl app-two -am compile exec:java "-Dexec.mainClass=com.example.apptwo.Main"`
- **Test data:** `data/robots.csv` and `data/stations.csv` (loaded by USEI01). The automated tests build their own stations and robots.

---

## 📋 Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1) | Status of the stations | Functional | App running | 1. Choose 2 | Each station shows capacity, occupied and free spots; occupied + free = capacity | ⏳ Pending | | |
| **TC-02** (AC1) | BUSY robot not counted | Automated | — | 1. Run `StationServiceTest.countsOccupiedAndFreeSpots` | Station with 4 robots (one BUSY) shows 3 occupied | ⏳ Pending | | |
| **TC-03** (AC2) | Robots of a station | Functional | TC-01 done | 1. Type the id of a station with robots | Robots listed with status (READY, CHARGING or MAINTENANCE) and battery; no BUSY robot | ⏳ Pending | | |
| **TC-04** (AC3) | Sorted by battery | Functional / Automated | TC-03 done | 1. Check the list<br>2. Run `parkedRobotsSortedByBatteryHighestFirst` and `sameBatteryIsSortedById` | Highest battery first; same battery sorted by id | ⏳ Pending | | |
| **TC-05** | Station without robots | Functional | TC-01 done | 1. Type the id of an empty station | "No robots parked in X." | ⏳ Pending | | |
| **TC-06** | Unknown station | Negative | TC-01 done | 1. Type an id that does not exist | "Station not found: X" | ⏳ Pending | | |
| **TC-07** | Report and Sprint 1 rule | Code Review | — | 1. Read the report in `readme.md`<br>2. Search the code for `PriorityQueue` | Operations, structures, complexity and empirical study present; no heap-based structure | ⏳ Pending | | |

### Execution Log

NOTE: add here evidences of the tests, such as logs or screenshots.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| | | | | | | |

**Known limitations:**
- In memory: the data is the one loaded by USEI01 and is lost when the app closes.

---

## 🤖 Unit Tests

- **Related App:** JavaApp (`shared-library`, `app-two`)
- **Related Code:** `StationService`, `StationStatus`, `BackOfficeConsoleUI` (option 2), `Main`
- **Automated Tests:** `StationServiceTest` (9)
- **Execution:** `mvn -B clean verify`
- **Author result:** BUILD SUCCESS
- **QA result:** (result)

---

## 📊 Summary & QA Sign-Off

### Execution Results
- **Total Executed:**
- **Passed:**
- **Failed:**
- **Blocked:**

### Code Review

- [ ] Javadoc on classes and methods
- [ ] No `PriorityQueue` or heap-based structures used
- [ ] Logic in `StationService`, the console only shows the result
- [ ] Complexity in the report matches the code
- [ ] No failing tests in `main`

### Final QA Recommendation

> To be filled in by the QA after executing the tests.

- [ ] **QA Sign-off Approved**
- **Signed By:** (name of the colleague) (QA Lead)
- **Date:** (date)