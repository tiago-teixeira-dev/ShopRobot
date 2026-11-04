# 🧪 QA & Test Documentation: [NFR06] Set up the local Oracle XE database shared by all applications

- **Requirement Reference:** [NFR06: Set up the local Oracle XE database shared by all applications](./readme.md)
- **Author (DEV):** João Teixeira, Carlos Pires
- **QA Lead / Owner:** Tiago Teixeira
- **Target Environment:** Local, Oracle XE 21c (Docker, Linux Mint)
- **Build / Release Version:** Sprint 2
- **QA Status:** 🟢 PASS (with remarks)

---

## 🎯 QA Strategy & Scope

### In-Scope
- Oracle XE running on a computer other than the author's, following the setup guide (AC1).
- Schema and base data created by `02-schema.sql` and `03-base-data.sql` (AC2).
- Back-office and Shopping applications connected to Oracle XE (AC3).
- Settings read from environment variables, with a clear error when missing (AC4).
- Build with the variables set (`mvn clean verify`).
- Decisions D1 to D6 described in [readme.md](./readme.md).

### Out-of-Scope
- PL/SQL functions and the DAO helper (NFR08).
- Installation on Windows (already confirmed on João Teixeira's computer).
- The known limitations listed in [readme.md](./readme.md) (repeated import, shops with several areas).

---

## 🛠️ Test Environment & Setup

- **Computer:** Linux Mint. The setup guide covers only Windows, so Oracle XE was run with Docker (image `gvenzl/oracle-xe:21-slim`), with the same port, service and user as the guide.
- **Settings:** port 1521, service XEPDB1, user SHOPROBOT, variables `DB_URL`, `DB_USER` and `DB_PASSWORD` in `~/.profile`.
- **Commands:**
  * Start the database: `docker run -d --name oracle-xe -p 1521:1521 -e ORACLE_PASSWORD=<admin password> gvenzl/oracle-xe:21-slim`
  * Create the user: step 6 of the [setup guide](./setup-guide.md), in `docker exec -it oracle-xe sqlplus system/<admin password>@//localhost:1521/XEPDB1`
  * Scripts: `docker cp database oracle-xe:/tmp/database`, then `@/tmp/database/02-schema.sql` and `@/tmp/database/03-base-data.sql`, connected as SHOPROBOT
  * Build and tests: `mvn clean verify` (from `JavaApp`)
- **Test data:** base data of `03-base-data.sql` and the GeoJSON file of USLP06.

---

## 📋 Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1) | Oracle XE on another computer | Manual | Docker installed | 1. Start the container 2. Wait for `DATABASE IS READY TO USE!` | Oracle XE 21c running on port 1521, service XEPDB1 | 🟢 PASS | 2026-11-04 | QA-01 |
| **TC-02** (AC1) | Project user | Manual | TC-01 | 1. Connect as SYSTEM 2. Run step 6 of the guide | `User created.`, `Grant succeeded.`, `User altered.` | 🟢 PASS | 2026-11-04 | None |
| **TC-03** (AC2) | Schema created | Manual | TC-02 | 1. Run `02-schema.sql` as SHOPROBOT 2. `SELECT COUNT(*) FROM user_tables;` | 23 tables, no `ORA-` error | 🟢 PASS | 2026-11-04 | None |
| **TC-04** (AC2) | Base data loaded | Manual | TC-03 | 1. Run `03-base-data.sql` 2. `SELECT COUNT(*) FROM merchant;` | `Commit complete.`; 4 merchants, merchant 0 "Unassigned" included | 🟢 PASS | 2026-11-04 | QA-02 |
| **TC-05** (AC4) | Variables missing | Manual | Terminal without the variables | 1. Run the back-office | `Error: DB_URL is not set. See doc/NFR06/setup-guide.md.` | 🟢 PASS | 2026-11-04 | None |
| **TC-06** (AC3) | GeoJSON import to Oracle XE | Manual | TC-04, variables set | 1. Run the back-office 2. Option 1 | 3 levels and 192 store areas imported | 🟢 PASS | 2026-11-04 | QA-03 |
| **TC-07** (AC3) | Stores listed from Oracle XE | Manual | TC-06 | 1. Run the Shopping app 2. List the stores of a level | Stores of the level listed from Oracle XE | 🟢 PASS | 2026-11-04 | None |
| **TC-08** | Build with the variables | Automated | Variables set, database running | 1. `mvn clean verify` | `BUILD SUCCESS`, 0 failures, 0 skipped | 🟢 PASS | 2026-11-04 | None |
| **TC-09** | No password in the repository | Code Review | — | 1. Review the scripts, the guide and `DatabaseConfig.java` | Settings only from environment variables; no password in a file (D4) | 🟢 PASS | 2026-11-04 | None |
| **TC-10** | H2 only in tests | Code Review | — | 1. Review `shared-library/pom.xml` | H2 in `test` scope; `ojdbc11` in the main scope (D6) | 🟢 PASS | 2026-11-04 | None |

### Execution Log

- **TC-01 and TC-02 (AC1 - Installation, 2026-11-04):**
  Oracle XE 21c started in Docker on Linux Mint. The first run creates the database and took several minutes until `DATABASE IS READY TO USE!`. SHOPROBOT was created with the commands of step 6 of the guide, with no change.
- **TC-03 and TC-04 (AC2 - Scripts):**
  `02-schema.sql` created the 23 tables. In the first attempt the two `@` lines were pasted together and `03-base-data.sql` did not run: `merchant` had 0 rows (QA-02). After running the two scripts again, one at a time, `03-base-data.sql` ended with `Commit complete.` and `merchant` has 4 rows.
- **TC-05 (AC4 - Missing variables):**
  In a terminal that had not loaded `~/.profile`, the back-office stopped with `Error: DB_URL is not set. See doc/NFR06/setup-guide.md.`, which is clear and points to the guide.
- **TC-06 and TC-07 (AC3 - Applications on Oracle XE):**
  Without the base data, the import saved nothing: `Imported 0 level(s) and 0 store area(s)`, with every shop reported only as "could not be saved in the database" (QA-03). With the base data loaded: `Imported 3 level(s) and 192 store area(s)` (level -2: 1 store, level 0: 115, level 1: 72). The Shopping app then listed the stores of a level from Oracle XE.
- **TC-08 (Build):**
  Ran `mvn clean verify` with the variables set and the database running. **Result:** `BUILD SUCCESS`, 251 tests (182 + 7 + 60 + 2 across the four modules), 0 failures, 0 errors, 0 skipped. The 251 are the 246 of NFR06 plus the 5 of `PlsqlDaoTest` (NFR08).

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **QA-01** | The setup guide covers only Windows (`setup.exe`, `setx`, `services.msc`). On Linux the database was run with Docker. Suggestion: add the Linux steps to `setup-guide.md`. | Medium | P2 | Open | — | — |
| **QA-02** | Pasting several lines in SQL\*Plus can join the `@` commands, so `03-base-data.sql` does not run, and `WHENEVER SQLERROR EXIT` closes SQL\*Plus without a clear message. Suggestion: tell the reader to run one script at a time and to check `SELECT COUNT(*) FROM merchant;` (expected 4). | Low | P2 | Open | — | — |
| **QA-03** | Without the base data, the import only shows "could not be saved in the database", with no `ORA-` code, so the cause is hard to find. Suggestion: show the database error in the message. | Low | P2 | Open | — | — |

**Known limitations:** see "Known Limitations" in [readme.md](./readme.md). The repeated import was not re-tested, to keep the data clean.

---

## 🤖 Unit Tests

- **Related App:** JavaApp (`shared-library`, `app-one`, `app-two`)
- **Related Code:** `DatabaseConfig`, `JdbcLevelDao`, `JdbcShopDao`, `JdbcShoppingImportDao`, `database/02-schema.sql`, `database/03-base-data.sql`
- **Automated Tests:** `DatabaseConfigTest`, `TestDatabase` (H2 helper), `app-two` `MainTest`
- **Execution:** `mvn clean verify`
- **Author result:** 246 tests, 0 failures, 0 skipped (with the variables)
- **QA result:** BUILD SUCCESS, 251 tests run, 0 failures, 0 errors, 0 skipped (with the variables; 246 of NFR06 plus 5 of `PlsqlDaoTest`, NFR08)

---

## 📊 Summary & QA Sign-Off

### Execution Results
- **Total Executed:** 10
- **Passed:** 10
- **Failed:** 0
- **Blocked:** 0

### Code Review

- [x] Settings read from environment variables, no password in the code or the scripts
- [x] Clear error when a variable is missing
- [x] H2 only in the `test` scope
- [x] Scripts stop at the first error (`WHENEVER SQLERROR EXIT`)
- [x] No failing tests in `main`

### Final QA Recommendation

> 🟢 **Approved with remarks:** AC1 to AC4 verified on a second computer (Linux Mint, with Docker). The schema and the base data are created by the scripts, both applications work on Oracle XE, and the settings come from environment variables with a clear error when missing. The three remarks (QA-01 to QA-03) do not break the acceptance criteria, but QA-01 should be fixed so that every member can follow the guide.

- [x] **QA Sign-off Approved**
- **Signed By:** Tiago Teixeira (QA)
- **Date:** 2026-11-04