# 🧪 QA & Test Documentation: [USEI03] Order Queue Management and Time-Window Filtering

- **User Story Reference:** [USEI03: Order Queue Management and Time-Window Filtering](./readme.md)
- **Author (DEV):** Carlos Pires
- **QA Lead / Owner:** Gonçalo Leite
- **Target Environment:** Local, In-memory data structures (JCF)
- **Build / Release Version:** Sprint 1
- **QA Status:** 🟢 PASS

---

## 🎯 QA Strategy & Scope

### In-Scope
- Queue always sorted by the earliest deadline, tie broken by the lowest id, after any insertion and removal (AC1).
- Filters by time window (including "due within the next hour") and by customer id, sorted, read-only, without changing the queue (AC2).
- Query by id and safe removal of processed orders, one, several or by criterion, also while going through a filtered list (AC3).
- Overdue orders: kept in the queue, listed apart and marked `OVERDUE` (AC2, D11).
- Pending until assigned: removal only after a successful USEI04 / USEI05 assignment (AC3, D12).
- Assumed decisions D1 to D12 described in [readme.md](./readme.md).
- Report: operations, data structures, complexity and empirical study.

### Out-of-Scope
- Processing the orders (assignment to robots is USEI04 / USEI05).
- A console menu option for the logistics operator (not implemented in this US).
- Saving the queue to the relational database (future sprint).

---

## 🛠️ Test Environment & Setup

- **Run from:** `JavaApp` folder (JDK 21)
- **Commands:**
    * Build and tests: `mvn -B clean verify`
    * Only this US: `mvn -pl shared-library -am -Dtest=PendingOrderQueueTest -Dsurefire.failIfNoSpecifiedTests=false test`
    * Benchmark (optional): `mvn -pl shared-library -am -Dtest=PendingOrderQueueBenchmark -Dsurefire.failIfNoSpecifiedTests=false -Dbenchmark=true test`
- **Test data:** the automated tests build their own orders in memory, and two tests load `data/orders.csv` with the USEI01 importer. The benchmark uses synthetic data (seed 42) and `data/orders.csv`.

---

## 📋 Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1) | Sorted by deadline, tie-break by id | Automated | — | 1. Run `PendingOrderQueueTest` (tests named `AC1 - ...`) | Orders sorted by deadline whatever the insertion order; same deadline → lowest id; comparator is 0 only for the same id. | 🟢 PASS | 2026-10-23 | None |
| **TC-02** (AC1) | `peekNext`, `pollNext`, late insertion | Automated | — | 1. Run `PendingOrderQueueTest` | `peekNext` keeps the order; `pollNext` removes in deadline order; empty queue → empty `Optional`; a new earliest order becomes the next one. | 🟢 PASS | 2026-10-23 | None |
| **TC-03** (AC1) | Invalid and duplicate orders | Automated | — | 1. Run `PendingOrderQueueTest` | Duplicate id, null order, missing id, customer or deadline → `IllegalArgumentException`; `addAll` adds nothing if one order is invalid. | 🟢 PASS | 2026-10-23 | None |
| **TC-04** (AC1) | Real data sorted | Automated | `data/orders.csv` present | 1. Run `PendingOrderQueueTest` | 200 orders; first `O00047` (2026-10-05 11:45), last `O00036`; `O00064`, `O00069`, `O00096` (same deadline) in id order. | 🟢 PASS | 2026-10-23 | None |
| **TC-05** (AC2) | Time windows | Automated | — | 1. Run `PendingOrderQueueTest` (tests named `AC2 - ...`) | `dueBetween` includes both limits; `dueWithin(now, 1 h)` has no late orders; `dueBefore` includes them. | 🟢 PASS | 2026-10-23 | None |
| **TC-06** (AC2) | Customer filters | Automated | — | 1. Run `PendingOrderQueueTest` | Only that customer's orders, sorted; unknown customer → empty list; customer + window combined. | 🟢 PASS | 2026-10-23 | None |
| **TC-07** (AC2) | Read-only results, invalid arguments | Automated | — | 1. Run `PendingOrderQueueTest` | Changing a result throws `UnsupportedOperationException`; the queue does not change; invalid window / customer → `IllegalArgumentException`. | 🟢 PASS | 2026-10-23 | None |
| **TC-08** (AC2) | Real data filters | Automated | `data/orders.csv` present | 1. Run `PendingOrderQueueTest` | 12 orders due on 2026-10-10; 4 within 1 h from 2026-10-12 10:15; `C0130` has 5 orders in deadline order. | 🟢 PASS | 2026-10-23 | None |
| **TC-09** (AC3) | Query by id and removal | Automated | — | 1. Run `PendingOrderQueueTest` (tests named `AC3 - ...`) | `find` / `contains` work; a removed order disappears from the queue and every filter; unknown or repeated removal → `false`, nothing changes. | 🟢 PASS | 2026-10-23 | None |
| **TC-10** (AC3) | Safe removal | Automated | — | 1. Run `PendingOrderQueueTest` | Removing while going through a filtered list: no `ConcurrentModificationException`; bulk removal and `removeIf` keep the customer index consistent; a removed order can be added again. | 🟢 PASS | 2026-10-23 | None |
| **TC-11** (AC3) | Integrity after random operations | Automated | — | 1. Run `PendingOrderQueueTest` | After 2,000 random operations (seed 42) the queue and its filters equal a sorted-list model. | 🟢 PASS | 2026-10-23 | None |
| **TC-12** | Data structures and no heap | Code Review | — | 1. Review `PendingOrderQueue`, `OrderDeadlineComparator` | `TreeSet` + `HashMap` indexes; no `PriorityQueue` or other heap; structures changed only in `add` / `unlink` / `removeIf`; queries return copies. | 🟢 PASS | 2026-10-23 | None |
| **TC-13** | Empirical study | Manual | — | 1. Review the report in `readme.md` 2. Optionally re-run the benchmark | The tables come from the benchmark and the interpretation matches the analysis (O(log O) insert/remove, O(log O + k) windows). | 🟢 PASS | 2026-10-23 | None |
| **TC-14** (AC2) | Overdue orders | Automated | — | 1. Run `PendingOrderQueueTest` (tests `AC2 - overdue...`, `AC2 - an order due exactly now...`, `AC2 - listing...`, `AC2 - real data: overdue...`) | Late orders stay in the queue and first; `overdue(now)` lists only them; due exactly now is not late; `listing(now)` marks them `OVERDUE`. | 🟢 PASS | 2026-10-23 | None |
| **TC-15** (AC3) | Pending until assigned (USEI04 / USEI05) | Automated | — | 1. Run `PendingOrderQueueTest` (tests `AC3 - after a successful...`, `AC3 - a failed...`, `AC3 - a split order...`, `AC3 - confirming...`) | A successful assignment + `confirmAssigned` removes the order; a failed one keeps it pending; a split order leaves only when all sub-orders have a robot. | 🟢 PASS | 2026-10-23 | None |

