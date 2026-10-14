# 🧪 QA & Test Documentation: [USLP06] Import stores and levels from a GeoJSON file

* **User Story Reference:** [USLP06: Import stores and levels from a GeoJSON file](./readme.md)
* **Author (DEV):** Tiago Teixeira
* **QA Lead / Owner:** (name of the colleague)
* **Target Environment:** Local, H2 in-memory database
* **Commit under test:** (hash)
* **Build / Release Version:** N/A
* **QA Status:** 🟡 In Progress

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
| **TC-01** (AC1) | Import the provided file | Functional | App running | 1. Enter 1<br>2. Press Enter | "Imported 3 level(s) and 192 store area(s)." | ⏳ Pending | | |
| **TC-02** (AC2) | List of levels and stores | Functional | TC-01 done | 1. Read the list | Levels -2, 0 and 1, each with its store names (Level -2: Tiendanimal) | ⏳ Pending | | |
| **TC-03** (AC3) | Data saved | Automated | — | 1. Run `JdbcShoppingImportDaoTest` | Level, type, shop, area and vertices saved; existing ones reused | ⏳ Pending | | |
| **TC-04** (AC4) | Problems of the file | Functional | TC-01 done | 1. Read the problems | "5 problem(s) found", one line per vacant shop | ⏳ Pending | | |
| **TC-05** (AC4) | File not found | Negative | App running | 1. Enter 1<br>2. Type `nope.json` | "Error: File not found: nope.json" | ⏳ Pending | | |
| **TC-06** (AC4) | Invalid data in the file | Automated | — | 1. Run `GeoJsonParserTest` | Vacant, no name, invalid level, invalid polygon and non-GeoJSON files reported; valid shops kept | ⏳ Pending | | |
| **TC-07** (AC4) | Shop that fails to be saved | Automated | — | 1. Run `JdbcShoppingImportDaoTest.failedShopSavesNothing` | Nothing of that shop is saved | ⏳ Pending | | |
| **TC-08** | Feature flag off | Configuration | Run with `-Dfeature.importStores=false` | 1. Enter 1 | "This feature is not available yet." | ⏳ Pending | | |

### Execution Log

NOTE: add here evidences of the tests, such as logs or screenshots.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| | | | | | | |

**Known limitations:**
* H2 in memory: the imported data is lost when the app closes and is not visible in the shopping app.
* Importing the same file twice creates the areas again.

---

## 🤖 Unit Tests

* **Related App:** JavaApp (`app-two`, `shared-library`)
* **Related Code:** `GeoJsonParser`, `ShoppingImporter`, `BackOfficeConsoleUI`, `ShoppingImportDao`, `JdbcShoppingImportDao`, `SampleDataLoader`
* **Automated Tests:** `GeoJsonParserTest` (9), `JdbcShoppingImportDaoTest` (6), `BackOfficeConsoleUITest` (5), `JsonFileReaderTest` (5), `MainTest` (1)
* **Execution:** `mvn -pl app-two -am clean verify`
* **Author result:** BUILD SUCCESS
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
* [ ] DAO pattern followed, no SQL in the UI or in the parser
* [ ] One transaction per shop
* [ ] Feature flag works
* [ ] No failing tests in `main`

### Final QA Recommendation

> To be filled in by the QA after executing the tests.

* [ ] **QA Sign-off Approved**
* **Signed By:** (name of the colleague) (QA Lead)
* **Date:** (date)