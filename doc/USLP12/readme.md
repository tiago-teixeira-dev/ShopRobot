# [USLP12] View the shopping cart with its totals and delivery estimates

- **Priority:** P1
- **Story Points:** Size L (~20h DEV + 2h QA)
- **Issue:** #116 (sub-issues #157 to #163)
- **Module / Component:** Shopping application / `app-one`, `shared-library`, `database/`
- **Status:** To Do

---

## 👤 User Story Description

**As a** Customer,
**I want to** see what is in my shopping cart, remove items or empty it, and see its totals and delivery estimates,
**So that** I know if my order can be delivered and how long it will take.

The cart is filled in USLP11. Here the identified customer opens it from the Shopping menu and sees every line (shop, product, quantity, price), the total price, and the weight and volume of the refrigerated and of the non-refrigerated products. The customer can remove a product or empty the cart. The application also estimates how many robots the order needs (and says when the order cannot be accepted) and how long the delivery takes.

**Source:** Project statement V2f, §7.1.2, USLP12.

---

## 🚦 Definition of Ready (DoR)

- [x] **Clear User Story:** *As a / I want to / So that* format, persona Customer.
- [x] **Acceptance Criteria Defined:** AC1 to AC6, copied from the issue #116.
- [x] **Dependencies Identified:** USLP08 (fleet, done), USLP10 (identified customer, done), USLP11 (fills the cart, in progress; see *Contract with USLP11*).
- [x] **Inputs/Outputs Mapped:** see the sections below.
- [x] **Estimation Complete:** Size L, sub-issues #157 to #163 (22h).
- [x] **Small & Actionable:** the work is split in 6 steps; steps 1 to 4 need neither USLP11 code nor the menu.
- [ ] **Forum answers FQ6 to FQ9 recorded:** no answer yet (checked 2026-11-13). Check the LAPR3 forum and `doc/USBD01/requirements.md` before Step 2. Until then the decisions D3 to D9 hold. If an answer changes one of them, change this readme and the code in the same PR.

---

## 💬 Customer Specifications & Clarifications

- The cart belongs to the customer identified in USLP10 (one cart per customer: `SHOPPING_CART.customer_id` is unique).
- The robots that count are only the ones imported in USLP08 (at most 30 kg and 80 litres).
- There is **no checkout** in Sprint 2. "The order cannot be accepted" is therefore a message shown with the cart; the cart stays as it is and the customer can still remove items.
- No clarification registered yet. Add here each forum answer, with its date.

### Assumptions (to be confirmed in the forum)

| ID | Assumption | Reason |
| :--- | :--- | :--- |
| A1 (FQ7) | The number of robots is an **estimate** made from the totals of weight and volume, not a packing of each item. | The statement says "an estimate". Simple, deterministic and easy to test. |
| A2 (FQ7) | Refrigerated products go in refrigerated robots and the other products in regular robots, counted apart. **Team decision (2026-11-13): keep this, do not use the mixed model.** | The simplest reading and the easiest to explain. USEI04/USEI05 are different (R2 and R4 of `doc/USEI05/readme.md` let a refrigerated robot also carry regular products), so this estimate can be higher than their result: see *Known Limitations*. If a forum answer asks for the mixed model, D4 changes. |
| A3 (FQ7) | All robots of the fleet count, whatever their state (READY, BUSY, CHARGING, MAINTENANCE). | It is an estimate, and USLP08 imports the fleet without stations. |
| A4 (FQ9) | The shops are visited from the lowest level to the highest, each level once, so the **level changes = distinct levels of the shops − 1**. | The statement gives no route and USLP08 ignores the stations. |
| A5 (FQ9) | The delivery location adds no level change: its 10 minutes are fixed. | The statement gives a fixed value for the delivery. |
| A6 (FQ8) | When the order cannot be accepted, the cart stays editable. | There is no checkout story in Sprint 2. |
| A7 (FQ6) | The cart is kept in the database between sessions and may hold products from several shops. | `SHOPPING_CART` and `CART_ITEM` already exist, and the estimate counts "shops visited". |

---

## ✅ Acceptance Criteria

