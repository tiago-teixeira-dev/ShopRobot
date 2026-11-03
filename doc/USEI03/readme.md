# [USEI03] Order Queue Management and Time-Window Filtering

- **Priority:** P1
- **Story Points:** M
- **Module / Component:** `ESINF` (`shared-library`, package `com.example.planning`)
- **Status:** Done

---

## 👤 User Story Description

**As a** logistics operator,  
**I want to** manage and filter the queue of pending purchase orders by delivery time windows and customer ID, while keeping orders prioritized by their deadline,  
**So that** the most urgent orders are always handled first and I can quickly find the orders I need.

---

## 🚦 Definition of Ready (DoR) for this US

- [ ] **Clear User Story:** written as *As a / I want to / So that*.
- [ ] **Acceptance Criteria:** AC1 to AC3 written in Given / When / Then, each one testable.
- [ ] **Upstream dependency done:** USEI01 loads the orders into `SystemData`.
- [ ] **Gaps in the statement decided:** tie-break, window limits, reference time, meaning of "processed", overdue orders and the pending life cycle are recorded as team decisions D1 to D12 (see below).
- [ ] **Inputs and outputs mapped:** orders, time window, customer id and order ids in; ordered lists, `Optional<Order>` and removal results out.
- [ ] **Estimated:** size on the board.
- [ ] **Small and actionable:** fits in Sprint 1. Processing the orders (USEI04, USEI05), a console menu option and database persistence are out of scope.

---

## 💬 Customer Specifications & Clarifications

- The pending orders must always be kept sorted by the earliest delivery deadline, automatically, as orders are added or removed.
- The operator must be able to list the orders due in a time window (for example, the orders due within the next hour) and the orders of one customer.
- Processed orders must be queried and removed from the queue without breaking it.
- `PriorityQueue` and any other heap-based structure are forbidden in Sprint 1; standard collections combined with `Comparator` must be used.
- The statement does not say how to order two orders with the same deadline, nor whether the window limits are included, so the team decided (D2, D3).

---

## ✅ Acceptance Criteria

- [ ] **AC1 - Ordered queue:** Given pending orders added in any order, When the operator consults the queue, Then the orders come out sorted by the earliest delivery deadline, orders with the same deadline are ordered by the lowest id (D2), and the order stays correct after every insertion and removal.
- [ ] **AC2 - Filters:** Given the pending queue, When the operator asks for the orders due in a time window (e.g. within the next hour) or the orders of a customer id, Then the system returns only the matching orders, sorted by deadline, as a read-only list, and the queue does not change. Overdue orders (deadline before now) stay in the queue, can be listed apart, and are marked OVERDUE when the queue is listed.
- [ ] **AC3 - Query and safe removal:** Given the pending queue, When the operator looks up an order by id or removes processed orders (one, several, or by a criterion, also while going through a filtered list), Then the removed orders disappear from the queue and from every filter, the other orders keep their order, removing an order that is not pending changes nothing, and no `ConcurrentModificationException` is thrown. An order stays pending from its import until it is successfully assigned to its robot(s) (USEI04 / USEI05); then it leaves the queue, and a failed assignment keeps it pending.

---

