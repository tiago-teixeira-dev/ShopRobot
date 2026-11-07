# [USEI10] Find the Nearest Amenity or Shop of a Specific Type

- **Priority:** P1
- **Story Points:** M
- **Module / Component:** `ESINF`
- **Status:** In progress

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
- [x] **Dependencies Identified:** Depends on USEI06 (`IndoorFeature`, `IndoorMapReader`) and USEI09 (`IndoorKdTree`, `IndoorPoint`, `LocalProjection`).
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
- If several places are at exactly the same smallest distance (for example places sharing a point), all of them are returned, sorted by id.
- The type typed by the user is trimmed; the comparison is case-sensitive (same rule as USEI06 and USEI09).

---

## ✅ Acceptance Criteria

- [ ] **AC1 - Establishments only:** Given I am a Customer, When I search for the nearest place, Then only rooms and areas with an amenity or a shop are considered, each at its location point and the altitude of its level.
- [ ] **AC2 - Several levels and shared points:** Given I am a Customer and places on several levels or places with the same coordinates, When I search, Then each place is considered at each of its levels and the result points to the original place.
- [ ] **AC3 - Search criteria:** Given I am a Customer, When I start a search, Then I give my position [longitude, latitude, altitude], the type, and the category (amenity, shop or both).
- [ ] **AC4 - Nearest on any level:** Given I am a Customer, When I search, Then I get the nearest matching place, comparing places on my level and on other levels with the same 3D distance.
- [ ] **AC5 - Exact type:** Given I am a Customer, When I search for a type, Then only places whose type matches exactly, including upper and lower case, are considered.
- [ ] **AC6 - Nothing found:** Given I am a Customer and there is no place of the requested type, When I search, Then I get an empty result and no place or tree is changed.

---

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | Reuse the 3D tree of USEI09 (`IndoorKdTree`, one `IndoorPoint` per establishment and level) and its `LocalProjection`; no second tree. | AC1, AC2 are already true for that tree; one structure for both USs. |
| **D2** | New method in the tree: `IndoorKdTree.nearest(double[] target, Predicate<IndoorFeature> filter)`. The type filter is a parameter, so the tree stays general (all establishments). | The USEI09 tree holds every establishment; the nearest of a type needs the filter during the search, not after it. |
| **D3** | Nearest-neighbour search with pruning: visit first the side of the target, then the other side only if `(target[axis] − v)² ≤ best²`. Points that fail the filter are visited but never become the best. | Skips branches that cannot hold a closer point; the filter keeps AC5. |
| **D4** | Distance = √(dx² + dy² + dz²) in metres. During the search the squared distance is compared (no square root). | AC4: same 3D distance on every level. |
| **D5** | Category as an enum `EstablishmentCategory { AMENITY, SHOP, BOTH }` with `matches(IndoorFeature, String type)`: AMENITY → `type.equals(amenity)`, SHOP → `type.equals(shop)`, BOTH → either. | AC3, AC5 in one place; no strings for the category. |
| **D6** | The result is a `List<IndoorFeature>`: empty when nothing matches (AC6); the places at the smallest distance otherwise (normally one), without repeated places, sorted by id. | The statement asks an "empty collection"; places sharing a point are all returned (AC2). |
| **D7** | `NearestEstablishmentSearch` is the only class the UI calls; it converts the position with the same projection and calls the tree. It never changes the places or the tree. | AC6; no business logic in the UI. |
| **D8** | Option in the **Shopping application** (`app-one`), because the user is the Customer. It reads the map file with `IndoorMapReader` the first time it is used. Feature flag `feature.nearestPlace`, read like `feature.listShops`. | The DoD asks the option in the application menu; trunk-based development. |

---

## 🛠️ Implementation Guide

### Order of work (TDD)

