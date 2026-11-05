# 🧪 QA & Test Documentation: [NFR08] PL/SQL API for all database operations and base of the DAOs

- **Requirement Reference:** [NFR08: PL/SQL API for all database operations and base of the DAOs](./readme.md)
- **Author (DEV):** Tiago Teixeira, Carlos Pires
- **QA Lead / Owner:** João Teixeira
- **Target Environment:** Local, Windows 11, Oracle XE 21c (service XEPDB1, user SHOPROBOT), JDK 21
- **Build / Release Version:** Sprint 2, `main` at commit `2b941a5`
- **QA Status:** 🟢 PASS (with remarks). Draft, pending the sign-off of the QA owner.

---

## 🎯 QA Strategy & Scope

### In-Scope
- Functions only, no stored procedures (AC3, DoD).
- No Oracle collections and no records (DoD, NFR09).
- The four PL/SQL functions of `database/functions/`, created by `database/04-functions.sql`, and the conventions of the readme (names, error codes, no commit inside the functions, D4).
- One anonymous-block test file per function, in `database/tests/`.
- The DAO helper `PlsqlDao`: opens the connection, calls the function, closes everything, wraps the errors (AC2, D1, D6).
- Mockito unit tests (`PlsqlDaoTest`, `JdbcLevelDaoTest`, `JdbcShopDaoTest`, `JdbcShoppingImportDaoTest`) and Mockito in the Maven build (AC2).
- Migration of USLP04 (levels, shops) and USLP06 (GeoJSON import) to the functions, and that the Sprint 1 behaviour did not change (AC3, AC4).
- Decisions D1 to D7 described in [readme.md](./readme.md).

### Out-of-Scope
- The `indoor` package and the disabled tests of USEI06 (other user story).
- Installation of Oracle XE on other computers (NFR06).
- Performance and concurrent use (ids are still `MAX + 1`, as in Sprint 1).
- Changing any production code or test: this review only reads and runs them. The only objects created in the database besides the four functions were two temporary functions (`fn_qa_tmp_*`) for TC-19, dropped afterwards.

---

## 🛠️ Test Environment & Setup

- **Computer:** Windows 11, Oracle XE 21c installed locally, as in the [NFR06 setup guide](../NFR06/setup-guide.md). It is the computer of the QA owner, where NFR06 was set up; no second computer was used.
- **Settings:** variables `DB_URL`, `DB_USER` and `DB_PASSWORD`, set as in the guide. Values are not recorded here.
- **Commands** (SQL\*Plus started from the repository folder, connected as SHOPROBOT):
  * Build without Oracle, as the nightly build: `mvn clean verify` with the three variables removed
  * Build with Oracle: `mvn clean verify` with the variables set
  * Functions: `@database/04-functions.sql` (twice)
  * Anonymous-block tests: `@database/tests/test-fn_get_levels.sql`, `test-fn_get_shops_by_level.sql`, `test-fn_import_shop_area.sql`, `test-fn_add_vertex.sql`, in one session
  * Applications: back-office option 1 (`mvn -pl app-two exec:java`) and the Shopping app option 1 (`mvn -pl app-one exec:java`)
  * Extra checks, run from files outside the repository and removed afterwards: the old SQL of the DAOs against the new functions, a Java class that saves a shop with an invalid vertex, and two temporary functions, one with a compilation error, run with the same structure as `04-functions.sql`.
- **Test data:** base data of `03-base-data.sql` (3 levels, 3 shops, 6 areas, 24 vertices, 4 merchants, 30 robots) and the GeoJSON file of USLP06.
- **State of the database before the tests:** base data only, and no function created. The base data was restored at the end (`02-schema.sql` and `03-base-data.sql`) and the four functions were left created and valid.

---

