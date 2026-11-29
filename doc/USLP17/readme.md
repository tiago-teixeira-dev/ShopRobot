# [USLP17] Verify and process an order: split it, plan the robot trips and reserve the robots

- **Priority:** P0
- **Story Points:** L (17 h: DEV 15.5 h + QA 1.5 h)
- **Sub-issues:** #334 to #343 (#343 is the QA, by Francisco Pires)
- **Module / Component:** Back-office / `app-two`, `shared-library`, `database/`
- **Status:** To do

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
- [ ] **Dependencies Identified:** USLP16 (orders created at checkout, Francisco Pires), USLP15 (robots in their stations, João Teixeira), USLP14 (stations with level and point, Gonçalo Leite), USLP13 (delivery spot). See *Contract with USLP14, USLP15 and USLP16*.
- [x] **Inputs/Outputs Mapped:** see the sections below.
- [x] **Estimation Complete:** Size L, sub-issues #334 to #343 (17 h).
- [ ] **Order statuses and new columns agreed in the team** (D1, D2).
- [ ] **Back-office option number agreed** (proposed: `14`, D15).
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
| A3 | Battery use: **moving** uses `distance / 30 km × 100%`; **stopped outside the station** (shop visits, elevators, the wait at the spot) uses `minutes / 480 × 100%`. They are added. | One reading of "30 km of range and about 8 hours of use at 100%, also used while it is stopped outside the station" that does not count the moving time twice. **To ask in the forum.** |
| A4 | An elevator serves every level of the mall at the same point. | USLP07 saves each elevator only on its main level (A2 of USLP07); the levels it serves are not stored. The 6 elevators of the file serve several levels each. **To confirm with the data.** |
| A5 | The battery at departure is the current `ROBOT.battery_level`; charging before the trip is not simulated. | The fleet data has only the current value. |
| A6 | Stock is checked again when the order is verified and **taken out** (`PRODUCT.stock`) when the order is processed. A cancelled order takes nothing. | "The system checks the stock again." **To ask in the forum** whether the checkout (USLP16) already reserves it. |
| A7 | When the System Operator does not confirm (AC7 "When I confirm"), nothing changes and the order stays in verification. | Confirmation is asked before the robots are reserved. |

---

## ✅ Acceptance Criteria

- [ ] **AC1 - Orders to process:** Given I am a System Operator, When I open the orders to process, Then I see the orders in verification and processing and I choose one.
- [ ] **AC2 - Stock:** Given I am a System Operator and I chose an order, When it is verified, Then the system checks that there is stock for all its products.
- [ ] **AC3 - Sub-orders and robots:** Given I am a System Operator and an order that does not fit in one robot, When it is processed, Then it is split into sub-orders and I see how many robots it needs.
- [ ] **AC4 - Path and duration of each robot:** Given I am a System Operator and an order split into sub-orders, When it is processed, Then the path of each robot (its station, the shops, the elevators, the delivery spot and back to its station) and its duration are calculated with the real straight-line distances at 3 km/h, 60 minutes to prepare the order, 10 minutes per shop visit, 5 minutes per level change by elevator, and 10 minutes at the delivery spot after the delivery time.
- [ ] **AC5 - Start of each trip:** Given I am a System Operator, When the trips are planned, Then the start of each robot's trip is calculated from the delivery time chosen by the customer.
- [ ] **AC6 - Enough robots with enough battery:** Given I am a System Operator, When the robots are chosen, Then only robots assigned to a station that have at least 20% battery at departure and enough battery for the whole trip (30 km of range at 100%, about 8 hours of use outside the station) are used, and each one returns to its station.
- [ ] **AC7 - Order processed:** Given I am a System Operator and every sub-order has a robot, When I confirm the processing, Then the robots are reserved, the order is processed, and the customer is told, also by email, that it will be delivered at the chosen time, with the products that each robot brings.
- [ ] **AC8 - Order cancelled:** Given I am a System Operator and the order cannot be fulfilled, When it is processed, Then the order is cancelled with no further processing, and the customer is told, also by email, why it cannot be fulfilled.
- [ ] **AC9 - Message and plan shown:** Given I am a System Operator, When the processing ends, Then I see the same message as the customer and, if the order was processed, the plan of each robot: its stops, the time and the estimated battery at each stop, and the products it carries.