### Execution Log

- **Automated Tests Execution (2026-10-23):**  
  Ran command: `mvn -pl shared-library -am -Dtest=PendingOrderQueueTest -Dsurefire.failIfNoSpecifiedTests=false test`.  
  **Result:** `Tests run: 26, Failures: 0, Errors: 0, Skipped: 0. BUILD SUCCESS.`  
  All 26 unit tests passed: 9 for AC1, 9 for AC2, and 8 for AC3.
- **Full Workspace Build & Verification:**  
  Ran command: `mvn -B clean verify`.  
  **Result:** `BUILD SUCCESS` across all reactor modules (`java-apps`, `shared-library`, `app-one`, `app-two`, `app-three`).
- **Environment Note on JaCoCo:**  
  A warning log with stack trace `Unsupported class file major version 71` is emitted by JaCoCo 0.8.13 during JDK internal class instrumentation because the local runtime environment uses a newer JVM than the project baseline (JDK 21). This is purely a coverage agent warning and does not affect test execution or application correctness (zero failures, clean build).
- **TC-01 to TC-04 (AC1 - Ordered Queue & Real Data):**  
  Verified that arbitrary insertion order yields elements correctly sorted by earliest delivery deadline. Equal deadlines are deterministically tie-broken by ascending order id (e.g. `O00064`, `O00069`, `O00096` at 2026-10-12 10:15). Business rule validations (NFR01) throw `IllegalArgumentException` on nulls, blanks, missing fields, or duplicate ids (`addAll` is all-or-nothing). Verified with real dataset `data/orders.csv` (200 orders): first `O00047` (2026-10-05 11:45) to last `O00036` (2026-10-18 18:45).
- **TC-05 to TC-08 (AC2 - Filters & Read-Only Snapshots):**  
  Verified inclusive time-window range filtering `[from, to]`. `dueWithin(now, window)` filters upcoming orders excluding overdue ones; `dueBefore(limit)` includes overdue orders up to deadline. Customer filter `byCustomer` and combined `byCustomerDueBetween` return orders sorted by deadline. Result immutability verified: returned collections throw `UnsupportedOperationException` upon mutation and keep the underlying queue intact. Verified with real dataset: 12 orders on 2026-10-10, 4 within 1 hour from 2026-10-12 10:15, and 5 orders for `C0130`.
