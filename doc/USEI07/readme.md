# [USEI07] Search Indoor Features by Name, Category and Level

- **Priority:** P1
- **Story Points:** L
- **Module / Component:** `ESINF`
- **Status:** Done (QA #177 by Gonçalo Leite: PASS WITH REMARKS, 22/11/2026; see [qa-readme.md](./qa-readme.md))

---

## 👤 User Story Description

**As a** Retailer Administrator,
**I want to** pick the places within a range of ids and search them by name, or by type of amenity or shop and optionally by level,
**So that** I can quickly find the places I am looking for.

**Source:** Project statement, §7.2.2, USEI07.

---

## 🚦 Definition of Ready (DoR)

- [x] **Clear User Story:** Story follows the standard *As a / I want to / So that* format.
- [x] **Acceptance Criteria Defined:** AC1 to AC5 agreed by the team.
- [x] **Dependencies Identified:** Depends on USEI06 (`IndoorFeature`, `IndoorFeatureTree`).
- [x] **Inputs/Outputs Mapped:** Required data fields and error states are documented below.
- [x] **Estimation Complete:** Size L, sub-issues #171 to #177.
- [x] **Small & Actionable:** Scoped to fit in Sprint 2.

---

## 💬 Customer Specifications & Clarifications

- From the tree of USEI06, the Retailer Administrator gives an inclusive range of ids and gets the places in that range.
- With those places the system builds at least two new search trees: one by name and one by amenity or shop type.
- The name tree finds places by their exact name or by the start of the name: "O Boticário" gives one place; "O " gives three ("O Boticário", "O Forno do Leitão do Zé" and "O Quiosque").
- The type tree finds places by amenity or shop type, optionally on one level, without caring about upper or lower case.
- Both trees point to the original places: their data and location are not copied.
- Several places can share a name; a place with both an amenity and a shop is found through either one; a place on several levels is found at each of them.

### Assumptions (to be confirmed)

- The id range uses the order of the USEI06 tree (`String.compareTo` of the ids, for example `way/1368168053`). Both limits are included.
- The name search is **case-sensitive** (the statement asks case-insensitive only for the type). A prefix search with the full name also returns the exact match.
- Places without a name are not in the name tree; places without an amenity and a shop are not in the type tree.
- The type is trimmed and compared in lower case (`Locale.ROOT`); the level is the normalised level of USEI06 (`0.0`, `1.0`, `-2.0`).

---

## ✅ Acceptance Criteria

- [x] **AC1 - Places within an id range:** Given I am a Retailer Administrator and the places loaded in USEI06, When I give an inclusive range of ids, Then I get all the places whose id is in that range.
- [x] **AC2 - New trees for the selected places:** Given I am a Retailer Administrator and I selected a range of ids, When the selection is done, Then at least two new search trees are built with only those places: one by name and one by amenity or shop type.
- [x] **AC3 - Search by name or start of name:** Given I am a Retailer Administrator, When I search by an exact name or by the start of a name, Then I get all the matching places (for example "O " gives "O Boticário", "O Forno do Leitão do Zé" and "O Quiosque").
- [x] **AC4 - Search by type, optionally by level:** Given I am a Retailer Administrator, When I search by an amenity or shop type, with or without a level, Then I get all the matching places, without caring about upper or lower case.
- [x] **AC5 - Same name, both types, several levels:** Given I am a Retailer Administrator and places with the same name, places with both an amenity and a shop, or places on several levels, When I search, Then each place is found by its name, by either of its types, and at each of its levels.

Verified by the DEV (see Validation) and by QA in #177 (Gonçalo Leite, PASS WITH REMARKS, 22/11/2026).

---

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | The id range is a range query on the USEI06 tree: `IndoorFeatureTree.inRange(fromId, toId)`, which skips the subtrees outside the range. | AC1 without going through every place: O(log n + k). |
| **D2** | One own generic balanced BST, `BalancedBst<K, V>`, used by both new trees. It is built once from the sorted keys, taking the middle key as the root of each subtree. | The statement asks for BSTs; the trees are built once and only searched, so a balanced build is enough (no rotations). |
| **D3** | Each node keeps **one key and a list of places** (`List<IndoorFeature>`). | Several places share a name or a type (AC5); the key stays unique in the tree. |
| **D4** | Name tree: key = name. Exact search = `get(name)`; prefix search = range from `prefix` to `prefix + '\uffff'`. | Every name that starts with the prefix is between those two keys, so the prefix is a range query: O(log k + m). |
| **D5** | Type tree: key = `TypeLevelKey(type in lower case, level)`, ordered by type and then by level. A place is added once for its amenity and once for its shop, at each of its levels (only once per key, if both have the same type). | AC4 with and without level in one tree; AC5 (both types, several levels). |
| **D6** | Type without level = range from `(type, -∞)` to `(type, +∞)`; type with level = `get((type, level))`. The result has no repeated places (`LinkedHashSet`: a place on two levels appears once). | One tree for both searches; no duplicates in the answer. |
| **D7** | The lists in the trees hold the **same `IndoorFeature` objects** of USEI06; nothing is copied. | The statement: the trees reference the original places. |
| **D8** | `IndoorFeatureSearch` checks the input, selects the range and builds both trees; it is the only class the UI calls. | No business logic in the UI. |
| **D9** | Feature flag `feature.indoorSearch` (`BackOfficeConsoleUI.SEARCH_FLAG`), read like the other options of the menu. Off: "This feature is not available yet." | Trunk-based development, no unfinished code active in `main`. |
| **D10** | Back-office **option 10**, "Search places by name or type in an id range (BST)". It uses the tree loaded by option 8 (`IndoorPlacesUI.places()`); without it, "Load the map first (option 8)." | Options 6 to 9 belong to USLP09, USLP08, USEI06 and USEI09. The statement asks to start from the tree of USEI06. |
| **D11** | The start of a name is **not trimmed**: "O " keeps its space. Ids, names and types are trimmed. | With the space trimmed, "O " would also find names like "Oásis". |

---

## 🛠️ Implementation

| Class | Module | Responsibility |
| :--- | :--- | :--- |
| `BalancedBst<K, V>` | `shared-library`, `com.example.indoor` | Own generic balanced BST: `build` (middle as root), `get`, `range`, `size`, `height`, `isBalanced`, `inOrder` (D2). |
| `IndoorFeatureTree` (USEI06) | `shared-library`, `com.example.indoor` | New method `inRange(fromId, toId)` (AC1, D1). |
| `IndoorNameTree` | `shared-library`, `com.example.indoor` | `BalancedBst<String, List<IndoorFeature>>`; `findByName`, `findByPrefix` (AC3, AC5, D3, D4). |
| `TypeLevelKey` | `shared-library`, `com.example.indoor` | Record (type in lower case, level), ordered by type then level (D5). |
| `IndoorTypeTree` | `shared-library`, `com.example.indoor` | `BalancedBst<TypeLevelKey, List<IndoorFeature>>`; `findByType(type)`, `findByType(type, level)` (AC4, AC5, D5, D6). |
| `IndoorFeatureSearch` | `shared-library`, `com.example.indoor` | `select(places, fromId, toId)` checks the input, selects the range and builds both trees (AC1, AC2, D8). |
| `IndoorSearchUI` | `app-two`, `com.example.apptwo.ui` | Asks the range, then 1 - by name, 2 - by start of name, 3 - by type (Enter for any level), 0 - back. Only reads and prints. |
| `BackOfficeConsoleUI` | `app-two`, `com.example.apptwo.ui` | Option 10 behind `feature.indoorSearch` (D9, D10). |

The `TreeMap` is only used to group and sort the entries before the build; the searches use only `BalancedBst`.

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USEI06:** `IndoorFeature`, `IndoorMapReader` and `IndoorFeatureTree` (#167, balanced tree by id), and option 8.

### Downstream Dependencies (Impacted by this story)
- **None** in Sprint 2.

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| `fromId`, `toId` | String | Yes | Console | `relation/0`, `way/9` (the whole map); `fromId` not after `toId` |
| `name` / `prefix` | String | Yes (name search) | Console | `O Boticário` / `O ` |
| `type` | String | Yes (type search) | Console | `restaurant`, `Clothes` (any case) |
| `level` | double | No | Console | `1`, `0.5`; Enter = any level |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| Selected places | `List<IndoorFeature>` | Console | "296 place(s) selected." |
| Search result | `List<IndoorFeature>` | Console | "3 place(s) found." and one line per place: `IndoorFeature.toString()` (id, indoor, name, levels, amenity, shop, location) |
| Messages | String | Console | "No places found.", "Invalid range: the first id is after the second.", "Invalid level.", "Load the map first (option 8).", "This feature is not available yet." |

### The provided map (whole range)

| Measure | Value |
| :--- | ---: |
| Places selected (`relation/0` to `way/9`) | 296 (first `relation/18846583`, last `way/1369366898`) |
| Different names / places with a name | 264 / 271 |
| Keys (type, level) of the type tree | 84 |
| Height of the name tree / type tree | 9 / 7 (minimum height, balanced) |
| "O " | 3 places |
| Same name | "Arcádia" (3), "Worten", "MEO", "NOS", "Guess" (2 each) |
| Amenity and shop | Starbucks (`cafe` and `coffee`) |
| `restaurant` / on level 0.5 | 36 / 15 |
| `clothes` / on level 1 | 71 / 52 |

---

## ⚠️ Edge Cases

- **No place in the id range:** empty selection, empty trees; every search returns "No places found."
- **`fromId` after `toId`:** "Invalid range: the first id is after the second."
- **Missing id, name or type:** a clear message, back to the search menu.
- **Same name for several places (AC5):** all of them are returned.
- **Place with amenity and shop (AC5):** found by either type.
- **Place on several levels (AC5):** found at each level; once when searching without level.
- **Type in any case:** `Clothes`, `CLOTHES` and `clothes` give the same result.
- **Level that is not a number:** "Invalid level."
- **Place without name / without type:** not in that tree; still in the selection.
- **Tree of USEI06 not loaded:** "Load the map first (option 8)."

---

## 🚧 Known Limitations

- **Id order is text order:** `way/99` comes after `way/100`; the range follows the order of the USEI06 tree.
- **Name search is case-sensitive:** "o boticário" does not find "O Boticário" (assumption).
- **The level must be typed as in the map:** `1` and `1.0` are the same, but there is no rounding (`1.2` does not find `1.25`).
- **Option 8 must be used first in the same session:** the tree is not kept after the application closes.
- **No establishment of the provided map is on several levels** (only elevators are): that case of AC5 is covered by the unit tests only.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC1) | Option 8, then option 10 with `relation/0` and `way/9` | "296 place(s) selected." |
| **TC-02** (AC1) | Option 10 with `way/1368109278` and `way/1368168060` | "66 place(s) selected." |
| **TC-03** (AC3) | Search the name `O Boticário` | 1 place, `way/1368109297` |
| **TC-04** (AC3) | Search the start `O ` | "O Boticário", "O Forno do Leitão do Zé" and "O Quiosque" |
| **TC-05** (AC4) | Type `restaurant`, any level | 36 places |
| **TC-06** (AC4) | Type `RESTAURANT` on level `0.5` | 15 places |
| **TC-07** (AC5) | Name `Arcádia`; type `cafe` and type `coffee` | 3 places; Starbucks found by both types |
| **TC-08** (D9) | Run with `-Dfeature.indoorSearch=false`, option 10 | "This feature is not available yet." |
| **TC-09** (D10) | Option 10 before option 8 | "Load the map first (option 8)." |

### Automated tests

| Test class | Tests |
| :--- | :--- |
| `BalancedBstTest` (7) | `getFindsEveryKey`, `getReturnsEmptyForMissingKey`, `rangeIncludesBothLimits`, `rangeReturnsKeysInOrder`, `rangeOutsideIsEmpty`, `isBalancedForAnySize` (0, 1, 2, 3, 7, 8, 100), `emptyTreeHasHeightZero` |
| `IndoorFeatureTreeTest` (3 new) | `AC1_rangeIncludesBothLimits`, `AC1_rangeOutsideIsEmpty`, `AC1_rangeGivesTheOriginalPlaces` |
| `IndoorNameTreeTest` (6) | `AC3_exactNameFindsOnePlace`, `AC3_prefixFindsEveryMatch`, `AC3_unknownNameIsEmpty`, `AC5_sameNameReturnsEveryPlace`, `placesWithoutNameAreSkipped`, `treeIsBalanced` |
| `TypeLevelKeyTest` (2) | `typeIsTrimmedAndLowerCase`, `orderIsTypeThenLevel` |
| `IndoorTypeTreeTest` (8) | `AC4_typeOnAnyLevel`, `AC4_typeOnOneLevel`, `AC4_caseIsIgnored`, `AC5_amenityAndShopBothFound`, `AC5_placeFoundAtEachLevel`, `AC5_noRepeatedPlaceWithoutLevel`, `nonEstablishmentsAreSkipped`, `treeIsBalanced` |
| `IndoorFeatureSearchTest` (4) | `AC1_selectsOnlyTheRange`, `AC2_treesHoldOnlySelectedPlaces`, `AC2_treesReferenceTheOriginalPlaces` (same objects), `invalidInputIsRefused` |
| `IndoorSearchUITest` (6, `app-two`) | `searchByNameShowsPlaces`, `searchByStartOfNameShowsPlaces`, `searchByTypeOnOneLevel`, `emptyResultShowsMessage`, `invalidRangeShowsMessage`, `mapNotLoadedShowsMessage` |
| `BackOfficeConsoleUITest` (3 new, `app-two`) | `searchIsHiddenWhenFlagIsOff`, `option10WithoutMapAsksToLoadIt`, `option10SearchesTheLoadedMap` |

39 tests, all passing on 2026-11-18 (`mvn clean verify`, JDK 21). The functional tests TC-01, TC-03 to TC-06 were also run in the back-office.

### How to run

From the `JavaApp` folder:

```
mvn clean verify
mvn -pl app-two -am compile exec:java -Dexec.mainClass=com.example.apptwo.Main
```

Then option 8 (Enter for the default map, Enter again to go back), and option 10.

---

## 📊 Operations and Complexity

n = places in the USEI06 tree, k = places selected, t = entries of the type tree (one per type and level of each establishment, t ≤ 2 × levels × k), m = places returned.

| Operation | Time | Space | Notes |
| :--- | :---: | :---: | :--- |
| `IndoorFeatureTree.inRange` (AC1) | O(log n + k) | O(k) | Goes down only to the subtrees that can have ids in the range |
| `BalancedBst.build` | O(e) | O(e) | e entries already sorted; each one becomes one node |
| `BalancedBst.get` | O(log e) | O(1) | Iterative, from the root |
| `BalancedBst.range` | O(log e + r) | O(r) | r keys in the range |
| `BalancedBst.size` | O(1) | O(1) | Kept when the tree is built |
| `BalancedBst.height`, `isBalanced`, `inOrder` | O(e) | O(log e) / O(log e) / O(e) | One traversal each (used by the tests) |
| `TypeLevelKey.of`, `compareTo` | O(1) | O(1) | Trim, lower case and comparison of a short type |
| `IndoorNameTree.build` | O(k log k) | O(k) | `TreeMap` groups and sorts the names, then `BalancedBst.build` |
| `findByName` | O(log k + m) | O(m) | `get` and a copy of the list |
| `findByPrefix` | O(log k + m) | O(m) | `range(prefix, prefix + '\uffff')` |
| `IndoorTypeTree.build` | O(t log t) | O(t) | `TreeMap` of the (type, level) keys, then `BalancedBst.build` |
| `findByType(type, level)` | O(log t + m) | O(m) | `get` of one key |
| `findByType(type)` | O(log t + m) | O(m) | `range` of all the levels of the type; `LinkedHashSet` removes the repetitions in O(1) each |
| `IndoorFeatureSearch.select` | O(log n + k log k + t log t) | O(k + t) | `inRange` and both builds |
| `IndoorFeatureSearch.findByName`, `findByPrefix`, `findByType` | as the tree methods | O(m) | Check the input and call the tree |

The complexity of each method is also written in its Javadoc.

- **Balanced BST (own class):** search and range in O(log + m) with the minimum height (9 for the 264 names of the map, 7 for its 84 type keys); built once, so no rotations are needed.
- **List of places per key:** keeps several places under one name or type without repeating keys.
- **Composite key (type, level):** one tree answers the search with and without level.
- **`TreeMap` only before the build:** groups and sorts the entries; it is never used to search.

The full report (empirical study with the medium and large datasets) is only done if the forum confirms it for Sprint 2.

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USEI07 Search indoor features by name, category and level](./qa-readme.md)