## 📋 Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC3, DoD) | Only functions, no stored procedures | Code Review + Manual | — | 1. Search `database/` for `PROCEDURE`, `PACKAGE` and `CREATE TYPE` 2. After `04-functions.sql`, list the objects of SHOPROBOT other than tables and indexes | No match; 4 objects, all `FUNCTION` | 🟢 PASS | 2026-11-05 | None |
| **TC-02** (DoD) | No collections and no records | Code Review | — | 1. Search `database/` for `TABLE OF`, `VARRAY`, `RECORD`, `%ROWTYPE`, `BULK COLLECT` 2. Read how the cursors are read in the tests | No match; lists are `SYS_REFCURSOR` (D3), read into `%TYPE` variables | 🟢 PASS | 2026-11-05 | None |
| **TC-03** (D4) | The functions never commit | Code Review + Manual | — | 1. Search the functions for `COMMIT` and `ROLLBACK` 2. Run the tests that insert data (each ends with `ROLLBACK`) 3. Compare the row counts of the 23 tables before and after | No `COMMIT` in any function; counts identical | 🟢 PASS | 2026-11-05 | None |
| **TC-04** (AC3) | Functions created by `04-functions.sql`, also when run again | Manual | TC-01 | 1. Run the script 2. Run it again 3. Count the valid functions | `Function created.` four times, `No errors.`, 4 `VALID`, both times | 🟢 PASS | 2026-11-05 | QA-03 |
| **TC-05** (AC3) | One anonymous-block test file per function, covering the contract | Code Review | — | 1. Compare the four files with the contract table and the error codes of the readme | 4 files, 14 blocks; `-20002`, `-20003` and `-20004` each tested | 🟡 PASS (remarks) | 2026-11-05 | QA-02, QA-05 |
| **TC-06** (AC3) | Anonymous-block tests on the base data | Manual | TC-04, base data only | 1. Run the four test files in one session | 14 `PASS`, 0 `FAIL`, no `ORA-` error | 🟢 PASS | 2026-11-05 | None |
| **TC-07** (AC3) | The tests leave the base data unchanged | Manual | TC-06 | 1. Count the rows of the 23 tables before TC-06 2. Count them after | Identical | 🟢 PASS | 2026-11-05 | None |
| **TC-08** | Anonymous-block tests when the database has the imported data | Manual | TC-15 done, base data not restored yet | 1. Run the four test files | 14 `PASS` | 🔴 FAIL | 2026-11-05 | QA-01 |
| **TC-09** (AC2, D1) | The DAOs only call functions | Code Review | — | 1. Read `JdbcLevelDao`, `JdbcShopDao`, `JdbcShoppingImportDao` 2. Search them for `prepareStatement`, `createStatement` and SQL keywords | The three DAOs extend `PlsqlDao`, no SQL and no JDBC of their own | 🟢 PASS | 2026-11-05 | None |
| **TC-10** (AC2, D1, D2, D6) | `PlsqlDao` opens, calls and closes; errors become `DaoException` | Code Review + Automated | — | 1. Read `PlsqlDao` 2. Run `PlsqlDaoTest` | Call syntax `{? = call fn(?...)}`, input from index 2, try-with-resources, `SQLException` wrapped with the cause kept; 7 tests pass | 🟡 PASS (remarks) | 2026-11-05 | QA-06 |
| **TC-11** (D4) | Transaction: commit at the end, rollback on error | Automated | — | 1. `PlsqlDaoTest`: commit and rollback cases 2. `JdbcShoppingImportDaoTest`: area and vertices in one transaction, rollback | Commit once on success; rollback and no commit on failure; connection closed | 🟢 PASS | 2026-11-05 | None |
| **TC-12** (AC2) | Mockito unit tests, in the build, no Oracle | Automated | — | 1. Check `mockito-core` in `shared-library/pom.xml` 2. `mvn clean verify` without the `DB_` variables | Test scope; BUILD SUCCESS, 0 failures; the DAO tests do not need the database | 🟢 PASS | 2026-11-05 | None |
| **TC-13** (DoD) | Build with Oracle | Automated | Variables set, database running | 1. `mvn clean verify` | BUILD SUCCESS, 0 failures | 🟢 PASS | 2026-11-05 | None |
| **TC-14** (AC3) | Same SQL result as before the migration | Manual | TC-04, TC-15 (data imported) | 1. Run the old query of `JdbcShopDao` and `fn_get_shops_by_level` for levels -2, 0, 1 and 99 2. Same for `JdbcLevelDao` and `fn_get_levels` | Same rows, same order | 🟢 PASS | 2026-11-05 | None |
| **TC-15** (AC4) | GeoJSON import on Oracle (USLP06) | Manual | TC-04, base data only | 1. Back-office, option 1 2. Count the rows | 3 levels, 192 store areas, 5 vacant shops reported; `SHOP` 189, `AREA` 198, `VERTEX` 1,401, `AREA_TYPE` 47 (the numbers of NFR06, before NFR08) | 🟢 PASS | 2026-11-05 | QA-07 |
| **TC-16** (AC4) | Levels and stores in the Shopping app (USLP04) | Manual | TC-15 | 1. Shopping app, option 1 2. Choose level 0 | 3 levels; 121 stores, the same as the function returns | 🟢 PASS | 2026-11-05 | None |
| **TC-17** (D4, D6) | A failed import saves nothing, on Oracle | Manual | TC-15 | 1. Call `saveShop` with a polygon whose second corner has latitude 100 2. Count the rows | `DaoException`, cause `ORA-20004`; no new shop, type, area or vertex | 🟢 PASS | 2026-11-05 | None |
| **TC-18** (DoD) | `readme.md` complete and consistent | Code Review | — | 1. Compare the readme with the code and with this run | Content matches the code; some boxes not ticked | 🟡 PASS (remarks) | 2026-11-05 | QA-08 |
| **TC-19** (AC3) | A compilation error is reported by the installer script | Manual | — | 1. Script with the structure of `04-functions.sql` (`WHENEVER SQLERROR EXIT`, two functions, `SHOW ERRORS`), where the first function has a compilation error and the second is correct 2. Run it 3. Read `user_objects` and `user_errors` 4. Drop the two temporary functions | The script stops, or the error is shown at the end | 🔴 FAIL | 2026-11-05 | QA-03 |