---

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | Order statuses (existing `CHECK` of `CUSTOMER_ORDER.order_status`): **in verification = `PENDING`** (written by USLP16), **processed = `ASSIGNED`**, **cancelled = `CANCELLED`**. | No change to the `CHECK`; USLP16 and USLP18 use the same values. To agree with Francisco (USLP16). |
| **D2** | New columns (NFR07): `CUSTOMER_ORDER.cancel_reason VARCHAR2(200)`; `SUB_ORDER.start_time` and `SUB_ORDER.return_time TIMESTAMP(0)`; `STOP.stop_type VARCHAR2(10)` (`shop`, `elevator`, `delivery`) and `STOP.estimated_battery NUMBER(5,2)`. | AC8 (reason), AC5 (start), AC9 (time and battery at each stop), USLP18 (type of each stop). The type is stored because the delivery spot may be a shop area (FNAC). |
| **D3** | **Reservation** = two rows of `STATION_MOVEMENT` per robot: `EXIT` at `start_time` and `ENTRY` at `return_time`, plus `SUB_ORDER.robot_id`. A robot is **free** for a trip when it has no reservation that overlaps `[start, return]`. `ROBOT.robot_state` is not changed (the trip is in the future). | The table already exists in the model for the movements of the robots. Several orders on the same day can use the same robot at different times. |
| **D4** | Robots that can be used: `READY`, `station_id` not null, at most 30 kg and 80 l, free in the window (D3), battery at departure ≥ 20% and battery at the return ≥ 0% (AC6, A3, A5). | AC6. `BUSY`, `CHARGING` and `MAINTENANCE` robots are not used. |
| **D5** | **Split (AC3):** refrigerated and regular products apart (forum USLP12). In each class, the units are sorted by weight (largest first) and put in the first sub-order where they fit (**First Fit Decreasing**), with the weight and volume of the largest free robot of that class. More than 3 sub-orders, or more than 1 refrigerated, cancels the order (rule of USLP12 AC5). | Simple, deterministic and easy to test; good packing in practice. Same limits as the cart. |
| **D6** | **Robot of each sub-order:** among the free robots of its class that carry its weight and volume, the one with the **earliest feasible start** (closest station), then the highest battery, then the smallest id. A robot is used only once per order. | Shorter trips use less battery and leave the other robots free. The order is always the same. |
| **D7** | **Path (AC4):** station → shops → delivery spot → station. Shops are visited by **nearest neighbour**: from the current point, the next shop is the one with the shortest time (moving time + 5 min per level change). | Easy to explain and test; the best order (travelling salesman) is not needed for at most a few shops. |
| **D8** | **Level change:** from a point on level `a` to a point on level `b`, the robot goes to the elevator that gives the shortest `d(P, E) + d(E, Q)`, then takes it: 5 min, no distance (A4). On the route it is **two stops** of type `elevator`: one on level `a` and one on level `b`. | The robot control application (USAC08) needs the level where it enters and where it leaves. |
| **D9** | **Distance** between two points = haversine formula (Earth radius 6 371 000 m), in metres. Same level or not, only the horizontal distance counts. | "Real straight-line distances" between longitude/latitude points. |
| **D10** | **Times (AC5):** `arrival at spot = delivery time`. Going back along the path: `start = delivery time − (moving minutes + 10 × shops + 5 × level changes)` before the spot. Then `return = delivery time + 10 + moving and level minutes from the spot to the station`. If the first shop is reached earlier than `processing time + 60 min` (A1), or the start is in the past, the sub-order cannot be done in time. | AC4, AC5. All the minutes come from `TripRules`. |
| **D11** | `TripRules` holds every number of the statement as a constant (3 km/h, 60, 10, 5, 10, 30 km, 480 min, 20%). | If the forum changes a value, one line changes (same as `DeliveryTimeRules`, USLP12 D7). |
| **D12** | The whole plan is calculated **in Java** (domain, without the database) and only then saved. Saving a processed order (sub-orders, items, stops, reservations, stock, status) or a cancellation is **one transaction** (`PlsqlDao.inTransaction`). | Rules tested without the database (NFR11); no half-processed order. |
| **D13** | **Cancellation (AC8):** the first rule that fails gives the reason, in this order: missing stock (with the product), more than 3 robots / more than 1 refrigerated, no free robot of a class, not enough battery, not enough time. The order becomes `CANCELLED` with `cancel_reason`; nothing else is saved. | "Cancelled with no further processing." One clear reason. |
| **D14** | **Email:** interface `EmailSender`; the stub `FileEmailSender` appends each email to `emails/outbox.txt` (to, subject, body). The same text is printed for the System Operator (AC9). | Planning decision: emails go through a stub that writes to a file or the log. Shared with USLP16. |
| **D15** | Back-office option **14 - Process orders** (next free number after 13). Feature flag `feature.processOrders`, read when the option is chosen. Off: "This feature is not available yet." | Lesson of Sprint 2: agree the numbers early; trunk-based development. |
| **D16** | Business-rule errors are `IllegalArgumentException`; database errors are `DaoException`. A cancellation is **not** an error: it is a result (`ProcessingResult.cancelled(reason)`). | Same as USLP10 D11. |