## 🧭 Assumed Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | The queue is a `TreeSet<Order>` (red-black tree) ordered by `OrderDeadlineComparator`. | It keeps the orders sorted on every change and gives ordered sub-ranges for the time windows. A `TreeSet` is a balanced search tree, not a heap, so it respects the Sprint 1 rule. |
| **D2** | Tie-break: same deadline → lowest order id first. | Deterministic order. The real data has 27 deadlines shared by 2 or 3 orders. It works because ids have a fixed width (`O00001`). The comparator returns 0 only for the same id, so the `TreeSet` never drops an order. |
| **D3** | Time windows include both limits: `[from, to]`. | "Due by 18:30" should include 18:30. Deadlines in the data are on 15-minute marks, so an excluded limit would silently drop orders. |
| **D4** | The reference instant ("now") is a parameter (`dueWithin(now, window)`), not the system clock. `dueWithin` returns `[now, now + window]` and leaves out late orders; `dueBefore(limit)` returns every order up to the limit, late ones included. | Deterministic tests: the data is from October 2026. Late orders are not "due within the next hour", but the operator can still list them. |
| **D5** | "Processed" = handled elsewhere (USEI04 / USEI05). USEI03 only removes it from the queue. Removing an order that is not pending returns `false` (no exception). | Safe removal: calling it twice, or with an old id, cannot break the queue. |
| **D6** | `PendingOrderQueue` is a new class; `SystemData` and `Order` (USEI01) are not changed. The queue is built with `PendingOrderQueue.from(systemData)`. Removed orders stay in `SystemData.getOrders()`. | Do not change other user stories. `SystemData` keeps every imported order; the queue holds only the pending ones. |
| **D7** | Every query returns a **new unmodifiable list** (a snapshot), never a view of the internal sets. | The caller can remove orders while going through a result (no `ConcurrentModificationException`) and cannot change the queue by mistake. |
| **D8** | An order must have an id, a customer id and a deadline; a duplicate id is rejected. `addAll` checks every order first and adds nothing if one is invalid. | NFR01 (business rules validated on registration). |
| **D9** | Two indexes beside the tree: `HashMap<String, Order>` by id and `HashMap<String, TreeSet<Order>>` by customer. All changes go through `add` and one private `unlink` method. | O(1) lookup and duplicate check; customer filter in O(1 + Oc) instead of O(O). One place keeps the three structures in sync. |
| **D10** | `peekNext`, `pollNext` and `find` return `Optional<Order>`. | An empty queue or an unknown id is a normal case, not an error. |
| **D11** | An order is **overdue** when its deadline is before `now` (`isOverdue`); an order due exactly at `now` is not late yet. Overdue orders stay in the main queue (they have the oldest deadlines, so they are naturally first); `overdue(now)` lists them apart without removing them, and `listing(now)` marks them `OVERDUE`. | No separate queue to keep in sync. `dueBefore(now)` is not used for this because it includes the limit. |
| **D12** | **Pending life cycle:** an order is pending from its import (`from(systemData)`) until it is successfully assigned. The flow is `peekNext()` → USEI04 `SingleRobotAssigner.assign` or USEI05 `MultiRobotAssigner.assign` → `confirmAssigned(result)`. `confirmAssigned` removes the order only if `AssignmentResult.isFeasible()` / `MultiRobotPlan.isAssigned()` is true; otherwise the order stays pending. | Makes the link with USEI04 / USEI05 explicit without changing their code. |

---

## 🔒 Non-Functional Requirements & Security

- **Rule Enforcement:** no `PriorityQueue` or other heap-based structure (Sprint 1).
- **Data Integrity (NFR01):** a null order, a missing id, customer id or deadline, a duplicate id, a null or blank id/customer in a query, a window whose start is after its end, or a negative window throws `IllegalArgumentException` with a clear message.
- **Collection integrity:** the three internal structures always hold the same orders; queries return copies; bulk removal uses `Iterator.remove()`.
- **Performance:** O(log O) per insertion and removal, O(log O + k) per time-window query, supported by an empirical study.
- **Future database integration:** the queue only depends on `Order`; later it can be filled from a DAO instead of `SystemData`.

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USEI01** (done): orders loaded into `SystemData`.

