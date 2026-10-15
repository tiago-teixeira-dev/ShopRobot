# 🧪 QA & Test Documentation: [USEI01] Data Import and System Initialization

- **User Story Reference:** [USEI01: Data Import and System Initialization](./readme.md)
- **Author (DEV):** Gonçalo Leite
- **QA Lead / Owner:** (name of the colleague)
- **Target Environment:** Local, In-memory data structures (JCF)
- **Commit under test:** (hash)
- **Build / Release Version:** N/A
- **QA Status:** 🟡 In Progress

---

## 🎯 QA Strategy & Scope

### In-Scope
- Reading the provided CSV files for robots, stations, and orders (AC1).
- Storing the data in the appropriate Java Collection Framework structures (AC2).
- Reporting import problems (badly formed lines, missing values) to the user without halting execution (AC3).
- Validating the empirical study methodology and reported performance (O(1) lookups, O(N) loading).

### Out-of-Scope
- Saving the imported data to a relational database (H2/Oracle). This will be handled in a future sprint.
- UI interaction beyond the console initialization logs.

---

## 🛠️ Test Environment & Setup

- **Run from:** `JavaApp` folder
- **Commands:**
    * Build and tests: `mvn -B clean verify`
    * Run the app: `mvn -pl app-two -am compile exec:java "-Dexec.mainClass=com.example.apptwo.Main"`
- **Test data:** `data/robots.csv`, `data/stations.csv`, and `data/orders.csv`. The automated tests write their own small CSV files to test edge cases.

---

## 📋 Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1) | Import the provided files | Functional | App running | 1. Run the application (`app-two` Main) | Console shows the total numbers of loaded Robots, Stations, and Orders. | ⏳ Pending | | |
| **TC-02** (AC2) | Memory structures validation | Code Review | — | 1. Review the `SystemData.java` code | `HashMap` is used for `robots` and `stations`. `ArrayList` is used inside `Order`. `PriorityQueue` is NOT used. | ⏳ Pending | | |
| **TC-03** (AC3) | Invalid data in the file | Automated | — | 1. Run `CsvImporterTest` | The malformed row logs an error (`[WARNING] Failed to parse...`) and the valid rows are successfully imported. | ⏳ Pending | | |
| **TC-04** (AC3) | Missing file | Automated | — | 1. Run `CsvImporterTest` | The system logs an error (`[ERROR] Could not read...`) but does not crash. Collections remain empty. | ⏳ Pending | | |
| **TC-05** (AC2) | Empirical Study check | Manual | — | 1. Review `readme.md` | Recorded execution times indicate linear O(N) growth. | ⏳ Pending | | |

### Execution Log

NOTE: add here evidences of the tests, such as logs or screenshots.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| | | | | | | |

**Known limitations:**
- In memory: the imported data is lost when the app closes and is not persisted in the database yet.

---

## 🤖 Unit Tests

- **Related App:** JavaApp (`shared-library`, `app-two`)
- **Related Code:** `CsvImporter`, `SystemData`, `Order`, `Robot`, `Station`, `Main`
- **Automated Tests:** `CsvImporterTest` (3), `MainTest` (1)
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
- [ ] Data structures chosen guarantee O(1) lookups for Robots and Stations
- [ ] Error handling logs errors instead of crashing
- [ ] No failing tests in `main`

### Final QA Recommendation

> To be filled in by the QA after executing the tests.

- [ ] **QA Sign-off Approved**
- **Signed By:** (name of the colleague) (QA Lead)
- **Date:** (date)