---

## 🤝 Contract with USLP14, USLP15 and USLP16

| From | What USLP17 needs | Where |
| :--- | :--- | :--- |
| USLP16 (checkout) | Order in `PENDING`, with `delivery_time`, `area_id` = delivery spot (USLP13), `customer_id`; one `ORDER_ITEM` per product with `quantity` and `unit_price`, `sub_order_id` null. | `CUSTOMER_ORDER`, `ORDER_ITEM` |
| USLP15 (robots) | Each robot with `station_id`, `battery_level`, `robot_state`, `max_weight`, `max_volume`, `refrigerated`. | `ROBOT` |
| USLP14 (stations) | Each station with its level and its point (longitude, latitude). Today `ROBOT_STATION.pos_x` and `pos_y` are `NUMBER(10,2)`, too short for degrees: USLP14 must store the point of the chosen place (for example a new `area_id`). | `ROBOT_STATION` |
| USLP18 (export) | Reads `SUB_ORDER.start_time`, `STOP` (`sequence_number`, `stop_type`, `area_id`, `estimated_arrival`), the delivery as the last stop. | written here |

---

## 🗄️ PL/SQL API (NFR08)

No `COMMIT` inside the functions; no procedures, collections or records (NFR09). One file per function in `database/functions/`, added to `database/04-functions.sql`; each one tested with an anonymous block in `database/tests/`, ending with `ROLLBACK` (NFR10). Only constructs taught in BDDAD.

| Function | Parameters (in this order) | Returns | Errors |
| :--- | :--- | :--- | :--- |
| `fn_get_orders_to_process` | – | `SYS_REFCURSOR`: `order_id`, `customer_name`, `customer_email`, `created_at`, `delivery_time`, spot `area_id`, `area_name`, `level_number`, `longitude`, `latitude`; status `PENDING`; ordered by `delivery_time` | – |
| `fn_get_order_lines` | order id | `SYS_REFCURSOR`: `order_item_id`, `product_id`, `product_name`, `quantity`, `weight`, `volume`, `refrigerated`, `stock`, `shop_id`, `shop_name`, shop `area_id`, `level_number`, `longitude`, `latitude` (lowest level of the shop) | `-20002` id missing |
| `fn_get_free_robots` | start, end | `SYS_REFCURSOR`: `robot_id`, `battery_level`, `max_weight`, `max_volume`, `refrigerated`, `station_id`, station `level_number`, `longitude`, `latitude`; `READY`, with a station, ≤ 30 kg and 80 l, no reservation overlapping `[start, end]` | `-20002` value missing |
| `fn_get_elevators` | – | `SYS_REFCURSOR`: `elevator_id`, `area_id`, `name`, `longitude`, `latitude` | – |
| `fn_save_sub_order` | order id, robot id, refrigerated, start, return | `NUMBER`: new `sub_order_id`; also writes the `EXIT` and `ENTRY` reservations (D3) | `-20002` missing; `-20004` robot not free |
| `fn_set_item_sub_order` | order item id, sub-order id | `NUMBER`: 1 | `-20002` missing; `-20003` not found |
| `fn_save_stop` | sub-order id, sequence, area id, stop type, arrival, battery | `NUMBER`: new `stop_id` | `-20002` missing; `-20004` invalid type |
| `fn_process_order` | order id | `NUMBER`: 1; takes the stock out (A6) and sets `ASSIGNED` | `-20003` not found or not `PENDING`; `-20006` not enough stock |
| `fn_cancel_order` | order id, reason | `NUMBER`: 1; sets `CANCELLED` and `cancel_reason` | `-20002` missing; `-20003` not found or not `PENDING` |

