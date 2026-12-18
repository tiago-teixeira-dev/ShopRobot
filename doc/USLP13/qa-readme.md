# 🧪 QA & Test Documentation: [USLP13] Choose the default delivery spot near a place of the mall

* **User Story Reference:** [USLP13: Choose the default delivery spot near a place of the mall](./readme.md) (sub-issues #301 to #306; QA #307)
* **Author (DEV):** Tiago Teixeira
* **QA Lead / Owner:** João Teixeira
* **Target Environment:** JDK 21; Oracle XE 21c in Docker (`oracle-xe`, user `SHOPROBOT`, `XEPDB1`) with the map of USLP07 imported; the `DB_` variables set (NFR06).
* **Build / Release Version:** Sprint 3, `main` at `3ef42fa`, unit tests on 2026-12-12 with JDK 21, `DB_URL` empty; Oracle runs on 2026-12-18 at `8d5f1a8`, on the local Oracle XE 21c created again with `02-schema.sql`, `03-base-data.sql`, `04-functions.sql` and the map of USLP07 imported (back-office option 12)
* **QA Status:** 🟢 **PASS** (2026-12-18). The 33 USLP13 unit tests pass, the three PL/SQL test scripts give 16 `PASS` and 0 `FAIL` on Oracle, the functional runs against Oracle (TC-01 to TC-12) pass and the code review finds no defect.

---

## 🎯 QA Strategy & Scope

### In-Scope
* A spot is a place of the mall, chosen from a list (AC1).
* The current spot is shown first (AC2).
* The level is asked before the place (AC3).
* The places of the level, without elevators, toilets and the food court (AC4).
* The confirmation text and its format (AC5): level without useless zeros, longitude first, 8 decimals with a dot.
* A new spot replaces the old one; wrong input; going back with Enter.
* Shopping menu option 5 and its feature flag `feature.deliverySpot` (D9, D10).
* The PL/SQL functions and their anonymous-block tests (NFR08, NFR09, NFR10); the new column `CUSTOMER.delivery_area_id` (NFR07).
* Mockito in the DAO and service tests (NFR11).

### Out-of-Scope
* The import of the places (USLP07, already verified).
* The use of the spot at checkout (USLP16) and as the place of a station (USLP14).

---

## 🛠️ Test Environment & Setup

* **Database**, from the repository folder:
  ```bash
  docker start oracle-xe
  docker cp database/. oracle-xe:/tmp/database/
  docker exec -it -w /tmp oracle-xe sqlplus SHOPROBOT@XEPDB1
  ```
  On a database created before USLP13, add the column first:
  ```sql
  ALTER TABLE CUSTOMER ADD delivery_area_id NUMBER(10);
  ALTER TABLE CUSTOMER ADD CONSTRAINT FK_CUSTOMER_DELIVERY_AREA
      FOREIGN KEY (delivery_area_id) REFERENCES AREA (area_id);
  ```
  Then compile the functions and run the tests:
  ```sql
  @database/04-functions.sql
  @database/tests/test-fn_get_places_by_level.sql
  @database/tests/test-fn_get_delivery_spot.sql
  @database/tests/test-fn_set_delivery_spot.sql
  ```
* **Build and unit tests**, from the `JavaApp` folder, with JDK 21:
  ```bash
  mvn -B clean verify
  ```
* **Only the USLP13 tests:**
  ```bash
  mvn -B -pl shared-library test -Dtest='DeliverySpotTest,MallPlaceOptionTest,DeliverySpotServiceTest,JdbcDeliverySpotDaoTest'
  mvn -q -pl shared-library install -DskipTests
  mvn -B -pl app-one test -Dtest='DeliverySpotUITest'
  ```
* **Run the Shopping application**, from the `JavaApp` folder:
  ```bash
  mvn -q -pl shared-library install -DskipTests
  mvn -q -pl app-one exec:java
  ```
  Identify yourself with an email (USLP10), then option **5 - Delivery location**. The levels and the places are numbered: type the number; Enter goes back.
* **Feature flag off:** `mvn -q -pl app-one exec:java -Dfeature.deliverySpot=false`.
* **Check the saved spot** in sqlplus:
  ```sql
  SELECT customer_id, delivery_area_id FROM CUSTOMER WHERE email = '<your email>';
  ```

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC2) | Customer without a spot | Functional | Identified customer with no spot | 1. Option 5 | `You have no delivery spot yet.`, then `Levels:` | 🟢 | 2026-12-18 |  |
| **TC-02** (AC3) | Level first | Functional | TC-01 | 1. Look at the screen | The numbered levels (`1. Level ...`) and `Choose a level (Enter to go back):` come before any place | 🟢 | 2026-12-18 |  |
| **TC-03** (AC3) | Decimal levels | Functional | TC-01 | 1. Look at the list of levels | Levels such as `0.5`, `1.25`, `1.5` are shown as they are, not as `0` or `1` | 🟢 | 2026-12-18 |  |
| **TC-04** (AC4) | Places of level 0 | Functional | TC-01 | 1. Choose level 0 | Numbered list `n. NAME (category, type)`; 131 places | 🟢 | 2026-12-18 |  |
| **TC-05** (AC4) | Elevators, toilets and food court left out | Functional + SQL | TC-04 | 1. Look for `elevator`, `toilets`, `food_court` in the list 2. Run `test-fn_get_places_by_level.sql` | None in the list; 5 `PASS` | 🟢 | 2026-12-18 |  |
| **TC-06** (AC1, AC5) | Choose a place | Functional | TC-04 | 1. Type the number of FNAC | `Selected delivery spot in level 0, near FNAC (<lon>, <lat>)`, longitude first, 8 decimals, dot | 🟢 | 2026-12-18 |  |
| **TC-07** (AC1) | Spot saved in the database | Functional | TC-06 | 1. Query of the setup | `delivery_area_id` = area id of FNAC | 🟢 | 2026-12-18 |  |
| **TC-08** (AC2) | Current spot shown first | Functional | TC-06 | 1. Option 5 again | `Current delivery spot in level 0, near FNAC (...)` before the levels | 🟢 | 2026-12-18 |  |
| **TC-09** (A4) | New spot replaces the old one | Functional | TC-08 | 1. Choose another place 2. Option 5 again | The new place is the current spot | 🟢 | 2026-12-18 |  |
| **TC-10** | Wrong input | Functional | TC-01 | 1. `abc` 2. `999` 3. `0` | `Invalid option.` each time; asked again; nothing saved | 🟢 | 2026-12-18 |  |
| **TC-11** | Enter goes back | Functional | TC-01 | 1. Choose a level 2. Enter on the places 3. Enter on the levels | Back to the levels, then to the menu; nothing saved | 🟢 | 2026-12-18 |  |
| **TC-12** (D10) | Feature flag off | Functional | — | 1. Run with `-Dfeature.deliverySpot=false` 2. Option 5 | `This feature is not available yet.` | 🟢 | 2026-12-18 |  |
| **TC-13** (D4) | The database refuses a wrong place | SQL | — | 1. Run `test-fn_set_delivery_spot.sql` | 7 `PASS` (unknown customer `-20003`; elevator, toilets, no point, unknown place `-20004`; missing value `-20002`) | 🟢 | 2026-12-18 |  |
| **TC-14** (AC2) | Spot read from the database | SQL | — | 1. Run `test-fn_get_delivery_spot.sql` | 4 `PASS` | 🟢 | 2026-12-18 |  |
| **TC-15** | Unit tests | Automated | — | 1. `mvn -B clean verify` | BUILD SUCCESS; 33 USLP13 tests pass (7 + 2 + 8 + 7 + 9) | 🟢 | 2026-12-12 |  |
| **TC-16** (NFR08, NFR09, NFR11) | Data access | Code Review | — | 1. Read `JdbcDeliverySpotDao`, `DeliverySpotService`, the three functions | Java only calls the functions through `PlsqlDao`; no procedures, collections or records; no `COMMIT` in the functions; Mockito in `DeliverySpotServiceTest` and `JdbcDeliverySpotDaoTest` | 🟢 | 2026-12-12 |  |
| **TC-17** | PL/SQL taught in BDDAD | Code Review | — | 1. Read the three functions and their tests | Only constructs of the classes (`SYS_REFCURSOR`, `RAISE_APPLICATION_ERROR`, `JOIN`, `IS NULL`, `NOT IN`, `COUNT`, `SQLERRM`, `LIKE`) | 🟢 | 2026-12-13 |  |
| **TC-18** | No rules in the UI | Code Review | — | 1. Read `DeliverySpotUI` | Only reads, calls `DeliverySpotService` and prints | 🟢 | 2026-12-12 |  |
| **TC-19** (NFR07) | Data model | Code Review | — | 1. Read `02-schema.sql`, the domain model and the data dictionary | Column `CUSTOMER.delivery_area_id` and `FK_CUSTOMER_DELIVERY_AREA` in the three | 🟢 | 2026-12-18 |  |
| **TC-20** (NFR05) | Readme and diagram | Code Review | — | 1. Compare `sequence-diagram.svg` and the readme with the code | They match the code | 🟢 | 2026-12-18 |  |

