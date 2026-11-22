# 🧪 QA & Test Documentation: [USEI08] Generate Amenity and Shop Statistics by Floor Level

* **User Story Reference:** [USEI08](./readme.md) (issue #119, QA sub-issue #184)
* **Author (DEV):** Carlos Pires
* **QA Lead / Owner:** João Teixeira
* **Target Environment:** JDK 21.0.8, Windows 11; the map `JavaApp/data/export-norteshopping.geojson`. The feature needs no database.
* **Commit under test:** `main` at `aac086b` (local working tree)
* **Date of the check:** 2026-11-22
* **QA Status:** 🟢 **PASSED** (two small remarks: QA-01 about the text, QA-02 a missing test of the flag)

---

## 🎯 QA Strategy & Scope

### In-Scope
* AC1 to AC5 of the readme: counts per level, category and type; balanced tree with the highest level first; one count; the summary of one level with the totals; the full ordered summary.
* Back-office option 11 and its flag `feature.floorStats`; the message when the map is not loaded.
* The numbers of the readme against the real map (84 counts, level 1: 32 amenities and 73 shops).
* Forum rules that touch the counts (decimal levels, case rules).

### Out-of-Scope
* The loading of the map and the BST of USEI06 (option 8, verified in USEI06).

---

## 🛠️ Test Environment & Setup

* **Build and unit tests**, from `JavaApp/`, JDK 21 and `DB_URL` empty:
  ```powershell
  $env:JAVA_HOME='C:\Users\jp3te\.jdks\ms-21.0.8'; $env:DB_URL=''
  mvn -B clean verify
  mvn -B -pl app-two -am test -Dtest='FloorCountUITest,BackOfficeConsoleUITest' -Dsurefire.failIfNoSpecifiedTests=false
  mvn -B -pl shared-library test -Dtest='FloorCountTreeTest,FloorCountTreeCountingTest,FloorCountTreeBuildTest'
  ```
* **Console:** the back-office `Main` needs Oracle XE to start (NFR06). The QA did not touch the database: the menu `BackOfficeConsoleUI` was run with the same constructor as its unit tests (no database) and the lines typed from a pipe. Typed lines of the main run: `8`, Enter, Enter (map loaded, back to the menu), `11`, then the options of the table.

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ Not run.

| Test ID | Title / Scenario | Type | Steps | Expected Result | Status | Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC2) | Counts and tree built | Console | `8`, Enter, Enter, `11` | `84 count(s) in a balanced BST of height 7.` (height 7 is the minimum for 84 nodes) | 🟢 PASS | 2026-11-22 | — |
| **TC-02** (AC3) | One count | Console | `1`, level `1`, `amenity`, `restaurant` | `Count: 16` | 🟢 PASS | 2026-11-22 | — |
| **TC-03** (AC3) | Case of the type | Console | `1`, level `1`, `amenity`, `Fast_food` | `Count: 0` (case-sensitive, D9) | 🟢 PASS | 2026-11-22 | — |
| **TC-04** (AC3) | Level that does not exist | Console | `1`, level `99`, `shop`, `clothes` | `Count: 0` (A5) | 🟢 PASS | 2026-11-22 | — |
| **TC-05** (AC3) | Level that is not a number | Console | `1`, level `abc` | `Invalid level.`; back to the options | 🟢 PASS | 2026-11-22 | — |
| **TC-06** (AC4) | Summary of one level | Console | `2`, level `1` | The 5 amenity and 14 shop counts of level 1, `Total amenity: 32`, `Total shop: 73` | 🟢 PASS | 2026-11-22 | — |
| **TC-07** (AC4) | Level without establishments | Console | `2`, level `7` | `No establishments on floor 7.0.` | 🟢 PASS | 2026-11-22 | — |
| **TC-08** (AC4) | Summary of a level that is not a number | Console | `2`, level `abc` | `Invalid level.` | 🟢 PASS | 2026-11-22 | — |
| **TC-09** (AC5) | Full summary, order | Console | `3` | First `2.0 | amenity | cinema | 1`, then `1.5`, `1.25`, `1.0`, `0.5`, `0.0`... the highest level first, then category and type | 🟢 PASS | 2026-11-22 | — |
| **TC-10** (AC1, A1, A2, A3) | Counting rules | Unit | `FloorCountTreeCountingTest` (4), `FloorCountTreeTest` (13) | Several levels counted on each one, amenity and shop of one place counted in both, a place with neither not counted | 🟢 PASS | 2026-11-22 | — |
| **TC-11** (AC5) | The places loaded are not changed | Unit | `FloorCountTreeTest` | The BST of USEI06 has the same places after the summary | 🟢 PASS | 2026-11-22 | — |
| **TC-12** | Option before option 8 | Automated | `FloorCountUITest` | `Load the map first (option 8).` | 🟢 PASS | 2026-11-22 | — |
| **TC-13** | Feature flag off | Console | Run with `-Dfeature.floorStats=false`, `8`, Enter, Enter, `11` | `This feature is not available yet.` | 🟡 PASS, no unit test | 2026-11-22 | QA-02 |
| **TC-14** | Unit tests | Automated | `mvn -B clean verify` | BUILD SUCCESS | 🟢 PASS | 2026-11-22 | — |
| **TC-15** | Forum, diagram, complexity | Review | Read the readme and the code | See *Review* below | 🟡 REMARKS | 2026-11-22 | QA-01 |