---

## 🧩 Related Modules & Classes

- **USEI06 (`shared-library`):** `IndoorFeature`, `IndoorFeatureTree` (new method `inRange`), `IndoorMapReader`
- **New (`shared-library`, `com.example.indoor`):** `BalancedBst`, `IndoorNameTree`, `TypeLevelKey`, `IndoorTypeTree`, `IndoorFeatureSearch`
- **UI (`app-two`):** `IndoorSearchUI` (new), `BackOfficeConsoleUI` (option 10, `SEARCH_FLAG`)
- **Tests:** `BalancedBstTest`, `IndoorFeatureTreeTest`, `IndoorNameTreeTest`, `TypeLevelKeyTest`, `IndoorTypeTreeTest`, `IndoorFeatureSearchTest`, `IndoorSearchUITest`, `BackOfficeConsoleUITest`

---

## 🔄 Sequence Diagram

![Sequence diagram](sequence-diagram.svg)

(Source: `sequence-diagram.puml`)

Every arrow is a call in the current code, for option 10: the selection of the range, the build of both trees and the searches.

---

## 🤖 Generative AI Use

- **Tool:** Claude, used as support for the documentation and the design.

---

## 🏁 Definition of Done (DoD)

- [x] Acceptance Criteria verified by someone other than the author (`doc/USEI07/qa-readme.md`, #177)
- [x] Javadoc and unit tests (TDD) written and passing (`mvn clean verify`)
- [x] Unfinished code behind a feature flag, no failing tests in `main`
- [x] `doc/USEI07/readme.md` and `qa-readme.md` complete, with diagrams (.puml + SVG)
- [x] Assigned Work table in `doc/readme.md` updated (DEV and QA)
- [x] Available from the back-office menu (option 10)
- [x] Data-structure rules of the Sprint 2 statement followed (§7.2.2)
- [x] Operations and complexity noted in the readme; full report (empirical study with the medium and large datasets) only if the forum confirms it for Sprint 2
- [x] Images and figures in SVG (NFR05)