# [USEI05] Split Orders into Sub-Orders

- **Priority:** TBD
- **Story Points:** TBD
- **Module / Component:** `ESINF` (`shared-library`, packages `com.example.domain` and `com.example.planning`)
- **Status:** Testing

---

## 👤 User Story Description

> **As a** System Operator,
> **I want** to split purchase orders that are too big or have incompatible items into sub-orders,
> **so that** every order can be delivered by several robots, even when no single robot can carry it.

Area: ESINF | Sprint: 1 | Depends on: USEI01; USEI04 | Unblocks: None in Sprint 1

Description: When a purchase order cannot be fulfilled by a single robot, it is divided into sub-orders. Items are grouped so that they are compatible (for example, refrigerated items travel apart from the others) and each group respects the weight and volume limits of a robot. Each sub-order is then assigned to a different available robot, and the result is shown in a summary. It builds on the data loaded in USEI01 and on the single-robot check and assignment of USEI04.

---

## 🚦 Definition of Ready (DoR) for this US

- [x] **Clear User Story:** written as *As a / I want / so that* (issue #8).
- [x] **Acceptance Criteria:** AC1 to AC4 written in Given / When / Then, each one testable.
- [x] **Upstream dependencies done:** USEI01 loads the robots, stations and orders into `SystemData`; USEI04 gives `OrderLoad`, `canCarryAlone`, the minimum battery and the best-robot rule.
- [x] **Gaps in the statement decided:** compatibility rule, sub-order limits, split algorithm, choosing order and the "not enough robots" case are recorded as team decisions D1 to D14 (see below).
- [x] **Inputs and outputs mapped:** order and minimum battery in; `SplitResult` / `MultiRobotPlan`, robot statuses and station free spots out.
- [x] **Sub-issues created:** #71 to #77.
- [x] **Small and actionable:** fits in Sprint 1. Routes and stops of the sub-orders and a console menu option are out of scope.

---

## 💬 Customer Specifications & Clarifications

- An order is split into sub-orders. Refrigerated items never travel with non-refrigerated items (glossary: Sub-Order), and each sub-order respects the weight and volume limits of a robot.
- Every order has at least one sub-order; an order that fits one robot has exactly one.
- Each sub-order is assigned to a different available robot (READY, battery ≥ the minimum of USEI04). The chosen robots change from READY to BUSY and leave their stations.
- If some sub-order cannot get a robot, no sub-order is assigned and nothing changes.
- A summary shows the original order, the sub-orders and the robot of each one.

---

## ✅ Acceptance Criteria

- [ ] **AC1 - Split into sub-orders**
  **Given** I am a System Operator and I have an order that no single robot can fulfil,
  **When** I split it,
  **Then** it is divided into sub-orders where items are grouped by compatibility (for example, refrigerated apart from non-refrigerated) and each sub-order respects the weight and volume limits of a robot.

- [ ] **AC2 - Different robots**
  **Given** I am a System Operator and an order was split into sub-orders,
  **When** I assign them,
  **Then** each sub-order is linked to a different available robot.

- [ ] **AC3 - Summary**
  **Given** I am a System Operator and the sub-orders of an order were assigned to robots,
  **When** I ask for the result,
  **Then** a summary shows the original order, the sub-orders and the robot assigned to each one.

- [ ] **AC4 - Not enough robots**
  **Given** I am a System Operator and an order has more sub-orders than available robots,
  **When** I try to assign them,
  **Then** no sub-order is assigned.

---

## 🧭 Assumed Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | Two phases. `OrderSplitter.split` only reads the robots and returns a `SplitResult`; `MultiRobotAssigner.assign` splits, chooses the robots and returns a `MultiRobotPlan` (the summary). | The split can be tested on its own, without side effects; the assignment reuses it. |
| **D2** | Compatibility rule: only cooling vs non-cooling. A `SubOrder` is refrigerated or not and `SubOrder.addItem` rejects an item with the other cooling need. | Glossary "Sub-Order"; same rule as USEI04 D4. The statement gives no other incompatibility. |
| **D3** | Available robot = READY and battery ≥ the minimum (`minBatteryPct`, default `SingleRobotAssigner.DEFAULT_MIN_BATTERY_PCT = 20`, USEI04 D1). The rule is `SingleRobotAssigner.isAvailable`. | One definition for USEI04 and USEI05. |
| **D4** | Sub-order limits = the largest available robot of the class: robots with cooling for refrigerated items, every robot for the others. Largest = highest max weight, then highest max volume, then lowest id. | Every sub-order then fits at least one robot of its class. |
| **D5** | Shortcut: if one available robot can carry every item of a class (`canCarryAlone`), those items stay in one sub-order. | An order that fits one robot gets exactly one sub-order, even when the robot that fits is not the "largest" one (D4); the same 59 orders as USEI04. |
| **D6** | Otherwise, per class: sort the items by dominant size = max(weight / maxWeight, volume / maxVolume) of the largest robot, descending (tie: higher weight, then item name), then first fit: each item goes into the first sub-order where it still fits, or a new one. | First Fit Decreasing, a standard heuristic for bin packing; the dominant size handles weight and volume together; the ties make it deterministic. |
| **D7** | Not splittable → nothing is assigned and nothing changes. Three messages: no robot available (READY with battery ≥ minimum) for the order's items; a refrigerated item but no available robot with cooling; an item bigger than the largest available robot of its class (names the item and the robot). | The System Operator knows what to fix. |
| **D8** | A splittable order has at least one sub-order. Ids are `<orderId>-1`, `-2`, …, refrigerated sub-orders first. | Glossary: "Every order has at least one sub-order". |
| **D9** | Choosing order: refrigerated sub-orders first, then larger dominant size, then higher weight, then id. Each takes, among the unused available robots that can carry it (`canCarryAlone`), the one with the highest battery, then the lowest id (`BEST_ROBOT_FIRST`, USEI04 D5). | Robots with cooling are kept for the refrigerated sub-orders, and large sub-orders get the large robots before small sub-orders take them. |
| **D10** | All or nothing: only when every sub-order has a robot do the robots change to BUSY (`Robot.setStatus`). Otherwise nothing changes and the plan says how many robots are missing (sub-orders that got no robot). | AC4. |
| **D11** | The robot of each sub-order is kept in `MultiRobotPlan` (a map by sub-order id), not in `SubOrder`. | A not assigned plan never leaves sub-orders half linked; same idea as `AssignmentResult` (USEI04). The domain model association SubOrder–Robot is held by the plan for now. |
| **D12** | Station occupancy stays derived (USEI04 D3): a robot that becomes BUSY frees its spot. | No counter to keep in sync. |
| **D13** | No heap-based structure; sorting with `List.sort` and a `Comparator` is used. | Sprint 1 rule. |
| **D14** | USEI04 code changed as little as possible: new `OrderLoad.ofSubOrder` (not an `of` overload, which would make `OrderLoad.of(null)` ambiguous); in `SingleRobotAssigner`, `BEST_ROBOT_FIRST` and `validateMinBattery` became package-private and `isAvailable` was added. The 22 USEI04 tests did not change. | Reuse instead of duplicating rules. |

---

## 🔒 Non-Functional Requirements & Security

- **Rule Enforcement:** no `PriorityQueue` or other heap-based structure (Sprint 1).
- **Data Integrity (NFR01):** a null system data, a null order, an order without items, a null or empty sub-order, an item with the wrong cooling need for its sub-order, an empty sub-order id or a minimum battery outside 0..100 throws `IllegalArgumentException` with a clear message.
- **Performance:** O(Io log Io + Io·K + K·R) per order, supported by an empirical study.
- **Maintainability:** compatibility and capacity checks are reused from USEI04 (`canCarryAlone`, `OrderLoad`); the split and the assignment are separate classes.

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USEI01** (done): robots, stations and orders loaded into `SystemData`.
- **USEI04** (done): `OrderLoad`, `SingleRobotAssigner.canCarryAlone`, `DEFAULT_MIN_BATTERY_PCT`, `Robot.setStatus`, derived station occupancy.

### Downstream Dependencies (Impacted by this story)
- None in Sprint 1. Later sprints add the stops and routes of each sub-order (domain model: SubOrder `1 *-- 1..*` Stop).

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| `order` | `Order` | Yes | `SystemData.getOrders()` | At least one item |
| `minBatteryPct` | `int` | No | Caller | 0 to 100; default 20 (D3) |
| `robots` | `Map<String, Robot>` | Yes | `SystemData.getRobots()` (USEI01) | Status, battery, max weight, max volume, cooling |
| `stations` | `Map<String, Station>` | Yes | `SystemData.getStations()` (USEI01) | Capacity per station |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| split | `SplitResult` | Caller | `isSplittable()`, `getSubOrders()` (`O00001-1`, `O00001-2`, …), `getMessage()`; changes nothing |
| plan | `MultiRobotPlan` | Caller | `isAssigned()`, `getSubOrders()`, `getRobot(subOrder)` (null if not assigned), `getMissingRobots()`, `getMessage()`, `toString()` = summary |
| robot status | `String` | `Robot` | READY → BUSY for each chosen robot, only when the plan is assigned |
| free spots | `int` | `SystemData.freeSpots(stationId)` | One more per chosen robot of that station |

Summary example (real data, order `O00001`):

```
Order O00001 (customer C0050, 3 item(s), 6.90 kg, 21.30 l): 2 sub-order(s), assigned.
  O00001-1     | refrigerated     |   1 item(s) |     0.20 kg |     0.30 l | robot R0028 (battery 93%, station S006)
  O00001-2     | non-refrigerated |   2 item(s) |     6.70 kg |    21.00 l | robot R0018 (battery 100%, station S001)
```

---

## ⚠️ Edge Cases

- **Order that fits one robot:** exactly one sub-order, `<orderId>-1`, assigned to the same robot as USEI04.
- **Totals equal to the limits:** fit (`<=`).
- **Order with only refrigerated items:** only robots with cooling are used.
- **Robot that fits is not the "largest":** the shortcut (D5) keeps the items in one sub-order.
- **Item bigger than the largest robot of its class:** not splittable, the message names the item and the robot; nothing changes.
- **Refrigerated item and no available robot with cooling:** not splittable, with its own message.
- **No available robot at all:** not splittable, with its own message.
- **More sub-orders than robots, or too few robots with cooling:** no sub-order is assigned, nothing changes, the message says how many robots are missing.
- **Equal items:** `List.sort` is stable, so no item is lost or reordered at random.
- **Invalid input:** see NFR01 above → `IllegalArgumentException`.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC1) | `OrderSplitterTest`, `SubOrderTest`, cooling tests | Refrigerated items never share a sub-order with non-refrigerated ones; refrigerated sub-orders come first. |
| **TC-02** (AC1) | `OrderSplitterTest`, first fit, dominant size and tie tests | Sub-orders within the limits of the largest robot of the class; largest items first; ties by weight, then name. |
| **TC-03** (AC1) | `OrderSplitterTest`, one-robot tests | Exactly one sub-order when one robot can carry the order, also when it is not the largest robot. |
| **TC-04** (AC1) | `OrderSplitterTest`, not splittable tests | Three different messages; the item is named; nothing changes. |
| **TC-05** (AC1) | `OrderSplitterTest`, `split changes no robot and no station`, random orders | Read-only; every item in exactly one sub-order; every sub-order fits a robot; ids `<orderId>-1..K`. |
| **TC-06** (AC2) | `MultiRobotAssignerTest`, tests `AC2 - ...` | Different robots; refrigerated and larger sub-orders choose first; highest battery, then lowest id; a second order gets other robots. |
| **TC-07** (AC2) | `MultiRobotAssignerTest`, status and station tests | Chosen robots READY → BUSY, the others unchanged; each station gets one free spot per robot that leaves it. |
| **TC-08** (AC3) | `MultiRobotAssignerTest`, tests `AC3 - ...` | The summary shows the original order, each sub-order and its robot; not assigned and not splittable summaries show why. |
| **TC-09** (AC4) | `MultiRobotAssignerTest`, tests `AC4 - ...` | Not enough robots (or robots with cooling): nothing assigned, nothing changes, missing robots counted. |
| **TC-10** | `OrderSplitterTest` and `MultiRobotAssignerTest`, real data | 9 not splittable, 191 assigned (each on the initial robots), 59 with one sub-order = the 59 feasible in USEI04. |
| **TC-11** | Invalid-argument tests | `IllegalArgumentException` for every invalid input of NFR01. |
| **TC-12** | `SingleRobotAssignerTest` | The 22 USEI04 tests pass unchanged. |

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USEI05 Split Orders into Sub-Orders](./qa-readme.md)

