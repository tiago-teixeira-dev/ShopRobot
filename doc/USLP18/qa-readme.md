# 🧪 QA & Test Documentation: [USLP18] Export the processed orders for the robot and station applications

* **User Story Reference:** [USLP18: Export the processed orders of a period](./readme.md) (sub-issues #345 to #351; QA #352)
* **Author (DEV):** Tiago Teixeira
* **QA Lead / Owner:** Gonçalo Leite
* **Target Environment:** _(OS)_, JDK 21, local Oracle XE 21c in Docker (NFR06), `SHOPROBOT` schema with `02-schema.sql`, `03-base-data.sql` and `04-functions.sql`
* **Build / Release Version:** Sprint 3, `main` at commit _(hash)_
* **QA Status:** ⏳ **To run.**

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
| **TC-01** (AC1, AC2) | Orders of a range | Functional | Test data | 1. Option 15 2. From = first day, To = next day | The processed orders of the two days (id, delivery time, customer, robots); pending and cancelled orders not listed; "Write the files? (y/n)" | ⏳ | | |
| **TC-02** (AC2) | Answer `n` | Functional | TC-01 | 1. `n` | "Nothing was written."; no file changed in `exports/` | ⏳ | | |
| **TC-03** (AC4) | Orders file | Functional | TC-01 | 1. `y` 2. Open `export-orders-robot.csv` | "Written: ..." for the 4 files; header of the contract; one row per sub-order with order, sub-order, start, delivery, robot, customer name and email; times `YYYY-MM-DD HH:MM` | ⏳ | | |
| **TC-04** (AC5) | Routes file | Functional | TC-03 | 1. Open `export-route.csv` | Stops numbered 1, 2, … per sub-order; types `shop`, `elevator`, `delivery`; a level change is two `elevator` rows; `delivery` is the last stop of each sub-order; longitude before latitude, 8 decimals | ⏳ | | |
| **TC-05** (AC3, AC6) | Robots file | Functional | TC-03 | 1. Open `export-robots.csv` | Only the robots of the exported sub-orders, each once (also the one used on two days); battery with 2 decimals, status, station, level, point, max weight, max volume, cooling `0`/`1` | ⏳ | | |
| **TC-06** (AC3, AC7) | Stations file | Functional | TC-03 | 1. Open `export-stations.csv` | Only the stations of those robots, each once, with name, level, point and capacity | ⏳ | | |
| **TC-07** | Whole last day | Functional | Order delivered late on the last day (for example 22:00) | 1. Range ending on that day | The order is exported (A1) | ⏳ | | |
| **TC-08** | No orders in the range | Functional | — | 1. A range with no processed order | "No processed orders in this range."; no file changed | ⏳ | | |
| **TC-09** (D7) | Invalid dates | Functional | — | 1. From `2026-13-01` 2. From `2026-12-06`, To `2026-12-05` | "Invalid date: use YYYY-MM-DD." and "The start date must not be after the end date."; the dates are asked again | ⏳ | | |
| **TC-10** | Enter goes back | Functional | — | 1. Enter on From | Back to the menu | ⏳ | | |
| **TC-11** (D4) | A new export replaces the old one | Functional | TC-03 | 1. Export a smaller range with `y` | The 4 files have only the rows of the new range; no `.tmp` left in `exports/` | ⏳ | | |
| **TC-12** (D8) | Feature flag off | Functional | — | 1. Run with `-Dfeature.exportOrders=false` 2. Option 15 | "This feature is not available yet." | ⏳ | | |
| **TC-13** (D1) | ARQCP import | Integration | TC-03; USAC03 to USAC06 done | 1. Import the 4 files with the ARQCP application | Read with no format errors (or: compare with `doc/USLP18/samples/`) | ⏳ | | |
| **TC-14** (NFR10) | Anonymous-block tests | PL/SQL | Scripts run | 1. Run the five test scripts | 10 `PASS`, no `FAIL` | ⏳ | | |
| **TC-15** (NFR11) | Unit tests | Automated | — | 1. `mvn -B clean verify` | BUILD SUCCESS, 0 failures | ⏳ | | |

### Execution Log

* **TC-01 (AC1, AC2):**
* **TC-02 (AC2):**
* **TC-03 (AC4):**
* **TC-04 (AC5):**
* **TC-05 (AC3, AC6):**
* **TC-06 (AC3, AC7):**
* **TC-07:**
* **TC-08:**
* **TC-09 (D7):**
* **TC-10:**
* **TC-11 (D4):**
* **TC-12 (D8):**
* **TC-13 (D1):**
* **TC-14 (NFR10):**
* **TC-15 (NFR11):**

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| | | | | | | |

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
* **QA result:** _(to fill)_

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:**
* **Passed:**
* **Failed:**
* **Blocked:**

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Orders of a period | ⏳ | TC-01, TC-07, TC-09, TC-10 | |
| AC2 - Confirmation | ⏳ | TC-01, TC-02, TC-08 | |
| AC3 - Robots and stations | ⏳ | TC-05, TC-06 | |
| AC4 - Orders file | ⏳ | TC-03 | |
| AC5 - Routes file | ⏳ | TC-04 | |
| AC6 - Robots file | ⏳ | TC-05 | |
| AC7 - Stations file | ⏳ | TC-06 | |

### Code Review

* [ ] Javadoc on classes and methods
* [ ] DAO pattern and PL/SQL API only: no SQL in Java, no procedures, collections or records (NFR08, NFR09)
* [ ] No `COMMIT` inside the functions
* [ ] Files written as `.tmp` and renamed only when the four are complete (D4)
* [ ] No business rules in the UI: it only reads, prints and asks
* [ ] Unit tests isolate the database (NFR11)
* [ ] Feature flag works (TC-12)
* [ ] No failing tests in `main` (TC-15)

### Final QA Recommendation

> _(to fill: Pass / Pass with remarks / Fail, and why)_

* [ ] **QA Sign-off Approved**
* **Signed By:** Gonçalo Leite
* **Date:**