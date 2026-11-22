# 🧪 QA & Test Documentation: [NFR07] Requirements, data dictionary and data model updated for Sprint 2

* **Requirement Reference:** NFR07 (statement §6.2.2 and §7.3.2), issue #200 (sub-issues #218, #219 and #220; QA #221)
* **Author (DEV):** Carlos Pires (#218, #219, #220), with João Teixeira (planned in #110 §4)
* **QA Lead / Owner:** Gonçalo Leite
* **Target Environment:** documentation review on macOS; schema check with Python on `database/02-schema.sql` and `doc/USBD04/ddl.sql`
* **Build / Release Version:** Sprint 2, `main` at commit `5318c6b` (NFR07 documents last changed on 13/11: `eda1281`, `10fe568`, `d9b76cd`)
* **QA Status:** 🟡 **PASS WITH REMARKS.** 11 checks run on 2026-11-22: 8 passed, 2 with remarks, 1 failed. The requirements document, the data dictionary, the domain model and the DDL are updated for Sprint 2 and agree with the Oracle schema. The **ER diagram (SVG) was not updated** for Sprint 2 (QA-01), and the Sprint 2 forum answers are not in the requirements document (QA-02).

---

## 🎯 QA Strategy & Scope

### In-Scope
The three "Done when" points of #200:
1. The requirements document lists the Sprint 2 stories and NFRs with their source, and the Change Log is updated.
2. The relational model, the ER diagram (SVG) and the data dictionary match the Sprint 2 tables.
3. The domain model and the glossary are consistent with them.

Also: the known changes listed in #200 (one shopping location, decimal levels, point on surface, robot name, product price and stock, customer email, forum answers) and NFR05 (figures in SVG).

### Out-of-Scope
* The PL/SQL functions and their tests (NFR08 to NFR10, verified with each story).
* The content of each story, verified in its own QA.

---

## 🛠️ Test Environment & Setup

* **Documents read:** `doc/USBD01/requirements.md` (version 2.0), `doc/glossary/readme.md`, `doc/domain-model/domain-model.puml` and `.svg`, `doc/USBD04/readme.md`, `doc/USBD04/ddl.sql`, `doc/USBD04/ShopRobot ERD.svg`, `database/02-schema.sql`.
* **Schema check:** a small Python script read every `CREATE TABLE` of `02-schema.sql` and `ddl.sql` and compared the table names and the column names of each table.
* **History:** `git log` of each document, to see what changed in Sprint 2.

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS.

| Test ID | Title / Scenario | Type | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :--- |
| **TC-01** (Done when 1) | Sprint 2 stories in the requirements | Doc review | Read §3.5 to §3.8 of `requirements.md` | USLP07 to USLP12 and USEI06 to USEI10, each with its source in the statement | 🟢 PASS | 2026-11-22 | — |
| **TC-02** (Done when 1) | Sprint 2 NFRs | Doc review | Read §4 | NFR06 to NFR12 with their source | 🟢 PASS | 2026-11-22 | — |
| **TC-03** (Done when 1) | Change Log | Doc review | Read §7 | A Sprint 2 entry that lists the changes | 🟡 REMARKS | 2026-11-22 | QA-03 |
| **TC-04** | Known changes of #200 | Doc review | Look for one location, decimal levels and point on surface | A-15 (one shopping location, BR-05 kept); A-06 dropped (decimal levels); LPR-03 (point on surface) | 🟢 PASS | 2026-11-22 | — |
| **TC-05** (Done when 1) | Forum answers | Doc review | Read §6.2 and the assumptions A-14 to A-18 | The Sprint 2 client answers registered, and the confirmed assumptions marked | 🟡 REMARKS | 2026-11-22 | QA-02 |
| **TC-06** (Done when 2) | DDL equals the Oracle schema | Script | Compare the `CREATE TABLE` of `02-schema.sql` and `ddl.sql` | Same tables and columns | 🟢 PASS | 2026-11-22 | — |
| **TC-07** (Done when 2) | Sprint 2 changes of the model | Doc review | Read "Sprint 2 changes (NFR07)" of `doc/USBD04/readme.md` | `ROBOT.name`, `PRODUCT.stock` and the unique index, `AREA.latitude` and `longitude`, decimal `level_number` | 🟢 PASS | 2026-11-22 | — |
| **TC-08** (Done when 2) | ER diagram (SVG) | Doc review | Open `ShopRobot ERD.svg`, look for the new columns, check its history | The diagram shows the Sprint 2 tables | 🔴 FAIL | 2026-11-22 | QA-01 |
| **TC-09** (Done when 3) | Data dictionary (glossary) | Doc review | Read the entries of Robot, Product, Customer and Point on Surface | Robot name, product price and stock, customer email and Point on Surface defined | 🟢 PASS | 2026-11-22 | — |
| **TC-10** (Done when 3) | Domain model | Doc review | Read `domain-model.puml` and its SVG | `PointOnSurface` of an area, `stock` of a product and `name` of a robot, and the SVG regenerated | 🟢 PASS | 2026-11-22 | — |
| **TC-11** (NFR05) | Figures in SVG | Doc review | List the figures of the NFR07 documents | Every figure in SVG and up to date | 🟢 PASS (format; content of the ER diagram in TC-08) | 2026-11-22 | QA-01 |

### Execution Log

* **TC-01:** §3.6 has USLP07 to USLP12 and §3.8 has USEI06 to USEI10, each with "PDF §7.1.2" or "PDF §7.2.2" as its source and the status Stated. §3.5 and §3.7 add the general rules LPR-01 to LPR-03 and ESR-06 to ESR-10.
* **TC-02:** §4 lists NFR01 to NFR12; NFR06 to NFR12 are the Sprint 2 ones.
* **TC-03:** §7 has version 2.0 (2026-11-13, Carlos Pires), which lists the new sections, NFR06 to NFR12, BR-08, DR-07 and DR-08, A-06 and A-11 dropped, A-14 to A-18, C-01 and C-02. The document has not changed since 13/11, so the later decisions are not in the log (QA-03).
* **TC-04:** A-15 says that the system works with one shopping location while the model keeps several (BR-05). A-06 is marked Dropped because USLP07 accepts decimal levels. LPR-03 states the Point on Surface.
* **TC-05:** §6.2 has only C-01 (19/10) and C-02 (22/10), both from Sprint 1. The Sprint 2 answers are only in the story readmes, for example USLP07 (05/11 and 13/11), USLP08 (d=7569, d=7639, d=7640) and USLP09 (30/10, 02/11, 11/11, 05/11). A-16 (the "ShopRobot" name, the inclusive limits and the update on re-import) is still "Assumed", but the client confirmed it on 09/11 in d=7639 and d=7640 (QA-02).
* **TC-06:** both files have 23 tables with the same names, and every table has the same columns, including `ROBOT.name`, `PRODUCT.stock` and `AREA.latitude` and `longitude`.
* **TC-07:** the "Sprint 2 changes (NFR07)" table of `doc/USBD04/readme.md` has the rows of ROBOT (#131), PRODUCT (#138), AREA (#124), SHOPPING_LEVEL and CUSTOMER. The PRODUCT and AREA rows themselves say "ER diagram still to update".
* **TC-08:** `doc/USBD04/ShopRobot ERD.svg` was last changed on 19/10 (`87f1bf8`). The word "stock" does not appear in it, and it has no latitude or longitude columns in AREA. Commit `10fe568` ("ROBOT.name in the relational model and ER diagram", #219) changed only `ddl.sql` and the readme, not the SVG. Done when point 2 of #200 is not met (QA-01).
* **TC-09:** the glossary defines Robot with its name ("ShopRobot 2" for R0002), Product with its price and stock and the test catalogue (10 euros, 5 units), Customer with the first and last name and a unique email, and Point on Surface (`d9b76cd`).
* **TC-10:** `domain-model.puml` gained the class `PointOnSurface` (latitude, longitude) linked to `Area` (1 to 0..1), `stock` in Product and `name [0..1]` in Robot, and `domain-model.svg` was regenerated in the same commit (`d9b76cd`).
* **TC-11:** the figures are SVG files (`domain-model.svg`, `ShopRobot ERD.svg`); the ER diagram is out of date (TC-08).

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **QA-01** | The ER diagram `doc/USBD04/ShopRobot ERD.svg` was not updated for Sprint 2 (last change `87f1bf8`, 19/10). It does not show `ROBOT.name`, `PRODUCT.stock`, the unique index of PRODUCT or `AREA.latitude` and `longitude`, so it no longer matches `ddl.sql` and `02-schema.sql`. This is Done when point 2 of #200. The commit message of `10fe568` says the ER diagram was updated, but the commit does not change the SVG. Fix: export the diagram again from Visual Paradigm with the Sprint 2 columns. | Medium | P2 | Open | — | — |
| **QA-02** | The Sprint 2 forum answers are not in §6.2 "Client answers (forum)" of the requirements document. It has only C-01 and C-02, both from Sprint 1. A-16 is still "Assumed" though the client confirmed it (d=7639 and d=7640, 09/11). The refinement deck (p.16) says that every answer goes into the requirements document. Fix: add C-03 onwards (USLP07, USLP08, USLP09 and USEI answers), mark A-16 as confirmed, and add a Change Log entry. | Low | P3 | Open | — | — |
| **QA-03** | The requirements document has not changed since 13/11, so the later decisions of the sprint are not in it or in its Change Log (for example the product limit of 30 kg and 80 l of USLP09, R8, and the point on surface columns of USLP07). | Low | P3 | Open | — | — |

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 11
* **Passed:** 8
* **Passed with remarks:** 2 (TC-03, TC-05)
* **Failed:** 1 (TC-08)
* **Blocked:** 0

**Verdict per "Done when" of #200**

| Done when | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| 1. Requirements with the Sprint 2 stories and NFRs, Change Log updated | 🟡 Met with remarks | TC-01 to TC-05 | QA-02, QA-03 |
| 2. Relational model, ER diagram (SVG) and data dictionary match the Sprint 2 tables | 🔴 Not met: the DDL and the dictionary match, the ER diagram does not | TC-06 to TC-09 | QA-01 |
| 3. Domain model and glossary consistent | 🟢 Met | TC-09, TC-10 | — |

### Code Review (documentation)

* [x] Requirements document with the Sprint 2 stories and NFRs, with their source
* [x] DDL equal to the Oracle schema (23 tables)
* [x] Sprint 2 changes of the model listed in USBD04
* [x] Glossary and domain model updated, domain model SVG regenerated
* [ ] ER diagram (SVG) equal to the Sprint 2 tables (QA-01)
* [ ] Sprint 2 forum answers registered in the requirements (QA-02)

### Final QA Recommendation

> 🟡 **Pass with remarks.** The requirements document lists the eleven Sprint 2 stories and NFR06 to NFR12 with their source. The DDL of USBD04 is equal to the Oracle schema (23 tables, the same columns), and the glossary and the domain model include the robot name, the product stock and the point on surface. Two things keep NFR07 from being complete. The ER diagram still shows the Sprint 1 model (QA-01, Done when point 2), and the Sprint 2 forum answers are not in the requirements document (QA-02). The sign-off can be given after QA-01 is fixed.

* [ ] **QA Sign-off Approved**
* **Signed By:** Gonçalo Leite
* **Date:** 22-11-2026
