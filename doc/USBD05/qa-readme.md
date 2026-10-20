# QA & Test Documentation: USBD05 — Create the database and insert example data

- **User Story Reference:** [USBD05](./readme.md)
- **Author (DEV):** (name of the author)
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
| **TC-04** | Insert data into all tables (AC1) | Functional | TC-02 completed | 1. Run `insert.sql` 2. Confirm no substitution-variable prompt appears (the `H&M` value is escaped with `CHR(38)`) 3. Inspect Oracle output | No Oracle errors or variable prompts | 🟢 PASS | 2026-10-20 | OBS-01 — fixed |
| **TC-05** | No table is empty (AC1) | Functional | TC-04 completed | 1. Run the row-count query at the start of `queries.sql` | 23 result rows; every table count is at least 1 | 🟢 PASS | 2026-10-20 | OBS-01 — fixed |
| **TC-06** | Shops and levels (AC2) | Functional | TC-04 completed | 1. Run Q1–Q3 | Porto Central Mall has levels -1, 0, and 1 with 0, 3, and 1 shops; Q2/Q3 list the shops and ground-floor area types | 🟢 PASS | 2026-10-20 | OBS-02 — fixed |
| **TC-07** | Areas, vertices, and elevator (AC2) | Functional | TC-04 completed | 1. Run Q4–Q5 | Every area has 4 vertices; the Porto elevator serves levels -1, 0, and 1 | 🟢 PASS | 2026-10-20 | OBS-02 — fixed |
| **TC-08** | Order divided into sub-orders (AC2) | Functional | TC-04 completed | 1. Run Q6–Q7 | Order O00001 has refrigerated and non-refrigerated sub-orders, each with its robot, items, and stop | 🟢 PASS | 2026-10-20 | OBS-02 — fixed |
| **TC-09** | Order status and queue (AC2) | Functional | TC-04 completed | 1. Run Q8–Q9 | One order for each of the five statuses; undelivered orders listed by delivery time | 🟢 PASS | 2026-10-20 | OBS-02 — fixed |
| **TC-10** | Robots and stations (AC2) | Functional | TC-04 completed | 1. Run Q10–Q12 | The 30 robots span four states; station capacity/occupancy/free places match `stations.csv` and `robots.csv`; 2 ENTRY and 2 EXIT movements, two without actual time | 🟢 PASS | 2026-10-20 | OBS-02 — fixed |
| **TC-11** | Unavailable product and customer without a cart (AC2) | Functional | TC-04 completed | 1. Run Q13–Q14 | Q13 returns Gelado; Q14 includes C0177 | 🟢 PASS | 2026-10-20 | OBS-02 — fixed |
| **TC-12** | Business-rule checks (AC2) | Functional | TC-04 completed | 1. Run R1–R8 | No rows in any of them | 🟢 PASS | 2026-10-20 | OBS-02 — fixed |
| **TC-13** | Shops not assigned to an area (AC2) | Functional | TC-04 completed | 1. Run Q15 | Q15 lists the 10 shops without an area; Urban Style is one of them, inactive, with a merchant (required by the schema) | 🟢 PASS | 2026-10-20 | OBS-02 — fixed |

## Execution Log

**Source review (2026-10-19).** `insert.sql` was rebuilt to insert rows into all 23 tables. It uses the six stations and 30 robots from `JavaApp/data/stations.csv` and `robots.csv`, and the 23 item rows from CSV orders O00001–O00005. Identifiers are written directly. Fields that the CSVs do not provide (geometry, contact details, prices, order statuses, creation times, availability and route events) are test values.

**Oracle FreeSQL execution (2026-10-20).** The reviewer ran `create.sql`, `insert.sql` and `queries.sql` in order on an empty schema:
- `create.sql`: 23 tables and 29 foreign keys; only `ORA-00942` from the `DROP TABLE` lines on the first run. Second run without errors.
- `insert.sql`: no errors and no substitution-variable prompt.
- `queries.sql`: 23 rows in the count query, all at least 1; Q1–Q15 as expected; R1–R8 with no rows.

(add here the screenshots of the Script Output of each script)

## Defect & Finding Tracking

| Finding ID | Summary / Description | Severity | Priority | Status | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :---: |
| **OBS-01** | Previous version of `insert.sql` had no data for 12 tables. The seed was rebuilt to cover all 23 tables. | High | High | Fixed | 🟢 PASS |
| **OBS-02** | Previous data did not show the documented scenarios. The new data uses the CSV robots and stations and selected order rows, plus test values for fields the CSVs do not have. | High | High | Fixed | 🟢 PASS |

## Unit Tests

Not applicable (no Java code in this user story).

## Summary & QA Sign-Off

### Execution Results

- **Total tests listed:** 13
- **Passed:** 13
- **Failed:** 0
- **Not run:** 0

### Final QA Recommendation

> 🟢 **Approved:** the database is created on Oracle FreeSQL from the relational model (AC3), every table has data (AC1), and the queries show the requirements with no business-rule violations (AC2).

- [x] **QA Sign-off Approved**
- **Signed By:** Tiago Teixeira (QA Lead)
- **Date:** 2026-10-20