1. Pair session with the USEI09 developer on the tree build (#192).
2. `EstablishmentCategoryTest` → `EstablishmentCategory` (#193, #194)
3. `IndoorKdTreeTest` (nearest) → `IndoorKdTree.nearest` (#193, #194)
4. `NearestEstablishmentSearchTest` → `NearestEstablishmentSearch` (#193, #194)
5. `NearestPlaceUI` and the option in `ShoppingConsoleUI` (#195)

### `EstablishmentCategory` (`shared-library`, `com.example.indoor`)

```java
public enum EstablishmentCategory {
    AMENITY, SHOP, BOTH;

    /** AC5: true if the place has that exact type in this category (case-sensitive). */
    public boolean matches(IndoorFeature place, String type) { ... }
}
```

### `IndoorKdTree` (USEI09): new method

```java
/**
 * AC4: the points with the smallest distance to the target whose place passes the filter;
 * empty if no point passes it. Does not change the tree.
 *
 * @param target [x, y, z] in metres
 * @param filter which places count (type and category)
 */
public List<IndoorPoint> nearest(double[] target, Predicate<IndoorFeature> filter) { ... }

/** Squared distance between a point and the target, in square metres. */
private static double squaredDistance(IndoorPoint point, double[] target) { ... }
```

Package-private `visitedNodes()` (as in USEI09) to test the pruning.

### `NearestEstablishmentSearch` (`shared-library`, `com.example.indoor`)

```java
public class NearestEstablishmentSearch {

    private final IndoorKdTree tree;
    private final LocalProjection projection;

    /** Builds the projection and the 3D tree from the places of the map (USEI09). */
    public NearestEstablishmentSearch(List<IndoorFeature> places) { ... }

    /**
     * AC3 to AC6: the nearest places of that type and category from the position;
     * empty if there is none.
     */
    public List<IndoorFeature> findNearest(double longitude, double latitude, double altitude,
                                           String type, EstablishmentCategory category) { ... }

    /** Distance in metres from the position to a place at one of its levels (shown to the user). */
    public double distance(double longitude, double latitude, double altitude, IndoorPoint point) { ... }
}
```

`findNearest`: validate (blank type or null category → `IllegalArgumentException`) → `projection.x(longitude)`, `projection.y(latitude)` → `tree.nearest(target, place -> category.matches(place, type.trim()))` → places without repeats, sorted by id.

### `NearestPlaceUI` (`app-one`, `com.example.appone.ui`)

```java
public class NearestPlaceUI {

    static final String DEFAULT_MAP = "data/export-norteshopping.geojson";

    private final Scanner scanner;   // the same Scanner as ShoppingConsoleUI
    private final PrintStream out;
    private NearestEstablishmentSearch search;   // built the first time

    public NearestPlaceUI(Scanner scanner, PrintStream out) { ... }

    /** Asks the position (longitude latitude altitude), the type and the category (1 amenity, 2 shop, 3 both). */
    public void run() { ... }
}
```

`ShoppingConsoleUI`: new option "Find the nearest place", behind `feature.nearestPlace`.

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USEI06:** `IndoorFeature`, `IndoorMapReader`.
- **USEI09:** `IndoorKdTree`, `IndoorPoint`, `LocalProjection` (pair session #192).

### Downstream Dependencies (Impacted by this story)
- **None** in Sprint 2.

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| `longitude`, `latitude` | double | Yes | Console | `-8.6852 41.1803` (degrees) |
| `altitude` | double | Yes | Console | `5` (metres: level 1) |
| `type` | String | Yes | Console | `restaurant`, `pharmacy`; exact case |
| `category` | `EstablishmentCategory` | Yes | Console | 1 amenity, 2 shop, 3 both |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| Nearest place(s) | `List<IndoorFeature>` | Console | `IndoorFeature.toString()` and the distance, for example "at 23.4 m" |
| Messages | String | Console | "No place of that type was found.", "Invalid position.", "This feature is not available yet." |

---

## ⚠️ Edge Cases

- **No place of that type (AC6):** "No place of that type was found."; nothing is changed.
- **Type with another case (AC5):** `Restaurant` does not find `restaurant`.
- **Place with amenity and shop:** found with the category of each type, and with BOTH.
- **Place on several levels (AC2):** each level is a point; the nearest level counts; the place is shown once.
- **Places sharing the same point (AC2):** all of them are returned when they are the nearest.
- **Nearest on another level (AC4):** returned if its 3D distance is the smallest.
- **Position outside the shopping centre:** still works; the nearest is found.
- **Not a number in the position:** "Invalid position."; the menu goes on.
- **Map file missing:** clear message; the menu goes on.

---

## 🚧 Known Limitations

- **Straight-line distance:** walls, stairs and lifts are not considered; the nearest in a straight line may not be the nearest to walk to.
- **Filter during the search:** when the type is rare, many branches cannot be skipped, so the search tends to O(n).
- TODO: limitations found during the implementation and the QA.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC3) | Choose the option | Asks position, type and category |
| **TC-02** (AC4) | Position on level 1, type `restaurant`, category amenity | The nearest restaurant, with its distance |
| **TC-03** (AC4) | Position where a place on another level is nearer | The place on the other level |
| **TC-04** (AC5) | Type `Restaurant` | Not found if every value is `restaurant` |
| **TC-05** (AC6) | Type that does not exist | "No place of that type was found." |
| **TC-06** (D8) | Run with `-Dfeature.nearestPlace=false` | "This feature is not available yet." |

### Automated tests (planned)

| Test class | Tests |
| :--- | :--- |
| `EstablishmentCategoryTest` | `AC5_amenityMatchesExactType`, `AC5_shopMatchesExactType`, `AC5_bothMatchesEither`, `AC5_caseCounts`, `nonEstablishmentNeverMatches` |
| `IndoorKdTreeTest` (nearest) | `AC4_findsNearestOnSameLevel`, `AC4_findsNearestOnOtherLevel`, `AC2_placeOnTwoLevelsUsesNearestLevel`, `AC2_sharedPointReturnsEveryPlace`, `filterSkipsOtherTypes`, `AC6_emptyWhenNothingPasses`, `searchSkipsBranches` (`visitedNodes()` lower than n), `sameResultAsLinearSearch` (100 random points) |
| `NearestEstablishmentSearchTest` | `AC1_onlyEstablishmentsAreConsidered`, `AC3_categoryIsApplied`, `AC4_nearestAcrossLevels`, `AC6_emptyAndNothingChanged`, `invalidInputIsRefused` |
| `NearestPlaceUITest` (`app-one`) | `showsNearestPlaceAndDistance`, `showsMessageWhenNothingFound`, `invalidPositionShowsMessage` |

### How to run

From the `JavaApp` folder:

```
mvn clean verify
```

Then run `com.example.appone.Main` and choose "Find the nearest place".

---

## 📊 Operations and Complexity (to confirm after the code)

n = points in the 3D tree (one per establishment and level), m = places returned (normally 1).

| Operation | Time | Space |
| :--- | :--- | :--- |
| Build the tree (USEI09) | O(n log² n) (sort at each level) | O(n) |
| `IndoorKdTree.nearest` | O(log n) on average when the type is common; O(n) in the worst case (rare type, or all points equally far) | O(log n) (recursion) |
| `findNearest` | same as `nearest` + O(m log m) to sort the result | O(m) |
| Linear search (for comparison) | O(n) always | O(1) |

- **3D-Tree (USEI09, own class):** splits the space on x, y and z, so whole branches farther than the best distance found are skipped.
- **Squared distance:** the order of distances is the same without the square root, so it is only calculated for the answer.
- **Predicate as a parameter:** the same tree serves USEI09 (region) and USEI10 (nearest of a type).

The full report (empirical study with the medium and large datasets) is only done if the forum confirms it for Sprint 2.

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USEI10 Find the nearest amenity or shop of a specific type](./qa-readme.md)

---

## 🧩 Related Modules & Classes

- **USEI06 (`shared-library`):** `IndoorFeature`, `IndoorMapReader`
- **USEI09 (`shared-library`):** `IndoorKdTree` (new method `nearest`), `IndoorPoint`, `LocalProjection`
- **New (`shared-library`, `com.example.indoor`):** `EstablishmentCategory`, `NearestEstablishmentSearch`
- **UI (`app-one`):** `NearestPlaceUI` (new), `ShoppingConsoleUI` (new option)
- **Tests:** `EstablishmentCategoryTest`, `IndoorKdTreeTest`, `NearestEstablishmentSearchTest`, `NearestPlaceUITest`

---

## 🔄 Sequence Diagram

![Sequence diagram](sequence-diagram.svg)

(Source: `sequence-diagram.puml`)

---

## 🤖 Generative AI Use

- **Tool:** Claude, used as support for the documentation and the design.

---

## 🏁 Definition of Done (DoD)

- [ ] Acceptance Criteria verified by someone other than the author (`doc/USEI10/qa-readme.md`)
- [ ] Javadoc and unit tests (TDD) written and passing (`mvn clean verify`)
- [ ] Unfinished code behind a feature flag, no failing tests in `main`
- [ ] Merged into `main` through a reviewed PR linked to this issue
- [ ] `doc/USEI10/readme.md` and `qa-readme.md` complete, with diagrams (.puml + SVG)
- [ ] Assigned Work table in `doc/readme.md` updated (DEV and QA)
- [ ] Available from the application menu
- [ ] Data-structure rules of the Sprint 2 statement followed (§7.2.2)
- [ ] Operations and complexity noted in the readme; full report (empirical study with the medium and large datasets) only if the forum confirms it for Sprint 2
- [ ] Images and figures in SVG (NFR05)
- [ ] Generative AI use declared, if used (§3.6)
- [ ] Hours registered, sub-issues closed, Status set to Done