- [ ] **AC1 - Contents and totals:** Given I am a Customer with products in my cart, When I view the cart, Then I see its contents, the total price, and the total weight and volume of the refrigerated and of the non-refrigerated products.
- [ ] **AC2 - Remove an item:** Given I am a Customer viewing my cart, When I remove an item, Then it is no longer in the cart and the totals are updated.
- [ ] **AC3 - Empty the cart:** Given I am a Customer viewing my cart, When I empty it, Then the cart has no items.
- [ ] **AC4 - Number of robots:** Given I am a Customer viewing my cart, When the cart is shown, Then I see an estimate of the number of robots needed to deliver it, counting only robots that carry at most 30 kg and 80 litres.
- [ ] **AC5 - Order not accepted:** Given I am a Customer and my cart needs more than 3 robots in total or more than 1 refrigerated robot, When I view the cart, Then I am told that the order cannot be accepted.
- [ ] **AC6 - Delivery time:** Given I am a Customer viewing my cart, When the cart is shown, Then I see the estimated delivery time: 60 minutes to prepare the order, plus 10 minutes per shop visited, plus 5 minutes per level change, plus 10 minutes for the delivery.

---

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | USLP12 has **its own estimate** in LAPR3. It does not reuse the classes of USEI04/USEI05 (`SingleRobotAssigner`, `MultiRobotAssigner`). | Those classes work on the in-memory data of the CSV and depend on the robot state and battery. The cart must give the same answer whatever the state of the robots. |
| **D2** | The cart is read from the tables that exist (`SHOPPING_CART`, `CART_ITEM`, `PRODUCT`, `SHOP`, `AREA`, `SHOPPING_LEVEL`). **No new table or column.** | USLP11 adds products to the same tables, so both stories fit together without changing the model. |
| **D3** | The robots are the fleet of USLP08 (`RobotDao.findFleet()`). The capacity of a class (regular, refrigerated) is the largest `maxWeight` and the largest `maxVolume` among the robots of that class. | With `robots.csv` all 7 robots carry 25 kg and 80 l, so the choice changes nothing; writing it down fixes the rule. |
| **D4** | Robots of a class = `max( ceil(total weight / capacity weight), ceil(total volume / capacity volume) )`, and 0 if that class has no products. Regular and refrigerated are computed apart and added. | A1 and A2. "Weight 25 kg" and "volume 80 l" are inclusive limits. Counting the classes apart is a conservative upper bound (the refrigerated robots do not take regular products, unlike R2 and R4 of USEI05). |
| **D5** | The order **is accepted** only if: total robots ≤ 3, refrigerated robots ≤ 1, every single unit fits in one robot (weight and volume), and the fleet has a robot of each class the cart needs. Otherwise the cart says **why** it is not accepted. | AC5. "More than 3" is rejected, exactly 3 is accepted. A unit heavier than any robot can never be delivered (`orders.csv` has items up to 110 kg). |
| **D6** | Weights and volumes are added and compared with `BigDecimal`, not with `double`. | 12.5 kg + 12.5 kg must be exactly 25 kg, which is **1** robot. With `double` the sum of values such as 0.1 and 0.2 can end slightly above the limit and give one robot more. |
| **D7** | Delivery time = `60 + 10 × shops + 5 × level changes + 10` minutes. The four numbers are constants of one class (`DeliveryTimeRules`), which also counts the level changes: `levelChanges(levels)` = distinct levels that are not null, minus 1, never below 0 (A4, D8). | AC6. If the forum changes a value, one line changes. The count of level changes is a business rule, so it is in the domain and tested without the database. |
| **D8** | **Shops visited** = distinct shops of the products in the cart. **Level of a shop** = the lowest level of its areas (the main level, as in USEI06). A shop without area counts as a visit but has no level. | A shop can have several areas (USLP04 bug #248). The lowest level is the one with the main entrance. |
| **D9** | Totals (price, weight, volume) are calculated **in SQL** (`SUM`) by one function. The robots and the delivery time are calculated **in Java**, in domain classes without access to the database. | NFR09 asks the functions to rely on the SQL capabilities. The rules of the estimate are business rules and stay in the domain (AGENTS.md §5), so they are tested without the database. |
| **D10** | The remove function removes the **whole line** of a product (all its units). The product is chosen by its code, the one shown in the cart. | The statement says "remove items". Changing the quantity is not asked. |
| **D11** | Emptying the cart asks for confirmation (`y/n`). | It cannot be undone. |
| **D12** | Feature flag `feature.viewCart` (default `true`), read **when the option is chosen** (like `feature.registerCustomer`, not in a `static final`), so a test can switch it on and off. Off: the option answers "This feature is not available yet." | Trunk-based development. |
| **D13** | Business-rule errors are `IllegalArgumentException`; database errors are `DaoException` (as in USLP10, D11). The UI shows the message of either one. | No new exception class. |

---

## 🗄️ PL/SQL API (NFR08)

All the functions receive the **customer id** (`VARCHAR2`, e.g. `C0176`), the one of the customer identified in USLP10. No `COMMIT` inside the functions; no procedures, collections or records (NFR09). One file per function in `database/functions/`, added to `database/04-functions.sql`; each one tested with an anonymous block in `database/tests/`, ending with `ROLLBACK` (NFR10).

| Function | Parameters (in this order) | Returns | Errors |
| :--- | :--- | :--- | :--- |
| `fn_get_cart_lines` | customer id | `SYS_REFCURSOR`: `product_id`, `product_name`, `shop_id`, `shop_name`, `quantity`, `price`, `weight`, `volume`, `refrigerated`; ordered by shop name and product id; no row if the customer has no cart or it is empty | `-20002` customer id missing |
| `fn_get_cart_totals` | customer id | `SYS_REFCURSOR` with **one row**: `total_price`, `regular_weight`, `regular_volume`, `refrigerated_weight`, `refrigerated_volume`; all zero if the cart is empty (`NVL` on the sums) | `-20002` customer id missing |
| `fn_get_cart_shop_levels` | customer id | `SYS_REFCURSOR`: `shop_id`, `shop_name`, `level_number` (lowest level of the shop; null if the shop has no area); one row per distinct shop of the cart | `-20002` customer id missing |
| `fn_remove_cart_item` | customer id, product id | `NUMBER`: 1 if the line was removed, 0 if the product was not in the cart | `-20002` customer id or product id missing |
| `fn_empty_cart` | customer id | `NUMBER`: number of lines removed (0 if the cart was empty or does not exist) | `-20002` customer id missing |

`fn_remove_cart_item` and `fn_empty_cart` also set `SHOPPING_CART.updated_at` (it is `NOT NULL`). The totals multiply the unit values by the `quantity` of each line.

**Commit:** the functions never commit. `JdbcCartDao` calls each one with `callForInt` / `callForList`, which use their own connection in auto-commit (`DatabaseConfig` does not change it), so a single removal is committed by the connection, as `fn_register_customer` is in USLP10. No `inTransaction` is needed because each Java operation is one call.

Idea of the query of `fn_get_cart_shop_levels` (to adapt and test):

```sql
SELECT s.shop_id, s.name, MIN(l.level_number)
FROM SHOPPING_CART c
JOIN CART_ITEM ci ON ci.cart_id = c.cart_id
JOIN PRODUCT p ON p.product_id = ci.product_id
JOIN SHOP s ON s.shop_id = p.shop_id
LEFT JOIN AREA a ON a.shop_id = s.shop_id
LEFT JOIN SHOPPING_LEVEL l ON l.level_id = a.level_id
WHERE c.customer_id = p_customer_id
GROUP BY s.shop_id, s.name
```

---

## 🤝 Contract with USLP11 (agree it with Carlos before Step 3)

USLP11 puts products in the cart; USLP12 reads, removes and empties. They share only the tables, so USLP12 can be finished and tested **before** USLP11 is merged (the anonymous blocks and the Mockito tests insert or fake their own data). Only the end-to-end check waits for USLP11.

- One cart per customer. USLP11 creates the row of `SHOPPING_CART` on the first product added.
- `CART_ITEM` has a unique pair (`cart_id`, `product_id`): adding the same product again must **add to the quantity** of the existing line (USLP11 side).
- USLP12 does not write to the cart except to remove lines (`fn_remove_cart_item`, `fn_empty_cart`).
- The product code shown to the customer is `product_id`.
- Menu option: both stories add a Shopping menu option. USLP12 uses `3` View Cart for now (today `1` View Stores, `2` Place Order stub, `0` Exit); the number is still to be agreed with Carlos before Step 5c.

---

## 🛠️ Implementation (planned)

| Class / file | Module | Responsibility |
| :--- | :--- | :--- |
| `CartLine` | `shared-library`, `com.example.domain` | Record of one cart line (product, shop, quantity, unit price, weight, volume, cooling); `lineTotal()`. |
| `CartTotals` | `shared-library`, `com.example.domain` | Record with total price, weights and volumes (`BigDecimal`) of regular and refrigerated products. |
| `CartShopLevel` | `shared-library`, `com.example.domain` | Record `(shopId, shopName, levelNumber)` of one shop of the cart; `levelNumber` is `null` for a shop without area. Returned by `CartDao.findShopLevels`. |
| `RobotEstimator` | `shared-library`, `com.example.domain` | Pure class. `estimate(lines, totals, fleet)` applies D3, D4 and D5 (the lines are needed to check that each single unit fits in a robot) and returns a `RobotEstimate` (regular, refrigerated, total, accepted, reason). **Core of AC4 and AC5.** |
| `DeliveryTimeRules` | `shared-library`, `com.example.domain` | Pure class with the 4 constants, `levelChanges(levels)` and `minutes(shops, levelChanges)` (D7). **Core of AC6.** |
| `CartView` | `shared-library`, `com.example.domain` | Everything the screen needs: lines, totals, `RobotEstimate`, delivery minutes. |
| `CartService` | `shared-library`, `com.example.domain` | `view(customerId)` reads lines, totals, shop levels and fleet, and builds the `CartView`. `removeItem(customerId, productId)` and `emptyCart(customerId)`. Validates the arguments (NFR01). |
| `CartDao` | `shared-library`, `com.example.dao` | Interface: `findLines`, `findTotals`, `findShopLevels`, `removeItem`, `emptyCart`. |
| `JdbcCartDao` | `shared-library`, `com.example.dao` | Extends `PlsqlDao`; calls the 5 functions. Same style as `JdbcCustomerDao` and `JdbcRobotDao`. |
| `CartUI` | `app-one`, `com.example.appone.ui` | Prints the cart, asks what to do (remove, empty, back), reads from a `Scanner`. No business rules. |
| `ShoppingConsoleUI` | `app-one`, `com.example.appone.ui` | New menu option with the flag `feature.viewCart`; passes the identified customer. |
| 5 files `fn_*.sql` + 5 files `test-fn_*.sql` | `database/` | The PL/SQL API above and its anonymous-block tests. |

---

## 🪜 Step-by-step plan (TDD, one small commit per step)

Run `mvn clean verify` in `JavaApp/` before each commit (JDK 21). A red test only exists locally: before the commit it is `@Disabled("USLP12 in progress, #xxx")` (AGENTS.md §5). The 6 sub-issues are done in small steps of about 10 to 20 minutes; the commit message carries the issue number.

| Step | Sub-issue | What to do | Needs Oracle? | Done when |
| :--- | :--- | :--- | :--- | :--- |
| **0** | #162 | **Plan.** This readme refined for step-by-step work. | No | The readme is in `doc/USLP12/readme.md`. |
| **1** | #157 (3h) | **Acceptance tests first.** `CartUITest` with only the **names**: one `@Disabled` test per AC (`AC1` to `AC6` in the name), the Given/When/Then in a comment and `fail("step 5")`. The bodies are written in Step 5, because `CartService` and `CartUI` do not exist yet and the class would not compile. | No | The class compiles and the 6 tests are listed as skipped. |
| **2a** | #159 | **Robots (AC4).** `RobotEstimatorTest` first, then `CartLine`, `CartTotals`, `RobotEstimate` and `RobotEstimator`. | No | The AC4 tests pass (exactly 25 kg is 1 robot). |
| **2b** | #159 | **Delivery time (AC6).** `DeliveryTimeRulesTest` first, then `DeliveryTimeRules` (`levelChanges`, `minutes`). | No | The AC6 tests pass (the example is 110 minutes). |
| **2c** | #159 | **Order not accepted (AC5).** More tests in `RobotEstimatorTest`, then `accepted` and `reason`. | No | Exactly 3 robots and exactly 1 refrigerated robot are accepted; one more is refused; a unit of 26 kg is refused. |
| **3a** | #161 | **DAO.** `CartDao`, `CartShopLevel`; `JdbcCartDaoTest` with Mockito (as `JdbcRobotDaoTest`) first, then `JdbcCartDao` calling the 5 functions. | No | The DAO tests pass with no database. |
| **3b** | #161 | **Service.** `CartServiceTest` with a Mockito `CartDao` and `RobotDao` first, then `CartView` and `CartService`. | No | The service tests pass with no database. |
| **4a** | #160 | **PL/SQL `fn_get_cart_lines` and `fn_get_cart_totals`.** The anonymous-block test first (customer, merchant, shop with an area, products, cart with items; call; print `PASS`/`FAIL`; `ROLLBACK`), then the function, added to `04-functions.sql`. | **Yes** | The 2 scripts print `PASS` on the local Oracle XE. |
| **4b** | #160 | **PL/SQL `fn_get_cart_shop_levels`.** Same method. | **Yes** | The script prints `PASS`. |
| **4c** | #160 | **PL/SQL `fn_remove_cart_item` and `fn_empty_cart`.** Same method. | **Yes** | The 2 scripts print `PASS`. |
| **5a** | #158 | **Screen: show the cart.** `CartUI(service, scanner, out)` (as `IdentificationUI`); the tests AC1, AC4, AC5, AC6 of Step 1 get their bodies with a fake `CartDao`/`RobotDao` and are enabled one by one. | No | These 4 tests are green and no longer `@Disabled`. |
| **5b** | #158 | **Screen: remove and empty.** The tests AC2 and AC3 (the second asks for `y/n`), plus the empty cart, unknown product and database error messages. | No | All the tests of `CartUITest` are green. |
| **5c** | #158 | **Menu option and flag.** `ShoppingConsoleUITest`: option `3` without a customer answers "You must identify yourself first."; with `feature.viewCart=false` it answers "This feature is not available yet.". Then the option in `ShoppingConsoleUI`. | No | Both tests are green. |
| **6** | #162 (1.5h) | **Documentation and end-to-end check.** This readme (tests really run, console output, DoD), `sequence-diagram.puml` + `.svg`, empty `qa-readme.md` for the QA, and the Assigned Work table in `doc/readme.md`. End-to-end: a cart inserted by hand in SQL, the option `3` with the real database, and the commit seen from another session. | **Yes** (only the end-to-end check) | The DoD boxes that are true are ticked. |
| QA | #163 (2h) | Carlos fills `qa-readme.md` (not the author). | Yes | Verified, see DoD. |

If the database fails at Step 4, Steps 5a to 5c do not depend on it (they use fakes), so the work can go on.

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| Customer | `Customer` | Yes | `ShoppingConsoleUI` (USLP10) | `C0176`; if there is none, "You must identify yourself first." |
| Action | `String` | Yes | Console | `r` remove, `e` empty, `b` or Enter back |
| Product code | `long` | When removing | Console | The code shown in the cart |
| Confirmation | `String` | When emptying | Console | `y` or `n` |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| Cart lines | text | Console | `Shop A (level 0) \| 101 Livros \| 2 x 10.00 = 20.00` |
| Totals | text | Console | total price; weight and volume of regular and of refrigerated products |
| Robots | text | Console | `Robots needed: 2 (1 regular, 1 refrigerated)` and, if it fails, `This order cannot be accepted: ...` |
| Delivery time | text | Console | `Estimated delivery time: 110 minutes (1 h 50 min)` |

### Example (made-up numbers, only to explain the rules; the real values come from the catalogue of USLP09)

Cart of the customer: 4 products from 3 shops.

| Shop | Level | Code | Product | Qty | Price | kg each | l each | Cooling |
| :--- | ---: | ---: | :--- | ---: | ---: | ---: | ---: | :--- |
| Shop A | 0 | 101 | Livros | 2 | 10.00 | 3.2 | 5 | no |
| Shop A | 0 | 102 | Teclado | 1 | 10.00 | 1.0 | 8 | no |
| Shop B | 1 | 201 | Casaco | 1 | 10.00 | 1.5 | 12 | no |
| Shop C | -1 | 301 | Gelado | 4 | 10.00 | 0.5 | 2 | yes |

- **Total price:** 20 + 10 + 10 + 40 = **80.00 €**.
- **Regular:** weight 6.4 + 1.0 + 1.5 = **8.9 kg**; volume 10 + 8 + 12 = **30 l**.
- **Refrigerated:** weight **2.0 kg**; volume **8 l**.
- **Robots (D4, capacity 25 kg and 80 l):** regular `max(ceil(8.9/25), ceil(30/80)) = 1`; refrigerated `max(ceil(2/25), ceil(8/80)) = 1`; total **2**, refrigerated **1** → accepted.
- **Time (D7, D8):** 3 shops, levels -1, 0 and 1 → 2 level changes → `60 + 3×10 + 2×5 + 10 =` **110 minutes**.

```
--- My Cart ---
Shop A (level 0)
  101  Livros     2 x 10.00 = 20.00
  102  Teclado    1 x 10.00 = 10.00
Shop B (level 1)
  201  Casaco     1 x 10.00 = 10.00
Shop C (level -1)
  301  Gelado     4 x 10.00 = 40.00

Total price: 80.00 EUR
Regular products:      8.9 kg, 30.0 l
Refrigerated products: 2.0 kg,  8.0 l
Robots needed: 2 (1 regular, 1 refrigerated)
Estimated delivery time: 110 minutes (1 h 50 min)

(r) remove a product   (e) empty the cart   (b) back
```

A cart with 60 kg of refrigerated products needs `ceil(60/25) = 3` refrigerated robots, so the screen shows: `This order cannot be accepted: it needs 3 refrigerated robots (the maximum is 1).` The cart stays editable (A6).

---

## ⚠️ Edge Cases

- **Empty cart or no cart:** "Your cart is empty." No robots and no time are shown.
- **Customer not identified** (flag `feature.registerCustomer` off): "You must identify yourself first."
- **More than 3 robots in total, or more than 1 refrigerated robot (AC5):** "This order cannot be accepted: ..." with the reason; the totals and the time are still shown.
- **Exactly 3 robots, or exactly 1 refrigerated robot:** accepted.
- **Exactly 25 kg or 80 l:** one robot (limits are inclusive, D4, D6).
- **One unit heavier than 25 kg or larger than 80 l:** "cannot be accepted: the product X does not fit in any robot".
- **Refrigerated products and no refrigerated robot in the fleet (USLP08 not imported):** "cannot be accepted: there is no refrigerated robot in the fleet". Same for regular products.
- **Remove a product that is not in the cart:** "That product is not in your cart." Nothing changes.
- **Remove the last product:** the cart becomes empty.
- **A shop without area:** counts as a visit, has no level (D8).
- **All products in one shop and one level:** 0 level changes.
- **Database not available:** "Error: ..." and back to the menu (`DaoException`).

---

## 🚧 Known Limitations

- **The robots are an estimate** (A1): it uses only the totals, not the size of each item. A real packing can need more robots than the estimate says.
- **It can differ from USEI04/USEI05** (A2, D4): here the regular and the refrigerated products are counted apart, while R2 and R4 of `doc/USEI05/readme.md` let a robot with cooling also carry products without cooling. A cart of 5 kg regular plus 5 kg refrigerated shows 2 robots here, but USEI04/USEI05 would use 1 robot with cooling. The estimate is therefore an upper bound, and in rare cases it can refuse (AC5) an order that USEI05 would accept. Team decision of 2026-11-13: it stays so, for simplicity.
- **The route is a simplification** (A4, A5): levels from the lowest to the highest, each level once; the delivery location and the robot stations are not used.
- **The time is the same for any number of robots** (with several robots it is not the time of the slowest one).
- **No checkout:** nothing is reserved and the stock is not changed (the stock is a USLP09 and USLP11 matter).
- **A product that becomes unavailable** after it was added stays in the cart.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC1) | View a cart with the 4 lines of the example | Lines, 80.00 €, 8.9 kg / 30 l regular and 2.0 kg / 8 l refrigerated |
| **TC-02** (AC2) | Remove the product 301 | The line is gone; the total is 40.00 € and no refrigerated weight |
| **TC-03** (AC3) | Empty the cart (`y`) | "Your cart is empty." |
| **TC-04** (AC3) | Empty the cart and answer `n` | Nothing changes |
| **TC-05** (AC4) | View the cart of TC-01 | "Robots needed: 2 (1 regular, 1 refrigerated)" |
| **TC-06** (AC5) | Cart with 60 kg of refrigerated products | "cannot be accepted", with the reason |
| **TC-07** (AC5) | Cart that needs 4 regular robots (for example 90 kg of regular products) | "cannot be accepted" |
| **TC-08** (AC6) | View the cart of TC-01 | 110 minutes |
| **TC-09** | Run with `-Dfeature.viewCart=false` | The option answers "This feature is not available yet." |