---

## 🧩 Related Modules & Classes

- **Domain:** `SubOrder.java` (new), `Robot.java`, `Order.java`, `OrderItem.java`, `SystemData.java`
- **Planning:** `OrderSplitter.java`, `SplitResult.java`, `MultiRobotAssigner.java`, `MultiRobotPlan.java` (new); `OrderLoad.java` (`ofSubOrder`), `SingleRobotAssigner.java` (`isAvailable`, visibility only)
- **Tests:** `SubOrderTest` (6), `OrderLoadTest` (7, 2 new), `OrderSplitterTest` (17), `MultiRobotAssignerTest` (19), `RealDataFixture` (helper)
- **Benchmark:** `MultiRobotAssignerBenchmark` (in `shared-library/src/test/java`, not run by the normal build)

---

## 📊 Report: Operations, Data Structures, Complexity and Empirical Study

### 1. Operations and Data Structures Justification

**Operations**
* `OrderSplitter.split(order, minBatteryPct)`: validates the arguments, separates the items into refrigerated and non-refrigerated, finds the largest available robot of each class, and splits each class (shortcut D5, else sort + first fit, D6). Returns the sub-orders or the reason why the order cannot be split (D7). It only reads.
* `MultiRobotAssigner.assign(order, minBatteryPct)`: calls `split`; sorts the sub-orders in choosing order (D9); for each one finds the best unused available robot that can carry it; if none is missing, sets the chosen robots to BUSY (D10). Returns a `MultiRobotPlan`.
* `MultiRobotPlan.toString()`: the summary (AC3); `getRobot(subOrder)` gives the robot of a sub-order.
* `SubOrder.addItem` / `SubOrder.fits`: add an item and update the totals; check if an item still fits under given limits.
* `OrderLoad.ofSubOrder` + `SingleRobotAssigner.canCarryAlone`: the USEI04 capacity and cooling check, reused for each sub-order.

