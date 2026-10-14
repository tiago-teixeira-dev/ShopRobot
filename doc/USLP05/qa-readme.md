# 🧪 QA & Test Documentation: [USLP05] Back-office application skeleton

* **User Story Reference:** [USLP05: Back-office application skeleton](./readme.md)
* **Author (DEV):** Tiago Teixeira
* **QA Lead / Owner:** Francisco Pires
* **Target Environment:** Local, H2 in-memory database
* **QA Status:** Passed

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
  * Run the app: `mvn -pl app-two -am compile exec:java "-Dexec.mainClass=com.example.apptwo.Main"`
* **Pre-conditions & Test Data:** none. The JSON tests create their own temporary files.

---

## 📋 Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1) | Menu is shown | Functional | — | 1. Run the app | Menu "=== ShopRobot Back-Office ===" with options 1 and 0 | 🟢 PASS | 2026-10-13 | None |
| **TC-02** (AC1) | Invalid option | Negative | App running | 1. Enter 9<br>2. Enter abc | *"Invalid option! Please try again."* both times, menu shown again | 🟢 PASS | 2026-10-13 | None |
| **TC-03** (AC1) | Exit | Functional | App running | 1. Enter 0 | *"Goodbye!"* and the app ends | 🟢 PASS | 2026-10-13 | None |
| **TC-04** | Import hidden by feature flag | Configuration | App running | 1. Enter 1 | *"This feature is not available yet."* | 🟢 PASS | 2026-10-13 | None |
| **TC-05** (AC2) | Database connection | Functional | — | 1. Run the app | No "Error:" message, the menu is shown | 🟢 PASS | 2026-10-13 | None |
| **TC-06** (AC3) | Read a valid JSON file | Automated | — | 1. Run `JsonFileReaderTest.readsValidJson` | The content of the file is returned (type and shop name read correctly) | 🟢 PASS | 2026-10-13 | None |
| **TC-07** (AC3) | Read an invalid JSON file | Automated | — | 1. Run the other tests of `JsonFileReaderTest` | Missing, empty and invalid files give a clear error message | 🟢 PASS | 2026-10-13 | None |

### Execution Log

* `mvn -pl app-two -am clean verify`: **BUILD SUCCESS**, 11 tests in `app-two`, 0 failures (`BackOfficeConsoleUITest` 5, `MainTest` 1, `JsonFileReaderTest` 5).
* Manual run: the menu is shown without "Error:"; 9 and abc give "Invalid option! Please try again."; 1 gives "This feature is not available yet."; 0 gives "Goodbye!".
* Note: since USLP06 the import is enabled by default. To repeat TC-04 on the current `main`, run with `-Dfeature.importStores=false`.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| — | No defects found | | | | | |

**Known limitation:** the database is H2 in memory (`jdbc:h2:mem:`), so each application has its own database and the data is lost when it closes.

---

## 🤖 Unit Tests

* **Related App:** JavaApp (`app-two`)
* **Related Code:** `com.example.apptwo.Main`, `com.example.apptwo.ui.BackOfficeConsoleUI`, `com.example.apptwo.importer.JsonFileReader`, `com.example.apptwo.importer.JsonReadException`, `com.example.dao.DatabaseConfig.checkConnection`
* **Automated Tests:** `BackOfficeConsoleUITest` (5), `MainTest` (1), `JsonFileReaderTest` (5)
* **Execution:** `mvn -pl app-two -am clean verify`
* **Result:** BUILD SUCCESS, 11 tests, 0 failures

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 7
* **Passed:** 7
* **Failed:** 0
* **Blocked:** 0

### Code Review

* [x] Javadoc on classes and methods
* [x] UI only shows the menu, no file reading or SQL in it
* [x] Feature flag works
* [x] No failing tests in `main`

### Final QA Recommendation

> 🟢 **Approved:** the menu works with valid and invalid input (AC1), the application connects to the database at startup (AC2) and JSON files are read, with clear errors for missing, empty or invalid files (AC3).

* [ ] **QA Sign-off Approved**
* **Signed By:** Carlos Pires
* **Date:** 14/10/2026