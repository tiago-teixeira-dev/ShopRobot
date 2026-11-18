# 🧪 QA & Test Documentation: [USEI06] Load and Search Indoor Features using a BST

* **User Story Reference:** [USEI06: Load and Search Indoor Features using a BST](./readme.md) (issue #117, sub-issues #164 to #169; QA #170)
* **Author (DEV):** Gonçalo Leite
* **QA Lead / Owner:** Tiago Teixeira
* **Target Environment:** JDK 21 on Linux Mint; the map file `JavaApp/data/export-norteshopping.geojson`. The search itself needs no database, but the back-office (`app-two`) only starts with Oracle XE running and the `DB_` variables set (NFR06).
* **Build / Release Version:** Sprint 2, `main` (last USEI06 code commit: `aab9c87`, #168)
* **QA Status:** 🟢 **PASS WITH REMARKS.** All 17 test cases pass; one low-severity remark (QA-01), not blocking.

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
| **TC-01** (AC1) | Load the real map | Functional | Back-office running | 1. Option 8 2. Enter | `Loaded 296 place(s) (rooms and areas) into a balanced BST of height 9.` and no `problem(s) found` | 🟢 PASS | 2026-11-18 | — |
| **TC-02** (AC1) | Only eligible features | Unit | — | 1. `IndoorMapReaderTest`: `loadsTheEligiblePlacesOfTheRealMap`, `leavesOutTheFeaturesThatAreNotEligible` | 296 from the real map; corridor, `indoor = yes`, `LineString`, empty id and missing id left out; `Polygon` and `MultiPolygon` kept | 🟢 PASS | 2026-11-18 | — |
| **TC-03** (AC1) | Repeated id and missing file | Unit | — | 1. `loadsARepeatedIdOnlyOnce`, `reportsAMissingFile` | The first of two features with the same id is kept and an error is reported; a missing file throws `MapReadException` | 🟢 PASS | 2026-11-18 | — |
| **TC-04** (AC2) | Data of a shop | Functional | TC-01 | 1. Enter `way/1368168053` | `Name: Worten`, `Shop: electronics`, `Amenity: -`, `Levels: 0 (main level 0)`, `Location: [..., ..., 0 m]`, `Properties (27):` with `addr:unit = Loja 112` | 🟢 PASS | 2026-11-18 | — |
| **TC-05** (AC2) | Amenity without a name | Functional | TC-01 | 1. Enter `relation/18846583` | `Name: -`, `Amenity: toilets`, `Shop: -` | 🟢 PASS | 2026-11-18 | — |
| **TC-06** (AC2, D7) | Location inside the area | Unit / Manual | — | 1. `PointOnSurfaceTest` (9) 2. `IndoorMapReaderTest.everyRealLocationIsInsideItsPolygon` | The point is inside the polygon for a square, U, L, triangle, hole and MultiPolygon, and for all 296 places of the map | 🟢 PASS | 2026-11-18 | — |
| **TC-07** (AC3) | Place with several levels | Functional | TC-01 | 1. Enter `way/1368406560` | `Levels: -2, -1, 0, 0.5, 1, 1.5, 2 (main level -2)` and the location ends with `-10 m]` | 🟢 PASS | 2026-11-18 | — |
| **TC-08** (AC3) | Level formats | Unit | — | 1. `LevelParserTest` | `"1"`, `"-2"`, `"0.5"`, `" 1 ; 0 "`, `"0-2"`, `"-1-1"`, `"-3--1"`, `"-2;0-2;1"` normalised and sorted; 10 invalid values (`""`, `"abc"`, `"2-0"`, `"1;"`, ...) refused | 🟡 REMARKS | 2026-11-18 | QA-01 |
| **TC-09** (AC4) | Balanced whatever the order | Unit | — | 1. `IndoorFeatureTreeTest`: `isBalancedInAnyOrder`, `smallTreesAreBalanced`, `buildsTheTreeOfTheRealMap` | Sorted, reversed and shuffled lists give a balanced tree of minimum height ⌈log2(n+1)⌉; 0 to 16 places too; real map: 296 places, height 9 | 🟢 PASS | 2026-11-18 | — |
| **TC-10** (AC4) | Ordered by id, list not changed, repeated ids | Unit | — | 1. `keepsEveryPlaceOrderedById`, `doesNotChangeTheGivenList`, `refusesRepeatedIds` | In-order gives the ids in order; the given list is the same after the build; two places with the same id throw `IllegalArgumentException` | 🟢 PASS | 2026-11-18 | — |
| **TC-11** (AC5) | Search an existing id | Functional | TC-01 | 1. Enter `way/1368109297` 2. Enter `way/1368388223` | The two places are shown (O Boticário, `perfumery`; the second Worten); several searches before going back | 🟢 PASS | 2026-11-18 | — |
| **TC-12** (AC5) | Search an id that does not exist | Functional | TC-01 | 1. Enter `way/999` | `Place not found: way/999`, and the id is asked again | 🟢 PASS | 2026-11-18 | — |
| **TC-13** | Map file that does not exist | Functional | Back-office running | 1. Option 8 2. `nope.geojson` | `Error: File not found: nope.geojson` and back to the menu | 🟢 PASS | 2026-11-18 | — |
| **TC-14** (D11) | Feature flag off | Functional | — | 1. Run with `-Dfeature.indoorPlaces=false` 2. Option 8 | `This feature is not available yet.` | 🟢 PASS | 2026-11-18 | — |
| **TC-15** | Unit tests | Automated | — | 1. `mvn -B clean verify` | BUILD SUCCESS, 0 failures | 🟢 PASS | 2026-11-18 | — |
| **TC-16** (§7.2.2) | Data structures | Code Review | — | 1. Read `IndoorFeatureTree` 2. Compare with D9 and the report of the readme | Own BST with its own nodes, built once from the sorted list (middle as root), search by comparing ids from the root; no `TreeMap`, `HashMap` or library tree used for the search | 🟢 PASS | 2026-11-18 | — |
| **TC-17** | Report and diagram | Code Review | — | 1. Read "Report: Operations, Data Structures and Complexity" 2. Compare the complexity table with the code 3. Compare `sequence-diagram.puml` with option 8 | Each operation and its complexity match the code; the diagram shows the real calls | 🟢 PASS | 2026-11-18 | — |

### Execution Log

* **TC-01:** option 8 with the default file printed `Loaded 296 place(s) (rooms and areas) into a balanced BST of height 9.`, with no problems reported.
* **TC-02, TC-03, TC-06, TC-08, TC-09, TC-10:** covered by the unit tests run in TC-15, all passing.
* **TC-04:** `way/1368168053` shows `Name: Worten`, `Shop: electronics`, `Amenity: -`, `Levels: 0 (main level 0)`, `Location: [-8.6544171, 41.1800354, 0 m]` and `Properties (27)`, with `addr:unit = Loja 112`.
* **TC-05:** `relation/18846583` shows `Name: -`, `Amenity: toilets`, `Shop: -`, `Location: [-8.6565026, 41.1800604, 0 m]`.
* **TC-07:** `way/1368406560` shows `Levels: -2, -1, 0, 0.5, 1, 1.5, 2 (main level -2)` and `Location: [-8.6545128, 41.1803073, -10 m]`.
* **TC-08:** all level formats behave as expected. Code review found QA-01 (see below).
* **TC-11:** `way/1368109297` (O Boticário, `perfumery`) and `way/1368388223` (Worten, `Loja 515`, 31 properties) shown one after the other; the same id searched twice gives the same place.
* **TC-12:** `way/999` gives `Place not found: way/999` and the id is asked again.
* **TC-13:** `nope.geojson` gives `Error: File not found: nope.geojson` and goes back to the menu.
* **TC-14:** with `-Dfeature.indoorPlaces=false`, option 8 shows `This feature is not available yet.`
* **TC-15:** `mvn -B clean verify`: `java-apps`, `shared-library`, `app-one`, `app-two` and `app-three` SUCCESS, BUILD SUCCESS.
* **TC-16:** `IndoorFeatureTree` has private nodes, is built once from the places sorted by id with the middle one as root, refuses repeated ids, and `findById` is iterative from the root. No library tree or map is used.
* **TC-17:** the complexity table matches the code (`build` O(n log n), `findById` O(log n), `height`, `isBalanced` and `inOrder` O(n)); the sequence diagram has the same calls as option 8 (`read`, `parse`, `ofPolygons`, `build`, `size`, `height`, `findById`).

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| QA-01 | `LevelParser` expands every level of a range with no limit, so a level such as `"0-1000000000"` would add a billion levels and run out of memory. The provided map has no ranges, so it does not happen with the real data. A maximum range could be refused with an error. | Low | Low | Open (remark, not blocking) | — | — |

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
* **QA result:** BUILD SUCCESS, 0 failures, on Linux Mint with JDK 21 (2026-11-18)

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 17
* **Passed:** 17 (TC-08 with remark QA-01)
* **Failed:** 0
* **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Load the eligible places only | 🟢 PASS | TC-01, TC-02, TC-03 | — |
| AC2 - Data kept for each place | 🟢 PASS | TC-04, TC-05, TC-06 | — |
| AC3 - Levels and altitude | 🟢 PASS | TC-07, TC-08 | QA-01 (range with no limit, low) |
| AC4 - One balanced tree by id | 🟢 PASS | TC-09, TC-10, TC-16 | — |
| AC5 - Search by id | 🟢 PASS | TC-11, TC-12 | — |

### Code Review

* [x] Javadoc on classes and public methods
* [x] Own balanced BST, as asked by §7.2.2 (TC-16)
* [x] Reader, levels, point on surface, tree and menu in separate classes (NFR04)
* [x] No business rules in the UI: it only reads, calls the tree and prints
* [x] Feature flag works (TC-14)
* [x] Complexity of the readme matches the code (TC-17)
* [x] Diagram in SVG matches the code (NFR05, TC-17)
* [x] No failing tests in `main` (TC-15)

### Final QA Recommendation

USEI06 meets AC1 to AC5. The tree is the team's own balanced BST, the real map loads with 296 places and height 9, and every search tested gives the complete place or a clear "not found". QA-01 is a low-severity remark on ranges with no limit; it does not happen with the provided map and does not block the story. **Approved.**

* [x] **QA Sign-off Approved**
* **Signed By:** Tiago Teixeira
* **Date:** 2026-11-18