### Downstream Dependencies (Impacted by this story)
- **USEI04 / USEI05** (related): they take the next order with `peekNext()`, and their result is passed to `confirmAssigned(...)`, which removes the order only if the assignment succeeded (D12). This flow is covered by tests that use the real USEI04 and USEI05 assigners. No code of those user stories was changed.

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| `orders` | `Order` / `Collection<Order>` | Yes | `SystemData.getOrders()` (USEI01) | id, customer id and deadline not null; unique id |
| `from`, `to` | `LocalDateTime` | Yes (window) | Operator | `from` ≤ `to`; both included |
| `now`, `window` | `LocalDateTime`, `Duration` | Yes (`dueWithin`, `overdue`, `listing`) | Operator | window ≥ 0, e.g. `Duration.ofHours(1)` |
| `result` / `plan` | `AssignmentResult` / `MultiRobotPlan` | Yes (`confirmAssigned`) | USEI04 / USEI05 | not null |
| `customerId` | `String` | Yes (customer filter) | Operator | not blank, e.g. `C0130` |
| `orderId` / `orderIds` | `String` / `Collection<String>` | Yes (query, removal) | Operator / USEI04-05 | not blank |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| ordered queue | `List<Order>` (unmodifiable) | Caller | `toList()`, earliest deadline first |
| next order | `Optional<Order>` | Caller | `peekNext()` (keeps it), `pollNext()` (removes it) |
| filtered lists | `List<Order>` (unmodifiable) | Caller | `dueBetween`, `dueWithin`, `dueBefore`, `overdue`, `byCustomer`, `byCustomerDueBetween`, `filter` |
| listing | `List<String>` (unmodifiable) | Operator | `listing(now)`: `O00047 \| C0014 \| 2026-10-05 11:45 \| OVERDUE` |
| order by id | `Optional<Order>` / `boolean` | Caller | `find`, `contains` |
| removal result | `boolean` / `int` | Caller | `removeProcessed(id)`, `removeProcessed(ids)`, `removeIf(criterion)`, `confirmAssigned(result)` |

---

## ⚠️ Edge Cases

- **Same deadline:** the lowest id comes first.
- **Deadline equal to a window limit:** included.
- **Window of length zero:** returns the orders due exactly at that instant.
- **`dueBefore(LocalDateTime.MAX)`:** returns every order.
- **Empty queue:** `peekNext` / `pollNext` return an empty `Optional`; filters return empty lists.
- **Unknown customer:** empty list (not an error).
- **Remove an unknown or already removed order:** `false`, nothing changes.
- **Removing while going through a filtered list:** allowed, because the list is a copy.
- **Last order of a customer removed:** the customer entry leaves the index.
- **Removed order added again:** it goes back to its place.
- **Order due exactly now:** not overdue; one minute later it is (D11).
- **Failed assignment:** `confirmAssigned` returns `false` and the order stays pending, still first if it has the earliest deadline (D12).
- **Assignment confirmed twice:** the second call returns `false`.
- **Invalid input:** see NFR01 above → `IllegalArgumentException`.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC1) | `PendingOrderQueueTest`, tests `AC1 - ...` (sorting, tie-break, comparator) | Sorted by deadline whatever the insertion order; same deadline → lowest id; comparator is 0 only for the same id. |
| **TC-02** (AC1) | `PendingOrderQueueTest`, `peekNext` / `pollNext` / late insertion | `peekNext` keeps the order; `pollNext` removes the orders in deadline order; a new earliest order becomes the next one. |
| **TC-03** (AC1) | `PendingOrderQueueTest`, invalid and duplicate orders | Duplicate, null order, missing id, customer or deadline → `IllegalArgumentException`; `addAll` is all-or-nothing. |
| **TC-04** (AC1) | `PendingOrderQueueTest`, real data | 200 orders sorted; first `O00047` (2026-10-05 11:45), last `O00036`; the three orders at 2026-10-12 10:15 follow the id order. |
| **TC-05** (AC2) | `PendingOrderQueueTest`, tests `AC2 - ...` (windows) | `dueBetween` includes both limits; `dueWithin(now, 1 h)` leaves out late orders; `dueBefore` includes them. |
| **TC-06** (AC2) | `PendingOrderQueueTest`, customer filters | Only that customer's orders, sorted; unknown customer → empty; customer + window combined. |
| **TC-07** (AC2) | `PendingOrderQueueTest`, read-only results and invalid arguments | Results throw `UnsupportedOperationException` when changed; the queue does not change; invalid arguments → `IllegalArgumentException`. |
| **TC-08** (AC2) | `PendingOrderQueueTest`, real data | 12 orders due on 2026-10-10; 4 due within 1 h from 2026-10-12 10:15; 5 orders of `C0130` in deadline order. |
| **TC-09** (AC3) | `PendingOrderQueueTest`, tests `AC3 - ...` (query and removal) | `find` / `contains`; a removed order disappears from the queue and every filter; unknown or repeated removal → `false`. |
| **TC-10** (AC3) | `PendingOrderQueueTest`, safe removal | Removing while going through a filtered list: no `ConcurrentModificationException`; bulk and `removeIf` keep the customer index consistent; re-adding works. |
| **TC-11** (AC3) | `PendingOrderQueueTest`, random operations (seed 42) | After 2,000 random additions, removals and polls, the queue, a customer filter and a window filter equal a sorted-list model. |
| **TC-14** (AC2) | `PendingOrderQueueTest`, overdue orders | `overdue(now)` returns the late orders and they stay first in the queue; an order due exactly now is not overdue; `listing(now)` marks the late orders `OVERDUE`; real data equals a direct count. |
| **TC-15** (AC3) | `PendingOrderQueueTest`, pending until assigned (USEI04 / USEI05) | A successful single-robot or multi-robot assignment + `confirmAssigned` removes the order; a failed one keeps it pending at the front; confirming twice returns `false`. |

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USEI03 Order Queue Management and Time-Window Filtering](./qa-readme.md)