### Execution Log

- **TC-01 to TC-03 (static checks):**
  No `PROCEDURE`, `PACKAGE`, type, collection, record or `%ROWTYPE` in `database/`. No `COMMIT` or `ROLLBACK` inside a function. After `04-functions.sql` the only objects of SHOPROBOT besides tables and indexes are four `FUNCTION`, all `VALID`.
- **TC-04 (functions):**
  The database had no function before this run. Both runs of `04-functions.sql` ended with `Function created.` four times and `No errors.`. Running `02-schema.sql` again made the four functions `INVALID`, because the tables were dropped. They became `VALID` again by themselves at the first call, so `04-functions.sql` did not need to be run again.
- **TC-19 (compilation error in the installer):**
  Two temporary functions, `fn_qa_tmp_broken` (returns an undeclared variable) and `fn_qa_tmp_ok`, were created by a script with the structure of `04-functions.sql`: `WHENEVER SQLERROR EXIT FAILURE ROLLBACK`, the two functions, `SHOW ERRORS`. SQL\*Plus printed `Warning: Function created with compilation errors.`, **did not stop**, created the second function, printed `No errors.` for `SHOW ERRORS` and ended with exit code 0. In the database `FN_QA_TMP_BROKEN` was `INVALID`, with `PLS-00201: identifier 'V_DOES_NOT_EXIST' must be declared` in `user_errors`, and `FN_QA_TMP_OK` was `VALID`. So with the real script a compilation error in one of the first three functions would show only the warning line among the `Function created.` lines, and the final `No errors.` would hide it (QA-03). Both functions were dropped afterwards; the four real functions stayed `VALID` and the base data was not touched.
- **TC-05 and TC-06 (anonymous-block tests):**
  `fn_get_levels` 2 PASS, `fn_get_shops_by_level` 4 PASS, `fn_import_shop_area` 4 PASS, `fn_add_vertex` 4 PASS: **14 PASS, 0 FAIL**, no `ORA-` error. Error codes tested: `-20002` (three functions), `-20003` and `-20004` (`fn_add_vertex`). The code `-20001` of the conventions table is not raised by any function.
- **TC-07 (data unchanged):**
  A snapshot of the row count of the 23 tables taken before and after the four test files is identical.
- **TC-08 (tests on imported data):**
  With the database after one GeoJSON import, the tests gave **12 PASS, 1 FAIL and 1 `ORA-06502`**. `test-fn_get_shops_by_level.sql` expects exactly `Continente,FNAC,Worten` on level 0 and no shops on level -2. After the import level -2 has 1 shop (`FAIL`), and level 0 has 121 rows, so the text variable `v_names VARCHAR2(400)` overflows with `ORA-06502`. That block ends with the error and prints neither `PASS` nor `FAIL`, so only 13 result lines appear. The readme says to run the tests after `02` and `03`, so this follows the instructions, but a reader who looks only for `FAIL` would miss the second problem (QA-01).
- **TC-10 and TC-11 (DAO helper and Mockito):**
  `PlsqlDaoTest` 7, `JdbcLevelDaoTest` 3, `JdbcShopDaoTest` 3, `JdbcShoppingImportDaoTest` 4: **17 tests, 0 failures**, the same numbers as the readme. `PlsqlDaoTest` verifies that the result set, statement and connection are closed in the list and error cases, and that the connection is closed in both transaction cases. For `callForInt` and `callForString` the success case does not verify the closing (QA-06).
