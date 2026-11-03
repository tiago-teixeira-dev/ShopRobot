# [USEI05] Split Orders into Sub-Orders

- **Priority:** P1
- **Story Points:** L (size on the board)
- **Module / Component:** `ESINF` (`shared-library`, packages `com.example.domain` and `com.example.planning`)
- **Status:** Done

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
- [x] **Gaps in the statement decided:** compatibility rule, sub-order limits, split algorithm, choosing order and the "not enough robots" case are recorded as team decisions D1 to D16 (see below). The cooling rule follows the forum clarifications R1 to R4 (#108).
- [x] **Inputs and outputs mapped:** order and minimum battery in; `SplitResult` / `MultiRobotPlan`, robot statuses and station free spots out.
- [x] **Sub-issues created:** #71 to #77.
- [x] **Small and actionable:** fits in Sprint 1. Routes and stops of the sub-orders and a console menu option are out of scope.

---

## 💬 Customer Specifications & Clarifications

- An order is split into sub-orders only when no single robot can carry it (R2). Items that need cooling travel only on robots with cooling (R1); items without cooling may share their sub-order (R4). Each sub-order respects the weight and volume limits of a robot.
- Every order has at least one sub-order; an order that fits one robot has exactly one.
- Each sub-order is assigned to a different available robot (READY, battery ≥ the minimum of USEI04). The chosen robots change from READY to BUSY and leave their stations.
- If some sub-order cannot get a robot, no sub-order is assigned and nothing changes.
- A summary shows the original order, the sub-orders and the robot of each one.

### Clarifications

Forum answers that changed the cooling rule after the first version of this US (task #108, after #107 in USEI04). The acceptance criteria of #8 do not change.

| Date | Source | Topic | Answer (summary) |
| :--- | :--- | :--- | :--- |
| 19/10 | Client, forum thread "USEI04 and USEI05" | Robots with cooling | Robots with cooling should be kept for refrigerated products. |
| 22/10 | ESINF teacher, forum thread "USEI05 / USEI04 - Refrigerated robots and dry items" | Mixed orders | A robot with cooling may carry dry items. A robot without cooling must never carry an item with `needs_cooling = true`. A mixed order does not have to be split if one READY robot with cooling has enough weight and volume for all its items. |

Rules applied, taken from the two answers together (#108):
- **R1:** any order or sub-order with an item that needs cooling requires a robot with cooling (D2).
- **R2:** a mixed order stays with one robot when a robot with cooling can carry its total weight and volume (USEI04); USEI05 only splits when no single robot can (D15).
- **R3:** a sub-order without cooling items prefers robots without cooling; then the highest battery; then the lowest id, as in USEI04 (D9).
- **R4:** in a split, items with and without cooling may share a sub-order that goes to a robot with cooling; they are separated only when needed (D16).

---

## ✅ Acceptance Criteria

- [x] **AC1 - Split into sub-orders**
  **Given** I am a System Operator and I have an order that no single robot can fulfil,
  **When** I split it,
  **Then** it is divided into sub-orders where items are grouped by compatibility (for example, refrigerated apart from non-refrigerated) and each sub-order respects the weight and volume limits of a robot.

- [x] **AC2 - Different robots**
  **Given** I am a System Operator and an order was split into sub-orders,
  **When** I assign them,
  **Then** each sub-order is linked to a different available robot.

- [x] **AC3 - Summary**
  **Given** I am a System Operator and the sub-orders of an order were assigned to robots,
  **When** I ask for the result,
  **Then** a summary shows the original order, the sub-orders and the robot assigned to each one.

- [x] **AC4 - Not enough robots**
  **Given** I am a System Operator and an order has more sub-orders than available robots,
  **When** I try to assign them,
  **Then** no sub-order is assigned.

> **Note (#108):** the AC text and the Description are copied from issue #8 and do not change. Their example "refrigerated apart from non-refrigerated" is refined by the forum rules R2 and R4: items with and without cooling are compatible on a robot with cooling, so a mixed order that one robot with cooling can carry is not split, and in a split they may share a sub-order. What stays incompatible is an item that needs cooling on a robot without cooling (R1). D9 of USEI04 refines its AC2 in the same way.

---

## 🧭 Assumed Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | Two phases. `OrderSplitter.split` only reads the robots and returns a `SplitResult`; `MultiRobotAssigner.assign` splits, chooses the robots and returns a `MultiRobotPlan` (the summary). | The split can be tested on its own, without side effects; the assignment reuses it. |
| **D2** | Compatibility rule: only cooling (R1, R4). A `SubOrder` may mix items with and without cooling. It counts its items that need cooling and is refrigerated as soon as one does (`isRefrigerated()`, derived, not stored); then only a robot with cooling can carry it (`OrderLoad.ofSubOrder` + `canCarryAlone`, USEI04 D4). | **Forum** (client 19/10, ESINF teacher 22/10), see Clarifications. It replaces the first decision, where a sub-order never mixed (#108). Derived, so there is one source of truth and the same rule as `OrderLoad.needsCooling`. The statement gives no other incompatibility. |
| **D3** | Available robot = READY and battery ≥ the minimum (`minBatteryPct`, default `SingleRobotAssigner.DEFAULT_MIN_BATTERY_PCT = 20`, USEI04 D1). The rule is `SingleRobotAssigner.isAvailable`. | One definition for USEI04 and USEI05. |
| **D4** | Sub-order limits = the largest available robot of the class: robots with cooling for refrigerated items, every robot for the others. Largest = highest max weight, then highest max volume, then lowest id. | Every sub-order then fits at least one robot of its class. |
| **D5** | Shortcut per group: if one available robot can carry every item of a group (the items that need cooling, or the items without cooling left after D16), those items stay in one sub-order (`canCarryAlone`). | A group that fits one robot gets one sub-order, even when the robot that fits is not the "largest" one (D4). The whole order is checked before, in D15. |
| **D6** | Otherwise, per group: sort the items by dominant size = max(weight / maxWeight, volume / maxVolume) of the largest robot, descending (tie: higher weight, then item name), then first fit: each item goes into the first sub-order where it still fits, or a new one. | First Fit Decreasing, a standard heuristic for bin packing; the dominant size handles weight and volume together; the ties make it deterministic. |
| **D7** | Not splittable → nothing is assigned and nothing changes. Three messages: no robot available (READY with battery ≥ minimum) for the order's items; a refrigerated item but no available robot with cooling; an item bigger than the largest available robot of its class (names the item and the robot). | The System Operator knows what to fix. |
| **D8** | A splittable order has at least one sub-order. Ids are `<orderId>-1`, `-2`, …, sub-orders with cooling items first. | Glossary: "Every order has at least one sub-order". |
| **D9** | Choosing order: refrigerated sub-orders (at least one cooling item) first, then larger dominant size, then higher weight, then id. Each takes, among the unused available robots that can carry it (`canCarryAlone`), the best one by the USEI04 rule: with cooling items, the highest battery, then the lowest id (`BEST_ROBOT_FIRST`); without cooling items, robots without cooling first, then the same (`WITHOUT_COOLING_FIRST`, R3). | Robots with cooling are kept for the refrigerated sub-orders, and large sub-orders get the large robots before small sub-orders take them. The preference is the one of USEI04 (D5, D9), so an order that fits one robot gets the same robot in both (#108). |
| **D10** | All or nothing: only when every sub-order has a robot do the robots change to BUSY (`Robot.setStatus`). Otherwise nothing changes and the plan says how many robots are missing (sub-orders that got no robot). | AC4. |
| **D11** | The robot of each sub-order is kept in `MultiRobotPlan` (a map by sub-order id), not in `SubOrder`. | A not assigned plan never leaves sub-orders half linked; same idea as `AssignmentResult` (USEI04). The domain model association SubOrder–Robot is held by the plan for now. |
| **D12** | Station occupancy stays derived (USEI04 D3): a robot that becomes BUSY frees its spot. | No counter to keep in sync. |
| **D13** | No heap-based structure; sorting with `List.sort` and a `Comparator` is used. | Sprint 1 rule. |
| **D14** | USEI04 code changed as little as possible: new `OrderLoad.ofSubOrder` (not an `of` overload, which would make `OrderLoad.of(null)` ambiguous; since #108 it uses the sub-order's count of items that need cooling); in `SingleRobotAssigner`, `BEST_ROBOT_FIRST` and `validateMinBattery` became package-private and `isAvailable` was added. #108 changed no USEI04 code: it reuses `isFeasible` and the package-private `WITHOUT_COOLING_FIRST` of #107. The USEI04 tests did not change, except the `SubOrder` constructor in one line of `OrderLoadTest` (#108). | Reuse instead of duplicating rules. |
| **D15** | Whole-order shortcut (R2): `split` first asks USEI04 (`SingleRobotAssigner.isFeasible`). If one available robot can carry the whole order, the order gives one sub-order with every item, mixed or not. | **Forum** R2 (#108). What USEI04 accepts for one robot, USEI05 does not split. It is the same method, so both always agree (checked on 200 random orders and on the real data: 134 orders). |
| **D16** | Sharing (R4): when the order is split, the items without cooling, largest first, go into the first sub-order with cooling items where they still fit (limits of the largest available robot with cooling, D4). The items left are split into sub-orders without cooling (D5, D6). No sub-order with cooling items is opened just for items without cooling. | **Forum** R4 (#108): separate them only when needed. Those sub-orders go to a robot with cooling anyway, so sharing never needs one more robot with cooling, and it can save robots without cooling. |

---

## 🔒 Non-Functional Requirements & Security

- **Rule Enforcement:** no `PriorityQueue` or other heap-based structure (Sprint 1).
- **Data Integrity (NFR01):** a null system data, a null order, an order without items, a null or empty sub-order, a null item, an empty sub-order id or a minimum battery outside 0..100 throws `IllegalArgumentException` with a clear message.
- **Performance:** O(Io log Io + Io·K + K·R) per order, supported by an empirical study.
- **Maintainability:** the single-robot check, the compatibility and capacity checks and the robot preference are reused from USEI04 (`isFeasible`, `canCarryAlone`, `OrderLoad`, `BEST_ROBOT_FIRST`, `WITHOUT_COOLING_FIRST`); the split and the assignment are separate classes.

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USEI01** (done): robots, stations and orders loaded into `SystemData`.
- **USEI04** (done, with the cooling rule of #107): `OrderLoad`, `SingleRobotAssigner.isFeasible`, `canCarryAlone`, `BEST_ROBOT_FIRST`, `WITHOUT_COOLING_FIRST`, `DEFAULT_MIN_BATTERY_PCT`, `Robot.setStatus`, derived station occupancy.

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

Summary examples (real data, each order on the initial robots). `O00001` is mixed and fits one robot with cooling, so it is not split (R2); before #108 it had two sub-orders. `O00004` does not fit one robot: its items without cooling partly share the sub-order with the cooling items (R4), and the rest go to robots without cooling (R3).

```
Order O00001 (customer C0050, 3 item(s), 6.90 kg, 21.30 l): 1 sub-order(s), assigned.
  O00001-1     | mixed            |   3 item(s) |     6.90 kg |    21.30 l | robot R0028 (battery 93%, station S006)

Order O00004 (customer C0063, 8 item(s), 98.70 kg, 579.60 l): 3 sub-order(s), assigned.
  O00004-1     | mixed            |   6 item(s) |    36.70 kg |   189.60 l | robot R0028 (battery 93%, station S006)
  O00004-2     | non-refrigerated |   1 item(s) |    36.00 kg |   280.00 l | robot R0003 (battery 78%, station S001)
  O00004-3     | non-refrigerated |   1 item(s) |    26.00 kg |   110.00 l | robot R0018 (battery 100%, station S001)
```

---

## ⚠️ Edge Cases

- **Order that fits one robot:** exactly one sub-order, `<orderId>-1`, assigned to the same robot as USEI04. This includes a mixed order that one robot with cooling can carry (R2, D15).
- **Totals equal to the limits:** fit (`<=`).
- **Order with only refrigerated items:** only robots with cooling are used.
- **Split order with items of both kinds:** items without cooling first fill the room left in the sub-orders with cooling items (R4, D16); only the rest get sub-orders without cooling. A sub-order with at least one item that needs cooling goes only to a robot with cooling (R1).
- **Sub-order without cooling items:** a robot without cooling is chosen, even with a lower battery, when one can carry it; a robot with cooling only when none can (R3).
- **Robot that fits is not the "largest":** the shortcuts (D15, D5) keep the items in one sub-order.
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
| **TC-01** (AC1) | `OrderSplitterTest`, `SubOrderTest`, `OrderLoadTest`, cooling tests (R1, R2, R4) | A mixed order that fits one robot with cooling is not split; in a split, items without cooling share the sub-order with cooling items when it has room, else get their own; a sub-order is refrigerated as soon as one item needs cooling; sub-orders with cooling items come first. |
| **TC-02** (AC1) | `OrderSplitterTest`, first fit, dominant size and tie tests | Sub-orders within the limits of the largest robot they can use; largest items first; ties by weight, then name. |
| **TC-03** (AC1) | `OrderSplitterTest`, one-robot tests and random orders | Exactly one sub-order when one robot can carry the order, also when it is not the largest robot; on 200 random orders, one sub-order exactly when USEI04 can assign the order. |
| **TC-04** (AC1) | `OrderSplitterTest`, not splittable tests | Three different messages; the item is named; nothing changes. |
| **TC-05** (AC1) | `OrderSplitterTest`, `split changes no robot and no station`, random orders | Read-only; every item in exactly one sub-order; every sub-order fits a robot; ids `<orderId>-1..K`. |
| **TC-06** (AC2) | `MultiRobotAssignerTest`, tests `AC2 - ...` | Different robots; refrigerated and larger sub-orders choose first; highest battery, then lowest id; a sub-order with a cooling item only on a robot with cooling (R1); a sub-order without cooling items on a robot without cooling when one can take it (R3); the same robot as USEI04 for an order that fits one robot (R2); a second order gets other robots. |
| **TC-07** (AC2) | `MultiRobotAssignerTest`, status and station tests | Chosen robots READY → BUSY, the others unchanged; each station gets one free spot per robot that leaves it. |
| **TC-08** (AC3) | `MultiRobotAssignerTest`, tests `AC3 - ...` | The summary shows the original order, each sub-order with its cooling (`refrigerated`, `mixed` or `non-refrigerated`) and its robot; not assigned and not splittable summaries show why. |
| **TC-09** (AC4) | `MultiRobotAssignerTest`, tests `AC4 - ...` | Not enough robots (or robots with cooling, also for a mixed sub-order): nothing assigned, nothing changes, missing robots counted. |
| **TC-10** | `OrderSplitterTest` and `MultiRobotAssignerTest`, real data | 9 not splittable, 191 assigned (each on the initial robots), 134 with one sub-order = the 134 feasible in USEI04. |
| **TC-11** | Invalid-argument tests | `IllegalArgumentException` for every invalid input of NFR01. |
| **TC-12** | `SingleRobotAssignerTest` | The 30 USEI04 tests pass unchanged. |

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USEI05 Split Orders into Sub-Orders](./qa-readme.md)

---

## 🧩 Related Modules & Classes

- **Domain:** `SubOrder.java` (new; may mix cooling since #108), `Robot.java`, `Order.java`, `OrderItem.java`, `SystemData.java`
- **Planning:** `OrderSplitter.java`, `SplitResult.java`, `MultiRobotAssigner.java`, `MultiRobotPlan.java` (new); `OrderLoad.java` (`ofSubOrder`), `SingleRobotAssigner.java` (`isAvailable`, visibility only; `isFeasible` and `WITHOUT_COOLING_FIRST` reused since #108)
- **Tests:** `SubOrderTest` (6), `OrderLoadTest` (8: 6 of USEI04 and 2 of USEI05), `OrderSplitterTest` (19), `MultiRobotAssignerTest` (24), `RealDataFixture` (helper)
- **Benchmark:** `MultiRobotAssignerBenchmark` (in `shared-library/src/test/java`, not run by the normal build)
- **Console:** Administration app (`app-two`), menu option 5 - Split an order across robots (`OrderAssignmentUI.splitAcrossRobots`, tested in `OrderAssignmentUITest`)

---

## 🔄 Sequence Diagram

![Sequence diagram](sequence-diagram.svg)

(Source: `sequence-diagram.puml`)

Every arrow is a call in the current code (`MultiRobotAssigner.assign`), in the order it happens. Simple getters and assignments are left out; the notes say what each step reads or keeps. The USEI04 check (`isFeasible`) is drawn in the USEI04 sequence diagram.

---

## 📊 Report: Operations, Data Structures, Complexity and Empirical Study

### 1. Operations and Data Structures Justification

**Operations**
* `OrderSplitter.split(order, minBatteryPct)`: validates the arguments and asks USEI04 if one robot can carry the whole order (D15); if so, returns one sub-order with every item. Otherwise it separates the items that need cooling from the others, finds the largest available robot (with cooling, and of all), splits the items that need cooling (shortcut D5, else sort + first fit, D6), puts the items without cooling in the room left in those sub-orders (D16), and splits the rest in the same way. Returns the sub-orders or the reason why the order cannot be split (D7). It only reads.
* `MultiRobotAssigner.assign(order, minBatteryPct)`: calls `split`; sorts the sub-orders in choosing order (D9); for each one finds the best unused available robot that can carry it, with the USEI04 preference for its load (R1, R3); if none is missing, sets the chosen robots to BUSY (D10). Returns a `MultiRobotPlan`.
* `MultiRobotPlan.toString()`: the summary (AC3), with the cooling of each sub-order; `getRobot(subOrder)` gives the robot of a sub-order.
* `SubOrder.addItem` / `SubOrder.fits`: add an item and update the totals and the count of items that need cooling; check if an item still fits under given limits.
* `OrderLoad.ofSubOrder` + `SingleRobotAssigner.canCarryAlone`: the USEI04 capacity and cooling check, reused for each sub-order.

**Data structures**
* **Items of one class (`ArrayList<OrderItem>`):** built in one pass and sorted once with `List.sort` (TimSort, O(n log n), stable). Only sequential access is needed. A `TreeSet` would drop items that compare as equal (two identical items) and gives nothing more than one sort.
* **Sub-orders being filled (`ArrayList<SubOrder>`):** first fit must look at them in creation order and stop at the first that fits, so a list scanned from the start is the natural choice. Each `SubOrder` keeps its totals and its count of items that need cooling, so `fits` and `isRefrigerated` are O(1). The sharing step (D16) scans the same list of sub-orders with cooling items in the same way; no new structure is needed.
* **Robots (`HashMap<String, Robot>` from USEI01):** every choice must look at status, battery, capacity, cooling and "already used", so each search is one pass over `values()`, O(R), keeping the best robot seen with a `Comparator` (as in USEI04). Sorting the robots once per order would cost O(R log R) and still need filtering; a sorted index would have to be updated on every status or battery change; a `PriorityQueue` is forbidden in Sprint 1.
* **Robots already used in this plan (`HashSet<String>`):** `contains` and `add` in O(1).
* **Robot of each sub-order (`HashMap<String, Robot>`, copied with `Map.copyOf`):** `getRobot` in O(1). The summary goes through the sub-orders in id order.
* **Sub-orders in choosing order (`ArrayList<SubOrder>` copy, sorted):** K is small, O(K log K).

### 2. Theoretical Complexity Analysis

R = robots, S = stations, O = orders, I = order-item lines (all orders), Io = items in one order, K = sub-orders of one order (K ≤ Io).

| Operation | Time | Extra space | Notes |
| :--- | :---: | :---: | :--- |
| `SubOrder.addItem` / `fits` / `isRefrigerated` | O(1) | O(1) | Totals and count of items that need cooling kept up to date |
| `OrderLoad.ofSubOrder` | O(1) | O(1) | Uses the sub-order totals |
| Whole-order shortcut (D15) | O(Io + R) | O(Io) | `SingleRobotAssigner.isFeasible` (USEI04), then one sub-order with every item |
| `largestAvailableRobot` | O(R) | O(1) | One pass, no sorting |
| Shortcut (D5), per group | O(Io + R) | O(Io) | One sub-order with all the items, one pass with `canCarryAlone`. For an order with items of one kind only, it repeats the D15 check (same answer): O(Io + R) more, same complexity |
| Sort of one group | O(Io log Io) | O(Io) | `List.sort` |
| First fit of one group | O(Io · K) | O(K) | Each item looks at up to K sub-orders |
| Sharing (D16) | O(Io log Io + Io · K) | O(Io) | Sort of the items without cooling + each looks at up to K sub-orders with cooling items |
| `OrderSplitter.split` | **O(R + Io log Io + Io · K)** | O(Io + K) | Best case (the whole order fits one robot, D15): O(Io + R) |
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
* Series A: R varies, Io = 20 (3 to 13 kg per item), K about 2.5 (3.00 before #108: sharing, D16, puts some items without cooling in the sub-orders with cooling items). O = min(1,000, 5,000,000 / R), so the largest cases do not take minutes.
* Series B: Io varies, R = 1,000; each order weighs about 240 kg in total (item weight 0.5 to 1.5 × 240 / Io), so K stays between 3.5 and 4.1 (about 4 before #108). O = min(1,000, 1,500,000 / Io), so the data fits in memory.
* Series C: K varies through the item size (about K loads of 72 kg, 90% of the largest robot), Io = 1,000, R = 1,000, O = 100.

**Method.**
* 10 warm-up runs (so the JIT compiles the code), then 9 measured runs. The median run time is reported. Time per order = median run time / orders per run.
* `split` is read-only, so the whole loop over the orders is timed. `assign` is timed call by call: after each call, the robots it made BUSY are set back to READY **outside** the timed section, so every order is assigned on the same initial robots (not one after another).
* Data generation, the import of the real data and printing are outside the timed sections. Every result is added to a counter printed at the end, so the JIT cannot skip the calls.
* For the real data, each run goes through every order 100 times, because one pass is too short to time.
* The benchmark was run **twice** on the same code. The counts (K, assigned, splittable) are the same in both runs, because the data comes from the same seed; the times are not, so both runs are shown.

**Environment.** JDK 21.0.7 (Eclipse Temurin, OpenJDK 64-Bit Server VM), Windows 11 (10.0), 13th Gen Intel Core i7-1355U, 12 logical CPUs, 15.6 GB RAM, max heap 4006 MiB. Both runs on 2026-10-25, after the cooling rule rework (#108), on a laptop in normal use (browser and other programs open). The first study (2026-10-20) used the rule before #108; its tables are replaced by the ones below, and the counts before and after are compared in "Real data before and after #108".

**How to re-run** (from `JavaApp`; the normal build skips it):

```bash
mvn -pl shared-library -am -Dtest=MultiRobotAssignerBenchmark -Dsurefire.failIfNoSpecifiedTests=false -Dbenchmark=true test
```

**Series A - R varies (Io = 20)** (times in us per order)

| R | Io | O | Average K | Assigned | split, run 1 | split, run 2 | assign, run 1 | assign, run 2 |
|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| 100 | 20 | 1000 | 2.52 | 1000/1000 | 6.061 | 12.991 | 12.662 | 24.711 |
| 500 | 20 | 1000 | 2.53 | 1000/1000 | 14.675 | 22.906 | 39.091 | 58.973 |
| 1000 | 20 | 1000 | 2.54 | 1000/1000 | 29.434 | 43.481 | 114.695 | 166.741 |
| 5000 | 20 | 1000 | 2.53 | 1000/1000 | 362.190 | 452.905 | 951.678 | 1187.405 |
| 10000 | 20 | 500 | 2.54 | 500/500 | 887.508 | 1165.670 | 2346.514 | 2966.133 |
| 50000 | 20 | 100 | 2.44 | 100/100 | 10314.138 | 8246.867 | 28231.572 | 21307.775 |

**Series B - Io varies (R = 1000, about 240 kg per order)** (times in us per order)

| R | Io | O | Average K | Assigned | split, run 1 | split, run 2 | assign, run 1 | assign, run 2 |
|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| 1000 | 5 | 1000 | 4.07 | 1000/1000 | 51.729 | 68.210 | 237.484 | 262.713 |
| 1000 | 10 | 1000 | 3.64 | 1000/1000 | 48.310 | 64.220 | 219.511 | 228.844 |
| 1000 | 50 | 1000 | 3.56 | 1000/1000 | 65.257 | 91.068 | 225.717 | 270.467 |
| 1000 | 100 | 1000 | 3.54 | 1000/1000 | 90.384 | 117.789 | 258.884 | 299.232 |
| 1000 | 500 | 1000 | 3.52 | 1000/1000 | 268.691 | 537.464 | 424.506 | 888.160 |
| 1000 | 1000 | 1000 | 3.53 | 1000/1000 | 497.801 | 556.236 | 676.248 | 683.901 |
| 1000 | 5000 | 300 | 3.52 | 300/300 | 2809.332 | 2610.437 | 2979.898 | 2755.010 |
| 1000 | 20000 | 75 | 3.47 | 75/75 | 13232.423 | 12150.279 | 13872.569 | 12197.181 |

**Series C - K varies (Io = 1000, R = 1000, no cooling items)** (times in us per order)

| R | Io | O | Average K | Assigned | split, run 1 | split, run 2 | assign, run 1 | assign, run 2 |
|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| 1000 | 1000 | 100 | 1.00 | 100/100 | 28.743 | 33.161 | 67.198 | 70.164 |
| 1000 | 1000 | 100 | 5.00 | 100/100 | 684.836 | 644.988 | 881.160 | 793.995 |
| 1000 | 1000 | 100 | 9.59 | 100/100 | 654.417 | 650.639 | 939.868 | 938.874 |
| 1000 | 1000 | 100 | 45.81 | 100/100 | 778.741 | 712.822 | 1628.269 | 1601.301 |
| 1000 | 1000 | 100 | 91.32 | 100/100 | 810.331 | 888.769 | 2495.549 | 2449.350 |
| 1000 | 1000 | 100 | 232.22 | 0/100 | 1110.058 | 1058.343 | 4459.858 | 4269.663 |
| 1000 | 1000 | 100 | 459.48 | 0/100 | 1553.280 | 1295.866 | 7545.284 | 6762.748 |

**Real data - `JavaApp/data`** (each run goes through every order 100 times; times in us per order)

| R | O | I (item lines) | Splittable | Assigned | Max K | Calls per run | split, run 1 | split, run 2 | assign, run 1 | assign, run 2 |
|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| 30 | 200 | 739 | 191/200 | 191/200 | 5 | 20000 | 1.451 | 1.290 | 3.779 | 3.306 |

Sub-orders per splittable order (K: orders), both runs: `{1=134, 2=13, 3=28, 4=15, 5=1}` (before #108: `{1=59, 2=76, 3=26, 4=23, 5=7}`). So 9 orders are not splittable (an item bigger than the largest robot it can use), 191 are assigned (each on the initial robots), and 134 have one sub-order (the same 134 as USEI04, checked in `OrderSplitterTest`).

**Interpretation.**
* **Noise between runs:** run 2 took 1.25 to 2.14 times the time of run 1 in Series A up to R = 10,000, and 0.75 to 0.80 at R = 50,000. In Series B the ratio is 0.88 to 1.40, except Io = 500 (2.00 for `split`, 2.09 for `assign`); in Series C it is 0.83 to 1.15, and 0.87 to 0.89 on the real data. The data and the counts are the same, so the difference comes from the machine (in normal use), not from the code. The cause was not measured, so absolute times should not be compared between rows of different runs.
* **Series A (R):** from 500 to 1,000 robots `split` grows ×2.01 in run 1 (0.0293 → 0.0294 us per robot) and ×1.90 in run 2, as the O(R) passes predict. `assign` grows ×2.93 / ×2.83 there, a bit more than ×2. From 1,000 to 50,000 robots the cost per robot grows (run 1) ×7.0 for `split` (0.029 → 0.206 us) and ×4.9 for `assign` (0.115 → 0.565 us). The code does the same O(1) work for each robot, so the model predicts a constant cost per robot. As in USEI04 and in the first study, the extra cost is **likely** due to memory effects (with many robots the objects no longer fit in the CPU caches). This was not measured. So the measurements agree with the K · R term (and with O(R) in `split`) only up to about 1,000 robots.
* **Series B (Io), K about 3.5:** up to Io = 100, `split` is dominated by the passes over the 1,000 robots (48 to 118 us). From Io = 1,000 on it grows with Io: ×5.64 / ×4.69 (runs 1 / 2) from 1,000 to 5,000 items, and ×4.71 / ×4.65 from 5,000 to 20,000. Io log Io predicts ×6.16 and ×4.65, and a linear cost predicts ×5 and ×4. The measurements are between the two or close to Io log Io, and the time per item grows slowly (run 1: 0.498 → 0.562 → 0.662 us). This agrees with O(Io log Io + Io · K) with a small K, but the data cannot clearly separate Io log Io from Io. The robot part (`assign` − `split`, a difference of two medians) stays between 156 and 186 us up to Io = 5,000 in run 1, as expected with K and R fixed; it grows at Io = 20,000 (640 us). Run 2 is less regular (128 to 195 us, but 351 us at Io = 500 and 47 us at Io = 20,000), so the jump at Io = 20,000 is not reproduced and is treated as noise.
* **Series C (K):** from K = 1 to K = 5 `split` grows ×24 / ×19. Here K is not the cause: with K = 1 the whole order fits one robot, so the shortcut (D15) skips the sort and the first fit. From K = 5 to K = 459 (×92), `split` grows only ×2.3 / ×2.0, about 1.4 to 1.9 ns per extra item-sub-order check. Io · K is an upper bound, because first fit stops at the first sub-order that fits. The robot part grows with K, but less than linearly: ×31 / ×37 for ×92 sub-orders, from 30 to 39 us per sub-order (one pass over 1,000 robots) at K = 5 down to 12 to 13 us at K = 459. K · R is an upper bound here; a **likely** reason for the lower cost per pass is that the 1,000 robots stay in the CPU caches across the many passes of one order, but this was not measured. With K ≈ 232 and 459 no order is assigned. The sub-orders weigh about 78 kg on average (for K ≈ 232: about 1,000 items × 18 kg / 232.22 ≈ 77.5 kg), so most of them only fit the 80 kg robots, and there are not enough of those. The orders with K ≈ 91, whose sub-orders weigh about the same (78.8 kg), were all assigned. See Known Limitations, "Sub-orders sized for the largest robot". Series C has no cooling items, so #108 changes only its K = 1 case.
* **Real data:** with 30 robots one order takes about 1.3 to 1.5 us to split and 3.3 to 3.8 us to split and assign (2 to 3 us and 5 to 7 us before #108). It is faster because 134 orders now take the whole-order shortcut and the 191 assigned orders need 309 robot passes instead of 416. The counts confirm the expected results: 9 not splittable, 191 assigned, 134 with one sub-order.
* **Conclusion:** the measured growth agrees with the analysis in its shape: linear in R for a fixed K (up to about 1,000 robots), close to Io log Io in Io, and at most linear in K for the robot part. It does **not** agree in two places: the cost per robot grows above about 1,000 robots (also in USEI04 and in the first study), and the times change between runs by a factor of up to about 2. None of these points to a different algorithm complexity, but they were not measured. The rework #108 does not change the complexity: it adds the O(Io + R) whole-order check and a sharing step with the same cost as a first fit. The provided data has 30 robots and at most 9 items per order, far below those sizes.

### 4. Real data before and after #108

Each of the 200 orders of `JavaApp/data` assigned on the initial robots, as in `MultiRobotAssignerTest.ac2RealData`, with the code before #108 (commit `99b3a69`) and after. The data has 30 robots; 16 are available (READY with battery ≥ 20%), and only 4 of those have cooling.

| Measure | Before #108 | After #108 |
| :--- | ---: | ---: |
| Orders assigned | 191 | 191 |
| Orders not splittable | 9 | 9 |
| Orders split but not assigned (robots missing) | 0 | 0 |
| Orders with one sub-order | 59 | 134 (the 134 that USEI04 can assign) |
| Sub-orders per splittable order (K: orders) | `{1=59, 2=76, 3=26, 4=23, 5=7}` | `{1=134, 2=13, 3=28, 4=15, 5=1}` |
| Robots used by the 191 assigned orders (sum of K) | 416 | 309 |
| Of them, robots with cooling | 143 | 142 |
| Mixed sub-orders | 0 | 124 |
| Assigned orders that USEI04 cannot assign with a mixed sub-order | 0 of 57 | 49 of 57 |
| Sub-orders without cooling items on a robot with cooling | 1 | 0 |

* **R2 (D15):** 75 more orders stay with one robot (59 → 134). They are the mixed orders that one robot with cooling can carry; before #108 each was split into exactly two sub-orders, so this saves 75 robots.
* **R4 (D16):** the other 32 robots saved (416 − 309 − 75) come from sharing: 49 of the 57 orders that still need several robots now carry some items without cooling on their robot with cooling.
* **Risk of D16:** sharing could need a larger robot with cooling and leave a sub-order without one. It did not happen on this data: the number of assigned orders stays at 191, and one robot with cooling fewer is used (143 → 142).
* **R3:** before #108 one sub-order without cooling items took a robot with cooling; now none does.

---

## 🚧 Known Limitations

- **First fit is a heuristic:** First Fit Decreasing does not always give the minimum number of sub-orders (bin packing is NP-hard), so an order may use one robot more than strictly needed.
- **Greedy robot choice:** each sub-order takes the robot with the highest battery among those that can carry it, with no backtracking. In some cases another matching of sub-orders and robots would work while this one reports missing robots.
- **Sub-orders sized for the largest robot:** with D4 the sub-orders are filled up to the largest robot they can use, so they may need large robots even when several small robots are free (the order is then "not enough robots").
- **Sharing can need a larger robot with cooling (D16):** a sub-order with cooling items is also filled with items without cooling, up to the limits of the largest robot with cooling. It may then need that robot, where its cooling items alone would fit a smaller one. With few large robots with cooling, this could turn an order that was assignable into "not enough robots". On the provided data it costs nothing: 191 orders assigned before and after #108, and 142 robots with cooling used instead of 143 (see "Real data before and after #108").
- **Robots with cooling carry items without cooling:** allowed by the forum (R2, R4), but only inside an order or sub-order that needs a robot with cooling anyway. Each order is decided alone, with no look-ahead, so a later refrigerated order may find no free robot with cooling (as in USEI04).
- **"Largest robot" in one order of keys:** with robots whose weight and volume do not grow together (for example 80 kg / 100 l and 40 kg / 320 l), D4 uses the limits of only one robot, so an item that another robot could carry may be reported as too big, unless the shortcut (D5) applies. In the provided data the sizes grow together.
- **Split depends on the current availability:** the limits come from the robots available now, so the same order can be split in a different way later.
- **Same order assigned twice:** the ESINF `Order` has no status yet, so `assign` can be called twice for the same order (same limitation as USEI04).
- **No epsilon:** weights and volumes are sums of `double` values compared with `<=` without a tolerance.
- **Ids compared alphabetically:** the tie-breaks are correct with fixed-width ids (`R0001`, `O00001`); sub-order `O1-10` sorts before `O1-2`, which only matters for sub-orders of exactly the same size.

---

## 🏁 Definition of Done (DoD) for this US

### Functionality and QA
- [x] AC1 to AC4 verified by someone other than the author, and the result registered in [qa-readme.md](./qa-readme.md).
- [x] Each AC covered by at least one automated test with the AC id in its `@DisplayName`.
- [x] Tests prove that `split` changes nothing and that a not splittable or not assigned order changes no robot and no station.
- [x] Real data checked: 9 not splittable, 191 assigned, 134 with one sub-order (the same as USEI04; 59 before #108).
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
- [x] Merged into `main` (trunk-based), with the commits linked to issue #8.
- [x] Nightly build green after the merge.

### Documentation and board
- [x] `doc/USEI05/readme.md` complete; `doc/USEI05/qa-readme.md` ready for QA.
- [x] Domain model and glossary not affected (`SubOrder` already exists with `subOrderId` and `refrigerated`; `SplitResult` and `MultiRobotPlan` are technical classes).
- [x] Assigned Work table in `doc/readme.md` updated (DEV).
- [x] Assigned Work table in `doc/readme.md` updated (QA).
- [x] Priority and story points copied from the board.
- [x] Generative AI use declared (§3.6) in [`doc/ai-usage-log.md`](../ai-usage-log.md).
- [x] Hours registered, sub-issues #71 to #77 closed, Status set to Done and issue closed.

### Rework #108 (cooling rule clarified in the forum)
- [x] R1 and R4 in `SubOrder` (may mix; refrigerated as soon as one item needs cooling) and `OrderLoad.ofSubOrder`; R2 in `OrderSplitter` (whole-order shortcut with `SingleRobotAssigner.isFeasible`); R4 sharing in `OrderSplitter`; R3 in `MultiRobotAssigner` (D2 rewritten, D5, D8, D9 and D14 updated, D15 and D16 added).
- [x] Tests written first (TDD) and seen failing, with the AC id in their `@DisplayName`; `OrderSplitterTest.ac1RealData` and `MultiRobotAssignerTest.ac2OrderThatFitsOneRobotGetsTheUsei04Robot` enabled again.
- [x] All or nothing unchanged (AC4 tested with a mixed sub-order).
- [x] Real data compared before and after: 191 assigned and 9 not splittable in both; 134 orders with one sub-order (the 134 of USEI04).
- [x] Clarifications, decisions, edge cases, known limitations and real-data numbers updated; benchmark re-run and empirical study updated.
- [x] Glossary entry "Sub-Order" updated. Domain model not affected (`refrigerated` still means "needs cooling").
- [x] USEI04 docs that described USEI05 before #108 updated (Downstream Dependencies, Known Limitations, DoD).
- [x] Sequence diagram (`.puml` + `.svg`) in the readme.
- [x] `mvn -B clean verify` green (JDK 21; `shared-library`: 173 tests, 0 failures, 0 skipped), with no heap-based structure.

No separate QA round for the rework (team decision): it is a correction of a US already approved by QA, and it is covered by the automated tests above.
