# 🧪 QA & Test Documentation: [USLP16] Check out the shopping cart for delivery at a chosen time

* **User Story Reference:** [USLP16: Check out the shopping cart for delivery at a chosen time](./readme.md) (issue #324, sub-issues #325 to #331; QA #332)
* **Author (DEV):** Carlos Pires
* **QA Lead / Owner:** João Teixeira
* **Target Environment:** JDK 21, `DB_URL` empty (H2 / fakes / Mockito). The Oracle scripts (`database/tests/test-fn_*.sql`) and the app against Oracle were not run by the QA.
* **Build / Release Version:** Sprint 3, `main` at `3ef42fa`, tested on 2026-12-12 with JDK 21
* **QA Status:** 🟢 **PASS WITH REMARKS** (2026-12-13). AC1 to AC9 pass in the Java unit tests (fakes and Mockito); the three PL/SQL test scripts and the whole flow against Oracle were not run by the QA (remark QA-R1).

---

## 🎯 QA Strategy & Scope

### In-Scope
* Identified customer (AC1), stock (AC2), number of robots (AC3), delivery location (AC4), estimate (AC5), delivery time (AC6), free robots (AC7), confirmation (AC8), email (AC9).
* Feature flag `feature.checkout` (D1); PL/SQL functions only through `PlsqlDao`, no `COMMIT` in the functions.

### Out-of-Scope
* The cart (USLP12) and the delivery spot (USLP13): their own QA.

---

## 🛠️ Test Environment & Setup

* **Build and unit tests**, from `JavaApp`, JDK 21, `DB_URL` empty: `mvn -B clean verify`
* **Oracle** (for the QA owner): `@database/04-functions.sql`, then `@database/tests/test-fn_get_stock_problems.sql`, `@database/tests/test-fn_count_free_robots.sql`, `@database/tests/test-fn_create_order.sql`.

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1) | Checkout without a customer | Unit | — | `ShoppingConsoleUITest` (option 2 without customer), `CheckoutServiceTest` | Asked to identify first | 🟢 | 2026-12-12 | — |
| **TC-02** (AC2) | Product without stock | Unit | — | `CheckoutUITest`, `CheckoutServiceTest` | Product named, no order | 🟢 | 2026-12-12 | — |
| **TC-03** (AC3) | More than 3 robots or 2 refrigerated | Unit | — | `CheckoutServiceTest` | Order refused | 🟢 | 2026-12-12 | — |
| **TC-04** (AC4, AC5) | Spot and estimate | Unit | — | `CheckoutServiceTest`, `CheckoutRulesTest` | Spot is the location; 60 + 10/shop + 5/level change + 10 | 🟢 | 2026-12-12 | — |
| **TC-05** (AC6) | Time sooner than the estimate | Unit | — | `CheckoutUITest`, `CheckoutRulesTest` | Refused, asked again | 🟢 | 2026-12-12 | — |
| **TC-06** (AC7) | Not enough free robots | Unit | — | `CheckoutUITest`, `CheckoutServiceTest` | Told so, no order | 🟢 | 2026-12-12 | — |
| **TC-07** (AC8) | Confirmation message and tolerance | Unit | — | `CheckoutUITest`, `PlacedOrderTest` | Order number, verification, −5/+10 min (also across midnight) | 🟢 | 2026-12-12 | — |
| **TC-08** (AC9) | Email | Unit | — | `CheckoutServiceTest`, `FileEmailSenderTest` | Email written to the outbox | 🟢 | 2026-12-12 | — |
| **TC-09** | DAO calls | Unit (Mockito) | — | `JdbcOrderDaoTest` | 3 calls, ORA-20006 message | 🟢 | 2026-12-12 | — |
| **TC-10** (D1) | Feature flag off | Unit | — | `ShoppingConsoleUITest` (flag off) | "This feature is not available yet." | 🟢 | 2026-12-12 | — |
| **TC-11** (AC2, AC7, AC8) | PL/SQL functions | SQL | Oracle | The 3 `test-fn_*.sql` scripts | 4 + 3 + 4 `PASS` | ⏳ | — | — |
| **TC-12** (AC1 to AC9) | Whole checkout against Oracle | Functional | Oracle, robots in a station | `mvn -q -pl app-one exec:java` with `DB_URL` set, option 2 | Order created, email in the outbox | ⏳ | — | — |
| **TC-13** | Full build | Regression | — | `mvn -B clean verify` | BUILD SUCCESS, 0 failures | 🟢 | 2026-12-12 | — |
| **TC-14** | Data access and PL/SQL | Code Review | — | Read `JdbcOrderDao` and the 3 functions | `JdbcOrderDao extends PlsqlDao`; `COMMIT` only in comments ("No COMMIT") | 🟢 | 2026-12-12 | — |

### Execution Log

* **TC-01..10, TC-13:** `mvn -B clean verify` (JDK 21, `DB_URL` empty): BUILD SUCCESS; `shared-library` 881 tests, `app-one` 69, `app-two` 176 (1 skipped), `app-three` 56; 0 failures. `CheckoutUITest` 14, `ShoppingConsoleUITest` 6, `CheckoutRulesTest` 8, `CheckoutServiceTest` 16, `PlacedOrderTest` 2, `FileEmailSenderTest` 2, `JdbcOrderDaoTest` 8, all pass
* **TC-14:** `JdbcOrderDao extends PlsqlDao` (`JavaApp/shared-library/src/main/java/com/example/dao/JdbcOrderDao.java:18`); `grep -i commit` in `fn_get_stock_problems.sql`, `fn_count_free_robots.sql`, `fn_create_order.sql` finds only the header comment "No COMMIT".
* **TC-11, TC-12:** ⏳ not run by the QA (Oracle needed). Accepted as a remark (QA-R1): the functions are covered on the Java side by `JdbcOrderDaoTest` (Mockito) and the scripts are left for the group review.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| — | No defect found in the tests run. | — | — | — | — | — |

**Known limitations (from the readme):**
* Until USLP15 is done, the robots imported by USLP08 have no station, so every checkout against Oracle stops at AC7 unless the robots are put in a station by hand.

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 12 of 14
* **Passed:** 12
* **Failed:** 0
* **Blocked:** 2 (TC-11, TC-12: Oracle)

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Identified customer | 🟢 | TC-01 | |
| AC2 - Stock | 🟢 (Java) / ⏳ (SQL) | TC-02, TC-11 | |
| AC3 - Number of robots | 🟢 | TC-03 | |
| AC4 - Delivery location | 🟢 | TC-04 | |
| AC5 - Estimated delivery time | 🟢 | TC-04 | |
| AC6 - Delivery time chosen | 🟢 | TC-05 | |
| AC7 - Free robots | 🟢 (Java) / ⏳ (SQL) | TC-06, TC-11 | |
| AC8 - Order confirmed | 🟢 (Java) / ⏳ (SQL) | TC-07, TC-11 | |
| AC9 - Email | 🟢 | TC-08 | |

### Code Review

* [x] No business rules in the UI (rules in `CheckoutService` / `CheckoutRules`)
* [x] Feature flag works (TC-10)
* [x] No failing tests in `main` (TC-13)
* [ ] PL/SQL tests run in Oracle (TC-11)

### Final QA Recommendation

> AC1 to AC9 are met in the Java unit tests. Verdict: 🟢 PASS WITH REMARKS. QA-R1: the three PL/SQL test scripts and one checkout against Oracle (TC-11, TC-12) were not run by the QA; to confirm in the group review.

* [x] **QA Sign-off Approved**
* **Signed By:** João Teixeira
* **Date:** 2026-12-13
