# [NFR06] Set up the local Oracle XE database shared by all applications

* **Area:** BDDAD
* **Sprint:** Sprint 2
* **Issue:** #198 (sub-issues #206 to #211)
* **Module / Component:** `database/`, `shared-library` (`com.example.dao`), `app-one`, `app-two`
* **Status:** In progress

---

## 👤 Description

Technical task (no persona). Traces to NFR06 (§6.2.1) and §7.1.2 of the statement.

Sprint 1 used H2 in memory (Known Limitations of USLP04, USLP05 and USLP06). This task installs Oracle XE the same way on every computer, creates the schema from the relational model, and connects the Shopping and back-office applications to it. Settings come from environment variables (NFR03), with no password in code.

---

## 🚦 Definition of Ready (DoR) for this task

* [x] **Goal and "Done when" written** in issue #198.
* [x] **Decisions agreed in pair:** database, port, service, project user, variables and scripts ([pair-session-206.md](./pair-session-206.md)).
* [x] **Work split into sub-issues** with one owner each (#206 to #211).
* [x] **Upstream work done:** relational model (USBD04), Oracle scripts and example data (USBD05).

---

## ✅ Acceptance Criteria

Copied from the "Done when" list of issue #198.

* [ ] **AC1:** Oracle XE runs on the four computers following one setup guide. Confirmed so far on João Teixeira's computer.
* [x] **AC2:** Schema of the USBD04 model created by script and base data loaded.
* [x] **AC3:** Applications open a connection to Oracle XE and H2 is no longer used by the applications.
* [x] **AC4:** Settings read from environment variables, with a clear error when missing.

---

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | Oracle XE 21c on each computer, port 1521, service XEPDB1, user SHOPROBOT. | Same settings for the whole team (#206). |
| **D2** | `02-schema.sql` comes from `doc/USBD05/create.sql`, not from `doc/USBD04/ddl.sql`. | `ddl.sql` uses `GENERATED AS IDENTITY`, which rejects the ids inserted by `insert.sql` and `JdbcShoppingImportDao`. |
| **D3** | `03-base-data.sql` adds merchant 0 "Unassigned" to `doc/USBD05/insert.sql`. | `JdbcShoppingImportDao` links the imported shops to it. In Sprint 1 it existed only in the H2 schema. |
| **D4** | There is no `01-create-user.sql`. SHOPROBOT is created by hand (step 6 of the setup guide). | No password in a file. |
| **D5** | Both scripts stop at the first error (`WHENEVER SQLERROR EXIT`). `02-schema.sql` skips only tables that do not exist yet. | A failed script must not look like a successful one. |
| **D6** | H2 stays in `test` scope only, in `TestDatabase`. | The DAO tests and the nightly build run without Oracle XE. |

---

## 📥 Inputs & Outputs

* **Inputs:** `DB_URL`, `DB_USER` and `DB_PASSWORD` (values in [pair-session-206.md](./pair-session-206.md)). The password is local and is never written in the repository.
* **Outputs:** 23 tables in the SHOPROBOT schema, with the base data of USBD05 and merchant 0.

---

## 🧪 How to run

1. Install Oracle XE, create the user and set the variables: steps 1 to 8 of the [setup guide](./setup-guide.md).
2. From the repository folder, connect as SHOPROBOT and run the scripts in this order:

   ```
   sqlplus SHOPROBOT@//localhost:1521/XEPDB1
   @database/02-schema.sql
   @database/03-base-data.sql
   @database/04-functions.sql
   ```

   Then run the test script of each function, `@database/tests/test-<function>.sql`: every line must say `PASS` (NFR10). Step 10 of the [setup guide](./setup-guide.md) has the expected output of each script and the Docker version.

3. Run the applications as described in `doc/USLP03` and `doc/USLP05`.

`02-schema.sql` removes the 23 tables first, so all their data is lost. To go back to the base data, run the three scripts again; `04-functions.sql` must always be run after `02-schema.sql`, because the functions are compiled against the tables.

---

## 🧪 Validation

Run on 2026-11-03, on Oracle XE 21c, on João Teixeira's computer.

| Check | Result |
| :--- | :--- |
| `02-schema.sql` and `03-base-data.sql`, first run and second run | No `ORA-` error |
| Tables / foreign keys | 23 / 29 |
| Constraints | 160, all enabled |
| Rows in a new session | 4 merchants, 30 robots (the data is committed) |
| Business-rule checks R1 to R8 of `doc/USBD05/queries.sql` | No rows returned |
| Back-office start (`app-two` `MainTest`, with the variables set) | Connects and shows the menu |
| GeoJSON import, option 1 of the back-office | 3 levels and 192 store areas; 5 vacant shops reported |
| Stores of a level in the Shopping app | Listed from Oracle XE |
| `mvn clean verify` without the variables, as in the nightly build | 246 tests, 0 failures, 1 skipped (`app-two` `MainTest`) |
| `mvn clean verify` with the variables | 246 tests, 0 failures, 0 skipped |

---

## 🚧 Known Limitations

* **Repeated import duplicates areas:** Oracle keeps the data between runs and the import creates a new `AREA` and new `VERTEX` rows every time. A second import took `AREA` from 198 to 390 rows and `VERTEX` from 1,401 to 2,778; levels, shops and types are reused. To import again, run the two scripts first.
* **Base data overlaps the import:** Worten and Continente are in `insert.sql` and in the GeoJSON, so their areas add up on the first import (Worten has 3 areas on level 0).
* **A shop with several areas is listed several times:** the Shopping app shows one line per area, so Worten appears 3 times after the import.
* **`doc/USBD04/ddl.sql` differs from the database:** it keeps the identity columns (D2).
* **No PL/SQL API yet:** Java still sends SQL through the DAOs. The functions are NFR08 (#212).
* **Passwords with `@`:** in the `CONNECT` line the password must be between double quotes, or SQL\*Plus reads what follows the `@` as the host. The `sqlplus SHOPROBOT@//...` command above asks for the password and has no such problem.
* **`app-three` has no database:** the template application no longer saves a user, because the Oracle schema has no `users` table. No user story uses it.

---

## 🔗 Dependencies

* **Upstream:** USBD04, USBD05.
* **Downstream:** NFR08, USLP07 to USLP12.

---

## 🧩 Related Modules & Classes

* **Scripts:** [02-schema.sql](../../database/02-schema.sql), [03-base-data.sql](../../database/03-base-data.sql), [04-functions.sql](../../database/04-functions.sql), tests in [database/tests](../../database/tests)
* **Code:** `DatabaseConfig.java`; `JdbcLevelDao`, `JdbcShopDao`, `JdbcShoppingImportDao` (used on Oracle XE)
* **Tests:** `DatabaseConfigTest`, `TestDatabase` (H2 helper), `app-two` `MainTest`
* **Docs:** [setup guide](./setup-guide.md), [pair session](./pair-session-206.md)

---

## 🧪 QA & Test Documentation

QA is sub-issue #211 (Tiago Teixeira): run the setup guide and the scripts on another computer and register the result in `qa-readme.md`.

---

## 🤖 Generative AI Use

* **Tool:** Claude (Claude Code).
* **Purpose:** Support for the SQL scripts, the validation on Oracle XE and this readme.

---

## 🏁 Definition of Done (DoD)

* [ ] **Verified by someone other than the author** (QA sub-issue #211).
* [x] **Unit tests passing** (`mvn clean verify`), no failing tests in `main`.
* [x] **`doc/NFR06/readme.md` complete.**
* [ ] **Oracle XE confirmed on the four computers** (AC1).
* [ ] **Sub-issues closed** and #198 closed.
