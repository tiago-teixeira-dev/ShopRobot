# [USEI04] Feasibility Check and Single-Robot Assignment

- **Priority:** P1
- **Story Points:** M (size on the board)
- **Module / Component:** `ESINF` (`shared-library`, package `com.example.planning`)
- **Status:** Done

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
- [x] **Gaps in the statement decided:** minimum battery value, cooling rule, ties and station occupancy are recorded as decisions D1 to D9 (see below). The cooling rule and the robot preference follow the forum clarifications R1 to R3 (#107).
- [x] **Inputs and outputs mapped:** order and minimum battery in; boolean or `AssignmentResult`, robot status and station free spots out.
- [x] **Estimated:** size M on the board.
- [x] **Small and actionable:** fits in Sprint 1. Splitting orders (USEI05) and a console menu option are out of scope.

---

## 💬 Customer Specifications & Clarifications

- For a given order, the system checks if one robot alone can deliver it: the robot must be READY, have enough weight and volume capacity, have at least the minimum battery, and have cooling if any item needs cooling (R1).
- Among the robots that can, the one with the highest battery is chosen. For an order without refrigerated items, robots without cooling come first (R3). The chosen robot changes from READY to BUSY and leaves its station, so the station has one more free spot.
- If no robot can deliver the order alone, nothing changes. Orders that do not fit in one robot are split in USEI05.
- The statement gives no value for the minimum battery, so the team chose one (D1).

### Clarifications

Forum answers that changed the cooling rule after the first version of this US (task #107). The acceptance criteria of #6 do not change.

| Date | Source | Topic | Answer (summary) |
| :--- | :--- | :--- | :--- |
| 19/10 | Client, forum thread "USEI04 and USEI05" | Robots with cooling | Robots with cooling should be kept for refrigerated products. |
| 22/10 | ESINF teacher, forum thread "USEI05 / USEI04 - Refrigerated robots and dry items" | Mixed orders | A robot with cooling may carry dry items. A robot without cooling must never carry an item with `needs_cooling = true`. A mixed order does not have to be split if one READY robot with cooling has enough weight and volume for all its items. |

Rules applied, taken from the two answers together:
- **R1:** any item that needs cooling requires a robot with cooling (D4).
- **R2:** a mixed order is feasible for one robot if a robot with cooling can carry its total weight and volume (D4).
- **R3:** an order without refrigerated items prefers robots without cooling; then the highest battery; then the lowest id (D9).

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
| **D4** | Cooling rule, in one method (`canCarryAlone`): if at least one item needs cooling (`OrderLoad.needsCooling`), the robot must have cooling (R1). A robot with cooling may also carry items without cooling, so a mixed order is feasible for one robot with cooling that can carry its **total** weight and volume (R2). An order without refrigerated items can use any robot. | **Forum** (ESINF teacher, 22/10), see Clarifications. It replaces the first team decision, where a mixed order was never feasible for one robot (#107). |
| **D5** | A tie on battery is broken by the lowest robot id, also inside the preference of D9. | Deterministic result. It works because ids have a fixed width (e.g. `R0001`). |
| **D6** | If the order is not feasible, no robot and no station changes. | AC4. |
| **D7** | No heap-based structure. The best robot is found in one pass over the robots, with a `Comparator` chosen by the load (D9). | Sprint 1 rule. |
| **D8** | `isFeasible` is read-only, and `assign` reuses it. | The feasibility check can be used on its own (AC1) without side effects. |
| **D9** | Robot preference (R3). For an order without refrigerated items: robots without cooling first, then the highest battery, then the lowest id (`WITHOUT_COOLING_FIRST`). A robot with cooling is chosen only when no robot without cooling is a candidate. For an order with refrigerated items only robots with cooling are candidates (D4), so the order is the highest battery, then the lowest id (`BEST_ROBOT_FIRST`). | **Forum** (client, 19/10, with the ESINF teacher, 22/10): robots with cooling are kept for refrigerated products. It refines AC2 ("highest battery") for orders without refrigerated items; the AC text of #6 does not change. |

---

## 🔒 Non-Functional Requirements & Security

- **Rule Enforcement:** no `PriorityQueue` or other heap-based structure (Sprint 1).
- **Data Integrity (NFR01):** a null order, an order without items, a minimum battery outside 0..100, an unknown station or an invalid status throws `IllegalArgumentException` with a clear message.
- **Performance:** O(Io + R) per order, supported by an empirical study.
- **Maintainability:** the single-robot compatibility rule lives in one method, `SingleRobotAssigner.canCarryAlone`, and the robot preference in two comparators, `BEST_ROBOT_FIRST` and `WITHOUT_COOLING_FIRST`.

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USEI01** (done): robots, stations and orders loaded into `SystemData`.

### Downstream Dependencies (Impacted by this story)
- **USEI05**: orders that one robot cannot carry are split there. `OrderLoad` and `canCarryAlone` are reused for each sub-order: a sub-order may mix items with and without cooling (R4), and `OrderLoad.ofSubOrder` counts its items that need cooling, so D4 applies to it as to an order. USEI05 was aligned with R1 to R3 in task #108: an order that USEI04 accepts for one robot is not split, and the two USEI05 tests that compare their result with USEI04 (`OrderSplitterTest.ac1RealData` and `MultiRobotAssignerTest.ac2OrderThatFitsOneRobotGetsTheUsei04Robot`) are enabled again.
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
- **Mixed cooling order:** feasible only with a robot with cooling that can carry the total weight and volume (R2). A robot without cooling is never a candidate, however big it is (R1).
- **Mixed order, robot with cooling too small:** not feasible, even if the robot could carry the refrigerated items alone (it must carry the total).
- **Refrigerated order:** only robots with cooling count; the one with the highest battery is chosen, even if a robot without cooling has more battery.
- **Order without cooling items:** a robot without cooling is chosen, even with a lower battery than a robot with cooling (R3).
- **Order without cooling items and no robot without cooling available** (not READY, too small or battery below the minimum): a robot with cooling is used (R3).
- **No READY robot:** not feasible; nothing changes.
- **Invalid input:** null or empty order, minimum battery outside 0..100, unknown station, invalid status → `IllegalArgumentException`.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC1) | `SingleRobotAssignerTest`, tests `AC1 - ...` | `isFeasible` is true only with a READY robot, battery ≥ minimum, enough weight and volume; limits and minimum are inclusive; the minimum can be a parameter. |
| **TC-02** (AC1) | `SingleRobotAssignerTest`, cooling tests (R1, R2); `OrderLoadTest`, `AC1 - the load needs cooling ...` | A refrigerated or mixed order needs a robot with cooling; a mixed order is feasible when that robot can carry its total weight and volume, and not feasible when it cannot or when no READY robot has cooling; a non-refrigerated order can use a robot with cooling; `canCarryAlone` is tested directly. |
| **TC-03** (AC1) | `SingleRobotAssignerTest`, `AC1 - isFeasible changes no robot and no station` | Statuses and free spots are equal before and after, for a true and a false answer. |
| **TC-04** (AC2) | `SingleRobotAssignerTest`, tests `AC2 - ...` | Highest battery wins; robots not READY or too small are ignored; a tie goes to the lowest id. |
| **TC-05** (AC3) | `SingleRobotAssignerTest`, tests `AC3 - ...`; `SystemDataTest` | The chosen robot becomes BUSY, its station gets one more free spot, nothing else changes. |
| **TC-06** (AC4) | `SingleRobotAssignerTest`, tests `AC4 - ...` | Not feasible (too heavy, or mixed without a READY robot with cooling): no robot, message with the order id (and `MIXED` for a mixed order), nothing changes. |
| **TC-07** | `RobotTest`, `OrderLoadTest`, invalid-argument tests | Invalid status, null or empty order, minimum outside 0..100 → `IllegalArgumentException`. |
| **TC-08** (AC2, R3) | `SingleRobotAssignerTest`, tests `AC2 - ...` with cooling (D9) | A mixed or refrigerated order goes to the robot with cooling with the highest battery. An order without refrigerated items goes to a robot without cooling even with a lower battery, uses a robot with cooling only when no robot without cooling can take it, and a tie between robots without cooling goes to the lowest id. |

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USEI04 Feasibility Check and Single-Robot Assignment](./qa-readme.md)

---

## 🧩 Related Modules & Classes

- **Domain:** `Robot.java` (status constants, `setStatus`), `SystemData.java` (`countParkedRobots`, `freeSpots`), `Order.java`, `OrderItem.java`, `Station.java`
- **Planning:** `OrderLoad.java`, `AssignmentResult.java`, `SingleRobotAssigner.java`
- **Tests:** `RobotTest` (3), `SystemDataTest` (4), `OrderLoadTest` (8: 6 of USEI04 and 2 of USEI05), `SingleRobotAssignerTest` (30)
- **Benchmark:** `SingleRobotAssignerBenchmark` (in `shared-library/src/test/java`, not run by the normal build)
- **Console:** Administration app (`app-two`), menu option 4 - Assign an order to one robot (`OrderAssignmentUI.assignToOneRobot`, tested in `OrderAssignmentUITest`)

---

## 🔄 Sequence Diagram

![Sequence diagram](sequence-diagram.svg)

(Source: `sequence-diagram.puml`)

Every arrow is a call in the current code (`SingleRobotAssigner.assign`). Simple getters (for example `Robot.getStatus` or `OrderItem.getWeight`) are left out; the notes say what each check reads.

---

## 📊 Report: Operations, Data Structures, Complexity and Empirical Study

### 1. Operations and Data Structures Justification

**Operations**
* `isFeasible(order, minBatteryPct)`: validates the arguments, builds the `OrderLoad` of the order (total weight, total volume, items that need cooling) and looks for the best candidate robot. Returns `true` if there is one. It only reads (D8).
* `assign(order, minBatteryPct)`: calls `isFeasible`. If it is false, it returns a not-feasible result with the reason and changes nothing (D6). Otherwise it finds the best robot again and sets its status to BUSY, which frees its station spot (D3).
* `canCarryAlone(robot, load)`: the single-robot compatibility rule (weight, volume and cooling, D4). It uses `OrderLoad.needsCooling()` (at least one item needs cooling).
* `countParkedRobots(stationId)` / `freeSpots(stationId)`: station occupancy, derived from the robots (D3).

**Data structures**
* **Robots (`HashMap<String, Robot>` from USEI01):** every check has to look at every robot (status, battery, capacity and cooling all matter), so the robots are visited once through `values()`, in O(R). No extra index is built.
* **Best robot: one pass with a `Comparator`:** the pass keeps the best robot seen so far. The comparator is chosen once per check, in O(1), from the load (D9). When the load needs cooling it is `BEST_ROBOT_FIRST` (*highest battery, then lowest id*); only robots with cooling are candidates then. Otherwise it is `WITHOUT_COOLING_FIRST` (*without cooling first, then highest battery, then lowest id*). Each comparison is still O(1). Sorting all robots would cost O(R log R) to get just one robot. A sorted index (`TreeMap`/`TreeSet`) would have to be updated on every status or battery change and would still need filtering by capacity and cooling. A `PriorityQueue` (heap) is forbidden in Sprint 1 (D7).
* **Order items (`ArrayList` inside `Order`, from USEI01):** read once by `OrderLoad.of`. After that, each robot is checked against the totals in O(1) instead of going through the items again.
* **Valid statuses (`Set.of`)**: `contains` in O(1).
* **Station occupancy, derived:** the station is found by id in the `HashMap` in O(1), and the robots are counted in O(R). No stored counter, so it can never get out of sync (D3).

### 2. Theoretical Complexity Analysis

R = robots, S = stations, O = orders, I = order-item lines (all orders), Io = items in one order.

| Operation | Time | Extra space | Notes |
| :--- | :---: | :---: | :--- |
| `Robot.setStatus` | O(1) | O(1) | `Set.contains` |
| `OrderLoad.of(order)` | O(Io) | O(1) | One pass over the items |
| `OrderLoad.needsCooling()` | O(1) | O(1) | Uses the count kept by `OrderLoad.of` |
| `canCarryAlone(robot, load)` | O(1) | O(1) | Cooling check (R1, R2) + compares totals with the robot limits |
| Best robot (private `findBestRobot`) | O(R) | O(1) | Comparator chosen in O(1) (D9) + one pass over the robots, no sorting |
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

**Environment.** JDK 21.0.7 (Eclipse Temurin, OpenJDK 64-Bit Server VM), Windows 11 (10.0), 13th Gen Intel Core i7-1355U, 12 logical CPUs, 15.6 GB RAM, max heap 4006 MiB. Run on 2026-10-23, after the cooling rule rework (#107). The first run (2026-10-15) used the old rule D4, where a mixed order was never feasible.

**How to re-run** (from `JavaApp`; the normal build skips it):

```bash
mvn -pl shared-library -am -Dtest=SingleRobotAssignerBenchmark -Dsurefire.failIfNoSpecifiedTests=false -Dbenchmark=true test
```

**Series A - R varies (Io = 10)**

| R | Io | O | Feasible | Median run (ms) | Time per check (us) | Time ratio vs previous row |
|---:|---:|---:|---:|---:|---:|---:|
| 100 | 10 | 1000 | 810/1000 | 3.325 | 3.325 | - |
| 500 | 10 | 1000 | 791/1000 | 3.521 | 3.521 | 1.06 |
| 1000 | 10 | 1000 | 810/1000 | 7.893 | 7.893 | 2.24 |
| 5000 | 10 | 1000 | 806/1000 | 98.605 | 98.605 | 12.49 |
| 10000 | 10 | 1000 | 807/1000 | 250.047 | 250.047 | 2.54 |
| 50000 | 10 | 1000 | 785/1000 | 2439.836 | 2439.836 | 9.76 |

**Series B - Io varies (R = 1000)**

| R | Io | O | Feasible | Median run (ms) | Time per check (us) | Time ratio vs previous row |
|---:|---:|---:|---:|---:|---:|---:|
| 1000 | 5 | 3000 | 2427/3000 | 26.109 | 8.703 | - |
| 1000 | 10 | 3000 | 2417/3000 | 26.279 | 8.760 | 1.01 |
| 1000 | 50 | 3000 | 2410/3000 | 25.346 | 8.449 | 0.96 |
| 1000 | 100 | 3000 | 2369/3000 | 24.306 | 8.102 | 0.96 |
| 1000 | 500 | 3000 | 2386/3000 | 37.692 | 12.564 | 1.55 |
| 1000 | 1000 | 1500 | 1207/1500 | 25.736 | 17.158 | 1.37 |
| 1000 | 5000 | 300 | 60/300 | 13.473 | 44.910 | 2.62 |
| 1000 | 20000 | 75 | 0/75 | 8.447 | 112.632 | 2.51 |

**Real data - `JavaApp/data`** (each run checks every order 100 times)

| R | O | I (item lines) | Feasible | Checks per run | Median run (ms) | Time per check (us) |
|---:|---:|---:|---:|---:|---:|---:|
| 30 | 200 | 739 | 134/200 | 20000 | 6.159 | 0.308 |

**Interpretation.**
* **Series B (Io):** up to Io = 100 the time per check stays between 8.102 and 8.760 us. The fixed cost of visiting the 1,000 robots dominates. From Io = 500 on, it grows with Io, but never faster than Io: from Io = 1,000 to 5,000 (×5 items) the time grows ×2.62, and from 5,000 to 20,000 (×4 items) it grows ×2.51. The cost per extra item is (44.910 − 17.158) / 4,000 ≈ 0.0069 us from Io = 1,000 to 5,000, and (112.632 − 44.910) / 15,000 ≈ 0.0045 us from Io = 5,000 to 20,000. A fixed part for R plus at most a constant cost per item is what O(Io + R) predicts. In the first run the cost per item was almost the same in both intervals (about 0.0082 us). This time it drops for the largest orders, which have only 75 to 300 orders per run. The cause was not measured.
* **Series A (R):** from 500 to 1,000 robots (×2) the time grows ×2.24, close to linear. R = 100 is slower than expected (3.325 us; 1.528 us in the first run). It is the first case measured, and the fixed part of each check (`OrderLoad.of` over 10 items) weighs the most there; the cause was not measured. Beyond 1,000 robots the growth is steeper: from 1,000 to 5,000 robots (×5) the time grows ×12.49, and from 10,000 to 50,000 (×5) it grows ×9.76. The time per robot goes from 7.893 / 1,000 ≈ 0.0079 us at R = 1,000 to 2439.836 / 50,000 ≈ 0.0488 us at R = 50,000. The code does the same O(1) work for each robot, so the theoretical complexity is still O(Io + R). The extra cost is **likely** due to cache effects: with many robots the objects no longer fit in the CPU caches. This was not measured.
* **Feasible column:** about 79% to 81% of the synthetic orders with Io ≤ 1,000 are now feasible, against about 60% in the first run. The 20% of mixed orders are now feasible when a READY robot with cooling can carry them (R2). The time per check did not change in a consistent way (for example 7.210 → 7.893 us at R = 1,000 in Series A, 9.314 → 8.760 us at Io = 10 in Series B). This is expected: the rework only adds the O(1) choice of the comparator per check.
* **Real data:** 0.308 us per check with 30 robots (16 READY with battery ≥ 20%, 4 of them with cooling). **134 of the 200 orders** are feasible for one robot, against 59 with the old D4. By kind: 41 of 50 orders without refrigerated items, 18 of 19 orders where every item is refrigerated, and 75 of 131 mixed orders. The split by kind comes from a separate count over the CSV files with the same rule; its total matches the 134 of the benchmark. Checked one order at a time, every one of the 41 orders without refrigerated items has a robot without cooling that can take it, so R3 never has to fall back to a robot with cooling on this data. The other 66 orders go to USEI05.
* **Conclusion:** the measurements agree with O(Io + R) for Io, and for R up to about 1,000 robots. Above that, the growth is steeper than linear, likely because of memory effects and not because of the algorithm. The provided data has 30 robots, far below that point. The cooling rule rework (#107) does not change the complexity.

---

## 🚧 Known Limitations

- **Same order assigned twice:** the ESINF `Order` has no status yet, so `assign` can be called twice for the same order and take two robots. There is no guard, by decision.
- **Robots with cooling can still run out:** R3 keeps robots with cooling for refrigerated items only inside one decision. An order without refrigerated items still takes a robot with cooling when no robot without cooling is a candidate, and a mixed order always takes one (R2). Each order is decided alone, with no look-ahead, so a later refrigerated order may find no free robot with cooling.
- **No epsilon:** weight and volume are sums of `double` values compared with `<=` without a tolerance. A rounding error could reject an order whose exact total equals the robot limit.
- **Negative free spots:** `freeSpots` can be negative if a station holds more robots than its capacity (the imported data is not checked for this).
- **Ids compared alphabetically:** the tie-break is correct only with fixed-width ids (`R0001`, `R0002`, …). With `R9` and `R10`, `R10` would come first.
- **Status not validated on import:** the `Robot` constructor and `CsvImporter` still accept any status text (D2).

---

## 🏁 Definition of Done (DoD) for this US

### Functionality and QA
- [x] AC1 to AC4 verified by someone other than the author, and the result registered in [qa-readme.md](./qa-readme.md).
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
- [x] Merged into `main` (trunk-based), with the commits tagged `[USEI04]` or linked to #70 and #107 (not to issue #6).
- [ ] Nightly build green after the merge.

### Documentation and board
- [x] `doc/USEI04/readme.md` complete; `doc/USEI04/qa-readme.md` ready for QA.
- [x] Domain model and glossary not affected (`OrderLoad` and `AssignmentResult` are technical classes, not business concepts).
- [x] Assigned Work table in `doc/readme.md` updated (DEV).
- [x] Assigned Work table in `doc/readme.md` updated (QA).
- [x] Generative AI use declared (§3.6) in [`doc/ai-usage-log.md`](../ai-usage-log.md).
- [ ] Hours registered, sub-issues closed, Status set to Done and issue closed.

### Rework #107 (cooling rule clarified in the forum)
- [x] R1 and R2 applied in `canCarryAlone` with `OrderLoad.needsCooling()`; R3 applied in the robot choice (D4 rewritten, D9 added).
- [x] Tests written first (TDD) for R1 to R3, with the AC id in their `@DisplayName`.
- [x] Clarifications, edge cases, known limitations and real-data numbers updated; benchmark re-run and empirical study updated.
- [x] `mvn -B clean verify` green (JDK 21; `shared-library`: 173 tests, 0 failures, 0 skipped after #108, which enabled the two USEI05 tests again), with no heap-based structure.
- [x] USEI05 aligned with R1 to R3 and its two disabled tests enabled again (#108).

No separate QA round for the rework (team decision): it is a correction of a US already approved by QA, and it is covered by the automated tests above.
