# 🧪 QA & Test Documentation: [USLP06] Import stores and levels from a GeoJSON file

* **User Story Reference:** [USLP06: Import stores and levels from a GeoJSON file](./readme.md)
* **Author (DEV):** Tiago Teixeira
* **QA Lead / Owner:** Carlos Pires
* **Target Environment:** Local, H2 in-memory database
* **QA Status:** 🟢 Passed

---

## 🎯 QA Strategy & Scope

### In-Scope
* Reading the provided GeoJSON file (AC1).
* List of imported levels and stores (AC2).
* Data saved in the database (AC3).
* Errors of the file and of each shop shown to the user (AC4).
* Feature flag `feature.importStores`.

### Out-of-Scope
* Restaurants, cafés and other `amenity` elements (not imported in this story).
* Seeing the imported stores in the shopping app (the database is not shared yet).

---

## 🛠️ Test Environment & Setup

* **Run from:** `JavaApp` folder
* **Commands:**
  * Build and tests: `mvn -pl app-two -am clean verify`
  * Run the app: `mvn -pl app-two -am compile exec:java "-Dexec.mainClass=com.example.apptwo.Main"`
* **Test data:** `data/export-norteshopping.geojson` (NorteShopping, from OpenStreetMap). The automated tests write their own small JSON.

---

## 📋 Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1) | Import the provided file | Functional | App running | 1. Enter 1<br>2. Press Enter | "Imported 3 level(s) and 192 store area(s)." | 🟢 PASS | 2026-10-13 | None |
| **TC-02** (AC2) | List of levels and stores | Functional | TC-01 done | 1. Read the list | Levels -2, 0 and 1, each with its store names (Level -2: Tiendanimal) | 🟢 PASS | 2026-10-13 | None |
| **TC-03** (AC3) | Data saved | Automated | — | 1. Run `JdbcShoppingImportDaoTest` | Level, type, shop, area and vertices saved; existing ones reused | 🟢 PASS | 2026-10-13 | None |
| **TC-04** (AC4) | Problems of the file | Functional | TC-01 done | 1. Read the problems | "5 problem(s) found", one line per vacant shop | 🟢 PASS | 2026-10-13 | None |
| **TC-05** (AC4) | File not found | Negative | App running | 1. Enter 1<br>2. Type `nope.json` | "Error: File not found: nope.json" | 🟢 PASS | 2026-10-13 | None |
| **TC-06** (AC4) | Invalid data in the file | Automated | — | 1. Run `GeoJsonParserTest` | Vacant, no name, invalid level, invalid polygon and non-GeoJSON files reported; valid shops kept | 🟢 PASS | 2026-10-13 | None |
| **TC-07** (AC4) | Shop that fails to be saved | Automated | — | 1. Run `JdbcShoppingImportDaoTest.failedShopSavesNothing` | Nothing of that shop is saved | 🟢 PASS | 2026-10-13 | None |
| **TC-08** | Feature flag off | Configuration | Run with `-Dfeature.importStores=false` | 1. Enter 1 | "This feature is not available yet." | 🟢 PASS | 2026-10-13 | None |

### Execution Log

* `mvn -pl app-two -am clean verify`: **BUILD SUCCESS**, 0 failures.
  * `shared-library`: 23 tests (17 from previous stories + `JdbcShoppingImportDaoTest` 6).
  * `app-two`: 20 tests (`GeoJsonParserTest` 9, `BackOfficeConsoleUITest` 5, `JsonFileReaderTest` 5, `MainTest` 1).
* Manual run with the provided file:
  * "Imported 3 level(s) and 192 store area(s)."
  * Level -2 (1 store: Tiendanimal), Level 0 (115 stores), Level 1 (72 stores).
  * "5 problem(s) found", all vacant shops (`way/1368109305`, `way/1368109306`, `way/1368109327`, `way/1368207255`, `way/1368207256`).
  * Worten, MEO, NOS and Guess are listed once each, with 2 areas in the database.
* `nope.json` gives "Error: File not found: nope.json" and returns to the menu.
* TC-08 is covered by `BackOfficeConsoleUITest.importIsHiddenWhenFlagIsOff`.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| — | No defects found | | | | | |

**Known limitations:**
* H2 in memory: the imported data is lost when the app closes and is not visible in the shopping app.
* Importing the same file twice creates the areas again.

---

## 🤖 Unit Tests

* **Related App:** JavaApp (`app-two`, `shared-library`)
* **Related Code:** `GeoJsonParser`, `ShoppingImporter`, `BackOfficeConsoleUI`, `ShoppingImportDao`, `JdbcShoppingImportDao`, `SampleDataLoader`
* **Automated Tests:** `GeoJsonParserTest` (9), `JdbcShoppingImportDaoTest` (6), `BackOfficeConsoleUITest` (5), `JsonFileReaderTest` (5), `MainTest` (1)
* **Execution:** `mvn -pl app-two -am clean verify`
* **Result:** BUILD SUCCESS, 0 failures

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 8
* **Passed:** 8
* **Failed:** 0
* **Blocked:** 0

### Code Review

* [x] Javadoc on classes and methods
* [x] DAO pattern followed, no SQL in the UI or in the parser
* [x] One transaction per shop
* [x] Feature flag works
* [x] No failing tests in `main`

### Final QA Recommendation

> 🟢 **Approved:** the provided file is read (AC1), the imported levels and stores are listed by level (AC2), they are saved in the database with their areas and vertices (AC3), and every problem of the file or of a shop is shown to the user without stopping the import (AC4).

* [ ] **QA Sign-off Approved**
* **Signed By:**Carlos Pires
* **Date:**14/10/2026