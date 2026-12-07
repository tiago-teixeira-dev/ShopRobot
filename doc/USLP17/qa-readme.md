# 🧪 QA & Test Documentation: [USLP17] Verify and process the new orders

* **User Story Reference:** [USLP17: Verify and process an order](./readme.md) (sub-issues #334 to #342; QA #343)
* **Author (DEV):** Tiago Teixeira
* **QA Lead / Owner:** Carlos Pires
* **Target Environment:** _(OS)_, JDK 21, local Oracle XE 21c in Docker (NFR06), `SHOPROBOT` schema with `02-schema.sql`, `03-base-data.sql` and `04-functions.sql`
* **Build / Release Version:** Sprint 3, `main` at commit _(hash)_
* **QA Status:** ⏳ **To run.**

---

## 🎯 QA Strategy & Scope

### In-Scope
* List of the orders in verification and choice of one (AC1).
* Stock checked again (AC2).
* Split into sub-orders and number of robots (AC3).
* Path and duration of each robot: station, shops, elevators, delivery spot, back to the station (AC4).
* Start of each trip worked back from the delivery time (AC5).
* Robots used only with a station, at least 20% at departure and enough battery for the whole trip (AC6).
* Order processed: robots reserved, stock taken out, status `ASSIGNED`, email (AC7).
* Order cancelled with the reason, email (AC8).
* Same message for the System Operator and the customer, and the plan of each robot (AC9).
* PL/SQL functions of the story and their anonymous-block tests (NFR08, NFR09, NFR10).
* Feature flag `feature.processOrders` (D15).
* Unit tests isolated from the database with Mockito or fakes (NFR11).

### Out-of-Scope
* The checkout that creates the orders (USLP16), the stations (USLP14) and the robot import (USLP15): used only to prepare the data.
* The export of the processed orders (USLP18).
* The answers of the forum to A3, A4 and A6 of the readme.

---

## 🛠️ Test Environment & Setup

* **Database:** Oracle XE running, `DB_URL`, `DB_USER` and `DB_PASSWORD` set (see `doc/NFR06/setup-guide.md`).
* **Scripts**, connected as SHOPROBOT, from the repository folder:
  ```
  @database/02-schema.sql
  @database/03-base-data.sql
  @database/04-functions.sql
  @database/tests/test-fn_get_orders_to_process.sql
  @database/tests/test-fn_get_order_lines.sql
  @database/tests/test-fn_get_free_robots.sql
  @database/tests/test-fn_get_elevators.sql
  @database/tests/test-fn_create_sub_order.sql
  @database/tests/test-fn_add_sub_order_item.sql
  @database/tests/test-fn_add_stop.sql
  @database/tests/test-fn_set_order_assigned.sql
  @database/tests/test-fn_cancel_order.sql
  ```
* **Build and tests**, from the `JavaApp` folder: `mvn -B clean verify`
* **Run the back-office**, from the `JavaApp` folder: `mvn -q -pl shared-library install -DskipTests` and then `mvn -q -pl app-two exec:java`.

### Test data (prepare before TC-01)

The stations of the base data (`S001` to `S006`) have no place, so their robots are never used (readme, known limitations). Prepare the data with the applications:

1. **Back-office option 12:** import the GeoJSON of NorteShopping (shops and elevators with their point).
2. **Back-office option 6:** import a test catalogue for two shops on **different levels**, so that TC-04 has a level change.
3. **Back-office option 16:** register at least one station (USLP14), near a place of level 0.
4. **Back-office option 7:** import the robots into that station (USLP15): at least two regular robots with more than 20% battery and one refrigerated robot.
5. **Shopping application:** register a customer, set the delivery spot (USLP13), put products in the cart and check out (USLP16) with a delivery time at least 2 hours from now. Repeat to have the orders of the test cases.
6. For TC-02 and TC-05, change the data in SQL\*Plus after the checkout (for example `UPDATE PRODUCT SET stock = 0 WHERE ...;` or `UPDATE ROBOT SET battery_level = 15 WHERE ...;` and `COMMIT;`).

Write the ids used (orders, robots, station) in the execution log.

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1) | Orders to process | Functional | Test data | 1. Option 14 | The `PENDING` orders, by delivery time, with customer and spot; a number is asked | ⏳ | | |
| **TC-02** (AC2, AC8) | Not enough stock | Functional | Order with a product whose stock was lowered below the quantity | 1. Option 14 2. Choose the order | "Order ... cannot be fulfilled: There is not enough stock of ..."; status `CANCELLED` with `cancel_reason`; email in `emails/outbox.txt`; no question y/n | ⏳ | | |
| **TC-03** (AC3) | Order split between robots | Functional | Order heavier than one robot (for example more than 30 kg of regular products) | 1. Option 14 2. Choose the order | "The order needs 2 robot(s)." and one plan per robot, each one with its products | ⏳ | | |
| **TC-04** (AC4, AC5) | Path with a level change | Functional | Order with shops on two levels | 1. Option 14 2. Choose the order | Plan: start at the station, shops, elevator (enter) and elevator (exit) on the two levels, delivery, back at the station; arrival at the delivery = delivery time of the order | ⏳ | | |
| **TC-05** (AC6) | No robot with enough battery | Functional | Every free robot of the class below 20% | 1. Option 14 2. Choose the order | Cancelled: "No robot is available with enough battery."; email | ⏳ | | |
| **TC-06** (AC4, AC6) | Times and battery of the plan | Functional | TC-04 | 1. Read the plan | Time and battery at every stop; battery goes down along the trip; first battery ≥ 20%; last battery ≥ 0% | ⏳ | | |
| **TC-07** (A7) | Answer `n` | Functional | Valid order | 1. Option 14 2. Choose the order 3. `n` | "Nothing was saved. The order stays in verification."; still `PENDING`; no sub-orders, no email | ⏳ | | |
| **TC-08** (AC7, AC9) | Order processed | Functional | Valid order | 1. Option 14 2. Choose the order 3. `y` | "Order ... will be delivered on ... at ..." with the products of each robot; status `ASSIGNED`; rows in `SUB_ORDER` (robot, start, return) and `STOP`; `PRODUCT.stock` lowered; same text in `emails/outbox.txt` | ⏳ | | |
| **TC-09** (D3) | Robot already reserved | Functional | TC-08 done; a second order at the same delivery time that needs the same robot, and no other robot of the class | 1. Option 14 2. Choose the second order | The reserved robot is not used; the order is cancelled ("No regular robot is available." or "No robot is available for this order.") | ⏳ | | |
| **TC-10** (A1, D10) | Delivery time too soon | Functional | Order whose delivery time is less than 60 minutes plus the trip from now (change `delivery_time` in SQL\*Plus) | 1. Option 14 2. Choose the order | Cancelled: "The order cannot be prepared and delivered by HH:mm." | ⏳ | | |
| **TC-11** | No orders | Functional | No `PENDING` order | 1. Option 14 | "There are no orders to process." | ⏳ | | |
| **TC-12** | Invalid number and Enter | Functional | TC-01 | 1. `99` 2. `abc` 3. Enter | "Invalid option." twice; Enter goes back to the menu | ⏳ | | |
| **TC-13** (D15) | Feature flag off | Functional | — | 1. Run with `-Dfeature.processOrders=false` 2. Option 14 | "This feature is not available yet." | ⏳ | | |
| **TC-14** (NFR10) | Anonymous-block tests | PL/SQL | Scripts run | 1. Run the nine test scripts | Only `PASS`, no `FAIL` | ⏳ | | |
| **TC-15** (NFR11) | Unit tests | Automated | — | 1. `mvn -B clean verify` | BUILD SUCCESS, 0 failures | ⏳ | | |

