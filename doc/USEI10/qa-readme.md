# 🧪 QA & Test Documentation: [USEI10] Find the Nearest Amenity or Shop of a Specific Type

* **User Story Reference:** [USEI10: Find the Nearest Amenity or Shop of a Specific Type](./readme.md) (issue #121, sub-issues #192 to #196; QA #197)
* **Author (DEV):** Tiago Teixeira
* **QA Lead / Owner:** —
* **Target Environment:** JDK 21; the map file `JavaApp/data/export-norteshopping.geojson`. The search needs no database, but the back-office (`app-two`) only starts with Oracle XE running and the `DB_` variables set (NFR06).
* **Build / Release Version:** Sprint 2, `main` (to fill: commit tested)
* **QA Status:** ⏳ **PENDING.** Prepared by the DEV with the scope, the commands, the expected values and the test matrix. Execution, findings and sign-off are up to the QA owner.

---

## 🎯 QA Strategy & Scope

### In-Scope
* Only establishments (rooms and areas with an amenity or a shop) are searched, one point per level (AC1).
* Places on several levels and places at the same point; the result is the original place (AC2).
* Search criteria: position [longitude, latitude, altitude], type and category (AC3).
* Nearest place on any level, with the same 3D distance (AC4).
* Exact type, upper and lower case count (AC5).
* Empty result when there is no place of the type, nothing changed (AC6).
* Back-office option 11, its feature flag `feature.nearestPlace` and the message when the map is not loaded (D9, D10).
* Data-structure rules of §7.2.2: the 3D tree of USEI09 is reused, the nearest search skips branches.
* The complexity table of the readme.

### Out-of-Scope
* Loading the map (USEI06) and the build of the 3D tree (USEI09, already verified).
* The empirical study (only if the forum confirms it for Sprint 2).

---

## 🛠️ Test Environment & Setup

* **Build and unit tests**, from the `JavaApp` folder, with JDK 21:
  ```bash
  mvn -B clean verify
  ```
* **Only the USEI10 tests:**
  ```bash
  mvn -B -pl shared-library test -Dtest='IndoorNearestSearchTest,IndoorKdTreeTest'
  mvn -B -pl app-two -am test -Dtest='NearestPlaceUITest,BackOfficeConsoleUITest' -Dsurefire.failIfNoSpecifiedTests=false
  ```
* **Run the back-office** (Oracle XE running, `DB_` variables set), from the `JavaApp` folder:
  ```bash
  mvn -pl app-two -am compile exec:java -Dexec.mainClass=com.example.apptwo.Main
  ```
  Then option **8**, Enter for the default map, Enter again to go back to the menu, and option **11**. Option 11 asks, in this order: the type, the category (1 amenity, 2 shop, 3 both) and the position as three numbers separated by spaces (longitude, latitude, altitude in metres: level 0 = 0, level 1 = 5).
* **Feature flag off:** add `-Dfeature.nearestPlace=false` to the command above.
* **Position used below:** `-8.6555 41.1805 0` (level 0).
* **Places of the map used below:**

  | Place | Id | Amenity / shop | Level |
    | :--- | :--- | :--- | :--- |
  | Malandrinho do Pombal | `way/1368433642` | amenity `restaurant` | 1 |
  | Farmácia Ferreira da Silva | `way/1368168058` | amenity `pharmacy` (the only one) | 0 |
  | Starbucks | `way/1368423127` | amenity `cafe`, shop `coffee` | 1 |
  | Nespresso | `way/1368168050` | shop `coffee` | 0 |

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1) | Only establishments in the tree | Functional | Option 8 done | 1. Option 11 | `Loaded 278 establishment point(s) in a balanced 3D tree.` | ⏳ To run | — | — |
| **TC-02** (AC1) | Establishments unit test | Unit | — | `IndoorNearestSearchTest.AC1_onlyEstablishmentsAreSearched` | 9 points: 8 establishments, one on 2 levels; the corridor is not there | ⏳ To run | — | — |
| **TC-03** (AC3, AC4) | Nearest restaurant, on another level | Functional | TC-01 | 1. `restaurant` 2. `1` 3. `-8.6555 41.1805 0` | `Nearest: way/1368433642 ... Malandrinho do Pombal ...`, `at the level of altitude 5 m, 31.26 m away` | ⏳ To run | — | — |
| **TC-04** (AC3) | Category amenity | Functional | TC-01 | 1. `pharmacy` 2. `1` 3. `-8.6555 41.1805 0` | Farmácia Ferreira da Silva (`way/1368168058`), altitude 0 m | ⏳ To run | — | — |
| **TC-05** (AC3) | Category shop does not look at the amenity | Functional | TC-01 | 1. `pharmacy` 2. `2` 3. `-8.6555 41.1805 0` | `No place of type pharmacy found.` | ⏳ To run | — | — |
| **TC-06** (AC3) | Category both | Functional | TC-01 | 1. `coffee` 2. `1`, then again with `3`, same position | With `1`: `No place of type coffee found.`; with `3`: Starbucks or Nespresso (both have shop `coffee`) | ⏳ To run | — | — |
| **TC-07** (AC4) | 3D distance on any level | Unit | — | `IndoorNearestSearchTest.AC4_nearestOnAnyLevel` | The cafe upstairs (5 m) wins over the one on the same level (8.4 m) | ⏳ To run | — | — |
| **TC-08** (AC2) | Place on several levels, original place | Unit | — | `IndoorNearestSearchTest.AC2_placeFoundAtEachLevel` | The level closest to the customer, same object (`assertSame`) | ⏳ To run | — | — |
| **TC-09** (AC2) | Places at the same point | Unit | — | `IndoorNearestSearchTest.AC2_samePointGivesTheSmallestId` | The one with the smallest id | ⏳ To run | — | — |
| **TC-10** (AC5) | Exact type | Functional | TC-01 | 1. `Restaurant` 2. `1` 3. `-8.6555 41.1805 0` | `No place of type Restaurant found.` | ⏳ To run | — | — |
| **TC-11** (AC6) | Type that no place has | Functional | TC-01 | 1. `spa` 2. `3` 3. `-8.6555 41.1805 0` | `No place of type spa found.`; a new search still works | ⏳ To run | — | — |
| **TC-12** (AC6) | Tree not changed | Unit | — | `IndoorNearestSearchTest.AC6_nothingFound` | Empty result; size and nodes of the tree unchanged | ⏳ To run | — | — |
| **TC-13** | Invalid category | Functional | TC-01 | 1. `restaurant` 2. `4` | `Invalid category: choose 1, 2 or 3.`; asks the type again | ⏳ To run | — | — |
| **TC-14** | Invalid position | Functional | TC-01 | 1. `restaurant` 2. `1` 3. `abc`, then `-8.6555 41.1805` | `Invalid position: type longitude, latitude and altitude in metres, separated by spaces.` both times | ⏳ To run | — | — |
| **TC-15** | Back to the menu | Functional | TC-01 | 1. Enter at the type | The back-office menu is shown | ⏳ To run | — | — |
| **TC-16** (D9) | Map not loaded | Functional | Back-office just started | 1. Option 11 | `Load the map first (option 8).` | ⏳ To run | — | — |
| **TC-17** (D10) | Feature flag off | Functional | — | 1. Run with `-Dfeature.nearestPlace=false` 2. Option 11 | `This feature is not available yet.` | ⏳ To run | — | — |
| **TC-18** | Unit tests | Automated | — | 1. `mvn -B clean verify` | BUILD SUCCESS, 0 failures; the 19 USEI10 tests of the readme and the 17 of `IndoorKdTreeTest` pass | ⏳ To run | — | — |
| **TC-19** (§7.2.2) | Data structure and pruning | Code Review | — | 1. Read `IndoorKdTree.nearest` and `squaredDistance` | Reuses the USEI09 tree; side of the target first, other side only if `diff² <= best²`; squared distance compared, no square root during the search | ⏳ To run | — | — |
| **TC-20** | Complexity and diagram | Code Review | — | 1. Compare the complexity table of the readme with the code 2. Compare `sequence-diagram.svg` with option 11 | They match the code | ⏳ To run | — | — |