**Data structures**
* **Items of one class (`ArrayList<OrderItem>`):** built in one pass and sorted once with `List.sort` (TimSort, O(n log n), stable). Only sequential access is needed. A `TreeSet` would drop items that compare as equal (two identical items) and gives nothing more than one sort.
* **Sub-orders being filled (`ArrayList<SubOrder>`):** first fit must look at them in creation order and stop at the first that fits, so a list scanned from the start is the natural choice. Each `SubOrder` keeps its totals, so `fits` is O(1).
* **Robots (`HashMap<String, Robot>` from USEI01):** every choice must look at status, battery, capacity, cooling and "already used", so each search is one pass over `values()`, O(R), keeping the best robot seen with a `Comparator` (as in USEI04). Sorting the robots once per order would cost O(R log R) and still need filtering; a sorted index would have to be updated on every status or battery change; a `PriorityQueue` is forbidden in Sprint 1.
* **Robots already used in this plan (`HashSet<String>`):** `contains` and `add` in O(1).
* **Robot of each sub-order (`HashMap<String, Robot>`, copied with `Map.copyOf`):** `getRobot` in O(1). The summary goes through the sub-orders in id order.
* **Sub-orders in choosing order (`ArrayList<SubOrder>` copy, sorted):** K is small, O(K log K).

