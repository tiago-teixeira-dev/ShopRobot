# 🧪 QA & Test Documentation: [USLP12] View the shopping cart with its totals and delivery estimates

* **User Story Reference:** [USLP12](./readme.md) (issue #116, QA sub-issue #163)
* **Author (DEV):** João Teixeira
* **QA Lead / Owner:** _to fill by the QA (not the author)_
* **Target Environment:** _to fill_
* **Build / Release Version:** _to fill_
* **QA Status:** _to fill_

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

_To fill: database scripts run, variables `DB_URL`, `DB_USER`, `DB_PASSWORD`, the customer used and its cart (the cart is filled with USLP11 or by SQL)._

---

## 🧪 Test Cases

| ID | AC | Steps | Expected result | Result |
| :--- | :--- | :--- | :--- | :--- |
| TC-01 | AC1 | View a cart with several products | Lines, total price, weight and volume of regular and refrigerated products | _to fill_ |
| TC-02 | AC2 | Remove a product (`r` and its code) | The line is gone and the totals are updated | _to fill_ |
| TC-03 | AC3 | Empty the cart (`e`, `y`) | "Your cart is empty." | _to fill_ |
| TC-04 | AC3 | Empty the cart and answer `n` | Nothing changes | _to fill_ |
| TC-05 | AC4 | View a cart | "Robots needed: ..." with regular and refrigerated robots | _to fill_ |
| TC-06 | AC5 | Cart with more than 1 refrigerated robot | "This order cannot be accepted: ..." with the reason | _to fill_ |
| TC-07 | AC5 | Cart that needs more than 3 robots | "This order cannot be accepted: ..." | _to fill_ |
| TC-08 | AC6 | View a cart | Delivery time = 60 + 10 per shop + 5 per level change + 10 | _to fill_ |
| TC-09 | D12 | Run with `-Dfeature.viewCart=false` and choose `4` | "This feature is not available yet." | _to fill_ |

---

## 🐞 Findings & Remarks

_To fill._
