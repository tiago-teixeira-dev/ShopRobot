# 🧪 QA & Test Documentation: [USLP10] Customer registration and identification by email

* **User Story Reference:** [USLP10: Customer registration and identification by email](./readme.md) (sub-issues #143 to #149; QA #148)
* **Author (DEV):** Tiago Teixeira
* **QA Lead / Owner:** Gonçalo Leite
* **Target Environment:** macOS, JDK 21, local Oracle XE 21c in Docker (`gvenzl/oracle-xe:21-slim`, NFR06), `SHOPROBOT` schema with `02-schema.sql`, `03-base-data.sql` and `04-functions.sql`
* **Build / Release Version:** Sprint 2, `main` at commit `7b751a2`
* **QA Status:** 🟡 **PASS WITH REMARKS.** The four acceptance criteria are met: 16 test cases run, 16 passed. The remarks are about the labels of the tests, a database error message that hides its cause, the layout of the two functions and one anonymous-block test that depends on the state of the database.

---

## 🎯 QA Strategy & Scope

### In-Scope
* Unique email: a registered email cannot be registered again (AC1).
* First and last name required at registration (AC2).
* Customer identified by the email in the Shopping application (AC3).
* Identification before any menu option, with registration offered for an unknown email (AC4, §7.1.2).
* Email normalisation (trim, lower case) and format validation (D2, assumptions of the readme).
* PL/SQL functions `fn_find_customer_by_email` and `fn_register_customer`, with their anonymous-block tests (NFR08, NFR10).
* Feature flag `feature.registerCustomer` (D9).
* Unit tests isolated from the database with Mockito or a fake DAO (NFR11).

### Out-of-Scope
* The cart of USLP11 and USLP12 (only the `customer` field kept for them).
* Two registrations at the same time (known limitation of the readme).
* Authentication: there is no password (D1).

---

## 🛠️ Test Environment & Setup

* **Database:** Oracle XE running, `DB_URL`, `DB_USER` and `DB_PASSWORD` set (see `doc/NFR06/setup-guide.md`).
* **Scripts**, connected as SHOPROBOT, from the repository folder:
  ```
  @database/02-schema.sql
  @database/03-base-data.sql
  @database/04-functions.sql
  @database/tests/test-fn_find_customer_by_email.sql
  @database/tests/test-fn_register_customer.sql
  ```
* **Build and tests**, from the `JavaApp` folder: `mvn clean verify`
* **Run the app**, from the `JavaApp` folder: run `com.example.appone.Main` (with the `DB_` variables set).
* **Test data:** base data of `03-base-data.sql` (registered customers, for example `c0102@test.invalid`; highest id `C0175`).

### How the review was run (2026-11-16)

* **Database:** the schema, base data and functions were created on 2026-11-16 with the three scripts (4 customers, highest id `C0175`). The two functions are `VALID` in the `SHOPROBOT` schema.
* **Anonymous-block tests (TC-15):** run from SQL\*Plus inside the container, connected as SYSDBA with `ALTER SESSION SET CONTAINER = XEPDB1` and `ALTER SESSION SET CURRENT_SCHEMA = SHOPROBOT`, so the functions and tables of SHOPROBOT are the ones used. The number of customers was checked before and after (4 and 4).
* **Build (TC-16):** `mvn -B clean verify` with JDK 21 and **without** the `DB_` variables, as in the nightly build.
* **Application (TC-01 to TC-14):** `com.example.appone.Main` run from `JavaApp`, one run per test case, with the answers given on the standard input (for example `printf 'ana@mail.com\ny\nAna\nSilva\n0\n' | java ... com.example.appone.Main`). The `CUSTOMER` table was read after the runs.
* **Environment fix before the runs (not a defect):** the first run failed because the password of SHOPROBOT in the QA owner's Oracle XE was not the one of `DB_PASSWORD`. It was set again (`ALTER USER SHOPROBOT IDENTIFIED BY ...`) and the runs were repeated. See QA-02 for the message shown in that case.
* **Clean-up:** the customer created by TC-05 (`C0176`, `ana@mail.com`) was deleted at the end, so the database is back to the base data.
* The commands were run with the help of Claude Code; the results below are the outputs of those runs.

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC4) | Identification before the menu | Functional | App running | 1. Open the app | The email is asked before any menu option | 🟢 PASS | 2026-11-16 | — |
| **TC-02** (AC3) | Registered email | Functional | TC-01 | 1. Enter `c0102@test.invalid` | "Welcome, C0102 (c0102@test.invalid)." and the menu opens | 🟢 PASS | 2026-11-16 | — |
| **TC-03** (AC3, D2) | Email with capitals and spaces | Functional | TC-01 | 1. Enter ` C0102@Test.Invalid ` | Same customer as TC-02 | 🟢 PASS | 2026-11-16 | — |
| **TC-04** (AC4) | Unknown email offers the registration | Functional | TC-01 | 1. Enter `ana@mail.com` | "Email not registered. Do you want to register? (y/n)" | 🟢 PASS | 2026-11-16 | — |
| **TC-05** (AC2, AC3) | Registration | Functional | TC-04 | 1. `y` 2. `Ana` 3. `Silva` | "Welcome, Ana Silva (ana@mail.com)."; menu opens; row `C0176` in `CUSTOMER` | 🟢 PASS | 2026-11-16 | — |
| **TC-06** (AC3) | Identified again after closing | Functional | TC-05 | 1. Exit 2. Open the app 3. Enter `ana@mail.com` | Identified at once, no new registration | 🟢 PASS | 2026-11-16 | — |
| **TC-07** (AC2) | Missing first name | Functional | TC-04 | 1. `y` 2. Enter (empty) 3. `Silva` | "First name is required."; nothing saved; back to the email | 🟢 PASS | 2026-11-16 | — |
| **TC-08** (AC2) | Last name with only spaces | Functional | TC-04 | 1. `y` 2. `Ana` 3. `   ` | "Last name is required."; nothing saved; back to the email | 🟢 PASS | 2026-11-16 | — |
| **TC-09** (AC1) | Email already registered | Unit / PL/SQL | — | 1. `CustomerServiceTest` 2. `test-fn_register_customer.sql` | "This email is already registered."; `-20005`; nothing saved | 🟢 PASS | 2026-11-16 | QA-04 |
| **TC-10** | Invalid email | Functional | TC-01 | 1. Enter `ana.mail.com` 2. Enter `ana@mail.` | "Invalid email." both times; the email is asked again | 🟢 PASS | 2026-11-16 | — |
| **TC-11** (AC4) | Refuses to register | Functional | TC-04 | 1. `n` | Back to the email; no menu | 🟢 PASS | 2026-11-16 | — |
| **TC-12** | Enter without an email | Functional | TC-01 | 1. Press Enter | The app closes without the menu | 🟢 PASS | 2026-11-16 | — |
| **TC-13** | Database not available | Functional | Oracle XE stopped, or `DB_` variables missing | 1. Open the app 2. Enter an email if asked | "Error: ..." and "The application will close."; no menu | 🟢 PASS | 2026-11-16 | QA-02, QA-06 |
| **TC-14** (D9) | Feature flag off | Functional | — | 1. Run with `-Dfeature.registerCustomer=false` | The menu opens at once, as in Sprint 1 | 🟢 PASS | 2026-11-16 | — |
| **TC-15** (NFR10) | Anonymous-block tests | PL/SQL | Scripts run | 1. Run the two test scripts | 6 `PASS`, no `FAIL` | 🟢 PASS | 2026-11-16 | QA-07 |
| **TC-16** | Unit tests | Automated | — | 1. `mvn clean verify` | BUILD SUCCESS, 0 failures | 🟢 PASS | 2026-11-16 | QA-01 |