### 2. Theoretical Complexity Analysis

R = robots, S = stations, O = orders, I = order-item lines (all orders), Io = items in one order, K = sub-orders of one order (K ≤ Io).

| Operation | Time | Extra space | Notes |
| :--- | :---: | :---: | :--- |
| `SubOrder.addItem` / `fits` | O(1) | O(1) | Totals kept up to date |
| `OrderLoad.ofSubOrder` | O(1) | O(1) | Uses the sub-order totals |
| `largestAvailableRobot` | O(R) | O(1) | One pass, no sorting |
| Shortcut (D5), per class | O(Io + R) | O(Io) | One sub-order with all the items, one pass with `canCarryAlone` |
| Sort of one class | O(Io log Io) | O(Io) | `List.sort` |
| First fit of one class | O(Io · K) | O(K) | Each item looks at up to K sub-orders |
| `OrderSplitter.split` | **O(R + Io log Io + Io · K)** | O(Io + K) | Best case (shortcut for every class): O(Io + R) |
| Choosing order | O(K log K) | O(K) | Two more passes over the robots for the reference robots: O(R) |
| Robot search | O(K · R) | O(K) | One pass per sub-order |
| `MultiRobotAssigner.assign` | **O(Io log Io + Io · K + K · R)** | O(Io + K) | `split` + choosing order + robot search + K `setStatus` (R is inside K · R, because K ≥ 1) |
| `MultiRobotPlan.getRobot` | O(1) | O(1) | `HashMap` |
| `MultiRobotPlan.toString` | O(Io + K) | O(Io + K) | Totals of the order + one line per sub-order |
| `freeSpots` for every station | O(S · R) | O(1) | USEI04, unchanged |
| Assign every order, one after another | O(Σ(Io log Io + Io · K) + R · ΣK) | O(Io + K) | ≤ O(I log Io_max + I · K_max + R · ΣK); ΣK = sub-orders of all orders |

