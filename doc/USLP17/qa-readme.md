# 🧪 QA & Test Documentation: [USLP17] Verify and process the new orders

* **User Story Reference:** [USLP17: Verify and process an order](./readme.md) (sub-issues #334 to #342; QA #343)
* **Author (DEV):** Tiago Teixeira
* **QA Lead / Owner:** Carlos Pires
* **Target Environment:** Windows 11, JDK 21 (IntelliJ IDEA 2025.3); Oracle XE 21c installed locally (`localhost:1521/XEPDB1`, user `SHOPROBOT`), database recreated with `02-schema.sql`, `03-base-data.sql` and `04-functions.sql`; the `DB_` variables set (NFR06).
* **Build / Release Version:** Sprint 3, `main` at `0225dc1`; TC-10 and TC-13 run again at `d65fef2`; re-test after the bugfix #469 at `38204bd` (TC-03, TC-08, TC-09, TC-14, TC-15, TC-16), tested on 2026-12-07
* **QA Status:** 🟢 **Passed** (BUG-01 to BUG-04 and BUG-06 fixed and re-tested; only BUG-05 remains, from another story)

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

* **Database** (SQL\*Plus as `SHOPROBOT`, from the repository folder):
  ```sql
  @database/02-schema.sql
  @database/03-base-data.sql
  @database/04-functions.sql
  SET SERVEROUTPUT ON
  -- the nine test scripts listed in TC-14
  ```
* **Build and unit tests:** IntelliJ, Maven goal `clean verify` on `JavaApp`.
* **Back-office:** `com.example.apptwo.Main`, option **12** (map with the elevators), option **7** (robot fleet, `data/robots.csv`) and option **14**.

### Test data

The data was prepared in SQL\*Plus after options 12 and 7, instead of the Shopping application, so that every order has known products, times and robots.

* **Stations with a place:** S003 on area 253 (Weeel, level 0) and S005 on area 8 (level 1).
* **Robots (READY):** R0013 in S003 (78%), R0002 in S005 (72%). For TC-03 also R0019 (91%) and R0014 (45%) in S005.
* **Products:** 2 (Pack de água, 9 kg, Continente) and 3 (Cafeteira, 3.5 kg, Worten) with stock 20; 4 (Cafeteira, FNAC) with stock 0.
* **Orders** (delivery spot area 254, Wizink, level 0; O00069 set to `CANCELLED` so that only these are in verification):

  | Order | Customer | Delivery | Lines |
  | :--- | :--- | :--- | :--- |
  | O90001 | C0102 | 13:00 | 1 × product 4 (no stock) |
  | O90002 | C0175 | 13:00 | 1 × product 3, 1 × product 2 |
  | O90003 | C0154 | 16:00 | 3 × product 2 (27 kg) |
  | O90004 | C0096 | 16:00 | 1 × product 3 |
  | O90005 | C0102 | 19:00 | 1 × product 3 |

  ```sql
  UPDATE ROBOT_STATION SET area_id = 253 WHERE station_id = 'S003';
  UPDATE ROBOT_STATION SET area_id = 8 WHERE station_id = 'S005';
  UPDATE ROBOT_STATION s SET level_id = (SELECT level_id FROM AREA WHERE area_id = s.area_id) WHERE station_id IN ('S003','S005');
  UPDATE PRODUCT SET stock = 20 WHERE product_id IN (2, 3);
  INSERT INTO CUSTOMER_ORDER (order_id, created_at, delivery_time, delivered_at, order_status, area_id, customer_id)
  VALUES ('O90001', SYSDATE, TRUNC(SYSDATE,'HH24') + 4/24, NULL, 'PENDING', 254, 'C0102');
  -- O90002 to O90005 in the same way; ORDER_ITEM 101 to 106 as in the table
  COMMIT;
  ```
* **Clean up:** the database is recreated with the three scripts.

SQL used to check the results:

```sql
SELECT order_id, order_status, cancel_reason FROM CUSTOMER_ORDER WHERE order_id LIKE 'O9%' ORDER BY 1;
SELECT order_id, sub_order_id, robot_id, start_time, return_time FROM SUB_ORDER WHERE order_id LIKE 'O9%' ORDER BY 1, 2;
SELECT s.sub_order_id, s.sequence_number, s.stop_type, a.name, s.estimated_arrival, s.estimated_battery
FROM STOP s JOIN AREA a ON a.area_id = s.area_id
WHERE s.sub_order_id IN (SELECT sub_order_id FROM SUB_ORDER WHERE order_id LIKE 'O9%')
ORDER BY s.sub_order_id, s.sequence_number;
SELECT product_id, stock FROM PRODUCT WHERE product_id IN (2, 3);
```

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1) | Orders to process | Functional | Test data | 1. Option 14 | The `PENDING` orders, by delivery time, with customer and spot; a number is asked | 🟢 | 2026-12-07 | — |
| **TC-02** (AC2, AC8) | Not enough stock | Functional | O90001 (product 4 with stock 0) | 1. Option 14 2. Choose O90001 | "Order ... cannot be fulfilled: There is not enough stock of ..."; status `CANCELLED` with `cancel_reason`; email in `emails/outbox.txt`; no question y/n | 🟢 | 2026-12-07 | — |
| **TC-03** (AC3) | Order split between robots | Functional | O90003 (27 kg); R0019 and R0014 READY | 1. Option 14 2. Choose O90003 3. `y` | "The order needs 2 robot(s)." and one plan per robot, each one with its products | 🟢 | 2026-12-07 | BUG-02, BUG-03 (fixed) |
| **TC-04** (AC4, AC5) | Path with a level change | Functional | O90004; R0002 in S005 (level 1) | 1. Option 14 2. Choose O90004 | Plan: start at the station, shops, elevator (enter) and elevator (exit) on the two levels, delivery, back at the station; arrival at the delivery = delivery time of the order | 🟢 | 2026-12-07 | BUG-03 (fixed) |
| **TC-05** (AC6) | No robot with enough battery | Functional | R0013 and R0002 at 10% | 1. Option 14 2. Choose O90005 | Cancelled: "No robot is available with enough battery."; email | 🟢 | 2026-12-07 | — |
| **TC-06** (AC4, AC6) | Times and battery of the plan | Functional | TC-04 | 1. Read the plan | Time and battery at every stop; battery goes down along the trip; first battery ≥ 20%; last battery ≥ 0% | 🟢 | 2026-12-07 | — |
| **TC-07** (A7) | Answer `n` | Functional | O90002 | 1. Option 14 2. Choose O90002 3. `n` | "Nothing was saved. The order stays in verification."; still `PENDING`; no sub-orders, no email | 🟢 | 2026-12-07 | — |
| **TC-08** (AC7, AC9) | Order processed | Functional | O90002 | 1. Option 14 2. Choose O90002 3. `y` | "Order ... will be delivered on ... at ..." with the products of each robot; status `ASSIGNED`; rows in `SUB_ORDER` (robot, start, return) and `STOP`; `PRODUCT.stock` lowered; same text in `emails/outbox.txt` | 🟢 | 2026-12-07 | — |
| **TC-09** (D3) | Robot already reserved | Functional | TC-08 done (R0013 reserved 12:24 to 13:11) | 1. Option 14 2. Choose O90003 | The reserved robot is not used | 🟢 | 2026-12-07 | BUG-02 (fixed) |
| **TC-10** (A1, D10) | Delivery time too soon | Functional | O90004 with `delivery_time = SYSDATE + 10/1440` | 1. Option 14 2. Choose O90004 | Cancelled: "The order cannot be prepared and delivered by HH:mm." | 🟢 | 2026-12-07 | — |
| **TC-11** | No orders | Functional | No `PENDING` order | 1. Option 14 | "There are no orders to process." | 🟢 | 2026-12-07 | — |
| **TC-12** | Invalid number and Enter | Functional | TC-01 | 1. `99` 2. `abc` 3. Enter | "Invalid option." twice; Enter goes back to the menu | 🟢 | 2026-12-07 | — |
| **TC-13** (D15) | Feature flag off | Functional | — | 1. Run with `-Dfeature.processOrders=false` 2. Option 14 | "This feature is not available yet." | 🟢 | 2026-12-07 | — |
| **TC-14** (NFR10) | Anonymous-block tests | PL/SQL | Scripts run | 1. Run the nine test scripts | Only `PASS`, no `FAIL` | 🟢 | 2026-12-07 | BUG-01 (fixed) |
| **TC-15** (NFR11) | Unit tests | Automated | — | 1. `clean verify` | BUILD SUCCESS, 0 failures | 🟡 | 2026-12-07 | BUG-05 |
| **TC-16** (AC7, D12) | Save an order with a level change | Functional | TC-03 and TC-04 | 1. Answer `y` to the plan of O90004 and of O90003 | Order `ASSIGNED` with its sub-orders and stops; if saving fails, nothing is saved | 🟢 | 2026-12-07 | BUG-03, BUG-04 (fixed) |

