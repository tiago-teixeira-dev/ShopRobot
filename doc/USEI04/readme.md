# [USEI04] Feasibility Check and Single-Robot Assignment

- **Priority:** P1
- **Story Points:** M (size on the board)
- **Module / Component:** `ESINF` (`shared-library`, package `com.example.planning`)
- **Status:** Testing

---

## 👤 User Story Description

**As a** System Operator,  
**I want to** check if a purchase order can be fulfilled by a single available robot and assign it the most suitable one, considering weight, volume and battery level,  
**So that** each order is delivered by a robot that can carry it.

---

## 🚦 Definition of Ready (DoR) for this US

- [x] **Clear User Story:** written as *As a / I want to / So that*.
- [x] **Acceptance Criteria:** AC1 to AC4 written in Given / When / Then, each one testable.
- [x] **Upstream dependency done:** USEI01 loads the robots, stations and orders into `SystemData`.
- [x] **Gaps in the statement decided:** minimum battery value, cooling rule, ties and station occupancy are recorded as team decisions D1 to D8 (see below).
- [x] **Inputs and outputs mapped:** order and minimum battery in; boolean or `AssignmentResult`, robot status and station free spots out.
- [x] **Estimated:** size M on the board.
- [x] **Small and actionable:** fits in Sprint 1. Splitting orders (USEI05) and a console menu option are out of scope.

---

## 💬 Customer Specifications & Clarifications

- For a given order, the system checks if one robot alone can deliver it: the robot must be READY, have enough weight and volume capacity, and have at least the minimum battery.
- Among the robots that can, the one with the highest battery is chosen. Its status changes from READY to BUSY and it leaves its station, so the station has one more free spot.
- If no robot can deliver the order alone, nothing changes. Orders that do not fit in one robot are split in USEI05.
- The statement gives no value for the minimum battery, so the team chose one (D1).

---

## ✅ Acceptance Criteria

- [ ] **AC1 - Feasibility check:** Given the robots loaded in the system and an order, When the System Operator checks if the order is feasible, Then the system answers `true` only if at least one READY robot with battery ≥ the minimum can carry the total weight and the total volume of the order (respecting the cooling rule, D4), and no robot or station changes.
- [ ] **AC2 - Best robot:** Given a feasible order, When it is assigned, Then the chosen robot is READY, has enough capacity and has the highest battery among those robots (a tie is broken by the lowest id, D5).
- [ ] **AC3 - Status and station:** Given a feasible order, When it is assigned to a robot, Then the robot status changes from READY to BUSY and its station has one more free spot.
- [ ] **AC4 - Not feasible:** Given an order that no single robot can deliver, When the System Operator tries to assign it, Then no robot and no station changes, and the result says why.

---

## 🧭 Assumed Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | The minimum battery is a parameter (`minBatteryPct`, 0 to 100). The default is `SingleRobotAssigner.DEFAULT_MIN_BATTERY_PCT = 20`. | **Team assumption.** The statement gives no value. |
| **D2** | The robot status stays a `String` (USEI01 code). `Robot.setStatus` accepts only READY, BUSY, CHARGING and MAINTENANCE and throws `IllegalArgumentException` otherwise. The constructor and `CsvImporter` are not changed. | Keep USEI01 as it is; validate on update (NFR01). |
| **D3** | Station occupancy is derived: the robots whose `stationId` matches and whose status is not BUSY. No counter is stored. A robot that becomes BUSY frees its spot. | A stored counter would have to be kept in sync with every status change. |
| **D4** | Cooling rule, in one method (`canCarryAlone`): if every item needs cooling, the robot must have cooling; if the order mixes items with and without cooling, it is **not** feasible for one robot (USEI05 splits it); otherwise any robot can carry it. | **Team extension** based on the glossary entry "Sub-Order": refrigerated and non-refrigerated items travel apart. |
| **D5** | A tie on battery is broken by the lowest robot id. | Deterministic result. It works because ids have a fixed width (e.g. `R0001`). |
| **D6** | If the order is not feasible, no robot and no station changes. | AC4. |
| **D7** | No heap-based structure. The best robot is found in one pass over the robots. | Sprint 1 rule. |
| **D8** | `isFeasible` is read-only, and `assign` reuses it. | The feasibility check can be used on its own (AC1) without side effects. |

