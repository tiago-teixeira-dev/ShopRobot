# [USLP13] Choose the default delivery spot near a place of the mall

- **Priority:** P0
- **Story Points:** M (8 h: DEV 7 h + QA 1 h)
- **Sub-issues:** #301 to #307 (#307 is the QA, by João Teixeira)
- **Module / Component:** Shopping application / `app-one`, `shared-library`, `database/`
- **Status:** In QA (#307); see [qa-readme.md](./qa-readme.md)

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
- [ ] **Shopping menu option confirmed with USLP16** (option `5`, D9).

---

## 💬 Customer Specifications & Clarifications

- The spot is **near a place** of the mall: the customer does not type coordinates, only chooses a level and a place.
- The places are the ones imported from the map file by USLP07 (shops, crafts, amenities and elevators, each with one point inside its area).
- Elevators, toilets and the food court are not offered.
- The spot is the **default** delivery location: USLP16 uses it at checkout.

### Assumptions (to be confirmed in the forum)

| ID | Assumption | Reason |
| :--- | :--- | :--- |
| A1 | The excluded places are found by their data, not by their name: category `elevator` (`AREA_CATEGORY`), and types `toilets` and `food_court` (`AREA_TYPE` of the category `amenity`). | USLP07 R2 saves the OSM key as the category and its value as the type. **Checked in the database on 2026-11-29:** `elevator` 6, `toilets` 7, `food_court` 1. `fast_food` (10) is not the food court and stays. |
| A2 | A place is listed only on its **main level** (the lowest one), the level saved by USLP07 (A2 of USLP07). | `AREA` has one `level_id`; the other levels of the file are not stored. |
| A3 | Every level of `SHOPPING_LEVEL` is offered, also `0.5`, `1.25` and `1.5`. A level with no place that can be chosen shows "No places on this level." | USLP07 imports every level (AC1 of USLP07). |
| A4 | Choosing a new spot **replaces** the old one; there is one spot per customer. | "Delivered by default": one default. |
| A5 | The spot point is the point of the place (`AREA.latitude`, `AREA.longitude`), not a new point. | "The chosen place gives the spot: its name, its level and its location point." |

---

## ✅ Acceptance Criteria

- [x] **AC1 - Spot near a place of the mall:** Given I am a Customer, When I set my delivery location, Then I choose a spot near an existing place of the mall.
- [x] **AC2 - Current spot shown:** Given I am a Customer who already set a delivery spot, When I open the delivery location option, Then I see my current delivery spot.
- [x] **AC3 - Level first:** Given I am a Customer, When I set my delivery location, Then I am first asked to choose the level of the delivery.
- [x] **AC4 - Places of the level:** Given I am a Customer and I chose a level, When the places of that level are listed, Then I see every place imported from the map file on that level, except elevators, toilets and the food court, and I choose one of them as my spot.
- [x] **AC5 - Spot confirmed:** Given I am a Customer and I chose a place, When my spot is saved, Then I see it as, for example, "Selected delivery spot in level 0, near FNAC (-8.65484336, 41.18130500)".

Verified by the DEV (see Validation). QA in #307 (João Teixeira).

---

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | New column `CUSTOMER.delivery_area_id NUMBER(10)`, nullable, with the foreign key `FK_CUSTOMER_DELIVERY_AREA` to `AREA`. Null = no spot yet. | The spot is a place, and the place already has its name, level and point. One column, no new table. Data model and data dictionary updated (NFR07). |
| **D2** | The spot is saved as the **area id**; the name, level and point are read from `AREA` and `SHOPPING_LEVEL` when it is shown. | No copied data: if the map is imported again (USLP07 A3, same `source_id`), the spot shows the updated name and point. |
| **D3** | The places of a level are filtered **in SQL** (`fn_get_places_by_level`): only areas with a point (`latitude` and `longitude` not null, so the areas of USLP06 are left out), without the category `elevator` and the types `toilets` and `food_court` (A1). Ordered by name, then area id. | NFR09: the functions rely on SQL. Written only with constructs of the BDDAD classes (`<>`, `NOT IN`, `OR`). |
| **D4** | `fn_set_delivery_spot` checks the place again (exists, has a point, is not excluded) and raises `-20004` if not; `-20003` if the customer does not exist. | The database stays correct even if the Java check is skipped (same idea as USLP10 D3). |
| **D5** | **One DAO and one service** for the story: `DeliverySpotDao` (levels, places of a level, spot of a customer, save) and `DeliverySpotService`. The levels are read as `double` by this DAO, not with `LevelDao`. USLP14 can reuse `findLevels`, `findPlacesByLevel` and `MallPlaceOption`. | `Level` and `JdbcLevelDao` (USLP04) read the level as an `int`, so `0.5` would become `0`; they are not changed so USLP04 keeps working. |
| **D6** | The levels and the places are shown numbered (`1. Level -1`, `1. FNAC (shop, electronics)`); the customer types the number. Enter (or the end of the input) goes back: on the places, back to the levels; on the levels, back to the menu, without changes. | Names repeat (two Worten), so the name cannot be the key. |
| **D7** | `DeliverySpot` is an immutable record (area id, place name, level, longitude, latitude) that validates the name and the point. `description()` gives the text without a prefix; `confirmation()` adds "Selected delivery spot in " (AC5); the screen adds "Current delivery spot in " (AC2). | One place formats the text of AC2 and AC5; it is tested without the database. |
| **D8** | Format: `level <L>, near <NAME> (<lon>, <lat>)`. The level is written without useless zeros (`0`, `0.5`, `-1`, `BigDecimal.stripTrailingZeros`). Longitude first, then latitude, each with **8 decimals** and a `.` (`Locale.ROOT`), whatever the language of the computer. | Same order and number of decimals as the example of AC5. |
| **D9** | Shopping menu option **5 - Delivery location** (1 View Stores, 2 Place Order, 3 Browse products, 4 View cart, 0 Exit). | Next free number; to confirm with USLP16. |
| **D10** | Feature flag `feature.deliverySpot` (default `true`), read when the option is chosen (`ShoppingConsoleUI.DELIVERY_SPOT_FLAG`). Off: "This feature is not available yet." | Trunk-based development, as USLP10 D9 and USLP12 D12. |
| **D11** | Business-rule errors are `IllegalArgumentException`; database errors are `DaoException`. `ORA-20004` becomes `DaoException("This place cannot be a delivery spot.")` with the original cause. The screen prints "Error: " and the message. | Same as USLP10 D11. |

---

## 🗄️ PL/SQL API (NFR08)

No `COMMIT` inside the functions; no procedures, collections or records (NFR09). One file per function in `database/functions/`, added to `database/04-functions.sql`; each one tested with an anonymous block in `database/tests/`, ending with `ROLLBACK` (NFR10). Only constructs taught in BDDAD.

| Function | Parameters (in this order) | Returns | Errors |
| :--- | :--- | :--- | :--- |
| `fn_get_levels` (exists, USLP04) | – | `SYS_REFCURSOR`: `level_number`, `name`, ordered | – |
| `fn_get_places_by_level` | level number | `SYS_REFCURSOR`: `area_id`, `name`, `category`, `type`, `level_number`, `longitude`, `latitude`; only places that can be a spot (D3); ordered by name and area id | `-20002` level missing |
| `fn_get_delivery_spot` | customer id | `SYS_REFCURSOR` with one row (`area_id`, `name`, `level_number`, `longitude`, `latitude`), or no row if the customer has no spot or does not exist | `-20002` customer id missing |
| `fn_set_delivery_spot` | customer id, area id | `NUMBER`: 1 when saved (it replaces the old spot) | `-20002` value missing; `-20003` customer not found; `-20004` place not found, without a point or excluded |

Filter of the places (the same in `fn_get_places_by_level` and `fn_set_delivery_spot`):

```sql
WHERE a.latitude IS NOT NULL
  AND a.longitude IS NOT NULL
  AND c.name <> 'elevator'
  AND (c.name <> 'amenity' OR t.name NOT IN ('toilets', 'food_court'))
```

Change to the schema (`database/02-schema.sql`, NFR07):

```sql
-- in CREATE TABLE CUSTOMER
delivery_area_id NUMBER(10),

-- foreign keys
ALTER TABLE CUSTOMER ADD CONSTRAINT FK_CUSTOMER_DELIVERY_AREA
    FOREIGN KEY (delivery_area_id) REFERENCES AREA (area_id);
```

---

## 🛠️ Implementation

| Class / file | Module | Responsibility |
| :--- | :--- | :--- |
| `DeliverySpot` (record) | `shared-library`, `com.example.domain` | The spot of a customer; validates the name and the point; `description()` and `confirmation()` (AC2, AC5, D7, D8). |
| `MallPlaceOption` (record) | `shared-library`, `com.example.domain` | One place that can be chosen; `label()` for the list (AC4) and `toDeliverySpot()` (AC1). |
| `DeliverySpotService` | `shared-library`, `com.example.domain` | `levels()` (AC3), `placesOf(level)` (AC4), `current(customerId)` (AC2), `choose(customerId, place)` (AC1, AC5): refuses a missing customer or place, saves, returns the spot. |
| `DeliverySpotDao` / `JdbcDeliverySpotDao` | `shared-library`, `com.example.dao` | `findLevels()` (as `double`), `findPlacesByLevel(level)`, `findByCustomer(id)`, `save(id, areaId)`; turns `ORA-20004` into a clear message (D5, D11). |
| `DeliverySpotUI` | `app-one`, `com.example.appone.ui` | Shows the current spot, the numbered levels and places, saves the choice and prints the confirmation (D6). Only reads and prints. |
| `ShoppingConsoleUI` | `app-one`, `com.example.appone.ui` | Option 5 behind `feature.deliverySpot` (D9, D10); needs the identified customer. |
| `fn_get_places_by_level.sql`, `fn_get_delivery_spot.sql`, `fn_set_delivery_spot.sql` | `database/functions/` | PL/SQL API above. |
| `02-schema.sql` | `database/` | Column `CUSTOMER.delivery_area_id` and its foreign key (D1). |

### Main code

```java
// DeliverySpot (D8)
public String description() {
    return "level " + levelText() + ", near " + placeName
            + " (" + String.format(Locale.ROOT, "%.8f", longitude)
            + ", " + String.format(Locale.ROOT, "%.8f", latitude) + ")";
}

// DeliverySpotService (AC1, AC5)
public DeliverySpot choose(String customerId, MallPlaceOption place) {
    requireCustomer(customerId);
    if (place == null) {
        throw new IllegalArgumentException(PLACE_REQUIRED);
    }
    dao.save(customerId, place.areaId());
    return place.toDeliverySpot();
}

// JdbcDeliverySpotDao (D11)
public void save(String customerId, int areaId) {
    try {
        callForInt("fn_set_delivery_spot", customerId, areaId);
    } catch (DaoException e) {
        if (e.getCause() instanceof SQLException sql && sql.getErrorCode() == PLACE_NOT_ALLOWED) {
            throw new DaoException(PLACE_NOT_ALLOWED_MESSAGE, sql);
        }
        throw e;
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
- **USLP14:** can reuse `DeliverySpotDao.findLevels`, `findPlacesByLevel`, `MallPlaceOption` and `fn_get_places_by_level` to place a robot station.
- **USLP16:** the checkout reads the spot (`fn_get_delivery_spot` / `DeliverySpotDao.findByCustomer`) as the delivery location (`CUSTOMER_ORDER.area_id`).
- **USLP17 / USLP18:** the spot is the last stop of each route.

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| Customer | `Customer` | Yes | `ShoppingConsoleUI` (USLP10) | `C0176` |
| Level | number shown in the list | Yes | Console | `2` → level `0`; Enter goes back to the menu |
| Place | number shown in the list | Yes | Console | `12` → `FNAC`; Enter goes back to the levels |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| Spot | `CUSTOMER.delivery_area_id` | Oracle XE | area id of the place |
| Messages | String | Console | "Current delivery spot in level 0, near FNAC (...)", "You have no delivery spot yet.", "No places on this level.", "Invalid option.", "Selected delivery spot in level 0, near FNAC (-8.65484340, 41.18130500)", "Error: This place cannot be a delivery spot.", "This feature is not available yet." |

### The provided map

| Measure | Value |
| :--- | ---: |
| Places of level 0 offered (`fn_get_places_by_level(0)`) | 131 |
| Elevators / toilets / food court left out (whole mall) | 6 / 7 / 1 |

---

## ⚠️ Edge Cases

- **No spot yet (AC2):** "You have no delivery spot yet." and the levels are shown.
- **Level with no place that can be chosen:** "No places on this level."; the levels are shown again.
- **Number outside the list, or text:** "Invalid option."; asked again; nothing is saved.
- **Enter:** on the places, back to the levels; on the levels, back to the menu; nothing is saved.
- **Place removed or changed between the list and the save:** `-20004` → "Error: This place cannot be a delivery spot."; nothing is saved.
- **Two places with the same name (two Worten):** both listed; the number tells them apart (D6).
- **Map imported again (USLP07 A3):** the spot keeps the same area and shows its new data (D2).
- **Option 5 without an identified customer** (USLP10 flag off): "You must identify yourself first."
- **Database down:** "Error: ..." and back to the menu.

---

## 🚧 Known Limitations

- **Main level only (A2):** a place on several levels is only offered on its lowest level.
- **Precision of the point:** `AREA.latitude` and `longitude` are `NUMBER(10,7)`, so the 8th decimal of AC5 is always `0` (for example `-8.65484340`).
- **Excluded types are fixed in SQL (A1):** a new type to exclude means changing `fn_get_places_by_level` and `fn_set_delivery_spot`.
- **The menu option has no automated test:** `ShoppingConsoleUI` reads `System.in` and opens the database; option 5 and its flag are checked by hand (TC-07, TC-08).

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC2, AC3) | Option 5 with a customer without a spot | "You have no delivery spot yet.", then the numbered levels |
| **TC-02** (AC4) | Choose level 0 | Places of level 0 numbered (131); no elevator, toilets or food court |
| **TC-03** (AC1, AC5) | Choose FNAC | "Selected delivery spot in level 0, near FNAC (lon, lat)" |
| **TC-04** (AC2) | Open option 5 again | "Current delivery spot in level 0, near FNAC (...)" shown first |
| **TC-05** (A4) | Choose another place | The new spot replaces the old one |
| **TC-06** | Type `abc` or `999` | "Invalid option."; nothing saved |
| **TC-07** (D10) | Run with `-Dfeature.deliverySpot=false`, option 5 | "This feature is not available yet." |
| **TC-08** | Enter on the places, then Enter on the levels | Back to the levels, then to the menu; nothing saved |

### Automated tests

Run on 2026-11-29, on Tiago Teixeira's computer (JDK 21, Oracle XE 21c in Docker).

| Test class | Tests | Result |
| :--- | :--- | :--- |
| `DeliverySpotTest` | `AC5_confirmationText`, `AC2_descriptionWithoutPrefix`, `levelWithoutUselessZeros`, `negativeLevel`, `eightDecimalsWithDotInAnyLocale`, `blankNameIsRefused`, `pointOutOfRangeIsRefused` | 7 passed |
| `MallPlaceOptionTest` | `AC4_labelHasNameCategoryAndType`, `AC1_placeGivesTheSpot` | 2 passed |
| `DeliverySpotServiceTest` (Mockito) | `AC3_levelsAreListed`, `AC4_placesOfTheLevel`, `AC2_currentSpotIsReturned`, `AC2_noSpotIsEmpty`, `AC1_chosenPlaceIsSaved`, `missingCustomerIsRefused`, `missingPlaceIsRefused`, `databaseErrorIsPassedOn` | 8 passed |
| `JdbcDeliverySpotDaoTest` (Mockito) | `findLevelsKeepsTheDecimals`, `findPlacesByLevelReturnsThePlaces`, `findByCustomerReturnsTheSpot`, `findByCustomerReturnsEmptyWithoutSpot`, `saveCallsTheFunction`, `placeThatCannotBeASpotGivesClearMessage`, `otherErrorThrowsDaoException` | 7 passed |
| `DeliverySpotUITest` (fake DAO, `app-one`) | `AC2_currentSpotShownFirst`, `noSpotYetMessage`, `AC3_levelIsAskedBeforeThePlace`, `AC4_placesOfTheLevelAreListed`, `AC5_chosenSpotIsSavedAndConfirmed`, `enterGoesBackWithoutSaving`, `invalidOptionAsksAgain`, `levelWithoutPlacesShowsMessage`, `databaseErrorIsShown` | 9 passed |
| `database/tests/test-fn_get_places_by_level.sql` | 131 places on level 0, none excluded; every place with a point and on level 0; ordered by name; place with point listed and without point left out; missing level `-20002` | 5 `PASS` |
| `database/tests/test-fn_get_delivery_spot.sql` | no spot → no row; spot → one row with the place, level and point; unknown customer → no row; missing id `-20002` | 4 `PASS` |
| `database/tests/test-fn_set_delivery_spot.sql` | shop saved; new spot replaces the old one; unknown customer `-20003`; elevator `-20004`; toilets `-20004`; no point and unknown place `-20004`; missing value `-20002` | 7 `PASS` |

33 Java tests and 16 PL/SQL tests; `mvn -B clean verify`: BUILD SUCCESS.

### How to run

From the `JavaApp` folder:

```
mvn -B clean verify
mvn -q -pl shared-library install -DskipTests
mvn -q -pl app-one exec:java
```

PL/SQL, from the repository folder:

```
docker cp database/. oracle-xe:/tmp/database/
docker exec -it -w /tmp oracle-xe sqlplus SHOPROBOT@XEPDB1
```

Then, in sqlplus:

```
@database/04-functions.sql
@database/tests/test-fn_get_places_by_level.sql
@database/tests/test-fn_get_delivery_spot.sql
@database/tests/test-fn_set_delivery_spot.sql
```

On a database created before this story, add the column first:

```sql
ALTER TABLE CUSTOMER ADD delivery_area_id NUMBER(10);
ALTER TABLE CUSTOMER ADD CONSTRAINT FK_CUSTOMER_DELIVERY_AREA
    FOREIGN KEY (delivery_area_id) REFERENCES AREA (area_id);
```

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USLP13 Default delivery spot](./qa-readme.md)

---

## 🧩 Related Modules & Classes

- **Domain (`shared-library`):** `DeliverySpot`, `MallPlaceOption`, `DeliverySpotService`
- **DAO (`shared-library`):** `DeliverySpotDao`, `JdbcDeliverySpotDao`
- **UI (`app-one`):** `DeliverySpotUI` (new), `ShoppingConsoleUI` (option 5, `DELIVERY_SPOT_FLAG`)
- **Database:** `CUSTOMER.delivery_area_id`, `fn_get_places_by_level`, `fn_get_delivery_spot`, `fn_set_delivery_spot`
- **Tests:** `DeliverySpotTest`, `MallPlaceOptionTest`, `DeliverySpotServiceTest`, `JdbcDeliverySpotDaoTest`, `DeliverySpotUITest`, three anonymous-block tests

### Flow of option 5

```
Shopping option 5
└─ ShoppingConsoleUI.deliveryLocation()       ← flag + identified customer
   └─ DeliverySpotUI.run()
      ├─ service.current(id)                  ← AC2 (fn_get_delivery_spot)
      ├─ service.levels()                     ← AC3 (fn_get_levels, as double)
      ├─ service.placesOf(level)              ← AC4 (fn_get_places_by_level)
      └─ service.choose(id, place)            ← AC1 (fn_set_delivery_spot)
         └─ prints spot.confirmation()        ← AC5
```

---

## 🔄 Sequence Diagram

![Sequence diagram](sequence-diagram.svg)

(Source: `sequence-diagram.puml`)

Every arrow is a call in the current code, for option 5: the current spot, the levels, the places of a level and the save.

---

## 🤖 Generative AI Use

Claude (Anthropic) was used as support for the design, the PL/SQL functions and their anonymous-block tests, the DAO with its Mockito tests, and the documentation. The author reviewed, ran and tested every result. See `doc/ai-usage-log.md`.

---

## 🏁 Definition of Done (DoD)

- [ ] Acceptance Criteria verified by someone other than the author (`doc/USLP13/qa-readme.md`, #307)
- [x] Javadoc and unit tests (TDD) written and passing (`mvn clean verify`)
- [x] Unfinished code behind a feature flag, no failing tests in `main` (D10)
- [x] `doc/USLP13/readme.md` and `qa-readme.md` complete, with diagrams (.puml + SVG)
- [ ] Assigned Work table in `doc/readme.md` updated (DEV and QA)
- [x] Available from the Shopping application menu (option 5)
- [x] Runs on the local Oracle XE with no errors; every PL/SQL function tested with an anonymous block (NFR10)
- [x] Java access through DAO and PL/SQL API only: no stored procedures, no Oracle collections or records (NFR08, NFR09)
- [x] Java unit tests isolate the database with Mockito (NFR11)
- [ ] Data model and data dictionary updated (NFR07): `CUSTOMER.delivery_area_id`
- [x] Images and figures in SVG (NFR05)
- [ ] Estimate (h) and Spent (h) filled in the story and its sub-issues
