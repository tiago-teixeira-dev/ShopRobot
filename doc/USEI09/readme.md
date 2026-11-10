# [USEI09] Find Amenities and Shops Within a 3D Region

- **Priority:** P0
- **Size:** L (18 h in sub-issues: DEV 16 h, QA 2 h)
- **Module / Component:** `ESINF` (`shared-library`, package `com.example.indoor`; menu in `app-two`)
- **Status:** In progress (readme written before the code)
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
- [x] **Gaps in the statement decided:** conversion to metres, altitude, type matching, region corners and duplicates are decisions D1 to D9 below.
- [x] **Work split** in sub-issues with hours (see the plan).
- [ ] **Open with the forum:** FQ13 (own KD-Tree), FQ14 (report in Sprint 2), FQ16 (altitude = 5 × level), FQ18 (conversion to x, y). Until answered, the decisions below hold.

---

## 💬 What the statement says (short)

- The type is an **amenity or shop value** (restaurant, cafe, clothes, pastry...). The region is given by **two opposite corners** `[longitude, latitude, altitude]`.
- Only places classified as room or area **with an amenity or a shop** go into the tree.
- Each place is indexed by its **point on surface** and by the **altitude of its level**. A place belongs to the region only if that **point** is inside it, even if the polygon crosses the region.
- Longitude and latitude are first converted to **metres** (x, y). The tree is a **KD-Tree with 3 dimensions** [x, y, z], built **height-balanced**.
- The search must **skip the branches** that cannot be inside the region. Results: no duplicates, empty collection when nothing matches.

---

## ✅ Acceptance Criteria

- [ ] **AC1 - 3D tree of establishments:** Given I am a Retailer Administrator and the places loaded in USEI06, When the 3D search tree is built, Then it is balanced and holds only the rooms and areas with an amenity or a shop, each at its location point and the altitude of its level.
- [ ] **AC2 - Several levels and shared points:** Given I am a Retailer Administrator and places on several levels or places with the same coordinates, When the 3D search tree is built, Then each place is represented at each of its levels and keeps a link to its original place.
- [ ] **AC3 - Region over several levels:** Given I am a Retailer Administrator, When I give a type and two opposite corners [longitude, latitude, altitude], Then the region they define can include several levels.
- [ ] **AC4 - Only places inside the region:** Given I am a Retailer Administrator and a region, When I search, Then I get only the places of that type whose location point is inside the region, limits included, even if part of their area crosses it.
- [ ] **AC5 - Results without duplicates:** Given I am a Retailer Administrator, When the search ends, Then I get every matching place once, or an empty result when nothing matches.

---

## 🧭 Assumed Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | The input is the list `MapReadResult.features()` of `IndoorMapReader`. The tree of USEI06 (`IndoorFeatureTree`, #167) is **not needed**: the altitude comes from `IndoorFeature.altitudeAt(level)` (5 m per level, FQ16). | USEI09 must not wait for #167. The altitude rule already exists in one place. |
| **D2** | Only places where `isEstablishment()` is true (shop or amenity) are indexed. | AC1. |
| **D3** | **One tree point per place and per level.** A place with levels `[0, 1]` gives 2 points with the same x, y and z = 0 m and z = 5 m. Each point keeps the original `IndoorFeature`. | AC2. |
| **D4** | Conversion to metres (equirectangular, flat-earth): `x = R · cos(lat0) · (lon − lon0)`, `y = R · (lat − lat0)`, angles in radians, `R = 6,371,000 m`. The reference point `(lon0, lat0)` is the **lowest longitude and lowest latitude of the places loaded**. The **same projection** converts the places and the corners of the region. | Simple, and the error is a few centimetres in a 400 m × 450 m centre. FQ18 asks the forum. |
| **D5** | The altitude of the corners is in **metres** (level 0 = 0 m, level 1 = 5 m, level −1 = −5 m). The menu tells the user. | The tree and USEI10 use metres. The statement says "altitude". |
| **D6** | **Own KD-Tree** (no library), axes in the order x, y, z by depth. | The JCF has no KD-Tree (FQ13). |
| **D7** | **Balanced build:** sort the points by the axis of the level, take the middle point (`n / 2`) as the node, build the left side with the points before it and the right side with the points after it. The two sides never differ by more than one point, so the heights of the two subtrees never differ by more than one. | AC1 ("height-balanced"). |
| **D8** | **Inclusive region:** the two corners are normalised per axis (`min`, `max`), whatever their order. A point is inside if `min ≤ c ≤ max` on the three axes. | AC3, AC4. |
| **D9** | The type must be **equal** (upper and lower case count) to the `amenity` **or** the `shop` value of the place. A place is returned **once**, with its points on several levels merged by `id`, **sorted by id**. An empty list, never `null`, when nothing matches. | AC4, AC5. Same case rule as USEI10 (FQ17). |