- **TC-12 and TC-13 (build):**
  Without the `DB_` variables: BUILD SUCCESS, **297 tests, 0 failures, 10 skipped**. With the variables: BUILD SUCCESS, 297 tests, 0 failures, 9 skipped. The 9 skipped tests are in the `indoor` package of USEI06 (8 in the feature tree tests and 1 in the map reader tests), skipped by their authors; the tenth, without the variables, is the `MainTest` of `app-two`, which needs Oracle. None belongs to NFR08. The build prints the Mockito warning about a dynamically loaded Java agent, described in the readme.
- **TC-14 (same behaviour):**
  After one import, the old queries of the DAOs and the functions return the same number of rows and the same rows, in the same order, for the levels -2 (1 row), 0 (121), 1 (73) and 99 (0). The list of levels is the same (`-2:Level -2`, `0:Ground floor`, `1:First floor`).
- **TC-15 (GeoJSON import on Oracle):**
  `Imported 3 level(s) and 192 store area(s).`, with 1, 115 and 72 stores on levels -2, 0 and 1 and the same 5 vacant shops reported. Counts: `SHOPPING_LEVEL` 3, `SHOP` 189 (186 with merchant 0), `AREA` 198, `VERTEX` 1,401, `AREA_TYPE` 47, the same as measured for NFR06 before the migration. No vertex without area, no imported area without vertices, vertex sequences from 1.
- **TC-16 (Shopping app):**
  The three levels are listed and level 0 shows 121 shop lines, the same as the function returns. Shops with several areas appear once per area, as before (limitation of NFR06).
- **TC-17 (failed import):**
  `saveShop(1, "QA Rollback Shop", "qa-rollback-type", 0, ...)` with latitude 100 in the second corner raised `DaoException: Could not save shop QA Rollback Shop`, cause `ORA-20004: Invalid vertex: ...`. Afterwards the shop and the type did not exist and `AREA`, `VERTEX` and `SHOP` had the same counts as before, so the function that creates the area, which had already run, was rolled back with the rest. The Mockito tests cannot show this.
- **Extra check of the vertices:** a vertex with a sequence number that the area already has gives `ORA-00001: unique constraint (SHOPROBOT.VERTEX) violated`, and nothing is saved. This is correct, but it is not one of the codes of the conventions and no test covers it (QA-05).

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **QA-01** | The anonymous-block tests only work on the base data. After a GeoJSON import, `database/tests/test-fn_get_shops_by_level.sql` gives one `FAIL` (level -2 has a shop) and one `ORA-06502` (`v_names VARCHAR2(400)` is too small for 121 names); the second block has no `EXCEPTION` part, so it prints neither `PASS` nor `FAIL`. Suggestions: count the rows and compare the names only when there are few, add an `EXCEPTION` part that prints `FAIL`, and write in the readme that `02` and `03` must be run before the tests. | Medium | P2 | Open | — | — |
| **QA-02** | The code `-20001` ("the level does not exist") of the conventions table in `doc/NFR08/readme.md` is not raised by any function; an unknown level gives an empty list, and that is what the test of `fn_get_shops_by_level` expects. Suggestion: remove the code from the table or mark it as reserved. | Low | P3 | Open | — | — |
| **QA-03** | `database/04-functions.sql` has `WHENEVER SQLERROR EXIT FAILURE ROLLBACK`, but SQL\*Plus does not treat a PL/SQL compilation error as an SQL error, and `SHOW ERRORS` without a name lists only the errors of the last function. **Verified on Oracle (TC-19):** with a compilation error in a function that is not the last one, the script did not stop, printed `No errors.`, ended with exit code 0 and left the function `INVALID`; only the line `Warning: Function created with compilation errors.` showed it. Suggestion: at the end of the script, query `user_errors` (or count the `INVALID` functions) and stop with an error if there is any; or run `SHOW ERRORS FUNCTION <name>` after each file. | Medium | P2 | Open | — | — |
| **QA-04** | `database/functions/fn_get_shops_by_level.sql` has no comment on the first line, unlike the other three. In commit `71e0cd6` the header comments of `database/02-schema.sql` and `database/03-base-data.sql` were also shortened, and the warning that `02-schema.sql` removes all the tables and their data is no longer in the file. Suggestion: put the comment and the warning back. | Low | P3 | Open | — | — |
| **QA-05** | Gaps in the anonymous-block tests: `fn_import_shop_area` is tested for `-20002` only with a blank shop name (not a missing location, level or type); `fn_add_vertex` with a sequence number that already exists gives a plain `ORA-00001` (see the extra check), not documented and not tested; `fn_get_levels` has no test of an empty table. | Low | P3 | Open | — | — |
| **QA-06** | `PlsqlDaoTest` does not verify that the connection and the statement are closed in the success case of `callForInt` and `callForString`; it does for `callForList`, for the errors and for the transactions. The code uses try-with-resources, so the risk is low. | Low | P3 | Open | — | — |
| **QA-07** | The importer still shows only `could not be saved in the database.` (`ShoppingImporter.java`, as in QA-03 of NFR06). Since NFR08 the cause is useful (`ORA-20004: Invalid vertex: ...`, kept in `DaoException`), but the message of the DAO and the line of the importer do not show it. Not caused by NFR08; open since NFR06. | Low | P3 | Open | — | — |
| **QA-08** | In `doc/NFR08/readme.md`, AC1 and "`doc/NFR08/readme.md` complete" are not ticked although the conventions are written, and the status is already "Done". The DoD item "Verified by someone other than the author" is the one closed by this review. | Low | P3 | Open | — | — |