Draft of the free robots query (overlap of two time windows):

```sql
SELECT r.robot_id, r.battery_level, r.max_weight, r.max_volume, r.refrigerated,
       s.station_id, l.level_number, a.longitude, a.latitude
FROM ROBOT r
JOIN ROBOT_STATION s ON s.station_id = r.station_id
JOIN AREA a ON a.area_id = s.area_id            -- point of the station (USLP14)
JOIN SHOPPING_LEVEL l ON l.level_id = a.level_id
WHERE r.robot_state = 'READY'
  AND r.max_weight <= 30 AND r.max_volume <= 80
  AND NOT EXISTS (SELECT 1
                  FROM SUB_ORDER so
                  JOIN CUSTOMER_ORDER o ON o.order_id = so.order_id
                  WHERE so.robot_id = r.robot_id
                    AND o.order_status IN ('ASSIGNED', 'IN_DELIVERY')
                    AND so.start_time < p_end
                    AND so.return_time > p_start)
ORDER BY r.robot_id;
```

Two windows overlap when each one starts before the other ends. The join of the station to its point depends on USLP14; this draft assumes `ROBOT_STATION.area_id`.

---

## 🛠️ Implementation

| Class / file | Module | Responsibility |
| :--- | :--- | :--- |
| `MallPoint` (record) | `shared-library`, `com.example.delivery` | Level, longitude, latitude; `distanceTo(other)` with haversine (D9). |
| `TripRules` | `shared-library`, `com.example.delivery` | Constants of the statement and `movingMinutes`, `batteryUsed` (D11, A3). |
| `OrderToProcess`, `OrderLine` (records) | `shared-library`, `com.example.delivery` | The order and its lines with weight, volume, stock and the point of the shop. |
| `AvailableRobot` (record) | `shared-library`, `com.example.delivery` | A free robot with its station point and battery. |
| `SubOrderSplitter` | `shared-library`, `com.example.delivery` | First Fit Decreasing by class (AC3, D5). |
| `RoutePlanner` | `shared-library`, `com.example.delivery` | Path of one robot: shops by nearest neighbour, elevators for level changes (AC4, D7, D8). |
| `TripPlanner` | `shared-library`, `com.example.delivery` | Times worked back from the delivery time and battery at each stop (AC4, AC5, AC6, D10). |
| `RobotPlan`, `PlannedStop` (records) | `shared-library`, `com.example.delivery` | Plan of one robot: stops with time and battery, products, start and return (AC9). |
| `ProcessingResult` | `shared-library`, `com.example.delivery` | `processed(plans)` or `cancelled(reason)`; `customerMessage()` (AC7, AC8, D16). |
| `OrderProcessingService` | `shared-library`, `com.example.delivery` | `ordersToProcess()`, `plan(orderId)` (stock, split, robots, trips), `confirm(result)` and `cancel(result)` (AC1 to AC8, D12, D13). |
| `OrderProcessingDao` / `JdbcOrderProcessingDao` | `shared-library`, `com.example.dao` | Calls of the PL/SQL API; `saveProcessed` and `saveCancelled` in one transaction (D12). |
| `EmailSender` / `FileEmailSender` | `shared-library`, `com.example.notification` | Email stub (D14). |
| `ProcessOrdersUI` | `app-two`, `com.example.apptwo.ui` | Lists the orders, asks one, shows the plan, asks confirmation, prints the message (AC1, AC7, AC9). |
| `BackOfficeConsoleUI` | `app-two`, `com.example.apptwo.ui` | Option 14 behind `feature.processOrders` (D15). |

