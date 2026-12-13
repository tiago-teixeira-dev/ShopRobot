# [USLP16] Check out the shopping cart for delivery at a chosen time

- **Priority:** P0
- **Story Points:** L (13 h: DEV 11.5 h + QA 1.5 h)
- **Sub-issues:** #325 to #332 (#332 is the QA, by João Teixeira)
- **Module / Component:** Shopping application / `app-one`, `shared-library`, `database/`
- **Status:** Done (QA #332 by João Teixeira on 2026-12-13: Pass with remarks; see [qa-readme.md](./qa-readme.md))

---

## 👤 User Story Description

**As a** Customer,
**I want to** confirm the products of my shopping cart and choose when they are delivered at my delivery spot,
**So that** robots bring them to me later, at the mall, at the place and time I chose.

The identified customer checks out the cart of USLP11 and USLP12. The system checks that there is stock for every product and estimates the robots with the rules of USLP12: an order that needs more than 3 robots in total, or more than 1 refrigerated robot, is not accepted. The delivery location is the customer's spot (USLP13). The system shows the estimated delivery time; the customer chooses a delivery time that is not sooner than that estimate, and the system checks that enough robots are free for the whole delivery. The order is then created in *verification and processing* (processed later by USLP17). The customer sees the order number and the delivery time with its tolerance (5 minutes before, 10 minutes after), and receives the same information by email.

**Source:** Project statement, Sprint 3, USLP16.

---

## 🚦 Definition of Ready (DoR)

- [x] **Clear User Story:** *As a / I want to / So that* format, persona Customer.
- [x] **Acceptance Criteria Defined:** AC1 to AC9, copied from the issue.
- [x] **Dependencies Identified:** USLP12 (cart and estimate), USLP13 (delivery spot), USLP15 (robots in their stations), USLP17 (reservations of the robots). See *Contract with USLP17*.
- [x] **Inputs/Outputs Mapped:** see the sections below.
- [x] **Estimation Complete:** Size L, sub-issues #325 to #332 (13 h).
- [x] **Order status, order id format and reservation columns agreed with USLP17** (D2, D3, D8): `PENDING` is USLP17 D1; the columns `SUB_ORDER.start_time` and `return_time` are in `02-schema.sql` (USLP17 D2).
- [x] **Shopping menu option agreed:** `2 - Place Order` (D1).
- [ ] **Forum questions posted** (A1, A2, A6). Not posted; the assumptions A1, A2 and A6 are written in this readme and the code follows them.

---

## 💬 Customer Specifications & Clarifications

Rules of the statement:

| Rule | Value |
| :--- | :--- |
| Robots of the order | at most 3 in total and at most 1 refrigerated (rules of USLP12) |
| Robots that can be used | only robots that carry at most 30 kg and 80 litres |
| Estimated delivery time | 60 min to prepare the order + 10 min per shop visited + 5 min per level change + 10 min for the delivery |
| Delivery time chosen | not sooner than the estimate |
| Tolerance shown | from 5 minutes before to 10 minutes after the chosen time |
| Delivery location | the customer's spot of USLP13 |

Rules kept from USLP12 (forum, Sprint 2): refrigerated and regular products are counted apart; a unit heavier or bigger than every robot can never be delivered.

### Assumptions (to be confirmed in the forum)

| ID | Assumption | Reason |
| :--- | :--- | :--- |
| A1 | "Free for the estimated duration of the delivery" = the robot has no reservation that overlaps the window **from (delivery time − estimated minutes) to (delivery time + 10 min)**. | The estimate counts the whole time from now to the delivery; the robot also stays 10 min at the spot (USLP17). **To ask in the forum.** |
| A2 | The stock is **checked** at checkout but **not taken out**; it is taken out when the order is processed (USLP17 A6). | "The system should check if there is available stock." USLP17 checks it again. **To ask in the forum.** |
| A3 | After the order is created, the cart is **emptied**: its products are now in the order. | A cart that still had the products could be ordered twice. |
| A4 | The level of the **delivery spot** counts as a level of the route: `level changes = distinct levels of the shops and of the spot − 1`. | Sub-issue #326 ("the USLP12 rules and the level of the delivery spot"). The robot must go to the spot's level. |
| A5 | The price of each item is the **price of the product at checkout** (`ORDER_ITEM.unit_price`). | A later price change must not change an order already placed. |
| A6 | Orders still in verification (`PENDING`) do **not** reserve robots; only orders processed by USLP17 do. | The robots are chosen and reserved only by USLP17. **To ask in the forum.** |

---

## ✅ Acceptance Criteria

- [x] **AC1 - Identified customer:** Given I am a Customer who is not identified, When I try to check out, Then I must identify myself first.
- [x] **AC2 - Stock:** Given I am a Customer and a product of my cart does not have enough stock, When I check out, Then I am told which product it is and the order is not created.
- [x] **AC3 - Number of robots:** Given I am a Customer and my cart needs more than 3 robots in total or more than 1 refrigerated robot, When I check out, Then I am told that the order cannot be accepted.
- [x] **AC4 - Delivery location:** Given I am a Customer with a delivery spot, When I check out, Then my delivery spot is the delivery location of the order.
- [x] **AC5 - Estimated delivery time:** Given I am a Customer checking out, When the order is estimated, Then I see the estimated delivery time: 60 minutes to prepare the order, plus 10 minutes per shop visited, plus 5 minutes per level change, plus 10 minutes for the delivery.
- [x] **AC6 - Delivery time chosen:** Given I am a Customer checking out, When I choose a delivery time sooner than the estimate, Then it is refused and I am asked for another time.
- [x] **AC7 - Free robots:** Given I am a Customer and I chose a delivery time, When there are not enough free robots for the whole estimated delivery, Then I am told so and the order is not created.
- [x] **AC8 - Order confirmed:** Given I am a Customer and the checkout is valid, When the order is created, Then I see the order number, I am told that the order now moves to verification and processing, and that it should be delivered at my spot at the chosen time, from 5 minutes before to 10 minutes after, to be confirmed when the order is processed.
- [x] **AC9 - Email:** Given I am a Customer and my order was created, When the confirmation is shown, Then I also receive it by email.

---

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | Shopping menu option **2 - Place Order** (it was only a `TODO`). Feature flag `feature.checkout` (default `true`), read when the option is chosen. Off: "This feature is not available yet." | The option already exists in the menu and is empty. Same flag style as USLP12 D12 and USLP13 D10. |
| **D2** | A new order is saved with `order_status = 'PENDING'` (= *in verification and processing*). | Same value as USLP17 D1; no change to the `CHECK`. |
| **D3** | **Order id** = `'O'` + 5 digits (`O00123`): the number of orders + 1, moving on while that id is used, with the table locked (same way as `fn_register_customer`, USLP10). No sequences. | Same format as the orders of the base data (`O00069`). Sequences are not taught in BDDAD. |
| **D4** | Order of the checks, and the first one that fails stops the checkout with its message: identified customer (AC1) → delivery spot (AC4) → cart not empty → stock (AC2) → number of robots (AC3) → delivery time (AC5, AC6) → free robots (AC7) → confirmation `y/n` → order created (AC8, AC9). | The customer is told one clear reason, in the order of the statement. Nothing is saved before the confirmation. |
| **D5** | The robots and the minutes come from the **existing USLP12 classes**: `CartService.view` (lines, totals, `RobotEstimator`) and `DeliveryTimeRules`. Only the level of the spot is added to the levels of the shops (A4). | One rule in one place: the cart and the checkout always give the same estimate. |
| **D6** | **Earliest delivery** = now + estimated minutes, rounded **up** to the next minute. The customer types the time as `HH:mm` (today) or `yyyy-MM-dd HH:mm`, read by `CheckoutRules.parseDeliveryTime`; any other text gives "Invalid time. Use HH:mm or yyyy-MM-dd HH:mm.". A time before the earliest one is refused and asked again (AC6); Enter goes back: "The order was not created." | Easy to type at the console; never shows a time that is already too soon. |
| **D7** | `CheckoutRules` holds the new constants: tolerance **5 min before** and **10 min after**, the minutes the robot stays at the spot (10, A1) and the date format `yyyy-MM-dd HH:mm`. The window of A1 is a record `TimeWindow(start, end)` returned by `robotWindow(deliveryTime, minutes)`. | If the forum changes a value, one line changes (same idea as `DeliveryTimeRules`, USLP12 D7). |
| **D8** | **Free robots (AC7):** for each class (regular, refrigerated), the robots needed (from `RobotEstimator`) must be ≤ the free robots of that class: `READY`, with a station, at most 30 kg and 80 l, and with no reservation overlapping the window of A1. A reservation is a sub-order of an `ASSIGNED` or `IN_DELIVERY` order with `SUB_ORDER.start_time`/`return_time` (USLP17 D2, D3). | Same definition of "free" as USLP17. The columns are in `02-schema.sql`, with the check `return_time >= start_time` of USLP17. A class the order does not need is not counted. |
| **D9** | The order is created by **one PL/SQL function** (`fn_create_order`): it checks the stock again, inserts `CUSTOMER_ORDER` and one `ORDER_ITEM` per cart line, and empties the cart (A3). `JdbcOrderDao.createOrder` runs it in **one call**, so it is saved or rolled back as a whole. | No half-created order; two customers checking out the last unit at the same time cannot both succeed (`-20006`). |
| **D10** | **Email:** interface `EmailSender`; stub `FileEmailSender` appends each email to `emails/outbox.txt` (to, subject, body). Subject: `ShopRobot order <id>`; the body is the same text as the console (AC8, AC9). The email is sent **after** the order is saved. The file is relative to the working folder (the repository folder when the app runs from IntelliJ); the `emails/` folder is not committed. | Planning decision (emails through a stub). USLP16 creates the classes; USLP17 reuses them (USLP17 D14). |
| **D11** | `PlacedOrder` (record) builds the message of AC8; `CheckoutQuote` (record) holds what the screen shows before the time is chosen. Both are tested without the database. | The texts of AC5 and AC8 are in one place each. |
| **D12** | Business-rule errors are `IllegalArgumentException`; database errors are `DaoException`. `ORA-20006` becomes `DaoException("There is not enough stock of <product>.")`. | Same as USLP10 D11. |
| **D13** | `CheckoutService` has four steps, one per screen action: `quote(customerId)` (AC1 to AC5), `chooseDeliveryTime(quote, text)` (AC6, AC7), `placeOrder(customer, quote, deliveryTime)` (AC8) and `sendConfirmation(customer, order)` (AC9). The time of now comes from a `Clock`. If the email cannot be written, `sendConfirmation` returns false and the screen says "The email could not be sent, but the order was created." | Each step can be tested alone (fixed `Clock` in the tests). An email problem must not undo a saved order. |
| **D14** | The confirmation asks `y/n` until one of them is typed ("Answer y or n."); no answer is a no. | Nothing is saved by a typing mistake. |

---

## 🤝 Contract with USLP17

| What USLP16 writes | Where | Used by USLP17 |
| :--- | :--- | :--- |
| Order in `PENDING`, `created_at` = time of the checkout, `delivery_time` = chosen time, `area_id` = delivery spot of the customer (USLP13), `customer_id` | `CUSTOMER_ORDER` | AC1, AC4, AC5 |
| One line per product of the cart: `quantity`, `unit_price` (A5), `sub_order_id` **null** | `ORDER_ITEM` | AC2, AC3 |
| Email classes `EmailSender` / `FileEmailSender` | `shared-library`, `com.example.notification` | D14 of USLP17 |

USLP16 **reads** the reservations written by USLP17 (`SUB_ORDER.start_time`, `return_time`, `robot_id`) to know if the robots are free (D8).

---

## 🗄️ PL/SQL API (NFR08)

No `COMMIT` inside the functions; no procedures, collections or records (NFR09). One file per function in `database/functions/`, added to `database/04-functions.sql`; each one tested with an anonymous block in `database/tests/`, ending with `ROLLBACK` (NFR10). Only constructs taught in BDDAD.

Reused: `fn_get_cart_lines`, `fn_get_cart_shop_levels`, `fn_get_cart_totals`, `fn_get_fleet_robots` (USLP12), `fn_get_delivery_spot` (USLP13).

| Function | Parameters (in this order) | Returns | Errors |
| :--- | :--- | :--- | :--- |
| `fn_get_stock_problems` | customer id | `SYS_REFCURSOR`: `product_id`, `product_name`, `quantity` in the cart, `stock`; only the lines where `quantity > stock` | `-20002` id missing |
| `fn_count_free_robots` | refrigerated (0/1), window start, window end | `NUMBER`: robots `READY`, with a station, ≤ 30 kg and ≤ 80 l, of that class, with no reservation overlapping the window (D8) | `-20002` value missing; `-20004` start after end |
| `fn_create_order` | customer id, created at, delivery time | `VARCHAR2`: new `order_id` (D3); inserts the order (`PENDING`) and its items, empties the cart (D9) | `-20002` missing; `-20003` customer not found or empty cart; `-20004` no delivery spot or delivery time before created at; `-20006` not enough stock |

Draft of the overlap check in `fn_count_free_robots` (two windows overlap when each one starts before the other ends):

```sql
SELECT COUNT(*) INTO v_free
FROM ROBOT r
WHERE r.robot_state = 'READY'
  AND r.station_id IS NOT NULL
  AND r.max_weight <= 30 AND r.max_volume <= 80
  AND r.refrigerated = p_refrigerated
  AND NOT EXISTS (SELECT 1
                  FROM SUB_ORDER so
                  JOIN CUSTOMER_ORDER o ON o.order_id = so.order_id
                  WHERE so.robot_id = r.robot_id
                    AND o.order_status IN ('ASSIGNED', 'IN_DELIVERY')
                    AND so.start_time < p_end
                    AND so.return_time > p_start);
```

---

## 🛠️ Implementation

| Class / file | Module | Responsibility |
| :--- | :--- | :--- |
| `CheckoutRules` | `shared-library`, `com.example.domain` | Tolerance (5 / 10 min), minutes at the spot, date format; `earliestDelivery(now, minutes)`, `parseDeliveryTime(text, today)`, `robotWindow(deliveryTime, minutes)` (D6, D7, A1). |
| `TimeWindow` (record) | `shared-library`, `com.example.domain` | Start and end of the window in which the robots must be free (A1). |
| `CheckoutQuote` (record) | `shared-library`, `com.example.domain` | Cart view, delivery spot, level changes with the spot, minutes, earliest delivery (AC4, AC5). |
| `StockProblem` (record) | `shared-library`, `com.example.domain` | Product, quantity in the cart and stock; `message()` (AC2). |
| `PlacedOrder` (record) | `shared-library`, `com.example.domain` | Order id, delivery time, spot; `message()` with the tolerance (AC8). |
| `CheckoutService` | `shared-library`, `com.example.domain` | `quote`, `chooseDeliveryTime`, `placeOrder`, `sendConfirmation` (D13). |
| `OrderDao` / `JdbcOrderDao` | `shared-library`, `com.example.dao` | `findStockProblems`, `countFreeRobots`, `createOrder` (PL/SQL API). |
| `EmailSender` / `FileEmailSender` | `shared-library`, `com.example.notification` | Email stub (D10). |
| `CheckoutUI` | `app-one`, `com.example.appone.ui` | Shows the quote, asks the time and the confirmation, prints the order and the email result (AC4 to AC9). |
| `ShoppingConsoleUI` | `app-one`, `com.example.appone.ui` | Option 2 behind `feature.checkout` (D1). |
| `fn_get_stock_problems`, `fn_count_free_robots`, `fn_create_order` | `database/functions` | PL/SQL API, with the tests in `database/tests` (NFR08, NFR10). |
| `SUB_ORDER.start_time`, `SUB_ORDER.return_time` | `database/02-schema.sql` | Reservation of a robot (D8), shared with USLP17. |

### Main signatures

```java
public final class CheckoutRules {
    public static final int TOLERANCE_BEFORE_MIN = 5;
    public static final int TOLERANCE_AFTER_MIN = 10;
    public static final int MINUTES_AT_SPOT = 10;
    public static LocalDateTime earliestDelivery(LocalDateTime now, int minutes);
    public static LocalDateTime parseDeliveryTime(String text, LocalDate today);
    public static TimeWindow robotWindow(LocalDateTime deliveryTime, int minutes);
}

public class CheckoutService {
    public CheckoutService(CartService cartService, DeliverySpotDao spotDao, OrderDao orderDao,
                           EmailSender emails, Clock clock);
    public CheckoutQuote quote(String customerId);
    public LocalDateTime chooseDeliveryTime(CheckoutQuote quote, String text);
    public PlacedOrder placeOrder(Customer customer, CheckoutQuote quote, LocalDateTime deliveryTime);
    public boolean sendConfirmation(Customer customer, PlacedOrder order);
}

public interface OrderDao {
    List<StockProblem> findStockProblems(String customerId);
    int countFreeRobots(boolean refrigerated, LocalDateTime start, LocalDateTime end);
    String createOrder(String customerId, LocalDateTime createdAt, LocalDateTime deliveryTime);
}
```

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USLP12:** cart view, `RobotEstimator`, `DeliveryTimeRules`.
- **USLP13:** delivery spot of the customer (`CUSTOMER.delivery_area_id`).
- **USLP15:** robots imported with their stations (without it, no robot has a station and AC7 always fails; see *How to run* for the test set-up).
- **USLP17:** reservations written in `SUB_ORDER.start_time` / `return_time` (D8); until USLP17 writes them, no robot is reserved.
- **NFR08:** `PlsqlDao`, `inTransaction`.

### Downstream Dependencies (Impacted by this story)
- **USLP17:** processes the orders created here (contract above) and reuses `EmailSender`.

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| Delivery time | text | Yes | Console | `15:30` (today) or `2026-12-05 15:30`; not before the earliest time (AC6); Enter goes back |
| Confirmation | `y` / `n` | Yes | Console | `n` creates nothing |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| Order and items | `CUSTOMER_ORDER`, `ORDER_ITEM` | Oracle XE | order `PENDING` with its lines |
| Cart | `CART_ITEM` | Oracle XE | emptied (A3) |
| Email | text | `emails/outbox.txt` | same message as the console |
| Messages | text | Console | see below |

Example of a checkout (run on 2026-12-03 at 15:58, one shop on level 0, spot near Fnac):

```
=== Checkout ===
Delivery spot: level 0, near Fnac (-8.65483150, 41.18125370)
Products: 3 units from 1 shops
Total price: 0.00 EUR
Robots needed: 1 (1 regular, 0 refrigerated)
Estimated delivery time: 80 min (1 shops, 0 level changes)
Earliest delivery: 2026-12-03 17:18
Delivery time (HH:mm or yyyy-MM-dd HH:mm, Enter to go back): 16:18
The delivery time cannot be sooner than 2026-12-03 17:18.
Delivery time (HH:mm or yyyy-MM-dd HH:mm, Enter to go back): 17:30
Confirm the order? (y/n): y

Order O00006 created.
Your order now moves to verification and processing.
It should be delivered at level 0, near Fnac (-8.65483150, 41.18125370) on 2026-12-03 at 17:30 (between 17:25 and 17:40).
This estimate will be confirmed when the order is processed.
An email was sent to c0102@test.invalid.
```

---

## ⚠️ Edge Cases

- **Customer not identified (AC1):** the app already asks the identification at the start (USLP10); the service also refuses a null customer.
- **No delivery spot:** "Set your delivery location first (option 5)." No order.
- **Empty cart:** "Your cart is empty."
- **Product without enough stock (AC2):** "There is not enough stock of <product> (cart: 3, stock: 1)." One line per product.
- **More than 3 robots or more than 1 refrigerated (AC3):** the reason of `RobotEstimator`.
- **Time in the past, sooner than the estimate, or not a valid date (AC6):** refused and asked again.
- **Not enough free robots (AC7):** "There are not enough free robots for a delivery at 15:30. Choose another time." Asked again.
- **Answer `n`:** "The order was not created." The cart stays as it was.
- **Stock taken by another customer between the check and the confirmation:** `fn_create_order` fails with `-20006`; nothing is saved (D9).
- **Email cannot be written:** the order is already saved; the screen says the email could not be sent.

---

## 🚧 Known Limitations

- **Free robots (A1, A6):** orders still in verification do not reserve robots, so two orders at the same time may both pass AC7; USLP17 decides in the end.
- **No opening hours** of the mall are checked.
- **Stock is not reserved (A2):** it is only checked.
- **Until USLP15 is done**, the robots imported by USLP08 have no station, so no robot is free and every checkout stops at AC7. To test the whole flow, put the robots in a station by hand (see *How to run*).
- **Texts:** the screen writes "1 shops" (no singular) and "80 min" where the cart of USLP12 writes "80 minutes (1 h 20 min)".

---

## 🧪 Functional Tests / Validation

Run by the author on 2026-12-03 (Oracle XE 21c on Windows, JDK 21). "App" = run by hand in the Shopping application; "Tests" = covered by the automated tests below.

| Scenario ID | Test Case / Steps | Expected Result | Result |
| :--- | :--- | :--- | :--- |
| **TC-01** (AC2) | Cart with 3 units of a product with stock 1 | Product named, no order | ✅ Tests (`CheckoutUITest`, `CheckoutServiceTest`, `test-fn_get_stock_problems`) |
| **TC-02** (AC3) | Cart that needs 2 refrigerated robots, or a product that fits no robot | "cannot be accepted", no order | ✅ Tests; App: "The order cannot be accepted: the product Televisor 55 does not fit in any robot." |
| **TC-03** (AC4) | Customer with spot near FNAC | Spot shown; `CUSTOMER_ORDER.area_id` = FNAC area | ✅ App and tests (`test-fn_create_order`) |
| **TC-04** (AC5) | Cart with 2 shops, shops and spot on 2 levels | 60 + 20 + 5 + 10 = 95 min | ✅ Tests; App: 1 shop on level 0 → 80 min |
| **TC-05** (AC6) | Type a time before the earliest one | Refused, asked again | ✅ App and tests |
| **TC-06** (AC7) | All robots of the class reserved at that time | "not enough free robots", asked again | ✅ Tests (`CheckoutUITest`, `test-fn_count_free_robots`) |
| **TC-07** (AC8) | Valid checkout, answer `y` | Order `PENDING`, number and tolerance shown, cart empty | ✅ App: order O00006, cart empty |
| **TC-08** (AC9) | After TC-07 | Same message in `emails/outbox.txt` | ✅ App and tests |
| **TC-09** | No delivery spot | Asked to set it in option 5 | ✅ Tests |
| **TC-10** (D1) | Run with `-Dfeature.checkout=false` | "This feature is not available yet." | ✅ Tests (`ShoppingConsoleUITest`) |

### Automated tests (TDD, #325)

| Test class | Tests | Result |
| :--- | :--- | :--- |
| `CheckoutUITest` (app-one, fakes) | 14: one or more per AC, empty cart, no spot, answer `n` | ✅ 14/14 |
| `ShoppingConsoleUITest` (app-one) | option 2 without customer; option 2 with the flag off | ✅ 6/6 (2 of USLP16) |
| `CheckoutRulesTest` | earliest delivery and rounding, time parsing, robot window | ✅ 8/8 |
| `CheckoutServiceTest` (Mockito) | refusals of AC1 to AC3, quote of AC4 and AC5, delivery time of AC6 and AC7, order and email of AC8 and AC9 | ✅ 16/16 |
| `PlacedOrderTest` | message of AC8, tolerance across midnight | ✅ 2/2 |
| `FileEmailSenderTest` | appends to the outbox; file that cannot be written | ✅ 2/2 |
| `JdbcOrderDaoTest` (Mockito) | the 3 calls and their parameters, ORA-20006 message, other errors | ✅ 8/8 |
| `test-fn_get_stock_problems.sql` | only lines without stock, order by name, no cart, -20002 | ✅ 4 PASS |
| `test-fn_count_free_robots.sql` | which robots count, overlapping reservations, error codes | ✅ 3 PASS |
| `test-fn_create_order.sql` | order and items, id that skips a used id, -20006, error codes | ✅ 4 PASS |

### How to run

**Database** (Oracle XE installed on Windows, NFR06 setup guide), from the repository folder:

```
sqlplus SHOPROBOT@//localhost:1521/XEPDB1
@database/02-schema.sql
@database/03-base-data.sql
@database/04-functions.sql
@database/tests/test-fn_get_stock_problems.sql
@database/tests/test-fn_count_free_robots.sql
@database/tests/test-fn_create_order.sql
```

**Build and unit tests:** IntelliJ, Maven tool window, *Execute Maven Goal* `clean verify` on `JavaApp` (or `mvn -B clean verify` where Maven is installed).

**Application:** run `com.example.appone.Main` with the environment variables `DB_URL=jdbc:oracle:thin:@//localhost:1521/XEPDB1`, `DB_USER=SHOPROBOT` and `DB_PASSWORD`. Before a checkout on a new database:

1. Back-office (`com.example.apptwo.Main`, same variables): option **12**, file `JavaApp/data/export-norteshopping.geojson` (places for option 5), and option **7**, file `JavaApp/data/robots.csv` (fleet of USLP08).
2. Until USLP15 is done, put the small robots in a station and give the products some stock (test data only):
   ```sql
   UPDATE ROBOT SET station_id = 'S001' WHERE robot_state = 'READY' AND max_weight <= 30 AND max_volume <= 80;
   UPDATE PRODUCT SET stock = 20;
   COMMIT;
   ```
3. Shopping app: identify yourself, option **5** (spot), option **3** (regular products), option **2** (checkout).

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USLP16 Checkout](./qa-readme.md)

