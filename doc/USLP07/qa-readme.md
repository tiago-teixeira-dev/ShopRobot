# 🧪 QA & Test Documentation: [USLP07] Import the shops, crafts, amenities and elevators of a GeoJSON file

* **User Story Reference:** [USLP07: Import the shops, crafts, amenities and elevators of a GeoJSON file](./readme.md) (issue #111, sub-issues #122 to #127; QA #128)
* **Author (DEV):** Gonçalo Leite
* **QA Lead / Owner:** Tiago Teixeira (#128)
* **Target Environment:** JDK 21; local Oracle XE 21c (NFR06), `SHOPROBOT` schema created **from scratch** with `02-schema.sql`, `03-base-data.sql` and `04-functions.sql` (the expected numbers below depend on the base data); `JavaApp/data/export-norteshopping.geojson`
* **Build / Release Version:** Sprint 2, `main` (last USLP07 code commit: `b4b2d4e`, #126; tested on `main` of 2026-11-21: commit `37272f3`)
* **QA Status:** 🟢 **PASS.** All 17 test cases executed on 2026-11-21 on a database created from scratch; every result matches the expected one. No defects found.

---

## 🎯 QA Strategy & Scope

### In-Scope
* Every level of the file accepted, also `0.5`, `1.25` and `1.5` (AC1, R3).
* Every shop, craft, amenity and elevator read with its name, type, category and level (AC2, R1, R2); a shop with an amenity is a shop, a craft is not a shop; the name made for an amenity or elevator without one (A1).
* Each place saved in the database with a point inside its area, the same point as USEI06 (AC3).
* The errors of the file shown with the place and the reason: vacant shops, shops or crafts without a name, places without a level, invalid levels, invalid polygons, repeated ids (AC4, R4, R5).
* The summary by level, with the totals per type and per category (AC5, A2).
* Two shops with the same name saved as two shops, every imported shop active (R6, R7); an import run twice updates the places (A3).
* PL/SQL function `fn_import_place`, with its anonymous-block tests (NFR08, NFR09, NFR10).
* Columns `AREA.latitude` and `AREA.longitude` (NFR07).
* Back-office option 12 and its feature flag `feature.importPlaces`.
* Unit tests isolated from the database with Mockito or a fake DAO (NFR11).

### Out-of-Scope
* Option 1 (USLP06) and the searches of USEI06 to USEI10, except the comparison of the point in TC-05.
* The polygons (`VERTEX`) of the places: option 12 saves only the point (D6 of the readme).
* The ER diagram of USBD04 (still to update, see the DoD of the readme).

---

## 🛠️ Test Environment & Setup

* **Database from scratch** (Oracle XE running), connected as SHOPROBOT, from the repository folder. Run the scripts **one at a time**:
  ```
  @database/02-schema.sql
  @database/03-base-data.sql
  @database/04-functions.sql
  @database/tests/test-fn_import_place.sql
  ```
  With Docker (`gvenzl/oracle-xe`): `docker cp database oracle-xe:/tmp/qa/database`, then `docker exec -it -w /tmp/qa oracle-xe sqlplus SHOPROBOT@//localhost:1521/XEPDB1`.
* **Build and unit tests**, from the `JavaApp` folder, with JDK 21 (`export JAVA_HOME=$(/usr/libexec/java_home -v 21)`): `mvn -B clean verify`
* **Run the back-office** (with the `DB_` variables set), **from the `JavaApp` folder**, so that `data/export-norteshopping.geojson` is found. The first command updates the copy of `shared-library` that `app-two` uses:
  ```
  mvn -q -pl shared-library install -DskipTests
  mvn -q -pl app-two exec:java
  ```
  Option **12**, then `Map file [data/export-norteshopping.geojson]` (Enter = default).
* **Feature flag off:** `mvn -q -pl app-two exec:java -Dfeature.importPlaces=false`
* **SQL to check the places:**
  ```sql
  -- places with a point, per type
  SELECT c.name AS type, COUNT(*) FROM AREA a
  JOIN AREA_TYPE t ON t.area_type_id = a.area_type_id
  JOIN AREA_CATEGORY c ON c.category_id = t.category_id
  WHERE a.latitude IS NOT NULL GROUP BY c.name ORDER BY 1;

  -- one place with its type, category, level and point
  SELECT a.name, c.name AS type, t.name AS category, l.level_number, a.latitude, a.longitude, a.shop_id, a.elevator_id
  FROM AREA a
  JOIN AREA_TYPE t ON t.area_type_id = a.area_type_id
  JOIN AREA_CATEGORY c ON c.category_id = t.category_id
  JOIN SHOPPING_LEVEL l ON l.level_id = a.level_id
  WHERE a.source_id = 'way/1368109332';
  ```
* **Small file with errors** for TC-09 (save it as `JavaApp/qa-uslp07.geojson`):
  ```json
  {"type":"FeatureCollection","features":[
   {"type":"Feature","id":"qa/1","properties":{"shop":"clothes","name":"QA Shop","level":"ground"},
    "geometry":{"type":"Polygon","coordinates":[[[-8.656,41.18],[-8.655,41.18],[-8.655,41.181],[-8.656,41.181],[-8.656,41.18]]]}},
   {"type":"Feature","id":"qa/2","properties":{"shop":"clothes","level":"0"},
    "geometry":{"type":"Polygon","coordinates":[[[-8.656,41.18],[-8.655,41.18],[-8.655,41.181],[-8.656,41.181],[-8.656,41.18]]]}},
   {"type":"Feature","id":"qa/3","properties":{"amenity":"toilets","level":"0.5"},
    "geometry":{"type":"Polygon","coordinates":[[[-8.656,41.18],[-8.655,41.18],[-8.655,41.181],[-8.656,41.181],[-8.656,41.18]]]}},
   {"type":"Feature","id":"qa/3","properties":{"amenity":"cafe","name":"Copy","level":"1"},
    "geometry":{"type":"Polygon","coordinates":[[[-8.656,41.18],[-8.655,41.18],[-8.655,41.181],[-8.656,41.181],[-8.656,41.18]]]}},
   {"type":"Feature","id":"qa/4","properties":{"amenity":"bank","name":"QA Bank","level":"0"},
    "geometry":{"type":"Polygon","coordinates":[[[-8.656,41.18],[-8.655,41.181],[-8.656,41.18]]]}}
  ]}
  ```
  After TC-09, remove the place it saves: `DELETE FROM AREA WHERE source_id LIKE 'qa/%'; COMMIT;`
* **Test data (`export-norteshopping.geojson`):**

  | Type | Read | Errors | Imported |
    | :--- | ---: | ---: | ---: |
  | shop | 197 | 5 vacant | 192 |
  | craft | 3 | 0 | 3 |
  | amenity | 84 | 2 without a level | 82 |
  | elevator | 6 | 0 | 6 |
  | **Total** | **290** | **7** | **283**, on 10 levels |

  The base data already has the areas of Worten (`way/1368168053`, shop 1), Continente (`way/1368388221`, shop 2) and FNAC (`way/1368109332`, shop 3): option 12 updates them and keeps their shops (A3), and creates the other 189 shops.

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run. Run the functional cases in this order, on the database created from scratch.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1, AC4, AC5) | First import of the map | Functional | Database from scratch | 1. Option 12 2. Enter | `7 problem(s) found:` with the 5 vacant shops (`way/1368109305`, `way/1368109306`, `way/1368109327`, `way/1368207255`, `way/1368207256`) and `way/1417769746 (MTS-00097/98): missing level, not imported.` and `way/1419353486 (MTS-00190/192): ...`; `Imported 283 place(s) on 10 level(s).`; levels `-4, -3, -2, -1, 0, 0.5, 1, 1.25, 1.5, 2` in this order, each with `Types:` and `Categories:`; level 0: `134 place(s)`, `Types: amenity 13, craft 3, shop 118` | 🟢 PASS | 2026-11-21 | — |
| **TC-02** (A3) | Import again | Functional + SQL | TC-01 | 1. Option 12, Enter 2. `SELECT COUNT(*) FROM AREA WHERE latitude IS NOT NULL;` | The same output as TC-01, no error; still 283 rows | 🟢 PASS | 2026-11-21 | — |
| **TC-03** (AC2, AC3) | Places saved per type | SQL | TC-01 | 1. The first SQL of the setup | amenity 82, craft 3, elevator 6, shop 192 (283 rows, each with a latitude and a longitude) | 🟢 PASS | 2026-11-21 | — |
| **TC-04** (AC2, A1) | The examples of the statement | SQL | TC-01 | 1. The second SQL of the setup for `way/1368109332`, `way/1368178888` and `relation/18858596` | `Fnac`, shop, electronics, level 0; `Wizink`, amenity, bank, level 0; `parking underground -1`, amenity, parking, level -1; each with a point | 🟢 PASS | 2026-11-21 | — |
| **TC-05** (AC3) | The point is the one of USEI06 | Functional + SQL | TC-01 | 1. Option 8, Enter, `way/1368168053` 2. SQL of the setup for `way/1368168053` | The latitude and longitude of the database are the ones shown by option 8 for Worten (7 decimals) | 🟢 PASS | 2026-11-21 | — |
| **TC-06** (R2, R6, R7) | Shops, crafts and the two Worten | SQL | TC-01 | 1. `SELECT a.source_id, s.shop_id, s.active FROM AREA a JOIN SHOP s ON s.shop_id = a.shop_id WHERE UPPER(s.name) = 'WORTEN';` 2. The second SQL for `way/1368423127` (Starbucks) and `way/1368109329` (PC. Clinic) | Two Worten with different `shop_id`, both `active = 1`; Starbucks is a shop (`coffee`) with a `shop_id`; PC. Clinic is a craft (`electronics_repair`) with no `shop_id` | 🟢 PASS | 2026-11-21 | — |
| **TC-07** (A2) | Elevators | SQL | TC-01 | 1. `SELECT a.source_id, a.elevator_id, l.level_number FROM AREA a JOIN SHOPPING_LEVEL l ON l.level_id = a.level_id WHERE a.source_id IN ('way/1368406560', 'way/1368442188');` | Each has its own `elevator_id`; `way/1368406560` on level -2 and `way/1368442188` on level -4 (their lowest levels) | 🟢 PASS | 2026-11-21 | — |
| **TC-08** (AC1) | Decimal levels | SQL | TC-01 | 1. `SELECT level_number FROM SHOPPING_LEVEL WHERE location_id = 1 ORDER BY 1;` | The 10 levels, with `.5`, `1.25` and `1.5`, each once | 🟢 PASS | 2026-11-21 | — |
| **TC-09** (AC4, R4, R5, A1) | File with errors | Functional | The small file of the setup | 1. Option 12, `qa-uslp07.geojson` | `4 problem(s) found:` `qa/1 (QA Shop): invalid level "ground", not imported.`, `qa/2: shop with no name, not imported.`, `qa/3 (Copy): repeated id, only the first feature with this id is kept.`, `qa/4 (QA Bank): the polygon is not valid (at least 3 corners), not imported.`; `Imported 1 place(s) on 1 level(s).`; `Level 0.5: 1 place(s)` with `Categories: toilets 1` (saved as `toilets 0.5`) | 🟢 PASS | 2026-11-21 | — |
| **TC-10** (AC4) | File that does not exist | Functional | — | 1. Option 12, `nope.geojson` | `Error: File not found: nope.geojson`; back to the menu; nothing saved | 🟢 PASS | 2026-11-21 | — |
| **TC-11** | Feature flag off | Functional | — | 1. Run with `-Dfeature.importPlaces=false` 2. Option 12 | `This feature is not available yet.` | 🟢 PASS | 2026-11-21 | — |
| **TC-12** (NFR10) | Anonymous-block tests | PL/SQL | Scripts run | 1. `@database/tests/test-fn_import_place.sql` | 9 `PASS`, no `FAIL`; the base data unchanged (every block ends with `ROLLBACK`) | 🟢 PASS | 2026-11-21 | — |
| **TC-13** | Unit tests | Automated | — | 1. `mvn -B clean verify` | BUILD SUCCESS, 0 failures; `MallPlaceReaderTest` 19, `PlaceSummaryTest` 6, `JdbcMallPlaceDaoTest` 5, `MallPlaceImporterTest` 5, `MallPlacesImportUITest` 7, 4 USLP07 tests in `BackOfficeConsoleUITest`; no USLP07 test disabled | 🟢 PASS | 2026-11-21 | — |
| **TC-14** (NFR08, NFR09, D3) | PL/SQL API | Code Review | — | 1. Read `JdbcMallPlaceDao`, `MallPlaceImporter` and `fn_import_place.sql` | Only a function (no procedures, collections or records); no `COMMIT` in it; one call per place, and a refused place does not stop the others | 🟢 PASS | 2026-11-21 | — |
| **TC-15** (NFR07) | Data model | Code Review | — | 1. `database/02-schema.sql`, `doc/USBD04/ddl.sql`, `doc/USBD04/readme.md` | `latitude NUMBER(10,7)` between -90 and 90 and `longitude NUMBER(10,7)` between -180 and 180 in `AREA`, in both scripts; the change recorded in USBD04 | 🟢 PASS | 2026-11-21 | — |
| **TC-16** | USLP09 with the imported shops | Functional | TC-01 | 1. Option 6, `Worten` | The two Worten listed (`way/1368168053` and `way/1368388223`) and one can be chosen (R6) | 🟢 PASS | 2026-11-21 | — |
| **TC-17** | Readme and diagram | Code Review | — | 1. Compare the rules R1 to R7 with the forum answers 2. Compare `sequence-diagram.svg` with option 12 | The rules are the ones of the client; the diagram shows the real calls | 🟢 PASS | 2026-11-21 | — |

### Execution Log

Executed by Tiago Teixeira on 2026-11-21, Linux, JDK 21, Oracle XE in Docker, database created from scratch with `02-schema.sql`, `03-base-data.sql` and `04-functions.sql`.

* **TC-01:** `7 problem(s) found:` with the 5 vacant shops and the 2 places without a level (`MTS-00097/98`, `MTS-00190/192`); `Imported 283 place(s) on 10 level(s).`; levels -4, -3, -2, -1, 0, 0.5, 1, 1.25, 1.5, 2 in this order, each with `Types:` and `Categories:`; level 0: `134 place(s)`, `amenity 13, craft 3, shop 118`. The 10 levels add up to 283 (3 + 6 + 5 + 2 + 134 + 19 + 105 + 1 + 7 + 1).
* **TC-02:** the second import gave exactly the same output, with no error; still 283 rows with a point.
* **TC-03:** amenity 82, craft 3, elevator 6, shop 192.
* **TC-04:** Fnac (shop, electronics, level 0), Wizink (amenity, bank, level 0) and `parking underground -1` (amenity, parking, level -1), each with a latitude and a longitude.
* **TC-05:** the point of Worten in the database is the one shown by option 8.
* **TC-06:** two Worten with different `shop_id`, both active; Starbucks saved as a shop (`coffee`); PC. Clinic saved as a craft with no `shop_id`.
* **TC-07:** each elevator with its own `elevator_id`, on its lowest level (-2 and -4).
* **TC-08:** the 10 levels, with `0.5`, `1.25` and `1.5`, each once.
* **TC-09:** the 4 expected problems (invalid level, shop with no name, repeated id, invalid polygon); `Imported 1 place(s) on 1 level(s).`; `Level 0.5: 1 place(s)` with `toilets 1`. The test place was deleted afterwards.
* **TC-10:** `Error: File not found: nope.geojson`; back to the menu; nothing saved.
* **TC-11:** with `-Dfeature.importPlaces=false`, option 12 shows `This feature is not available yet.`
* **TC-12:** `test-fn_import_place.sql`: 9 `PASS`, no `FAIL`.
* **TC-13:** `mvn -B clean verify`: BUILD SUCCESS, 0 failures, no USLP07 test disabled.
* **TC-14:** only the function `fn_import_place`, no procedures, collections, records or `COMMIT`; one call per place.
* **TC-15:** `latitude` and `longitude` `NUMBER(10,7)` with their limits in `AREA`, in both scripts.
* **TC-16:** option 6 with `Worten` lists the two Worten and one can be chosen.
* **TC-17:** rules R1 to R7 match the forum answers; the diagram shows the calls of option 12.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| — | No defects found | — | — | — | — | — |

**Known limitations (from the readme):**
* Option 1 (USLP06) creates shop areas without `source_id`: running options 1 and 12 on the same database gives different rows for the same shops.
* A place of several levels (elevators) is saved only on its lowest level.
* Only the point of each area is saved, not its polygon.
* The ER diagram of USBD04 does not show the new columns yet.
* The names of the amenities and elevators without a name are made by the system.

---

## 🤖 Unit Tests

* **Related App:** JavaApp (`shared-library`, `app-two`) and `database/`
* **Related Code:** `MallPlace`, `MallPlaceReadResult`, `MallPlaceReader`, `PlaceSummary`, `MallPlaceImportResult`, `MallPlaceImporter`, `MallPlaceDao`, `JdbcMallPlaceDao`, `IndoorMapReader` (shared helpers), `MallPlacesImportUI`, `BackOfficeConsoleUI` (option 12), `fn_import_place`
* **Automated Tests:** `MallPlaceReaderTest` (19), `PlaceSummaryTest` (6), `JdbcMallPlaceDaoTest` (5, Mockito), `MallPlaceImporterTest` (5, Mockito), `MallPlacesImportUITest` (7, fake DAO), `BackOfficeConsoleUITest` (4 for option 12, fake DAO); anonymous blocks: 9
* **Execution:** `mvn -B clean verify` and `test-fn_import_place.sql`
* **Author result:** BUILD SUCCESS, the 46 tests above passing (2026-11-21); 9 `PASS` in the anonymous blocks (2026-11-20)
* **QA result:** BUILD SUCCESS, 0 failures; 9 `PASS` in the anonymous blocks (2026-11-21)

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 17
* **Passed:** 17
* **Failed:** 0
* **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - All levels are valid | 🟢 PASS | TC-01, TC-08 | |
| AC2 - Places read with their data | 🟢 PASS | TC-03, TC-04, TC-06 | |
| AC3 - Places saved with their location | 🟢 PASS | TC-03, TC-05 | |
| AC4 - Import errors | 🟢 PASS | TC-01, TC-09, TC-10 | |
| AC5 - Summary by level | 🟢 PASS | TC-01, TC-09 | |

### Code Review

* [x] Javadoc on classes and public methods
* [x] DAO pattern and PL/SQL API only: no SQL in Java, no procedures, collections or records (NFR08, NFR09) (TC-14)
* [x] No `COMMIT` inside the function (TC-14)
* [x] No business rules in the UI: it asks, calls the importer and prints (`MallPlacesImportUI`)
* [x] The point calculated with the code of USEI06 (TC-05)
* [x] Unit tests isolate the database (NFR11) (TC-13)
* [x] Feature flag works (TC-11)
* [x] Data model updated (NFR07) (TC-15)
* [x] No failing tests in `main` (TC-13)

### Final QA Recommendation

> **Approved.** USLP07 meets AC1 to AC5 and the rules R1 to R7. The import of the provided map gives the expected 283 places on 10 levels, the errors are reported with the place and the reason, a second import updates the places with no duplicates, and the unit and PL/SQL tests pass. The known limitations of the readme are accepted for Sprint 2.

* [x] **QA Sign-off Approved**
* **Signed By:** Tiago Teixeira
* **Date:** 2026-11-21