---

## 🧩 Related Modules & Classes

- **Domain (not changed):** `Order.java`, `SystemData.java`
- **Planning (new):** `OrderDeadlineComparator.java`, `PendingOrderQueue.java`
- **Tests:** `PendingOrderQueueTest` (34), using `SingleRobotAssigner` (USEI04) and `MultiRobotAssigner` (USEI05) unchanged
- **Benchmark:** `PendingOrderQueueBenchmark` (in `shared-library/src/test/java`, not run by the normal build)
- **Console:** Administration app (`app-two`), menu option 3 - Pending orders queue (`PendingOrdersUI`, tested in `PendingOrdersUITest`)

---

## 📊 Report: Operations, Data Structures, Complexity and Empirical Study

### 1. Operations and Data Structures Justification

**Operations**
* `add(order)` / `addAll(orders)` / `from(systemData)`: validate and insert pending orders; each one goes to its place by deadline.
* `peekNext()` / `pollNext()`: the order with the earliest deadline, kept or removed.
* `toList()`: every pending order, earliest first.
* `find(orderId)` / `contains(orderId)`: query a pending order by id.
* `dueBetween(from, to)`, `dueWithin(now, window)`, `dueBefore(limit)`: time-window filters.
* `byCustomer(customerId)`, `byCustomerDueBetween(customerId, from, to)`: customer filters.
* `isOverdue(order, now)`, `overdue(now)`, `listing(now)`: identify and list the overdue orders, which stay in the queue (D11).
* `filter(criterion)`: any other criterion (linear scan, kept for flexibility).
* `removeProcessed(orderId)`, `removeProcessed(orderIds)`, `removeIf(criterion)`: safe removal of processed orders.
* `confirmAssigned(result)` / `confirmAssigned(plan)`: ends the pending state after a successful USEI04 / USEI05 assignment (D12).

**Data structures**
* **Queue: `TreeSet<Order>` with `OrderDeadlineComparator` (D1, D2).** A red-black tree keeps the orders sorted after every insertion and removal in O(log O), with no extra sorting step. Because it is a *navigable* set, `tailSet` / `headSet` return the orders of a deadline range in O(log O) to find the range plus O(k) to read it. The comparator includes the id, so it is consistent with equals and two orders with the same deadline are both kept.
* **Index by id: `HashMap<String, Order>` (D9).** Without it, finding or removing an order by id would need a scan of the tree, O(O), because the tree is sorted by deadline, not by id. With it: O(1) lookup, O(1) duplicate check, and removal in O(log O) (find in the map, then remove from the tree by its key).
* **Index by customer: `HashMap<String, TreeSet<Order>>` (D9).** The customer filter becomes O(1 + Oc) and stays sorted by deadline. A combined customer + window filter uses the customer's tree in O(log Oc + k).
* **Results: new `ArrayList` wrapped in `Collections.unmodifiableList` (D7).** Copying costs O(k), but the caller can remove orders while it goes through the list, and cannot change the queue.
* **Bulk removal: `Iterator.remove()`.** Removing from a `TreeSet` inside a for-each throws `ConcurrentModificationException`; the iterator's own `remove` does not.