### Execution Log

* **TC-01 (AC1):**
* **TC-02 (AC2, AC8):**
* **TC-03 (AC3):**
* **TC-04 (AC4, AC5):**
* **TC-05 (AC6):**
* **TC-06 (AC4, AC6):**
* **TC-07 (A7):**
* **TC-08 (AC7, AC9):**
* **TC-09 (D3):**
* **TC-10 (A1, D10):**
* **TC-11:**
* **TC-12:**
* **TC-13 (D15):**
* **TC-14 (NFR10):**
* **TC-15 (NFR11):**

SQL to check the results of TC-02, TC-07 and TC-08 (replace the order id):

```sql
SELECT order_id, order_status, cancel_reason FROM CUSTOMER_ORDER WHERE order_id = 'O....';
SELECT sub_order_id, robot_id, refrigerated, start_time, return_time FROM SUB_ORDER WHERE order_id = 'O....';
SELECT s.sub_order_id, s.sequence_number, s.stop_type, a.name, s.estimated_arrival, s.estimated_battery
FROM STOP s JOIN AREA a ON a.area_id = s.area_id
WHERE s.sub_order_id IN (SELECT sub_order_id FROM SUB_ORDER WHERE order_id = 'O....')
ORDER BY s.sub_order_id, s.sequence_number;
```

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| | | | | | | |

