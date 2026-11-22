# 🧪 QA & Test Documentation: [USLP12] View the shopping cart with its totals and delivery estimates

* **User Story Reference:** [USLP12](./readme.md) (issue #116, QA sub-issue #163)
* **Author (DEV):** João Teixeira
* **QA Lead / Owner:** Carlos Pires (#163)
* **Target Environment:** JDK 21; local Oracle XE 21c (NFR06), `SHOPROBOT` schema created from scratch with `02-schema.sql`, `03-base-data.sql` and `04-functions.sql`; Shopping application (app-one) and back-office (app-two) run from IntelliJ
* **Build / Release Version:** Sprint 2, `main` at commit `590cccd`
* **QA Status:** 🟢 **PASSED** (2026-11-22). AC1 to AC6 and the feature flag pass in the application on the local Oracle XE; the 23 anonymous-block tests and the 61 USLP12 unit tests pass. No defects found.

---

## 🎯 QA Strategy & Scope

### In-Scope
* AC1 to AC6 of the readme, in the Shopping application (option `4`, View cart).
* The five PL/SQL functions and their anonymous-block tests (NFR08, NFR10).
* The feature flag `feature.viewCart`.

### Out-of-Scope
* Filling the cart (USLP11) and the checkout (not in Sprint 2).

---

## 🛠️ Test Environment & Setup

* **Database:** in SQL*Plus, connected as SHOPROBOT from the repository folder: `@database/02-schema.sql`, `@database/03-base-data.sql`, `@database/04-functions.sql`, then the six scripts `database/tests/test-fn_add_to_cart.sql`, `test-fn_get_cart_lines.sql`, `test-fn_get_cart_totals.sql`, `test-fn_get_cart_shop_levels.sql`, `test-fn_remove_cart_item.sql` and `test-fn_empty_cart.sql`.
* **Applications:** run from IntelliJ with working directory `JavaApp` and the variables `DB_URL`, `DB_USER` and `DB_PASSWORD` set.
* **Data for the cart:**
  * Back-office option `6`, `Worten`, Enter, Enter: catalogue of Worten imported (16 products shown to customers, price 10 and stock 5).
  * Back-office option `7`, Enter: robot fleet of USLP08 imported (7 robots of 25 kg and 80 l: 5 regular, 2 refrigerated). The estimate uses only this fleet (D3).
  * Shopping application: customer `c0102@test.invalid`; its cart of the base data already holds 1 *Televisor 55* (36 kg, price 0). Products added with option `3` (USLP11).
* **Unit tests:** `mvn verify` from IntelliJ (JDK 21).

---

## 🧪 Test Cases

| ID | AC | Steps | Expected result | Result |
| :--- | :--- | :--- | :--- | :--- |
| TC-01 | AC1 | View a cart with several products | Lines, total price, weight and volume of regular and refrigerated products | 🟢 PASS (2026-11-22): cart with 2 *Livros*, 1 *Queijo* and 2 *Iogurtes*: `Worten (level 0)`, one line per product with code, quantity, unit price and total; `Total price: 50.00 EUR`, `Regular products: 12.8 kg, 20.0 l`, `Refrigerated products: 2.4 kg, 3.8 l` |
| TC-02 | AC2 | Remove a product (`r` and its code) | The line is gone and the totals are updated | 🟢 PASS (2026-11-22): `r`, `1` removed the *Televisor 55*: `Product removed.`; regular products from 48.8 kg, 300.0 l to 12.8 kg, 20.0 l |
| TC-03 | AC3 | Empty the cart (`e`, `y`) | "Your cart is empty." | 🟢 PASS (2026-11-22): `Empty the whole cart? (y/n) y` gives `Your cart is empty.` |
| TC-04 | AC3 | Empty the cart and answer `n` | Nothing changes | 🟢 PASS (2026-11-22): `n` gives `The cart was not changed.` and the same 4 lines and totals |
| TC-05 | AC4 | View a cart | "Robots needed: ..." with regular and refrigerated robots | 🟢 PASS (2026-11-22): `Robots needed: 2 (1 regular, 1 refrigerated)` and `This order can be accepted.` |
| TC-06 | AC5 | Cart with more than 1 refrigerated robot | "This order cannot be accepted: ..." with the reason | 🟢 PASS (2026-11-22): with 5 *Peixe fresco* (refrigerated 29.4 kg): `Robots needed: 3 (1 regular, 2 refrigerated)`, `This order cannot be accepted: it needs 2 refrigerated robots (the maximum is 1).` |
| TC-07 | AC5 | Cart that needs more than 3 robots | "This order cannot be accepted: ..." | 🟢 PASS (2026-11-22): 5 *Pack de agua* and 5 *Conjunto de panelas* (105.0 kg, 190.0 l): `Robots needed: 5 (5 regular, 0 refrigerated)`, `This order cannot be accepted: it needs 5 robots (the maximum is 3).` |
| TC-08 | AC6 | View a cart | Delivery time = 60 + 10 per shop + 5 per level change + 10 | 🟢 PASS (2026-11-22): one shop on one level: `Estimated delivery time: 80 minutes (1 h 20 min)` = 60 + 10 + 0 + 10 |
| TC-09 | D12 | Run with `-Dfeature.viewCart=false` and choose `4` | "This feature is not available yet." | 🟢 PASS (2026-11-22): `This feature is not available yet.` |

---

## 🐞 Findings & Remarks

No defects found.

---

## 🤖 Unit Tests

* **PL/SQL (NFR10):** 23 `PASS` and no `FAIL` on the local Oracle XE (2026-11-22): `fn_add_to_cart` 7, `fn_get_cart_lines` 4, `fn_get_cart_totals` 3, `fn_get_cart_shop_levels` 3, `fn_remove_cart_item` 3, `fn_empty_cart` 3; every script ends with `ROLLBACK`.
* **Java:** `mvn verify` (2026-11-22, JDK 21): `RobotEstimatorTest` 18/18, `CartUITest` 16/16, `JdbcCartDaoTest` 8/8 (Mockito), `CartServiceTest` 8/8, `DeliveryTimeRulesTest` 7/7, `ShoppingConsoleUITest` 4/4; no USLP12 test disabled. The only failure of the build, `BackOfficeConsoleUITest.option10SearchesTheLoadedMap`, is from USEI07 and happens only on this machine (the IntelliJ Maven run uses `-Dfile.encoding=IBM850`).

---

## 📊 Summary & QA Sign-Off

* **Total Executed:** 9
* **Passed:** 9
* **Failed:** 0
* **Blocked:** 0

| AC | Verdict | Test cases |
| :--- | :--- | :--- |
| AC1 - Contents and totals | 🟢 Pass | TC-01 |
| AC2 - Remove an item | 🟢 Pass | TC-02 |
| AC3 - Empty the cart | 🟢 Pass | TC-03, TC-04 |
| AC4 - Number of robots | 🟢 Pass | TC-05 |
| AC5 - Order not accepted | 🟢 Pass | TC-06, TC-07 |
| AC6 - Delivery time | 🟢 Pass | TC-08 |

### Final QA Recommendation

> 🟢 **Pass.** The cart shows its lines and totals, removes a product and empties with confirmation, estimates the regular and refrigerated robots from the USLP08 fleet, refuses the orders that need more than 3 robots or more than 1 refrigerated robot, and gives the delivery time of AC6. The PL/SQL API and the unit tests pass. Approved for release.

* [x] **QA Sign-off Approved**
* **Signed By:** Carlos Pires
* **Date:** 2026-11-22
