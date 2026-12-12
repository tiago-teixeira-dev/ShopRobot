# 🧪 QA & Test Documentation: [USLP18] Export the processed orders for the robot and station applications

* **User Story Reference:** [USLP18: Export the processed orders of a period](./readme.md) (sub-issues #345 to #351; QA #352)
* **Author (DEV):** Tiago Teixeira
* **QA Lead / Owner:** Gonçalo Leite
* **Target Environment:** macOS, JDK 21, local Oracle XE 21c in Docker (NFR06), `SHOPROBOT` schema with `02-schema.sql`, `03-base-data.sql` and `04-functions.sql`
* **Build / Release Version:** Sprint 3, `main` at commit `22b3dac`, tested on 2026-12-12; re-test of B1 at `aefb637` (2026-12-12)
* **QA Status:** 🟢 **Pass with remarks** (after the re-test). The first run failed with bug B1 (`export-route.csv` had the elevator stops of the way back after the delivery, so the ARQCP import of USAC06 refused the file). B1 was fixed in `aefb637` (#487); TC-04, TC-13 and TC-14 were run again and pass. Remarks R1 and R2 are documented in the readme.

---

## 🎯 QA Strategy & Scope

### In-Scope
* Range of delivery dates (AC1) and its validation (D7).
* List of the processed orders and confirmation before writing (AC2).
* Robots and stations of the exported orders, each once, with their current data (AC3, D3).
* The four files and their columns, as in the *CSV contract* of the readme (AC4 to AC7, D1).
* All or nothing: the old files stay if the export fails (D4).
* PL/SQL functions `fn_get_export_*` and their anonymous-block tests (NFR08, NFR09, NFR10).
* Feature flag `feature.exportOrders` (D8).
* Unit tests isolated from the database with Mockito or fakes (NFR11).
* The files read by the ARQCP import (USAC03 to USAC06), as far as those stories are done.

### Out-of-Scope
* The processing of the orders (USLP17): used only to prepare the data.
* The ARQCP applications themselves.

---

## 🛠️ Test Environment & Setup

* **Database:** Oracle XE running, `DB_URL`, `DB_USER` and `DB_PASSWORD` set (see `doc/NFR06/setup-guide.md`).
* **Scripts**, connected as SHOPROBOT, from the repository folder:
  ```
  @database/02-schema.sql
  @database/03-base-data.sql
  @database/04-functions.sql
  @database/tests/test-fn_get_export_orders.sql
  @database/tests/test-fn_get_export_sub_orders.sql
  @database/tests/test-fn_get_export_stops.sql
  @database/tests/test-fn_get_export_robots.sql
  @database/tests/test-fn_get_export_stations.sql
  ```
* **Build and tests**, from the `JavaApp` folder: `mvn -B clean verify`
* **Run the back-office**, from the `JavaApp` folder: `mvn -q -pl shared-library install -DskipTests` and then `mvn -q -pl app-two exec:java`. The files are written in `JavaApp/exports/`.

### Test data (prepare before TC-01)

The export needs orders processed by USLP17 (status `ASSIGNED`). Follow the *Test data* of `doc/USLP17/qa-readme.md` and process with option 14:

1. Two orders delivered on the **same day**, one with **two robots** and shops on **two levels** (so the route has elevator stops).
2. One order delivered on the **next day**, using one of the robots of the first day (the robot must appear once in `export-robots.csv`).
3. One order still `PENDING` (not processed) and one cancelled order on the same days: they must not be exported.

Write the ids used (orders, robots, stations, dates) in the execution log.

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1, AC2) | Orders of a range | Functional | Test data | 1. Option 15 2. From = first day, To = next day | The processed orders of the two days (id, delivery time, customer, robots); pending and cancelled orders not listed; "Write the files? (y/n)" | 🟢 | 2026-12-12 |  |
| **TC-02** (AC2) | Answer `n` | Functional | TC-01 | 1. `n` | "Nothing was written."; no file changed in `exports/` | 🟢 | 2026-12-12 |  |
| **TC-03** (AC4) | Orders file | Functional | TC-01 | 1. `y` 2. Open `export-orders-robot.csv` | "Written: ..." for the 4 files; header of the contract; one row per sub-order with order, sub-order, start, delivery, robot, customer name and email; times `YYYY-MM-DD HH:MM` | 🟢 | 2026-12-12 |  |
| **TC-04** (AC5) | Routes file | Functional | TC-03 | 1. Open `export-route.csv` | Stops numbered 1, 2, … per sub-order; types `shop`, `elevator`, `delivery`; a level change is two `elevator` rows; `delivery` is the last stop of each sub-order; longitude before latitude, 8 decimals | 🟢 | 2026-12-12 (re-test) | B1, R1 |
| **TC-05** (AC3, AC6) | Robots file | Functional | TC-03 | 1. Open `export-robots.csv` | Only the robots of the exported sub-orders, each once (also the one used on two days); battery with 2 decimals, status, station, level, point, max weight, max volume, cooling `0`/`1` | 🟢 | 2026-12-12 |  |
| **TC-06** (AC3, AC7) | Stations file | Functional | TC-03 | 1. Open `export-stations.csv` | Only the stations of those robots, each once, with name, level, point and capacity | 🟢 | 2026-12-12 |  |
| **TC-07** | Whole last day | Functional | Order delivered late on the last day (for example 22:00) | 1. Range ending on that day | The order is exported (A1) | 🟢 | 2026-12-12 |  |
| **TC-08** | No orders in the range | Functional | — | 1. A range with no processed order | "No processed orders in this range."; no file changed | 🟢 | 2026-12-12 |  |
| **TC-09** (D7) | Invalid dates | Functional | — | 1. From `2026-13-01` 2. From `2026-12-06`, To `2026-12-05` | "Invalid date: use YYYY-MM-DD." and "The start date must not be after the end date."; the dates are asked again | 🟢 | 2026-12-12 |  |
| **TC-10** | Enter goes back | Functional | — | 1. Enter on From | Back to the menu | 🟢 | 2026-12-12 |  |
| **TC-11** (D4) | A new export replaces the old one | Functional | TC-03 | 1. Export a smaller range with `y` | The 4 files have only the rows of the new range; no `.tmp` left in `exports/` | 🟡 | 2026-12-12 | R2 |
| **TC-12** (D8) | Feature flag off | Functional | — | 1. Run with `-Dfeature.exportOrders=false` 2. Option 15 | "This feature is not available yet." | 🟢 | 2026-12-12 |  |
| **TC-13** (D1) | ARQCP import | Integration | TC-03; USAC03 to USAC06 done | 1. Import the 4 files with the ARQCP application | Read with no format errors (or: compare with `doc/USLP18/samples/`) | 🟢 | 2026-12-12 (re-test) | B1 |
| **TC-14** (NFR10) | Anonymous-block tests | PL/SQL | Scripts run | 1. Run the five test scripts | 10 `PASS`, no `FAIL` | 🟢 | 2026-12-12 |  |
| **TC-15** (NFR11) | Unit tests | Automated | — | 1. `mvn -B clean verify` | BUILD SUCCESS, 0 failures | 🟢 | 2026-12-12 |  |

### Execution Log

#### Re-test after the fix of B1 (`aefb637`, #487)

* **Fix:** `fn_get_export_stops` now keeps only the stops up to the delivery (`s.sequence_number <=` the `MAX(sequence_number)` of the `delivery` stop of the same sub-order). The test script adds two elevator stops after the delivery of sub-order 9901 and still expects the 4 stops. The readme says it in A2 and in the CSV contract (seconds dropped, R1).
* **TC-14:** the new `fn_get_export_stops.sql` was loaded (`Function created.`) and the five scripts run again: **10 `PASS`, 0 `FAIL`**, with `... delivery last, return stops left out; pending order left out`.
* **TC-04:** same test data, option 15, From `2026-12-13`, To `2026-12-14`, `y`. Sub-order 6 now ends at the delivery:
  ```
  O91001;6;4;shop;Continente;0;-8.65800260;41.18245390;2026-12-13 10:44
  O91001;6;5;delivery;Wizink;0;-8.65625820;41.18017040;2026-12-13 10:59
  O91001;7;1;shop;Continente;0;-8.65800260;41.18245390;2026-12-13 10:44
  ```
  11 stops in all (6: 5 stops; 7, 8, 9: 2 stops each), each sub-order ending with `delivery`. The other three files are the same as in the first run.
* **TC-13:** the new `export-route.csv` with `load_routes` of USAC06 in the class VM: `LOADED`, 4 routes (sub-order 6 with 8 steps: `Move S005 -> Zara`, `Shop Zara`, `Elevator elevator -3 to level 0`, `Shop Continente`, `Delivery Wizink`; sub-orders 7, 8 and 9 with 4 steps each).
* **TC-15:** the fix changes no Java code; the Java tests of the first run still apply.

#### First run (2026-12-12, `22b3dac`)

* **TC-01 (AC1, AC2):** Test data (ids): stations S003 (area 253, level 0) and S005 (area 8, level 1); robots R0013 (S003) and R0002 (S005), imported with option 7; new product 6 *Camisola* (1 kg) in Zara (level 1). Orders, all delivered near Wizink (area 254, level 0): **O91001** 2026-12-13 11:00 (3 × Pack de água + 1 × Camisola, 28 kg: 2 robots, shops on levels 1 and 0); **O91002** 2026-12-13 16:00 (1 × Cafeteira, R0013); **O91003** 2026-12-14 22:00 (1 × Cafeteira, R0013 again). All three processed with option 14 (`ASSIGNED`, sub-orders 6 to 9). Then **O91004** `PENDING` (2026-12-13 12:00) and **O91005** `CANCELLED` (2026-12-13 13:00) were added. Option 15, From `2026-12-13`, To `2026-12-14`: `3 processed order(s) between 2026-12-13 and 2026-12-14:` with `O91001  2026-12-13 11:00  C0102  2 robot(s)`, `O91002 ... 1 robot(s)`, `O91003 ... 1 robot(s)`; O91004 and O91005 not listed; `Write the files? (y/n)`. (The customer is shown by id, as D6 says.)
* **TC-02 (AC2):** `n` → `Nothing was written.`; the `exports/` folder was not even created.
* **TC-03 (AC4):** `y` → `Written: exports/export-orders-robot.csv`, `export-route.csv`, `export-robots.csv`, `export-stations.csv`. Header as in the contract; 4 rows (sub-orders 6, 7, 8, 9), for example `O91001;6;2026-12-13 10:19;2026-12-13 11:00;R0002;C0102;c0102@test.invalid`. UTF-8 without BOM, no `\r`. The customer name is `C0102` because the base data uses the id as the name (data, not a bug).
* **TC-04 (AC5):** **Fail (B1).** Stops numbered from 1, longitude before latitude with 8 decimals, the level change on the way out is two `elevator` rows (`elevator -3` on levels 1 and 0). But sub-order 6 ends with two more `elevator` rows **after** the delivery:
  ```
  O91001;6;5;delivery;Wizink;0;-8.65625820;41.18017040;2026-12-13 10:59
  O91001;6;6;elevator;elevator -3;0;-8.65645670;41.18004960;2026-12-13 11:11
  O91001;6;7;elevator;elevator -3;1;-8.65645670;41.18004960;2026-12-13 11:16
  ```
  These are the elevator stops of the way back to station S005 (level 1), saved by USLP17 in `STOP`. AC5 says the delivery is the last stop, and A2 says the way back is not in the file. Sub-orders 7, 8 and 9 (no level change on the way back) are correct. Also (R1): the delivery of sub-order 6 has `10:59` in this file and `11:00` in `export-orders-robot.csv`.
* **TC-05 (AC3, AC6):** `R0002;72.00;READY;S005;1;-8.65493500;41.18036230;25.00;80.00;0` and `R0013;78.00;READY;S003;0;-8.65563820;41.17991080;25.00;80.00;0`: R0013 appears **once**, although it has three sub-orders on two days; level and point of its station (A3).
* **TC-06 (AC3, AC7):** `S003;Praca Central;0;-8.65563820;41.17991080;10` and `S005;Cinema;1;-8.65493500;41.18036230;12`: only the stations of the two robots, each once.
* **TC-07:** O91003 is delivered on 2026-12-14 at 22:00 and is exported with the range ending on 2026-12-14 (TC-01 and TC-11).
* **TC-08:** From `2026-11-01`, To `2026-11-02` → `No processed orders in this range.`; `shasum` of the four files the same before and after.
* **TC-09 (D7):** From `2026-13-01` → `Invalid date: use YYYY-MM-DD.`; From `2026-12-06`, To `2026-12-05` → `The start date must not be after the end date.`; each time From is asked again. (The UI asks both dates before it checks them, so a wrong From is only reported after To; fine for D7.)
* **TC-10:** Enter on From → back to the back-office menu.
* **TC-11 (D4):** Range `2026-12-14` to `2026-12-14`, `y`: the four files have only O91003 (sub-order 9, robot R0013, station S003); no `.tmp` left in `exports/`. Remark R2 on how the files are replaced.
* **TC-12 (D8):** `-Dfeature.exportOrders=false`, option 15 → `This feature is not available yet.`
* **TC-13 (D1):** **Fail (B1).** In the class VM, a small C program called `load_routes` of USAC06 (`ARQCP/src/routes.c`) with the four sub-orders and the two robots, on the `export-route.csv` of TC-03: `REFUSED line 7: the delivery spot must be the last stop of the route`. The same file without the two lines after the delivery is loaded: 4 routes, for example sub-order 6 `Move S005 -> Zara`, `Shop Zara`, `Elevator elevator -3 to level 0`, `Shop Continente`, `Delivery Wizink`. So the format of the contract is right; only the extra stops break the import.
* **TC-14 (NFR10):** Database recreated with `02-schema.sql`, `03-base-data.sql` and `04-functions.sql` (0 errors; 45 functions valid). The five scripts: **10 `PASS`, 0 `FAIL`**.
* **TC-15 (NFR11):** `mvn -B clean verify` (DB variables unset): BUILD SUCCESS. `ExportRangeTest` 5, `CsvExportWriterTest` 9, `OrderExportServiceTest` 6, `JdbcOrderExportDaoTest` 6, `ExportOrdersUITest` 7, `BackOfficeExportOptionTest` 2 = **35, 0 failures**.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| B1 | `export-route.csv` writes the stops after the delivery. When the way back of a sub-order changes level, USLP17 saves the two `elevator` stops of the way back in `STOP`, and `fn_get_export_stops` exports every stop of the sub-order. The delivery is then not the last stop (AC5, A2) and the ARQCP import of USAC06 refuses the file (TC-13). The unit and PL/SQL tests did not find it because their data has no level change on the way back. Suggested fix: in `fn_get_export_stops`, export only the stops up to the delivery (`sequence_number <=` the one of the `delivery` stop of the same sub-order), and add a test with a way back that changes level. | High | High | Fixed | `aefb637` (#487) | 🟢 Passed (TC-04, TC-13, TC-14) |
| R1 | **Remark.** The delivery stop is saved by USLP17 at `10:59:59` and the export cuts the seconds, so the route says `10:59` while the orders file says `11:00` for the same delivery. Suggested: round to the minute in the export, or save the arrival at the delivery time exactly (USLP17 D10). | Low | Low | Documented: the CSV contract says that seconds are dropped | `aefb637` | — |
| R2 | **Remark.** D4 renames the four `.tmp` files one by one; if a rename failed in the middle, the folder would have a mix of old and new files. Very unlikely on a local disk; it could be noted as a limitation in the readme. | Low | Low | Documented: already in the *Known Limitations* of the readme (*Renaming (D4)*) | — | — |

**Known limitations (from the readme):**
* The way back to the station is not in `export-route.csv` (A2).
* The robots and stations are a snapshot of the moment of the export.
* Fixed folder and names: a new export replaces the previous one (A4).
* A station without a place (base data `S001` to `S006`) is written with the point `0.00000000`.

---

## 🤖 Unit Tests

* **Related App:** JavaApp (`app-two`, `shared-library`) and `database/`
* **Related Code:** `ExportRange`, `CsvExportWriter`, `OrderExportService`, `JdbcOrderExportDao`, `ExportOrdersUI`, `BackOfficeConsoleUI`, `fn_get_export_orders`, `fn_get_export_sub_orders`, `fn_get_export_stops`, `fn_get_export_robots`, `fn_get_export_stations`
* **Automated Tests:** `ExportRangeTest` (5), `CsvExportWriterTest` (9), `OrderExportServiceTest` (6, Mockito, temp folder), `JdbcOrderExportDaoTest` (6, Mockito), `ExportOrdersUITest` (7, fakes), `BackOfficeExportOptionTest` (2): 35 tests; five anonymous-block test scripts (10 blocks)
* **Execution:** `mvn -B clean verify` and the five test scripts
* **Author result:** all tests passing; 10 `PASS` in the anonymous blocks (2026-12-07)
* **QA result:** 35 of 35 passing (`mvn -B clean verify`, 2026-12-12); 10 `PASS` in the anonymous blocks, also after the fix of B1, whose test now has stops after the delivery.

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 15 of 15 (TC-04, TC-13 and TC-14 run again after the fix of B1)
* **Passed:** 15 (TC-11 with remark R2)
* **Failed:** 0 (TC-04 and TC-13 failed in the first run with B1; fixed in `aefb637`)
* **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Orders of a period | 🟢 Pass | TC-01, TC-07, TC-09, TC-10 | Dates validated; last day included. |
| AC2 - Confirmation | 🟢 Pass | TC-01, TC-02, TC-08 | `n` and no orders write nothing. |
| AC3 - Robots and stations | 🟢 Pass | TC-05, TC-06 | Each robot and station once, current data. |
| AC4 - Orders file | 🟢 Pass | TC-03 | Columns and format of the contract. |
| AC5 - Routes file | 🟢 Pass (re-test) | TC-04, TC-13 | B1 fixed in `aefb637`: the delivery is the last stop and the USAC06 import reads the file. R1 documented. |
| AC6 - Robots file | 🟢 Pass | TC-05 | |
| AC7 - Stations file | 🟢 Pass | TC-06 | |

### Code Review

* [x] Javadoc on classes and methods
* [x] DAO pattern and PL/SQL API only: no SQL in Java, no procedures, collections or records (NFR08, NFR09): `JdbcOrderExportDao` only calls the five functions through `PlsqlDao.callForList`
* [x] No `COMMIT` inside the functions (only in their header comments)
* [x] Files written as `.tmp` and renamed only when the four are complete (D4), see R2
* [x] No business rules in the UI: it only reads, prints and asks
* [x] Unit tests isolate the database (NFR11): Mockito and fakes
* [x] Feature flag works (TC-12)
* [x] No failing tests in `main` (TC-15)

### Final QA Recommendation

> **Pass with remarks.** The first run failed with bug B1 (AC5): when the way back of a sub-order changed level, `export-route.csv` had two stops after the delivery and the ARQCP import (USAC06) refused the file. After the fix in `aefb637` (#487) the re-test with the same data passes: the delivery is the last stop of every sub-order, the USAC06 import loads the four routes and the 10 PL/SQL tests pass. All seven acceptance criteria are met. R1 and R2 are small and documented in the readme.

* [x] **QA Sign-off Approved**
* **Signed By:** Gonçalo Leite
* **Date:** 2026-12-12