---

## 🧩 Related Modules & Classes

- **Domain (`shared-library`, `com.example.domain`):** `CheckoutRules`, `CheckoutQuote`, `PlacedOrder`, `CheckoutService`; reused `CartService`, `RobotEstimator`, `DeliveryTimeRules`, `DeliverySpot`
- **DAO (`shared-library`):** `OrderDao` / `JdbcOrderDao`; reused `CartDao`, `RobotDao`, `DeliverySpotDao`
- **Email (`shared-library`):** `EmailSender`, `FileEmailSender` (also used by USLP17)
- **UI (`app-one`):** `CheckoutUI` (new), `ShoppingConsoleUI` (option 2)
- **Database:** the functions of the PL/SQL API

### Flow of option 2

```
Shopping option 2 (Place Order)
└─ CheckoutUI.run()
   ├─ service.quote(customerId)                     ← AC1 to AC5
   │  ├─ spotDao.findByCustomer(id)                 ← AC4
   │  ├─ cartService.view(customerId)               ← lines, RobotEstimator (AC3)
   │  ├─ orderDao.findStockProblems(customerId)     ← AC2 (fn_get_stock_problems)
   │  └─ DeliveryTimeRules (+ spot level)           ← AC5
   ├─ service.chooseDeliveryTime(quote, text)       ← AC6, AC7 (fn_count_free_robots), asked again if refused
   ├─ ask y/n
   ├─ service.placeOrder(customer, quote, time)     ← AC8 (fn_create_order, one call)
   └─ service.sendConfirmation(customer, order)     ← AC9 (FileEmailSender, after saving)
```