---

## 🔒 Non-Functional Requirements & Security

- **Rule Enforcement:** no `PriorityQueue` or other heap-based structure (Sprint 1).
- **Data Integrity (NFR01):** a null order, an order without items, a minimum battery outside 0..100, an unknown station or an invalid status throws `IllegalArgumentException` with a clear message.
- **Performance:** O(Io + R) per order, supported by an empirical study.
- **Maintainability:** the single-robot compatibility rule lives in one method, `SingleRobotAssigner.canCarryAlone`.

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USEI01** (done): robots, stations and orders loaded into `SystemData`.

### Downstream Dependencies (Impacted by this story)
- **USEI05**: orders that one robot cannot carry (for example, orders that mix cooling and non-cooling items) are split there. `OrderLoad` and `canCarryAlone` can be reused for each sub-order.
- **USEI02** (related): the station console can reuse `SystemData.countParkedRobots` and `SystemData.freeSpots`.

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| `order` | `Order` | Yes | `SystemData.getOrders()` | At least one item |
| `minBatteryPct` | `int` | No | Caller | 0 to 100; default 20 (D1) |
| `robots` | `HashMap<String, Robot>` | Yes | `SystemData.getRobots()` (USEI01) | Status READY, BUSY, CHARGING or MAINTENANCE |
| `stations` | `HashMap<String, Station>` | Yes | `SystemData.getStations()` (USEI01) | Capacity per station |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| feasibility | `boolean` | Caller | `isFeasible(order)`; changes nothing |
| result | `AssignmentResult` | Caller | `isFeasible()`, `getRobot()` (null if not feasible), `getMessage()` |
| robot status | `String` | `Robot` | READY → BUSY for the chosen robot |
| free spots | `int` | `SystemData.freeSpots(stationId)` | One more in the station of the chosen robot |

---

## ⚠️ Edge Cases

- **Totals equal to the robot limits:** feasible (`<=`).
- **Battery equal to the minimum:** the robot is a candidate (`>=`).
- **Same battery:** the robot with the lowest id is chosen.
- **Mixed cooling order:** not feasible for one robot, even with a large robot with cooling.
- **Order without cooling items:** can use a robot with cooling.
- **No READY robot:** not feasible; nothing changes.
- **Invalid input:** null or empty order, minimum battery outside 0..100, unknown station, invalid status → `IllegalArgumentException`.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC1) | `SingleRobotAssignerTest`, tests `AC1 - ...` | `isFeasible` is true only with a READY robot, battery ≥ minimum, enough weight and volume; limits and minimum are inclusive; the minimum can be a parameter. |
| **TC-02** (AC1) | `SingleRobotAssignerTest`, cooling tests | A refrigerated order needs a robot with cooling; a non-refrigerated order can use one; a mixed order is not feasible. |
| **TC-03** (AC1) | `SingleRobotAssignerTest`, `AC1 - isFeasible changes no robot and no station` | Statuses and free spots are equal before and after, for a true and a false answer. |
| **TC-04** (AC2) | `SingleRobotAssignerTest`, tests `AC2 - ...` | Highest battery wins; robots not READY or too small are ignored; a tie goes to the lowest id. |
| **TC-05** (AC3) | `SingleRobotAssignerTest`, tests `AC3 - ...`; `SystemDataTest` | The chosen robot becomes BUSY, its station gets one more free spot, nothing else changes. |
| **TC-06** (AC4) | `SingleRobotAssignerTest`, tests `AC4 - ...` | Not feasible (too heavy, or mixed): no robot, message with the order id, nothing changes. |
| **TC-07** | `RobotTest`, `OrderLoadTest`, invalid-argument tests | Invalid status, null or empty order, minimum outside 0..100 → `IllegalArgumentException`. |

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USEI04 Feasibility Check and Single-Robot Assignment](./qa-readme.md)

---

## 🧩 Related Modules & Classes

