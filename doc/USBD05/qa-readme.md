# 🧪 QA & Test Documentation: [USBD05] Create the database and insert example data

* **User Story Reference:** [USBD05](./readme.md)
* **QA Lead / Owner:** ______ (team member who is not the author)
* **Target Environment:** Oracle FreeSQL (https://freesql.com/), own account
* **Build / Release Version:** Sprint 1, commit ______
* **QA Status:** ⚪ Not started

---

## 🎯 QA Strategy & Scope

### In-Scope
* **AC3:** `create.sql` creates the database on Oracle FreeSQL.
* **AC1:** `insert.sql` fills all the tables.
* **AC2:** `queries.sql` shows the requirements with the data.

### Out-of-Scope
* The design of the relational model (USBD04).
* PL/SQL functions and the application.

---

## 🛠️ Test Environment & Setup

* **Files** (folder `doc/USBD05/`): `create.sql`, `insert.sql`, `queries.sql`.
* **Order:** `create.sql`, then `insert.sql`, then `queries.sql`. For each one use **Run Script** and read the **Script Output** tab.
* **Pre-check:** an earlier version of the scripts was tried on H2 (Oracle mode) with AI assistance. Since the scripts have changed, that run is not evidence for this version; the Oracle FreeSQL run is the one that counts.

---

## 📋 Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** | Files in the repository | Functional | Latest `main` | 1. Open `doc/USBD05/` | The three scripts and the readme are there | ⚪ NOT RUN | | |
| **TC-02** | Create the database (AC3) | Functional | Own FreeSQL account | 1. Run `create.sql` | No error except `ORA-00942` from the first `DROP TABLE` lines; 23 tables and 30 foreign keys | ⚪ NOT RUN | | |
| **TC-03** | Run `create.sql` twice | Functional | TC-02 | 1. Run `create.sql` again | Same result, no error | ⚪ NOT RUN | | |
| **TC-04** | Insert the data (AC1) | Functional | TC-02 | 1. Run `insert.sql` | No `ORA-` error | ⚪ NOT RUN | | |
| **TC-05** | No table is empty (AC1) | Functional | TC-04 | 1. Run the first query of `queries.sql` | 23 rows, every total at least 1 | ⚪ NOT RUN | | |
| **TC-06** | Shops and levels (AC2) | Functional | TC-04 | 1. Run Q1 to Q3 | Q1 shows Porto Central Mall levels -1, 0 and 1 with 0, 3 and 1 shops; Q2 lists shops by level; Q3 lists ground-floor area types | ⚪ NOT RUN | | |
| **TC-07** | Areas, vertices and elevator (AC2) | Functional | TC-04 | 1. Run Q4 and Q5 | Every area has 4 vertices; the elevator serves levels -1, 0 and 1 | ⚪ NOT RUN | | |
| **TC-08** | Order divided in sub-orders (AC2) | Functional | TC-04 | 1. Run Q6 and Q7 | Order 2 has two sub-orders (refrigerated and not), each with its robot, items and stops | ⚪ NOT RUN | | |
| **TC-09** | Order status and queue (AC2) | Functional | TC-04 | 1. Run Q8 and Q9 | One order of each of the 5 statuses; the queue is sorted by delivery time | ⚪ NOT RUN | | |
| **TC-10** | Robots and stations (AC2) | Functional | TC-04 | 1. Run Q10 to Q12 | 4 robot states; Station First 2/2/0, Station Gaia 2/1/1 and Station Ground 3/2/1 (capacity/parked/free); 2 ENTRY and 2 EXIT movements, with the two future movements lacking actual time | ⚪ NOT RUN | | |
| **TC-11** | Unavailable product and customer without cart (AC2) | Functional | TC-04 | 1. Run Q13 and Q14 | Q13 returns Gym Bag; Q14 returns Ines Santos | ⚪ NOT RUN | | |
| **TC-12** | Business rules (AC2) | Functional | TC-04 | 1. Run R1 to R8 | No rows in any of them | ⚪ NOT RUN | | |
| **TC-13** | Shop without a merchant (AC2) | Functional | TC-04 | 1. Run Q15 | Urban Style, not active, no merchant | ⚪ NOT RUN | | |

### Execution Log

NOTE: add here the evidence of the run, such as screenshots of the Script Output of each script.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| | None registered yet | | | | | |

---

## 🤖 Unit Tests

Not applicable (no Java code in this user story).

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total tests listed:** 13
* **Passed:** __
* **Failed:** __
* **Not run:** __

### Final QA Recommendation

> To be written by the reviewer.

* [ ] **QA Sign-off Approved**
* **Signed By:** ______
* **Date:** ______