**Known limitations:** see "Known Limitations" in [readme.md](./readme.md). Not re-tested: the repeated import (it duplicates areas, from NFR06) and the Mockito warning on Java 21.

**Not verified:** the text of the issues #199 and #217 (this review used the acceptance criteria and the definition of done of the readme); that the anonymous-block tests detect a wrong function (no function was changed to see them fail); the behaviour on a second computer; the ids with two imports at the same time (`MAX + 1`, as in Sprint 1).

---

## 🤖 Unit Tests

- **Related App:** JavaApp (`shared-library`, `app-one`, `app-two`)
- **Related Code:** `PlsqlDao`, `JdbcLevelDao`, `JdbcShopDao`, `JdbcShoppingImportDao`, `database/functions/`, `database/04-functions.sql`
- **Automated Tests:** `PlsqlDaoTest` (7), `JdbcLevelDaoTest` (3), `JdbcShopDaoTest` (3), `JdbcShoppingImportDaoTest` (4); anonymous blocks in `database/tests/` (14)
- **Execution:** `mvn clean verify`, and the four `@database/tests/test-fn_*.sql` files
- **Author result (readme):** 17 Java tests and 14 anonymous blocks, all passing
- **QA result:** 17 Java tests, 0 failures (297 in the whole build, 0 failures, 9 or 10 skipped, none of NFR08); 14 PASS and 0 FAIL on the base data, 12 PASS, 1 FAIL and 1 `ORA-06502` on the imported data (QA-01)

---

## 📊 Summary & QA Sign-Off

### Execution Results
- **Total Executed:** 19
- **Passed:** 17 (3 of them with remarks)
- **Failed:** 2 (TC-08, tests on the imported data, QA-01; TC-19, compilation error not reported by the installer, QA-03)
- **Blocked:** 0

### Criteria

| Criterion | Verdict |
| :--- | :--- |
| Functions only, no stored procedures | 🟢 Met (TC-01) |
| No Oracle collections and no records | 🟢 Met (TC-02) |
| Functions never commit, errors with the agreed codes | 🟢 Met (TC-03, TC-06); `-20001` never raised (QA-02) |
| One anonymous-block test per function | 🟢 Met (TC-05, TC-06); gaps in QA-05 |
| The DAO opens, calls and closes the connection | 🟢 Met (TC-09, TC-10) |
| Mockito unit tests, in the build, no Oracle needed | 🟢 Met (TC-11, TC-12) |
| Sprint 1 behaviour (levels, shops, GeoJSON import) unchanged | 🟢 Met (TC-14 to TC-17) |
| Conventions written in the readme (AC1) | 🟡 Written; boxes not ticked (QA-08) |

### Code Review

- [x] No stored procedure, collection or record in `database/`
- [x] No `COMMIT` inside a function; the Java side controls the transaction
- [x] The three DAOs have no SQL and no JDBC of their own
- [x] `mvn clean verify` green with and without the `DB_` variables
- [x] No failing tests in `main`
- [ ] Anonymous-block tests independent of the state of the data (QA-01)
- [ ] Installer script reports a compilation error of a function (QA-03)

### Final QA Recommendation

> 🟢 **Approved with remarks:** every criterion of NFR08 is met. The functions have no procedure, collection, record or commit, the 14 anonymous blocks pass and leave the data unchanged, the Java side passes its 17 Mockito tests without Oracle, and the Sprint 1 features give the same results on Oracle XE as before the migration (same rows, same import counts, and a failed import saves nothing). The remarks do not break any criterion. QA-01 and QA-03 should be fixed first: the SQL tests fail on a database that already has the imported data and one of the failures leaves no `FAIL` line (QA-01), and the installer script ends with `No errors.` and exit code 0 even when a function did not compile (QA-03).

- [ ] **QA Sign-off Approved**
- **Signed By:** João Teixeira 
- **Date:** —