### 3. Empirical Study

**Goal.** Check how `split` and `assign` grow with R, Io and K, one variable at a time.

**Datasets.** The statement's medium and large datasets are not in the repository, so **synthetic data with a fixed seed (42)** was used, plus the real data in `JavaApp/data` (30 robots, 6 stations, 200 orders, 739 item lines).
* Synthetic robots: all in one station; sizes as in the real data (25 kg / 80 l, 40 / 140, 60 / 220, 80 / 320), so weight and volume grow together; 3 in 6 READY, the others BUSY, CHARGING or MAINTENANCE; about 35% with cooling; battery from 5 to 100%.
* Synthetic items: weight uniform in a range, volume 2.5 to 4 l per kg. 30% of the items need cooling in Series A and B; none in Series C.
* Series A: R varies, Io = 20 (3 to 13 kg per item), K = 3. O = min(1,000, 5,000,000 / R), so the largest cases do not take minutes.
* Series B: Io varies, R = 1,000; each order weighs about 240 kg in total (item weight 0.5 to 1.5 × 240 / Io), so K stays about 4. O = min(1,000, 1,500,000 / Io), so the data fits in memory.
* Series C: K varies through the item size (about K loads of 72 kg, 90% of the largest robot), Io = 1,000, R = 1,000, O = 100.

**Method.**
* 10 warm-up runs (so the JIT compiles the code), then 9 measured runs. The median run time is reported. Time per order = median run time / orders per run.
* `split` is read-only, so the whole loop over the orders is timed. `assign` is timed call by call: after each call, the robots it made BUSY are set back to READY **outside** the timed section, so every order is assigned on the same initial robots (not one after another).
* Data generation, the import of the real data and printing are outside the timed sections. Every result is added to a counter printed at the end, so the JIT cannot skip the calls.
* For the real data, each run goes through every order 100 times, because one pass is too short to time.
* The benchmark was run **twice** on the same code. The counts (K, assigned, splittable) are the same in both runs, because the data comes from the same seed; the times are not, so both runs are shown.

**Environment.** JDK 21.0.7 (Eclipse Temurin, OpenJDK 64-Bit Server VM), Windows 11 (10.0), 13th Gen Intel Core i7-1355U, 12 logical CPUs, 15.6 GB RAM, max heap 4006 MiB. Both runs on 2026-10-20, on a laptop in normal use (charging, browser and other programs open).