### Execution Log

* **TC-01 (AC1):** O90001 to O90005 listed by delivery time (13:00, 13:00, 16:00, 16:00, 19:00), each with its customer and `level 0, near Wizink`.
* **TC-02 (AC2, AC8):** `Order O90001 cannot be fulfilled: There is not enough stock of Cafeteira.`; `CANCELLED` with that `cancel_reason`; email to `c0102@test.invalid`; no question y/n.
* **TC-03 (AC3):** `The order needs 2 robot(s).`; R0019 carries 2 × Pack de água and R0002 carries 1; both start at S005 (level 1) at 15:32, go down by `elevator -2`, visit Continente, deliver at 15:59 and come back by `elevator -3` at 16:17 (R0019 91.0% → 82.2%, R0002 72.0% → 63.2%). R0014 (45%) was not chosen. R0013, free at 16:00, was not considered (BUG-02). Answering `y` gave `Error: Error saving the order O90003` (BUG-03).
* **TC-04 (AC4, AC5):** plan of O90004 with R0002: start at S005 level 1 at 15:40, `elevator -2` (enter) level 1 and (exit) level 0, Worten at 15:46, delivery near Wizink at 16:00 (= delivery time), back at S005 at 16:17. The plan is right, but it cannot be saved (TC-16).
* **TC-05 (AC6):** with R0013 and R0002 at 10%: `Order O90005 cannot be fulfilled: No robot is available with enough battery.`; `CANCELLED`; email. Batteries restored (78% and 72%).
* **TC-06 (AC4, AC6):** in TC-04 the battery goes down at every stop, from 72% to 64.6%; time and battery at every stop.
* **TC-07 (A7):** O90002 with `n`: `Nothing was saved. The order stays in verification.`; still `PENDING`; no sub-order and no email.
* **TC-08 (AC7, AC9):** O90002 with `y`: `ASSIGNED`; `SUB_ORDER` 6 with R0013, start 12:24:01, return 13:11:11; `STOP` 1 shop Worten 12:26 (77.66%), 2 shop Continente 12:44 (74.23%), 3 delivery Wizink 13:00 (71.17%); stock of products 2 and 3 from 20 to 19; email `Order O90002 will be delivered on 2026-12-07 at 13:00 at level 0, near Wizink. Robot R0013 brings: 1 x Pack de agua, 1 x Cafeteira`, the same text shown in the console.
* **TC-09 (D3):** R0013 was not used for O90003, but only because of BUG-02: the robot is left out even when its trip does not overlap the new one, so this test cannot show that D3 works.
* **TC-10 (A1, D10):** a first try with O00069 was cancelled for stock (`Televisor 55`), because the stock is checked first. With O90004 due 10 minutes later: `Order O90004 cannot be fulfilled: The order cannot be prepared and delivered by 09:43.`; `CANCELLED` with that reason.
* **TC-11:** `There are no orders to process.`
* **TC-12:** `99` and `abc` gave `Invalid option.`; Enter went back to the menu.
* **TC-13 (D15):** with `-Dfeature.processOrders=false`, option 14 printed `This feature is not available yet.`
* **TC-14 (NFR10):** `04-functions.sql` did not create `fn_get_free_robots` (BUG-01); after running `@database/functions/fn_get_free_robots.sql` by hand, the nine scripts gave 36 `PASS` and no `FAIL`.
* **TC-15 (NFR11):** the 70 tests of the story pass; the build ends in `BUILD FAILURE` because of one test of another story (BUG-05).
* **TC-16 (AC7, D12):** O90004 and O90003 gave `Error: Error saving the order ...`. Both stayed `PENDING`, with no `SUB_ORDER` rows and the stock unchanged, so the rollback of D12 works.