**Alternatives considered**

| Option | Insert | Remove by id | Window query | Why not chosen |
| :--- | :---: | :---: | :---: | :--- |
| `PriorityQueue` (heap) | O(log O) | O(O) | O(O) | **Forbidden** in Sprint 1; also no ordered iteration or ranges. |
| `ArrayList` + `Collections.sort` after each change | O(O log O) | O(O) | O(O) | Re-sorting on every change is wasteful. |
| Sorted `ArrayList` + `Collections.binarySearch` | O(O) (shift) | O(O) | O(log O + k) | Good queries, but every insertion and removal shifts elements. Simpler, but slower for large O. |
| `LinkedList` kept sorted | O(O) | O(O) | O(O) | No random access, so no binary search. |
| `TreeMap<LocalDateTime, List<Order>>` | O(log O + t) | O(log O + t) | O(log O + k) | Works, but needs a list per deadline and a second level of tie-break (t = orders with the same deadline). |
| **`TreeSet` + 2 `HashMap` indexes (chosen)** | **O(log O)** | **O(log O)** | **O(log O + k)** | Best balance; costs more memory (3 entries per order) and the indexes must be kept in sync (done in one place). |

### 2. Theoretical Complexity Analysis

O = pending orders, Oc = pending orders of one customer, k = orders returned by a query, n = orders or ids passed to a bulk method, m = orders removed by `removeIf`. Comparing two orders is O(1). (R, S, I and Io do not take part: this US does not use robots, stations or items.)

| Operation | Time | Extra space | Notes |
| :--- | :---: | :---: | :--- |
| `OrderDeadlineComparator.compare` | O(1) | O(1) | Deadline, then id |
| `add(order)` | **O(log O)** | O(1) | Tree O(log O) + id map O(1) + customer tree O(log Oc) |
| `addAll(orders)` | O(n log (O + n)) | O(n) | Validation pass O(n), then n `add` |
| `from(systemData)` | O(O log O) | O(O) | `addAll` of every imported order |
| `peekNext()` | O(log O) | O(1) | `TreeSet.first()` walks the leftmost path |
| `pollNext()` | O(log O) | O(1) | `first()` + `unlink` |
| `toList()` | O(O) | O(O) | Copy |
| `size()` / `isEmpty()` | O(1) | O(1) | |
| `find(id)` / `contains(id)` | **O(1)** | O(1) | `HashMap` (average) |
| `dueBetween(from, to)` / `dueWithin(now, w)` / `dueBefore(limit)` | **O(log O + k)** | O(k) | `tailSet` / `headSet` + copy |
| `byCustomer(customerId)` | **O(1 + Oc)** | O(Oc) | `HashMap` + copy of the customer tree |
| `byCustomerDueBetween(c, from, to)` | O(log Oc + k) | O(k) | Range on the customer tree |
| `isOverdue(order, now)` | O(1) | O(1) | One comparison |
| `overdue(now)` | **O(log O + k)** | O(k) | `headSet` before `now` + copy (a `filter` would be O(O)) |
| `listing(now)` | O(O) | O(O) | One line per order |
| `filter(criterion)` | O(O) | O(k) | Linear scan |
| `removeProcessed(id)` | **O(log O)** | O(1) | Map O(1) + tree O(log O) + customer tree O(log Oc) |
| `removeProcessed(ids)` | O(n log O) | O(1) | n removals |
| `confirmAssigned(result / plan)` | O(log O) | O(1) | One check + `removeProcessed` |
| `removeIf(criterion)` | O(O + m log O) | O(1) | One pass with `Iterator.remove()` |
| Memory of the queue | — | O(O) | Each order is referenced by 3 structures |

