# [USLP13] Choose the default delivery spot near a place of the mall

- **Priority:** P0
- **Story Points:** M (8 h: DEV 7 h + QA 1 h)
- **Sub-issues:** #301 to #307 (#307 is the QA, by João Teixeira)
- **Module / Component:** Shopping application / `app-one`, `shared-library`, `database/`
- **Status:** To do

---

## 👤 User Story Description

**As a** Customer,
**I want to** choose, on a level of the mall, a spot near one of its places where my orders are delivered by default,
**So that** I do not have to say where to deliver each order.

The identified customer (USLP10) opens the delivery location option of the Shopping application. If a spot was already set, it is shown first. The customer then chooses a level and sees every place of that level imported from the map file (USLP07), except elevators, toilets and the food court. The chosen place gives the spot: its name, its level and its location point. The spot is saved for the customer and becomes the delivery location of the checkout (USLP16). The same level-then-place choice is used by USLP14 to set where a robot station is.

**Source:** Project statement, Sprint 3, USLP13.

---

## 🚦 Definition of Ready (DoR)

- [x] **Clear User Story:** *As a / I want to / So that* format, persona Customer.
- [x] **Acceptance Criteria Defined:** AC1 to AC5, copied from the issue.
- [x] **Dependencies Identified:** USLP07 (places with their point, done), USLP10 (identified customer, done), NFR08 (`PlsqlDao`, done).
- [x] **Inputs/Outputs Mapped:** see the sections below.
- [x] **Estimation Complete:** Size M, sub-issues #301 to #307 (8 h).
- [x] **Small & Actionable:** fits in Sprint 3; first story of the LAPR3 chain (unblocks USLP14 and USLP16).
- [ ] **Shopping menu option agreed in the team** (proposed: `5`, see D9).
- [ ] **New column agreed with the data model owner (NFR07)** (D1).

---

## 💬 Customer Specifications & Clarifications

- The spot is **near a place** of the mall: the customer does not type coordinates, only chooses a level and a place.
- The places are the ones imported from the map file by USLP07 (shops, crafts, amenities and elevators, each with one point inside its area).
- Elevators, toilets and the food court are not offered.
- The spot is the **default** delivery location: USLP16 uses it at checkout.

### Assumptions (to be confirmed in the forum)

| ID | Assumption | Reason |
| :--- | :--- | :--- |
| A1 | The excluded places are found by their data, not by their name: category `elevator` (`AREA_CATEGORY`), and types `toilets` and `food_court` (`AREA_TYPE` of the category `amenity`). | USLP07 R2 saves the OSM key as the category and its value as the type. A name such as "Food court" is not reliable. |
| A2 | A place is listed only on its **main level** (the lowest one), the level saved by USLP07 (A2 of USLP07). | `AREA` has one `level_id`; the other levels of the file are not stored. |
| A3 | Every level of `SHOPPING_LEVEL` is offered, also `0.5`, `1.25` and `1.5`. A level with no place that can be chosen shows "No places on this level." | USLP07 imports every level (AC1 of USLP07). |
| A4 | Choosing a new spot **replaces** the old one; there is one spot per customer. | "Delivered by default": one default. |
| A5 | The spot point is the point of the place (`AREA.latitude`, `AREA.longitude`), not a new point. | "The chosen place gives the spot: its name, its level and its location point." |

---

## ✅ Acceptance Criteria

- [ ] **AC1 - Spot near a place of the mall:** Given I am a Customer, When I set my delivery location, Then I choose a spot near an existing place of the mall.
- [ ] **AC2 - Current spot shown:** Given I am a Customer who already set a delivery spot, When I open the delivery location option, Then I see my current delivery spot.
- [ ] **AC3 - Level first:** Given I am a Customer, When I set my delivery location, Then I am first asked to choose the level of the delivery.
- [ ] **AC4 - Places of the level:** Given I am a Customer and I chose a level, When the places of that level are listed, Then I see every place imported from the map file on that level, except elevators, toilets and the food court, and I choose one of them as my spot.
- [ ] **AC5 - Spot confirmed:** Given I am a Customer and I chose a place, When my spot is saved, Then I see it as, for example, "Selected delivery spot in level 0, near FNAC (-8.65484336, 41.18130500)".