**Re-test after the bugfix #469 (`f62efb3`, `38204bd`), 2026-12-07 15:00.** Database recreated with the three scripts; options 12 and 7; same stations, stock 20; O90002, O90004 and O90005 due at 19:00 and O90003 (3 × Pack de água) at 22:00.

* **TC-14:** `04-functions.sql` created every function (`No errors.`, BUG-01 fixed); `test-fn_add_stop.sql` 6 `PASS` (new: elevator without an area on the level, level kept), `test-fn_is_robot_free.sql` 2 `PASS` (new function), `test-fn_get_free_robots.sql` 3 `PASS`.
* **TC-15:** `shared-library` 760 tests, 0 failures (`RobotChooserTest` 10, `OrderProcessingServiceTest` 10, `JdbcOrderProcessingDaoTest` 11); `app-one` 69, 0 failures; `app-two` 174, 1 failure (BUG-05, another story).
* **TC-08:** O90002 → R0013 (S003), 18:24 to 19:11, Worten, Continente, Wizink at 19:00; `ASSIGNED`.
* **TC-09:** with R0002 in `MAINTENANCE`, O90004 (same time as O90002) was cancelled with `No regular robot is available.`: R0013, reserved 18:24 to 19:11, was not used.
* **TC-16 / TC-04:** O90005 → R0002 from S005 (level 1): `elevator -2` enter (level 1) and exit (level 0), Worten, Wizink at 19:00, `elevator -3` back; **saved**, `ASSIGNED`. The `STOP` rows keep `level_number` 1 and 0 for the elevator stops (BUG-03 fixed).
* **TC-03:** O90003 at 22:00: `The order needs 2 robot(s).`; R0013 (2 × Pack de água, 21:37 to 22:11) and R0002 (1 × Pack de água, 21:32 to 22:17, with the elevators); **both already had a trip at 19:00** and were used, because the trips do not overlap (BUG-02 fixed); saved, `ASSIGNED`, sub-orders 8 and 9.
* **Database after the re-test:** O90002, O90003 and O90005 `ASSIGNED`, O90004 `CANCELLED` with its reason; 4 sub-orders (6 to 9) and 17 stops; stock of product 2 from 20 to 16 and of product 3 from 20 to 18, as expected.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| BUG-01 | `database/04-functions.sql` line 41 was `@database/functions/fn_get_free_robots.sqlata@database/...`, so SQL\*Plus gave `SP2-0310` and `fn_get_free_robots` was not created. | High | High | Fixed | `8dc289e` | ✅ |
| BUG-02 | `OrderProcessingService` (line 71) looks for free robots from **now** to the delivery time + 2 h. A robot with an earlier trip in that window is left out even when the trips do not overlap (R0013, busy 12:24 to 13:11, was not used for a delivery at 16:00, so O90003 was cancelled with `No robot is available for this order.`). This goes against D3: a robot is reserved only during its trip. | High | High | Fixed | `f62efb3` (#469) | ✅ |
| BUG-03 | `fn_add_stop` finds an elevator stop by the elevator name **and the level**, but the elevators of the map only have areas on levels -4 to -2. A stop at an elevator on level 0 or 1 is not found (`-20003`), so no order with a level change can be saved (O90003, O90004). | High | High | Fixed | `f62efb3` (#469) | ✅ |
| BUG-04 | When saving fails, the console only shows `Error: Error saving the order O....`, without the reason from the database. | Low | Medium | Fixed | `f62efb3` (#469) | ✅ (code review: the reason of the database is added to the message) |
| BUG-05 | `BackOfficeConsoleUITest.option10SearchesTheLoadedMap` fails on Windows with `JAVA_TOOL_OPTIONS=-Dfile.encoding=IBM850` (accent of "O Boticário"). Not USLP17; already reported in the USLP15 QA. | Medium | Medium | Open | — | ⏳ |
| BUG-06 | The Generative AI section of `readme.md` was changed to `Claude (Anthropic) Claude, used as support for the documentation and the design.`: the word "Claude" is repeated and the link to `doc/ai-usage-log.md` was removed. | Low | Low | Fixed | `f62efb3` (#469) | ✅ |
| BUG-07 | The commit of the bugfix (`f62efb3`) says `(#NUMERO)` instead of `#469`, so it is not linked to the issue. | Low | Low | Open | — | — |

**Known limitations (from the readme):**
* Shops visited by nearest neighbour: good order, not always the best.
* An elevator is assumed to serve every level at one point; when the elevator has no area on a level, the stop uses another area of it and keeps its level in `STOP.level_number` (bugfix #469).
* Straight lines between points; no charging between trips.
* The battery rule (A3) is the team's reading of the statement until the forum answers.
* The stations of the base data have no place, so their robots are not used.

---

## 🤖 Unit Tests

* **Related App:** JavaApp (`app-two`, `shared-library`) and `database/`
* **Related Code:** `com.example.delivery` (`MallPoint`, `TripRules`, `SubOrderSplitter`, `RoutePlanner`, `TripPlanner`, `TripPlan`, `RobotChooser`, `OrderProcessingService`), `JdbcOrderProcessingDao`, `ProcessOrdersUI`, `BackOfficeConsoleUI`, the nine PL/SQL functions of the readme
* **Automated Tests:** `MallPointTest` (7), `TripRulesTest` (6), `SubOrderSplitterTest` (9), `RoutePlannerTest` (6), `TripPlannerTest` (6), `RobotChooserTest` (8), `OrderProcessingServiceTest` (9, Mockito), `JdbcOrderProcessingDaoTest` (9, Mockito), `ProcessOrdersUITest` (8, fakes), `BackOfficeProcessOptionTest` (2): 70 tests; nine anonymous-block test scripts
* **Execution:** `clean verify` (JDK 21) and the nine test scripts
* **Author result:** all tests passing; anonymous blocks with only `PASS` (2026-12-07)
* **QA result:** after the bugfix #469, the 760 tests of `shared-library` pass (the USLP17 ones now 73, with `RobotChooserTest` 10, `OrderProcessingServiceTest` 10, `JdbcOrderProcessingDaoTest` 11) and the anonymous blocks of `fn_add_stop`, `fn_is_robot_free` and `fn_get_free_robots` give only `PASS` (TC-14, TC-15).

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 16 of 16
* **Passed:** 15
* **Passed with remarks:** 1 (TC-15, BUG-05 of another story)
* **Failed:** 0 (TC-16 failed before the bugfix #469 and passed in the re-test)
* **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Orders to process | 🟢 PASS | TC-01, TC-11, TC-12 | |
| AC2 - Stock | 🟢 PASS | TC-02 | |
| AC3 - Sub-orders and robots | 🟢 PASS | TC-03 | Robots with an earlier trip are used again after the bugfix #469 |
| AC4 - Path and duration | 🟢 PASS | TC-04, TC-06 | |
| AC5 - Start of each trip | 🟢 PASS | TC-04, TC-10 | |
| AC6 - Robots with enough battery | 🟢 PASS | TC-05, TC-06, TC-09 | A reserved robot is not used (D3) |
| AC7 - Order processed | 🟢 PASS | TC-08, TC-16 | Saved on one level and with a level change (bugfix #469) |
| AC8 - Order cancelled | 🟢 PASS | TC-02, TC-05, TC-10 | |
| AC9 - Message and plan shown | 🟢 PASS | TC-03, TC-08 | |

### Code Review

* [x] Javadoc on classes and methods
* [x] DAO pattern and PL/SQL API only: no SQL in Java, no procedures, collections or records (NFR08, NFR09)
* [x] No `COMMIT` inside the functions
* [x] Saving a processed order is one transaction (D12, TC-16)
* [x] No business rules in the UI: it only prints the result and the messages
* [x] Unit tests isolate the database (NFR11)
* [x] Feature flag works (TC-13)
* [ ] No failing tests in `main`: one failure in another story (TC-15, BUG-05)

### Final QA Recommendation

> USLP17 is approved. In the first run, orders with a level change could not be saved (BUG-03) and a robot with an earlier trip was never used (BUG-02). The author fixed both in the bugfix #469, together with BUG-04 and BUG-06, and the re-test passed: TC-03, TC-09 and TC-16 now pass, the stops keep their level, and the 760 Java tests and the anonymous blocks pass. Only BUG-05 (another story) and BUG-07 (commit message) remain.

* [x] **QA Sign-off Approved**
* **Signed By:** Carlos Pires
* **Date:** 2026-12-07
