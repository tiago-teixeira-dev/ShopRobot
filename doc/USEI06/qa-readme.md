# 🧪 QA & Test Documentation: [USEI06] Load and Search Indoor Features using a BST

* **User Story Reference:** [USEI06: Load and Search Indoor Features using a BST](./readme.md) (issue #117, sub-issues #164 to #169; QA #170)
* **Author (DEV):** Gonçalo Leite
* **QA Lead / Owner:** Tiago Teixeira
* **Target Environment:** JDK 21; the map file `JavaApp/data/export-norteshopping.geojson`. The search itself needs no database, but the back-office (`app-two`) only starts with Oracle XE running and the `DB_` variables set (NFR06).
* **Build / Release Version:** Sprint 2, `main` (last USEI06 code commit: `aab9c87`, #168)
* **QA Status:** ⏳ **PENDING.** Prepared by the DEV with the scope, the commands, the expected values and the test matrix. Execution, findings and sign-off are up to the QA owner.

---

## 🎯 QA Strategy & Scope

### In-Scope
* Only the eligible features are loaded: `indoor` = `room` or `area`, geometry `Polygon` or `MultiPolygon`, non-empty unique id (AC1).
* Data kept for each place: id, indoor, name, all levels, main level, amenity, shop, location [longitude, latitude, altitude] and every other property (AC2).
* Levels `"1"`, `"0;1"`, `"0-2"`, half levels, main level = lowest, altitude = 5 m × level (AC3).
* One balanced BST ordered by id, whatever the order of the file (AC4).
* Search by id, with a clear "not found" result (AC5).
* Point on surface: the location is inside the polygon, also for U-shaped rooms, holes and MultiPolygons (D7).
* Back-office option 8 and its feature flag `feature.indoorPlaces` (D11).
* Data-structure rules of the Sprint 2 statement (§7.2.2): own BST, built balanced.
* The report of the readme: operations, data structures and complexity.

### Out-of-Scope
* The searches of USEI07 to USEI10, which use this tree and this reader.
* The empirical study (timing): the DoD of #117 asks for it only if the forum confirms it for Sprint 2.
* `make`/build of the other modules, except that `mvn clean verify` passes.

---

## 🛠️ Test Environment & Setup

* **Build and unit tests**, from the `JavaApp` folder, with JDK 21:
  ```bash
  export JAVA_HOME=$(/usr/libexec/java_home -v 21)   # macOS; on Windows/Linux use your JDK 21
  mvn -B clean verify
  ```
* **Only the USEI06 tests:**
  ```bash
  mvn -B -pl shared-library test -Dtest='IndoorMapReaderTest,LevelParserTest,PointOnSurfaceTest,IndoorFeatureTreeTest'
  mvn -B -pl app-two -am test -Dtest='IndoorPlacesUITest,BackOfficeConsoleUITest' -Dsurefire.failIfNoSpecifiedTests=false
  ```
* **Run the back-office** (Oracle XE running, `DB_` variables set), **from the `JavaApp` folder**, so that `data/export-norteshopping.geojson` is found:
  ```bash
  mvn -pl app-two -am compile exec:java -Dexec.mainClass=com.example.apptwo.Main
  ```
  Then option **8**, Enter for the default map file, and one id per line; Enter alone goes back to the menu.
* **Feature flag off:** add `-Dfeature.indoorPlaces=false` to the command above.
* **Test data:** the NorteShopping map (591 features, 296 eligible). Ids used below:

  | Id | What it is |
  | :--- | :--- |
  | `way/1368168053` | Worten, `shop = electronics`, level 0, 27 properties (`addr:unit = Loja 112`) |
  | `way/1368388223` | the other Worten, level 0 (`addr:unit = Loja 515`) |
  | `relation/18846583` | toilets, `amenity = toilets`, no name |
  | `way/1368406560` | elevator, 7 levels `-2;-1;0;0.5;1;1.5;2` |
  | `way/1368109297` | O Boticário, `shop = perfumery` |
  | `way/999` | does not exist |

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1) | Load the real map | Functional | Back-office running | 1. Option 8 2. Enter | `Loaded 296 place(s) (rooms and areas) into a balanced BST of height 9.` and no `problem(s) found` | ⏳ To run | — | — |
| **TC-02** (AC1) | Only eligible features | Unit | — | 1. `IndoorMapReaderTest`: `loadsTheEligiblePlacesOfTheRealMap`, `leavesOutTheFeaturesThatAreNotEligible` | 296 from the real map; corridor, `indoor = yes`, `LineString`, empty id and missing id left out; `Polygon` and `MultiPolygon` kept | ⏳ To run | — | — |
| **TC-03** (AC1) | Repeated id and missing file | Unit | — | 1. `loadsARepeatedIdOnlyOnce`, `reportsAMissingFile` | The first of two features with the same id is kept and an error is reported; a missing file throws `MapReadException` | ⏳ To run | — | — |
| **TC-04** (AC2) | Data of a shop | Functional | TC-01 | 1. Enter `way/1368168053` | `Name: Worten`, `Shop: electronics`, `Amenity: -`, `Levels: 0 (main level 0)`, `Location: [..., ..., 0 m]`, `Properties (27):` with `addr:unit = Loja 112` | ⏳ To run | — | — |
| **TC-05** (AC2) | Amenity without a name | Functional | TC-01 | 1. Enter `relation/18846583` | `Name: -`, `Amenity: toilets`, `Shop: -` | ⏳ To run | — | — |
| **TC-06** (AC2, D7) | Location inside the area | Unit / Manual | — | 1. `PointOnSurfaceTest` (9) 2. `IndoorMapReaderTest.everyRealLocationIsInsideItsPolygon` 3. Optional: paste the location of TC-04 in geojson.io as a point | The point is inside the polygon for a square, U, L, triangle, hole and MultiPolygon, and for all 296 places of the map; on the map it falls inside the Worten shop | ⏳ To run | — | — |
| **TC-07** (AC3) | Place with several levels | Functional | TC-01 | 1. Enter `way/1368406560` | `Levels: -2, -1, 0, 0.5, 1, 1.5, 2 (main level -2)` and the location ends with `-10 m]` | ⏳ To run | — | — |
| **TC-08** (AC3) | Level formats | Unit | — | 1. `LevelParserTest` | `"1"`, `"-2"`, `"0.5"`, `" 1 ; 0 "`, `"0-2"`, `"-1-1"`, `"-3--1"`, `"-2;0-2;1"` normalised and sorted; 10 invalid values (`""`, `"abc"`, `"2-0"`, `"1;"`, ...) refused | ⏳ To run | — | — |
| **TC-09** (AC4) | Balanced whatever the order | Unit | — | 1. `IndoorFeatureTreeTest`: `isBalancedInAnyOrder`, `smallTreesAreBalanced`, `buildsTheTreeOfTheRealMap` | Sorted, reversed and shuffled lists give a balanced tree of minimum height ⌈log2(n+1)⌉; 0 to 16 places too; real map: 296 places, height 9 | ⏳ To run | — | — |
| **TC-10** (AC4) | Ordered by id, list not changed, repeated ids | Unit | — | 1. `keepsEveryPlaceOrderedById`, `doesNotChangeTheGivenList`, `refusesRepeatedIds` | In-order gives the ids in order; the given list is the same after the build; two places with the same id throw `IllegalArgumentException` | ⏳ To run | — | — |
| **TC-11** (AC5) | Search an existing id | Functional | TC-01 | 1. Enter `way/1368109297` 2. Enter `way/1368388223` | The two places are shown (O Boticário, `perfumery`; the second Worten); several searches before going back | ⏳ To run | — | — |
| **TC-12** (AC5) | Search an id that does not exist | Functional | TC-01 | 1. Enter `way/999` | `Place not found: way/999`, and the id is asked again | ⏳ To run | — | — |
| **TC-13** | Map file that does not exist | Functional | Back-office running | 1. Option 8 2. `nope.geojson` | `Error: File not found: nope.geojson` and back to the menu | ⏳ To run | — | — |
| **TC-14** (D11) | Feature flag off | Functional | — | 1. Run with `-Dfeature.indoorPlaces=false` 2. Option 8 | `This feature is not available yet.` | ⏳ To run | — | — |
| **TC-15** | Unit tests | Automated | — | 1. `mvn -B clean verify` | BUILD SUCCESS, 0 failures; `IndoorMapReaderTest` 19, `LevelParserTest` 18, `PointOnSurfaceTest` 9, `IndoorFeatureTreeTest` 10, `IndoorPlacesUITest` 7, `BackOfficeConsoleUITest` (2 for option 8) | ⏳ To run | — | — |
| **TC-16** (§7.2.2) | Data structures | Code Review | — | 1. Read `IndoorFeatureTree` 2. Compare with D9 and the report of the readme | Own BST with its own nodes, built once from the sorted list (middle as root), search by comparing ids from the root; no `TreeMap`, `HashMap` or library tree used for the search | ⏳ To run | — | — |
| **TC-17** | Report and diagram | Code Review | — | 1. Read "Report: Operations, Data Structures and Complexity" 2. Compare the complexity table with the code 3. Compare `sequence-diagram.svg` with option 8 | Each operation and its complexity match the code (`findById` O(log n), `build` O(n log n), ...); the diagram shows the real calls | ⏳ To run | — | — |

### Execution Log

> To fill by the QA owner, one entry per TC (what was run, the output seen, and anything different from the expected result).

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| — | To fill by the QA owner | | | | | |

**Known limitations (from the readme):**
* The tree does not change after it is built: no insert or remove; option 8 builds a new tree each time.
* Ids are compared alphabetically (`way/2` comes after `way/10`).
* The point on surface is computed in degrees (longitude, latitude); the conversion to metres is done by USEI09.
* Ranges of levels must be of whole levels (`"0.5-1.5"` is refused).

---

## 🤖 Unit Tests

* **Related App:** JavaApp (`shared-library`, `app-two`)
* **Related Code:** `GeoPoint`, `IndoorFeature`, `LevelParser`, `PointOnSurface`, `IndoorMapReader`, `MapReadResult`, `MapReadException`, `IndoorFeatureTree`, `IndoorPlacesUI`, `BackOfficeConsoleUI` (option 8)
* **Automated Tests:** `IndoorMapReaderTest` (19), `LevelParserTest` (18 runs), `PointOnSurfaceTest` (9), `IndoorFeatureTreeTest` (10), `IndoorPlacesUITest` (7), `BackOfficeConsoleUITest` (2 for option 8)
* **Execution:** `mvn -B clean verify` (JDK 21)
* **Author result:** BUILD SUCCESS, all the tests above passing (2026-11-12)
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
| AC1 - Load the eligible places only | ⏳ | TC-01, TC-02, TC-03 | |
| AC2 - Data kept for each place | ⏳ | TC-04, TC-05, TC-06 | |
| AC3 - Levels and altitude | ⏳ | TC-07, TC-08 | |
| AC4 - One balanced tree by id | ⏳ | TC-09, TC-10, TC-16 | |
| AC5 - Search by id | ⏳ | TC-11, TC-12 | |

### Code Review

* [ ] Javadoc on classes and public methods
* [ ] Own balanced BST, as asked by §7.2.2 (TC-16)
* [ ] Reader, levels, point on surface, tree and menu in separate classes (NFR04)
* [ ] No business rules in the UI: it only reads, calls the tree and prints
* [ ] Feature flag works (TC-14)
* [ ] Complexity of the readme matches the code (TC-17)
* [ ] Diagram in SVG matches the code (NFR05, TC-17)
* [ ] No failing tests in `main` (TC-15)

### Final QA Recommendation

> To fill by the QA owner.

* [ ] **QA Sign-off Approved**
* **Signed By:**
* **Date:**