---

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | New column `CUSTOMER.delivery_area_id NUMBER(10)`, nullable, with a foreign key to `AREA`. Null = no spot yet. | The spot is a place, and the place already has its name, level and point. One column, no new table. Data model and data dictionary updated (NFR07). |
| **D2** | The spot is saved as the **area id**; the name, level and point are read from `AREA` and `SHOPPING_LEVEL` when it is shown. | No copied data: if the map is imported again (USLP07 A3, same `source_id`), the spot shows the updated name and point. |
| **D3** | The places of a level are filtered **in SQL** (`fn_get_places_by_level.sql`): only areas with a point (`latitude` and `longitude` not null, so the areas of USLP06 are left out), without the category `elevator` and the types `toilets` and `food_court` (A1). Ordered by name, then area id. | NFR09: the functions rely on SQL. One rule in one place. |
| **D4** | `fn_set_delivery_spot` checks the place again (exists, has a point, is not excluded) and raises `-20004` if not. | The database stays correct even if the Java check is skipped (same idea as USLP10 D3). |
| **D5** | The level and place choice is a **reusable class in `shared-library`**: `MallPlaceService` (domain) and `MallPlaceChooser` (console, receives the `Scanner` and the `PrintStream`). USLP13 and USLP14 use the same class. | The statement says USLP14 uses the same choice. One implementation, one set of tests. |
| **D6** | The places are shown numbered (`1. FNAC (shop, electronics)`); the customer types the number. Enter goes back without changes. | Names repeat (two Worten), so the name cannot be the key. |
| **D7** | `DeliverySpot` is an immutable record: area id, place name, level number, longitude, latitude. `toString()` gives the text of AC5. | One place formats the message; it is tested without the database. |
| **D8** | Format of AC5: `Selected delivery spot in level <L>, near <NAME> (<lon>, <lat>)`. The level is written without useless zeros (`0`, `0.5`, `-1`), like `MallPlaceReader.levelText` (USLP07). Longitude first, then latitude, each with **8 decimals** and a `.` (`Locale.ROOT`). | Same order and number of decimals as the example of AC5. |
| **D9** | Shopping menu option **5 - Delivery location** (today: 1 View Stores, 2 Place Order, 3 Browse products, 4 View cart, 0 Exit). To confirm with USLP16 before the menu step. | Lesson of Sprint 2: agree the option numbers early. |
| **D10** | Feature flag `feature.deliverySpot` (default `true`), read when the option is chosen. Off: "This feature is not available yet." | Trunk-based development, as USLP10 D9 and USLP12 D12. |
| **D11** | Business-rule errors are `IllegalArgumentException`; database errors are `DaoException`. The UI shows the message. | Same as USLP10 D11. |

---

## 🗄️ PL/SQL API (NFR08)

No `COMMIT` inside the functions; no procedures, collections or records (NFR09). One file per function in `database/functions/`, added to `database/04-functions.sql`; each one tested with an anonymous block in `database/tests/`, ending with `ROLLBACK` (NFR10). Only constructs taught in BDDAD.

| Function | Parameters (in this order) | Returns | Errors |
| :--- | :--- | :--- | :--- |
| `fn_get_levels` (exists, USLP04) | – | `SYS_REFCURSOR`: `level_number`, `name`, ordered | – |
| `fn_get_places_by_level.sql` | level number | `SYS_REFCURSOR`: `area_id`, `name`, `category`, `type`, `level_number`, `longitude`, `latitude`; only places that can be a spot (D3); ordered by name and area id | `-20002` level missing |
| `fn_get_delivery_spot` | customer id | `SYS_REFCURSOR` with one row (`area_id`, `name`, `level_number`, `longitude`, `latitude`) or no row if the customer has no spot | `-20002` customer id missing |
| `fn_set_delivery_spot` | customer id, area id | `NUMBER`: 1 when saved | `-20002` value missing; `-20003` customer not found; `-20004` place not found, without a point or excluded |

Draft of the new function (the Java side normalises nothing here; the rules are in SQL):

