# 🧪 QA & Test Documentation: [USLP05] Back-office application skeleton

* **User Story Reference:** [USLP05: Back-office application skeleton](./readme.md)
* **Author (DEV):** Tiago Teixeira
* **QA Lead / Owner:** (name of the colleague)
* **Target Environment:** Local, H2 in-memory database
* **Commit under test:** `3cc01d8`
* **Build / Release Version:** N/A
* **QA Status:** 🟡 In Progress

---

## 🎯 QA Strategy & Scope

### In-Scope
* Text menu: options, invalid input and exit (AC1).
* Database connection at startup (AC2).
* Reading JSON files, valid and invalid (AC3).
* Feature flag `feature.importStores` hiding the import option.

### Out-of-Scope
* Importing stores and levels from the GeoJSON file (USLP06).
* Saving imported data to the database (USLP06).

---

## 🛠️ Test Environment & Setup

* **Run from:** `JavaApp` folder
* **Commands:**
    * Build and tests: `mvn -pl app-two -am clean verify`
    * Run the app: `mvn -pl app-two -am compile exec:java`
* **Note:** if `mvn` is not recognised in the IntelliJ terminal, add IntelliJ's Maven to the PATH for that session:
  `$env:Path += ";C:\Program Files\JetBrains\IntelliJ IDEA <version>\plugins\maven\lib\maven3\bin"`
* **Pre-conditions & Test Data:** none. The JSON tests create their own temporary files.

---

## 📋 Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1) | Menu is shown | Functional | — | 1. Run the app | Menu "=== ShopRobot Back-Office ===" with options 1 and 0 | ⏳ Pending | | |
| **TC-02** (AC1) | Invalid option | Negative | App running | 1. Enter 9<br>2. Enter abc | *"Invalid option! Please try again."* both times, menu shown again | ⏳ Pending | | |
| **TC-03** (AC1) | Exit | Functional | App running | 1. Enter 0 | *"Goodbye!"* and the app ends | ⏳ Pending | | |
| **TC-04** | Import hidden by feature flag | Configuration | App running | 1. Enter 1 | *"This feature is not available yet."* | ⏳ Pending | | |
| **TC-05** (AC2) | Database connection | Functional | — | 1. Run the app | No "Error:" message, the menu is shown | ⏳ Pending | | |
| **TC-06** (AC3) | Read a valid JSON file | Automated | — | 1. Run `JsonFileReaderTest.readsValidJson` | The content of the file is returned (type and shop name read correctly) | ⏳ Pending | | |
| **TC-07** (AC3) | Read an invalid JSON file | Automated | — | 1. Run the other tests of `JsonFileReaderTest` | Missing, empty and invalid files give a clear error message | ⏳ Pending | | |

### Execution Log

NOTE: add here evidences of the tests, such as logs or screenshots.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| | | | | | | |

**Known limitation:** the database is H2 in memory (`jdbc:h2:mem:`), so each application has its own database and the data is lost when it closes. Data imported in the back-office will not appear in the shopping app. To solve in USLP06.

---

## 🤖 Unit Tests

* **Related App:** JavaApp (`app-two`)
* **Related Code:** `com.example.apptwo.Main`, `com.example.apptwo.ui.BackOfficeConsoleUI`, `com.example.apptwo.importer.JsonFileReader`, `com.example.apptwo.importer.JsonReadException`, `com.example.dao.DatabaseConfig.checkConnection`
* **Automated Tests:** `BackOfficeConsoleUITest` (5), `MainTest` (1), `JsonFileReaderTest` (5)
* **Execution:** `mvn -pl app-two -am clean verify`
* **Author result:** BUILD SUCCESS, 11 tests, 0 failures
* **QA result:** (result)

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:**
* **Passed:**
* **Failed:**
* **Blocked:**

### Code Review

* [ ] Javadoc on classes and methods
* [ ] UI only shows the menu, no file reading or SQL in it
* [ ] Feature flag works
* [ ] No failing tests in `main`

### Final QA Recommendation

> To be filled in by the QA after executing the tests.

* [ ] **QA Sign-off Approved**
* **Signed By:** (name of the colleague) (QA Lead)
* **Date:** (date)