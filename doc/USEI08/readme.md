# [USEI08] Generate Amenity and Shop Statistics by Floor Level

- **Priority:** P1
- **Story Points:** ~13.5h (sub-issues)
- **Issue:** #119 (sub-issues #178 to #184)
- **Module / Component:** `ESINF` (`shared-library`, package `com.example.indoor`; menu in `app-two`)
- **Status:** Done (QA #184 by João Teixeira: PASSED, 22/11/2026; see [qa-readme.md](./qa-readme.md))

---

## 👤 User Story Description

**As a** Retailer Administrator,
**I want** to see how many amenities and shops of each type there are on each level, from the highest level to the lowest,
**so that** I can quickly know what each level of the shopping centre offers.

Area: ESINF | Sprint: 2 | Depends on: USEI06 | Unblocks: none in Sprint 2

Using the rooms and areas loaded in USEI06, the system counts every amenity type and every shop type on every level of each place, without counting the same thing twice. The counts are kept in a new balanced search tree keyed by level, category (amenity or shop) and type, with the levels from the highest to the lowest. The administrator can ask for one count, for all the counts of one level with a total per category, or for the full summary in order. The tree of USEI06 is not changed.

**Source:** Project statement, USEI08 (§7.2.2).

---

## 🚦 Definition of Ready (DoR)

- [x] **Clear User Story:** written as *As a / I want / so that* (issue #119).
- [x] **Acceptance Criteria:** AC1 to AC5, each one testable.
- [x] **Upstream dependencies:** USEI06 done (`IndoorFeatureTree`, `IndoorFeature`, option 8 of the back-office).
- [x] **Inputs and outputs mapped:** the places of the USEI06 tree in; `FloorCount` and `FloorCountTree` out.
- [x] **Sub-issues created:** #178 to #184.
- [x] **Small and actionable:** fits in Sprint 2.

---

## 💬 Customer Specifications & Clarifications

From the statement (§7.2.2):

- The statistics come from the indoor features of the original BST (USEI06): only rooms and areas.
- They are grouped by floor level, category (amenity or shop) and type (for example `restaurant`, `cafe`, `clothes`).
- Each type is counted independently for every level of the feature, with no duplicate counts.
- The new BST is initially balanced, keyed by (level, category, type), keeps the count and orders the levels from the highest to the lowest.
- Amenity and shop values are trimmed and compared case-sensitively (rule of USEI06).

No forum answers specific to USEI08. Add here each answer, with its date.

### Assumptions (to be confirmed)

| ID | Assumption | Why |
| :--- | :--- | :--- |
| **A1** | A place on several levels counts once on **each** of its levels. | "counting each amenity and shop type independently for every associated floor level". |
| **A2** | A place with both an amenity and a shop counts once in **each** category. | Same sentence; USEI07 also makes such a place searchable by both. |
| **A3** | A place with no amenity and no shop (for example an elevator) is not counted. | Only establishments are counted (statement of USEI06). |
| **A4** | Half levels (`0.5`, `1.25`, `1.5`) are levels like the others. | USEI06 keeps them as `double` (its D4). |
| **A5** | A search with a level, category or type that does not exist gives 0, not an error. | AC3: "or zero if no match exists". |

---

## ✅ Acceptance Criteria

- [x] **AC1 - Counting per level:** Given the places loaded in USEI06, when the statistics are generated, then each amenity type and each shop type is counted once for each level of each place, with no duplicate counts.
- [x] **AC2 - Balanced tree from the highest level:** When the statistics are generated, then they are kept in a new balanced search tree keyed by level, category and type, with the levels from the highest to the lowest.
- [x] **AC3 - One count:** When I search by level, category and type, then I get the number of occurrences, or zero if there is none.
- [x] **AC4 - Summary of one level:** When I choose a level, then I see all the amenity and shop counts of that level, with the total per category.
- [x] **AC5 - Full ordered summary:** When I ask for the full summary, then I see all the counts ordered by level (highest first), category and type, and the places loaded in USEI06 are not changed.

> The boxes mean "implemented and covered by automated tests". The verification by someone other than the author is #184 ([qa-readme.md](./qa-readme.md)).

---

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | The counts are built in two steps: first counted and sorted (#179), then turned into the tree (#180). | Each step is tested on its own; the tree is built once and only searched. |
| **D2** | Counting uses a `HashMap` with the key `"level\|category\|type"`: an existing count gets `increment()`, a new one starts at 1. | O(1) average per place and level; the same idea as `TREE_WORDS` (ESINF PL), which adds one occurrence to an existing word. The map is only used while counting, never to search. |
| **D3** | `FloorCount` implements `Comparable`: level **descending**, then category (`amenity` before `shop`), then type, both in alphabetical order. | AC2 and AC5: the in-order traversal (left, node, right) must give the highest level first, so the highest level is the "smallest" key. |
| **D4** | Own balanced BST inside `FloorCountTree`, built from the sorted list: the middle count is the root, the left and right halves are its subtrees (recursive). No rotations. | Minimum height ⌈log2(k + 1)⌉ whatever the order of the map; same method as USEI06 (its D9). Nothing is inserted after the build, so AVL rotations are not needed. |
| **D5** | `countOf` builds a `FloorCount` with the wanted key and goes down from the root with the same `compareTo`. | One rule for the order of the tree and for the search; O(log k). |
| **D6** | `floorReport` is an in-order walk that only enters the sides that can still have counts of that level (pruning). | Visits O(log k + m) nodes instead of the whole tree; the counts come out already ordered by category and type. |
| **D7** | `categoryTotal` adds the counts of one category from `floorReport`. | AC4 without keeping extra totals in the tree. |
| **D8** | Back-office **option 11**, behind `feature.floorStats`. It uses the places of option 8 (`IndoorPlacesUI.places()`); without them, "Load the map first (option 8)." | Same map as USEI07 (option 10) and USEI10 (option 13), loaded once; no database. |
| **D9** | Category and type are trimmed but **not** changed to lower case. | The statement compares amenity and shop values case-sensitively. |

---

## 🛠️ Implementation

| Step | Sub-issue | Delivered | Commit |
| :--- | :--- | :--- | :--- |
| 1 | #178 | Acceptance tests first (TDD): `FloorCountTreeTest` (13 tests, disabled), `FloorCount` complete, `FloorCountTree` skeleton | `6e91722` |
| 2 | #179 | `countByFloor`: count with a `HashMap` and sort; `FloorCountTreeCountingTest` (4 tests) | `870d6dc` |
| 3 | #180 | Balanced BST from the middle of the sorted list: `Node`, `buildRange`, `size`, `height`, `isBalanced`; `FloorCountTreeBuildTest` (4 tests) | `5bd5346` |
| 4 | #181 | `countOf`, `floorReport`, `categoryTotal`, `inOrder`; the 13 acceptance tests enabled | `2b59f10` |
| 5 | #182 | Back-office option 11 (`FloorCountUI`) behind the flag; `FloorCountUITest` (6 tests) | `f601397` |
| 6 | #183 | This readme and the sequence diagram | — |
| 7 | #184 | QA review in `qa-readme.md` (someone other than the author) | — |

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USEI06:** `IndoorFeatureTree.inOrder()`, `IndoorFeature.getLevels()`, `getAmenity()`, `getShop()`, and option 8 of the back-office (`IndoorPlacesUI.places()`).

### Downstream Dependencies (Impacted by this story)
- None in Sprint 2.

---

## 📥 Input & Output Data

### Inputs

| Field | Type | Source | Example |
| :--- | :--- | :--- | :--- |
| places | `IndoorFeatureTree` | Option 8 (USEI06) | 296 rooms and areas of NorteShopping |
| level | `double` | Menu | `1`, `-2`, `0.5` |
| category | `String` | Menu | `amenity` or `shop` |
| type | `String` | Menu | `restaurant`, `clothes` |

### Outputs

| Field | Type | Example |
| :--- | :--- | :--- |
| tree | `FloorCountTree` | 84 counts, height 7 |
| one count | `int` | `16` for (1, amenity, restaurant) |
| report of a level | `List<FloorCount>` + totals | level 1: 19 counts, amenity 32, shop 73 |
| full summary | `List<FloorCount>` | 84 counts, from level 2 to level -4 |

### The provided map

| Level | Amenities | Shops | Counts (nodes) |
| ---: | ---: | ---: | ---: |
| 2 | 1 | 0 | 1 |
| 1.5 | 7 | 0 | 2 |
| 1.25 | 1 | 0 | 1 |
| 1 | 32 | 73 | 19 |
| 0.5 | 19 | 0 | 5 |
| 0 | 13 | 123 | 48 |
| -1 | 2 | 0 | 2 |
| -2 | 2 | 1 | 3 |
| -3 | 4 | 0 | 2 |
| -4 | 1 | 0 | 1 |
| **Total** | **82** | **197** | **84** |

Examples: (1, shop, clothes) = 52, (1, amenity, restaurant) = 16, (2, amenity, cinema) = 1.

### Console example (option 11)

```
Option: 11
84 count(s) in a balanced BST of height 7.

1 - Count of one type on one floor
2 - Report of one floor
3 - Full summary
0 - Back
Option: 1
Level: 1
Category (amenity or shop): amenity
Type: restaurant
Count: 16

Option: 2
Level: 1
amenity | cafe | 5
amenity | fast_food | 6
amenity | ice_cream | 2
amenity | restaurant | 16
...
shop | clothes | 52
...
Total amenity: 32
Total shop: 73

Option: 3
2.0 | amenity | cinema | 1
1.5 | amenity | fast_food | 3
1.5 | amenity | restaurant | 4
...
```

---

## ⚠️ Edge Cases

| Case | Behaviour |
| :--- | :--- |
| Option 11 before option 8 | `Load the map first (option 8).` |
| Place on two levels (`0;1`) | Counted on level 0 and on level 1 (A1) |
| Place with amenity and shop | Counted in both categories (A2) |
| Place with no amenity and no shop | Not counted (A3) |
| Type, level or category that does not exist | `Count: 0` (A5) |
| Type with another case (`Fast_food`) | `Count: 0` (D9) |
| Level with no establishments (`7`) | `No establishments on floor 7.0.`; totals 0 |
| Level that is not a number (`abc`) | `Invalid level.` |
| Empty USEI06 tree | Tree with 0 counts and height 0 |
| Option disabled | `This feature is not available yet.` |

---

## 🚧 Known Limitations

- The statistics are built again each time option 11 is chosen (a few milliseconds for the map). This keeps them up to date if another map is loaded in option 8.
- The levels are shown as numbers (`1.0`, `0.5`), as in USEI06 and USEI07.

---

## 🧪 Functional Tests / Validation

Run the back-office (`app-two`), option 8 (Enter for the default map, Enter again to go back), then option 11.

| Scenario | Steps | Expected |
| :--- | :--- | :--- |
| VAL-01 (AC2) | Option 11 | `84 count(s) in a balanced BST of height 7.` |
| VAL-02 (AC3) | 1, level `1`, `amenity`, `restaurant` | `Count: 16` |
| VAL-03 (AC3) | 1, level `1`, `amenity`, `bank` | `Count: 0` |
| VAL-04 (AC4) | 2, level `1` | 19 lines; `Total amenity: 32`, `Total shop: 73` |
| VAL-05 (AC4) | 2, level `7` | `No establishments on floor 7.0.` |
| VAL-06 (AC5) | 3 | 84 lines, first `2.0 \| amenity \| cinema \| 1`, last of level `-4.0` |
| VAL-07 | 2, level `abc` | `Invalid level.` |
| VAL-08 | Option 11 before option 8 | `Load the map first (option 8).` |
| VAL-09 | Run with `-Dfeature.floorStats=false`, option 11 | `This feature is not available yet.` |

### Automated tests

| Class | Tests | Covers |
| :--- | ---: | :--- |
| `FloorCountTreeTest` (shared-library) | 13 | AC1 to AC5 with 7 places made by hand, and the real map (84 counts, 52 clothes and 16 restaurants on level 1, 1 cinema on level 2) |
| `FloorCountTreeCountingTest` (shared-library) | 4 | `countByFloor`: one count per level, category and type, in order; amenity and shop of one place; empty tree; USEI06 tree not changed |
| `FloorCountTreeBuildTest` (shared-library) | 4 | Balanced with the minimum height: 4 counts (height 3), 120 counts (height 7), empty tree, real map (84 counts, height 7) |
| `FloorCountUITest` (app-two) | 6 | Map not loaded, size and height, one count, report of a level with totals, full summary in order, invalid level |

**Result (2026-11-20, JDK 21):** all 27 tests pass.

### How to run

From the `JavaApp` folder, with JDK 21:

```
mvn -B clean verify
mvn -B -pl shared-library test -Dtest='FloorCount*Test'
mvn -B -pl app-two -am test -Dtest=FloorCountUITest -Dsurefire.failIfNoSpecifiedTests=false
```

---

## 📊 Operations and Complexity

n = places in the USEI06 tree, p = pairs (place, level) with an amenity or a shop, k = counts in the tree (84 for the map), m = counts returned.

| Operation | Time | Space | Notes |
| :--- | :---: | :---: | :--- |
| `IndoorFeatureTree.inOrder` | O(n) | O(n) | Read only (AC5) |
| `countByFloor`: counting | O(n + p) | O(k) | `HashMap`: O(1) average per `get` / `put` |
| `countByFloor`: sorting | O(k log k) | O(k) | `Collections.sort` with `FloorCount.compareTo` |
| `buildRange` | O(k) | O(k) + O(log k) stack | Each count becomes one node once; recursion depth = height |
| `from` (total) | O(n + p + k log k) | O(n + k) | Done once per option 11 |
| `countOf` (AC3) | O(log k) | O(1) | Iterative, from the root; at most 7 comparisons for the map |
| `floorReport` (AC4) | O(log k + m) | O(m) | In-order with pruning by level (D6) |
| `categoryTotal` (AC4) | O(log k + m) | O(m) | Uses `floorReport` |
| `inOrder` (AC5) | O(k) | O(k) | Left, node, right |
| `size` | O(1) | O(1) | Kept when the tree is built |
| `height`, `isBalanced` | O(k) | O(log k) | One traversal each; `isBalanced` returns -1 up the tree as soon as a node is unbalanced |

- **Balanced BST (own class):** every search goes down at most ⌈log2(k + 1)⌉ levels: 7 for the 84 counts of the map.
- **Composite key (level, category, type):** one tree answers a single count (exact key) and the report of a level (all keys of that level are next to each other in the in-order).
- **`HashMap` only while counting:** groups the places in O(1) per step; it is never used to answer the questions.
- **No `PriorityQueue` or heap** (ESR-02).

The full report (empirical study with the medium and large datasets) is only done if the forum confirms it for Sprint 2.

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USEI08 Amenity and shop statistics by floor](./qa-readme.md) (sub-issue #184, by someone other than the author).

---

## 🧩 Related Modules & Classes

- `shared-library`, package `com.example.indoor`: `FloorCount`, `FloorCountTree`; from USEI06: `IndoorFeatureTree`, `IndoorFeature`
- `app-two`, package `com.example.apptwo.ui`: `FloorCountUI`, `BackOfficeConsoleUI` (option 11, `FLOOR_STATS_FLAG`)

---

## 🔄 Sequence Diagram

![Sequence diagram](sequence-diagram.svg)

(Source: `sequence-diagram.puml`)

---

## 🤖 Generative AI Use

- **Tool:** Claude (Cowork).
- **Purpose:** analysis of the statement and of the map, design, code, tests, sequence diagram and this readme, written with Claude and explained to the author step by step.
- **Checked by the author:** every line of code for each sub-issue run with `mvn clean verify` before its commit, and option 11 run in the back-office. To declare in [`doc/ai-usage-log.md`](../ai-usage-log.md).

---

## 🏁 Definition of Done (DoD)

- [x] Acceptance Criteria verified by someone other than the author (`doc/USEI08/qa-readme.md`, #184)
- [x] Javadoc and unit tests (TDD) written and passing (`mvn clean verify`)
- [x] Unfinished code behind a feature flag, no failing tests in main
- [x] `doc/USEI08/readme.md` and `qa-readme.md` complete, with diagrams (.puml + SVG): readme and diagram done (#183); `qa-readme.md` done by João Teixeira (#184)
- [x] Assigned Work table in `doc/readme.md` updated (DEV and QA)
- [x] Available from the back-office menu (option 11)
- [x] Data-structure rules of the Sprint 2 statement followed (§7.2.2): own balanced BST, no `PriorityQueue`
- [x] Operations and complexity noted in the readme; full report only if the forum confirms it for Sprint 2
- [x] Images and figures in SVG (NFR05)
