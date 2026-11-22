# 🧪 QA & Test Documentation: [USEI07] Search Indoor Features by Name, Category and Level

* **User Story Reference:** [USEI07: Search Indoor Features by Name, Category and Level](./readme.md) (issue #118, sub-issues #171 to #176; QA #177)
* **Author (DEV):** Tiago Teixeira
* **QA Lead / Owner:** Gonçalo Leite
* **Target Environment:** macOS, JDK 21; the map file `JavaApp/data/export-norteshopping.geojson`. The search needs no database, but the back-office (`app-two`) only starts with Oracle XE running and the `DB_` variables set (NFR06): local Oracle XE 21c in Docker.
* **Build / Release Version:** Sprint 2, `main` at commit `4fb91e9`
* **QA Status:** 🟢 **PASS WITH REMARKS.** The five acceptance criteria are met: 19 test cases run on 2026-11-22, 19 passed (2 with remarks). Every value of the matrix was seen in the back-office. The remarks are low: the complexity of the type tree build is understated, and the type search asks the level before it says that the type is missing.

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
| **TC-01** (AC1) | Whole map selected | Functional | Option 8 done | 1. Option 10 2. `relation/0` 3. `way/9` | `296 place(s) selected.` | 🟢 PASS | 2026-11-22 | — |
| **TC-02** (AC1) | Part of the map, limits included | Functional | Option 8 done | 1. Option 10 2. `way/1368109278` 3. `way/1368168060` | `66 place(s) selected.` | 🟢 PASS | 2026-11-22 | — |
| **TC-03** (AC1) | Range unit tests | Unit | — | `IndoorFeatureTreeTest`: `AC1_rangeIncludesBothLimits`, `AC1_rangeOutsideIsEmpty`, `AC1_rangeGivesTheOriginalPlaces`; `IndoorFeatureSearchTest.AC1_selectsOnlyTheRange` | Limits included, empty outside, same objects | 🟢 PASS | 2026-11-22 | — |
| **TC-04** (AC2) | Trees with only the selected places | Unit / Functional | TC-02 | 1. `IndoorFeatureSearchTest.AC2_*` 2. In TC-02, search the name `O Forno do Leitão do Zé` | Only the selected places are found; `No places found.` (it is outside the range) | 🟢 PASS | 2026-11-22 | — |
| **TC-05** (AC3) | Exact name | Functional | TC-01 | 1. `1` 2. `O Boticário` | `1 place(s) found.`, `way/1368109297` | 🟢 PASS | 2026-11-22 | QA-04 |
| **TC-06** (AC3) | Start of name | Functional | TC-01 | 1. `2` 2. `O ` (letter O and a space) | `3 place(s) found.`: O Boticário, O Forno do Leitão do Zé, O Quiosque | 🟢 PASS | 2026-11-22 | — |
| **TC-07** (AC4) | Type on any level | Functional | TC-01 | 1. `3` 2. `restaurant` 3. Enter | `36 place(s) found.` | 🟢 PASS | 2026-11-22 | — |
| **TC-08** (AC4) | Type on one level, any case | Functional | TC-01 | 1. `3` 2. `RESTAURANT` 3. `0.5` | `15 place(s) found.` | 🟢 PASS | 2026-11-22 | — |
| **TC-09** (AC4) | Clothes on level 1 | Functional | TC-01 | 1. `3` 2. `Clothes` 3. `1` | `52 place(s) found.` | 🟢 PASS | 2026-11-22 | — |
| **TC-10** (AC5) | Same name | Functional | TC-01 | 1. `1` 2. `Arcádia` | `3 place(s) found.` | 🟢 PASS | 2026-11-22 | — |
| **TC-11** (AC5) | Amenity and shop | Functional | TC-01 | 1. `3` `cafe` Enter 2. `3` `coffee` Enter | Starbucks (`way/1368423127`) in both results | 🟢 PASS | 2026-11-22 | — |
| **TC-12** (AC5) | Several levels | Unit | — | `IndoorTypeTreeTest`: `AC5_placeFoundAtEachLevel`, `AC5_noRepeatedPlaceWithoutLevel` | Found at each level, once without level (no establishment of the map is on several levels) | 🟢 PASS | 2026-11-22 | QA-05 |
| **TC-13** | Invalid range | Functional | Option 8 done | 1. Option 10 2. `way/9` 3. `relation/0` | `Invalid range: the first id is after the second.` | 🟢 PASS | 2026-11-22 | — |
| **TC-14** | Invalid level | Functional | TC-01 | 1. `3` 2. `restaurant` 3. `abc` | `Invalid level.` | 🟢 PASS | 2026-11-22 | QA-02 |
| **TC-15** (D10) | Map not loaded | Functional | Back-office just started | 1. Option 10 | `Load the map first (option 8).` | 🟢 PASS | 2026-11-22 | — |
| **TC-16** (D9) | Feature flag off | Functional | — | 1. Run with `-Dfeature.indoorSearch=false` 2. Option 10 | `This feature is not available yet.` | 🟢 PASS | 2026-11-22 | — |
| **TC-17** | Unit tests | Automated | — | 1. `mvn -B clean verify` | BUILD SUCCESS, 0 failures; the 39 USEI07 tests of the readme pass | 🟢 PASS | 2026-11-22 | — |
| **TC-18** (§7.2.2) | Data structures | Code Review | — | 1. Read `BalancedBst`, `IndoorNameTree`, `IndoorTypeTree` | Own BST with its own nodes, built once from the sorted entries (middle as root); the `TreeMap` is only used before the build; the lists hold the original `IndoorFeature` objects | 🟡 REMARKS | 2026-11-22 | QA-01 |
| **TC-19** | Complexity and diagram | Code Review | — | 1. Compare the complexity table of the readme with the code 2. Compare `sequence-diagram.svg` with option 10 | They match the code | 🟡 REMARKS | 2026-11-22 | QA-01 |

### Execution Log

Run by the QA owner on 2026-11-22, from the `JavaApp` folder: `mvn -B clean verify`, then the back-office (`mvn -q -pl app-two exec:java`, after `mvn -q -pl shared-library install -DskipTests`), with all the inputs of the matrix typed in one session.

* **TC-15 (D10):** option 10 typed first, before option 8: `Load the map first (option 8).`
* **Option 8:** `Loaded 296 place(s) (rooms and areas) into a balanced BST of height 9.`
* **TC-13:** `way/9` and `relation/0`: `Invalid range: the first id is after the second.`
* **TC-02 (AC1):** `way/1368109278` to `way/1368168060`: `66 place(s) selected.`
* **TC-04 (AC2):** in that selection, the name `O Forno do Leitão do Zé` (`way/1368472364`, outside the range) gave `No places found.`, and the type `restaurant` also gave `No places found.` (the range has no restaurant). `IndoorFeatureSearchTest.AC2_treesHoldOnlySelectedPlaces` and `AC2_treesReferenceTheOriginalPlaces` pass.
* **TC-01 (AC1):** `relation/0` to `way/9`: `296 place(s) selected.`
* **TC-05 (AC3):** `O Boticário`: `1 place(s) found.`, `way/1368109297 | room | O Boticário | levels [0.0] | amenity null | shop perfumery | [-8.654911183607144, 41.1804834, 0.0]`.
* **TC-06 (AC3):** `O ` (with the space): `3 place(s) found.`: `way/1368109297` O Boticário, `way/1368472364` O Forno do Leitão do Zé, `way/1368464143` O Quiosque.
* **TC-07 (AC4):** `restaurant`, Enter: `36 place(s) found.` (15 on level 0.5, 16 on level 1, 1 on 1.25, 4 on 1.5), each place once.
* **TC-08 (AC4):** `RESTAURANT`, `0.5`: `15 place(s) found.`, from Guacamole (`way/1368472349`) to Italian Republic (`way/1368472367`).
* **TC-09 (AC4):** `Clothes`, `1`: `52 place(s) found.` (for example Massimo Dutti, Zara, both Guess shops).
* **TC-10 (AC5):** `Arcádia`: `3 place(s) found.`: `way/1368423119`, `way/1368427936`, `way/1368436008`.
* **TC-11 (AC5):** `cafe`: `9 place(s) found.` and `coffee`: `2 place(s) found.` (Nespresso and Starbucks); Starbucks (`way/1368423127`, `amenity cafe`, `shop coffee`) is in both results.
* **TC-12 (AC5):** `IndoorTypeTreeTest.AC5_placeFoundAtEachLevel` and `AC5_noRepeatedPlaceWithoutLevel` pass. No establishment of the map is on several levels, so this case has no functional check (QA-05).
* **TC-14:** `restaurant`, `abc`: `Invalid level.` Extra checks: an empty name gives `The name is required.`; an empty type gives `The type is required.`, but only after the level was asked (QA-02); a submenu option `7` gives `Invalid option! Please try again.`; the name `o boticário` gives `No places found.` (QA-04).
* **TC-16 (D9):** with `-Dfeature.indoorSearch=false`, option 10: `This feature is not available yet.`
* **TC-17 / TC-03:** `mvn -B clean verify`: BUILD SUCCESS, 0 failures (shared-library 488 tests, app-two 137 with 1 skipped as before). The 39 USEI07 tests pass: `BalancedBstTest` 7, `IndoorFeatureTreeTest` 13 (10 of USEI06 and the 3 of AC1), `IndoorNameTreeTest` 6, `TypeLevelKeyTest` 2, `IndoorTypeTreeTest` 8, `IndoorFeatureSearchTest` 4, `IndoorSearchUITest` 6, and the 3 option 10 tests of `BackOfficeConsoleUITest`.
* **TC-18 (§7.2.2):** `BalancedBst` is the team's own tree, with private nodes, built once from the sorted entries with the middle as the root; `get` is iterative and `range` skips the subtrees outside the limits. The `TreeMap` of `IndoorNameTree` and `IndoorTypeTree` only groups and sorts before `BalancedBst.build`; the searches never use it. The lists hold the same `IndoorFeature` objects of USEI06 (test `AC2_treesReferenceTheOriginalPlaces`). See QA-01 for the cost of the build.
* **TC-19:** the complexity table matches the code except the build of the type tree (QA-01). `sequence-diagram.puml` and its SVG show `IndoorSearchUI`, `IndoorFeatureSearch`, `inRange`, the build of the two trees and the searches of option 10, as in the code.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **QA-01** | The complexity of `IndoorTypeTree.build` is understated. The Javadoc and the readme say O(t log t), but `add` calls `places.contains(feature)` on the list of each key, which is O(L) for a list of L places, so the build is O(t log t + Σ L²) in the worst case. In the map the longest list is `clothes` on level 1 (52 places), so it is fast here, but the stated bound is not the real one. Files: `IndoorTypeTree.java:31` and `:55-59`, readme "Operations and Complexity". Suggestion: use a `LinkedHashSet` per key (O(1) `contains`), or write the real bound. | Low | P3 | Open | — | — |
| **QA-02** | In the type search, an empty type is reported only after the level was asked: `Type:` Enter, `Level (Enter for any level):` (the next input is read as the level), then `The type is required.` The result is correct, but the user types a level for nothing, and in a script the next line is taken as the level. File: `IndoorSearchUI.java:96-113`. Suggestion: check the type before asking the level. | Low | P4 | Open | — | — |
| **QA-03** | Process, not code: issue #177 (this QA) was closed on GitHub before the QA was run, while this file said PENDING and the readme says "QA pending". To be aligned with this report (status of the readme and the DoD box). | Low | P3 | Open | — | — |
| **QA-04** | Information, not a defect: the name search is case-sensitive (`o boticário` gives `No places found.`). The statement asks for case-insensitive search only for the classification, and the readme writes it as an assumption and a known limitation. | Info | — | Noted | — | — |
| **QA-05** | Information: no establishment of the provided map is on several levels (only the elevators, which have no amenity or shop), so "a place on several levels" of AC5 is covered by the unit tests only, as the readme says. | Info | — | Noted | — | — |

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
* **QA result:** BUILD SUCCESS on 2026-11-22 at `4fb91e9`, the 39 tests above pass, 0 failures

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 19
* **Passed:** 17
* **Passed with remarks:** 2 (TC-18, TC-19: QA-01)
* **Failed:** 0
* **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Places within an id range | 🟢 Met | TC-01, TC-02, TC-03, TC-13 | — |
| AC2 - New trees for the selected places | 🟢 Met | TC-04, TC-18 | QA-01 (documentation of the cost) |
| AC3 - Search by name or start of name | 🟢 Met | TC-05, TC-06 | QA-04 |
| AC4 - Search by type, optionally by level | 🟢 Met | TC-07, TC-08, TC-09, TC-14 | QA-02 |
| AC5 - Same name, both types, several levels | 🟢 Met (several levels: unit tests only) | TC-10, TC-11, TC-12 | QA-05 |

### Code Review

* [x] Javadoc on classes and public methods, with the complexity of each method
* [x] Own balanced BST, as asked by §7.2.2 (TC-18)
* [x] The trees reference the original places, nothing is copied
* [x] No business rules in the UI: it only reads, calls `IndoorFeatureSearch` and prints
* [x] Feature flag works (TC-16)
* [ ] Complexity of the readme matches the code (TC-19): the build of the type tree is understated (QA-01)
* [x] Diagram in SVG matches the code (NFR05, TC-19)
* [x] No failing tests in `main` (TC-17)

### Final QA Recommendation

> 🟢 **Pass with remarks.** The five acceptance criteria are met. From the tree of USEI06, option 10 selects the places of an inclusive id range (296 for the whole map, 66 for the range of the matrix), builds the tree by name and the tree by type and level with only those places, finds `O Boticário` and the three places that start with `O `, finds 36 restaurants on any level and 15 on level 0.5 whatever the case, finds the three Arcádia and finds Starbucks by `cafe` and by `coffee`. It refuses an invalid range and level, asks to load the map first and is hidden by its flag. The trees are the team's own balanced BST and reference the original places. The 39 tests pass. The remarks do not change the behaviour: the complexity of the type tree build (QA-01), the order of the inputs of the type search (QA-02) and the status of issue #177 (QA-03).

* [x] **QA Sign-off Approved**
* **Signed By:** Gonçalo Leite
* **Date:** 22-11-2026