### Automated tests (planned)

| Test class | Tests | Result |
| :--- | :--- | :--- |
| `RobotEstimatorTest` | `AC4_oneRegularRobotForAGoodCart`, `AC4_regularAndRefrigeratedAreCountedApart`, `AC4_weightDecidesWhenItIsTheBiggest`, `AC4_volumeDecidesWhenItIsTheBiggest`, `AC4_exactly25kgIsOneRobot`, `AC4_twelveAndAHalfPlusTwelveAndAHalfIsOneRobot`, `AC5_moreThanThreeRobotsIsRefused`, `AC5_exactlyThreeRobotsIsAccepted`, `AC5_moreThanOneRefrigeratedRobotIsRefused`, `AC5_exactlyOneRefrigeratedRobotIsAccepted`, `AC5_aUnitLargerThanAnyRobotIsRefused`, `AC5_noRefrigeratedRobotInTheFleetIsRefused`, `emptyCartNeedsNoRobots` | to run |
| `DeliveryTimeRulesTest` | `AC6_oneShopOneLevel` (80 min), `AC6_threeShopsThreeLevels` (110 min), `AC6_sameLevelHasNoChange`, `AC6_shopWithoutLevelIsNotAChange`, `AC6_negativeAndDecimalLevelsCount` (the last three test `levelChanges`) | to run |
| `CartServiceTest` (Mockito) | `AC1_viewBuildsTheCartFromTheDao`, `AC2_removeCallsTheDao`, `AC3_emptyCallsTheDao`, `removeRefusesAMissingProduct`, `viewRefusesAMissingCustomer`, `viewOfAnEmptyCartHasNoEstimate` | to run |
| `JdbcCartDaoTest` (Mockito) | `findLinesReadsTheCursor`, `findTotalsReadsTheOneRow`, `findShopLevelsAcceptsANullLevel`, `removeItemReturnsTrueWhenRemoved`, `removeItemReturnsFalseWhenNotInTheCart`, `emptyCartReturnsTheLines`, `findLinesWrapsSqlException` | to run |
| `CartUITest` (fake `CartDao`) | `AC1_showsLinesAndTotals`, `AC2_removeAProduct`, `AC3_emptyAskForConfirmation`, `AC4_showsTheRobots`, `AC5_showsThatTheOrderIsNotAccepted`, `AC6_showsTheDeliveryTime`, `emptyCartMessage`, `unknownProductMessage`, `databaseErrorBackToTheMenu` | to run |
| `ShoppingConsoleUITest` (changed) | option `3` without a customer ("You must identify yourself first."); the flag `feature.viewCart=false` hides it ("not available yet"); no test touches the database | to run |
| `database/tests/test-fn_get_cart_lines.sql` | cart with 2 lines, empty cart, missing customer (`-20002`) | to run |
| `database/tests/test-fn_get_cart_totals.sql` | regular and refrigerated sums, empty cart gives zeros, quantity multiplies | to run |
| `database/tests/test-fn_get_cart_shop_levels.sql` | shop with two areas on two levels gives the lowest, shop without area gives null | to run |
| `database/tests/test-fn_remove_cart_item.sql` | line removed, product not in the cart, `updated_at` changed | to run |
| `database/tests/test-fn_empty_cart.sql` | lines removed, cart already empty | to run |

