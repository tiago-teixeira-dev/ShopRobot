# QA & Test Documentation: USBD05 — Create the database and insert example data

* **User Story Reference:** [USBD05](./readme.md)
* **QA Lead / Owner:** Independent reviewer (name and sign-off to be recorded after execution).
* **Target Environment:** Oracle FreeSQL (https://freesql.com/), empty schema.
* **Build / Release Version:** Repository working tree reviewed on 2026-10-19; record the exact commit used for independent execution.
* **QA Status:** 🟡 Independent QA execution and sign-off pending. The author reports that the scripts are now running successfully in Oracle FreeSQL; the independent reviewer must repeat and record the checks below.

---

## QA Strategy & Scope

### In-Scope
* **AC3:** `create.sql` creates the database on Oracle FreeSQL.
* **AC1:** `insert.sql` inserts example data into every table.
* **AC2:** `queries.sql` demonstrates the requirements and returns no violations for R1–R8.

### Out-of-Scope
* The relational model design (USBD04).
* PL/SQL functions and the application.

## Test Environment & Setup

* **Files** (folder `doc/USBD05/`): `create.sql`, `insert.sql`, `queries.sql`, and this report.
* **Intended order:** run `create.sql`, `insert.sql`, then `queries.sql` using **Run Script** in Oracle FreeSQL and inspect **Script Output**.
* **Review performed:** source-level inspection on 2026-10-19. The author subsequently reported successful execution in Oracle FreeSQL; independent execution evidence is still required for this QA sign-off.
* Use an empty Oracle schema. Run each script with **Run Script**, in order: `create.sql`, `insert.sql`, then `queries.sql`. Record any Oracle errors and verify each expected result below.

## Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs / Findings |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** | Files in the repository | Static | Repository working tree | 1. Inspect `doc/USBD05/` | `create.sql`, `insert.sql`, `queries.sql`, and `readme.md` exist | 🟢 PASS (static inspection) | 2026-10-19 | None |
| **TC-02** | Create the database (AC3) | Functional | Own Oracle FreeSQL account; empty schema | 1. Run `create.sql`<br>2. Inspect the script output and table/FK counts | Script completes; 23 tables and 29 foreign keys exist (30 constraints including the additional `CHECK`). On a first run, missing-table `ORA-00942` messages from `DROP TABLE` may be expected | ⚪ PENDING — independent re-test | — | OBS-03 |
| **TC-03** | Run `create.sql` twice | Functional | TC-02 completed | 1. Run `create.sql` a second time<br>2. Inspect the script output and counts | Second run completes and leaves 23 tables and 29 foreign keys (30 constraints including the additional `CHECK`) | ⚪ PENDING — independent re-test | — | OBS-03 |
| **TC-04** | Insert data into all tables (AC1) | Functional | TC-02 completed | 1. Run `insert.sql`<br>2. Confirm no substitution-variable prompt appears (the `H&M` value is escaped with `CHR(38)`)<br>3. Inspect Oracle output<br>4. Check which tables receive inserts | No Oracle errors or variable prompts; every one of the 23 tables has example data | ⚪ PENDING — independent re-test | — | OBS-01 |
| **TC-05** | No table is empty (AC1) | Functional | TC-04 completed | 1. Run the row-count query at the start of `queries.sql` | 23 result rows; every table count is at least 1 | ⚪ PENDING — independent re-test | — | OBS-01 |
| **TC-06** | Shops and levels (AC2) | Functional | Seed data inserted | 1. Run Q1–Q3 in `queries.sql` | Porto Central Mall has levels -1, 0, and 1 with 0, 3, and 1 shops; Q2/Q3 list the seeded shops and ground-floor area types | ⚪ PENDING — independent re-test | — | OBS-02 |
| **TC-07** | Areas, vertices, and elevator (AC2) | Functional | Seed data inserted | 1. Run Q4–Q5 in `queries.sql` | Every area has 4 vertices; the Porto elevator serves levels -1, 0, and 1 | ⚪ PENDING — independent re-test | — | OBS-02 |
| **TC-08** | Order divided into sub-orders (AC2) | Functional | Seed data inserted | 1. Run Q6–Q7 in `queries.sql` | CSV order O00001 has refrigerated and non-refrigerated sub-orders, each with its robot, items, and stop | ⚪ PENDING — independent re-test | — | OBS-02 |
| **TC-09** | Order status and queue (AC2) | Functional | Seed data inserted | 1. Run Q8–Q9 in `queries.sql` | One order exists for each of the five statuses; undelivered orders are listed by delivery time | ⚪ PENDING — independent re-test | — | OBS-02 |
| **TC-10** | Robots and stations (AC2) | Functional | Seed data inserted | 1. Run Q10–Q12 in `queries.sql` | The 30 CSV robots span four states; station capacity/occupancy/free places match stations.csv and robots.csv; 2 ENTRY and 2 EXIT movements, two without actual time | ⚪ PENDING — independent re-test | — | OBS-02 |
| **TC-11** | Unavailable product and customer without a cart (AC2) | Functional | Seed data inserted | 1. Run Q13–Q14 in `queries.sql` | Q13 returns Gelado; Q14 includes C0177 | ⚪ PENDING — independent re-test | — | OBS-02 |
| **TC-12** | Business-rule checks (AC2) | Functional | Seed data inserted | 1. Run R1–R8 in `queries.sql` | No rows in any of them | ⚪ PENDING — independent re-test | — | OBS-02 |
| **TC-13** | Shop not assigned to an area (AC2) | Functional | Seed data inserted | 1. Run Q15 in `queries.sql` | Urban Style is inactive, has a merchant (required by the schema), and is not assigned to an area | ⚪ PENDING — independent re-test | — | OBS-02 |

## Execution Log

**Source-level review, 2026-10-19.** `insert.sql` has been rebuilt to insert rows into all 23 schema tables. It now uses the six stations and 30 robots from `JavaApp/data/stations.csv` and `robots.csv`, and uses the 23 item rows from CSV orders O00001–O00005. Station, robot, customer and order identifiers are stored directly; the station coordinates/capacities and robot/order CSV fields are inserted into the corresponding columns. Supporting geometry, merchant/customer contact details, prices, order statuses, creation times, availability, and route events are identified as illustrative/test values where the CSVs do not provide them.

**Author-reported Oracle execution:** the author reports that the scripts are now running successfully in Oracle FreeSQL, including the fix for the substitution-variable prompt caused by `H&M`. This report has not independently observed or recorded the Oracle output. The reviewer should run the three scripts in order, record actual results and date in the test matrix, and sign off only after checking the expected results.

## Defect & Finding Tracking

| Finding ID | Summary / Description | Severity | Priority | Status | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :---: |
| **OBS-01** | Previous version of `insert.sql` omitted data for 12 schema tables. The seed was rebuilt to cover all 23 tables. | High | High | Fix applied — independent re-test pending | ⏳ Pending |
| **OBS-02** | Previous fixture did not represent the documented scenarios. The replacement uses the source CSV robot/station data and selected actual order rows, plus explicitly identified test fixtures for fields absent from the CSVs. | High | High | Fix applied — independent re-test pending | ⏳ Pending |
| **OBS-03** | Oracle execution evidence was not captured during source review. The author later reported successful Oracle execution; independent execution evidence is still required. | Medium | Medium | Author reports resolved — independent confirmation pending | ⏳ Pending |

## Unit Tests

Not applicable (no Java code in this user story).

## Summary & QA Sign-Off

### Execution Results
* **Total tests listed:** 13
* **Passed:** 1 (static repository file check)
* **Failed:** 0
* **Pending:** 12 (independent Oracle execution and query checks)

### Final QA Recommendation

> 🟡 **Independent QA required.** The author reports successful Oracle execution. Repeat the test matrix in Oracle FreeSQL, record the actual results, and complete sign-off before approval.

* [ ] **QA Sign-off Approved**
* **Signed By:** Pending — independent reviewer to enter name
* **Date:** Pending
