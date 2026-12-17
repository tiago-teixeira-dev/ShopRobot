# [USLP17] Verify and process an order: split it, plan the robot trips and reserve the robots

- **Priority:** P0
- **Story Points:** L (17 h: DEV 15.5 h + QA 1.5 h)
- **Sub-issues:** #334 to #343 (#343 is the QA, by Carlos Pires)
- **Module / Component:** Back-office / `app-two`, `shared-library`, `database/`
- **Status:** Done (QA #343 by Carlos Pires on 2026-12-07: Passed; BUG-05 is in another story; see [qa-readme.md](./qa-readme.md))

---

## 👤 User Story Description

**As a** System Operator,
**I want to** check each new order, split it among robots, plan their trips and reserve them, or cancel the order with a reason,
**So that** the orders that can be delivered are fulfilled on time and the customers know what will happen.

The System Operator lists the orders in verification and processing and chooses one. The system checks the stock again, splits the order into sub-orders when needed and chooses one robot for each sub-order. For each robot it calculates the trip: from its station to each shop, using the elevators to change level, to the delivery spot and back to its station. If every sub-order has a robot, the robots are reserved and the customer is told, also by email, which products each robot brings. Otherwise the order is cancelled and the customer is told why. The System Operator sees the same message and, for a processed order, the plan of each robot.

**Source:** Project statement, Sprint 3, USLP17. Persona: "Logistics Operator" in the statement = System Operator.

---

## 🚦 Definition of Ready (DoR)

- [x] **Clear User Story:** *As a / I want to / So that* format, persona System Operator.
- [x] **Acceptance Criteria Defined:** AC1 to AC9, copied from the issue.
- [x] **Dependencies Identified:** USLP16 (orders created at checkout), USLP15 (robots in their stations), USLP14 (stations with a place), USLP13 (delivery spot). See *Contract with USLP14, USLP15 and USLP16*.
- [x] **Inputs/Outputs Mapped:** see the sections below.
- [x] **Estimation Complete:** Size L, sub-issues #334 to #343 (17 h).
- [x] **Order statuses and new columns agreed in the team** (D1, D2).
- [x] **Back-office option number agreed:** `14` (D15).
- [ ] **Forum questions posted** (A3, A4, A6).

---

## 💬 Customer Specifications & Clarifications

Rules of the statement:

| Rule | Value |
| :--- | :--- |
| Speed of the robot | 3 km/h (50 m per minute), straight lines between the points |
| Preparation of the order by the shops | 60 minutes |
| Each shop visit | 10 minutes |
| Each level change by elevator | 5 minutes |
| Wait at the delivery spot | 10 minutes after the delivery time |
| Battery at 100% | 30 km of range and about 8 hours of use outside the station |
| Minimum battery at departure | 20% |
| Robots that can be used | assigned to a station, with at least 20% at departure and enough battery for the whole trip; each one returns to its station |

Rules kept from USLP12 (client answers in the forum, Sprint 2): refrigerated robots only carry refrigerated products; only robots that carry at most 30 kg and 80 litres; the order cannot be accepted with more than 3 robots or more than 1 refrigerated robot.

### Assumptions (to be confirmed in the forum)

| ID | Assumption | Reason |
| :--- | :--- | :--- |
| A1 | The 60 minutes count from the moment the order is processed: the robot may reach its **first shop** only 60 minutes after the processing. | "The shops need 60 minutes to prepare the order." |
| A2 | The robot must reach the delivery spot **at** the delivery time; the trip start is worked back from it (AC5). The robot leaves the spot 10 minutes after the delivery time. | "The start of each trip is worked back from the delivery time chosen by the customer." |
| A3 | Battery use: **moving** uses `distance / 30 km × 100%`; **stopped outside the station** (shop visits, the wait at the spot) uses `minutes / 480 × 100%`; a level change uses the 5 minutes as stopped time. They are added. | One reading of "30 km of range and about 8 hours of use at 100%, also used while it is stopped outside the station" that does not count the moving time twice. **To ask in the forum.** |
| A4 | An elevator serves every level of the mall; its point is the average of the points of its areas. | USLP07 saves the elevator areas but not the levels each one serves; in the map the elevators only have areas on levels -4 to -2 (QA #343). **To confirm with the data.** |
| A5 | The battery at departure is the current `ROBOT.battery_level`; charging before the trip is not simulated. | The fleet data has only the current value. |
| A6 | Stock is checked again when the order is verified and **taken out** (`PRODUCT.stock`) when the order is processed. A cancelled order takes nothing. | "The system checks the stock again." Answered by the client on 03/12 ("USLP16 / USLP17 – when is the stock reserved?"): reserving at USLP16 and putting the products back if USLP17 fails, or checking at USLP16 and reserving only at USLP17, are both acceptable. We take the second one. |
| A7 | When the System Operator does not confirm (AC7 "When I confirm"), nothing changes and the order stays in verification. | Confirmation is asked before the robots are reserved. |
| A8 | A robot must be back at its station with at least **10%** of battery (`TripRules.MIN_RETURN_BATTERY`). | Client, forum 07/12 and 09/12: besides the 20% at departure, "consider some minimum battery for returning"; "greater than 0% may be too low", use industry practice or a value that can be set in one place. We did not find a standard for this robot: 10% is our assumption (a lithium-ion pack is not used down to empty), and it is one constant. |

---

## ✅ Acceptance Criteria

- [x] **AC1 - Orders to process:** Given I am a System Operator, When I open the orders to process, Then I see the orders in verification and processing and I choose one.
- [x] **AC2 - Stock:** Given I am a System Operator and I chose an order, When it is verified, Then the system checks that there is stock for all its products.
- [x] **AC3 - Sub-orders and robots:** Given I am a System Operator and an order that does not fit in one robot, When it is processed, Then it is split into sub-orders and I see how many robots it needs.
- [x] **AC4 - Path and duration of each robot:** Given I am a System Operator and an order split into sub-orders, When it is processed, Then the path of each robot (its station, the shops, the elevators, the delivery spot and back to its station) and its duration are calculated with the real straight-line distances at 3 km/h, 60 minutes to prepare the order, 10 minutes per shop visit, 5 minutes per level change by elevator, and 10 minutes at the delivery spot after the delivery time.
- [x] **AC5 - Start of each trip:** Given I am a System Operator, When the trips are planned, Then the start of each robot's trip is calculated from the delivery time chosen by the customer.
- [x] **AC6 - Enough robots with enough battery:** Given I am a System Operator, When the robots are chosen, Then only robots assigned to a station that have at least 20% battery at departure and enough battery for the whole trip (30 km of range at 100%, about 8 hours of use outside the station) are used, and each one returns to its station with at least 10% (A8).
- [x] **AC7 - Order processed:** Given I am a System Operator and every sub-order has a robot, When I confirm the processing, Then the robots are reserved, the order is processed, and the customer is told, also by email, that it will be delivered at the chosen time, with the products that each robot brings.
- [x] **AC8 - Order cancelled:** Given I am a System Operator and the order cannot be fulfilled, When it is processed, Then the order is cancelled with no further processing, and the customer is told, also by email, why it cannot be fulfilled.
- [x] **AC9 - Message and plan shown:** Given I am a System Operator, When the processing ends, Then I see the same message as the customer and, if the order was processed, the plan of each robot: its stops, the time and the estimated battery at each stop, and the products it carries.

The boxes mark the acceptance criteria implemented by the developer; the verification is in [qa-readme.md](./qa-readme.md).

---

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | Order statuses (existing `CHECK` of `CUSTOMER_ORDER.order_status`): **in verification = `PENDING`** (written by USLP16), **processed = `ASSIGNED`**, **cancelled = `CANCELLED`**. | No change to the `CHECK`; USLP16 and USLP18 use the same values. |
| **D2** | New columns (NFR07): `CUSTOMER_ORDER.cancel_reason VARCHAR2(200)`; `SUB_ORDER.start_time` and `SUB_ORDER.return_time TIMESTAMP(0)`; `STOP.stop_type VARCHAR2(10)` (`shop`, `elevator`, `delivery`), `STOP.estimated_battery NUMBER(5,2)` and `STOP.level_number NUMBER(4,2)` (the level of the stop, D8). | AC8 (reason), AC5 (start), AC9 (time and battery at each stop), USLP18 (type of each stop). The type is stored because the delivery spot may be a shop area (FNAC). |
| **D3** | **Reservation** = the sub-order itself: `SUB_ORDER.robot_id` with `start_time` (the robot leaves its station) and `return_time` (it is back). A robot is **free** for a trip when no sub-order of an `ASSIGNED` or `IN_DELIVERY` order uses it in a window that overlaps the trip, from its `start` to its `return`. The robots are first read for the time every trip is at the delivery spot (`delivery time` to `delivery time + 10 min`); the exact window of each trip is only known after it is planned, so `RobotChooser` checks it robot by robot (`fn_is_robot_free`). A robot with another trip earlier or later in the day can be used (QA #343). `ROBOT.robot_state` is not changed (the trip is in the future). | Same rule as `fn_count_free_robots` of USLP16, so the checkout and the processing agree. Several orders on the same day can use the same robot at different times. |
| **D4** | Robots that can be used: `READY`, or `CHARGING` with at least 20% battery, in a station with a place (`ROBOT_STATION.area_id`), at most 30 kg and 80 l, free in the window (D3), battery at departure ≥ 20% and battery at the return ≥ 10% (AC6, A3, A5, A8). | AC6 and the client's answer of 07/12 ("USLP17 CHARGING status"): a robot that is charging can be used if it has enough battery and is free in the window. `BUSY` and `MAINTENANCE` robots are not used. Without a place the station has no point and no route can be planned. |
| **D5** | **Split (AC3):** refrigerated and regular products apart (forum USLP12). In each class, the units are sorted by weight (heaviest first) and put in the first sub-order where they fit (**First Fit Decreasing**), with the weight and volume of the largest free robot of that class. More than 3 sub-orders, or more than 1 refrigerated, cancels the order (rule of USLP12). | Simple, deterministic and easy to test; good packing in practice. Same limits as the cart. |
| **D6** | **Robot of each sub-order:** among the free robots of its class that carry its weight and volume, have enough battery and arrive in time, the one with the **latest start** (the shortest trip, so the closest station), then the highest battery, then the smallest id. A robot is used only once per order. | Shorter trips use less battery and leave the other robots free. The choice is always the same for the same data. |
| **D7** | **Path (AC4):** station → shops → delivery spot → station. Shops are visited by **nearest neighbour**: from the current point, the next shop is the closest one. | Easy to explain and test; the best order (travelling salesman) is not needed for a few shops. |
| **D8** | **Level change:** from a point on level `a` to a point on level `b`, the robot goes to the elevator that gives the shortest `d(P, E) + d(E, Q)`, then takes it: 5 min, no distance (A4). On the route it is **two stops** of type `elevator`: one on level `a` (enter) and one on level `b` (exit). Each stop is saved on the area of that elevator on its level or, when the elevator has no area on that level (A4), on another area of the same elevator; the level of the stop is kept in `STOP.level_number`, so the export (USLP18) writes the real level. | The robot control application (USAC06, USAC08) needs the level where it enters and where it leaves. |
| **D9** | **Distance** between two points = haversine formula (Earth radius 6 371 000 m), in metres. Same level or not, only the horizontal distance counts. | "Real straight-line distances" between longitude/latitude points. |
| **D10** | **Times (AC5):** `arrival at spot = delivery time`. The start is worked back: `start = delivery time − (moving minutes + 10 × shops + 5 × level changes)` before the spot. Then the robot goes forward from the start: it leaves the spot 10 minutes after the delivery time and moves back to its station. If the first shop is reached before `processing time + 60 min` (A1), or the start is before the processing, the sub-order cannot be done in time. | AC4, AC5. All the minutes come from `TripRules`. |
| **D11** | `TripRules` holds every number of the statement as a constant (3 km/h, 60, 10, 5, 10, 30 km, 480 min, 20% at departure, 10% at the return). | If the forum changes a value, one line changes (same as `DeliveryTimeRules`, USLP12 D7). |
| **D12** | The whole plan is calculated **in Java** (domain, without the database) and only then saved. Saving a processed order (sub-orders, items, stops, stock, status) is **one transaction** (`PlsqlDao.inTransaction`). | Rules tested without the database (NFR11); no half-processed order. |
| **D13** | **Cancellation (AC8):** the first rule that fails gives the reason, in this order: missing stock (with the product); no free robot of a class; a unit that no robot can carry; more than 3 robots; more than 1 refrigerated robot; no robot for a sub-order; no robot with enough battery; not enough time; no robot free for the whole trip. The order becomes `CANCELLED` with `cancel_reason`; nothing else is saved. | "Cancelled with no further processing." One clear reason. |
| **D14** | **Email:** interface `EmailSender`; the stub `FileEmailSender` appends each email to `emails/outbox.txt` (to, subject, body). The same text is printed for the System Operator (AC9). | Planning decision: emails go through a stub that writes to a file. Shared with USLP16. |
| **D15** | Back-office option **14 - Verify and process the new orders**. Feature flag `feature.processOrders`, read when the option is chosen. Off: "This feature is not available yet." | Lesson of Sprint 2: agree the numbers early; trunk-based development. |
| **D16** | Business-rule errors are `IllegalArgumentException`; database errors are `DaoException`. A cancellation is **not** an error: it is a result (`ProcessingResult` with a `reason`). Inside the planning, a broken rule is an `OrderRejectedException` that becomes that reason. | Same as USLP10 D11. |

---

## 🤝 Contract with USLP14, USLP15 and USLP16

| From | What USLP17 needs | Where |
| :--- | :--- | :--- |
| USLP16 (checkout) | Order in `PENDING`, with `delivery_time`, `area_id` = delivery spot (USLP13), `customer_id`; one `ORDER_ITEM` per product with `quantity` and `unit_price`. | `CUSTOMER_ORDER`, `ORDER_ITEM` |
| USLP15 (robots) | Each robot with `station_id`, `battery_level`, `robot_state`, `max_weight`, `max_volume`, `refrigerated`. | `ROBOT` |
| USLP14 (stations) | Each station with its place (`ROBOT_STATION.area_id`); the level and the point of that place locate the station. | `ROBOT_STATION`, `AREA` |
| USLP07 (places) | Shops and elevator areas with their point (`AREA.longitude`, `AREA.latitude`). | `AREA` |
| USLP18 (export) | Reads `SUB_ORDER.start_time`, `STOP` (`sequence_number`, `stop_type`, `area_id`, `estimated_arrival`), with the delivery as the last stop. | written here |

---

## 🗄️ PL/SQL API (NFR08)

No `COMMIT` inside the functions; no procedures, collections or records (NFR09). One file per function in `database/functions/`, added to `database/04-functions.sql`; each one tested with an anonymous block in `database/tests/`, ending with `ROLLBACK` (NFR10). Only constructs taught in BDDAD.

| Function | Parameters (in this order) | Returns | Errors |
| :--- | :--- | :--- | :--- |
| `fn_get_orders_to_process` | – | `SYS_REFCURSOR`: the `PENDING` orders with the customer, the delivery time and the spot (name, level, point), by delivery time | – |
| `fn_get_order_lines` | order id | `SYS_REFCURSOR`: `order_item_id`, product (`product_id`, `product_name`, `weight`, `volume`, `refrigerated`, `stock`), `quantity`, shop (`shop_name`, `shop_level`, `shop_longitude`, `shop_latitude`) | `-20002` id missing; `-20003` order not found |
| `fn_get_free_robots` | start, end | `SYS_REFCURSOR`: `robot_id`, `battery`, `max_weight`, `max_volume`, `refrigerated`, `station_id`, `station_level`, `station_longitude`, `station_latitude`; the robots of D4, free in `[start, end]` (D3) | `-20002` value missing; `-20004` start after end |
| `fn_is_robot_free` | robot id, start, end | `NUMBER`: 1 if no reserved trip overlaps `[start, end]`, 0 otherwise (D3) | `-20002` value missing; `-20004` start after end |
| `fn_get_elevators` | – | `SYS_REFCURSOR`: `name`, `longitude`, `latitude` (average of the points of its areas, A4) | – |
| `fn_create_sub_order` | order id, robot id, refrigerated, start, return | `NUMBER`: new `sub_order_id`; the robot is reserved from start to return (D3) | `-20002` missing; `-20003` order or robot not found; `-20004` return before start |
| `fn_add_sub_order_item` | sub-order id, order item id, quantity | `NUMBER`: 1; puts the units in the sub-order (a line split between robots becomes two lines) and takes them out of the stock (A6) | `-20002` missing; `-20003` not found; `-20004` invalid quantity; `-20006` not enough stock |
| `fn_add_stop` | sub-order id, sequence, type, place name, level, arrival, battery | `NUMBER`: new `stop_id`, with its level, on the area of that place on that level (an elevator by its name, on another of its areas when it has none on that level, D8) | `-20002` missing; `-20003` sub-order or place not found; `-20004` invalid type or battery |
| `fn_set_order_assigned` | order id | `NUMBER`: 1; sets `ASSIGNED` and removes old empty sub-orders without a robot | `-20002` missing; `-20003` not found; `-20004` not `PENDING` |
| `fn_cancel_order` | order id, reason | `NUMBER`: 1; sets `CANCELLED` and `cancel_reason` | `-20002` missing; `-20003` not found; `-20004` not `PENDING` |

Free robots (`fn_get_free_robots`), overlap of two time windows: two windows overlap when each one starts before the other ends.

```sql
WHERE (r.robot_state = 'READY' OR (r.robot_state = 'CHARGING' AND r.battery_level >= 20))
  AND r.max_weight <= 30
  AND r.max_volume <= 80
  AND NOT EXISTS (SELECT 1
                  FROM SUB_ORDER so
                  JOIN CUSTOMER_ORDER o ON o.order_id = so.order_id
                  WHERE so.robot_id = r.robot_id
                    AND o.order_status IN ('ASSIGNED', 'IN_DELIVERY')
                    AND so.start_time < p_end
                    AND so.return_time > p_start)
```

The station is joined to its place (`ROBOT_STATION.area_id` → `AREA` → `SHOPPING_LEVEL`), so a robot without a station, or in a station without a place, is not returned.

---

## 🛠️ Implementation

| Class / file | Module | Responsibility |
| :--- | :--- | :--- |
| `MallPoint` (record) | `shared-library`, `com.example.delivery` | Level, longitude, latitude; `distanceTo(other)` with haversine (D9). |
| `TripRules` | `shared-library`, `com.example.delivery` | Constants of the statement, `movingMinutes` and `batteryUsed` (D11, A3). |
| `OrderToProcess`, `OrderLine` (records) | `shared-library`, `com.example.delivery` | The order with its spot, and its lines with weight, volume, stock and the point of the shop. |
| `AvailableRobot`, `Elevator` (records) | `shared-library`, `com.example.delivery` | A free robot with its battery and the point of its station; an elevator with its point. |
| `SubOrderSplitter`, `SubOrderLoad` | `shared-library`, `com.example.delivery` | First Fit Decreasing by class (AC3, D5); one sub-order with its units. |
| `RoutePlanner`, `RouteStop` | `shared-library`, `com.example.delivery` | Route of one robot: start, shops by nearest neighbour, elevators (enter, exit), delivery, end (AC4, D7, D8). |
| `TripPlanner`, `TripPlan`, `PlannedStop` | `shared-library`, `com.example.delivery` | Times worked back from the delivery time and battery at each stop (AC4, AC5, AC6, D10); `enoughBattery()` and `preparedInTime(processedAt)`. |
| `RobotCalendar` | `shared-library`, `com.example.delivery` | Tells if a robot is free for the whole window of a planned trip (D3); the service passes `dao::isRobotFree`. |
| `RobotChooser`, `RobotAssignment` | `shared-library`, `com.example.delivery` | One robot and its trip per sub-order (AC6, D4, D6). |
| `OrderRejectedException` | `shared-library`, `com.example.delivery` | A rule of D13 that fails while planning; its message is the reason. |
| `ProcessingResult` (record) | `shared-library`, `com.example.delivery` | The order with its assignments (processed) or a reason (cancelled). |
| `OrderProcessingService` | `shared-library`, `com.example.delivery` | `ordersToProcess()`, `plan(order, now)` (stock, split, robots, trips), `confirm(result)`, `cancel(result)` and `message(result)` (AC1 to AC9, D12, D13). |
| `OrderProcessingDao` / `JdbcOrderProcessingDao` | `shared-library`, `com.example.dao` | Calls of the PL/SQL API; `saveProcessed` in one transaction (D12), `saveCancelled`. |
| `EmailSender` / `FileEmailSender` | `shared-library`, `com.example.notification` | Email stub (D14). |
| `ProcessOrdersUI` | `app-two`, `com.example.apptwo.ui` | Lists the orders, asks one, shows the plan, asks confirmation, prints the message (AC1, AC3, AC7, AC9). |
| `BackOfficeConsoleUI` | `app-two`, `com.example.apptwo.ui` | Option 14 behind `feature.processOrders` (D15). |

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USLP16:** orders in `PENDING` with items and delivery spot.
- **USLP15:** robots imported in their stations.
- **USLP14:** stations with a place (`area_id`).
- **USLP13:** delivery spot (`CUSTOMER_ORDER.area_id`).
- **USLP07:** shops and elevators with their point.
- **NFR08:** `PlsqlDao`, `inTransaction`.

### Downstream Dependencies (Impacted by this story)
- **USLP18:** exports the processed orders, their sub-orders, stops, robots and stations.

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| Order | number shown in the list | Yes | Console | `1` → `O0012`; Enter goes back; an invalid number asks again |
| Confirmation | `y` / `n` | Yes (processed) | Console | AC7, A7 |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| Sub-orders, items, stops | `SUB_ORDER`, `ORDER_ITEM.sub_order_id`, `STOP` | Oracle XE | plan of each robot; the station is not saved as a stop |
| Reservation | `SUB_ORDER.robot_id`, `start_time`, `return_time` | Oracle XE | D3 |
| Stock | `PRODUCT.stock` | Oracle XE | taken out when the order is processed (A6) |
| Order status | `CUSTOMER_ORDER` | Oracle XE | `ASSIGNED`, or `CANCELLED` with `cancel_reason` |
| Email | text | `emails/outbox.txt` | same message as the console |
| Plan | text | Console | see below |

Example of the console (AC3, AC7, AC9):

```
Orders in verification and processing:
1. O0012  2026-12-05 15:00  Ana Silva  level 0, near FNAC
Choose an order (Enter to go back): 1

The order needs 2 robot(s).

Plan of R0002 (station S007):
  Carries: 2 x Milk 1L, 1 x Yogurt pack
  13:41  Start at station S007  level 0  87.0%
  13:52  Shop Continente  level 0  85.4%
  14:09  NorteShopping lift (enter)  level 0  84.9%
  14:14  NorteShopping lift (exit)  level 1  83.8%
  14:22  Shop Pingo Doce  level 1  82.9%
  15:00  Delivery near FNAC  level 0  79.1%
  15:31  Back at station S007  level 0  75.3%

Plan of R0005 (station S008):
  ...
Confirm the processing? (y/n): y
Order O0012 will be delivered on 2026-12-05 at 15:00 at level 0, near FNAC.
Robot R0002 brings: 2 x Milk 1L, 1 x Yogurt pack
Robot R0005 brings: 1 x Headphones
```

A cancelled order is cancelled at once, with no question: `Order O0012 cannot be fulfilled: There is not enough stock of Milk 1L.`

---

## ⚠️ Edge Cases

- **No order in verification:** "There are no orders to process."
- **Invalid number in the list:** "Invalid option." and the number is asked again; Enter goes back.
- **A product without enough stock (AC2):** cancelled: "There is not enough stock of <product>."
- **No free robot of a class:** cancelled: "No regular robot is available." / "No refrigerated robot is available."
- **One unit heavier or bigger than every free robot:** cancelled: "No robot can carry <product>."
- **More than 3 robots or more than 1 refrigerated (D5):** cancelled: "The order needs more than 3 robots." / "The order needs more than 1 refrigerated robot."
- **No robot for a sub-order:** cancelled: "No robot is available for this order."
- **Every robot below 20% or without battery for the whole trip (AC6):** cancelled: "No robot is available with enough battery."
- **Delivery time too soon (A1, D10):** cancelled: "The order cannot be prepared and delivered by <HH:mm>."
- **Every robot reserved during its trip (D3):** cancelled: "No robot is free for the whole trip."
- **Shops and spot on the same level:** no elevator stop.
- **The operator answers `n`:** "Nothing was saved. The order stays in verification." (A7)
- **Two operators process the same order:** the second save fails with `-20004` (not `PENDING` any more) and nothing of it is saved.
- **Database error in the middle of the save:** rollback (D12); the order stays `PENDING`; "Error: Error saving the order O0012: <reason>" (the first line of the Oracle message).

---

## 🚧 Known Limitations

- **Nearest neighbour (D7):** the order of the shops is good, not always the best.
- **Elevators (A4):** an elevator is assumed to serve every level at one point (the average of its areas).
- **Straight lines:** walls and corridors are not considered.
- **No charging between trips (A5):** a robot is planned with its current battery. The client asked on 09/12 for the estimate to be as precise as possible, considering the recharges between trips, and accepted on 16/12 a simple rule (linear charge at a station, 25% per hour); we did not implement it. Each robot is planned with the battery it has when the order is processed, so a robot that is booked for an earlier trip is only used again if it is free in the window (D3).
- **Battery rule (A3)** is our reading of the statement until the forum answers.
- **Stations of the base data:** `S001` to `S006` (Sprint 1) have no place, so their robots are never used. Only stations registered with USLP14 are used.
- **One place per shop:** `fn_get_order_lines` joins each line to the areas of its shop. A shop with areas on more than one level would repeat the line; the data of USLP07 has one area per shop.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC1) | Option 14 | Orders in `PENDING`, by delivery time |
| **TC-02** (AC2, AC8) | Order with a product with less stock than the quantity | Cancelled, reason shown, email in `emails/outbox.txt` |
| **TC-03** (AC3) | Order heavier than one robot | 2 or more sub-orders, "The order needs 2 robot(s)." |
| **TC-04** (AC4, AC5) | Order with shops on two levels | Plan with 2 elevator stops; arrival at the spot = delivery time |
| **TC-05** (AC6) | Only robots below 20% battery | Cancelled: "No robot is available with enough battery." |
| **TC-06** (AC7, AC9) | Valid order, answer `y` | `ASSIGNED`, sub-orders and stops saved, stock taken out, plan and message shown, email written |
| **TC-07** (A7) | Valid order, answer `n` | Order stays `PENDING`; nothing saved |
| **TC-08** (D3) | Process a second order at the same time with the only robot | The robot is not free; the second order is cancelled: "No robot is free for the whole trip." |
| **TC-10** (D3, QA #343) | A robot with a trip earlier in the day (12:24 to 13:11) and an order for 16:00 | The robot can be used |
| **TC-11** (D8, QA #343) | Order with a level change, answer `y` | Saved with no error; the two elevator stops have the levels of the plan |
| **TC-09** (D15) | Run with `-Dfeature.processOrders=false` | "This feature is not available yet." |

### Automated tests

| Test class | Tests |
| :--- | :--- |
| `MallPointTest` (7) | `samePointIsZero`, `AC4_distanceNorth`, `AC4_distanceEast`, `distanceIsSymmetric`, `levelDoesNotChangeTheDistance`, `sameLevel`, `pointOutOfRangeIsRefused` |
| `TripRulesTest` (6) | `AC4_rulesOfTheStatement`, `AC4_movingMinutesAt3KmPerHour`, `AC6_movingUsesBatteryByDistance`, `AC6_stoppingUsesBatteryByTime`, `movingAndStoppingAreAdded`, `negativeValuesAreRefused` |
| `SubOrderSplitterTest` (9) | `AC3_fitsInOneRobot`, `AC3_splitByWeight`, `AC3_splitByVolume`, `D5_heaviestFirst`, `refrigeratedApart`, `moreThanThreeRobotsIsRejected`, `moreThanOneRefrigeratedRobotIsRejected`, `unitTooHeavyIsRejected`, `noRefrigeratedRobotIsRejected` |
| `RoutePlannerTest` (6) | `AC4_sameLevelHasNoElevator`, `AC4_metresOfEachLeg`, `D7_nearestShopFirst`, `AC4_levelChangeUsesTheNearestElevator`, `levelChangeWithoutElevatorIsRefused`, `noShopsIsRefused` |
| `TripPlannerTest` (6) | `AC5_startWorkedBackFromTheDeliveryTime`, `AC4_timeAtEachStop`, `AC4_levelChangeAddsFiveMinutes`, `AC6_batteryAtEachStop`, `AC6_enoughBattery`, `A1_firstShopAfterThePreparation` |
| `RobotChooserTest` (10) | `D3_robotReservedDuringTheTripIsNotUsed`, `D3_noFreeRobotIsRejected`, `D6_closestStationIsChosen`, `AC6_robotBelow20PercentIsNotUsed`, `AC6_noRobotWithEnoughBatteryIsRejected`, `robotTooSmallIsNotUsed`, `eachRobotIsUsedOnce`, `refrigeratedLoadGetsARefrigeratedRobot`, `A1_tooLateIsRejected`, `AC9_planComesWithTheRobot` |
| `OrderProcessingServiceTest` (10, Mockito) | `D3_robotsReadAtTheSpotAndReservedRobotSkipped`, `AC1_ordersToProcessAreListed`, `AC2_missingStockGivesTheReason`, `AC3_orderSplitInTwoRobots`, `AC4_orderGetsARobotAndItsPlan`, `AC6_noRobotWithBatteryGivesTheReason`, `planSavesNothing`, `AC7_confirmSavesAndEmails`, `AC8_cancelSavesTheReasonAndEmails`, `AC9_operatorSeesTheSameMessage` |
| `JdbcOrderProcessingDaoTest` (11, Mockito) | `isRobotFreeCallsTheFunctionWithTheWindow`, `saveErrorShowsTheReason`, `findOrdersToProcessMapsTheRows`, `findOrdersToProcessWithNoRowsIsEmpty`, `findLinesMapsTheRows`, `findFreeRobotsPassesTheWindow`, `findElevatorsMapsTheRows`, `saveProcessedSavesEverythingInOneTransaction`, `saveProcessedRollsBackWhenACallFails`, `saveCancelledPassesTheReason`, `readErrorThrowsDaoException` |
| `ProcessOrdersUITest` (8, fakes) | `AC1_ordersListedAndChosen`, `AC9_planOfEachRobotIsShown`, `answerNoSavesNothing`, `AC7_answerYesProcessesTheOrder`, `AC8_orderIsCancelledWithTheReason`, `noOrdersToProcess`, `invalidOptionAsksAgain`, `enterGoesBack` |
| `BackOfficeProcessOptionTest` (2) | `menuShowsOption14`, `option14IsHiddenWhenFlagIsOff` |
| `database/tests/` (anonymous blocks) | `test-fn_get_orders_to_process`, `test-fn_get_order_lines`, `test-fn_get_free_robots`, `test-fn_is_robot_free`, `test-fn_get_elevators`, `test-fn_create_sub_order`, `test-fn_add_sub_order_item`, `test-fn_add_stop`, `test-fn_set_order_assigned`, `test-fn_cancel_order` |

### How to run

From the `JavaApp` folder:

```
mvn -B clean verify
mvn -q -pl shared-library install -DskipTests
mvn -q -pl app-two exec:java
```

PL/SQL, connected as SHOPROBOT, from the repository folder: `@database/02-schema.sql`, `@database/03-base-data.sql`, `@database/04-functions.sql`, then each `@database/tests/test-fn_....sql` of this story.

---

## 📊 Operations and Complexity

s = shops of a sub-order, e = elevators, u = units of products, r = free robots, k = sub-orders (≤ 3).

| Operation | Time | Notes |
| :--- | :---: | :--- |
| `SubOrderSplitter.split` | O(u log u + u·k) | sort by weight, then first fit |
| `RoutePlanner.plan` (nearest neighbour) | O(s² + s·e) | each step checks every shop left; each level change checks every elevator |
| `TripPlanner.plan` | O(s) per robot | two passes on the route |
| `RobotChooser.choose` | O(k · r · (s² + s·e)) | a route and a trip for each candidate robot |

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USLP17 Process orders](./qa-readme.md)

---

## 🧩 Related Modules & Classes

- **Domain (`shared-library`, `com.example.delivery`):** `MallPoint`, `TripRules`, `OrderToProcess`, `OrderLine`, `AvailableRobot`, `Elevator`, `SubOrderSplitter`, `SubOrderLoad`, `RoutePlanner`, `RouteStop`, `TripPlanner`, `TripPlan`, `PlannedStop`, `RobotChooser`, `RobotAssignment`, `OrderRejectedException`, `ProcessingResult`, `OrderProcessingService`
- **DAO (`shared-library`):** `OrderProcessingDao` / `JdbcOrderProcessingDao`
- **Email (`shared-library`):** `EmailSender`, `FileEmailSender` (shared with USLP16)
- **UI (`app-two`):** `ProcessOrdersUI`, `BackOfficeConsoleUI` (option 14)
- **Database:** new columns of D2; the functions of the PL/SQL API

### Flow of option 14

```
Back-office option 14
└─ ProcessOrdersUI.run()
   ├─ service.ordersToProcess()                     ← AC1 (fn_get_orders_to_process)
   ├─ service.plan(order, now)                      ← nothing saved yet
   │  ├─ dao.findLines(orderId)                     ← AC2 stock (fn_get_order_lines)
   │  ├─ dao.findFreeRobots(delivery, delivery + 10 min) ← fn_get_free_robots
   │  ├─ SubOrderSplitter.split(lines, robots)      ← AC3
   │  ├─ RobotChooser.choose(...)                   ← AC6, D6; isRobotFree(start, return), D3
   │  │  ├─ RoutePlanner.plan(...)                  ← AC4 (fn_get_elevators)
   │  │  └─ TripPlanner.plan(...)                   ← AC4, AC5, AC6
   │  └─ ProcessingResult: assignments | reason
   ├─ reason → service.cancel(result)               ← AC8 (fn_cancel_order + email)
   ├─ assignments → show plan, ask y/n              ← AC3, AC9
   │  └─ y → service.confirm(result)                ← AC7 (one transaction + email)
   └─ print the message                             ← AC9
```

---

## 🔄 Sequence Diagram

![Sequence diagram of USLP17](./sequence-diagram.svg)

Source: [sequence-diagram.puml](./sequence-diagram.puml)

---

## 🤖 Generative AI Use

- **Tool:** Claude, used as support for the documentation and the design.

---

## 🏁 Definition of Done (DoD)

- [x] Acceptance Criteria verified by someone other than the author (`doc/USLP17/qa-readme.md`, #343)
- [x] Javadoc and unit tests (TDD) written and passing (`mvn clean verify`)
- [x] Unfinished code behind a feature flag, no failing tests in `main` (D15)
- [x] `doc/USLP17/readme.md` and `qa-readme.md` complete, with diagrams (.puml + SVG)
- [x] Assigned Work table in `doc/readme.md` updated (DEV and QA)
- [x] Available from the back-office menu (option 14)
- [x] Runs on the local Oracle XE with no errors; every PL/SQL function tested with an anonymous block (NFR10)
- [x] Java access through DAO and PL/SQL API only: no stored procedures, no Oracle collections or records (NFR08, NFR09)
- [x] Java unit tests isolate the database with Mockito (NFR11)
- [x] Data model and data dictionary updated (NFR07): columns of D2
- [x] Images and figures in SVG (NFR05)
- [x] Estimate (h) and Spent (h) filled in the story and its sub-issues