- **Domain:** `Robot.java` (status constants, `setStatus`), `SystemData.java` (`countParkedRobots`, `freeSpots`), `Order.java`, `OrderItem.java`, `Station.java`
- **Planning:** `OrderLoad.java`, `AssignmentResult.java`, `SingleRobotAssigner.java`
- **Tests:** `RobotTest` (3), `SystemDataTest` (4), `OrderLoadTest` (5), `SingleRobotAssignerTest` (22)
- **Benchmark:** `SingleRobotAssignerBenchmark` (in `shared-library/src/test/java`, not run by the normal build)

---

## 📊 Report: Operations, Data Structures, Complexity and Empirical Study

### 1. Operations and Data Structures Justification

**Operations**
* `isFeasible(order, minBatteryPct)`: validates the arguments, builds the `OrderLoad` of the order (total weight, total volume, items that need cooling) and looks for the best candidate robot. Returns `true` if there is one. It only reads (D8).
* `assign(order, minBatteryPct)`: calls `isFeasible`. If it is false, it returns a not-feasible result with the reason and changes nothing (D6). Otherwise it finds the best robot again and sets its status to BUSY, which frees its station spot (D3).
* `canCarryAlone(robot, load)`: the single-robot compatibility rule (weight, volume and cooling, D4).
* `countParkedRobots(stationId)` / `freeSpots(stationId)`: station occupancy, derived from the robots (D3).

**Data structures**
* **Robots (`HashMap<String, Robot>` from USEI01):** every check has to look at every robot (status, battery, capacity and cooling all matter), so the robots are visited once through `values()`, in O(R). No extra index is built.
* **Best robot: one pass with a `Comparator`:** the pass keeps the best robot seen so far, using the comparator *highest battery, then lowest id*. Sorting all robots would cost O(R log R) to get just one robot. A sorted index (`TreeMap`/`TreeSet`) would have to be updated on every status or battery change and would still need filtering by capacity and cooling. A `PriorityQueue` (heap) is forbidden in Sprint 1 (D7).
* **Order items (`ArrayList` inside `Order`, from USEI01):** read once by `OrderLoad.of`. After that, each robot is checked against the totals in O(1) instead of going through the items again.
* **Valid statuses (`Set.of`)**: `contains` in O(1).
* **Station occupancy, derived:** the station is found by id in the `HashMap` in O(1), and the robots are counted in O(R). No stored counter, so it can never get out of sync (D3).

### 2. Theoretical Complexity Analysis

R = robots, S = stations, O = orders, I = order-item lines (all orders), Io = items in one order.

| Operation | Time | Extra space | Notes |
| :--- | :---: | :---: | :--- |
| `Robot.setStatus` | O(1) | O(1) | `Set.contains` |
| `OrderLoad.of(order)` | O(Io) | O(1) | One pass over the items |
| `canCarryAlone(robot, load)` | O(1) | O(1) | Compares totals with the robot limits |
| Best robot (private `findBestRobot`) | O(R) | O(1) | One pass over the robots, no sorting |
| `isFeasible(order, min)` | **O(Io + R)** | O(1) | `OrderLoad.of` + one pass |
| `assign(order, min)` | **O(Io + R)** | O(1) | `isFeasible` + `OrderLoad.of` + one pass + `setStatus`: about twice the work of `isFeasible` |
| `countParkedRobots(stationId)` | O(R) | O(1) | Station lookup O(1) + count |
| `freeSpots(stationId)` | O(R) | O(1) | Capacity − parked |
| `freeSpots` for every station | O(S · R) | O(1) | One call per station |
| Check or assign every order, one after another | O(I + O · R) | O(1) | The sum of Io over all orders is I |

### 3. Empirical Study

**Goal.** Check how `isFeasible` grows with R and with Io. `assign` does the same scan twice plus an O(1) status change, so it grows in the same way.