### Execution Log

> To fill by the QA owner, one entry per TC (what was run, the output seen, and anything different from the expected result).

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| — | To fill by the QA owner | | | | | |

**Known limitations (from the readme):**
* Straight-line distance: walls, stairs and lifts are not considered.
* A rare or missing type makes the search close to O(n).
* On a tie only the place with the smallest id is shown.
* Option 8 must be used first in the same session.

---

## 🤖 Unit Tests

* **Related App:** JavaApp (`shared-library`, `app-two`)
* **Related Code:** `PlaceCategory`, `NearestPlace`, `IndoorKdTree.nearest`, `IndoorNearestSearch`, `NearestPlaceUI`, `BackOfficeConsoleUI` (option 11)
* **Automated Tests:** `IndoorNearestSearchTest` (8), `NearestPlaceUITest` (8), `BackOfficeConsoleUITest` (3 new); `IndoorKdTreeTest` (17, USEI09) still passing
* **Execution:** `mvn -B clean verify` (JDK 21)
* **Author result:** all the tests above passing (2026-11-19)
* **QA result:** to fill by the QA owner

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** —
* **Passed:** —
* **Failed:** —
* **Blocked:** —

**Verdict per acceptance criterion** (to fill)

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Establishments only | ⏳ | TC-01, TC-02 | |
| AC2 - Several levels and shared points | ⏳ | TC-08, TC-09 | |
| AC3 - Search criteria | ⏳ | TC-03, TC-04, TC-05, TC-06 | |
| AC4 - Nearest on any level | ⏳ | TC-03, TC-07 | |
| AC5 - Exact type | ⏳ | TC-10 | |
| AC6 - Nothing found | ⏳ | TC-11, TC-12 | |

### Code Review

* [ ] Javadoc on classes and public methods, with the complexity
* [ ] The 3D tree of USEI09 is reused, no second tree (TC-19)
* [ ] The result points to the original place, nothing is copied
* [ ] No business rules in the UI: it only reads, calls `IndoorNearestSearch` and prints
* [ ] Feature flag works (TC-17)
* [ ] Complexity of the readme matches the code (TC-20)
* [ ] Diagram in SVG matches the code (NFR05, TC-20)
* [ ] No failing tests in `main` (TC-18)

### Final QA Recommendation

> To fill by the QA owner.

* [ ] **QA Sign-off Approved**
* **Signed By:**
* **Date:**