**How to re-run** (from `JavaApp`; the normal build skips it):

```bash
mvn -pl shared-library -am -Dtest=MultiRobotAssignerBenchmark -Dsurefire.failIfNoSpecifiedTests=false -Dbenchmark=true test
```

**Series A - R varies (Io = 20)** (times in us per order)

| R | Io | O | Average K | Assigned | split, run 1 | split, run 2 | assign, run 1 | assign, run 2 |
|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| 100 | 20 | 1000 | 3.00 | 1000/1000 | 7.789 | 22.470 | 17.163 | 45.069 |
| 500 | 20 | 1000 | 3.00 | 1000/1000 | 21.105 | 52.851 | 53.134 | 148.489 |
| 1000 | 20 | 1000 | 3.00 | 1000/1000 | 41.007 | 134.298 | 161.718 | 660.239 |
| 5000 | 20 | 1000 | 3.00 | 1000/1000 | 486.761 | 1096.877 | 1567.826 | 5197.775 |
| 10000 | 20 | 500 | 3.00 | 500/500 | 1339.966 | 2089.059 | 3738.923 | 5970.108 |
| 50000 | 20 | 100 | 2.99 | 100/100 | 10702.702 | 7194.721 | 32591.478 | 25400.419 |

**Series B - Io varies (R = 1000, about 240 kg per order)** (times in us per order)

| R | Io | O | Average K | Assigned | split, run 1 | split, run 2 | assign, run 1 | assign, run 2 |
|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| 1000 | 5 | 1000 | 4.27 | 1000/1000 | 37.464 | 26.343 | 211.516 | 161.386 |
| 1000 | 10 | 1000 | 4.06 | 1000/1000 | 42.524 | 26.467 | 206.449 | 158.005 |
| 1000 | 50 | 1000 | 3.98 | 1000/1000 | 62.291 | 40.393 | 215.927 | 158.889 |
| 1000 | 100 | 1000 | 4.01 | 1000/1000 | 76.834 | 48.637 | 240.787 | 169.988 |
| 1000 | 500 | 1000 | 3.99 | 1000/1000 | 253.004 | 157.995 | 394.230 | 273.985 |
| 1000 | 1000 | 1000 | 4.00 | 1000/1000 | 518.004 | 323.047 | 692.191 | 448.340 |
| 1000 | 5000 | 300 | 4.00 | 300/300 | 2654.781 | 1813.836 | 2966.787 | 1918.424 |
| 1000 | 20000 | 75 | 4.00 | 75/75 | 11617.981 | 7947.168 | 12662.520 | 8216.231 |

**Series C - K varies (Io = 1000, R = 1000, no cooling items)** (times in us per order)

| R | Io | O | Average K | Assigned | split, run 1 | split, run 2 | assign, run 1 | assign, run 2 |
|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| 1000 | 1000 | 100 | 1.00 | 100/100 | 53.054 | 35.966 | 101.020 | 67.907 |
| 1000 | 1000 | 100 | 5.00 | 100/100 | 647.359 | 466.756 | 848.172 | 600.939 |
| 1000 | 1000 | 100 | 9.59 | 100/100 | 614.996 | 524.946 | 857.794 | 706.966 |
| 1000 | 1000 | 100 | 45.81 | 100/100 | 780.442 | 534.102 | 1712.781 | 1227.908 |
| 1000 | 1000 | 100 | 91.32 | 100/100 | 952.564 | 589.135 | 2513.862 | 1753.105 |
| 1000 | 1000 | 100 | 232.22 | 0/100 | 1935.614 | 1184.701 | 10016.311 | 5342.602 |
| 1000 | 1000 | 100 | 459.48 | 0/100 | 2421.643 | 1839.612 | 12639.096 | 11078.999 |

**Real data - `JavaApp/data`** (each run goes through every order 100 times; times in us per order)

| R | O | I (item lines) | Splittable | Assigned | Max K | Calls per run | split, run 1 | split, run 2 | assign, run 1 | assign, run 2 |
|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| 30 | 200 | 739 | 191/200 | 191/200 | 5 | 20000 | 2.806 | 1.947 | 6.961 | 4.770 |

