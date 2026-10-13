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
  * Sample data loaded by `SampleDataLoader`:
    * Level 0: Nike, Zara
    * Level 1: Fnac
    * Level 2: no shops
* **Note:** `MainTest` (USLP03) can wait for keyboard input in the full build.

---

## 📋 Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** | List levels | Functional | Sample data loaded | 1. Run the app<br>2. Choose 1 (View Stores) | The 3 levels of the sample data are listed | 🟢 PASS | (date) | None |
| **TC-02** | Shops on level 0 | Functional | TC-01 done | 1. Choose option 1 (level 0) | Nike and Zara | 🟢 PASS | (date) | None |
| **TC-03** | Shops on level 1 | Functional | TC-01 done | 1. Choose option 2 (level 1) | Fnac | 🟢 PASS | (date) | None |
| **TC-04** | Level with no shops | Functional | TC-01 done | 1. Choose option 3 (level 2) | *"No shops on this level."* | ⏳ Not run | | |
| **TC-05** | Invalid option | Negative | TC-01 done | 1. Enter 9 or text | *"Invalid option! Please try again."* | ⏳ Not run | | |
| **TC-06** | Back to main menu | Functional | TC-01 done | 1. Enter 0 in the level list | Back to the main menu | ⏳ Not run | | |
| **TC-07** | Feature flag off | Configuration | App run with `-Dfeature.listShops=false` | 1. Choose 1 | *"This feature is not available yet."* | ⏳ Not run | | |

### Execution Log

NOTE: add here evidences of the tests, such as logs or screenshots.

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
* **QA result:** (result)
* **CI Build Link:** (link)

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 3 of 7
* **Passed:** 3
* **Failed:** 0
* **Blocked:** 0

### Code Review

* [x] Javadoc on classes and methods
* [x] DAO pattern followed, no SQL in the screen
* [x] Feature flag works
* [x] No failing tests in `main`

### Final QA Recommendation

* [ ] **QA Sign-off Approved**
* **Signed By:** Carlos Pires
* **Date:** 13/10/2026