### Execution Log

* **TC-01 (AC4):** after the banner the first thing printed is `Email (Enter to exit):`. No menu option is shown before the email (also seen in TC-07 to TC-13).
* **TC-02 (AC3):** `c0102@test.invalid` printed `Welcome, C0102 (c0102@test.invalid).` and the main menu (`1. View Stores`, `2. Place Order`, `0. Exit`). The name is `C0102` because the customers of the base data have their id as name (QA-05).
* **TC-03 (AC3, D2):** ` C0102@Test.Invalid ` printed the same `Welcome, C0102 (c0102@test.invalid).`: the email is trimmed and put in lower case before the search.
* **TC-04 and TC-05 (AC2, AC3, AC4):** `ana@mail.com` printed `Email not registered. Do you want to register? (y/n)`; after `y`, `Ana` and `Silva`, `Welcome, Ana Silva (ana@mail.com).` and the menu. `CUSTOMER` then had the row `C0176`, `ana@mail.com`, `Ana Silva` (the highest id of the base data is `C0175`).
* **TC-06 (AC3):** in a new run of the application, `ana@mail.com` printed `Welcome, Ana Silva (ana@mail.com).` at once, with no question about the registration. `CUSTOMER` still had one row for that email.
* **TC-07 (AC2):** `maria@mail.com`, `y`, empty first name, `Silva` printed `First name is required.` and asked the email again; Enter closed the application. No row for `maria@mail.com`.
* **TC-08 (AC2):** `maria@mail.com`, `y`, `Maria`, three spaces printed `Last name is required.` and asked the email again. No row for `maria@mail.com`.
* **TC-09 (AC1):** in the application a registered email is identified (TC-06), so the registration is not offered and the message of AC1 cannot appear there (QA-04). AC1 is covered by `CustomerServiceTest.registerRefusesAnEmailAlreadyRegistered` and `JdbcCustomerDaoTest.registerWithEmailAlreadyRegisteredThrowsClearMessage` (TC-16), and by `test-fn_register_customer.sql`: `PASS fn_register_customer: email already registered gives -20005` (TC-15).
* **TC-10:** `ana.mail.com` and `ana@mail.` both printed `Invalid email.` and the email was asked again.
* **TC-11 (AC4):** `maria@mail.com` and `n` went back to `Email (Enter to exit):` with no menu; Enter closed the application.
* **TC-12:** Enter without an email printed `Thank you for using ShopRobot. See you soon!` and closed, with no menu.
* **TC-13:** with the `DB_` variables removed, the application printed `Error: DB_URL is not set. See doc/NFR06/setup-guide.md.` and `The application will close.`, before asking the email, and closed with no menu. The variant with Oracle XE stopped was not run (QA-06). With a wrong password, seen while preparing the environment, the message was `Error: Error calling fn_find_customer_by_email` (QA-02).
* **TC-14 (D9):** with `-Dfeature.registerCustomer=false` the main menu opened at once, with no email.
* **TC-15 (NFR10):** `fn_find_customer_by_email` and `fn_register_customer` are `VALID`. The two scripts printed 6 `PASS` and no `FAIL`: registered email returns `C0102`, unknown email returns no rows, missing email gives `-20002`; new customer saved as `C0176`, email already registered gives `-20005`, missing name gives `-20002`. The `CUSTOMER` table had 4 rows before and after. Run again with the customer of TC-05 in the table, the first block of `test-fn_register_customer.sql` stopped with `ORA-20005: The email ana@mail.com is already registered.` instead of printing `PASS` or `FAIL` (QA-07); after deleting that customer, the 3 blocks printed `PASS` again.
* **TC-16:** `mvn -B clean verify` (JDK 21, no `DB_` variables) ended with `BUILD SUCCESS` and no failures: `CustomerTest` 11, `CustomerServiceTest` 7, `JdbcCustomerDaoTest` 6, `IdentificationUITest` 7, `appone.MainTest` 1. The numbers are the ones of the readme.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **QA-01** | The `AC1`/`AC2` prefixes of the test names do not match the acceptance criteria of the readme. `CustomerServiceTest.AC1_identifyReturnsTheRegisteredCustomer`, `AC1_identifyReturnsEmptyWhenTheEmailIsNotRegistered` and `IdentificationUITest.AC1_registeredEmailIsWelcomed` test the identification (AC3); `AC2_registerSavesTheCustomerAndReturnsItWithTheId` and `AC2_newEmailIsRegistered` test the registration (AC2, AC4); the tests of AC1 (unique email), `registerRefusesAnEmailAlreadyRegistered` and `registerWithEmailAlreadyRegisteredThrowsClearMessage`, have no prefix. The readme says that the prefixes "follow the test files". Suggestion: use the AC numbers of the readme. | Low | P3 | Open | — | — |
| **QA-02** | When the call to the database fails for a reason other than `-20005`, the application shows only `Error: Error calling fn_find_customer_by_email`, without the cause. In the preparation of this review the cause was `ORA-01017: invalid username/password` and it could only be found by calling the DAO directly. Files: `PlsqlDao` (message "Error calling ..."), `IdentificationUI.java:62`. Suggestion: show the message of the cause too (same remark as QA-03 of NFR06). | Low | P3 | Open | — | — |
| **QA-03** | The two functions are not indented after the first `IF`: `END IF;`, `OPEN`, `SELECT`, `INSERT` and `RETURN` start at column 0 (`fn_find_customer_by_email.sql:10-18`, `fn_register_customer.sql:14-32`), unlike the other functions of `database/functions/`. It works; it is only readability. | Low | P4 | Open | — | — |
| **QA-04** | Information, not a defect: in the application a registered email is identified (D7), so the message of AC1 ("This email is already registered.") cannot be reached from the console; it only appears if two registrations of the same email happen at the same time. AC1 is guaranteed by `CustomerService.register`, by `fn_register_customer` (`-20005`) and by the `UNIQUE` constraint of `CUSTOMER.email`, and tested by unit and anonymous-block tests (TC-09). | Info | — | Noted | — | — |
| **QA-05** | Information, not a defect: the customers of the base data have their id as name (`C0102`), so the welcome message is `Welcome, C0102 (c0102@test.invalid).`, as the test matrix expects. | Info | — | Noted | — | — |
| **QA-06** | Information: TC-13 was run with the `DB_` variables missing. The variant with Oracle XE stopped was not run. | Info | — | Noted | — | — |
| **QA-07** | `test-fn_register_customer.sql` depends on the state of the database: its first block registers the fixed email `ana@mail.com` and expects the id `C0176`, and it has no `EXCEPTION` part. With any customer registered after the base data (for example after a manual test of the application), it does not print `FAIL`: it stops with `ORA-20005` (or would print `FAIL` with `C0177`). Suggestion: compute the expected id from `MAX(customer_id)`, use an email that cannot exist (`qa-<timestamp>@test.invalid`) and add an `EXCEPTION` part that prints `FAIL`. | Low | P3 | Open | — | — |