### Execution Log

* **TC-01 to TC-12:** run by the QA on 2026-12-18 with the Shopping application against the local Oracle XE (`DB_URL` set), option 5, with the map of USLP07 imported: every output as expected.
* **TC-05, TC-13, TC-14 (PL/SQL):** run on 2026-12-18 on the local Oracle XE, after `02-schema.sql`, `03-base-data.sql`, `04-functions.sql` and the import of the map (back-office option 12): `test-fn_get_places_by_level.sql` 5 `PASS` ("131 places on level 0, none excluded"), `test-fn_get_delivery_spot.sql` 4 `PASS`, `test-fn_set_delivery_spot.sql` 7 `PASS`; 16 `PASS`, 0 `FAIL`, no `ORA-` error. Every block ends with `ROLLBACK`. On the base data alone (without the map) the scripts fail, as the setup says: they need the places of USLP07.
* **TC-15:** `mvn -B clean verify` (JDK 21, `DB_URL` empty), `main` at `3ef42fa`: BUILD SUCCESS; `shared-library` 881 tests, `app-one` 69, `app-two` 176 (1 skipped), `app-three` 56; 0 failures; `DeliverySpotTest` 7, `MallPlaceOptionTest` 2, `DeliverySpotServiceTest` 8, `JdbcDeliverySpotDaoTest` 7, `DeliverySpotUITest` 9 = 33, 0 failures, 0 skipped.
* **TC-16:** `JdbcDeliverySpotDao extends PlsqlDao` (`JavaApp/shared-library/src/main/java/com/example/dao/JdbcDeliverySpotDao.java:16`); `grep -i commit` in the three functions finds only the header comment "No COMMIT".
* **TC-18:** `DeliverySpotUI` only reads the choice, calls `DeliverySpotService` and prints.
* **TC-19:** `CUSTOMER.delivery_area_id` (`database/02-schema.sql:123`) and `FK_CUSTOMER_DELIVERY_AREA` (`:336-337`) present; on 2026-12-18 also checked in the domain model (`doc/domain-model/domain-model.puml`, `Customer "0..*" -- "0..1" Area : delivery spot`) and in the data dictionary (`doc/USBD04/readme.md`, `CUSTOMER ... delivery_area_id (optional)`).
* **TC-17:** `fn_get_places_by_level`, `fn_set_delivery_spot` and `fn_get_delivery_spot` use only `SYS_REFCURSOR`, `RAISE_APPLICATION_ERROR`, `JOIN`, `NOT IN` and `COUNT`; no `BULK COLLECT`, `FORALL`, records, collections, `EXECUTE IMMEDIATE` or `COMMIT`.
* **TC-20:** reviewed on 2026-12-18: `sequence-diagram.puml`/`.svg` match the code: `DeliverySpotService.current`, `levels`, `placesOf`, `choose`; `JdbcDeliverySpotDao.findByCustomer`, `findLevels`, `findPlacesByLevel`, `save`; the functions `fn_get_delivery_spot`, `fn_get_levels`, `fn_get_places_by_level`, `fn_set_delivery_spot`; the messages of `DeliverySpotUI` and the flag and identification checks of `ShoppingConsoleUI`.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| | | | | | | |