```sql
-- Lists the places of a level that can be a delivery spot (USLP13, USLP14).
CREATE OR REPLACE FUNCTION fn_get_places_by_level(p_level_number IN NUMBER)
RETURN SYS_REFCURSOR
IS
    v_places SYS_REFCURSOR;
BEGIN
    IF p_level_number IS NULL THEN
        RAISE_APPLICATION_ERROR(-20002, 'The level number is required.');
    END IF;

    OPEN v_places FOR
        SELECT a.area_id, a.name, c.name AS category, t.name AS type,
               l.level_number, a.longitude, a.latitude
        FROM AREA a
        JOIN SHOPPING_LEVEL l ON l.level_id = a.level_id
        JOIN AREA_TYPE t ON t.area_type_id = a.area_type_id
        JOIN AREA_CATEGORY c ON c.category_id = t.category_id
        WHERE l.level_number = p_level_number
          AND a.latitude IS NOT NULL AND a.longitude IS NOT NULL
          AND c.name <> 'elevator'
          AND (c.name <> 'amenity' OR t.name NOT IN ('toilets', 'food_court'))
        ORDER BY a.name, a.area_id;
    RETURN v_places;
END fn_get_places_by_level;
/
```

Change to the schema (`database/02-schema.sql`, NFR07):

```sql
ALTER TABLE CUSTOMER ADD delivery_area_id NUMBER(10);
ALTER TABLE CUSTOMER ADD CONSTRAINT FK_CUSTOMER_DELIVERY_AREA
    FOREIGN KEY (delivery_area_id) REFERENCES AREA (area_id);
```

---

## 🛠️ Implementation

| Class / file | Module | Responsibility |
| :--- | :--- | :--- |
| `MallPlaceOption` (record) | `shared-library`, `com.example.domain` | One place that can be chosen: area id, name, category, type, level, longitude, latitude. |
| `DeliverySpot` (record) | `shared-library`, `com.example.domain` | The spot of a customer; `toString()` gives the text of AC5 (D7, D8). |
| `MallPlaceDao` / `JdbcMallPlaceDao` (exists, USLP07) | `shared-library`, `com.example.dao` | New `findLevels()` and `findPlacesByLevel(level)` (D3, D5). |
| `DeliverySpotDao` / `JdbcDeliverySpotDao` | `shared-library`, `com.example.dao` | `findByCustomer(customerId)` and `save(customerId, areaId)`; turns `ORA-20004` into a `DaoException` with a clear message. |
| `MallPlaceService` | `shared-library`, `com.example.domain` | `levels()`, `placesOf(level)` (AC3, AC4). Used by USLP13 and USLP14 (D5). |
| `DeliverySpotService` | `shared-library`, `com.example.domain` | `current(customerId)` (AC2) and `choose(customerId, place)` (AC1, AC5): saves and returns the `DeliverySpot`. |
| `MallPlaceChooser` | `shared-library`, `com.example.console` | Console choice of a level and then a place (numbered, Enter goes back). Returns `Optional<MallPlaceOption>` (D5, D6). |
| `DeliverySpotUI` | `app-one`, `com.example.appone.ui` | Shows the current spot, runs the chooser, saves, prints AC5. No business rules. |
| `ShoppingConsoleUI` | `app-one`, `com.example.appone.ui` | Option 5 behind `feature.deliverySpot` (D9, D10). |
| `fn_get_places_by_level.sql`, `fn_get_delivery_spot.sql`, `fn_set_delivery_spot.sql` | `database/functions/` | PL/SQL API above. |

### Skeletons

```java
public record DeliverySpot(int areaId, String placeName, double level,
                           double longitude, double latitude) {

    /** Text of AC5, e.g. "Selected delivery spot in level 0, near FNAC (-8.65484336, 41.18130500)". */
    public String confirmation() {
        // TODO: level without useless zeros (D8), lon and lat with 8 decimals and Locale.ROOT
        return null;
    }
}

public class DeliverySpotService {

    private final DeliverySpotDao dao;

    public DeliverySpotService(DeliverySpotDao dao) { this.dao = dao; }

    /** AC2: the current spot of the customer, empty if none. */
    public Optional<DeliverySpot> current(String customerId) {
        // TODO: validate the id, then dao.findByCustomer
        return Optional.empty();
    }

    /** AC1, AC5: saves the place as the spot and returns it. */
    public DeliverySpot choose(String customerId, MallPlaceOption place) {
        // TODO: validate, dao.save(customerId, place.areaId()), build the DeliverySpot
        return null;
    }
}
```