**Known limitations (from the readme):**
* No password: anyone who knows an email is identified as that customer.
* Two registrations at the same time are not handled.
* Ids above `C9999` get more than 4 digits.

---

## 🤖 Unit Tests

* **Related App:** JavaApp (`app-one`, `shared-library`) and `database/`
* **Related Code:** `Customer`, `CustomerService`, `CustomerDao`, `JdbcCustomerDao`, `IdentificationUI`, `ShoppingConsoleUI`, `fn_find_customer_by_email`, `fn_register_customer`
* **Automated Tests:** `CustomerTest` (11), `CustomerServiceTest` (7, Mockito), `JdbcCustomerDaoTest` (6, Mockito), `IdentificationUITest` (7, fake DAO), `MainTest` (1, changed); anonymous blocks: 3 + 3
* **Execution:** `mvn clean verify` and the two test scripts
* **Author result:** all tests passing, 6 `PASS` in the anonymous blocks (2026-11-12)
* **QA result:** `mvn -B clean verify` BUILD SUCCESS with 32 tests of this story and 0 failures; 6 `PASS` and no `FAIL` in the anonymous blocks on the base data (2026-11-16)

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 16
* **Passed:** 16
* **Failed:** 0
* **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Unique email | 🟢 Met (unit and PL/SQL; not reachable from the console) | TC-09, TC-15, TC-16 | QA-04 |
| AC2 - First and last name | 🟢 Met | TC-05, TC-07, TC-08 | — |
| AC3 - Identified by email | 🟢 Met | TC-02, TC-03, TC-05, TC-06 | — |
| AC4 - Identification first | 🟢 Met | TC-01, TC-04, TC-11, TC-12 | — |

