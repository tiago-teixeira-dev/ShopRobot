# [USEI06] Load and Search Indoor Features using a BST

- **Priority:** P1
- **Story Points:** L (size on the board)
- **Issue:** #117 (sub-issues #164 to #170)
- **Module / Component:** `ESINF` (`shared-library`, package `com.example.indoor`; menu in `app-two`)
- **Status:** Done (QA #170 by Tiago Teixeira: PASS WITH REMARKS, 18/11/2026; see [qa-readme.md](./qa-readme.md))

---

## 👤 User Story Description

> **As a** Retailer Administrator,
> **I want** to load every room and area of the shopping centre's map file into one balanced search tree and find any of them by its identifier,
> **so that** I can quickly get a place, with its levels and its location.

Area: ESINF | Sprint: 2 | Depends on: None | Unblocks: USEI07, USEI08, USEI09, USEI10, USLP07 (shared map reader)

Description: The map file of NorteShopping (`export-norteshopping.geojson`) is read directly (team decision; the statement allows the file or the database). Only the features marked as room or area, with a polygon shape and a non-empty id, are kept. An establishment is a feature with a shop or an amenity. For each place, the levels are normalised (`"1"`, `"0;1"` or `"0-2"`), the lowest level is its main level, and its location is a point that lies inside its area (point on surface), with the altitude of each level at 5 metres per level. Coordinates keep the file order [longitude, latitude]. All the other properties of the file are kept. The places are stored in one balanced search tree ordered by id, whatever the order of the file, and can be searched by id.

---

## 🚦 Definition of Ready (DoR) for this US

- [x] **Clear User Story:** written as *As a / I want / so that* (issue #117).
- [x] **Acceptance Criteria:** AC1 to AC5 written in Given / When / Then, each one testable.
- [x] **Upstream dependencies:** none. The map file is in `JavaApp/data`.
- [x] **Gaps in the statement decided:** half levels, ranges, repeated ids, point on surface method and tree build are team decisions D1 to D11 (see below).
- [x] **Inputs and outputs mapped:** the GeoJSON file in; `IndoorFeature`, `MapReadResult` and `IndoorFeatureTree` out.
- [x] **Sub-issues created:** #164 to #170.
- [x] **Small and actionable:** fits in Sprint 2. The searches by name, type and region are USEI07 to USEI10.

---

## 💬 Customer Specifications & Clarifications

From the statement (§7.2.2, USEI06):

- An establishment is a feature with the property `shop` or `amenity`.
- A feature is eligible when its `indoor` property is `room` or `area` and its geometry is a `Polygon` or `MultiPolygon` with a non-empty id.
- The `level` property may hold a single value (`"1"`), a semicolon-separated list (`"0;1"`) or an integer range (`"0-2"`). All levels are normalised, expanded and stored. The lowest level is the main level, where the main entrance is.
- GeoJSON coordinates are [longitude, latitude]; this order is kept.
- 5 metres between consecutive levels: level 0 is at 0 m, level `l` at `5 × l` m; negative levels give negative altitudes.
- Amenity and shop values are trimmed and compared case-sensitively.

### Clarifications

No forum answers specific to USEI06 yet. Add here each answer, with its date.

---

## ✅ Acceptance Criteria

- [x] **AC1 - Load the eligible places only**
  **Given** I am a Retailer Administrator and the provided map file,
  **When** I load it,
  **Then** only the places marked as room or area, with a polygon shape and a non-empty unique id, are loaded, and all the others are left out.

- [x] **AC2 - Data kept for each place**
  **Given** I am a Retailer Administrator and the places were loaded,
  **When** I look at a loaded place,
  **Then** I see its id, indoor classification, name, all its levels, main level, amenity, shop, location [longitude, latitude, altitude] and every other property of the file.

- [x] **AC3 - Levels and altitude**
  **Given** I am a Retailer Administrator and a place with several levels (for example `"0;1"` or `"0-2"`),
  **When** it is loaded,
  **Then** all its levels are kept, the lowest one is its main level, and the altitude of each level is 5 metres times the level (negative below level 0).

- [x] **AC4 - One balanced tree by id**
  **Given** I am a Retailer Administrator,
  **When** the places are loaded, in any order,
  **Then** they are kept in one balanced search tree ordered by id.

- [x] **AC5 - Search by id**
  **Given** I am a Retailer Administrator,
  **When** I search for an id,
  **Then** I get the complete place if it exists, or a clear "not found" result otherwise.

> The boxes mean "implemented and covered by automated tests". The verification by someone other than the author is #170 ([qa-readme.md](./qa-readme.md)).

---

## 🧭 Assumed Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | The map file is read directly with Jackson (`IndoorMapReader`), not from the database. | Team decision in #117: the statement allows either; the file has every property, the database only what USLP06/USLP07 save. |
| **D2** | The id is the `id` of the feature, or its `@id` property when it has none; trimmed. A feature that is not eligible (other `indoor`, other geometry, empty id) is left out **without** an error. | AC1. Corridors, walls and lines are normal content of the map, not errors. |
| **D3** | A repeated id: the first feature is kept, the next ones are left out with an error. | AC1 asks for a unique id; the tree needs unique keys. The provided map has none. |
| **D4** | Levels are `double`, not `int`. | The map has half levels: `0.5` (20 places), `1.5` (8) and `1.25` (1). USLP07 also treats them as valid. |
| **D5** | `LevelParser`: split by `;`; each part is an integer range (`"0-2"`, `"-1-1"`, `"-3--1"`) or a number (`"1"`, `"-2"`, `"0.5"`); lists can mix both. Every level is kept once, in ascending order (`TreeSet`), so the first is the main level. A missing, empty or invalid level (`"abc"`, `"2-0"`, `"1;"`) leaves the place out with an error. | AC3. The statement says "integer range", so `"1.5-3"` is refused. |
| **D6** | The altitude is not stored per level: `IndoorFeature.altitudeAt(level) = 5 × level`, and `getAltitude()` is the altitude of the main level. | One rule in one place; USEI09 and USEI10 use the same method. |
| **D7** | Point on surface by the scan-line method (`PointOnSurface`): a horizontal line between the two corner latitudes closest to the middle of the polygon (so it never touches a corner), the crossings with every ring sorted, the widest inside part, its middle point. Holes are rings too. For a MultiPolygon, the widest part of all its polygons. | AC2. The centroid can fall outside (for example a U-shaped room); this point is always inside. It is the method used by JTS (`InteriorPointArea`). |
| **D8** | Every property is kept as text, in the order of the file; values that are not text (`@relations`) as their JSON text. Name, amenity and shop are trimmed, empty becomes `null`, and the case is kept. | AC2, and the statement (trimmed, case-sensitive). |
| **D9** | Own tree class `IndoorFeatureTree` with private nodes, **built once** from the places sorted by id: the middle place is the root, the left half the left subtree, the right half the right one (recursively). No rotations. Two places with the same id are refused (`IllegalArgumentException`). The given list is not changed. | AC4: balanced whatever the order of the file, with the minimum height ⌈log2(n + 1)⌉. The tree is built once and only searched, so rotations (AVL, red-black) are not needed. USEI07 builds its own generic `BalancedBst` (its #171); this tree does not depend on it. |
| **D10** | The key is the id, compared with `String.compareTo` (alphabetical order). | The id is the unique key asked by AC4. |
| **D11** | The reader, the levels and the point on surface are in `shared-library`; Jackson was added to its `pom.xml`. The option is **8** of the back-office (`IndoorPlacesUI`), behind `feature.indoorPlaces`, with no database. The loaded tree is kept and given by `IndoorPlacesUI.places()`. | USLP07 uses the same reader (#117). Options 6 and 7 belong to USLP09 and USLP08. USEI07 uses "the tree loaded by the USEI06 option". |

---

## 🔒 Non-Functional Requirements

- **Data structures (§7.2.2):** one balanced BST, own implementation, ordered by id.
- **NFR01 (business rules):** invalid levels, invalid polygons and repeated ids are reported and left out; a repeated id given to the tree is refused.
- **NFR04 (OOP):** reading (`IndoorMapReader`), levels (`LevelParser`), geometry (`PointOnSurface`), the tree (`IndoorFeatureTree`) and the menu (`IndoorPlacesUI`) are separate classes.
- **NFR05 (documentation):** Javadoc on every public class and method; diagram in SVG.
- **Trunk-based development:** unfinished code was kept behind `@Disabled` tests (#164) and the option behind a feature flag.

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- None. Only the map file `JavaApp/data/export-norteshopping.geojson`.

### Downstream Dependencies (Impacted by this story)
- **USEI07:** builds its trees from the places of `IndoorFeatureTree`, adds the method `inRange` to it and uses the tree of option 8 (`IndoorPlacesUI.places()`).
- **USEI08:** statistics from the places of the tree.
- **USEI09 / USEI10:** use `IndoorMapReader`, `IndoorFeature.getLocation()` and `IndoorFeature.altitudeAt(level)`.
- **USLP07:** uses `IndoorMapReader`, `LevelParser` and `PointOnSurface` to save the places in the database.

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| map file | `Path` | Yes | Menu (Enter = `data/export-norteshopping.geojson`) | A GeoJSON `FeatureCollection` |
| id | `String` | Yes | Menu | `way/1368168053`; Enter goes back |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| places | `MapReadResult.features()` | Caller | Eligible places, in file order |
| errors | `MapReadResult.errors()` | Caller / menu | One message per eligible place left out |
| tree | `IndoorFeatureTree` | Caller / USEI07 | `findById`, `size`, `height`, `isBalanced`, `inOrder` |
| place | `IndoorFeature` | Menu | id, indoor, name, levels, main level, amenity, shop, [longitude, latitude, altitude], properties |

### The provided map

| Measure | Value |
| :--- | ---: |
| Features in the file | 591 |
| Eligible places | 296 (252 rooms, 44 areas), all `Polygon` |
| Left out | 295 (corridors, walls, lines and `indoor = yes`) |
| Errors | 0 |
| Establishments | 278 (197 with `shop`, 82 with `amenity`, 1 with both) |
| Places on several levels | 6 (all elevators) |
| Polygons with holes | 4 |
| Corners (all rings) | 3,089 (at most 115 in one ring) |
| Height of the tree | 9 = ⌈log2(297)⌉, balanced |

### Console example (option 8)

```
Map file [data/export-norteshopping.geojson]:

Loaded 296 place(s) (rooms and areas) into a balanced BST of height 9.

Place id to search, for example way/1368168053 (Enter to go back): way/1368406560
Place way/1368406560
  Indoor:     area
  Name:       -
  Levels:     -2, -1, 0, 0.5, 1, 1.5, 2 (main level -2)
  Amenity:    -
  Shop:       -
  Location:   [-8.6545128, 41.1803073, -10 m]
  Properties (4):
    @id = way/1368406560
    highway = elevator
    indoor = area
    level = -2;-1;0;0.5;1;1.5;2

Place id to search, for example way/1368168053 (Enter to go back): way/999
Place not found: way/999
```

---

## ⚠️ Edge Cases

- **Corridor, wall, line, `indoor = yes`, empty id:** left out without an error (D2).
- **Repeated id:** the first is kept, the others reported (D3); given to the tree, refused.
- **Level `"1;0"` or with spaces:** sorted, spaces ignored. **Range `"-1-1"`:** -1, 0, 1. **`"0.5"`:** kept, altitude 2.5 m.
- **Missing, empty or invalid level (`"abc"`, `"2-0"`, `"1;"`):** left out with an error.
- **Polygon with less than 3 different corners, or a corner that is not a pair of numbers:** left out with an error.
- **U-shaped or L-shaped room, polygon with a hole:** the location is inside the area, not in the gap or the hole.
- **Flat polygon (all corners on one line):** the location is its first corner.
- **File missing or not JSON:** `MapReadException` with a clear message; the menu shows `Error: ...` and goes on.
- **Empty list of places:** empty tree, height 0, every search "not found".
- **`null` or empty id searched:** "not found".

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC1) | `IndoorMapReaderTest`, AC1 tests | 296 places from the real map; corridors, `indoor = yes`, lines, empty and missing ids left out; repeated id loaded once and reported; missing file → `MapReadException`. |
| **TC-02** (AC2) | `IndoorMapReaderTest`, AC2 tests | Worten (`way/1368168053`) with name, `shop = electronics`, no amenity, level 0 and its properties (`brand`, `addr:unit`, `opening_hours`); toilets with `amenity` and no name; an elevator that is not an establishment; coordinate order kept. |
| **TC-03** (AC2) | `PointOnSurfaceTest`, `IndoorMapReaderTest` | The point is inside a square, U, L, triangle, polygon with a hole and the widest part of a MultiPolygon; **all 296 places of the real map** have their point inside their polygon. |
| **TC-04** (AC3) | `LevelParserTest`, `IndoorMapReaderTest` AC3 tests | `"1"`, `"-2"`, `"0.5"`, `" 1 ; 0 "`, `"0-2"`, `"-1-1"`, `"-3--1"`, `"-2;0-2;1"`; the real elevator with 7 levels (main -2, -10 m); 10 invalid levels refused. |
| **TC-05** (AC4) | `IndoorFeatureTreeTest`, AC4 tests | Balanced with the minimum height for 296 places in sorted, reversed and shuffled order, and for 0 to 16 places; in-order gives the ids in order; the given list is not changed; repeated ids refused; real map: 296 places, height 9. |
| **TC-06** (AC5) | `IndoorFeatureTreeTest`, AC5 tests | Every place found by its id (the same object); `way/999`, `""` and `null` not found; empty tree finds nothing. |
| **TC-07** (AC1 to AC5) | `IndoorPlacesUITest`, `BackOfficeConsoleUITest` | Option 8 loads the real map (296, height 9), shows Worten and the elevator, "Place not found", several searches, missing file, problems of the file; hidden by `feature.indoorPlaces=false`. |
| **TC-08** | Back-office, option 8, Enter, `way/1368168053`, Enter | The complete Worten place, then back to the menu. |

### How to run

From `JavaApp`, with JDK 21:

```bash
mvn -B clean verify
mvn -pl app-two -am compile exec:java -Dexec.mainClass=com.example.apptwo.Main
```

The back-office needs Oracle XE (NFR06) to start, even though option 8 does not use it.

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USEI06](./qa-readme.md) (#170, by someone other than the author).

---

## 🧩 Related Modules & Classes

- **`shared-library`, `com.example.indoor`:** `GeoPoint`, `IndoorFeature`, `LevelParser`, `PointOnSurface`, `IndoorMapReader`, `MapReadResult`, `MapReadException`, `IndoorFeatureTree`
- **`app-two`, `com.example.apptwo.ui`:** `IndoorPlacesUI` (new), `BackOfficeConsoleUI` (option 8, `PLACES_FLAG`)
- **Tests:** `IndoorMapReaderTest` (19), `LevelParserTest` (18), `PointOnSurfaceTest` (9), `IndoorFeatureTreeTest` (10), `IndoorPlacesUITest` (7), `BackOfficeConsoleUITest` (2 for option 8)
- **Build:** `jackson-databind` in `shared-library/pom.xml`
- **Data:** `JavaApp/data/export-norteshopping.geojson`

---

## 🔄 Sequence Diagram

![Sequence diagram](sequence-diagram.svg)

(Source: `sequence-diagram.puml`)

Every arrow is a call in the current code, in the order it happens, for option 8: loading the map, building the tree and one search by id.

---

## 📊 Report: Operations, Data Structures and Complexity

### 1. Operations and Data Structures Justification

**Operations**
* `IndoorMapReader.read(file)`: reads the JSON tree with Jackson; for each feature checks if it is eligible, if its id is new, normalises its levels, reads its polygons and computes the point on surface; collects the problems. It does not stop at a bad feature.
* `LevelParser.parse(text)`: splits, expands the ranges and keeps every level once, in order.
* `PointOnSurface.ofPolygons(polygons)`: scan line, crossings, widest inside part, middle point.
* `IndoorFeatureTree.build(features)`: copies and sorts the places by id, checks the repeated ids, builds the tree from the middle.
* `IndoorFeatureTree.findById(id)`: from the root, left if smaller, right if bigger.
* `size`, `height`, `isBalanced`, `inOrder`: size kept; the others one traversal each.

**Data structures**
* **Balanced BST (`IndoorFeatureTree`, own nodes):** asked by the statement. Built once from the sorted list, so its height is the minimum, ⌈log2(n + 1)⌉, and a search visits at most that many nodes (9 for 296 places). The ids of the file are **not** in a random order: inserting them one by one in a plain BST, in file order, gives a tree of height **259** (and 296 with the ids sorted), almost a list, where a search can visit 259 nodes instead of 9 (measured with a script that inserts the ids of the file one by one). Building from the middle avoids this without rotations, because the tree does not change after it is built. A `TreeMap` (red-black tree) would also be balanced, but the statement asks for the BST of the course, and a red-black tree is not perfectly balanced (its height can be up to about 2·log2(n)).
* **Places read (`ArrayList<IndoorFeature>`):** kept in file order, only added and iterated.
* **Ids already seen (`HashSet<String>`):** `add` in O(1), to find repeated ids while reading.
* **Levels of a place (`TreeSet<Double>` → `List<Double>`):** removes repetitions and sorts in one step; the first level is the main level. A place has at most 7 levels.
* **Properties (`LinkedHashMap<String, String>`, read-only):** keeps the order of the file and gives each property in O(1).
* **Polygon (`List<List<double[][]>>`):** the polygons, each with its rings, each ring an array of {longitude, latitude}; only read in order.
* **Crossings of the scan line (`ArrayList<Double>`):** sorted once with `Collections.sort`.

### 2. Theoretical Complexity Analysis

F = features in the file, n = eligible places, c = corners of one place (all its rings), C = corners of all places, L = levels of one place, P = properties of one place, h = height of the tree = ⌈log2(n + 1)⌉. Comparing two ids costs O(length of the id), which is short and treated as O(1).

| Operation | Time | Extra space | Notes |
| :--- | :---: | :---: | :--- |
| `LevelParser.parse` | O(L log L) | O(L) | `TreeSet`; L is the number of levels after expanding the ranges |
| Read one polygon | O(c) | O(c) | One pass over the corners |
| `PointOnSurface.ofPolygons` | O(c log c) | O(c) | Scan line O(c), crossings O(c), sort of the crossings (at most c) |
| Copy the properties | O(P) | O(P) | |
| `IndoorMapReader.read` | **O(F + C log c_max + Σ(L log L + P))** | O(F + C) | Jackson parses the whole file first (O(file size)); the repeated-id check is O(1) per place |
| `IndoorFeatureTree.build` | **O(n log n)** | O(n) | Sort O(n log n), repeated ids O(n), build from the middle O(n) (each place becomes one node) |
| `findById` | **O(h) = O(log n)** | O(1) | Iterative; at most 9 nodes for 296 places |
| `size` | O(1) | O(1) | Kept |
| `height` | O(n) | O(h) | Visits every node (recursion depth h) |
| `isBalanced` | O(n) | O(h) | One traversal that returns the height or -1 |
| `inOrder` | O(n) | O(n) | Left, node, right |
| Option 8, one search | O(log n + P) | O(1) | Search + print the properties |

### 3. Empirical Study

The DoD of #117 asks for the operations and their complexity in this readme, and for the full empirical study (medium and large datasets) **only if the forum confirms it for Sprint 2**. No confirmation so far, so no timing benchmark was done. The tree height above (9 against 259) is the only measurement, and it is the one that shows why the tree must be balanced.

---

## 🚧 Known Limitations

- **The tree does not change after it is built:** there is no insert or remove. To load another map, build a new tree (option 8 does it every time).
- **Ids compared alphabetically:** `way/2` is after `way/10`. Correct for the searches, but the in-order is not numerical.
- **Point on surface in degrees:** the scan line uses longitude and latitude directly. The point is inside the polygon in any case; it is not the "centre" in metres. The conversion to metres is done by USEI09 (`LocalProjection`).
- **Altitude of the main level only in the location:** `getAltitude()` is the main level's; the other levels use `altitudeAt(level)`.
- **Ranges only of whole levels:** `"0.5-1.5"` is refused (the statement says "integer range"); the provided map has no ranges.
- **Option 8 reloads the file each time:** fast for this map (296 places), and it allows loading another file.

---

## 🤖 Generative AI Use

* **Tool:** Claude.
* **Purpose:** Support for the development, the tests and this documentation (see [`doc/ai-usage-log.md`](../ai-usage-log.md)).

---

## 🏁 Definition of Done (DoD) for this US

### Functionality and QA
- [x] AC1 to AC5 verified by someone other than the author, and the result registered in [qa-readme.md](./qa-readme.md) (#170).
- [x] Each AC covered by automated tests with the AC id in its `@DisplayName`.
- [x] Real map checked: 296 places, 0 errors, every point on surface inside its polygon, tree of height 9.

### Code quality
- [x] Own balanced BST ordered by id (§7.2.2).
- [x] Javadoc on every public class and method; complexity in this readme.
- [x] Unit tests written following TDD (#164) and passing (`mvn -B clean verify`, JDK 21).
- [x] Unfinished code behind `@Disabled` tests and a feature flag (`feature.indoorPlaces`); no failing tests in `main`.

### Report
- [x] Operations, data structures and their justification.
- [x] Time complexity.
- [ ] Empirical study, only if the forum confirms it for Sprint 2.

### Integration and documentation
- [x] Available from the back-office menu (option 8).
- [x] `doc/USEI06/readme.md` with the sequence diagram (`.puml` + `.svg`).
- [ ] `doc/USEI06/qa-readme.md` (#170).
- [x] Assigned Work table in `doc/readme.md` updated (DEV).
- [x] Assigned Work table in `doc/readme.md` updated (QA).
- [ ] Generative AI use declared (§3.6) in [`doc/ai-usage-log.md`](../ai-usage-log.md).
- [ ] Hours registered, sub-issues closed, Status set to Done and issue closed.