**Known limitations (from the readme):**
* A place on several levels is only offered on its lowest level.
* `AREA` keeps 7 decimals, so the 8th decimal of AC5 is always `0`.
* The excluded types are fixed in SQL.
* Option 5 has no automated test (checked in TC-11 and TC-12).

---

## 🤖 Unit Tests

* **Related App:** JavaApp (`shared-library`, `app-one`), `database/`
* **Related Code:** `DeliverySpot`, `MallPlaceOption`, `DeliverySpotService`, `DeliverySpotDao`, `JdbcDeliverySpotDao`, `DeliverySpotUI`, `ShoppingConsoleUI` (option 5); `fn_get_places_by_level`, `fn_get_delivery_spot`, `fn_set_delivery_spot`
* **Automated Tests:** `DeliverySpotTest` (7), `MallPlaceOptionTest` (2), `DeliverySpotServiceTest` (8), `JdbcDeliverySpotDaoTest` (7), `DeliverySpotUITest` (9); anonymous blocks: 5 + 4 + 7
* **Execution:** `mvn -B clean verify` (JDK 21); the three `test-fn_*.sql` in sqlplus
* **Author result:** all the tests above passing (2026-11-29)
* **QA result:** 33/33 pass (TC-15); anonymous blocks 5 + 4 + 7 = 16 `PASS` on Oracle (2026-12-18)

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 20 of 20
* **Passed:** 20
* **Failed:** 0
* **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Spot near a place of the mall | 🟢 | TC-06, TC-07, TC-15 | |
| AC2 - Current spot shown | 🟢 | TC-01, TC-08, TC-14, TC-15 | |
| AC3 - Level first | 🟢 | TC-02, TC-03, TC-15 | |
| AC4 - Places of the level | 🟢 | TC-04, TC-05, TC-15 | |
| AC5 - Spot confirmed | 🟢 | TC-06, TC-15 | |