### Skeletons

```java
public final class TripRules {
    public static final double SPEED_M_PER_MIN = 3000.0 / 60;   // 3 km/h
    public static final int PREPARATION_MIN = 60;
    public static final int SHOP_VISIT_MIN = 10;
    public static final int LEVEL_CHANGE_MIN = 5;
    public static final int WAIT_AT_SPOT_MIN = 10;
    public static final double RANGE_M = 30_000;
    public static final double USE_OUTSIDE_MIN = 8 * 60;
    public static final double MIN_BATTERY = 20.0;

    /** Minutes to move the given metres at 3 km/h. */
    public static double movingMinutes(double metres) {
        // TODO
        return 0;
    }

    /** Battery % used by moving and by stopping outside the station (A3). */
    public static double batteryUsed(double movedMetres, double stoppedMinutes) {
        // TODO: 100 * metres / RANGE_M + 100 * minutes / USE_OUTSIDE_MIN
        return 0;
    }
}
```

```java
public class TripPlanner {

    /**
     * AC4, AC5, AC6: times and battery of one robot, worked back from the delivery time.
     * Empty when the robot cannot do the trip (battery or time).
     */
    public Optional<RobotPlan> plan(AvailableRobot robot, List<OrderLine> load,
                                    MallPoint spot, LocalDateTime deliveryTime,
                                    LocalDateTime processedAt) {
        // TODO 1: path = routePlanner.path(robot.station(), shops of the load, spot)
        // TODO 2: minutes before the spot → start = deliveryTime - minutes
        // TODO 3: first shop not before processedAt + 60 (A1), start not in the past
        // TODO 4: battery at each stop; departure >= 20 and return >= 0 (AC6)
        return Optional.empty();
    }
}
```

```java
public class OrderProcessingService {

    /** AC2 to AC8: plans the order; nothing is saved here. */
    public ProcessingResult plan(String orderId, LocalDateTime now) {
        // TODO: stock → split → robots → trips; the first failing rule gives the reason (D13)
        return null;
    }

    /** AC7: reserves the robots, saves the plan, sets ASSIGNED and sends the email. */
    public void confirm(ProcessingResult processed) { /* TODO */ }

    /** AC8: sets CANCELLED with the reason and sends the email. */
    public void cancel(ProcessingResult cancelled) { /* TODO */ }
}
```

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USLP16:** orders in `PENDING` with items and delivery spot.
- **USLP15:** robots imported in their stations.
- **USLP14:** stations with level and point.
- **USLP13:** delivery spot (`CUSTOMER_ORDER.area_id`).
- **USLP07:** elevators and shops with their point.
- **NFR08:** `PlsqlDao`, `inTransaction`.

### Downstream Dependencies (Impacted by this story)
- **USLP18:** exports the processed orders, their sub-orders, stops, robots and stations.

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| Order | number shown in the list | Yes | Console | `2` → `O0012`; Enter goes back |
| Confirmation | `y` / `n` | Yes (processed) | Console | AC7, A7 |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| Sub-orders, items, stops | `SUB_ORDER`, `ORDER_ITEM.sub_order_id`, `STOP` | Oracle XE | plan of each robot |
| Reservations | `STATION_MOVEMENT` | Oracle XE | `EXIT` at the start, `ENTRY` at the return |
| Order status | `CUSTOMER_ORDER` | Oracle XE | `ASSIGNED` or `CANCELLED` with `cancel_reason` |
| Email | text | `emails/outbox.txt` | same message as the console |
| Plan | text | Console | see below |

Example of the plan (AC9):

```
Order O0012 will be delivered on 2026-12-05 at 15:00 at level 0, near FNAC.
Robot R0002 brings: 2 x Milk 1L, 1 x Yogurt pack
Robot R0005 brings: 1 x Headphones
The order needs 2 robots.
Plan of R0002 (station S001):
  #  Stop                         Level  Time   Battery
  -  Start at station S001          0    13:41  87.0%
  1  Shop Continente                0    13:52  85.4%
  2  Elevator (enter)               0    14:09  84.9%
  3  Elevator (exit)                1    14:14  83.8%
  4  Shop Pingo Doce                1    14:22  82.9%
  5  Delivery near FNAC             0    15:00  79.1%
  -  Back at station S001           0    15:31  75.3%
```

