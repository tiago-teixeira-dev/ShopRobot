# 🧪 QA & Test Documentation: [USEI07] Search Indoor Features by Name, Category and Level

* **User Story Reference:** [USEI07: Search Indoor Features by Name, Category and Level](./readme.md) (issue #118, sub-issues #171 to #176; QA #177)
* **Author (DEV):** Tiago Teixeira
* **QA Lead / Owner:** —
* **Target Environment:** JDK 21; the map file `JavaApp/data/export-norteshopping.geojson`. The search needs no database, but the back-office (`app-two`) only starts with Oracle XE running and the `DB_` variables set (NFR06).
* **Build / Release Version:** Sprint 2, `main` (to fill: commit tested)
* **QA Status:** ⏳ **PENDING.** Prepared by the DEV with the scope, the commands, the expected values and the test matrix. Execution, findings and sign-off are up to the QA owner.

---

## 🎯 QA Strategy & Scope

### In-Scope
* Selection of the places of an inclusive id range from the tree of USEI06 (AC1).
* Two new trees with only the selected places: by name and by amenity or shop type (AC2).
* Search by exact name and by start of name (AC3).
* Search by type with and without level, in any case (AC4).
* Same name, both types, several levels (AC5).
* Back-office option 10, its feature flag `feature.indoorSearch` and the message when the map is not loaded (D9, D10).
* Data-structure rules of §7.2.2: own balanced BST, the trees reference the original places.
* The complexity table of the readme.

### Out-of-Scope
* Loading the map and the tree by id (USEI06, already verified in #170).
* The empirical study (only if the forum confirms it for Sprint 2).

---

## 🛠️ Test Environment & Setup

* **Build and unit tests**, from the `JavaApp` folder, with JDK 21:
  ```bash
  mvn -B clean verify
  ```
* **Only the USEI07 tests:**
  ```bash
  mvn -B -pl shared-library test -Dtest='BalancedBstTest,IndoorFeatureTreeTest,IndoorNameTreeTest,TypeLevelKeyTest,IndoorTypeTreeTest,IndoorFeatureSearchTest'
  mvn -B -pl app-two -am test -Dtest='IndoorSearchUITest,BackOfficeConsoleUITest' -Dsurefire.failIfNoSpecifiedTests=false
  ```
* **Run the back-office** (Oracle XE running, `DB_` variables set), from the `JavaApp` folder:
  ```bash
  mvn -pl app-two -am compile exec:java -Dexec.mainClass=com.example.apptwo.Main
  ```
  Then option **8**, Enter for the default map, Enter again to go back to the menu, and option **10**. In the search menu, type the **number** of the option first (1, 2 or 3), then the text.
* **Feature flag off:** add `-Dfeature.indoorSearch=false` to the command above.
* **Ranges used below:**

  | Range | Places |
    | :--- | :--- |
  | `relation/0` to `way/9` | the whole map: 296 |
  | `way/1368109278` to `way/1368168060` | 66 (mostly clothes and jewelry, no restaurant) |

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1) | Whole map selected | Functional | Option 8 done | 1. Option 10 2. `relation/0` 3. `way/9` | `296 place(s) selected.` | ⏳ To run | — | — |
| **TC-02** (AC1) | Part of the map, limits included | Functional | Option 8 done | 1. Option 10 2. `way/1368109278` 3. `way/1368168060` | `66 place(s) selected.` | ⏳ To run | — | — |
| **TC-03** (AC1) | Range unit tests | Unit | — | `IndoorFeatureTreeTest`: `AC1_rangeIncludesBothLimits`, `AC1_rangeOutsideIsEmpty`, `AC1_rangeGivesTheOriginalPlaces`; `IndoorFeatureSearchTest.AC1_selectsOnlyTheRange` | Limits included, empty outside, same objects | ⏳ To run | — | — |
| **TC-04** (AC2) | Trees with only the selected places | Unit / Functional | TC-02 | 1. `IndoorFeatureSearchTest.AC2_*` 2. In TC-02, search the name `O Forno do Leitão do Zé` | Only the selected places are found; `No places found.` (it is outside the range) | ⏳ To run | — | — |
| **TC-05** (AC3) | Exact name | Functional | TC-01 | 1. `1` 2. `O Boticário` | `1 place(s) found.`, `way/1368109297` | ⏳ To run | — | — |
| **TC-06** (AC3) | Start of name | Functional | TC-01 | 1. `2` 2. `O ` (letter O and a space) | `3 place(s) found.`: O Boticário, O Forno do Leitão do Zé, O Quiosque | ⏳ To run | — | — |
| **TC-07** (AC4) | Type on any level | Functional | TC-01 | 1. `3` 2. `restaurant` 3. Enter | `36 place(s) found.` | ⏳ To run | — | — |
| **TC-08** (AC4) | Type on one level, any case | Functional | TC-01 | 1. `3` 2. `RESTAURANT` 3. `0.5` | `15 place(s) found.` | ⏳ To run | — | — |
| **TC-09** (AC4) | Clothes on level 1 | Functional | TC-01 | 1. `3` 2. `Clothes` 3. `1` | `52 place(s) found.` | ⏳ To run | — | — |
| **TC-10** (AC5) | Same name | Functional | TC-01 | 1. `1` 2. `Arcádia` | `3 place(s) found.` | ⏳ To run | — | — |
| **TC-11** (AC5) | Amenity and shop | Functional | TC-01 | 1. `3` `cafe` Enter 2. `3` `coffee` Enter | Starbucks (`way/1368423127`) in both results | ⏳ To run | — | — |
| **TC-12** (AC5) | Several levels | Unit | — | `IndoorTypeTreeTest`: `AC5_placeFoundAtEachLevel`, `AC5_noRepeatedPlaceWithoutLevel` | Found at each level, once without level (no establishment of the map is on several levels) | ⏳ To run | — | — |
| **TC-13** | Invalid range | Functional | Option 8 done | 1. Option 10 2. `way/9` 3. `relation/0` | `Invalid range: the first id is after the second.` | ⏳ To run | — | — |
| **TC-14** | Invalid level | Functional | TC-01 | 1. `3` 2. `restaurant` 3. `abc` | `Invalid level.` | ⏳ To run | — | — |
| **TC-15** (D10) | Map not loaded | Functional | Back-office just started | 1. Option 10 | `Load the map first (option 8).` | ⏳ To run | — | — |
| **TC-16** (D9) | Feature flag off | Functional | — | 1. Run with `-Dfeature.indoorSearch=false` 2. Option 10 | `This feature is not available yet.` | ⏳ To run | — | — |
| **TC-17** | Unit tests | Automated | — | 1. `mvn -B clean verify` | BUILD SUCCESS, 0 failures; the 39 USEI07 tests of the readme pass | ⏳ To run | — | — |
| **TC-18** (§7.2.2) | Data structures | Code Review | — | 1. Read `BalancedBst`, `IndoorNameTree`, `IndoorTypeTree` | Own BST with its own nodes, built once from the sorted entries (middle as root); the `TreeMap` is only used before the build; the lists hold the original `IndoorFeature` objects | ⏳ To run | — | — |
| **TC-19** | Complexity and diagram | Code Review | — | 1. Compare the complexity table of the readme with the code 2. Compare `sequence-diagram.svg` with option 10 | They match the code | ⏳ To run | — | — |

### Execution Log

> To fill by the QA owner, one entry per TC (what was run, the output seen, and anything different from the expected result).

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| — | To fill by the QA owner | | | | | |

**Known limitations (from the readme):**
* Ids are compared as text (`way/99` after `way/100`).
* The name search is case-sensitive.
* The level must be typed as in the map (`1.2` does not find `1.25`).
* Option 8 must be used first in the same session.
* No establishment of the provided map is on several levels; that case is covered by the unit tests.

---

## 🤖 Unit Tests

* **Related App:** JavaApp (`shared-library`, `app-two`)
* **Related Code:** `BalancedBst`, `IndoorFeatureTree.inRange`, `IndoorNameTree`, `TypeLevelKey`, `IndoorTypeTree`, `IndoorFeatureSearch`, `IndoorSearchUI`, `BackOfficeConsoleUI` (option 10)
* **Automated Tests:** `BalancedBstTest` (7), `IndoorFeatureTreeTest` (3 new), `IndoorNameTreeTest` (6), `TypeLevelKeyTest` (2), `IndoorTypeTreeTest` (8), `IndoorFeatureSearchTest` (4), `IndoorSearchUITest` (6), `BackOfficeConsoleUITest` (3 new)
* **Execution:** `mvn -B clean verify` (JDK 21)
* **Author result:** all the tests above passing (2026-11-18)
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
| AC1 - Places within an id range | ⏳ | TC-01, TC-02, TC-03 | |
| AC2 - New trees for the selected places | ⏳ | TC-04, TC-18 | |
| AC3 - Search by name or start of name | ⏳ | TC-05, TC-06 | |
| AC4 - Search by type, optionally by level | ⏳ | TC-07, TC-08, TC-09 | |
| AC5 - Same name, both types, several levels | ⏳ | TC-10, TC-11, TC-12 | |

### Code Review

* [ ] Javadoc on classes and public methods
* [ ] Own balanced BST, as asked by §7.2.2 (TC-18)
* [ ] The trees reference the original places, nothing is copied
* [ ] No business rules in the UI: it only reads, calls `IndoorFeatureSearch` and prints
* [ ] Feature flag works (TC-16)
* [ ] Complexity of the readme matches the code (TC-19)
* [ ] Diagram in SVG matches the code (NFR05, TC-19)
* [ ] No failing tests in `main` (TC-17)

### Final QA Recommendation

> To fill by the QA owner.

* [ ] **QA Sign-off Approved**
* **Signed By:**
* **Date:**