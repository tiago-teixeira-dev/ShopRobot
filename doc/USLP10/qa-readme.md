# 🧪 QA & Test Documentation: [USLP10] Customer registration and identification by email

* **User Story Reference:** [USLP10: Customer registration and identification by email](./readme.md) (sub-issues #143 to #149; QA #148)
* **Author (DEV):** Tiago Teixeira
* **QA Lead / Owner:** Gonçalo Leite
* **Target Environment:** Local Oracle XE 21c (NFR06), `SHOPROBOT` schema with `02-schema.sql`, `03-base-data.sql` and `04-functions.sql`
* **QA Status:** ⏳ **PENDING.** Prepared by the DEV with the scope, the commands and the test matrix. Execution, findings and sign-off are up to the QA owner.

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

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC4) | Identification before the menu | Functional | App running | 1. Open the app | The email is asked before any menu option | ⏳ To run | — | — |
| **TC-02** (AC3) | Registered email | Functional | TC-01 | 1. Enter `c0102@test.invalid` | "Welcome, C0102 (c0102@test.invalid)." and the menu opens | ⏳ To run | — | — |
| **TC-03** (AC3, D2) | Email with capitals and spaces | Functional | TC-01 | 1. Enter ` C0102@Test.Invalid ` | Same customer as TC-02 | ⏳ To run | — | — |
| **TC-04** (AC4) | Unknown email offers the registration | Functional | TC-01 | 1. Enter `ana@mail.com` | "Email not registered. Do you want to register? (y/n)" | ⏳ To run | — | — |
| **TC-05** (AC2, AC3) | Registration | Functional | TC-04 | 1. `y` 2. `Ana` 3. `Silva` | "Welcome, Ana Silva (ana@mail.com)."; menu opens; row `C0176` in `CUSTOMER` | ⏳ To run | — | — |
| **TC-06** (AC3) | Identified again after closing | Functional | TC-05 | 1. Exit 2. Open the app 3. Enter `ana@mail.com` | Identified at once, no new registration | ⏳ To run | — | — |
| **TC-07** (AC2) | Missing first name | Functional | TC-04 | 1. `y` 2. Enter (empty) 3. `Silva` | "First name is required."; nothing saved; back to the email | ⏳ To run | — | — |
| **TC-08** (AC2) | Last name with only spaces | Functional | TC-04 | 1. `y` 2. `Ana` 3. `   ` | "Last name is required."; nothing saved; back to the email | ⏳ To run | — | — |
| **TC-09** (AC1) | Email already registered | Unit / PL/SQL | — | 1. `CustomerServiceTest` 2. `test-fn_register_customer.sql` | "This email is already registered."; `-20005`; nothing saved | ⏳ To run | — | — |
| **TC-10** | Invalid email | Functional | TC-01 | 1. Enter `ana.mail.com` 2. Enter `ana@mail.` | "Invalid email." both times; the email is asked again | ⏳ To run | — | — |
| **TC-11** (AC4) | Refuses to register | Functional | TC-04 | 1. `n` | Back to the email; no menu | ⏳ To run | — | — |
| **TC-12** | Enter without an email | Functional | TC-01 | 1. Press Enter | The app closes without the menu | ⏳ To run | — | — |
| **TC-13** | Database not available | Functional | Oracle XE stopped, or `DB_` variables missing | 1. Open the app 2. Enter an email if asked | "Error: ..." and "The application will close."; no menu | ⏳ To run | — | — |
| **TC-14** (D9) | Feature flag off | Functional | — | 1. Run with `-Dfeature.registerCustomer=false` | The menu opens at once, as in Sprint 1 | ⏳ To run | — | — |
| **TC-15** (NFR10) | Anonymous-block tests | PL/SQL | Scripts run | 1. Run the two test scripts | 6 `PASS`, no `FAIL` | ⏳ To run | — | — |
| **TC-16** | Unit tests | Automated | — | 1. `mvn clean verify` | BUILD SUCCESS, 0 failures | ⏳ To run | — | — |

### Execution Log

> To fill by the QA owner, one entry per TC.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| — | To fill by the QA owner | | | | | |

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
* **QA result:** to fill by the QA owner

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** —
* **Passed:** —
* **Failed:** —
* **Blocked:** —

### Code Review

* [ ] Javadoc on classes and methods
* [ ] DAO pattern and PL/SQL API only: no SQL in Java, no procedures, collections or records (NFR08, NFR09)
* [ ] No `COMMIT` inside the functions
* [ ] No business rules in the UI: it only prints the message of the exception
* [ ] Unit tests isolate the database (NFR11)
* [ ] Feature flag works
* [ ] No failing tests in `main`

### Final QA Recommendation

> To fill by the QA owner.

* [ ] **QA Sign-off Approved**
* **Signed By:**
* **Date:**