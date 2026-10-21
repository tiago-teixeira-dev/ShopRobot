# 🧪 QA & Test Documentation: [USEI03] Order Queue Management and Time-Window Filtering

- **User Story Reference:** [USEI03: Order Queue Management and Time-Window Filtering](./readme.md)
- **Author (DEV):** Carlos Pires
- **QA Lead / Owner:** (name of the colleague)
- **Target Environment:** Local, In-memory data structures (JCF)
- **QA Status:** ⏳ Pending

---

## 🎯 QA Strategy & Scope

### In-Scope
- Queue always sorted by the earliest deadline, tie broken by the lowest id, after any insertion and removal (AC1).
- Filters by time window (including "due within the next hour") and by customer id, sorted, read-only, without changing the queue (AC2).
- Query by id and safe removal of processed orders, one, several or by criterion, also while going through a filtered list (AC3).
- Assumed decisions D1 to D10 described in [readme.md](./readme.md).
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
| **TC-01** (AC1) | Sorted by deadline, tie-break by id | Automated | — | 1. Run `PendingOrderQueueTest` (tests named `AC1 - ...`) | Orders sorted by deadline whatever the insertion order; same deadline → lowest id; comparator is 0 only for the same id. | ⏳ Pending | | |
| **TC-02** (AC1) | `peekNext`, `pollNext`, late insertion | Automated | — | 1. Run `PendingOrderQueueTest` | `peekNext` keeps the order; `pollNext` removes in deadline order; empty queue → empty `Optional`; a new earliest order becomes the next one. | ⏳ Pending | | |
| **TC-03** (AC1) | Invalid and duplicate orders | Automated | — | 1. Run `PendingOrderQueueTest` | Duplicate id, null order, missing id, customer or deadline → `IllegalArgumentException`; `addAll` adds nothing if one order is invalid. | ⏳ Pending | | |
| **TC-04** (AC1) | Real data sorted | Automated | `data/orders.csv` present | 1. Run `PendingOrderQueueTest` | 200 orders; first `O00047` (2026-10-05 11:45), last `O00036`; `O00064`, `O00069`, `O00096` (same deadline) in id order. | ⏳ Pending | | |
| **TC-05** (AC2) | Time windows | Automated | — | 1. Run `PendingOrderQueueTest` (tests named `AC2 - ...`) | `dueBetween` includes both limits; `dueWithin(now, 1 h)` has no late orders; `dueBefore` includes them. | ⏳ Pending | | |
| **TC-06** (AC2) | Customer filters | Automated | — | 1. Run `PendingOrderQueueTest` | Only that customer's orders, sorted; unknown customer → empty list; customer + window combined. | ⏳ Pending | | |
| **TC-07** (AC2) | Read-only results, invalid arguments | Automated | — | 1. Run `PendingOrderQueueTest` | Changing a result throws `UnsupportedOperationException`; the queue does not change; invalid window / customer → `IllegalArgumentException`. | ⏳ Pending | | |
| **TC-08** (AC2) | Real data filters | Automated | `data/orders.csv` present | 1. Run `PendingOrderQueueTest` | 12 orders due on 2026-10-10; 4 within 1 h from 2026-10-12 10:15; `C0130` has 5 orders in deadline order. | ⏳ Pending | | |
| **TC-09** (AC3) | Query by id and removal | Automated | — | 1. Run `PendingOrderQueueTest` (tests named `AC3 - ...`) | `find` / `contains` work; a removed order disappears from the queue and every filter; unknown or repeated removal → `false`, nothing changes. | ⏳ Pending | | |
| **TC-10** (AC3) | Safe removal | Automated | — | 1. Run `PendingOrderQueueTest` | Removing while going through a filtered list: no `ConcurrentModificationException`; bulk removal and `removeIf` keep the customer index consistent; a removed order can be added again. | ⏳ Pending | | |
| **TC-11** (AC3) | Integrity after random operations | Automated | — | 1. Run `PendingOrderQueueTest` | After 2,000 random operations (seed 42) the queue and its filters equal a sorted-list model. | ⏳ Pending | | |
| **TC-12** | Data structures and no heap | Code Review | — | 1. Review `PendingOrderQueue`, `OrderDeadlineComparator` | `TreeSet` + `HashMap` indexes; no `PriorityQueue` or other heap; structures changed only in `add` / `unlink` / `removeIf`; queries return copies. | ⏳ Pending | | |
| **TC-13** | Empirical study | Manual | — | 1. Review the report in `readme.md` 2. Optionally re-run the benchmark | The tables come from the benchmark and the interpretation matches the analysis (O(log O) insert/remove, O(log O + k) windows). | ⏳ Pending | | |

### Execution Log

NOTE: add here evidences of the tests, such as logs or screenshots.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| | | | | | | |

**Known limitations:** see "Known Limitations" in [readme.md](./readme.md).

---

## 🤖 Unit Tests

- **Related App:** JavaApp (`shared-library`)
- **Related Code:** `OrderDeadlineComparator`, `PendingOrderQueue`
- **Automated Tests:** `PendingOrderQueueTest` (26)
- **Execution:** `mvn -B clean verify`
- **Author result:** BUILD SUCCESS
- **QA result:**

---

## 📊 Summary & QA Sign-Off

### Execution Results
- **Total Executed:**
- **Passed:**
- **Failed:**
- **Blocked:**

### Code Review

- [ ] Javadoc on classes and public methods
- [ ] No `PriorityQueue` or heap-based structures used
- [ ] Each AC (AC1 to AC3) covered by at least one test with the AC id in the name
- [ ] Business rules validated with meaningful exceptions
- [ ] No failing tests in `main`

### Final QA Recommendation

> (approved / not approved, and why)

- [ ] **QA Sign-off Approved**
- **Signed By:**
- **Date:**