```java
public class MallPlaceChooser {

    public MallPlaceChooser(MallPlaceService service, Scanner in, PrintStream out) { /* ... */ }

    /** AC3 then AC4: asks the level, then the place. Empty if the user goes back. */
    public Optional<MallPlaceOption> choose() {
        // TODO: list levels → read a number → list places of the level → read a number
        return Optional.empty();
    }
}
```

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USLP07:** the places with their category, type, main level and point (`AREA`).
- **USLP10:** the identified customer (`ShoppingConsoleUI.customer`).
- **NFR08:** `PlsqlDao`, `callForList`, `callForInt`.

### Downstream Dependencies (Impacted by this story)
- **USLP14:** reuses `MallPlaceService`, `MallPlaceChooser` and `fn_get_places_by_level.sql` to place a robot station.
- **USLP16:** the checkout reads the spot (`fn_get_delivery_spot` / `DeliverySpotDao`) as the delivery location (`CUSTOMER_ORDER.area_id`).
- **USLP17 / USLP18:** the spot is the last stop of each route.

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| Customer | `Customer` | Yes | `ShoppingConsoleUI` (USLP10) | `C0176` |
| Level | number shown in the list | Yes | Console | `3` → level `0`; Enter goes back |
| Place | number shown in the list | Yes | Console | `12` → `FNAC`; Enter goes back |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| Spot | `CUSTOMER.delivery_area_id` | Oracle XE | area id of the place |
| Messages | String | Console | "Current delivery spot in level 0, near FNAC (...)", "You have no delivery spot yet.", "No places on this level.", "Invalid option.", "Selected delivery spot in level 0, near FNAC (-8.65484336, 41.18130500)", "This feature is not available yet." |

---

## ⚠️ Edge Cases

- **No spot yet (AC2):** "You have no delivery spot yet." and the level is asked.
- **Level with no place that can be chosen:** "No places on this level."; the level is asked again.
- **Number outside the list, text or empty:** "Invalid option." / Enter goes back; nothing is saved.
- **Place removed or changed between the list and the save:** `-20004` → "This place cannot be a delivery spot."; nothing is saved.
- **Two places with the same name (two Worten):** both listed; the number tells them apart (D6).
- **Map imported again (USLP07 A3):** the spot keeps the same area and shows its new data (D2).
- **Database down:** "Error: ..." and back to the menu.

---

## 🚧 Known Limitations

- **Main level only (A2):** a place on several levels is only offered on its lowest level.
- **Precision of the point:** `AREA.latitude` and `longitude` are `NUMBER(10,7)`, so the 8th decimal of AC5 is always `0` (for example `-8.65484340`).
- **Excluded types are fixed in SQL (A1):** a new type to exclude means changing `fn_get_places_by_level.sql` and `fn_set_delivery_spot`.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC3) | Option 5 with a customer without a spot | "You have no delivery spot yet.", then the list of levels |
| **TC-02** (AC4) | Choose level 0 | Places of level 0 numbered; no elevator, toilets or food court |
| **TC-03** (AC1, AC5) | Choose FNAC | "Selected delivery spot in level 0, near FNAC (lon, lat)" |
| **TC-04** (AC2) | Open option 5 again | "Current delivery spot in level 0, near FNAC (...)" shown first |
| **TC-05** (A4) | Choose another place | The new spot replaces the old one |
| **TC-06** | Type `abc` or `999` | "Invalid option."; nothing saved |
| **TC-07** (D10) | Run with `-Dfeature.deliverySpot=false` | "This feature is not available yet." |

### Automated tests (planned, TDD #301)