### 3. Empirical Study

**Goal.** Check how the main operations grow with O, and compare the time-window query of the tree with a linear scan over the same queue (`filter`).

**Datasets.** The statement's medium and large datasets are not in the repository, so **synthetic orders with a fixed seed (42)** were used, plus the real data in `JavaApp/data` (200 orders, 120 customers).
* Sizes: O = 1,000 (small), 10,000 (medium), 100,000 and 1,000,000 (large).
* Customers: O / 2 (about 2 orders per customer, close to the real 200 / 120).
* Deadlines: random 15-minute slots over 14 days (like the real data, 5 to 18 October), so many orders share a deadline and the tie-break is used. A 1-hour window holds on average k ≈ 4 · O / 1,344 orders, so k grows with O.
* Insertion order: shuffled.

**Method.**
* 5 warm-up runs (so the JIT compiles the code), then 9 measured runs; the median of each operation is reported. `System.gc()` is called before each run, outside the timed sections.
* Per run: build a new queue with all the orders (time per `add`); 100,000 `peekNext`; 1,000 `dueWithin(start, 1 h)` with random starts; the same window with `filter` (linear scan) 20 times; 10,000 `byCustomer` with random customers; then `removeProcessed` of every order in random order (time per removal).
* Every result is added to a counter that is printed at the end, so the JIT cannot skip the calls.
* For the real data, each run repeats every operation 100 times, because one pass is too short to time.

**Environment.** JDK 21.0.12 (OpenJDK 64-Bit Server VM), Linux container, 2 logical CPUs, max heap 4096 MiB. Run on 2026-10-21. The machine is shared, so the same case varied between runs (for example `dueWithin` at O = 100,000 gave from 39 to 64 us in different runs); the growth between rows is what matters, not the exact values.

**How to re-run** (from `JavaApp`; the normal build skips it):

```bash
mvn -pl shared-library -am -Dtest=PendingOrderQueueBenchmark -Dsurefire.failIfNoSpecifiedTests=false -Dbenchmark=true test
```

**Series - O varies**

| O | Build: per add (us) | peekNext (ns) | dueWithin 1 h: k | dueWithin 1 h (us) | Linear scan, same window (us) | byCustomer (ns) | removeProcessed (us) |
|---:|---:|---:|---:|---:|---:|---:|---:|
| 1000 | 1.642 | 38.9 | 3.7 | 2.591 | 47.167 | 395.9 | 0.733 |
| 10000 | 1.302 | 41.1 | 37.2 | 4.849 | 639.245 | 408.7 | 0.859 |
| 100000 | 2.595 | 24.4 | 371.4 | 63.563 | 19649.879 | 1000.2 | 2.131 |
| 1000000 | 4.187 | 15.2 | 3715.9 | 326.461 | 143459.422 | 1196.0 | 3.323 |

**Real data - `JavaApp/data`** (each run repeats every operation 100 times)

| O | Build: per add (us) | peekNext (ns) | dueWithin 1 h: k | dueWithin 1 h (us) | Linear scan, same window (us) | byCustomer (ns) | removeProcessed (us) |
|---:|---:|---:|---:|---:|---:|---:|---:|
| 200 | 0.159 | 7.6 | 0.8 | 0.654 | 1.606 | 84.9 | 0.113 |

