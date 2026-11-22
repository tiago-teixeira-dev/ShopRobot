# [USLP07] Import the shops, crafts, amenities and elevators of a GeoJSON file

* **Priority:** P1
* **Story Points:** Size M (~22h)
* **Issue:** #111 (sub-issues #122 to #128)
* **Module / Component:** Back-office application / `app-two`, `shared-library`, `database/`
* **Status:** Done (QA #128 by Tiago Teixeira: PASS, 21/11/2026; see [qa-readme.md](./qa-readme.md))

---

## 👤 User Story Description

**As a** Retailer Administrator  
**I want** to import all the shops, crafts, amenities and elevators of the shopping centre from its map file, with the location of each one  
**So that** every place of the shopping centre and where it is are kept in the system

The back-office already imports the stores and levels of the map file (USLP06). This story widens that import to every shop, craft, amenity and elevator of the file, on every level, including levels such as `0.5`, `1.25` or `1.5`. Each place is saved in the shared database with its **name, type, category and level**, and with **one location point that lies inside its area** (the point on surface). The point is calculated with the same map reader that USEI06 uses, so both stories give the same location for the same place. At the end the Retailer Administrator sees the problems found in the file and a **summary by level, with the totals per type and per category**.

**Source:** Project statement, USLP07 (§7.1.2), issue #111 and the client's answers in the forum (below).

---

## 💬 Customer Specifications & Clarifications

### Clarifications (forum LAPR3 - Client Questions)

| Date | Thread | Question (summary) | Client's answer (summary) | Rule |
| :--- | :--- | :--- | :--- | :--- |
| — | d=7422 | Vacant shops, shops without a name, places without a level. Are crafts stores? | Report them as **errors**. Crafts are not stores, but they must be **included** in the system. | R4, R5 |
| 05/11 | "USLP07 - Differences between Shop, Crafts and Amenities" (d=7570) | Starbucks is a shop and an amenity. Which one? | If it is a shop in the GeoJSON it is a **shop**, even with the amenity property: shops may sell products, amenities cannot. | R2 |
| 13/11 | "USLP07: crafts, features without level and robot service of imported shops" (d=7873) | Are crafts shops that may sell products? | **No**, crafts are not shops. | R2 |
| 13/11 | d=7873 | Two charging stations (`way/1417769746`, `way/1419353486`) have no level. Errors or default level? | Treat them as **errors** and report them. | R5 |
| 13/11 | d=7873 | Is an imported shop available on ShopRobot by default? | **Any imported shop** is available to sell its products. | R7 |
| 30/10 | "Product Catalog (USLP09)" | Some shop names repeat in the mall (two Worten on level 0). | They are **two different shops** ("Loja 112" and "Loja 515"). | R6 |

Rules applied:

* **R1:** a place is read when its geometry is a `Polygon` or `MultiPolygon` and it has a `shop`, `craft` or `amenity` property, or `highway = elevator`. The `indoor` value does not matter (the food court has `indoor = yes`). Corridors, walls and lines are left out without an error.
* **R2:** the **type** is, in this order: `shop` if it has `shop` (even with `amenity`), `craft`, `amenity`, `elevator`. The **category** is the value of that property (`electronics`, `bank`, `electronics_repair`...); an elevator has category `elevator`.
* **R3:** every level is valid (`-4` to `2`, also `0.5`, `1.25` and `1.5`, AC1). A place keeps every level of the file (`-2;-1;0;1`), in order.
* **R4:** a **vacant shop** and a **shop or craft without a name** are errors: not imported, reported with the id and the reason.
* **R5:** a place **without a level**, with an invalid level, with an invalid polygon or with a repeated id is an error: not imported, reported with the id, the name (if any) and the reason.
* **R6:** each shop of the file is **its own shop** in the database, even when two shops have the same name (the two Worten).
* **R7:** an imported shop is saved as **active** (`SHOP.active = 1`), so it can sell products.

### Assumptions (not covered by the forum)

| ID | Assumption | Why |
| :--- | :--- | :--- |
| **A1** | An amenity or elevator **without a name** is imported with a name made of its category, the value of the property with the name of the category (if any) and its main level: `parking underground -1`, `toilets 0.5`, `elevator -2`. | The statement gives `"parking underground -1"` as an example, and in the file that place has `amenity = parking`, `parking = underground`, level `-1` and no name. Only shops and crafts need a real name (R4). |
| **A2** | A place is saved and counted on its **main level** (the lowest one). | `AREA` has one `level_id`; the same rule as the main level of USEI06. So the totals of the levels add up to the number of imported places. |
| **A3** | A place already imported (same `source_id`) is **updated**, not created again; its shop (with its products) or elevator is kept. | The import can run again without errors or repeated places. |

### What the data looks like (checked on 2026-11-20)

`data/export-norteshopping.geojson`:

| | Places read | Errors | Imported |
| :--- | ---: | ---: | ---: |
| shop | 197 (incl. Starbucks, shop + amenity) | 5 vacant | **192** |
| craft | 3 (*PC. Clinic*, *Iservices*, *Top Costura*) | 0 | **3** |
| amenity | 84 | 2 without a level (charging stations) | **82** |
| elevator | 6 | 0 | **6** |
| **Total** | **290** | **7** | **283** |

Levels with places: `-4, -3, -2, -1, 0, 0.5, 1, 1.25, 1.5, 2` (10 levels). The 6 elevators serve several levels each (for example `way/1368406560`: `-2;-1;0;0.5;1;1.5;2`). 3 amenities have `indoor = yes`.

---

## ✅ Acceptance Criteria

* [x] **AC1 - All levels are valid:** Given the map file has places on levels such as `-1`, `0.5` or `1.5`, when I import the file, then the places of every level are imported and none is rejected because of its level.
* [x] **AC2 - Places read with their data:** Given the provided map file, when I import it, then every shop, craft, amenity and elevator is read with its name, type, category and level (`"Fnac"`, shop, electronics, level 0; `"Wizink"`, amenity, bank, level 0; `"parking underground -1"`, amenity, parking, level -1).
* [x] **AC3 - Places saved with their location:** Given the places were read from the file, when the import is completed, then they are saved in the database, each with a location point that lies inside its area.
* [x] **AC4 - Import errors:** Given a file with missing or invalid data, when I import it, then each error is clearly shown, naming the place and the reason.
* [x] **AC5 - Summary by level:** When the import is completed, then I see a summary of the imported places by level, with the total per type and per category.

> The boxes mean "implemented and covered by automated tests" and checked by the DEV on Oracle XE (see Validation). The verification by someone other than the author is #128.

---

## 🚦 Definition of Ready (DoR)

* [x] User story, acceptance criteria and DoD written in the issue (#111).
* [x] Work split into sub-issues with estimates (#122 to #128).
* [x] Input file available (`data/export-norteshopping.geojson`).
* [x] Questions answered by the client in the forum (R1 to R7).
* [x] **Upstream done:** Oracle XE (NFR06), `PlsqlDao` (NFR08) and the map reader with the point on surface (USEI06).

---

## 🔒 Non-Functional Requirements

* **NFR06:** local Oracle XE, the same database for every application.
* **NFR07:** data model and data dictionary updated (columns `latitude` and `longitude` of `AREA`).
* **NFR08:** all database work through a PL/SQL function (`fn_import_place`), called by a DAO that extends `PlsqlDao`.
* **NFR09:** only functions, no stored procedures, no Oracle collections or records, no `COMMIT` in the function.
* **NFR10:** the function is tested with anonymous blocks.
* **NFR11:** the Java unit tests use Mockito instead of the database.
* **NFR04 / NFR05:** reading, saving, summary and screen are separate classes; Javadoc; diagrams in SVG.

---

## 🔗 Found Out Dependencies

### Upstream (required before starting)
* **USEI06** `IndoorMapReader` (JSON, id, properties, polygons), `LevelParser` and `PointOnSurface`: reused, so the point is the same in both stories.
* **NFR06 / NFR08** Oracle XE scripts and `PlsqlDao`.

### Downstream (impacted by this story)
* **USLP09** finds the two Worten as two shops (R6) and lists them with their level and `source_id`.
* **USLP11 / USLP12** the shops imported here are active (R7) and can have products.

---

## 📥 Input & Output Data

### Input: the map file (GeoJSON)

```json
{ "type": "Feature", "id": "relation/18858596",
  "properties": { "amenity": "parking", "parking": "underground", "indoor": "room", "level": "-1" },
  "geometry": { "type": "Polygon", "coordinates": [[[-8.656, 41.180], ...]] } }
```

| Property | Used for |
| :--- | :--- |
| `id` (or `@id`) | `source_id` of the area; repeated → error |
| `shop` / `craft` / `amenity` / `highway = elevator` | type and category (R1, R2) |
| `name` | name; shop or craft without it → error (R4); amenity or elevator without it → A1 |
| `level` | levels (`LevelParser`); missing or invalid → error (R5) |
| `geometry` | point on surface (`PointOnSurface`), the location |
| the property named like the category (`parking = underground`) | only for the name of A1 |

### Mapping to the database

| Value | Table and column |
| :--- | :--- |
| main level (A2) | `SHOPPING_LEVEL.level_number` (found or created) |
| type: shop, craft, amenity, elevator | `AREA_CATEGORY.name` (found or created) |
| category: electronics, bank... | `AREA_TYPE.name` of that category (found or created) |
| id of the file | `AREA.source_id` |
| name | `AREA.name` (and `SHOP.name` / `ELEVATOR.name` for a new shop or elevator) |
| point on surface | `AREA.latitude`, `AREA.longitude` (**new columns**) |
| shop | new `SHOP` row, active, merchant 0 (R6, R7) |
| elevator | new `ELEVATOR` row of the location, linked by `AREA.elevator_id` |

> The words of the statement and of the database are swapped: the statement's **type** (shop) is stored as the `AREA_CATEGORY` and the statement's **category** (electronics) as the `AREA_TYPE`, because the model of USBD04 already had the categories `shop` and `amenity`.

### Output (back-office console, option 12)

```
Map file [data/export-norteshopping.geojson]:

7 problem(s) found:
  ! way/1368109305: vacant shop, not imported.
  ...
  ! way/1417769746 (MTS-00097/98): missing level, not imported.
  ! way/1419353486 (MTS-00190/192): missing level, not imported.

Imported 283 place(s) on 10 level(s).
Level -4: 3 place(s)
  Types:      amenity 1, elevator 2
  Categories: elevator 2, parking 1
...
Level 0: 134 place(s)
  Types:      amenity 13, craft 3, shop 118
  Categories: baby_goods 4, bag 2, bank 2, ...
...
Level 2: 1 place(s)
  Types:      amenity 1
  Categories: cinema 1
```

| Situation | Message |
| :--- | :--- |
| Vacant shop (R4) | `<id>: vacant shop, not imported.` |
| Shop or craft without a name (R4) | `<id>: shop with no name, not imported.` / `craft with no name` |
| No level / invalid level (R5) | `<id> (<name>): missing level, not imported.` / `invalid level "<text>"` |
| Invalid polygon (R5) | `<id> (<name>): the polygon is not valid (at least 3 corners), not imported.` |
| Repeated id (R5) | `<id> (<name>): repeated id, only the first feature with this id is kept.` |
| The database refuses a place | `<id> (<name>): could not be saved in the database.` (the others are saved) |
| File missing or not JSON | `Error: File not found: <path>` / `Error: Invalid JSON in <path> (line n)` |
| Option disabled | `This feature is not available yet.` |

---

## 🧱 Design

### Overview

```
BackOfficeConsoleUI (app-two)        option 12, feature flag
        │
        ▼
MallPlacesImportUI (app-two)         asks the file; shows the errors and the summary
        │
        ▼
MallPlaceImporter (shared)           read → save each place → summary of the saved places
        │                 │
        ▼                 ▼
MallPlaceReader      MallPlaceDao / JdbcMallPlaceDao (extends PlsqlDao)
 (uses IndoorMapReader,        │
  LevelParser, PointOnSurface) ▼
                      fn_import_place (Oracle XE)
PlaceSummary         totals by level, type and category
```

### Classes

| Class | Package (module) | Role |
| :--- | :--- | :--- |
| `MallPlace` (record) | `com.example.mallmap` (shared-library) | One place: source id, name, type, category, levels, location; `mainLevel()` |
| `MallPlaceReadResult` (record) | `com.example.mallmap` | Places read and errors of the file |
| `MallPlaceReader` | `com.example.mallmap` | Reads the file with the helpers of `IndoorMapReader` (R1 to R5, A1); `levelText` writes a level without useless zeros |
| `PlaceSummary` | `com.example.mallmap` | Counts per type and per category of each main level (A2), in order (`TreeMap`) |
| `MallPlaceImportResult` (record) | `com.example.mallmap` | Saved places, errors and summary |
| `MallPlaceImporter` | `com.example.mallmap` | Reads, saves each place, reports the ones the database refuses |
| `MallPlaceDao` (interface) / `JdbcMallPlaceDao` | `com.example.dao` | `savePlace(locationId, place)` through `fn_import_place` |
| `IndoorMapReader` | `com.example.indoor` (USEI06) | `readJson`, `idOf`, `text` and `polygons` made public to be shared (behaviour unchanged) |
| `MallPlacesImportUI` | `com.example.apptwo.ui` (app-two) | The dialogue of option 12 |
| `BackOfficeConsoleUI` | `com.example.apptwo.ui` (app-two) | Option **12 - Import all shops, crafts, amenities and elevators (GeoJSON)**; creates the real DAO only in the constructors used by `Main` |

### Database changes (NFR07)

* `AREA.latitude NUMBER(10,7)` (between -90 and 90) and `AREA.longitude NUMBER(10,7)` (between -180 and 180), optional: the areas of USLP06 and of the base data have no point. Done in `database/02-schema.sql`, `doc/USBD04/ddl.sql` and the USBD04 readme.

### PL/SQL function (contract)

| Function | Parameters | Returns | Errors |
| :--- | :--- | :--- | :--- |
| `fn_import_place` | `p_location_id NUMBER`, `p_source_id VARCHAR2`, `p_name VARCHAR2`, `p_type VARCHAR2`, `p_category VARCHAR2`, `p_level_number NUMBER`, `p_latitude NUMBER`, `p_longitude NUMBER` | `NUMBER`: id of the area. Finds or creates the level, the category and the type; a new place gets an area with its point, a shop a new active shop (merchant 0), an elevator a new elevator; a `source_id` already imported updates its area and keeps its shop or elevator (A3). **No commit.** | `-20002` missing value, `-20004` unknown type or point out of range |

### Feature flag

`feature.importPlaces`, enabled by default. Run with `-Dfeature.importPlaces=false` to hide option 12.

### Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | A new reader (`MallPlaceReader`) that **reuses** the helpers of `IndoorMapReader` instead of changing what `IndoorMapReader` reads. | USEI06 keeps its 296 rooms and areas (its tests are unchanged), and both stories still read the file and calculate the point in the same way (AC3, a test compares the point of Worten). |
| **D2** | A new option (12) instead of changing option 1 (USLP06). | Option 1 and its tests keep working; option 12 is the wider import. Options 11 (USEI08) and 13 (USEI10) are of other stories. |
| **D3** | Each place is saved in **its own call** (no transaction around the whole file). | AC4: a place that fails is reported and the others are still saved. |
| **D4** | A place is found by its `source_id` and updated when imported again (A3). | The import can run twice; the products of a shop (USLP09) are not lost. |
| **D5** | The summary counts only the **saved** places, on their main level (A2), in ascending order of level, type and category. | The totals match what is in the database; the same order every time. |
| **D6** | The polygon is not saved again as `VERTEX` rows, only the point. | AC3 asks for one location point per place; the polygons are read from the file by USEI06 to USEI10. |

---

## 🛠️ Implementation Plan (one commit per sub-issue)

At the end of each step, from `JavaApp/` with JDK 21, `mvn -B clean verify` ends in `BUILD SUCCESS`.

### Step 1 · #122 · Acceptance tests first (TDD)

**Done:** commit `3904bb3`. The test classes of [Automated tests](#automated-tests) and the skeletons (records complete, methods throwing `UnsupportedOperationException`), every new test with `@Disabled("USLP07 in progress: enabled in #...")`. Red phase checked: the 45 tests fail when run without `@Disabled`.

### Step 2 · #123 · Read every place with the shared map reader

**Done:** commit `7a7d56e`. `MallPlaceReader` (R1 to R5, A1) with the public helpers of `IndoorMapReader`. `MallPlaceReaderTest` enabled.

### Step 3 · #124 · Tables and PL/SQL function, with anonymous-block tests

**Done:** commit `7eb4934`. Columns `latitude` and `longitude` of `AREA`, `fn_import_place`, `test-fn_import_place.sql` (9 blocks), `04-functions.sql`, USBD04 and NFR08 docs.

### Step 4 · #125 · DAO with Mockito unit tests

**Done:** commit `6312bfe`. `JdbcMallPlaceDao.savePlace` is one `callForInt` of `fn_import_place` with the main level and the point as latitude, longitude. `JdbcMallPlaceDaoTest` enabled.

### Step 5 · #126 · Errors and summary in the back-office menu

**Done:** commit `b4b2d4e`. `PlaceSummary`, `MallPlaceImporter`, `MallPlacesImportUI` and option 12 with its flag. Every USLP07 test enabled.

### Step 6 · #127 · Documentation

This readme, `sequence-diagram.puml` and its SVG, `doc/readme.md` (Assigned Work) and `doc/ai-usage-log.md`.

---

## ⚠️ Edge Cases

| Case | Behaviour |
| :--- | :--- |
| Place with `shop` and `amenity` (Starbucks) | Type shop, category `coffee` (R2) |
| Craft | Type craft, no shop in the database (R2) |
| `indoor = yes` (food court) | Read (R1) |
| Level `1.25` | Imported; level created once (R3) |
| Elevator on 7 levels | Saved and counted on the lowest (A2); its levels kept in `MallPlace` |
| Amenity or elevator without a name | Name of A1 (`toilets 0.5`, `elevator -2`) |
| Vacant shop / shop or craft without a name | Error, not imported (R4) |
| No level (the two charging stations) | Error with the id and the name (R5) |
| Invalid level `ground` / polygon with 2 corners / repeated id | Error; the other places are imported (R5) |
| Corridor, wall, `LineString` | Left out without an error (R1) |
| Two shops with the same name | Two shops (R6) |
| Import twice | Same 283 places, updated, no new rows (A3, D4) |
| The database refuses one place | Reported; the others saved; not counted in the summary (D3, D5) |
| File missing / not JSON | `Error: ...`, nothing saved |

---

## 🧪 Functional Tests / Validation

Run the back-office from `JavaApp/`, with Oracle XE running and the functions created:

```
mvn -q -pl shared-library install -DskipTests
mvn -q -pl app-two exec:java
```

Run by the DEV on 2026-11-20 on the local Oracle XE (Docker), with the columns of #124 and `fn_import_place` created.

| Scenario ID | Steps | Expected Result | Result |
| :--- | :--- | :--- | :--- |
| VAL-01 | Option 12, Enter | 7 problems; `Imported 283 place(s) on 10 level(s).`; summary of the 10 levels | 🟢 Same; the 5 vacant shops and the 2 charging stations are the 7 problems |
| VAL-02 | VAL-01 again | Same result, no error, no repeated rows (A3) | 🟢 Same output; still 283 areas with a point |
| VAL-03 | SQL: `SELECT COUNT(*) FROM AREA WHERE latitude IS NOT NULL;` and the count per `AREA_CATEGORY` | 283; shop 192, craft 3, amenity 82, elevator 6 | 🟢 283; 192 / 3 / 82 / 6 |
| VAL-04 | SQL: the shops named Worten | Two shops, both active (R6, R7) | 🟢 `way/1368168053` shop 1 and `way/1368388223` shop 100, both active |
| VAL-05 | SQL: `Fnac` and `parking underground -1` | Level 0 and -1, each with a latitude and a longitude | 🟢 `Fnac` 41.1812537 / -8.6548315, level 0; `parking underground -1` 41.1803241 / -8.6555675, level -1 |
| VAL-06 | Option 12, `nope.geojson` | `Error: File not found: nope.geojson` | 🟢 covered by `MallPlacesImportUITest.missingFile` |
| VAL-07 | Run with `-Dfeature.importPlaces=false`, option 12 | `This feature is not available yet.` | 🟢 covered by `option12HiddenByTheFlag` |

The PL/SQL function was checked with its anonymous blocks on 2026-11-20: 9 `PASS` in `test-fn_import_place.sql` (new shop with its point, two shops with the same name, craft and amenity without shop, elevator, level 1.25, re-import, `-20002`, two `-20004`).

### Automated tests

**`MallPlaceReaderTest`** (shared-library, 19 tests): small files in a `@TempDir` and the real map.

| Test | Checks | Rule |
| :--- | :--- | :--- |
| `everyLevelIsValid` | levels `-1`, `0.5`, `1.25`, `1.5` read, no error | AC1, R3 |
| `elevatorKeepsEveryLevel` | `-2;-1;0;0.5;1;1.5;2` in order, main level -2 | AC1, A2 |
| `readsAShop` / `readsAnAmenity` | FNAC shop electronics 0; Wizink amenity bank 0 | AC2 |
| `amenityWithoutNameGetsOne` | `parking underground -1`, `toilets 0.5` | AC2, A1 |
| `shopAndAmenityIsAShop` / `readsACraft` / `readsAnElevator` | Starbucks shop; craft; elevator `elevator -2` | R2 |
| `indoorYesIsRead` / `otherFeaturesAreLeftOut` | food court read; corridor, wall and lines left out | R1 |
| `locationIsInsideTheArea` | the point is inside the square | AC3 |
| `vacantShopIsAnError` / `shopWithoutNameIsAnError` | errors with the id | AC4, R4 |
| `placeWithoutLevelIsAnError` / `invalidDataIsAnError` | missing level with the name; invalid level, polygon, repeated id | AC4, R5 |
| `missingOrInvalidFile` | `MapReadException` | AC4 |
| `readsTheRealMap` / `realMapPlacesHaveTheirData` | 283 places (192/3/82/6), the 7 errors; Fnac, Wizink, parking | AC1, AC2, AC4 |
| `sameLocationAsUsei06` | Worten has the same point as in `IndoorMapReader` | AC3, D1 |

**`PlaceSummaryTest`** (6 tests): levels in order, totals per type and per category, each place once on its main level, empty level, empty summary (AC5, A2).

**`JdbcMallPlaceDaoTest`** (5 tests, Mockito): the call `{? = call fn_import_place(?, ?, ?, ?, ?, ?, ?, ?)}` with the values in order, latitude before longitude, the main level, the returned area id, `SQLException` → `DaoException` (AC3, NFR11).

**`MallPlaceImporterTest`** (5 tests, Mockito): every place saved, errors of the file kept, a refused place reported with its id and name and the others saved, the summary counts only the saved places, an unreadable file saves nothing (AC3 to AC5, D3, D5).

**`MallPlacesImportUITest`** (app-two, 7 tests, fake DAO): the real map saves 283 places; errors shown with the place and the reason; a refused place shown and 282 imported; summary lines of levels -1, 0, 0.5, 1.25, 2; levels in ascending order; missing file; Enter proposes the default file (AC4, AC5).

**`BackOfficeConsoleUITest`** (4 USLP07 tests): the menu shows option 12; hidden by the flag; not available without an importer (4-parameter constructor); option 12 imports the map with a fake DAO.

**Result (2026-11-21, JDK 21):** `mvn -B clean verify` BUILD SUCCESS; the 46 USLP07 tests pass and none is disabled.

### How to run

```
mvn -B clean verify
mvn -B -pl shared-library test -Dtest='MallPlace*Test,PlaceSummaryTest,JdbcMallPlaceDaoTest'
```

---

## 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USLP07](./qa-readme.md) (sub-issue #128, by someone other than the author).

---

## 🧩 Related Modules & Classes

* `shared-library`: `MallPlace`, `MallPlaceReadResult`, `MallPlaceReader`, `PlaceSummary`, `MallPlaceImportResult`, `MallPlaceImporter`, `MallPlaceDao`, `JdbcMallPlaceDao`, `PlsqlDao`, `IndoorMapReader`, `LevelParser`, `PointOnSurface`
* `app-two`: `MallPlacesImportUI`, `BackOfficeConsoleUI`
* `database/`: `02-schema.sql` (`AREA.latitude`, `AREA.longitude`), `04-functions.sql`, `functions/fn_import_place.sql`, `tests/test-fn_import_place.sql`
* `data/export-norteshopping.geojson`

---

## 🔄 Sequence Diagram

![Sequence diagram](sequence-diagram.svg)

(Source: `sequence-diagram.puml`)

---

## 🚧 Known Limitations

* Option 1 (USLP06) creates shop areas without `source_id`. If both options are run on the same database, the shops of option 1 and of option 12 are different rows. Use option 12 for the full import.
* A place of several levels (elevators) is saved only on its main level (A2); its other levels are not in the database.
* Only the point of each area is saved, not its polygon (D6).
* The ER diagram of USBD04 (SVG) does not show the new columns yet.
* The names of A1 are made by the system, they are not in the file.

---

## 🤖 Generative AI Use

* **Tool:** Claude (Claude Code).
* **Purpose:** Analysis of the map file and of the forum answers, the design, the code, the tests, the PL/SQL function with its anonymous blocks, the sequence diagram and this readme, written with Claude Code and explained to the author.
* **Checked by the author:** every sub-issue built with `mvn clean verify` before its commit, the anonymous blocks run on Oracle XE and the validation scenarios run in the back-office. Declared in [`doc/ai-usage-log.md`](../ai-usage-log.md).

---

### 🏁 Definition of Done (DoD)

* [x] **Acceptance Criteria verified** by someone other than the author (`qa-readme.md`, #128).
* [x] **Javadoc and unit tests (TDD)** written and passing (`mvn clean verify`).
* [x] **Unfinished code behind a feature flag** (`feature.importPlaces`), no failing tests in `main`.
* [x] **Runs on the local Oracle XE** with no errors; the PL/SQL function tested with anonymous blocks (NFR10).
* [x] **Java access through DAO and PL/SQL API only:** no stored procedures, no Oracle collections or records (NFR08, NFR09).
* [x] **Java unit tests isolate the database with Mockito** (NFR11).
* [ ] **Data model and data dictionary updated** (NFR07): `02-schema.sql`, `ddl.sql` and USBD04 readme done; the ER diagram still to update.
* [x] **Available from the back-office menu** (option 12).
* [x] **`readme.md` and `qa-readme.md`** complete, with diagrams (`.puml` + SVG): readme and diagram done (#127); `qa-readme.md` done by Tiago Teixeira (#128).
* [x] **Assigned Work** table in `doc/readme.md` updated (DEV and QA): DEV and QA done.
* [x] **Images and figures in SVG** (NFR05).
* [x] **Generative AI use declared.**
* [ ] **Working hours registered**, sub-issues closed and the status *Done*.