---

## ⚠️ Edge Cases

- **No order in verification:** "There are no orders to process."
- **A product without stock (AC2):** cancelled: "There is not enough stock of <product>."
- **More than 3 robots or more than 1 refrigerated (D5):** cancelled with that reason.
- **One unit heavier or bigger than every free robot:** cancelled: "No robot can carry <product>."
- **No free robot of a class, or every one below 20% (AC6):** cancelled: "No robot is available with enough battery."
- **Delivery time too soon (A1, D10):** cancelled: "The order cannot be prepared and delivered by <time>."
- **Shops and spot on the same level:** no elevator stop.
- **Shop with areas on several levels:** its lowest level (as USLP12 D8).
- **The operator answers `n`:** nothing changes; the order stays `PENDING` (A7).
- **Two operators process the same order:** the second save fails with `-20003` (not `PENDING` any more).
- **Database down in the middle of the save:** rollback (D12); the order stays `PENDING`.

---

## 🚧 Known Limitations

- **Nearest neighbour (D7):** the order of the shops is good, not always the best.
- **Elevators (A4):** an elevator is assumed to serve every level; elevators that stop only on some levels are not known.
- **Straight lines:** walls and corridors are not considered.
- **No charging between trips (A5):** a robot that comes back from a trip and leaves again later is planned with its current battery.
- **Battery rule (A3)** is our reading of the statement until the forum answers.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC1) | Option 14 | Orders in `PENDING`, by delivery time |
| **TC-02** (AC2, AC8) | Order with a product with stock 0 | Cancelled, reason shown, email in `emails/outbox.txt` |
| **TC-03** (AC3) | Order of 40 kg of regular products | 2 sub-orders, "needs 2 robots" |
| **TC-04** (AC4, AC5) | Order with shops on two levels | Plan with 2 elevator stops; start = delivery time − minutes before the spot |
| **TC-05** (AC6) | Only robots with 15% battery | Cancelled: no robot with enough battery |
| **TC-06** (AC7, AC9) | Valid order, answer `y` | `ASSIGNED`, reservations saved, plan and message shown, email written |
| **TC-07** (A7) | Valid order, answer `n` | Order stays `PENDING`; nothing saved |
| **TC-08** (D3) | Process two orders at the same time with one robot | The second one does not get the same robot |
| **TC-09** (D15) | Run with `-Dfeature.processOrders=false` | "This feature is not available yet." |

### Automated tests (planned, TDD #334)

| Test class | Tests |
| :--- | :--- |
| `MallPointTest` | `distanceOfKnownPoints`, `samePointIsZero` |
| `TripRulesTest` | `threeKmPerHourIs50MetresPerMinute`, `AC6_batteryOfMovingAndStopping` |
| `SubOrderSplitterTest` | `AC3_fitsInOneRobot`, `AC3_splitByWeight`, `AC3_splitByVolume`, `refrigeratedApart`, `moreThanThreeRobotsIsRefused`, `unitTooBigIsRefused` |
| `RoutePlannerTest` | `AC4_sameLevelHasNoElevator`, `AC4_levelChangeUsesNearestElevator`, `nearestNeighbourOrder`, `deliveryIsLastAndStationAtTheEnds` |
| `TripPlannerTest` | `AC4_durationOfTheTrip`, `AC5_startWorkedBackFromDeliveryTime`, `A1_firstShopAfterPreparation`, `AC6_below20PercentIsRefused`, `AC6_notEnoughForTheWholeTripIsRefused`, `batteryAtEachStop` |
| `OrderProcessingServiceTest` (Mockito) | `AC1_listsOrdersToProcess`, `AC2_missingStockCancels`, `AC6_robotChoiceOrder`, `AC7_confirmSavesInOneTransactionAndEmails`, `AC8_cancelSavesReasonAndEmails`, `firstFailingRuleIsTheReason` |
| `JdbcOrderProcessingDaoTest` (Mockito) | `findOrders`, `findFreeRobots`, `saveProcessedCallsInOrder`, `saveCancelled`, `robotNotFreeGivesClearMessage` |
| `ProcessOrdersUITest` (fakes) | `AC9_planIsShown`, `answerNoSavesNothing`, `noOrdersMessage`, `flagOffShowsMessage` |
| `database/tests/test-fn_*.sql` | one block per function: normal case, missing value, not found, robot not free, overlap of reservations, stock taken out, cancel |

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

