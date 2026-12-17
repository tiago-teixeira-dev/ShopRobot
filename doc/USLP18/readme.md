# [USLP18] Export the processed orders of a period to the robot and station control files

- **Priority:** P1
- **Story Points:** M (9 h: DEV 8 h + QA 1 h)
- **Sub-issues:** #345 to #352 (#352 is the QA, by Gonçalo Leite)
- **Module / Component:** Back-office / `app-two`, `shared-library`, `database/`
- **Status:** Done (QA #352 by Gonçalo Leite on 2026-12-12: Pass with remarks; see [qa-readme.md](./qa-readme.md))

---

## 👤 User Story Description

**As a** System Operator,
**I want to** export the processed orders of a period, with their routes, robots and stations, to files,
**So that** the applications that control the stations and the robots can import them.

The System Operator gives a range of delivery dates. The system shows the processed orders in that range and asks for confirmation before it writes the files. Four files are written, with the columns asked by the statement and the format agreed with the ARQCP stories (USAC03 to USAC06): the sub-orders of each order with their robot and customer, the stops of each route (shops, elevators, and the delivery spot as the last stop), and the current data of the robots and the stations of those orders.

**Source:** Project statement, Sprint 3, USLP18. Persona: "Logistics Operator" in the statement = System Operator.

---

## 🚦 Definition of Ready (DoR)

- [x] **Clear User Story:** *As a / I want to / So that* format, persona System Operator.
- [x] **Acceptance Criteria Defined:** AC1 to AC7, copied from the issue.
- [x] **Dependencies Identified:** USLP17 (sub-orders, stops and reservations), USLP14 (stations with level and point), USLP15 (robots in their stations).
- [x] **Inputs/Outputs Mapped:** see the sections below and the *CSV contract*.
- [x] **Estimation Complete:** Size M, sub-issues #345 to #352 (9 h).
- [x] **CSV contract reviewed by the ARQCP developers (USAC03 to USAC06)** with the sample files (planning decision).
- [x] **Back-office option number agreed:** `15` (D8).

---

## 💬 Customer Specifications & Clarifications

- Only **processed** orders are exported (status `ASSIGNED`, USLP17 D1), chosen by a range of **delivery** dates.
- The files are written only after the System Operator confirms the list.
- The robots and stations exported are only the ones of the exported orders, with their **current** data.
- In AC5 the stop order is a number 1, 2, … (the issue shows links because GitHub turned `#1`, `#2` into issue links).

### Assumptions (to be confirmed)

| ID | Assumption | Reason |
| :--- | :--- | :--- |
| A1 | The range is two dates, both included: from `from 00:00` to `to 23:59:59`. | "A range of delivery dates." |
| A2 | The route of a sub-order ends at the delivery spot; the way back to the station is not in `export-route.csv`. The return stops saved by USLP17 after the delivery (elevator, on a level change) are left out of the file. The robot control application knows the station from `export-robots.csv`. | AC5: "with the delivery as the last stop". |
| A3 | A robot is always exported with the station it belongs to (USLP15), also when it is `BUSY` on a trip: it is the station it leaves from and returns to, and its level and point are the ones of that station. USLP17 only uses robots with a station, so every exported robot has one, as USAC04 requires. | USAC04: "Each robot has to be assigned to one existing station." |
| A4 | The files are written by default in the folder `exports/` of the working folder (`JavaApp/exports/` when the back-office is run from `JavaApp`), created if missing, and replace the files of a previous export in that folder. After the answer `y` the user can type another folder; Enter keeps the default. | The ARQCP applications import a fixed set of files. Client, forum 09/12 ("USLP18 - CSV files' path"): "use a default location but allow the user to change that location". |

---

## ✅ Acceptance Criteria

- [x] **AC1 - Orders of a period:** Given I am a System Operator, When I export orders, Then I choose the processed orders by giving a range of delivery dates.
- [x] **AC2 - Confirmation:** Given I am a System Operator and I gave a range, When the orders of that range are found, Then I see them and I must confirm before the files are written.
- [x] **AC3 - Robots and stations:** Given I am a System Operator and I confirmed the export, When the files are written, Then the current data of the robots and stations of those orders is exported too.
- [x] **AC4 - Orders file:** Given I am a System Operator and I confirmed the export, When the files are written, Then `export-orders-robot.csv` has the order ID, sub-order ID, start time, delivery time, robot ID, customer name and customer email.
- [x] **AC5 - Routes file:** Given I am a System Operator and I confirmed the export, When the files are written, Then `export-route.csv` has the order ID, sub-order ID, stop order (1, 2, …), location type ("shop", "elevator" or "delivery"), location name, level, location coordinates and expected time, with the delivery as the last stop.
- [x] **AC6 - Robots file:** Given I am a System Operator and I confirmed the export, When the files are written, Then `export-robots.csv` has the robot ID, battery percentage, status, station ID, current level, current location coordinates, maximum weight (kg), maximum volume (l) and whether it has cooling.
- [x] **AC7 - Stations file:** Given I am a System Operator and I confirmed the export, When the files are written, Then `export-stations.csv` has the station ID, name, level, location coordinates and maximum capacity.

The boxes mark the acceptance criteria implemented by the developer; the verification is in [qa-readme.md](./qa-readme.md).

---

## 📄 CSV contract (v1.0, to review with USAC03 to USAC06)

Common rules for the four files:

| Rule | Value |
| :--- | :--- |
| Encoding | UTF-8 without BOM, lines end with `\n` |
| First line | header with the column names below |
| Separator | `;` (names of shops may have commas) |
| Decimals | `.`; coordinates with 8 decimals, battery and capacities with 2 |
| Coordinates | two columns, **longitude first**, then latitude (same order as GeoJSON and USLP13) |
| Date and time | `YYYY-MM-DD HH:MM` (24 h, local time); seconds are dropped, not rounded |
| Booleans | `0` / `1` |
| Empty value | nothing between the separators (`;;`) |
| Text | `;` and line breaks removed from names (replaced by a space) |
| Order of the rows | by order id, sub-order id, stop order / by robot id / by station id |

### `export-orders-robot.csv` (AC4): one row per sub-order

```
order_id;sub_order_id;start_time;delivery_time;robot_id;customer_name;customer_email
O0012;31;2026-12-05 13:41;2026-12-05 15:00;R0002;Ana Silva;ana.silva@mail.com
O0012;32;2026-12-05 14:05;2026-12-05 15:00;R0005;Ana Silva;ana.silva@mail.com
```

### `export-route.csv` (AC5): one row per stop, the delivery last

```
order_id;sub_order_id;stop_order;location_type;location_name;level;longitude;latitude;expected_time
O0012;31;1;shop;Continente;0;-8.65512340;41.18101230;2026-12-05 13:52
O0012;31;2;elevator;elevator -2;0;-8.65470000;41.18120000;2026-12-05 14:09
O0012;31;3;elevator;elevator -2;1;-8.65470000;41.18120000;2026-12-05 14:14
O0012;31;4;shop;Pingo Doce;1;-8.65390000;41.18150000;2026-12-05 14:22
O0012;31;5;delivery;FNAC;0;-8.65484340;41.18130500;2026-12-05 15:00
```

A level change is **two** `elevator` rows: the level where the robot enters and the level where it leaves (USLP17 D8). The level is written without useless zeros (`0`, `0.5`, `-1`).

### `export-robots.csv` (AC6): one row per robot of the exported sub-orders

```
robot_id;battery;status;station_id;level;longitude;latitude;max_weight_kg;max_volume_l;cooling
R0002;87.00;READY;S001;0;-8.65600000;41.18000000;25.00;80.00;0
R0003;54.50;BUSY;S001;0;-8.65600000;41.18000000;20.00;60.00;0
R0005;64.50;READY;S002;1;-8.65300000;41.18200000;25.00;80.00;1
```

### `export-stations.csv` (AC7): one row per station of the exported robots

```
station_id;name;level;longitude;latitude;max_capacity
S001;Station North;0;-8.65600000;41.18000000;10
S002;Station South;1;-8.65300000;41.18200000;8
```

Sample files with these rows are in `doc/USLP18/samples/`, so that both sides test against the same files (planning risk: format changing late).

---

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | The four files follow the *CSV contract* above; any change is a new version of the contract, agreed with the ARQCP developers and written here first. | Planning decision: written by the USLP18 developer, reviewed by the ARQCP developers, tested with sample files. |
| **D2** | The data is read **in SQL** by five functions (list, sub-orders, stops, robots, stations), all with the same range. The Java side only formats and writes. | NFR09; the rules of what is exported are in one place. |
| **D3** | The robots exported are the **distinct** robots of the exported sub-orders; the stations are the **distinct** stations of those robots (AC3). | A robot in two orders appears once. |
| **D4** | Writing is **all or nothing**: the four files are first written as `*.tmp` and renamed only when the four are complete. | The ARQCP side never reads a mix of an old and a new export. |
| **D5** | `CsvExportWriter` has one method per file and receives a `Writer`, so tests write to a `StringWriter`. | Tests without files; the format is checked line by line. |
| **D6** | Before writing, the System Operator sees the orders found (id, delivery time, customer, number of robots) and answers `y/n` (AC2). `n` or no orders: no file is written. | AC2. |
| **D7** | The range is validated in Java: two dates `YYYY-MM-DD`, `from ≤ to`. | Clear messages; the functions check again (`-20002`, `-20004`). |
| **D8** | Back-office option **15 - Export processed orders** (after USLP17's 14). Feature flag `feature.exportOrders`, read when the option is chosen. | Lesson of Sprint 2: agree the numbers early; trunk-based development. |
| **D9** | Business-rule errors are `IllegalArgumentException`; database errors are `DaoException`; file errors are shown as "Could not write the files: …". | Same as USLP10 D11. |

---

## 🗄️ PL/SQL API (NFR08)

No `COMMIT` (the functions only read); no procedures, collections or records (NFR09). One file per function in `database/functions/`, added to `database/04-functions.sql`; each one tested with an anonymous block in `database/tests/`, ending with `ROLLBACK` (NFR10). Only constructs taught in BDDAD.

All the functions receive `p_from` and `p_to` (`DATE`), give `-20002` when a date is missing and `-20004` when `p_from` is after `p_to`, and use the same condition:

```sql
WHERE o.order_status = 'ASSIGNED'
  AND o.delivery_time >= p_from
  AND o.delivery_time <  p_to + 1     -- the whole day of p_to (A1)
```

| Function | Returns (`SYS_REFCURSOR`) | Notes |
| :--- | :--- | :--- |
| `fn_get_export_orders` | `order_id`, `delivery_time`, `customer_name`, `robots`; by delivery time | `robots` = `COUNT` of the sub-orders (`LEFT JOIN` + `GROUP BY`) |
| `fn_get_export_sub_orders` | `order_id`, `sub_order_id`, `start_time`, `delivery_time`, `robot_id`, `customer_name`, `customer_email`; by order and sub-order | only sub-orders with a robot |
| `fn_get_export_stops` | `order_id`, `sub_order_id`, `stop_order`, `location_type`, `location_name`, `level_number`, `longitude`, `latitude`, `expected_time`; by order, sub-order and stop | an elevator stop has the name of the elevator (`NVL(e.name, a.name)`); only the stops up to the delivery, which is the last row (A2) |
| `fn_get_export_robots` | `robot_id`, `battery_level`, `robot_state`, `station_id`, `level_number`, `longitude`, `latitude`, `max_weight`, `max_volume`, `refrigerated`; by robot | each robot once (`IN` with a subquery, D3); always with its station (`JOIN`, A3); level and point of the place of that station |
| `fn_get_export_stations` | `station_id`, `name`, `level_number`, `longitude`, `latitude`, `max_capacity`; by station | the stations of the exported robots, each once (D3); a station without a place has its own level and no point |

---

## 🛠️ Implementation

| Class / file | Module | Responsibility |
| :--- | :--- | :--- |
| `ExportRange` (record) | `shared-library`, `com.example.export` | From and to dates; validates `from ≤ to` (D7). |
| `ExportOrder`, `ExportSubOrder`, `ExportStop`, `ExportRobot`, `ExportStation` (records) | `shared-library`, `com.example.export` | One row of each query. |
| `OrderExportDao` / `JdbcOrderExportDao` | `shared-library`, `com.example.dao` | The five functions (D2). |
| `CsvExportWriter` | `shared-library`, `com.example.export` | Header and rows of each file following the contract (D1, D5). |
| `OrderExportService` | `shared-library`, `com.example.export` | `find(range)` (AC1, AC2) and `export(range, folder)`: reads, writes the `.tmp` files and renames them (AC3 to AC7, D4). |
| `ExportOrdersUI` | `app-two`, `com.example.apptwo.ui` | Asks the range, shows the orders, asks `y/n`, prints the files written (AC1, AC2). |
| `BackOfficeConsoleUI` | `app-two`, `com.example.apptwo.ui` | Option 15 behind `feature.exportOrders` (D8). |

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USLP17:** `SUB_ORDER.start_time`, `STOP.stop_type`, `STOP.estimated_arrival`, status `ASSIGNED`.
- **USLP14 / USLP15:** stations with level and point; robots in their stations.
- **NFR08:** `PlsqlDao`.

### Downstream Dependencies (Impacted by this story)
- **USAC03 to USAC06:** import the four files (station and robot control applications).

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| From | date | Yes | Console | `2026-12-05`; Enter goes back |
| To | date | Yes | Console | `2026-12-06`; not before From |
| Confirmation | `y` / `n` | Yes | Console | AC2 |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| Four CSV files | text | `exports/` | see the *CSV contract* |
| Messages | String | Console | "3 processed order(s) between 2026-12-05 and 2026-12-06:", "Write the files? (y/n)", "Folder (Enter for exports): ", "Written: exports/export-orders-robot.csv" (one line per file), "No processed orders in this range.", "Invalid date: use YYYY-MM-DD.", "The start date must not be after the end date." |

---

## ⚠️ Edge Cases

- **No processed order in the range:** "No processed orders in this range."; no file written.
- **From after To, or invalid date:** clear message; asked again.
- **Answer `n`:** no file written.
- **Name with `;` or a line break:** cleaned (contract).
- **Robot used in two exported orders:** one row in `export-robots.csv` (D3).
- **Folder not writable / disk full:** "Could not write the files: ..."; the old files stay (D4).
- **Order cancelled or still pending in the range:** not exported.

---

## 🚧 Known Limitations

- **No return leg in the route (A2):** the way back to the station is not exported.
- **Snapshot:** the robots and stations are exported as they are now; later changes need a new export.
- **Fixed names (A4):** the folder can be changed for each export, but the four names are fixed, so a new export in the same folder replaces the previous one.
- **Station without a place:** a station of the base data (`S001` to `S006`) has no point; in `export-stations.csv` its longitude and latitude are written as `0.00000000`. Only stations registered with USLP14 have a point, and USLP17 only uses those.
- **Seconds dropped (R1):** USLP17 saves a delivery at `10:59:59` and the export drops the seconds, so `export-route.csv` can show `10:59` while `export-orders.csv` shows `11:00` for the same delivery. The files follow the CSV contract (seconds dropped, not rounded).
- **Renaming (D4):** the four files are complete before they are renamed; if the disk fails in the middle of the four renames, some files of the old export could stay.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC1, AC2) | Option 15, range with 2 processed orders | The 2 orders are listed and `y/n` is asked |
| **TC-02** (AC2) | Answer `n` | No file written |
| **TC-03** (AC4) | Answer `y` | `export-orders-robot.csv`: header + one row per sub-order |
| **TC-04** (AC5) | Open `export-route.csv` | Stops numbered 1, 2, …; delivery last in each sub-order |
| **TC-05** (AC3, AC6) | Open `export-robots.csv` | Only the robots of the exported sub-orders, once each |
| **TC-06** (AC3, AC7) | Open `export-stations.csv` | Only the stations of those robots |
| **TC-07** | Range with no processed order | "No processed orders in this range." |
| **TC-08** | From `2026-12-06`, To `2026-12-05` | "The start date must not be after the end date." |
| **TC-09** (D1) | ARQCP import of the sample files (QA #352) | Read with no errors by USAC03 to USAC06 |

### Automated tests

| Test class | Tests |
| :--- | :--- |
| `ExportRangeTest` (5) | `AC1_validRange`, `sameDayIsValid`, `spacesAreIgnored`, `fromAfterToIsRefused`, `invalidDateIsRefused` |
| `CsvExportWriterTest` (9) | `AC4_ordersHeaderAndRows`, `AC5_routeWithElevatorsAndDeliveryLast`, `AC6_robotsColumns`, `AC6_robotWithoutStationHasEmptyValues`, `AC7_stationsColumns`, `emptyListWritesOnlyTheHeader`, `levelWithoutUselessZeros`, `textIsCleaned`, `dotInAnyLocale` |
| `OrderExportServiceTest` (6, Mockito, temp folder) | `AC2_findReturnsTheOrdersAndWritesNothing`, `AC3_exportWritesTheFourFiles`, `missingFolderIsCreated`, `noOrdersWritesNothing`, `newExportReplacesTheOldFiles`, `D4_failureKeepsTheOldFiles` |
| `JdbcOrderExportDaoTest` (6, Mockito) | `findOrdersPassesTheRange`, `findSubOrdersMapsTheColumns`, `findStopsMapsTheColumns`, `findRobotsKeepsTheEmptyStation`, `findStationsMapsTheColumns`, `databaseErrorThrowsDaoException` |
| `ExportOrdersUITest` (8, fakes) | `AC2_ordersShownAndConfirmationAsked`, `AC3_answerYesWritesTheFourFiles`, `AC3_folderTypedIsUsed`, `noOrdersInTheRange`, `invalidDateAsksAgain`, `fromAfterToAsksAgain`, `enterGoesBack`, `databaseErrorIsShown` |
| `BackOfficeExportOptionTest` (2) | `menuShowsOption15`, `option15IsHiddenWhenFlagIsOff` |
| `database/tests/` (anonymous blocks) | `test-fn_get_export_orders`, `test-fn_get_export_sub_orders`, `test-fn_get_export_stops`, `test-fn_get_export_robots`, `test-fn_get_export_stations`: one block with the rows of a range (`ASSIGNED` orders only, the whole last day, a pending order and a later order left out, robots and stations once each) and one block with the errors `-20002` and `-20004` |

### How to run

From the `JavaApp` folder:

```
mvn -B clean verify
mvn -q -pl shared-library install -DskipTests
mvn -q -pl app-two exec:java
```

Then option 14 (USLP17) to process an order, and option 15. The files are in `JavaApp/exports/`.

PL/SQL, connected as SHOPROBOT, from the repository folder: `@database/02-schema.sql`, `@database/03-base-data.sql`, `@database/04-functions.sql`, then each `@database/tests/test-fn_get_export_....sql`.

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USLP18 Export processed orders](./qa-readme.md)

---

## 🧩 Related Modules & Classes

- **Export (`shared-library`, `com.example.export`):** `ExportRange`, `ExportOrder`, `ExportSubOrder`, `ExportStop`, `ExportRobot`, `ExportStation`, `CsvExportWriter`, `OrderExportService`
- **DAO (`shared-library`):** `OrderExportDao` / `JdbcOrderExportDao`
- **UI (`app-two`):** `ExportOrdersUI` (new), `BackOfficeConsoleUI` (option 15)
- **Database:** `fn_get_export_orders`, `fn_get_export_sub_orders`, `fn_get_export_stops`, `fn_get_export_robots`, `fn_get_export_stations`

### Flow of option 15

```
Back-office option 15
└─ ExportOrdersUI.run()
   ├─ reads From and To → ExportRange              ← AC1
   ├─ service.find(range) → fn_get_export_orders    ← AC2 (list, nothing written)
   ├─ y/n                                           ← AC2
   └─ y → folder? (Enter = exports/) → service.export(range, folder)
      ├─ dao: fn_get_export_sub_orders, _stops,
      │       _robots, _stations                    ← AC3 (all read before writing)
      ├─ CsvExportWriter → 4 × .tmp                 ← AC4 to AC7
      └─ rename the 4 files                         ← D4
```

---

## 🔄 Sequence Diagram

![Sequence diagram of USLP18](./sequence-diagram.svg)

Source: [sequence-diagram.puml](./sequence-diagram.puml)

---

## 🤖 Generative AI Use

- **Tool:** Claude, used as support for the documentation and the design.

---

## 🏁 Definition of Done (DoD)

- [x] Acceptance Criteria verified by someone other than the author (`doc/USLP18/qa-readme.md`, #352)
- [x] Javadoc and unit tests (TDD) written and passing (`mvn clean verify`)
- [x] Unfinished code behind a feature flag, no failing tests in `main` (D8)
- [x] `doc/USLP18/readme.md` and `qa-readme.md` complete, with diagrams (.puml + SVG)
- [x] Assigned Work table in `doc/readme.md` updated (DEV and QA)
- [x] Available from the back-office menu (option 15)
- [x] Runs on the local Oracle XE with no errors; every PL/SQL function tested with an anonymous block (NFR10)
- [x] Java access through DAO and PL/SQL API only: no stored procedures, no Oracle collections or records (NFR08, NFR09)
- [x] Java unit tests isolate the database with Mockito (NFR11)
- [x] Data model and data dictionary updated (NFR07): no new table (uses the columns of USLP17)
- [x] Images and figures in SVG (NFR05)
- [x] Estimate (h) and Spent (h) filled in the story and its sub-issues