**Datasets.** The statement's medium and large datasets are not in the repository, so **synthetic data with a fixed seed (42)** was used, plus the real data in `JavaApp/data` (30 robots, 6 stations, 200 orders, 739 item lines).
* Synthetic robots: all in one station; 3 in 6 READY, the others BUSY, CHARGING or MAINTENANCE; about 35% with cooling; battery from 5 to 100%; capacity from 15 to 120 kg and 60 to 600 l.
* Synthetic orders: 20% mix cooling and non-cooling items, 20% are too large for any robot, 20% have very small items, 40% have small items. Item weight does not depend on Io, so large orders (Io ≥ 1,000) are more often too heavy. Every check still visits all R robots, so this does not change what is measured.
* Series A: R varies, Io = 10, O = 1,000 orders.
* Series B: Io varies, R = 1,000, O = 3,000 orders. For Io ≥ 1,000 the number of orders is reduced (at most 1,500,000 item lines per case) so the data fits in memory. The time per check is still comparable.

**Method.**
* 10 warm-up runs (so the JIT compiles the code), then 9 measured runs. The median run time is reported. Time per check = median run time / checks per run.
* Only the `isFeasible` calls are inside the timed section. Data generation, the import of the real data, and printing are outside.
* Robot statuses are restored before every run, outside the timed section. `isFeasible` is read-only, so this is only a safeguard.
* Every answer is added to a counter that is printed at the end, so the JIT cannot skip the calls.
* For the real data, each run checks every order 100 times, because one pass is too short to time.

**Environment.** JDK 21.0.7 (Eclipse Temurin, OpenJDK 64-Bit Server VM), Windows 11 (10.0), 13th Gen Intel Core i7-1355U, 12 logical CPUs, 15.6 GB RAM, max heap 4006 MiB. Run on 2026-10-15.

**How to re-run** (from `JavaApp`; the normal build skips it):

```bash
mvn -pl shared-library -am -Dtest=SingleRobotAssignerBenchmark -Dsurefire.failIfNoSpecifiedTests=false -Dbenchmark=true test
```

**Series A - R varies (Io = 10)**

| R | Io | O | Feasible | Median run (ms) | Time per check (us) | Time ratio vs previous row |
|---:|---:|---:|---:|---:|---:|---:|
| 100 | 10 | 1000 | 599/1000 | 1.528 | 1.528 | - |
| 500 | 10 | 1000 | 601/1000 | 4.531 | 4.531 | 2.96 |
| 1000 | 10 | 1000 | 610/1000 | 7.210 | 7.210 | 1.59 |
| 5000 | 10 | 1000 | 620/1000 | 125.697 | 125.697 | 17.43 |
| 10000 | 10 | 1000 | 625/1000 | 341.611 | 341.611 | 2.72 |
| 50000 | 10 | 1000 | 603/1000 | 3288.499 | 3288.499 | 9.63 |

**Series B - Io varies (R = 1000)**

| R | Io | O | Feasible | Median run (ms) | Time per check (us) | Time ratio vs previous row |
|---:|---:|---:|---:|---:|---:|---:|
| 1000 | 5 | 3000 | 1825/3000 | 29.007 | 9.669 | - |
| 1000 | 10 | 3000 | 1840/3000 | 27.943 | 9.314 | 0.96 |
| 1000 | 50 | 3000 | 1765/3000 | 26.358 | 8.786 | 0.94 |
| 1000 | 100 | 3000 | 1815/3000 | 26.807 | 8.936 | 1.02 |
| 1000 | 500 | 3000 | 1804/3000 | 40.277 | 13.426 | 1.50 |
| 1000 | 1000 | 1500 | 911/1500 | 27.194 | 18.129 | 1.35 |
| 1000 | 5000 | 300 | 60/300 | 15.222 | 50.739 | 2.80 |
| 1000 | 20000 | 75 | 0/75 | 13.095 | 174.596 | 3.44 |

**Real data - `JavaApp/data`** (each run checks every order 100 times)

| R | O | I (item lines) | Feasible | Checks per run | Median run (ms) | Time per check (us) |
|---:|---:|---:|---:|---:|---:|---:|
| 30 | 200 | 739 | 59/200 | 20000 | 8.324 | 0.416 |