Sub-orders per splittable order (K: orders), both runs: `{1=59, 2=76, 3=26, 4=23, 5=7}`. So 9 orders are not splittable (an item bigger than the largest robot of its class), 191 are assigned (each on the initial robots), and 59 have one sub-order (the same 59 as USEI04, checked in `OrderSplitterTest`).

**Interpretation.**
* **Noise between runs:** in Series B, C and the real data, run 2 took 0.53 to 0.88 of the time of run 1. In Series A it went the other way: run 2 was 1.6 to 4.1 times slower up to R = 10,000, and not regular (from R = 5,000 to 10,000, ×2 robots, `assign` grew only ×1.15). The data and the counts are the same, so the difference comes from the machine (in normal use), not from the code. The cause was not measured. Because of this, only run 1 of Series A is used below for growth, and absolute times should not be compared between rows of different runs.
* **Series A (R), run 1:** from 500 to 1,000 robots `split` grows ×1.94 (0.0422 → 0.0410 us per robot), as the O(R) passes predict. `assign` grows ×3.04 there, more than ×2. From 1,000 to 50,000 robots the cost per robot grows ×5.2 for `split` (0.041 → 0.214 us) and ×4.0 for `assign` (0.162 → 0.652 us). The code does the same O(1) work for each robot, so the model predicts a constant cost per robot. As in USEI04, the extra cost is **likely** due to memory effects (with many robots the objects no longer fit in the CPU caches). This was not measured. So the measurements agree with the K · R term (and with O(R) in `split`) only up to about 1,000 robots.
* **Series B (Io), K about 4:** up to Io = 100, `split` is dominated by the passes over the 1,000 robots (26 to 77 us). From Io = 1,000 on it grows with Io: ×5.13 / ×5.61 (runs 1 / 2) from 1,000 to 5,000 items, and ×4.38 in both runs from 5,000 to 20,000. Io log Io predicts ×6.16 and ×4.65, and a linear cost predicts ×5 and ×4. The measurements are between the two, and the time per item grows slowly (run 2: 0.323 → 0.363 → 0.397 us). This agrees with O(Io log Io + Io · K) with a small K, but the data cannot clearly separate Io log Io from Io. The robot part (`assign` − `split`, a difference of two medians) stays between 116 and 175 us up to Io = 1,000 in both runs, as expected with K and R fixed. It grows at Io = 20,000 (1044.54 / 269.06 us) and, in run 1 only, at Io = 5,000 (312.01 us). The model does not predict this. A likely reason is that a large order fills the caches before the robot passes, but this was not measured.
* **Series C (K):** from K = 1 to K = 5 `split` grows ×12 / ×13. Here K is not the cause: with K = 1 every item fits one robot, so the shortcut (D5) skips the sort and the first fit. From K = 5 to K = 459 (×92), `split` grows only ×3.7 / ×3.9, about 3 to 4 ns per extra item-sub-order check. Io · K is an upper bound, because first fit stops at the first sub-order that fits. The robot part grows linearly with K. In run 2 it is 13 to 27 us per sub-order (one pass over 1,000 robots) for every K ≥ 5, which matches K · R. In run 1 the K ≈ 232 row costs 34.8 us per sub-order. Run 2 does not reproduce it (17.9 us), so it is treated as noise. With K ≈ 232 and 459 no order is assigned. The sub-orders weigh about 78 kg on average (for K ≈ 232: about 1,000 items × 18 kg / 232.22 ≈ 77.5 kg), so most of them only fit the 80 kg robots, and there are not enough of those. The orders with K ≈ 91, whose sub-orders weigh about the same (78.8 kg), were all assigned. See Known Limitations, "Sub-orders sized for the largest robot".
* **Real data:** with 30 robots one order takes about 2 to 3 us to split and 5 to 7 us to split and assign. The counts confirm the expected results: 9 not splittable, 191 assigned, 59 with one sub-order.
* **Conclusion:** the measured growth agrees with the analysis in its shape: linear in R for a fixed K (up to about 1,000 robots), close to Io log Io in Io, and linear in K for the robot part. It does **not** agree in three places: the cost per robot grows above about 1,000 robots (also in USEI04), the robot part grows with the largest orders (Io = 5,000 and 20,000), and the times change between runs by a factor of up to 4. None of these points to a different algorithm complexity, but they were not measured. The provided data has 30 robots and at most 9 items per order, far below those sizes.