---

## 🔄 Sequence Diagram

![USLP16 sequence diagram](./sequence-diagram.svg)

Source: [sequence-diagram.puml](./sequence-diagram.puml)

---

## 🤖 Generative AI Use

- **Tool:** Claude (Anthropic).
- **Purpose:** support for this documentation (structure, decisions, tests and sequence diagram) and for the code of #325 to #330 (tests first, then the code), written one sub-issue at a time. The author reviewed every decision and ran all the tests on his computer.

---

## 🏁 Definition of Done (DoD)

- [x] Acceptance Criteria verified by someone other than the author (`doc/USLP16/qa-readme.md`, #332)
- [x] Javadoc and unit tests (TDD) written and passing (`mvn clean verify`)
- [x] Unfinished code behind a feature flag, no failing tests of this story in `main` (`feature.checkout`)
- [x] `doc/USLP16/readme.md` and `qa-readme.md` complete, with diagrams (`.puml` + SVG): readme done; `qa-readme.md` with the QA (#332)
- [x] Assigned Work table in `doc/readme.md` updated (DEV and QA)
- [x] Available from the Shopping application menu (option 2)
- [x] Runs on the local Oracle XE with no errors; every PL/SQL function tested with an anonymous block (NFR10)
- [x] Java access through DAO and PL/SQL API only: no stored procedures, no Oracle collections or records (NFR08, NFR09)
- [x] Java unit tests isolate the database with Mockito (NFR11)
- [x] Data model and data dictionary updated (NFR07): `SUB_ORDER.start_time` and `return_time` are in `02-schema.sql` and in the ER diagram (#490)
- [x] Images and figures in SVG (NFR05)
- [x] Estimate (h) and Spent (h) filled in the story and its sub-issues (9.8h)
