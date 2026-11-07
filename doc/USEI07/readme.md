# [USEI07] Search Indoor Features by Name, Category and Level

- **Priority:** P1
- **Story Points:** L
- **Module / Component:** `ESINF`
- **Status:** In progress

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

- [ ] **AC1 - Places within an id range:** Given I am a Retailer Administrator and the places loaded in USEI06, When I give an inclusive range of ids, Then I get all the places whose id is in that range.
- [ ] **AC2 - New trees for the selected places:** Given I am a Retailer Administrator and I selected a range of ids, When the selection is done, Then at least two new search trees are built with only those places: one by name and one by amenity or shop type.
- [ ] **AC3 - Search by name or start of name:** Given I am a Retailer Administrator, When I search by an exact name or by the start of a name, Then I get all the matching places (for example "O " gives "O Boticário", "O Forno do Leitão do Zé" and "O Quiosque").
- [ ] **AC4 - Search by type, optionally by level:** Given I am a Retailer Administrator, When I search by an amenity or shop type, with or without a level, Then I get all the matching places, without caring about upper or lower case.
- [ ] **AC5 - Same name, both types, several levels:** Given I am a Retailer Administrator and places with the same name, places with both an amenity and a shop, or places on several levels, When I search, Then each place is found by its name, by either of its types, and at each of its levels.

---

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | The id range is a range query on the USEI06 tree: `IndoorFeatureTree.inRange(fromId, toId)`, which skips the subtrees outside the range. | AC1 without going through every place: O(log n + k). |
| **D2** | One own generic balanced BST, `BalancedBst<K, V>`, used by both new trees. It is built once from the sorted keys, taking the middle key as the root of each subtree. | The statement asks for BSTs; the trees are built once and only searched, so a balanced build is enough (no rotations). |
| **D3** | Each node keeps **one key and a list of places** (`List<IndoorFeature>`). | Several places share a name or a type (AC5); the key stays unique in the tree. |
| **D4** | Name tree: key = name. Exact search = `get(name)`; prefix search = range from `prefix` to `prefix + '\uffff'`. | Every name that starts with the prefix is between those two keys, so the prefix is a range query: O(log k + m). |
| **D5** | Type tree: key = `TypeLevelKey(type in lower case, level)`, ordered by type and then by level. A place is added once for its amenity and once for its shop, at each of its levels. | AC4 with and without level in one tree; AC5 (both types, several levels). |
| **D6** | Type without level = range from `(type, -∞)` to `(type, +∞)`; type with level = `get((type, level))`. The result has no repeated places (a place on two levels appears once). | One tree for both searches; no duplicates in the answer. |
| **D7** | The lists in the trees hold the **same `IndoorFeature` objects** of USEI06; nothing is copied. | The statement: the trees reference the original places. |
| **D8** | `IndoorFeatureSearch` builds both trees from the selected places and is the only class the UI calls. | No business logic in the UI. |
| **D9** | Feature flag `feature.indoorSearch`, read like `feature.importStores` (`System.getProperty(..., "true")`). Off: "This feature is not available yet." | Trunk-based development, no unfinished code active in `main`. |

---

## 🛠️ Implementation Guide

### Order of work (TDD)