---

## 🔒 Non-Functional Requirements

- **Own structure, no heap, no library for the tree** (D6). Check the data-structure rules of §7.2.2 of the statement before the PR.
- **Validation (NFR01):** null or empty type, null corner or a corner without 3 values, `NaN` or infinite values → `IllegalArgumentException` with a clear message.
- **Javadoc** on every public class and method; **CamelCase**; no business logic in the UI; **text UI only**.
- Behind a **feature flag** until it works (same pattern as `IMPORT_FLAG` in `BackOfficeConsoleUI`).
- Figures in **SVG** (`.puml` + `.svg`, `./generate-diagrams.sh`). Declare any AI use in `doc/ai-usage-log.md` (§3.6).

---

## 🔗 Dependencies

- **Upstream:** USEI06 reader (`IndoorMapReader`, `IndoorFeature`, `MapReadResult`), done. The point on surface (#166, Gonçalo) is merged: `IndoorFeature.getLocation()` is a point always inside the polygon (`PointOnSurface`), no longer the bounding-box centre. The tests of USEI09 build the places by hand, so they do not depend on it; the real file only changes which places fall inside a region.
- **Downstream:** **USEI10** (Tiago) reuses the tree and the projection for the nearest search. So the tree is general (all establishments) and the **type filter is outside the tree** (see the plan). Agree with Tiago the class names and `inRegion` before the pair session.

---

## 📥 Input & Output Data

### Inputs
| Field | Type | Source | Constraints |
| :--- | :--- | :--- | :--- |
| places | `List<IndoorFeature>` | `IndoorMapReader.read(path).features()` | rooms and areas read by USEI06 |
| `type` | `String` | menu | not null, not blank (e.g. `restaurant`) |
| corner A, corner B | `double[3]` | menu | `[longitude, latitude, altitude in metres]`, finite, any order |

### Outputs
| Field | Type | Destination | Description |
| :--- | :--- | :--- | :--- |
| places found | `List<IndoorFeature>` | menu | each once, sorted by id; empty if none |

---

## 🛠️ Step-by-step Plan (TDD: red → green → refactor)

Work on a short branch. After every step run `mvn clean verify`. Red tests exist only locally; before a commit reaches `main`, disable what is not done with `@Disabled("USEI09 ...")`. Put the AC id in each test name or `@DisplayName` (e.g. `AC4 - the limits are included`).

### Step 1 · Write the tests first (3 h)

Create the tests below. They fail (or are disabled) until the step that makes them pass. Build the places **by hand** with `new IndoorFeature(...)` (see `IndoorFeatureTreeTest`), not from the map file.

| File | Tests (AC) |
| :--- | :--- |
| `LocalProjectionTest` | the reference point is `(0, 0)`; +0.001° of longitude at latitude 41.18 ≈ 83.69 m on x and 0 on y; +0.001° of latitude ≈ 111.19 m on y and 0 on x (tolerance 0.01 m); a point south-west of the reference gives negative values. |
| `IndoorKdTreeTest` | **AC1** only establishments are indexed (a room without shop or amenity is not); `size` is right; `isBalanced()` is true for 0, 1, 2, 3, 7, 8 and 100 points, also with the places in random order. **AC2** a place with levels `[0, 1]` gives 2 points (z = 0 and z = 5) that point to the same place; two places with the same coordinates are both kept. |
| `IndoorKdTreeTest` (region) | **AC3** corners in any order give the same points; a region from z = 0 to z = 5 returns places of level 0 and level 1. **AC4** a point inside is found; a point **on** each limit (x, y, z min and max) is found; a point just outside on each axis is not. The search **skips branches**: with 100 points and a small region, `visitedNodes()` is lower than 100. |
| `IndoorRegionSearchTest` | **AC4** only the given type; the type matches the amenity or the shop value; `Restaurant` does not match `restaurant`; a place whose polygon crosses the region but whose location is outside is not returned. **AC5** a place on 2 levels, both inside, is returned once; the result is sorted by id; nothing matches → empty list; empty map → empty list. Invalid arguments → `IllegalArgumentException`. |
| `RegionSearchUITest` (`app-two`) | the menu reads a type and two corners, prints the places found, prints a message when there are none, and prints a clear message for a wrong number or a missing file. Same style as `OrderAssignmentUITest`. |

### Step 2 · Convert longitude and latitude to metres (2 h)

`LocalProjection` (shared-library, `com.example.indoor`):
1. Constructor `LocalProjection(double refLongitude, double refLatitude)`.
2. Factory `LocalProjection.of(List<IndoorFeature> places)` → the reference is the lowest longitude and lowest latitude (D4). Empty list → reference `(0, 0)`.
3. `double x(double longitude)` and `double y(double latitude)` with the formula of D4. `Math.toRadians`, `R` as a constant.
4. Keep this class to the two formulas; it knows nothing about places or the tree.

Done when `LocalProjectionTest` is green.

### Step 3 · Build the balanced 3D tree (4.5 h, pair with Tiago)

1. `IndoorPoint` (record or small class): `x`, `y`, `z` and the `IndoorFeature`. Method `coordinate(int axis)` returns x, y or z (0, 1, 2). It lets the tree code treat the three axes the same way.
2. `IndoorKdTree.build(List<IndoorFeature> places, LocalProjection projection)`:
   - for each establishment and each level of it, create one `IndoorPoint(projection.x(lon), projection.y(lat), IndoorFeature.altitudeAt(level), place)` (D2, D3);
   - build recursively (D7): `build(points, depth)` → axis = `depth % 3`; sort the sub-list by that axis; the middle point is the node; recurse on the left and right parts with `depth + 1`. Break ties by the feature id so the result is always the same.
3. Methods needed by the tests: `size()`, `height()`, `isBalanced()`. Same meaning as in `IndoorFeatureTree` (height 0 when empty).
4. A private `Node` class (`point`, `axis`, `left`, `right`). The recursion is shallow: the height is about log2 n.

Done when the AC1 and AC2 tests are green.

### Step 4 · Search the region and skip branches (3 h)

1. `IndoorKdTree.inRegion(double[] min, double[] max)` → `List<IndoorPoint>`. Recursive:
   - if the node is null, return;
   - if the node's point is inside the box (`min[i] ≤ c[i] ≤ max[i]` for the three axes), add it;
   - let `v` = node's coordinate on its axis: visit the **left** only if `min[axis] ≤ v`; visit the **right** only if `max[axis] ≥ v`.
   - Use `≤` and `≥`, not `<` and `>`: after the sort, points equal to `v` can be on both sides, and the limits are inclusive (D8).
   - Count the visited nodes in a field for the pruning test (`visitedNodes()`, package-private).
2. `IndoorRegionSearch` (new class, the one the menu calls):
   - constructor `IndoorRegionSearch(List<IndoorFeature> places)`: builds the projection and the tree (D4, D7);
   - `List<IndoorFeature> find(String type, double[] cornerA, double[] cornerB)`: validate (NFR01) → convert the corners with the **same projection** → `min`/`max` per axis (D8) → `inRegion` → keep the points whose place has `amenity` or `shop` equal to `type` (D9) → collect the places in a `TreeMap<String, IndoorFeature>` by id (no duplicates, sorted) → return its values as a list.
   - getters `getTree()` and `getProjection()` for USEI10.

Done when all the tests of Step 1 except the UI one are green.

### Step 5 · Back-office menu option (1.5 h)

1. `RegionSearchUI` in `app-two/.../ui` (injected `Scanner`/`PrintStream`, like `OrderAssignmentUI`):
   - asks the map file (Enter = `data/export-norteshopping.geojson`, same as `DEFAULT_FILE`), reads it with `IndoorMapReader`, builds `IndoorRegionSearch`;
   - asks the **type**, then corner A and corner B as three numbers each (`longitude latitude altitude`), and says that the altitude is in metres: level 0 = 0 m, level 1 = 5 m;
   - prints one line per place (`IndoorFeature.toString()` already has id, name, levels and location) and the total, or "No places found".
2. `BackOfficeConsoleUI`: add the next free number of the menu (today 1 to 5 are used; **check `main` and the USEI06 to USEI08 options before choosing**), text "Find amenities and shops in a 3D region", behind a feature flag `feature.regionSearch`.
3. Wrong input (not a number, missing file, invalid type) → a clear message, the menu goes on.

### Step 6 · Documentation (2 h)

1. Update this readme: status, tests table with the real test names, final complexity and the real result of a search on the NorteShopping file.
2. `sequence-diagram.puml` + `.svg` (`./generate-diagrams.sh`): `RegionSearchUI → IndoorMapReader → IndoorRegionSearch → LocalProjection / IndoorKdTree.inRegion`. Only calls that exist in the code.
3. Add USEI09 to the **Assigned Work table** in `doc/readme.md` (DEV João, QA Carlos) and the row in `doc/ai-usage-log.md`.
4. Copy `qa-readme.md` from `doc/USEI04` for Carlos (empty template).

### Step 7 · Closing

`mvn clean verify` green · PR linked to the issue, reviewed, squash merge · QA by Carlos (`qa-readme.md`) · hours registered, sub-issues closed, Status = Done.

---

## ⚠️ Edge Cases

- A point **exactly on a limit** of the region is inside (all six faces).
- Corners given in the wrong order (A above and to the right of B) work the same.
- A region with the same altitude on both corners is a flat slice: it returns the places at that altitude.
- A place on levels `0;1` with only one of its two points in the region is returned once.
- A place whose polygon crosses the region but whose point on surface is outside is **not** returned (statement).
- Level 0.5 is at 2.5 m, negative levels are below 0 (FQ16).
- Two places at the same point: both returned, ordered by id.
- No establishments in the file, or nothing of that type → empty list.
- Many points with the same value on one axis (e.g. the same x): they can sit on both sides of a node, which is why the search uses `≤` and `≥`.

---

## 🧪 Functional Tests / Validation

Filled in at the end of Step 6 with the real test names. Each AC has at least one test (Step 1 table).

| Scenario | Test | Expected result |
| :--- | :--- | :--- |
| **TC-01** (AC1) | `IndoorKdTreeTest` | Only establishments indexed; balanced for any size and order. |
| **TC-02** (AC2) | `IndoorKdTreeTest` | One point per level, same place; equal coordinates kept. |
| **TC-03** (AC3) | `IndoorKdTreeTest`, `IndoorRegionSearchTest` | Corners in any order; region over several levels. |
| **TC-04** (AC4) | `IndoorKdTreeTest`, `IndoorRegionSearchTest` | Limits included; outside excluded; exact type; location point only; branches skipped. |
| **TC-05** (AC5) | `IndoorRegionSearchTest` | Each place once, sorted by id; empty list when nothing matches. |
| **TC-06** | `RegionSearchUITest` | Input, output and error messages of the menu. |

---

## 📊 Operations and Complexity (to confirm after the code)

n = points in the tree (one per establishment and level; the NorteShopping file has a few hundred), m = points inside the region, k = 3 dimensions.

| Operation | Time | Space | Notes |
| :--- | :---: | :---: | :--- |
| Projection of one coordinate | O(1) | O(1) | Two multiplications. |
| `build` | O(n log² n) | O(n) | A sort of O(n log n) at each of the log n levels. A median-selection build would give O(n log n); not needed for this size. |
| `isBalanced`, `height`, `size` | O(n) | O(log n) | One traversal (`size` can be a stored counter, O(1)). |
| `inRegion` | O(n^(1−1/k) + m) = O(n^(2/3) + m) worst case | O(log n) | Branches outside the region are skipped. Typical small region: close to O(log n + m). |
| `find` (type filter, dedup by id) | O(n^(2/3) + m log m) | O(m) | The `TreeMap` adds the log m. |

**Data-structure choices (for the report):**
- **KD-Tree (own class):** a region search is a range query on three coordinates at the same time. A list needs O(n) for every search; a `TreeMap` indexes one coordinate only. The JCF has no KD-Tree.
- **`TreeMap<String, IndoorFeature>` for the result:** removes duplicates and sorts by id in one step.
- **`ArrayList` for the sorted sub-lists in the build:** only read and sorted; `List.sort` with a `Comparator` is enough.

The full report (empirical study with the medium and large datasets) is written **only if the forum confirms it for Sprint 2 (FQ14)**; the operations and complexity above are required in any case.

---

## 🧩 Related Modules & Classes

- **Existing:** `IndoorMapReader`, `IndoorFeature` (`isEstablishment`, `getLevels`, `altitudeAt`, `getLocation`), `MapReadResult`, `GeoPoint` (`shared-library`, `com.example.indoor`); `BackOfficeConsoleUI`, `OrderAssignmentUI` (style to follow).
- **New:** `LocalProjection`, `IndoorPoint`, `IndoorKdTree`, `IndoorRegionSearch` (`shared-library`); `RegionSearchUI` (`app-two`).
- **Tests:** `LocalProjectionTest`, `IndoorKdTreeTest`, `IndoorRegionSearchTest` (`shared-library`); `RegionSearchUITest` (`app-two`).
- **Data:** `JavaApp/data/export-norteshopping.geojson`.

---

## 🔄 Sequence Diagram

To add in Step 6: `sequence-diagram.svg` (source `sequence-diagram.puml`).

---

# 🧪 QA & Test Documentation

See [QA & Test Documentation: USEI09](./qa-readme.md) (to create in Step 6, QA: Carlos Pires).

---

## ❓ Open Points

- FQ13, FQ14, FQ16, FQ18 on the forum (see DoR). If an answer changes D4, D5, D6 or the report, change this readme and the code in the same PR.
- Menu option number: depends on which USEI06 to USEI08 options are in `main` when Step 5 starts.
- The statement §7.2.2 data-structure rules: read them before the PR and tick the box in the DoD.