**Known limitations (from the readme):**
* Shops visited by nearest neighbour: good order, not always the best.
* An elevator is assumed to serve every level at one point.
* Straight lines between points; no charging between trips.
* The battery rule (A3) is the team's reading of the statement until the forum answers.
* The stations of the base data have no place, so their robots are not used.

---

## 🤖 Unit Tests

* **Related App:** JavaApp (`app-two`, `shared-library`) and `database/`
* **Related Code:** `com.example.delivery` (`MallPoint`, `TripRules`, `SubOrderSplitter`, `RoutePlanner`, `TripPlanner`, `TripPlan`, `RobotChooser`, `OrderProcessingService`), `JdbcOrderProcessingDao`, `ProcessOrdersUI`, `BackOfficeConsoleUI`, the nine PL/SQL functions of the readme
* **Automated Tests:** `MallPointTest` (7), `TripRulesTest` (6), `SubOrderSplitterTest` (9), `RoutePlannerTest` (6), `TripPlannerTest` (6), `RobotChooserTest` (8), `OrderProcessingServiceTest` (9, Mockito), `JdbcOrderProcessingDaoTest` (9, Mockito), `ProcessOrdersUITest` (8, fakes), `BackOfficeProcessOptionTest` (2): 70 tests; nine anonymous-block test scripts
* **Execution:** `mvn -B clean verify` and the nine test scripts
* **Author result:** all tests passing; anonymous blocks with only `PASS` (2026-12-07)
* **QA result:** _(to fill)_

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:**
* **Passed:**
* **Failed:**
* **Blocked:**

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Orders to process | ⏳ | TC-01, TC-11, TC-12 | |
| AC2 - Stock | ⏳ | TC-02 | |
| AC3 - Sub-orders and robots | ⏳ | TC-03 | |
| AC4 - Path and duration | ⏳ | TC-04, TC-06 | |
| AC5 - Start of each trip | ⏳ | TC-04, TC-10 | |
| AC6 - Robots with enough battery | ⏳ | TC-05, TC-06, TC-09 | |
| AC7 - Order processed | ⏳ | TC-08 | |
| AC8 - Order cancelled | ⏳ | TC-02, TC-05, TC-10 | |
| AC9 - Message and plan shown | ⏳ | TC-03, TC-08 | |

### Code Review

* [ ] Javadoc on classes and methods
* [ ] DAO pattern and PL/SQL API only: no SQL in Java, no procedures, collections or records (NFR08, NFR09)
* [ ] No `COMMIT` inside the functions
* [ ] Saving a processed order is one transaction (D12)
* [ ] No business rules in the UI: it only prints the result and the messages
* [ ] Unit tests isolate the database (NFR11)
* [ ] Feature flag works (TC-13)
* [ ] No failing tests in `main` (TC-15)

### Final QA Recommendation

> _(to fill: Pass / Pass with remarks / Fail, and why)_

* [ ] **QA Sign-off Approved**
* **Signed By:** Carlos Pires
* **Date:**