### Code Review

* [x] Javadoc on classes and methods
* [x] DAO pattern and PL/SQL API only: no SQL in Java, no procedures, collections or records (NFR08, NFR09)
* [x] No `COMMIT` inside the functions
* [x] No business rules in the UI: it only prints the message of the exception
* [x] Unit tests isolate the database (NFR11)
* [x] Feature flag works (TC-14)
* [x] No failing tests in `main` (TC-16)
* [ ] Test names labelled with the acceptance criteria of the readme (QA-01)
* [ ] Database errors show their cause (QA-02)
* [ ] Layout of the two functions as the others (QA-03)
* [ ] Anonymous-block tests independent of the state of the database (QA-07)

### Final QA Recommendation

> 🟡 **Pass with remarks.** The four acceptance criteria are met. On Oracle XE, the application asks the email before any option, identifies a registered customer whatever the case and the spaces, offers the registration to an unknown email, refuses a missing first or last name without saving anything, saves a new customer as `C0176` and identifies it again in a new run, and closes with a clear message when the database cannot be used. The flag `feature.registerCustomer=false` opens the menu as in Sprint 1. The 32 unit tests and the 6 anonymous-block tests pass. The remarks do not change the behaviour: test labels (QA-01), a database error message without its cause (QA-02), the layout of the two functions (QA-03) and an anonymous-block test that depends on the state of the database (QA-07).

* [ ] **QA Sign-off Approved**
* **Signed By:** Gonçalo Leite
* **Date:** 16-11-2026