(Fill the *Result* column with the real run: date, computer, number of tests, as in USLP10.)

### How to run

From the `JavaApp` folder:

```
mvn clean verify
```

PL/SQL, connected as SHOPROBOT, from the repository folder:

```
@database/04-functions.sql
@database/tests/test-fn_get_cart_lines.sql
@database/tests/test-fn_get_cart_totals.sql
@database/tests/test-fn_get_cart_shop_levels.sql
@database/tests/test-fn_remove_cart_item.sql
@database/tests/test-fn_empty_cart.sql
```

Then run `com.example.appone.Main` with the Oracle XE variables set (see `doc/NFR06/readme.md`), identify a customer that has a cart filled in USLP11, and choose the cart option.

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USLP12 Shopping cart](./qa-readme.md) (sub-issue #163, by someone other than the author).

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USLP08:** the fleet in the database (`RobotDao.findFleet()`).
- **USLP10:** the identified customer (`ShoppingConsoleUI.getCustomer()`).
- **USLP11:** fills the cart (only for the end-to-end check, see the contract).
- **NFR06, NFR08:** Oracle XE and `PlsqlDao`.

### Downstream Dependencies (Impacted by this story)
- None in Sprint 2.

---

## 🧩 Related Modules & Classes

- **Domain (`shared-library`):** `CartLine`, `CartTotals`, `CartShopLevel`, `RobotEstimator`, `RobotEstimate`, `DeliveryTimeRules`, `CartView`, `CartService`
- **DAO (`shared-library`):** `CartDao`, `JdbcCartDao` (extends `PlsqlDao`), `RobotDao` (existing, only read)
- **UI (`app-one`):** `CartUI` (new), `ShoppingConsoleUI` (changed)
- **Database:** `fn_get_cart_lines`, `fn_get_cart_totals`, `fn_get_cart_shop_levels`, `fn_remove_cart_item`, `fn_empty_cart`, `04-functions.sql`
- **Tests:** `RobotEstimatorTest`, `DeliveryTimeRulesTest`, `CartServiceTest`, `JdbcCartDaoTest`, `CartUITest`, `ShoppingConsoleUITest` (changed), anonymous blocks

---

## 🔄 Sequence Diagram

![Sequence diagram](sequence-diagram.svg)

(Source: `sequence-diagram.puml`)

---

## 🤖 Generative AI Use

- **Tool:** Claude, used as support for the documentation and the design. Declared in `doc/ai-usage-log.md`.

---

## 🏁 Definition of Done (DoD)

- [ ] Acceptance Criteria verified by someone other than the author (`doc/USLP12/qa-readme.md`, #163)
- [ ] Javadoc and unit tests (TDD) written and passing (`mvn clean verify`)
- [ ] Unfinished code behind a feature flag, no failing tests in `main` (D12)
- [ ] `doc/USLP12/readme.md` and `qa-readme.md` complete, with diagrams (.puml + SVG)
- [ ] Assigned Work table in `doc/readme.md` updated (DEV and QA)
- [ ] Available from the Shopping application menu
- [ ] Runs on the local Oracle XE with no errors; every PL/SQL function tested with an anonymous block (NFR10)
- [ ] Java access through DAO and PL/SQL API only: no stored procedures, no Oracle collections or records (NFR08, NFR09)
- [ ] Java unit tests isolate the database with Mockito (NFR11)
- [ ] Data model and data dictionary updated (NFR07): none needed (D2); say so in the requirements document
- [ ] Images and figures in SVG (NFR05)
- [ ] Generative AI use declared, if used (§3.6)
- [ ] Hours registered, sub-issues closed, Status set to Done