# [USEI10] Find the Nearest Amenity or Shop of a Specific Type

- **Priority:** P1
- **Story Points:** M
- **Module / Component:** `ESINF`
- **Status:** Done (QA #197 by João Teixeira: PASS WITH REMARKS, 22/11/2026; see [qa-readme.md](./qa-readme.md))

---

## 👤 User Story Description

**As a** Customer,
**I want to** find the nearest amenity or shop of a given type from where I am, on my level or on another one,
**So that** I can quickly reach the most convenient one.

**Source:** Project statement, §7.2.2, USEI10. The statement calls this user a "shopping center visitor"; in this project that is the Customer.

---

## 🚦 Definition of Ready (DoR)

- [x] **Clear User Story:** Story follows the standard *As a / I want to / So that* format.
- [x] **Acceptance Criteria Defined:** AC1 to AC6 agreed by the team.
- [x] **Dependencies Identified:** Depends on USEI06 (`IndoorFeature`, `IndoorMapReader`, option 8) and USEI09 (`IndoorKdTree`, `IndoorPoint`, `LocalProjection`).
- [x] **Inputs/Outputs Mapped:** Required data fields and error states are documented below.
- [x] **Estimation Complete:** Size M, sub-issues #192 to #197.
- [ ] **Tree build agreed in pair with the USEI09 developer** (#192).

---

## 💬 Customer Specifications & Clarifications

- The customer gives the current position as [longitude, latitude, altitude], the type being looked for (for example `restaurant` or `pharmacy`) and the category (amenity, shop or both).
- The search uses the 3D search tree of USEI09: the location point of each place and the altitude of each of its levels.
- Places on the same level and on other levels are compared with the same 3D distance.
- The type must match exactly, including upper and lower case.
- The result is the closest matching place, or an empty result when no place of that type exists. Neither the places nor the tree are changed.

### Assumptions (to be confirmed)

- The altitude is given in **metres**, like in USEI09 (level 0 = 0 m, level 1 = 5 m, level −1 = −5 m). The menu tells the user.
- The distance is the straight-line distance in metres, after converting longitude and latitude with the **same** `LocalProjection` used to build the tree (USEI09 D4).
- If several places are at exactly the same smallest distance (for example places sharing a point), the one with the **smallest id** is returned.
- The type typed by the user is trimmed; the comparison is case-sensitive (same rule as USEI06 and USEI09).

---

## ✅ Acceptance Criteria

- [x] **AC1 - Establishments only:** Given I am a Customer, When I search for the nearest place, Then only rooms and areas with an amenity or a shop are considered, each at its location point and the altitude of its level.
- [x] **AC2 - Several levels and shared points:** Given I am a Customer and places on several levels or places with the same coordinates, When I search, Then each place is considered at each of its levels and the result points to the original place.
- [x] **AC3 - Search criteria:** Given I am a Customer, When I start a search, Then I give my position [longitude, latitude, altitude], the type, and the category (amenity, shop or both).
- [x] **AC4 - Nearest on any level:** Given I am a Customer, When I search, Then I get the nearest matching place, comparing places on my level and on other levels with the same 3D distance.
- [x] **AC5 - Exact type:** Given I am a Customer, When I search for a type, Then only places whose type matches exactly, including upper and lower case, are considered.
- [x] **AC6 - Nothing found:** Given I am a Customer and there is no place of the requested type, When I search, Then I get an empty result and no place or tree is changed.

Verified by the DEV (see Validation) and by QA in #197 (João Teixeira, PASS WITH REMARKS, 22/11/2026).

---

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | Reuse the 3D tree of USEI09 (`IndoorKdTree`, one `IndoorPoint` per establishment and level, one node per distinct coordinate) and its `LocalProjection`; no second tree. | AC1 and AC2 are already true for that tree; one structure for both USs. |
| **D2** | New method in the tree: `IndoorKdTree.nearest(double[] target, Predicate<IndoorFeature> filter)`. The type filter is a parameter, so the tree stays general (all establishments). | The USEI09 tree holds every establishment; the nearest of a type needs the filter during the search, not after it. |
| **D3** | Nearest-neighbour search with pruning: check the points of the node, visit first the side of the target, then the other side only if `(target[axis] − v)² ≤ best²`. Points that fail the filter are visited but never become the best. | Skips branches that cannot hold a closer point; the filter keeps AC5. |
| **D4** | Distance = √(dx² + dy² + dz²) in metres. During the search the squared distance is compared (`squaredDistance`, no square root); the square root is only calculated for the answer. | AC4: same 3D distance on every level; the order of the distances does not change without the root. |
| **D5** | Category as an enum `PlaceCategory { AMENITY, SHOP, BOTH }` with `matches(IndoorFeature, String type)`: AMENITY → `type.equals(amenity)`, SHOP → `type.equals(shop)`, BOTH → either. | AC3 and AC5 in one place; no strings for the category. |
| **D6** | `nearest` keeps **every** point at the smallest distance (ties), sorted by id. `IndoorNearestSearch.find` returns the first one as an `Optional<NearestPlace>`: empty when nothing matches (AC6). | One answer for the customer; with a tie the result is always the same (smallest id). |
| **D7** | `NearestPlace(place, altitude, distance)`: the **original** `IndoorFeature` (not a copy, AC2), the altitude of the level where it was found and the 3D distance. | The UI shows the place, its level and how far it is. |
| **D8** | `IndoorNearestSearch` is the only class the UI calls: `of(places)` builds the projection and the tree once; `find(position, type, category)` validates, converts the position with the same projection and calls the tree. It never changes the places or the tree. | AC6; no business logic in the UI. |
| **D9** | Back-office **option 13**, "Find the nearest amenity or shop of a type (KD-Tree)". It uses the places loaded by option 8 (`IndoorPlacesUI.places()`); without them, "Load the map first (option 8)." | Same map as USEI07 (option 10), loaded once; the map is read and kept only in the back-office. Options 11 and 12 belong to USEI08 and USLP07. |
| **D10** | Feature flag `feature.nearestPlace` (`BackOfficeConsoleUI.NEAREST_FLAG`), read like the other options of the menu. Off: "This feature is not available yet." | Trunk-based development, no unfinished code active in `main`. |

---

## 🛠️ Implementation

| Class | Module | Responsibility |
| :--- | :--- | :--- |
| `PlaceCategory` | `shared-library`, `com.example.indoor` | Enum AMENITY, SHOP, BOTH; `matches(place, type)` with the exact type (AC3, AC5, D5). |
| `NearestPlace` | `shared-library`, `com.example.indoor` | Record (place, altitude, distance): the result of the search (D7). |
| `IndoorKdTree` (USEI09) | `shared-library`, `com.example.indoor` | New methods `nearest(target, filter)`, private `nearest(node, target, filter, best)`, `squaredDistance`, and the inner class `Best` (smallest squared distance and its points) (AC4, D2, D3, D4). |
| `IndoorNearestSearch` | `shared-library`, `com.example.indoor` | `of(places)` builds the projection and the tree; `find(position, type, category)` validates, converts and searches; private `distance` (AC1 to AC6, D6, D8). |
| `NearestPlaceUI` | `app-two`, `com.example.apptwo.ui` | Asks the type (Enter to go back), the category (1 amenity, 2 shop, 3 both) and the position (longitude latitude altitude); shows the place, the altitude of its level and the distance. Several searches until Enter. Only reads and prints. |
| `BackOfficeConsoleUI` | `app-two`, `com.example.apptwo.ui` | Option 13 behind `feature.nearestPlace` (D9, D10). |

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USEI06:** `IndoorFeature`, `IndoorMapReader` and option 8 (the loaded places).
- **USEI09:** `IndoorKdTree`, `IndoorPoint`, `LocalProjection` (pair session #192).

### Downstream Dependencies (Impacted by this story)
- **None** in Sprint 2.

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| `type` | String | Yes | Console | `restaurant`, `pharmacy`; exact case; Enter goes back |
| `category` | `PlaceCategory` | Yes | Console | 1 amenity, 2 shop, 3 both |
| `position` | `double[3]` | Yes | Console | `-8.6555 41.1805 0`: longitude and latitude in degrees, altitude in metres (level 1 = 5) |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| Nearest place | `Optional<NearestPlace>` | Console | "Nearest: " + `IndoorFeature.toString()`, then "at the level of altitude 5 m, 31.26 m away" |
| Messages | String | Console | "Loaded 278 establishment point(s) in a balanced 3D tree.", "No place of type spa found.", "Invalid category: choose 1, 2 or 3.", invalid position, "Load the map first (option 8).", "This feature is not available yet." |

### The provided map

| Measure | Value |
| :--- | ---: |
| Establishment points in the 3D tree (one per establishment and level) | 278 |
| Position `-8.6555 41.1805 0`, `restaurant`, amenity | `way/1368433642` "Malandrinho do Pombal", level 1 (altitude 5 m), 31.26 m away |

The example shows AC4: the nearest restaurant is on the level above the customer.

---

## ⚠️ Edge Cases

- **No place of that type (AC6):** "No place of type ... found."; nothing is changed.
- **Type with another case (AC5):** `Cafe` and `CAFE` do not find `cafe`.
- **Place with amenity and shop:** found with the category of each type, and with BOTH.
- **Place on several levels (AC2):** each level is a point; the nearest level is returned, with its altitude.
- **Places sharing the same point (AC2):** the one with the smallest id is returned.
- **Nearest on another level (AC4):** returned if its 3D distance is the smallest.
- **Position outside the shopping centre:** still works; the nearest is found.
- **Position that is not 3 numbers, or NaN / infinite:** a message; the screen asks again.
- **Invalid category:** "Invalid category: choose 1, 2 or 3."
- **Option 8 not used first:** "Load the map first (option 8)."

---

## 🚧 Known Limitations

- **Straight-line distance:** walls, stairs and lifts are not considered; the nearest in a straight line may not be the nearest to walk to.
- **Filter during the search:** when the type is rare (or missing), few branches can be skipped, so the search tends to O(n).
- **Only one place on a tie:** places at the same distance are all found by the tree, but only the smallest id is shown.
- **Option 8 must be used first in the same session:** the places are not kept after the application closes.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC1) | Option 8 (default map), then option 13 | "Loaded 278 establishment point(s) in a balanced 3D tree." |
| **TC-02** (AC3, AC4) | Type `restaurant`, category 1, position `-8.6555 41.1805 0` | `way/1368433642` Malandrinho do Pombal, altitude 5 m, 31.26 m away (another level) |
| **TC-03** (AC5) | Type `Restaurant`, category 1, same position | "No place of type Restaurant found." |
| **TC-04** (AC6) | Type `spa`, category 3 | "No place of type spa found." |
| **TC-05** (AC3) | Category `4` | "Invalid category: choose 1, 2 or 3." |
| **TC-06** | Position `abc` or only two numbers | Invalid position message; asks again |
| **TC-07** (D10) | Run with `-Dfeature.nearestPlace=false`, option 13 | "This feature is not available yet." |
| **TC-08** (D9) | Option 13 before option 8 | "Load the map first (option 8)." |

### Automated tests

| Test class | Tests |
| :--- | :--- |
| `IndoorNearestSearchTest` (8) | `AC1_onlyEstablishmentsAreSearched`, `AC2_placeFoundAtEachLevel`, `AC2_samePointGivesTheSmallestId`, `AC3_categoryFiltersAmenityShopOrBoth`, `AC4_nearestOnAnyLevel`, `AC5_exactType`, `AC6_nothingFound` (tree size and nodes unchanged), `invalidInputIsRefused` |
| `NearestPlaceUITest` (8, `app-two`) | `loadsTheEstablishments`, `searchShowsTheNearestPlace`, `categoryIsUsed`, `unknownTypeShowsMessage`, `severalSearches`, `invalidCategoryShowsMessage`, `invalidPositionShowsMessage`, `mapNotLoadedShowsMessage` |
| `BackOfficeConsoleUITest` (3 new, `app-two`) | `nearestIsHiddenWhenFlagIsOff`, `option13WithoutMapAsksToLoadIt`, `option13FindsTheNearestPlace` |

19 tests, all passing on 2026-11-19 (`mvn clean verify`, JDK 21). The existing 17 tests of `IndoorKdTreeTest` (USEI09) still pass. TC-01 and TC-02 were also run in the back-office.

### How to run

From the `JavaApp` folder:

```
mvn clean verify
mvn -pl app-two -am compile exec:java -Dexec.mainClass=com.example.apptwo.Main
```

Then option 8 (Enter for the default map, Enter again to go back), and option 13.

---

## 📊 Operations and Complexity

p = points in the 3D tree (one per establishment and level), t = points tied at the smallest distance (normally 1).

| Operation | Time | Space | Notes |
| :--- | :---: | :---: | :--- |
| `IndoorNearestSearch.of` | O(p log² p) | O(p) | `LocalProjection.of` and `IndoorKdTree.build` (USEI09: sort by the axis at each level) |
| `IndoorKdTree.nearest` (AC4) | O(log p) on average; O(p) worst case | O(log p + t) | Recursion depth plus the tied points; worst case when the type is rare or missing (no branch can be skipped) |
| `squaredDistance` | O(1) | O(1) | dx² + dy² + dz², no square root |
| `PlaceCategory.matches` | O(1) | O(1) | One or two `equals` of short texts |
| `IndoorNearestSearch.find` | as `nearest` | O(log p + t) | O(1) validation and projection, then `nearest`; `distance` (one square root) in O(1) |
| Linear search (for comparison) | O(p) always | O(1) | Every point checked |

The complexity of each method is also written in its Javadoc.

- **3D-Tree (USEI09, own class):** splits the space on x, y and z, so whole branches farther than the best distance found are skipped.
- **Squared distance:** the order of the distances is the same without the square root, so it is only calculated for the answer.
- **Predicate as a parameter:** the same tree serves USEI09 (region) and USEI10 (nearest of a type).

The full report (empirical study with the medium and large datasets) is only done if the forum confirms it for Sprint 2.

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USEI10 Find the nearest amenity or shop of a specific type](./qa-readme.md)

---

## 🧩 Related Modules & Classes

- **USEI06 (`shared-library`):** `IndoorFeature`, `IndoorMapReader`
- **USEI09 (`shared-library`):** `IndoorKdTree` (new method `nearest`), `IndoorPoint`, `LocalProjection`
- **New (`shared-library`, `com.example.indoor`):** `PlaceCategory`, `NearestPlace`, `IndoorNearestSearch`
- **UI (`app-two`):** `NearestPlaceUI` (new), `BackOfficeConsoleUI` (option 13, `NEAREST_FLAG`)
- **Tests:** `IndoorNearestSearchTest`, `NearestPlaceUITest`, `BackOfficeConsoleUITest`

---

## 🔄 Sequence Diagram

![Sequence diagram](sequence-diagram.svg)

(Source: `sequence-diagram.puml`)

Every arrow is a call in the current code, for option 13: the build of the tree from the places of option 8 and the nearest search.

---

## 🤖 Generative AI Use

- **Tool:** Claude, used as support for the documentation and the design.

---

## 🏁 Definition of Done (DoD)

- [x] Acceptance Criteria verified by someone other than the author (`doc/USEI10/qa-readme.md`, #197)
- [x] Javadoc and unit tests (TDD) written and passing (`mvn clean verify`)
- [x] Unfinished code behind a feature flag, no failing tests in `main`
- [ ] Merged into `main` through a reviewed PR linked to this issue
- [x] `doc/USEI10/readme.md` and `qa-readme.md` complete, with diagrams (.puml + SVG)
- [x] Assigned Work table in `doc/readme.md` updated (DEV and QA)
- [x] Available from the back-office menu (option 13)
- [x] Data-structure rules of the Sprint 2 statement followed (§7.2.2)
- [x] Operations and complexity noted in the readme; full report (empirical study with the medium and large datasets) only if the forum confirms it for Sprint 2
- [x] Images and figures in SVG (NFR05)
- [x] Generative AI use declared, if used (§3.6)
- [ ] Hours registered, sub-issues closed, Status set to Done