**Interpretation.**
* **Series B (Io):** up to Io = 100 the time per check stays between 8.786 and 9.669 us. The fixed cost of visiting the 1,000 robots dominates. From Io = 500 on, it grows with Io at an almost constant rate per item. From Io = 1,000 to 5,000: (50.739 − 18.129) / 4,000 ≈ 0.0082 us per extra item. From Io = 5,000 to 20,000: (174.596 − 50.739) / 15,000 ≈ 0.0083 us per extra item. A fixed part for R plus a constant cost per item is what O(Io + R) predicts.
* **Series A (R):** up to about 1,000 robots the growth is close to linear, and even a bit less than proportional, because each check also has a fixed part (`OrderLoad.of` over 10 items). Beyond that it is steeper: from 1,000 to 5,000 robots (×5) the time grows ×17.43, and from 10,000 to 50,000 (×5) it grows ×9.63. The time per robot goes from 7.210 / 1,000 ≈ 0.0072 us at R = 1,000 to 3288.499 / 50,000 ≈ 0.0658 us at R = 50,000. The code does the same O(1) work for each robot, so the theoretical complexity is still O(Io + R). The extra cost is **likely** due to cache effects: with many robots the objects no longer fit in the CPU caches. This was not measured.
* **Real data:** 0.416 us per check with 30 robots. Only 59 of the 200 orders are feasible for one robot. 131 of the 200 orders mix cooling and non-cooling items, so by D4 they go to USEI05.
* **Conclusion:** the measurements agree with O(Io + R) for Io, and for R up to about 1,000 robots. Above that, the growth is steeper than linear, likely because of memory effects and not because of the algorithm. The provided data has 30 robots, far below that point.

---

## 🚧 Known Limitations

- **Same order assigned twice:** the ESINF `Order` has no status yet, so `assign` can be called twice for the same order and take two robots. There is no guard, by decision.
- **Refrigerated robot spent on a non-refrigerated order:** "highest battery first" may choose a robot with cooling for an order that does not need it, leaving a later refrigerated order without a robot.
- **No epsilon:** weight and volume are sums of `double` values compared with `<=` without a tolerance. A rounding error could reject an order whose exact total equals the robot limit.
- **Negative free spots:** `freeSpots` can be negative if a station holds more robots than its capacity (the imported data is not checked for this).
- **Ids compared alphabetically:** the tie-break is correct only with fixed-width ids (`R0001`, `R0002`, …). With `R9` and `R10`, `R10` would come first.
- **Status not validated on import:** the `Robot` constructor and `CsvImporter` still accept any status text (D2).
- **No console menu option yet:** the feature is only reachable from code and tests.

---

## 🏁 Definition of Done (DoD) for this US

### Functionality and QA
- [ ] AC1 to AC4 verified by someone other than the author, and the result registered in [qa-readme.md](./qa-readme.md).
- [x] Each AC covered by at least one automated test with the AC id in its `@DisplayName`.
- [x] Tests prove that `isFeasible` changes nothing and that a not-feasible assignment changes no robot and no station.
- [x] Related features checked: the USEI01 import tests still pass.

### Code quality
- [x] No `PriorityQueue` or other heap-based structure.
- [x] Business rules validated with `IllegalArgumentException` and clear messages (NFR01).
- [x] Compatibility rule isolated in `canCarryAlone` (D4).
- [x] Javadoc on the new public classes and methods.
- [x] Unit tests written following TDD and passing (`mvn clean verify`, JDK 21).

### Report
- [x] Operations, data structures and their justification.
- [x] Time complexity in terms of R, S, O, I and Io.
- [x] Empirical study backed by a benchmark that is in the repository and can be re-run.

### Integration
- [ ] Merged into `main` (trunk-based), with the commits linked to issue #6.
- [ ] Nightly build green after the merge.

### Documentation and board
- [x] `doc/USEI04/readme.md` complete; `doc/USEI04/qa-readme.md` ready for QA.
- [x] Domain model and glossary not affected (`OrderLoad` and `AssignmentResult` are technical classes, not business concepts).
- [x] Assigned Work table in `doc/readme.md` updated (DEV).
- [ ] Assigned Work table in `doc/readme.md` updated (QA).
- [ ] Generative AI use declared (§3.6).
- [ ] Hours registered, sub-issues closed, Status set to Done and issue closed.