### Code Review

* [x] Javadoc on classes and public methods (every public type and method of `DeliverySpot`, `MallPlaceOption`, `DeliverySpotService`, `DeliverySpotDao`, `JdbcDeliverySpotDao`, `DeliverySpotUI`)
* [x] Java access through DAO and PL/SQL API only; no procedures, collections or records (TC-16)
* [x] PL/SQL only with constructs taught in BDDAD (TC-17)
* [x] No business rules in the UI (TC-18)
* [x] Feature flag works (TC-12)
* [x] Data model and data dictionary updated (TC-19)
* [x] Diagram in SVG matches the code (NFR05, TC-20)
* [x] No failing tests in `main` (TC-15)

### Final QA Recommendation

> AC1 to AC5 are met in the unit tests (TC-15), against Oracle (TC-01 to TC-12) and in the three PL/SQL test scripts (16 `PASS`, 0 `FAIL`). The data access follows NFR08/NFR09 (TC-16), the PL/SQL uses only BDDAD constructs (TC-17), and the data model, data dictionary and diagram match the code (TC-19, TC-20). No defect found. Verdict: 🟢 PASS. The remarks of 2026-12-13 (QA-R1, Oracle runs not done; TC-19 and TC-20 not fully reviewed) are closed by the review of 2026-12-18.

* [x] **QA Sign-off Approved**
* **Signed By:** João Teixeira
* **Date:** 2026-12-18
