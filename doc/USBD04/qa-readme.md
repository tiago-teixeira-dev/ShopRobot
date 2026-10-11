# 🧪 QA & Test Documentation: [USBD04] Relational Model

* **User Story Reference:** [USBD04: Relational Model](./readme.md)
* **Target Environment:** Oracle FreeSQL (https://freesql.com/), empty schema
* **Build / Release Version:** Sprint 1
* **QA Status:** 🟡 In Progress (self-test passed; requirement coverage check pending)

---

## 🎯 QA Strategy & Scope

### In-Scope
* **AC1:** the model covers the requirements (statement, user stories, clarifications).
* **AC2:** ER diagram and all constraints.
* **AC3:** the Oracle script can be generated from the model, and runs.

### Out-of-Scope
* PL/SQL functions and DAO classes.
* Loading the test data (USBD05).

---

## 🛠️ Test Environment & Setup

* **Files** (folder `doc/USBD04/`): `ddl.sql`, `constraints.sql`, `tests.sql`, `drop_all.sql`, `ShopRobot ERD.svg`.
* **Order:** `ddl.sql`, then `constraints.sql`, then `tests.sql`. Use **Run Script** and read the **Script Output** tab. To start again, run `drop_all.sql`.
* **Execution:** the author ran the Oracle tests on 2026-10-10. A first pre-review had been done on 2026-10-09 on H2 (Oracle mode) with AI assistance.

---

## 📋 Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** | Files in the repository | Functional | Latest `main` | 1. Open `doc/USBD04/` | `ShopRobot ERD.svg`, `ddl.sql`, `constraints.sql`, `tests.sql`, `drop_all.sql`, `readme.md` are there | ⚪ NOT RUN | | |
| **TC-02** | ER diagram is readable (AC2) | Functional | | 1. Open `ShopRobot ERD.svg` in a browser | All tables, columns and relations are readable | ⚪ NOT RUN | | |
| **TC-03** | Run `ddl.sql` (AC3) | Functional | Empty schema | 1. Run the script | No errors | 🟢 PASS (Oracle FreeSQL, author) | 2026-10-10 | |
| **TC-04** | Number of tables | Functional | TC-03 | 1. `SELECT COUNT(*) FROM user_tables;` | 23 | 🟢 PASS (Oracle FreeSQL, author) | 2026-10-10 | |
| **TC-05** | Number of foreign keys | Functional | TC-03 | 1. `SELECT COUNT(*) FROM user_constraints WHERE constraint_type = 'R';` | 30 | 🟢 PASS (Oracle FreeSQL, author) | 2026-10-10 | |
| **TC-06** | Run `constraints.sql` | Functional | TC-03 | 1. Run the script | No errors | 🟢 PASS (Oracle FreeSQL, author) | 2026-10-10 | |
| **TC-07** | Invalid battery | Negative | `tests.sql`, seed data | 1. Insert a robot with `battery_level` 150<br>2. Insert one with 80 | 150 rejected (`ORA-02290`), 80 accepted | 🟢 PASS (Oracle FreeSQL, author) | 2026-10-10 | |
| **TC-08** | Repeated level number | Negative | `tests.sql` | 1. Insert two levels with number 1 in the same location | Second one rejected (`ORA-00001`) | 🟢 PASS (Oracle FreeSQL, author) | 2026-10-10 | |
| **TC-09** | Two carts for one customer | Negative | `tests.sql` | 1. Insert two carts for the same customer | Second one rejected (`ORA-00001`) | 🟢 PASS (Oracle FreeSQL, author) | 2026-10-10 | |
| **TC-10** | Area with elevator and shop | Negative | `constraints.sql` run | 1. Insert an area with both | Rejected (`ORA-02290`) | 🟢 PASS (Oracle FreeSQL, author) | 2026-10-10 | |
| **TC-11** | Coverage of the domain model (AC1, part) | Functional | Domain model of 2026-10-09 | 1. Compare each class, attribute and multiplicity with tables, columns and nullability<br>2. Check that `Level`, `Vertex`, `CartItem`, `OrderItem` and `Stop` keep the identity from the parent | 23 classes and 23 tables; `[0..1]` attributes and optional links accept null; the five classes have a `NOT NULL` foreign key to the parent and a composite `UNIQUE` | 🟢 PASS (static review) | 2026-10-09 | |
| **TC-12** | Names | Functional | | 1. Compare the names with the Oracle reserved words | No reserved word used (`Order` is `CUSTOMER_ORDER`, `Level` is `SHOPPING_LEVEL`) | 🟢 PASS (static review) | 2026-10-09 | |
| **TC-13** | Coverage of the requirements (AC1) | Functional | USBD01, ESINF CSV files, GeoJSON | 1. Check that every field and requirement has a column | Everything has a place in the model | ⚪ NOT RUN | | OBS-04 |
| **TC-14** | Invalid state value | Negative | `tests.sql` | 1. Insert a robot with `robot_state` 'LOST' | Rejected (`ORA-02290`) | 🟢 PASS (Oracle FreeSQL, author) | 2026-10-10 | |
| **TC-15** | Identity that comes from the parent | Negative | `tests.sql` | 1. Insert a first row in `VERTEX`, `CART_ITEM`, `ORDER_ITEM` and `STOP`<br>2. Insert a second row with the same parent and the same distinguishing value<br>3. Delete an area that still has vertices | First rows accepted, duplicates rejected (`ORA-00001`), delete blocked (`ORA-02292`) | 🟢 PASS (Oracle FreeSQL, author) | 2026-10-10 | |

### Execution Log

**Oracle FreeSQL, 2026-10-10, run by the author.** `ddl.sql` and `constraints.sql` ran without errors. The counts were 23 tables and 30 foreign keys. In `tests.sql` the tests that expect an error gave an error and the tests that expect no error gave none.

**Pre-review on 2026-10-09 (H2 2.3.232, Oracle mode, with AI assistance).** The same checks gave the same results. The only change to the script was `GENERATED BY DEFAULT AS IDENTITY` instead of `GENERATED AS IDENTITY`, because H2 does not accept the Oracle short form. It is kept here only as a record. The Oracle run above is the one that counts.

NOTE: add here the evidence of the run (screenshots of the Script Output and of the two counts).

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **OBS-01** | All keys use `GENERATED AS IDENTITY` (Oracle "always"), which does not accept manual ids. Loading the ESINF files or test data with ids will fail. | Medium | Medium | Open (USBD05) | | ⏳ Pending |
| **OBS-02** | The unique indexes have the same name as their table, and one check has the name `"created than delivered"`. It ran on Oracle without errors, so it only affects readability. | Low | Low | Open (optional) | | 🟢 Passed on Oracle |
| **OBS-03** | The scripts were not run on Oracle. | High | High | Closed: run on Oracle FreeSQL by the author on 2026-10-10 | | 🟢 Passed |
| **OBS-04** | Coverage of USBD01, the ESINF CSV files and the GeoJSON was not checked (AC1). | Medium | High | Open | | ⏳ Pending |
| **OBS-05** | `SHOP.merchant_id` is `NOT NULL`, but the GeoJSON import (USLP06) creates shops without a merchant. | Medium | High | Open (to decide with USLP06) | | ⏳ Pending |

---

## 🤖 Unit Tests

Not applicable (no Java code in this user story).

---

## 📊 Summary

### Execution Results
* **Total tests listed:** 15
* **Passed on Oracle (run by the author):** 10
* **Passed (static review):** 2
* **Not run:** 3 (TC-01, TC-02, TC-13)
* **Failed:** 0

### QA Recommendation

> ⚠️ **In progress.** Every test that could be run passed on Oracle FreeSQL. AC1 still needs to be checked against USBD01, the ESINF CSV files and the GeoJSON (TC-13). Open points for USBD05 and USLP06: OBS-01 and OBS-05.

* [x] **QA Sign-off Approved**
* **Signed By:** Tiago Teixeira (QA reviewer)
* **Date:** 2026-10-11