s = shops of the order, e = elevators, u = units of products, r = free robots, k = sub-orders (≤ 3).

| Operation | Time | Notes |
| :--- | :---: | :--- |
| `SubOrderSplitter` | O(u log u + u·k) | sort by weight, then first fit |
| `RoutePlanner` (nearest neighbour) | O(s² · e) | each step checks every shop left, each level change every elevator |
| `TripPlanner` | O(s + e) per robot | one pass on the path |
| Robot choice | O(k · r · s² · e) | a plan for each candidate robot |

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USLP17 Process orders](./qa-readme.md)

---

## 🧩 Related Modules & Classes

- **Domain (`shared-library`, `com.example.delivery`):** `MallPoint`, `TripRules`, `OrderToProcess`, `OrderLine`, `AvailableRobot`, `SubOrderSplitter`, `RoutePlanner`, `TripPlanner`, `RobotPlan`, `PlannedStop`, `ProcessingResult`, `OrderProcessingService`
- **DAO (`shared-library`):** `OrderProcessingDao` / `JdbcOrderProcessingDao`
- **Email (`shared-library`):** `EmailSender`, `FileEmailSender` (shared with USLP16)
- **UI (`app-two`):** `ProcessOrdersUI` (new), `BackOfficeConsoleUI` (option 14)
- **Database:** new columns of D2; the functions of the PL/SQL API

### Flow of option 14

```
Back-office option 14
└─ ProcessOrdersUI.run()
   ├─ service.ordersToProcess()                  ← AC1 (fn_get_orders_to_process)
   ├─ service.plan(orderId, now)                 ← nothing saved yet
   │  ├─ lines = dao.findLines(orderId)          ← AC2 stock
   │  ├─ SubOrderSplitter.split(lines, robots)   ← AC3
   │  ├─ for each sub-order: for each candidate robot
   │  │  └─ TripPlanner.plan(...)                ← AC4, AC5, AC6
   │  │     └─ RoutePlanner.path(...)            ← shops, elevators, spot
   │  └─ ProcessingResult processed | cancelled
   ├─ processed → show plan, ask y/n
   │  └─ y → service.confirm(result)             ← AC7 (one transaction + email)
   ├─ cancelled → service.cancel(result)         ← AC8 (status + reason + email)
   └─ print the message and the plan             ← AC9
```

---

## 🔄 Sequence Diagram

To be added with the code (`sequence-diagram.puml` + `sequence-diagram.svg`, #342).

---

## 🤖 Generative AI Use

---

## 🏁 Definition of Done (DoD)

- [ ] Acceptance Criteria verified by someone other than the author (`doc/USLP17/qa-readme.md`, #343)
- [ ] Javadoc and unit tests (TDD) written and passing (`mvn clean verify`)
- [ ] Unfinished code behind a feature flag, no failing tests in `main` (D15)
- [ ] `doc/USLP17/readme.md` and `qa-readme.md` complete, with diagrams (.puml + SVG)
- [ ] Assigned Work table in `doc/readme.md` updated (DEV and QA)
- [ ] Available from the back-office menu (option 14)
- [ ] Runs on the local Oracle XE with no errors; every PL/SQL function tested with an anonymous block (NFR10)
- [ ] Java access through DAO and PL/SQL API only: no stored procedures, no Oracle collections or records (NFR08, NFR09)
- [ ] Java unit tests isolate the database with Mockito (NFR11)
- [ ] Data model and data dictionary updated (NFR07): columns of D2
- [ ] Images and figures in SVG (NFR05)
- [ ] Estimate (h) and Spent (h) filled in the story and its sub-issues
