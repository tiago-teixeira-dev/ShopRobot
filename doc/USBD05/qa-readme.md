# QA & Test Documentation: USBD05 — Create the database and insert example data

- **User Story Reference:** [USBD05](./readme.md)
- **Author (DEV):** Carlos Pires
- **QA Lead / Owner:** Tiago Teixeira
- **Target Environment:** Oracle FreeSQL (https://freesql.com/), empty schema.
- **Build / Release Version:** Sprint 1, commit `(hash)`
- **QA Status:** 🟢 Passed

---

## QA Strategy & Scope

### In-Scope
- **AC3:** `create.sql` creates the database on Oracle FreeSQL.
- **AC1:** `insert.sql` inserts example data into every table.
- **AC2:** `queries.sql` demonstrates the requirements and returns no violations for R1–R8.

### Out-of-Scope
- The relational model design (USBD04).
- PL/SQL functions and the application.

## Test Environment & Setup

- **Files** (folder `doc/USBD05/`): `create.sql`, `insert.sql`, `queries.sql`, and this report.
- **Order:** `create.sql`, `insert.sql`, then `queries.sql`, using **Run Script** in Oracle FreeSQL and reading the **Script Output**.
- **Execution:** run by the reviewer on 2026-10-20, on an empty Oracle schema.

## Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs / Findings |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** | Files in the repository | Static | Latest `main` | 1. Inspect `doc/USBD05/` | `create.sql`, `insert.sql`, `queries.sql`, and `readme.md` exist | 🟢 PASS | 2026-10-20 | None |
| **TC-02** | Create the database (AC3) | Functional | Own Oracle FreeSQL account; empty schema | 1. Run `create.sql` 2. Inspect the script output and table/FK counts | Script completes; 23 tables and 29 foreign keys exist. On a first run, missing-table `ORA-00942` messages from `DROP TABLE` are expected | 🟢 PASS | 2026-10-20 | None |
| **TC-03** | Run `create.sql` twice | Functional | TC-02 completed | 1. Run `create.sql` a second time 2. Inspect the script output and counts | Second run completes and leaves 23 tables and 29 foreign keys | 🟢 PASS | 2026-10-20 | None |
| **TC-04** | Insert data into all tables (AC1) | Functional | TC-02 completed | 1. Run `insert.sql` 2. Confirm no substitution-variable prompt appears (the `H&M` value is escaped with `CHR(38)`) 3. Inspect Oracle output | No Oracle errors or variable prompts | 🟢 PASS | 2026-10-23 | OBS-01 — fixed |
| **TC-05** | No table is empty (AC1) | Functional | TC-04 completed | 1. Run the row-count query at the start of `queries.sql` | 23 result rows; every table count is at least 1 | 🟢 PASS | 2026-10-23 | OBS-01 — fixed |
| **TC-06** | Shops and levels (AC2) | Functional | TC-04 completed | 1. Run Q1–Q3 | NorteShopping has levels -2, 0, and 1 with 0, 3, and 0 shops; Q2/Q3 list Worten, Continente and FNAC and the ground-floor area types | 🟢 PASS | 2026-10-23 | OBS-02 — fixed |
| **TC-07** | Areas, vertices, and elevator (AC2) | Functional | TC-04 completed | 1. Run Q4–Q5 | Every area has 4 vertices (real GeoJSON coordinates); the NorteShopping Lift serves levels -2, 0, and 1 | 🟢 PASS | 2026-10-23 | OBS-02 — fixed |
| **TC-08** | Order with its sub-order (AC2) | Functional | TC-04 completed | 1. Run Q6–Q7 | Order O00108 has one non-refrigerated sub-order with robot R0016, its item (Cafeteira, Worten) and its stop. No valid CSV order has refrigerated items, so no order is split by cooling | 🟢 PASS | 2026-10-23 | OBS-02 — fixed |
| **TC-09** | Order status and queue (AC2) | Functional | TC-04 completed | 1. Run Q8–Q9 | One order for each of the five statuses; undelivered orders listed by delivery time | 🟢 PASS | 2026-10-23 | OBS-02 — fixed |
| **TC-10** | Robots and stations (AC2) | Functional | TC-04 completed | 1. Run Q10–Q12 | The 30 robots span four states; station capacity/occupancy/free places match `stations.csv` and `robots.csv` (BUSY robots are not counted as parked, as in USEI04); 2 ENTRY and 2 EXIT movements, two without actual time | 🟢 PASS | 2026-10-23 | OBS-02 — fixed |
| **TC-11** | Unavailable product and customer without a cart (AC2) | Functional | TC-04 completed | 1. Run Q13–Q14 | Q13 returns Mala de viagem; Q14 returns C0096 | 🟢 PASS | 2026-10-23 | OBS-02 — fixed |
| **TC-12** | Business-rule checks (AC2) | Functional | TC-04 completed | 1. Run R1–R8 | No rows in any of them | 🟢 PASS | 2026-10-23 | OBS-02 — fixed |
| **TC-13** | Shops not assigned to an area (AC2) | Functional | TC-04 completed | 1. Run Q15 | Q15 returns no rows: the three shops (Worten, Continente, FNAC) all have an area | 🟢 PASS | 2026-10-23 | OBS-02 — fixed |

## Execution Log

**Source review (2026-10-23).** `insert.sql` was rebuilt with valid data only (OBS-03). It uses the six stations and 30 robots from `JavaApp/data/stations.csv` and `robots.csv`, and the 5 orders of `orders.csv` whose lines are all valid (shop exists in NorteShopping, shop sells the item, consistent cooling flag, weight and volume): `O00039`, `O00069`, `O00080`, `O00108`, `O00124`. The shopping location, levels, areas and vertices come from `export-norteshopping.geojson`. Fields that no source file provides (contact details, prices, order statuses, creation times, availability, merchants, carts, route events) are test values. `queries.sql` Q6–Q7 now use `O00108`.

**Oracle FreeSQL execution (2026-10-20, previous data).** The reviewer ran `create.sql`, `insert.sql` and `queries.sql` in order on an empty schema:
- `create.sql`: 23 tables and 29 foreign keys; only `ORA-00942` from the `DROP TABLE` lines on the first run. Second run without errors.
- `insert.sql`: no errors and no substitution-variable prompt.
- `queries.sql`: 23 rows in the count query, all at least 1; Q1–Q15 as expected; R1–R8 with no rows.

**Oracle FreeSQL execution (2026-10-23, new data).** `create.sql`, `insert.sql` and `queries.sql` run in order on an empty schema: 23 tables and 29 foreign keys; `insert.sql` without errors; every table with rows; Q1–Q15 as expected; R1–R8 with no rows.

![Tables created](FreeSQL/NumOfTables.png)
![Foreign keys](FreeSQL/NumOfFKs.png)
![Insert output](FreeSQL/InsertData.png)
![Row counts 1-10](FreeSQL/Counter.png)
![Row counts 11-20](FreeSQL/Counter2.png)
![Q1](FreeSQL/Querie1.png)
![Q2](FreeSQL/Querie2.png)

## Defect & Finding Tracking

| Finding ID | Summary / Description | Severity | Priority | Status | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :---: |
| **OBS-01** | Previous version of `insert.sql` had no data for 12 tables. The seed was rebuilt to cover all 23 tables. | High | High | Fixed | 🟢 PASS |
| **OBS-02** | Previous data did not show the documented scenarios. The new data uses the CSV robots and stations and selected order rows, plus test values for fields the CSVs do not have. | High | High | Fixed | 🟢 PASS |
| **OBS-03** | Teacher feedback: the seed still had data that is not real (invented locations and shop, and CSV orders with shops that do not exist in the shopping or items those shops do not sell). The seed now uses only valid CSV orders and GeoJSON data. | High | High | Fixed | 🟢 PASS |

## Unit Tests

Not applicable (no Java code in this user story).

## Summary & QA Sign-Off

### Execution Results

- **Total tests listed:** 13
- **Passed:** 13
- **Failed:** 0
- **Not run:** 0

### Final QA Recommendation

> 🟢 **Approved on 2026-10-20 (previous data):** the database is created on Oracle FreeSQL from the relational model (AC3), every table has data (AC1), and the queries show the requirements with no business-rule violations (AC2).

- [x] **QA Sign-off Approved** — Tiago Teixeira (QA Lead)
- **Signed By:**
- **Date:**