1. `BalancedBstTest` → `BalancedBst` (#171, #173, #174)
2. `IndoorFeatureTreeTest` (range) → `IndoorFeatureTree.inRange` (#171, #172), after USEI06 #167
3. `IndoorNameTreeTest` → `IndoorNameTree` (#171, #173)
4. `TypeLevelKeyTest`, `IndoorTypeTreeTest` → `TypeLevelKey`, `IndoorTypeTree` (#171, #174)
5. `IndoorFeatureSearchTest` → `IndoorFeatureSearch` (#171)
6. `IndoorSearchUI` and the option in `BackOfficeConsoleUI` (#175)

### `BalancedBst<K, V>` (`shared-library`, `com.example.indoor`)

```java
public class BalancedBst<K extends Comparable<K>, V> {

    private static final class Node<K, V> {
        private final K key;
        private final V value;
        private Node<K, V> left;
        private Node<K, V> right;
        ...
    }

    private final Node<K, V> root;
    private final int size;

    private BalancedBst(Node<K, V> root, int size) { ... }

    /** Builds a balanced tree from the entries sorted by key (unique keys): middle entry as root. */
    public static <K extends Comparable<K>, V> BalancedBst<K, V> build(SortedMap<K, V> entries) { ... }

    /** The value of that key, or empty. */
    public Optional<V> get(K key) { ... }

    /** The values of the keys from 'from' to 'to', both included, in key order; skips the subtrees outside. */
    public List<V> range(K from, K to) { ... }

    public int size() { ... }
    public int height() { ... }        // 0 when empty, 1 with one node
    public boolean isBalanced() { ... }
    public List<V> inOrder() { ... }
}
```

The `SortedMap` (`TreeMap`) is only used to group and sort the entries before the build; the searches use only `BalancedBst`.

### `IndoorFeatureTree` (USEI06): new method

```java
/** AC1: the places whose id is between fromId and toId, both included, in id order. */
public List<IndoorFeature> inRange(String fromId, String toId) { ... }
```

Agreed with the USEI06 developer (#167): added after the tree is implemented.

### `IndoorNameTree` (`shared-library`, `com.example.indoor`)

```java
public class IndoorNameTree {

    private final BalancedBst<String, List<IndoorFeature>> tree;

    private IndoorNameTree(BalancedBst<String, List<IndoorFeature>> tree) { ... }

    /** AC2: groups the places with a name by name and builds the tree. */
    public static IndoorNameTree build(List<IndoorFeature> features) { ... }

    /** AC3: places with exactly that name; empty if none. */
    public List<IndoorFeature> findByName(String name) { ... }

    /** AC3: places whose name starts with the prefix, in name order. */
    public List<IndoorFeature> findByPrefix(String prefix) { ... }

    public int size() { ... }          // number of different names
    public boolean isBalanced() { ... }
}
```

### `TypeLevelKey` (`shared-library`, `com.example.indoor`)

```java
/** Key of the type tree: type in lower case, then level (D5). */
public record TypeLevelKey(String type, double level) implements Comparable<TypeLevelKey> {

    /** Trims the type and puts it in lower case. */
    public static TypeLevelKey of(String type, double level) { ... }

    @Override
    public int compareTo(TypeLevelKey other) { ... }   // type first, then level
}
```

### `IndoorTypeTree` (`shared-library`, `com.example.indoor`)

```java
public class IndoorTypeTree {

    private final BalancedBst<TypeLevelKey, List<IndoorFeature>> tree;

    private IndoorTypeTree(BalancedBst<TypeLevelKey, List<IndoorFeature>> tree) { ... }

    /** AC2, AC5: one entry per (amenity or shop, level) of each establishment. */
    public static IndoorTypeTree build(List<IndoorFeature> features) { ... }

    /** AC4: places of that type on any level, without repeated places. */
    public List<IndoorFeature> findByType(String type) { ... }

    /** AC4: places of that type on that level. */
    public List<IndoorFeature> findByType(String type, double level) { ... }

    public int size() { ... }
    public boolean isBalanced() { ... }
}
```

### `IndoorFeatureSearch` (`shared-library`, `com.example.indoor`)

```java
public class IndoorFeatureSearch {

    private final List<IndoorFeature> selected;
    private final IndoorNameTree nameTree;
    private final IndoorTypeTree typeTree;

    private IndoorFeatureSearch(List<IndoorFeature> selected, IndoorNameTree nameTree, IndoorTypeTree typeTree) { ... }

    /** AC1, AC2: selects the places of the id range and builds both trees. */
    public static IndoorFeatureSearch select(IndoorFeatureTree places, String fromId, String toId) { ... }

    public List<IndoorFeature> getSelected() { ... }
    public List<IndoorFeature> findByName(String name) { ... }
    public List<IndoorFeature> findByPrefix(String prefix) { ... }
    public List<IndoorFeature> findByType(String type) { ... }
    public List<IndoorFeature> findByType(String type, double level) { ... }
}
```

Invalid input (`null` or blank ids, `fromId` after `toId`, blank name or type) → `IllegalArgumentException` with a clear message.

### `IndoorSearchUI` (`app-two`, `com.example.apptwo.ui`)

```java
public class IndoorSearchUI {

    private final Scanner in;            // the same Scanner as BackOfficeConsoleUI
    private final PrintStream out;
    private final IndoorFeatureTree places;

    public IndoorSearchUI(Scanner in, PrintStream out, IndoorFeatureTree places) { ... }

    /** Asks the id range, then loops: 1 - by name, 2 - by start of name, 3 - by type (Enter for any level), 0 - back. */
    public void run() { ... }
}
```

`BackOfficeConsoleUI`: new option with the next free number (check `main` and the USEI06 to USEI09 options first), text "Search places by name or type", behind `feature.indoorSearch`. It uses the tree loaded by the USEI06 option.

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USEI06:** `IndoorFeature`, `IndoorMapReader` and `IndoorFeatureTree` (#167, balanced tree by id).

### Downstream Dependencies (Impacted by this story)
- **None** in Sprint 2.

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| `fromId`, `toId` | String | Yes | Console | `way/1368109278`, `way/1368168060`; `fromId` not after `toId` |
| `name` / `prefix` | String | Yes (name search) | Console | `O Boticário` / `O ` |
| `type` | String | Yes (type search) | Console | `restaurant`, `Clothes` (any case) |
| `level` | double | No | Console | `1`; Enter = any level |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| Selected places | `List<IndoorFeature>` | Console | "42 place(s) selected." |
| Search result | `List<IndoorFeature>` | Console | One line per place: `IndoorFeature.toString()` (id, name, levels, amenity, shop, location) |
| Messages | String | Console | "No places found.", "Invalid range: the first id is after the second.", "This feature is not available yet." |

---

## ⚠️ Edge Cases

- **No place in the id range:** empty selection, empty trees; every search returns "No places found."
- **`fromId` after `toId`:** "Invalid range: the first id is after the second."
- **Same name for several places (AC5):** all of them are returned.
- **Place with amenity and shop (AC5):** found by either type.
- **Place on several levels (AC5):** found at each level; once when searching without level.
- **Type in any case:** `Clothes`, `CLOTHES` and `clothes` give the same result.
- **Place without name / without type:** not in that tree; still in the selection.
- **Tree of USEI06 not loaded:** the option asks to load the map first.

---

## 🚧 Known Limitations

- **Id order is text order:** `way/99` comes after `way/100`; the range follows the order of the USEI06 tree.
- **Name search is case-sensitive:** "o boticário" does not find "O Boticário" (assumption).
- TODO: limitations found during the implementation and the QA.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC1) | Choose the option, give a range of ids | Only the places with an id in the range, limits included |
| **TC-02** (AC2) | After the range | Both trees built with only the selected places |
| **TC-03** (AC3) | Search the name "O Boticário" | One place |
| **TC-04** (AC3) | Search the start "O " | "O Boticário", "O Forno do Leitão do Zé" and "O Quiosque" |
| **TC-05** (AC4) | Search the type "restaurant", any level | Every restaurant of the selection |
| **TC-06** (AC4) | Search the type "Clothes" on level 1 | The clothes shops of level 1, whatever the case typed |
| **TC-07** (AC5) | Search a place with amenity and shop by each type, and a place on two levels at each level | Found every time |
| **TC-08** (D9) | Run with `-Dfeature.indoorSearch=false` | "This feature is not available yet." |

### Automated tests (planned)

| Test class | Tests |
| :--- | :--- |
| `BalancedBstTest` | `getFindsEveryKey`, `getReturnsEmptyForMissingKey`, `rangeIncludesBothLimits`, `rangeReturnsKeysInOrder`, `rangeOutsideIsEmpty`, `isBalancedForAnySize` (0, 1, 2, 3, 7, 8, 100), `emptyTreeHasHeightZero` |
| `IndoorFeatureTreeTest` (range) | `AC1_rangeIncludesBothLimits`, `AC1_rangeOutsideIsEmpty`, `AC1_invalidRangeIsRefused` |
| `IndoorNameTreeTest` | `AC3_exactNameFindsOnePlace`, `AC3_prefixFindsEveryMatch`, `AC3_unknownNameIsEmpty`, `AC5_sameNameReturnsEveryPlace`, `placesWithoutNameAreSkipped`, `treeIsBalanced` |
| `TypeLevelKeyTest` | `typeIsTrimmedAndLowerCase`, `orderIsTypeThenLevel` |
| `IndoorTypeTreeTest` | `AC4_typeOnAnyLevel`, `AC4_typeOnOneLevel`, `AC4_caseIsIgnored`, `AC5_amenityAndShopBothFound`, `AC5_placeFoundAtEachLevel`, `AC5_noRepeatedPlaceWithoutLevel`, `nonEstablishmentsAreSkipped`, `treeIsBalanced` |
| `IndoorFeatureSearchTest` | `AC1_selectsOnlyTheRange`, `AC2_treesHoldOnlySelectedPlaces`, `AC2_treesReferenceTheOriginalPlaces` (same objects), `invalidInputIsRefused` |
| `IndoorSearchUITest` (`app-two`) | `searchByNameShowsPlaces`, `emptyResultShowsMessage`, `flagOffShowsNotAvailable` |

### How to run

From the `JavaApp` folder:

```
mvn clean verify
```

Then run `com.example.apptwo.Main`, load the map (USEI06 option) and choose "Search places by name or type".

---

## 📊 Operations and Complexity (to confirm after the code)

n = places in the USEI06 tree, k = places selected, t = entries of the type tree (one per type and level of each establishment, t ≤ 2 × levels × k), m = places returned.

| Operation | Time | Space |
| :--- | :--- | :--- |
| `IndoorFeatureTree.inRange` (AC1) | O(log n + k) | O(k) |
| `IndoorNameTree.build` | O(k log k) | O(k) |
| `findByName` | O(log k + m) | O(m) |
| `findByPrefix` | O(log k + m) | O(m) |
| `IndoorTypeTree.build` | O(t log t) | O(t) |
| `findByType(type, level)` | O(log t + m) | O(m) |
| `findByType(type)` | O(log t + m) | O(m) |

- **Balanced BST (own class):** search and range in O(log + m) with a guaranteed height of about log2; built once, so no rotations are needed.
- **List of places per key:** keeps several places under one name or type without repeating keys.
- **Composite key (type, level):** one tree answers the search with and without level.

The full report (empirical study with the medium and large datasets) is only done if the forum confirms it for Sprint 2.

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USEI07 Search indoor features by name, category and level](./qa-readme.md)

---

## 🧩 Related Modules & Classes

- **USEI06 (`shared-library`):** `IndoorFeature`, `IndoorFeatureTree` (new method `inRange`), `IndoorMapReader`
- **New (`shared-library`, `com.example.indoor`):** `BalancedBst`, `IndoorNameTree`, `TypeLevelKey`, `IndoorTypeTree`, `IndoorFeatureSearch`
- **UI (`app-two`):** `IndoorSearchUI` (new), `BackOfficeConsoleUI` (new option)
- **Tests:** `BalancedBstTest`, `IndoorFeatureTreeTest`, `IndoorNameTreeTest`, `TypeLevelKeyTest`, `IndoorTypeTreeTest`, `IndoorFeatureSearchTest`, `IndoorSearchUITest`

---

## 🔄 Sequence Diagram

![Sequence diagram](sequence-diagram.svg)

(Source: `sequence-diagram.puml`)

---

## 🤖 Generative AI Use

- **Tool:** Claude, used as support for the documentation and the design.

---

## 🏁 Definition of Done (DoD)

- [ ] Acceptance Criteria verified by someone other than the author (`doc/USEI07/qa-readme.md`)
- [ ] Javadoc and unit tests (TDD) written and passing (`mvn clean verify`)
- [ ] Unfinished code behind a feature flag, no failing tests in `main`
- [ ] `doc/USEI07/readme.md` and `qa-readme.md` complete, with diagrams (.puml + SVG)
- [ ] Assigned Work table in `doc/readme.md` updated (DEV and QA)
- [ ] Available from the back-office menu
- [ ] Data-structure rules of the Sprint 2 statement followed (§7.2.2)
- [ ] Operations and complexity noted in the readme; full report (empirical study with the medium and large datasets) only if the forum confirms it for Sprint 2
- [ ] Images and figures in SVG (NFR05)