**Interpretation.**
* **Insertion and removal (O(log O)):** from O = 1,000 to 1,000,000 (×1,000), the time per `add` grows ×2.55 (1.642 → 4.187 us) and the time per `removeProcessed` grows ×4.53 (0.733 → 3.323 us). log₂ O only doubles (≈10 → ≈20), so the growth is far below linear and in the order of a logarithm. The extra growth above ×2 is **likely** memory effects: with a million orders the tree nodes and map entries no longer fit in the CPU caches, so each step down the tree is slower. This was not measured. The O = 1,000 and 10,000 rows are the noisiest (JIT still adapting, first cases of the run).
* **Time window (O(log O + k)) vs linear scan (O(O)):** k grows ×10 per row (3.7 → 37.2 → 371.4 → 3,715.9) and the query time follows k: at O = 1,000,000 it costs 326.461 / 3,715.9 ≈ 0.088 us per returned order, which is mostly copying the result (D7). The linear scan of the same window grows with O (×13.6, ×30.7, ×7.3 per row; ≈ ×3,000 overall for ×1,000 orders), as O(O) predicts. The tree is 18× faster than the scan at O = 1,000, 132× at 10,000 and 439× at 1,000,000.
* **Customer filter (O(1 + Oc)):** Oc stays about 2, and the time stays between 0.4 and 1.2 us; the small growth is **likely** hash-table cache misses with large maps. A linear scan would cost the same as the "Linear scan" column.
* **peekNext (O(log O)):** the measured time does not grow (15 to 41 ns). The leftmost path is short (≈ 20 nodes for 10⁶) and it is the same path on every call, so it stays in the cache; the small sizes are slower only because they ran first, with the JIT still warming up.
* **Real data:** with 200 orders every operation takes less than 1 us (window query 0.654 us; the scan is 2.5× slower even at this size).
* **Bottlenecks and trade-offs:**
  * Building the queue, O(O log O), is the most expensive operation, and each order is stored in three structures (about 3× the memory of one list). In exchange, lookup is O(1) and removal by id is O(log O) instead of O(O).
  * For large windows the cost is copying the k results. Returning a live view (`subSet`) would be O(log O), but the caller could then get a `ConcurrentModificationException` while removing orders, which AC3 forbids. Safety was chosen over speed.
  * A sorted `ArrayList` would be simpler and use less memory, but every insertion and removal would cost O(O) (shifting elements).
* **Conclusion:** the measurements agree with the analysis: logarithmic growth for insertion and removal, query time driven by k for the windows, constant time for the customer filter, and linear growth only for the generic scan. The provided data (200 orders) is far below the sizes where any of these costs matter.

---

## 🚧 Known Limitations

- **Ids compared alphabetically:** the tie-break is correct only with fixed-width ids (`O00001`, `O00002`, …). With `O9` and `O10`, `O10` would come first.
- **Deadline must not change while the order is in the queue:** `Order` has no setter today. If one is added in the future, the order must be removed and added again, otherwise the tree would be out of order.
- **Removed orders stay in `SystemData`:** the queue holds the pending orders; `SystemData.getOrders()` still holds every imported order (D6).
- **`dueWithin` near `LocalDateTime.MAX`:** `now + window` beyond the maximum date throws `DateTimeException` (not a realistic case).
- **Assignment must be confirmed by the caller:** USEI04 / USEI05 were not changed, so the code that assigns an order has to call `confirmAssigned(result)` (back-office options 4 and 5 do both).
- **Not thread-safe:** one operator console at a time (no concurrency in Sprint 1).

---

## 🤖 Generative AI Use

- **Tool:** Claude, used as support for reviewing code, implementation and documentation.

---

## 🏁 Definition of Done (DoD)

- [x] Acceptance Criteria verified by someone other than the author (doc/USEI03/qa-readme.md)
- [x] Report written and included in `doc/USEI03/` (operations, data structures, complexity, empirical study)
- [x] No heap-based structure (such as `PriorityQueue`) used, as required in Sprint 1
- [x] Javadoc and unit tests (TDD) written and passing (`mvn clean verify`)
- [x] Unfinished code behind a feature flag, no failing tests in `main`
- [x] Merged into `main` through a reviewed PR linked to this issue
- [x] `doc/USEI03/readme.md` and `qa-readme.md` complete, with diagrams (.puml + SVG) if any
- [x] Assigned Work table in `doc/readme.md` updated (DEV and QA)
- [x] Generative AI use declared, if used (§3.6)
- [x] Hours registered, sub-issues closed, Status set to Done