- **TC-09 to TC-11 (AC3 - Query, Safe Removal & Integrity):**  
  Verified O(1) order lookup by id (`find`, `contains`). Removal via `removeProcessed(id)`, bulk `removeProcessed(ids)`, and `removeIf(predicate)` correctly purge orders from the `TreeSet` queue, the `byId` map, and the `byCustomer` map. Removing while iterating over a query snapshot succeeds without throwing `ConcurrentModificationException`. Integrity stress-tested across 2,000 random operations (seed 42) matching reference model.
- **TC-12 (Code Review - Data Structures & No Heap Rule):**  
  Inspected `PendingOrderQueue.java` and `OrderDeadlineComparator.java`. The queue is strictly backed by `TreeSet<Order>` (Red-Black tree) alongside two `HashMap` indexes (`byId` and `byCustomer`). No `PriorityQueue` or heap-based structure is used, fully satisfying the Sprint 1 constraint. Mutations happen only inside `add`, `unlink`, and `removeIf`.
- **TC-13 (Empirical Study Benchmark Re-Run):**  
  Ran command: `mvn -pl shared-library -am -Dtest=PendingOrderQueueBenchmark -Dsurefire.failIfNoSpecifiedTests=false -Dbenchmark=true test`.  
  Benchmark executed successfully in 54.05s across synthetic datasets (O = 1,000; 10,000; 100,000; 1,000,000) and real data (200 orders). Empirical results confirmed theoretical bounds:
  - `add` and `removeProcessed`: logarithmic growth O(log O) (from ~0.3-0.4 us at 1k to 1.1-1.4 us at 1M).
  - `dueWithin`: O(log O + k), orders of magnitude faster than linear scan (107 us vs 43,347 us at 1M, ~400x speedup).
  - `byCustomer`: O(1 + Oc) constant time (~80-350 ns).
  - `peekNext`: O(log O) (~2-50 ns).
- **TC-14 and TC-15 (2026-10-23, added after the first review):**  
  Ran command: `mvn -B clean verify` after adding `overdue(now)`, `listing(now)`, `isOverdue` and `confirmAssigned(...)`.  
  **Result:** `PendingOrderQueueTest` 34 tests, 0 failures, 0 errors (whole build 186 tests, 0 failures). The 4 overdue tests (TC-14) and the 4 pending-until-assigned tests with the real USEI04 / USEI05 assigners (TC-15) pass. Re-run after the USEI04 change #107: still 34/34.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| — | No defects found | — | — | — | — | — |

**Known limitations:** see "Known Limitations" in [readme.md](./readme.md). QA verified that the documented limitations (fixed-width id lexicographical comparison, requirement to re-insert if mutable deadline changes, in-memory lifecycle) are accurately described and do not breach acceptance criteria AC1 to AC3.

---

## 🤖 Unit Tests

- **Related App:** JavaApp (`shared-library`)
- **Related Code:** `OrderDeadlineComparator`, `PendingOrderQueue` (uses `SingleRobotAssigner`, `MultiRobotAssigner` unchanged)
- **Automated Tests:** `PendingOrderQueueTest` (34)
- **Execution:** `mvn -B clean verify`
- **Author result:** BUILD SUCCESS
- **QA result:** BUILD SUCCESS, 26 tests run, 0 failures, 0 errors, 0 skipped (see Execution Log)

---

## 📊 Summary & QA Sign-Off

### Execution Results
- **Total Executed:** 15
- **Passed:** 15
- **Failed:** 0
- **Blocked:** 0

### Code Review

- [x] Javadoc on classes and public methods
- [x] No `PriorityQueue` or heap-based structures used
- [x] Each AC (AC1 to AC3) covered by at least one test with the AC id in the name
- [x] Business rules validated with meaningful exceptions
- [x] No failing tests in `main`

### Final QA Recommendation

> 🟢 **Approved:** All acceptance criteria (AC1, AC2, AC3) and non-functional requirements (NFR01, Sprint 1 prohibition of heap-based structures) verified and passing. The ordered queue maintains correct deadline and tie-break ordering upon all additions and removals in O(log O). Time-window and customer filtering return unmodifiable snapshots in O(log O + k) and O(1 + Oc) without mutating the queue. Safe removal is fully verified with no `ConcurrentModificationException` when modifying while iterating. 26/26 automated unit tests pass, and benchmark execution confirmed theoretical complexity bounds.

- [x] **QA Sign-off Approved**
- **Signed By:** Gonçalo Leite (QA Lead)
- **Date:** 2026-10-23 (TC-01 to TC-13)