| Test class | Tests |
| :--- | :--- |
| `DeliverySpotTest` | `AC5_confirmationText`, `levelWithoutUselessZeros`, `negativeAndHalfLevels`, `eightDecimalsWithDot` |
| `DeliverySpotServiceTest` (Mockito) | `AC2_currentSpotIsReturned`, `AC2_noSpotIsEmpty`, `AC1_chosenPlaceIsSaved`, `invalidCustomerIsRefused`, `databaseErrorIsPassedOn` |
| `MallPlaceServiceTest` (Mockito) | `AC3_levelsAreListed`, `AC4_placesOfTheLevel` |
| `JdbcDeliverySpotDaoTest` (Mockito) | `findReturnsTheSpot`, `findReturnsEmpty`, `saveCallsTheFunction`, `excludedPlaceGivesClearMessage` |
| `MallPlaceChooserTest` | `levelThenPlace`, `enterGoesBack`, `invalidNumberAsksAgain`, `emptyLevelShowsMessage` |
| `DeliverySpotUITest` (fakes) | `AC2_currentSpotShownFirst`, `AC5_savedSpotIsConfirmed`, `flagOffShowsMessage` |
| `database/tests/test-fn_get_places_by_level.sql` | places of level 0; no elevator, toilets or food court; area without point left out; missing level `-20002` |
| `database/tests/test-fn_get_delivery_spot.sql` | no spot → no row; spot → one row; missing id `-20002` |
| `database/tests/test-fn_set_delivery_spot.sql` | saved; replaced; unknown customer `-20003`; elevator `-20004`; missing value `-20002` |

### How to run

From the `JavaApp` folder:

```
mvn -B clean verify
mvn -q -pl shared-library install -DskipTests
mvn -q -pl app-one exec:java
```

PL/SQL, connected as SHOPROBOT, from the repository folder:

```
@database/02-schema.sql
@database/03-base-data.sql
@database/04-functions.sql
@database/tests/test-fn_get_places_by_level.sql
@database/tests/test-fn_get_delivery_spot.sql
@database/tests/test-fn_set_delivery_spot.sql
```

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USLP13 Default delivery spot](./qa-readme.md)

---

## 🧩 Related Modules & Classes

- **Domain (`shared-library`):** `MallPlaceOption`, `DeliverySpot`, `MallPlaceService`, `DeliverySpotService`
- **Console (`shared-library`):** `MallPlaceChooser` (shared with USLP14)
- **DAO (`shared-library`):** `MallPlaceDao` / `JdbcMallPlaceDao` (changed), `DeliverySpotDao` / `JdbcDeliverySpotDao` (new)
- **UI (`app-one`):** `DeliverySpotUI` (new), `ShoppingConsoleUI` (option 5)
- **Database:** `CUSTOMER.delivery_area_id`, `fn_get_places_by_level.sql`, `fn_get_delivery_spot`, `fn_set_delivery_spot`

### Flow of option 5

```
Shopping option 5
└─ DeliverySpotUI.run(customer)
   ├─ DeliverySpotService.current(id)          ← AC2
   │  └─ JdbcDeliverySpotDao → fn_get_delivery_spot
   ├─ MallPlaceChooser.choose()                ← AC3, AC4
   │  ├─ MallPlaceService.levels()   → fn_get_levels
   │  └─ MallPlaceService.placesOf(l) → fn_get_places_by_level
   └─ DeliverySpotService.choose(id, place)    ← AC1
      ├─ JdbcDeliverySpotDao → fn_set_delivery_spot
      └─ prints DeliverySpot.confirmation()     ← AC5
```

---

## 🔄 Sequence Diagram

To be added with the code (`sequence-diagram.puml` + `sequence-diagram.svg`, #306).

---

## 🤖 Generative AI Use

---

## 🏁 Definition of Done (DoD)

- [ ] Acceptance Criteria verified by someone other than the author (`doc/USLP13/qa-readme.md`, #307)
- [ ] Javadoc and unit tests (TDD) written and passing (`mvn clean verify`)
- [ ] Unfinished code behind a feature flag, no failing tests in `main` (D10)
- [ ] `doc/USLP13/readme.md` and `qa-readme.md` complete, with diagrams (.puml + SVG)
- [ ] Assigned Work table in `doc/readme.md` updated (DEV and QA)
- [ ] Available from the Shopping application menu (option 5)
- [ ] Runs on the local Oracle XE with no errors; every PL/SQL function tested with an anonymous block (NFR10)
- [ ] Java access through DAO and PL/SQL API only: no stored procedures, no Oracle collections or records (NFR08, NFR09)
- [ ] Java unit tests isolate the database with Mockito (NFR11)
- [ ] Data model and data dictionary updated (NFR07): `CUSTOMER.delivery_area_id`
- [ ] Images and figures in SVG (NFR05)
- [ ] Estimate (h) and Spent (h) filled in the story and its sub-issues