### Execution Log

* **TC-01 to TC-09:** run in one session on the real map. The output of TC-06 is the one in the readme (`amenity | cafe | 5`, `fast_food | 6`, `ice_cream | 2`, `restaurant | 16`, `toilets | 3`, 14 shop lines, `Total amenity: 32`, `Total shop: 73`). TC-09 prints 84 lines (counted) from `2.0 | amenity | cinema | 1` down to the lowest level, ordered by level (highest first), category and type.
* **TC-10 to TC-12:** read and run (see *Unit Tests*): `sameFloorCategoryAndTypeAddUp`, `placeWithAmenityAndShopCountsInBoth`, `a place with no amenity and no shop is not counted`, `originalTreeIsNotChanged`, and the `Load the map first (option 8).` test of `FloorCountUITest`.
* **TC-13:** run by hand with the flag off: `This feature is not available yet.`. There is **no** unit test for the flag of option 11 in `BackOfficeConsoleUITest` (QA-02).
* **TC-14:** `mvn -B clean verify` with `DB_URL` empty: BUILD SUCCESS; `shared-library` 488 tests, `app-one` 44, `app-two` 138 (1 skipped, `MainTest`, which only runs with Oracle), `app-three` 2; 0 failures.

---

## 🔎 Review

* **Forum (ESINF):** the readme says no answer is specific to USEI08. Checked the forum: right. The answers that touch it are followed: decimal levels are not rounded and are levels like the others (`d=7516`, 5/11, A4: the output shows `1.5`, `1.25`, `0.5`); case rules per search (`d=7427`, 31/10: case-sensitive, D9).
* **Sequence diagram and complexity:** present (`sequence-diagram.puml` and `.svg`); the operations in the readme match `FloorCountTree` (`from`, `countOf`, `floorReport`, `categoryTotal`, `inOrder`).
* **No heap and no library for the tree:** own `Node` classes and a `HashMap` only for counting (read in `FloorCountTree`).

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **QA-02** | No automated test for the feature flag of option 11 (`feature.floorStats`); the other options of the back-office have one. The flag works (TC-13). | Low | Low | Open | — | — |\n| **QA-01** | The level is shown with `.0` in the summaries (`1.0`, `2.0`) and without in the prompt (`Level: 1`). It is the format of the readme example, so it is not a defect; noted only so that the defence is not surprised. | Info | Low | Closed (no action) | — | — |

---

## 🤖 Unit Tests

* **Related App:** JavaApp (`shared-library`, `app-two`)
* **Related Code:** `FloorCount`, `FloorCountTree`, `FloorCountUI`, `BackOfficeConsoleUI` (option 11, `FLOOR_STATS_FLAG`)
* **Automated Tests:** `FloorCountTreeTest` (13), `FloorCountTreeCountingTest` (4), `FloorCountTreeBuildTest` (4), `FloorCountUITest` (6) = 27, as in the readme; plus the tests of option 11 in `BackOfficeConsoleUITest`
* **No `@Disabled`** test of USEI08 (`grep` of the whole `JavaApp`: none)
* **QA result:** 27 of 27 pass, 0 failures, 0 skipped

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 15 of 15
* **Passed:** 13 · **Remarks:** 2 (TC-13, TC-15) · **Failed:** 0 · **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Counting per level | 🟢 | TC-10 | |
| AC2 - Balanced tree, highest level first | 🟢 | TC-01, TC-09 | |
| AC3 - One count (or zero) | 🟢 | TC-02 to TC-05 | |
| AC4 - Summary of one level with totals | 🟢 | TC-06 to TC-08 | |
| AC5 - Full ordered summary, places not changed | 🟢 | TC-09, TC-11 | |

### Code Review

* [x] Javadoc on classes and public methods
* [x] No business rules in the UI: `FloorCountUI` reads, calls `FloorCountTree` and prints
* [x] The counts are kept in an own balanced BST (no heap, no library)
* [x] Feature flag `feature.floorStats` works (TC-13, by hand; no unit test, QA-02)
* [x] Diagram `.puml` + `.svg` present
* [x] No failing tests in `main` (TC-14)

### Final QA Recommendation

> USEI08 meets AC1 to AC5 on the real map: 84 counts in a balanced BST of height 7, the summary of level 1 with 32 amenities and 73 shops as in the readme, zero for what does not exist, and the full summary from the highest level to the lowest. Approved for release.

* [x] **QA Sign-off Approved**
* **Signed By:** João Teixeira
* **Date:** 2026-11-22
