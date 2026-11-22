# [USEI09] Find Amenities and Shops Within a 3D Region

- **Priority:** P0
- **Size:** L (18 h in sub-issues: DEV 16 h, QA 2 h)
- **Issue:** #120 (sub-issues #185 to #190)
- **Module / Component:** `ESINF` (`shared-library`, package `com.example.indoor`; menu in `app-two`)
- **Status:** Done (QA #191 by Carlos Pires: PASSED, 21/11/2026; see [qa-readme.md](./qa-readme.md))
- **DEV:** João Teixeira (pair with the USEI10 developer, Tiago Teixeira, for the tree build) · **QA:** Carlos Pires

---

## 👤 User Story Description

**As a** Retailer Administrator,
**I want to** find all the amenities or shops of a given type inside a region of the shopping centre that I choose, across one or more levels,
**So that** I can see where each kind of service or shop is.

---

## 🚦 Definition of Ready (DoR) for this US

- [x] **Clear User Story** and **Acceptance Criteria** AC1 to AC5 written in Given / When / Then (copied from the issue).
- [x] **Upstream work available:** the map reader of USEI06 is in `main` (`IndoorMapReader`, #165). It gives the list of places with their levels and location.
- [x] **Gaps in the statement decided:** conversion to metres, altitude, type matching, region corners, duplicates, equal coordinates and the coordinates shown are decisions D1 to D12 below.
- [x] **Work split** in sub-issues with hours (see the plan).
- [x] **Forum:** FQ13, FQ16 and FQ18 answered; the answers of 9 to 19/11 (equal coordinates, ties, BST of USEI06, corners, coordinates shown, independent class, multi-level places, report) are in the clarifications below and in D1, D3, D6, D8, D10, D11 and D12.

---

## 💬 What the statement says (short)

- The type is an **amenity or shop value** (restaurant, cafe, clothes, pastry...). The region is given by **two opposite corners** `[longitude, latitude, altitude]`.
- Only places classified as room or area **with an amenity or a shop** go into the tree.
- Each place is indexed by its **point on surface** and by the **altitude of its level**. A place belongs to the region only if that **point** is inside it, even if the polygon crosses the region.
- Longitude and latitude are first converted to **metres** (x, y). The tree is a **KD-Tree with 3 dimensions** [x, y, z], built **height-balanced**.
- The search must **skip the branches** that cannot be inside the region. Results: no duplicates, empty collection when nothing matches.

### Clarifications (ESINF forum, client answers of 9-10/11)

1. **Equal coordinates:** one 3D-Tree node per **distinct** coordinate (x, y, z), holding the collection of all the establishments at that coordinate. The balanced tree is built over the distinct coordinates (D10).
2. **Ties on the splitting axis:** equal values may appear on both sides of the median node; the search keeps `<=` / `>=` pruning (D11).
3. **Type filter:** `amenity` **or** `shop`, case-sensitive; an establishment that matches on both is returned once (D9).
4. **Corners:** `[longitude, latitude, altitude]` in degrees, degrees and metres. The reference point and the formula are free, but must be documented and justified (D4, D5). Altitude = 5 × level, decimal levels allowed (0.5 → 2.5 m).
5. **Report:** complexity analysis of each user story, like in Sprint 1. An empirical study is **not** confirmed (FQ14 stays open).
6. **Coordinates shown in the result** (ESINF forum, 14/11): the original geographic coordinates `[longitude, latitude, altitude]` are mandatory; the local planar coordinates (metres) are optional (D12).
7. **Input of the 3D tree** (ESINF forum "On the 3d-Tree Construction...", 14/11): USEI09 does not parse the GeoJSON again; it traverses the original BST created in USEI06 (D1).
8. **Order of the corners** (ESINF forum, 15/11): any two opposite corners, in any order; the region is normalised with the minimum and maximum of each dimension; only a missing, non-numeric or invalid coordinate is rejected; equal minimum and maximum are accepted (one floor); the limits are inclusive (D8).
9. **Tree class** (ESINF forum, 19/11): the 3D tree is an independent class, it does not extend the BST of the lab (D6).
10. **Multi-level places** (ESINF forum, 19/11): the 3D tree has one entry per level of the place, all pointing to the same original place; the main level is only descriptive (D3).
11. **Report** (ESINF forum, 15/11): mandatory for Sprint 2, with the design decisions, the data structures, the tests and the Big-O complexity justified.
12. **Order of the result:** asked on 19/11 and not answered yet; the result is sorted by id (D9).

---

## ✅ Acceptance Criteria

- [x] **AC1 - 3D tree of establishments:** Given I am a Retailer Administrator and the places loaded in USEI06, When the 3D search tree is built, Then it is balanced and holds only the rooms and areas with an amenity or a shop, each at its location point and the altitude of its level.
- [x] **AC2 - Several levels and shared points:** Given I am a Retailer Administrator and places on several levels or places with the same coordinates, When the 3D search tree is built, Then each place is represented at each of its levels and keeps a link to its original place.
- [x] **AC3 - Region over several levels:** Given I am a Retailer Administrator, When I give a type and two opposite corners [longitude, latitude, altitude], Then the region they define can include several levels.
- [x] **AC4 - Only places inside the region:** Given I am a Retailer Administrator and a region, When I search, Then I get only the places of that type whose location point is inside the region, limits included, even if part of their area crosses it.
- [x] **AC5 - Results without duplicates:** Given I am a Retailer Administrator, When the search ends, Then I get every matching place once, or an empty result when nothing matches.

---

## 🧭 Assumed Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | The input is the **BST of USEI06** (`IndoorFeatureTree`) loaded by option 8: option 9 takes its places with `inOrder()` and does not read the file again. Without option 8 the menu says "Load the map first (option 8)." The altitude comes from `IndoorFeature.altitudeAt(level)` (5 m per level, FQ16). | Forum, 14/11: USEI09 traverses the BST created in USEI06. Same way as USEI07, USEI08 and USEI10. The altitude rule exists in one place. |
| **D2** | Only places where `isEstablishment()` is true (shop or amenity) are indexed. | AC1. |
| **D3** | **One point per place and per level** (`IndoorPoint`). A place with levels `[0, 1]` gives 2 points with the same x, y and z = 0 m and z = 5 m. Each point keeps the original `IndoorFeature`. Points with the same x, y and z share one node (D10). | AC2. |
| **D4** | Conversion to metres (equirectangular, flat-earth): `x = R · cos(lat0) · (lon − lon0)`, `y = R · (lat − lat0)`, angles in radians, `R = 6,371,000 m`. The reference point `(lon0, lat0)` is the **lowest longitude and lowest latitude of the places loaded** (they can come from different places), so the places have x ≥ 0 and y ≥ 0. The **same projection** converts the places and the corners of the region. | Forum (FQ18): free, but documented. Over a centre of about 400 m × 450 m, the error of the flat-earth formula is a few centimetres, far below the size of a shop. |
| **D5** | The altitude of the corners is in **metres**: altitude = 5 × level (level 0 = 0 m, level 1 = 5 m, level −1 = −5 m, level 0.5 = 2.5 m). The menu tells the user. | Forum (FQ16 and answer 4). |
| **D6** | **Own KD-Tree** (no library), axes in the order x, y, z by depth. | The JCF has no KD-Tree (FQ13 answered: own structure). |
| **D7** | **Balanced build:** sort the nodes by the axis of the depth, take the middle one (`d / 2`) as the node, build the left side with the nodes before it and the right side with the nodes after it. The two sides never differ by more than one node, so the heights of the two subtrees never differ by more than one. The order by axis breaks ties with the two other axes, so the tree is the same whatever the order of the input. | AC1 ("height-balanced"). |
| **D8** | **Inclusive region:** the two corners are normalised per axis (`min`, `max`), whatever their order. A point is inside if `min ≤ c ≤ max` on the three axes. Equal minimum and maximum (one floor) are accepted. | AC3, AC4; forum, 15/11. |
| **D9** | The type must be **equal** (upper and lower case count) to the `amenity` **or** the `shop` value of the place. A place is returned **once** (also when its amenity and shop both match, or when it is found at several levels), **sorted by id**. An empty list, never `null`, when nothing matches. | AC4, AC5; forum answer 3. Same case rule as USEI10 (FQ17). |
| **D10** | **One node per distinct coordinate (x, y, z).** The points are sorted once by (x, y, z, id) and the consecutive points with the same coordinate become one node, with the list of its points sorted by id. The balance, `height()` and `nodeCount()` count nodes; `size()` counts points (one per establishment and level). | Forum answer 1. Two shops at the same point never make the tree deeper. |
| **D11** | **Equal values on the splitting axis can be on both sides of a node.** The search goes left if `min[axis] ≤ v` and right if `max[axis] ≥ v` (not `<` / `>`). | Forum answer 2. With `<` / `>` a point equal to `v` on the other side would be missed. |
| **D12** | **Coordinates shown:** each place is shown once, with its **original** longitude and latitude (point on surface, degrees) and the altitude, in metres, of **each of its levels inside the region**, for example `[-8.6551510, 41.1806916, 5 m]`. The local planar coordinates are not shown (optional). | Forum, 14/11: the original coordinates are mandatory. They are the ones the user typed the corners in; the metres are an internal detail. |

---

## 🔒 Non-Functional Requirements

- **Own structure, no heap, no library for the tree** (D6): `IndoorKdTree` with its own nodes; `List.sort` with a `Comparator`, `ArrayList`, `TreeMap`. No `PriorityQueue`.
- **Validation (NFR01):** null or blank type, null corner or a corner without 3 values, `NaN` or infinite values → `IllegalArgumentException` with a clear message. Null places or projection in `IndoorKdTree.build` and a box without 3 values in `inRegion` → `IllegalArgumentException`.
- **Javadoc** on every public class and method; **CamelCase**; no business logic in the UI; **text UI only**.
- **Feature flag** `feature.regionSearch` (enabled by default, same pattern as `IMPORT_FLAG` in `BackOfficeConsoleUI`).
- Figures in **SVG** (`.puml` + `.svg`, `./generate-diagrams.sh`).

---

## 🔗 Dependencies

- **Upstream:** USEI06 reader (`IndoorMapReader`) and BST (`IndoorFeatureTree`, loaded by option 8), done. The point on surface (#166, Gonçalo) is merged: `IndoorFeature.getLocation()` is a point always inside the polygon (`PointOnSurface`), no longer the bounding-box centre. The tests of USEI09 build the places by hand, so they do not depend on it; the real file only changes which places fall inside a region.
- **Downstream:** **USEI10** (Tiago) reuses the tree and the projection for the nearest search. The tree is general (all establishments) and the **type filter is outside the tree**. With D10, a node holds a list of points: `inRegion` still returns `List<IndoorPoint>` (one per establishment and level), so the USEI10 API (`nearest(...)` → `List<IndoorPoint>`) does not change, but its code must read every point of a node.

---

## 📥 Input & Output Data

### Inputs
| Field | Type | Source | Constraints |
| :--- | :--- | :--- | :--- |
| places | `List<IndoorFeature>` | `IndoorFeatureTree.inOrder()` (the BST of option 8) | rooms and areas read by USEI06 |
| `type` | `String` | menu | not null, not blank (e.g. `restaurant`) |
| corner A, corner B | `double[3]` | menu | `[longitude, latitude, altitude in metres]`, finite, any order |

### Outputs
| Field | Type | Destination | Description |
| :--- | :--- | :--- | :--- |
| places found | `List<IndoorFeature>` (`find`) | callers | each once, sorted by id; empty if none |
| points found | `List<IndoorPoint>` (`findPoints`) | menu | one per place and level inside the region, sorted by id and altitude; empty if none |

### The provided map

`data/export-norteshopping.geojson`: 296 places, **278 establishments**, each on one level, so 278 points at 278 distinct coordinates: **278 nodes, height 9** (the minimum, ⌈log2(279)⌉), balanced. A box of 20 m × 20 m around Pizza Hut (level 1) finds 1 point and visits **28 of the 278 nodes**. A search of `restaurant` over the whole centre (−10 m to 10 m) finds **36 places**.

### Console example (option 9)

```
(after option 8, which loads the map)

Loaded 278 establishment point(s) in 278 node(s) of a balanced 3D tree of height 9, from the 296 place(s) of the BST.
Corners are: longitude latitude altitude, with the altitude in metres (level 0 = 0 m, level 1 = 5 m, level -1 = -5 m).

Type (amenity or shop, for example restaurant; Enter to go back): restaurant
Corner A (longitude latitude altitude): -8.6600 41.1750 -10
Corner B (longitude latitude altitude): -8.6500 41.1850 10
  way/1368406561 | Vitaminas | amenity restaurant | shop - | [-8.6545603, 41.1802384, 5 m]
  way/1368423116 | Bubbles & Pearls | amenity restaurant | shop - | [-8.6556750, 41.1809135, 5 m]
  ...
  way/1368472349 | Guacamole | amenity restaurant | shop - | [-8.6542863, 41.1798261, 2.5 m]
  ...
36 place(s) found.

Type (amenity or shop, for example restaurant; Enter to go back): restaurant
Corner A (longitude latitude altitude): -8.6600 41.1750 0
Corner B (longitude latitude altitude): -8.6500 41.1850 0
No places of type 'restaurant' found in the region.

Type (amenity or shop, for example restaurant; Enter to go back): abc
Corner A (longitude latitude altitude): -8.66 41.17
Invalid corner: '-8.66 41.17'. Type 3 numbers: longitude latitude altitude, for example -8.6560 41.1800 0.
```

---

## 🛠️ Step-by-step Plan (TDD: red → green → refactor)

| Step | Sub-issue | What | Status |
| :--- | :--- | :--- | :---: |
| 1 | #185 | Acceptance tests first, the tree and search ones disabled; signature-only stubs | Done |
| 2 | #186 | `LocalProjection` (D4) | Done |
| 3 | #187 | `IndoorKdTree.build`, `size`, `height`, `isBalanced`; then one node per distinct coordinate (D10) | Done |
| 4 | #188 | `IndoorKdTree.inRegion` with pruning (D11); `IndoorRegionSearch.find` / `findPoints` | Done |
| 5 | #189 | `RegionSearchUI`, back-office option 9, flag `feature.regionSearch` | Done |
| 6 | #190 | This readme, the sequence diagram, `qa-readme.md` template, Assigned Work table | Done |
| 7 | QA | Verification by Carlos Pires (`qa-readme.md`) | To do |

---

## ⚠️ Edge Cases

- A point **exactly on a limit** of the region is inside (all six faces).
- Corners given in any order (A above and to the right of B, or the values mixed between A and B) give the same region.
- A region with the same altitude on both corners is a flat slice: it returns the places at that altitude.
- A place on levels `0;1` with only one of its two points in the region is returned once, with only that level's altitude shown.
- A place whose polygon crosses the region but whose point on surface is outside is **not** returned (statement).
- Level 0.5 is at 2.5 m, negative levels are below 0 (FQ16).
- Two places at the same coordinate: one node, both returned, ordered by id (D10).
- Many points with the same value on one axis: they can sit on both sides of a node, which is why the search uses `≤` and `≥` (D11).
- No establishments in the file, or nothing of that type → empty list and "No places of type '...' found in the region.".
- A corner that is not 3 numbers → "Invalid corner: ..." and the option asks a new type; `NaN` or an infinite value → "Error: Corner A has an invalid value: NaN.".

---

## 🧪 Functional Tests / Validation

| Scenario | Test | Expected result |
| :--- | :--- | :--- |
| **TC-01** (D4) | `LocalProjectionTest` (7) | Reference at (0, 0); +0.001° of longitude at 41.18° ≈ 83.69 m; +0.001° of latitude ≈ 111.19 m; south-west negative; `of(places)` uses the lowest longitude and latitude; a single place is at (0, 0); empty list → (0, 0). |
| **TC-02** (AC1) | `IndoorKdTreeTest`: `onlyEstablishmentsAreIndexed`, `pointIsAtTheLocationAndAltitude`, `isBalancedForAnySizeAndOrder`, `balanceIsCountedInNodes` | Only establishments; point at the projected location and the level altitude; balanced with the minimum height for 0, 1, 2, 3, 7, 8 and 100 points in sorted, reversed and shuffled order; 100 establishments at 34 coordinates → 34 nodes, height 6. |
| **TC-03** (AC2) | `IndoorKdTreeTest`: `placeOnTwoLevelsGivesTwoPoints`, `placesWithTheSameCoordinatesAreBothKept`, `sameCoordinateIsOneNode`, `samePlaceOnTwoLevelsIsTwoNodes` | One point per level (z = 0 and 5) linked to the same place; two establishments at the same coordinate are one node with both. |
| **TC-04** (AC3) | `IndoorKdTreeTest.regionOverTwoLevels`; `IndoorRegionSearchTest`: `cornersInAnyOrder`, `regionOverSeveralLevels`, `decimalLevelAltitude` | Region from 0 m to 5 m gives levels 0 and 1; corners in any order; level 0.5 at 2.5 m. |
| **TC-05** (AC4) | `IndoorKdTreeTest`: `pointInsideIsFound`, `pointOnEachLimitIsFound`, `pointJustOutsideIsNotFound`, `searchSkipsBranches`, `nodeInsideGivesEveryEstablishment`, `sameResultAsCheckingEveryPoint`; `IndoorRegionSearchTest`: `onlyTheGivenType`, `typeMatchesAmenityOrShop`, `typeIsCaseSensitive`, `locationOutsideIsNotReturned`, `findPointsGivesTheLevelsFound` | Limits included on the six faces; just outside not found; fewer than 100 nodes visited for a small box; same result as checking every point with many equal values (50 random boxes); exact type, amenity or shop; location point only. |
| **TC-06** (AC5) | `IndoorRegionSearchTest`: `placeOnTwoLevelsIsReturnedOnce`, `amenityAndShopBothMatchingIsReturnedOnce`, `resultIsSortedById`, `nothingMatchesGivesEmptyList`, `emptyMapGivesEmptyList` | Each place once, sorted by id; empty list (not `null`). |
| **TC-07** (NFR01) | `IndoorKdTreeTest`: `nullArgumentsAreRejected`, `invalidBoxIsRejected`; `IndoorRegionSearchTest.invalidArgumentsAreRejected` | `IllegalArgumentException` with a clear message. |
| **TC-08** (AC1 to AC5) | `RegionSearchUITest` (9), `BackOfficeConsoleUITest` (3 for option 9) | Option 9 builds the tree from the BST of option 8, shows each place with its coordinates, only the levels inside, "No places ... found", several searches, invalid corner, `NaN`, "Load the map first (option 8)." without the BST, real map; hidden by `feature.regionSearch=false`. |
| **TC-09** | Back-office, option 8, Enter, Enter, option 9, `restaurant`, `-8.66 41.175 -10`, `-8.65 41.185 10`, Enter | 36 restaurants with their coordinates, then back to the menu. |

### How to run

From `JavaApp`, with JDK 21:

```bash
mvn -B clean verify
mvn -pl app-two -am compile exec:java -Dexec.mainClass=com.example.apptwo.Main
```

The back-office needs Oracle XE (NFR06) to start, even though option 9 does not use it. Run option 8 first: option 9 uses its BST.

---

# 🧪 QA & Test Documentation

See [QA & Test Documentation: USEI09](./qa-readme.md) (QA: Carlos Pires).

---

## 🧩 Related Modules & Classes

- **`shared-library`, `com.example.indoor`:** `LocalProjection`, `IndoorPoint`, `IndoorKdTree`, `IndoorRegionSearch` (new); `IndoorMapReader`, `IndoorFeature`, `MapReadResult`, `GeoPoint` (USEI06, not changed).
- **`app-two`, `com.example.apptwo.ui`:** `RegionSearchUI` (new), `BackOfficeConsoleUI` (option 9, `REGION_SEARCH_FLAG`); the BST comes from `IndoorPlacesUI` (option 8).
- **Tests:** `LocalProjectionTest` (7), `IndoorKdTreeTest` (17), `IndoorRegionSearchTest` (14), `RegionSearchUITest` (9), `BackOfficeConsoleUITest` (3 for option 9).
- **Data:** `JavaApp/data/export-norteshopping.geojson`.

---

## 🔄 Sequence Diagram

Every arrow is a call in the current code, for option 9: loading the map, building the projection and the tree, and one search.

![USEI09 sequence diagram](./sequence-diagram.svg)

Source: [`sequence-diagram.puml`](./sequence-diagram.puml).

---

## 📊 Report: Operations, Data Structures and Complexity

### 1. Operations and Data Structures Justification

**Operations**
* `LocalProjection.of(places)`: one pass for the lowest longitude and latitude; `x()` and `y()` are two subtractions and multiplications each (D4).
* `IndoorKdTree.build(places, projection)`: one point per establishment and level (D2, D3); sort the points by (x, y, z, id) and join equal coordinates in one node (D10); build the balanced tree over the nodes (D7).
* `IndoorKdTree.inRegion(min, max)`: from the root, add the points of every node inside the box, go left if `min[axis] ≤ v` and right if `max[axis] ≥ v` (D11). It counts the visited nodes.
* `IndoorRegionSearch.findPoints(type, a, b)`: validate, convert the corners with the same projection, `min`/`max` per axis (D8), `inRegion`, keep the type (D9), sort by id and altitude.
* `IndoorRegionSearch.find(type, a, b)`: `findPoints`, then one place per id in a `TreeMap`.
* `size`, `nodeCount`: kept; `height`, `isBalanced`: one traversal each.

**Data structures**
* **3D KD-Tree (`IndoorKdTree`, own nodes):** a region search is a range query on three coordinates at the same time. A list needs O(n) for every search; a `TreeMap` or a BST orders by one key only, so it could only cut one axis. The KD-Tree cuts x, y and z in turn and skips every branch that cannot have a point in the box (28 of 278 nodes for a 20 m box on the real map). The JCF has no KD-Tree (FQ13).
* **Node with a `List<IndoorPoint>` (D10):** the establishments at the same coordinate are in one node, sorted by id, so equal coordinates never make the tree deeper and the balance is counted in distinct coordinates.
* **`ArrayList<IndoorPoint>` / `ArrayList<Node>` for the build:** only added, sorted with `List.sort` and a `Comparator`, and read by index. The build sorts each sub-range in place (`subList(from, to).sort`), so there is no copy of the list per level.
* **`TreeMap<String, IndoorFeature>` for the result of `find`:** removes the repeated places and sorts by id in one step (D9).
* No `PriorityQueue` or other heap.

### 2. Theoretical Complexity Analysis

P = places in the map, n = points (one per establishment and level), d = nodes = distinct coordinates (d ≤ n), h = height of the tree = ⌈log2(d + 1)⌉, k = points inside the box (all types), m = points of the type inside the box (m ≤ k).

| Operation | Time | Extra space | Notes |
| :--- | :---: | :---: | :--- |
| `LocalProjection.of` | O(P) | O(1) | One pass |
| `x()`, `y()` | O(1) | O(1) | `R·cos(lat0)` computed once in the constructor |
| Create the points | O(P + n) | O(n) | One per establishment and level |
| Group by coordinate | O(n log n) | O(n) | One sort by (x, y, z, id) and one pass |
| Build the balanced tree | O(d log² d) | O(d) + O(h) stack | At each of the h levels the sub-ranges are sorted, O(d log d) per level. A build with median selection would give O(d log d); not needed for this size (278 nodes). |
| `IndoorKdTree.build` (total) | **O(P + n log n + d log² d)** | O(n) | |
| `size`, `nodeCount` | O(1) | O(1) | Kept |
| `height`, `isBalanced` | O(d) | O(h) | One traversal; `isBalanced` returns −1 as soon as a subtree is unbalanced |
| `inRegion` | **O(d^(2/3) + k)** worst case | O(k) + O(h) stack | The known bound of a balanced 3D KD-Tree: the box's faces cross at most O(d^(1−1/3)) nodes; every node inside adds its points. A small box is close to O(log d + k). |
| `findPoints` | **O(d^(2/3) + k + m log m)** | O(k) | Type filter O(k), sort O(m log m) |
| `find` | **O(d^(2/3) + k + m log m)** | O(m) | `TreeMap` of at most m places, O(m log m) |
| Option 9, load | O(P) + build | O(n) | Traverses the BST of USEI06 in order (`inOrder`, O(P)) and builds once; then each search as `findPoints` |

### 3. Empirical Study

The forum asks for the complexity analysis of each user story, like in Sprint 1, and has **not** confirmed the empirical study for Sprint 2 (FQ14 open). No timing benchmark was done. The real-map measurement above (278 nodes, height 9; 28 nodes visited for a small box) is the only one, and it shows the pruning.

---

## 🚧 Known Limitations

- **The tree does not change after it is built:** no insert or remove. To load another map, build a new tree (option 9 does it every time).
- **Flat-earth projection:** correct for a shopping centre (error of centimetres); not for large areas.
- **Corners converted with the projection of the places:** a corner far from the centre still works (large or negative metres).
- **`visitedNodes` is a field of the tree:** the last search's count; the tree is not meant to be searched by two threads at the same time.
- **Option 9 needs option 8 first** (same as options 10, 11 and 13): without the BST it only says to load the map.

---

## ❓ Open Points

- **FQ13 (own KD-Tree):** answered: own structure (D6).
- **FQ16 (altitude):** answered: 5 × level, decimal levels allowed (D5).
- **FQ18 (conversion to x, y):** answered: reference point and formula free, but documented and justified (D4).
- **FQ14 (report in Sprint 2):** answered in part: complexity analysis yes; empirical study not confirmed.
- **Coordinates shown in the result list:** answered on 14/11 (original coordinates mandatory), D12.
- **Order of the result (ESINF, 19/11):** no answer yet; sorted by id (D9).
- **Menu option number:** 9; USEI07 is 10, USEI08 is 11, USLP07 is 12 and USEI10 is 13.
- **Statement §7.2.2 data-structure rules:** not in the repository; the DoD box stays open until the team checks them.

---

## 🤖 Generative AI Use

* **Tool:** Claude Code.
* **Purpose:** Support for the tests, the code and this documentation (see [`doc/ai-usage-log.md`](../ai-usage-log.md)).

---

## 🏁 Definition of Done (DoD) for this US

### Functionality and QA
- [x] AC1 to AC5 verified by someone other than the author, and the result registered in [qa-readme.md](./qa-readme.md).
- [x] Each AC covered by automated tests with the AC id in its `@DisplayName`.
- [x] Real map checked: 278 establishments, 278 nodes, height 9, balanced; 36 restaurants in the whole centre.

### Code quality
- [x] Own 3D KD-Tree, balanced, one node per distinct coordinate; no heap, no library.
- [ ] Data-structure rules of the Sprint 2 statement followed (§7.2.2).
- [x] Javadoc on every public class and method; complexity in this readme.
- [x] Unit tests written following TDD (#185) and passing (`mvn clean verify`, JDK 21).
- [x] Feature flag `feature.regionSearch`; no failing or disabled USEI09 tests in `main`.

### Report
- [x] Operations, data structures and their justification.
- [x] Time complexity.
- [ ] Empirical study, only if the forum confirms it for Sprint 2 (FQ14).

### Integration and documentation
- [x] Available from the back-office menu (option 9).
- [x] `doc/USEI09/readme.md` with the sequence diagram (`.puml` + `.svg`).
- [x] `doc/USEI09/qa-readme.md` template for QA.
- [x] Assigned Work table in `doc/readme.md` updated (DEV and QA).
- [ ] Generative AI use declared (§3.6) in [`doc/ai-usage-log.md`](../ai-usage-log.md).
- [ ] Hours registered, sub-issues closed, Status set to Done and issue closed.
