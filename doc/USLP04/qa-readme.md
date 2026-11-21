# 🧪 QA & Test Documentation: [USLP04] List Shops by Level

* **User Story Reference:** [US-USLP04: List Shops by Level](./readme.md)
* **QA Lead / Owner:** Carlos Pires
* **Build / Release Version:** Sprint 1 
* **QA Status:** Passed

---

## 🎯 QA Strategy & Scope

### In-Scope
* Listing and selecting the levels (AC1).
* Showing the shop names of the selected level (AC2).
* Data read from the database through the DAO (AC3).
* Invalid input handling and navigation back to the main menu.
* Feature flag `feature.listShops`.

### Out-of-Scope
* Loading real data into the database (deferred to USLP06; until then `SampleDataLoader` loads sample data into H2).
* Shops with several areas on the same level (known limitation, see below).

---

## 🛠️ Test Environment & Setup

* **Run from:** `JavaApp` folder
* **Commands:**
  * Build and tests: `mvn -B -pl shared-library clean verify`
  * Run the app: `mvn -pl app-one -am compile exec:java -Dexec.mainClass=com.example.appone.Main`
* **Pre-conditions & Test Data:**
  * Sprint 1: sample data loaded by `SampleDataLoader` (Level 0: Nike, Zara; Level 1: Fnac; Level 2: no shops).
  * Re-test of 2026-11-21: local Oracle XE with `database/02-schema.sql` and `03-base-data.sql` (Level -2: no shops; Level 0: Worten, Continente, FNAC; Level 1: no shops), app-one run from IntelliJ with the `DB_` variables. Since Sprint 2 the app asks for the customer email first.
* **Note:** `MainTest` (USLP03) can wait for keyboard input in the full build.

---

## 📋 Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** | List levels | Functional | Oracle base data | 1. Run the app and identify with `c0102@test.invalid`<br>2. Choose 1 (View Stores) | The 3 levels: Level -2, Level 0 - Ground floor, Level 1 - First floor | 🟢 PASS | 2026-11-21 | None |
| **TC-02** | Shops on level 0 | Functional | TC-01 done | 1. Choose 2 (Level 0) | Continente, FNAC and Worten | 🟢 PASS | 2026-11-21 | None |
| **TC-03** | Level 1 with no shops | Functional | TC-01 done | 1. Choose 3 (Level 1) | *"No shops on this level."* | 🟢 PASS | 2026-11-21 | None |
| **TC-04** | Level -2 with no shops | Functional | TC-01 done | 1. Choose 1 (Level -2) | *"No shops on this level."* | 🟢 PASS | 2026-11-21 | None |
| **TC-05** | Invalid option | Negative | TC-01 done | 1. Enter 9<br>2. Enter abc | *"Invalid option! Please try again."* both times, levels shown again | 🟢 PASS | 2026-11-21 | None |
| **TC-06** | Back to main menu | Functional | TC-01 done | 1. Enter 0 in the level list | Back to the main menu | 🟢 PASS | 2026-11-21 | None |
| **TC-07** | Feature flag off | Configuration | App run with `-Dfeature.listShops=false` | 1. Choose 1 | *"This feature is not available yet."* | 🟢 PASS | 2026-11-21 | None |

### Execution Log

* **Sprint 1 (Carlos Pires):** TC-01 to TC-03 passed on the sample data.
* **2026-11-21 (Carlos Pires):** all 7 cases run again on the Oracle base data, app-one from IntelliJ (JDK 21). Identified as `c0102@test.invalid`; option 1 lists `Level -2 - Level -2`, `Level 0 - Ground floor` and `Level 1 - First floor`; Level 0 shows Continente, FNAC and Worten; Level 1 and Level -2 show "No shops on this level."; `9` and `abc` give "Invalid option! Please try again." and the levels again; `0` goes back to the main menu. With `-Dfeature.listShops=false`, option 1 gives "This feature is not available yet."

---

## 🐞 Defect & Bug Tracking

No defects found.

**Known limitation (from the readme):** a shop with several areas on the same level would be listed more than once. The sample data does not have this case.

---

## 🤖 Unit Tests

* **Related App:** JavaApp
* **Related Code:** (DAO and screen classes)
* **Automated Tests:** `ListShopsUITest`
* **Execution:** `mvn -B -pl shared-library clean verify`
* **Author result:** (result)
* **QA result:** `ListShopsUITest` 5/5, `JdbcLevelDaoTest` 3/3, `JdbcShopDaoTest` 3/3, 0 failures (`mvn verify`, 2026-11-21)
* **CI Build Link:** (link)

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 7 of 7
* **Passed:** 7
* **Failed:** 0
* **Blocked:** 0

### Code Review

* [x] Javadoc on classes and methods
* [x] DAO pattern followed, no SQL in the screen
* [x] Feature flag works
* [x] No failing tests in `main`

### Final QA Recommendation

* [x] **QA Sign-off Approved**
* **Signed By:** Carlos Pires
* **Date:** 2026-11-21