---

## 🚧 Known Limitations

- **First fit is a heuristic:** First Fit Decreasing does not always give the minimum number of sub-orders (bin packing is NP-hard), so an order may use one robot more than strictly needed.
- **Greedy robot choice:** each sub-order takes the robot with the highest battery among those that can carry it, with no backtracking. In some cases another matching of sub-orders and robots would work while this one reports missing robots.
- **Sub-orders sized for the largest robot:** with D4 the sub-orders are filled up to the largest robot of the class, so they may need large robots even when several small robots are free (the order is then "not enough robots").
- **"Largest robot" in one order of keys:** with robots whose weight and volume do not grow together (for example 80 kg / 100 l and 40 kg / 320 l), D4 uses the limits of only one robot, so an item that another robot could carry may be reported as too big, unless the shortcut (D5) applies. In the provided data the sizes grow together.
- **Split depends on the current availability:** the limits come from the robots available now, so the same order can be split in a different way later.
- **Same order assigned twice:** the ESINF `Order` has no status yet, so `assign` can be called twice for the same order (same limitation as USEI04).
- **No epsilon:** weights and volumes are sums of `double` values compared with `<=` without a tolerance.
- **Ids compared alphabetically:** the tie-breaks are correct with fixed-width ids (`R0001`, `O00001`); sub-order `O1-10` sorts before `O1-2`, which only matters for sub-orders of exactly the same size.
- **No console menu option yet:** the feature is only reachable from code and tests.

---

## 🏁 Definition of Done (DoD) for this US

### Functionality and QA
- [ ] AC1 to AC4 verified by someone other than the author, and the result registered in [qa-readme.md](./qa-readme.md).
- [x] Each AC covered by at least one automated test with the AC id in its `@DisplayName`.
- [x] Tests prove that `split` changes nothing and that a not splittable or not assigned order changes no robot and no station.
- [x] Real data checked: 9 not splittable, 191 assigned, 59 with one sub-order (the same as USEI04).
- [x] Related features checked: the USEI01 and USEI04 tests still pass, unchanged.

### Code quality
- [x] No `PriorityQueue` or other heap-based structure.
- [x] Business rules validated with `IllegalArgumentException` and clear messages (NFR01).
- [x] USEI04 rules reused (`canCarryAlone`, `OrderLoad`, `isAvailable`, `BEST_ROBOT_FIRST`) instead of duplicated.
- [x] Javadoc on all new public classes and methods; time complexity on non-trivial methods (`split`, `assign`, robot search and summary).
- [x] Unit tests written following TDD and passing (`mvn clean verify`, JDK 21).

### Report
- [x] Operations, data structures and their justification.
- [x] Time complexity in terms of R, S, O, I, Io and K.
- [x] Empirical study backed by a benchmark that is in the repository and can be re-run.

### Integration
- [ ] Merged into `main` (trunk-based), with the commits linked to issue #8.
- [ ] Nightly build green after the merge.

### Documentation and board
- [x] `doc/USEI05/readme.md` complete; `doc/USEI05/qa-readme.md` ready for QA.
- [x] Domain model and glossary not affected (`SubOrder` already exists with `subOrderId` and `refrigerated`; `SplitResult` and `MultiRobotPlan` are technical classes).
- [x] Assigned Work table in `doc/readme.md` updated (DEV).
- [ ] Assigned Work table in `doc/readme.md` updated (QA).
- [ ] Priority and story points copied from the board.
- [ ] Generative AI use declared (§3.6).
- [ ] Hours registered, sub-issues #71 to #77 closed, Status set to Done and issue closed.
