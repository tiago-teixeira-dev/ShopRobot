# 🧪 QA & Test Documentation: [USEI05] Split Orders into Sub-Orders

- **User Story Reference:** [USEI05: Split Orders into Sub-Orders](./readme.md)
- **Author (DEV):** João Teixeira
- **QA Lead / Owner:** (name of the colleague)
- **Target Environment:** Local, In-memory data structures (JCF)
- **Commit under test:** (hash)
- **Build / Release Version:** N/A
- **QA Status:** ⏳ Pending

---

## 🎯 QA Strategy & Scope

### In-Scope
- Split of an order into sub-orders: refrigerated items apart from non-refrigerated ones, each sub-order within the weight and volume limits of a robot (AC1).
- Orders that cannot be split (no robot available, refrigerated item without a robot with cooling, item bigger than the largest robot): nothing changes and the message says why (AC1).
- Each sub-order linked to a different available robot; the robots change from READY to BUSY and their stations get free spots (AC2).
- Summary with the original order, the sub-orders and the robot of each one (AC3).
- No sub-order assigned when there are not enough robots, and the message says how many are missing (AC4).
- Assumed decisions D1 to D14 described in [readme.md](./readme.md).
- Report: operations, data structures, complexity and empirical study.

### Out-of-Scope
- Routes and stops of each sub-order (later sprints).
- A console menu option for the System Operator (not implemented in this US).
- Saving sub-orders and assignments to the relational database (future sprint).

---

## 🛠️ Test Environment & Setup

- **Run from:** `JavaApp` folder (JDK 21)
- **Commands:**
    * Build and tests: `mvn -B clean verify`
    * Benchmark (optional): `mvn -pl shared-library -am -Dtest=MultiRobotAssignerBenchmark -Dsurefire.failIfNoSpecifiedTests=false -Dbenchmark=true test`
- **Test data:** the automated tests build their own robots, stations and orders in memory; `OrderSplitterTest` and `MultiRobotAssignerTest` also load `data/robots.csv`, `data/stations.csv` and `data/orders.csv`. The benchmark uses synthetic data (seed 42) and the same real data.

---

## 📋 Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1) | Grouping by cooling | Automated | — | 1. Run `OrderSplitterTest` and `SubOrderTest` | Refrigerated items never share a sub-order with non-refrigerated items; refrigerated sub-orders come first. | ⏳ Pending | | |
| **TC-02** (AC1) | Weight and volume limits, first fit | Automated | — | 1. Run `OrderSplitterTest` (tests named `AC1 - ...`) | Each sub-order fits the largest available robot of its class; items go largest first (dominant size) into the first sub-order where they fit; ties by weight, then name. | ⏳ Pending | | |
| **TC-03** (AC1) | Order that fits one robot | Automated | — | 1. Run `OrderSplitterTest` | Exactly one sub-order, `<orderId>-1`, also when the robot that fits is not the largest one. | ⏳ Pending | | |
| **TC-04** (AC1) | Not splittable | Automated | — | 1. Run `OrderSplitterTest` | No robot available, refrigerated item without a robot with cooling, item bigger than the largest robot: three different messages, the item is named, nothing changes. | ⏳ Pending | | |
| **TC-05** (AC1) | `split` is read-only and keeps every item | Automated | — | 1. Run `OrderSplitterTest` | Statuses and free spots unchanged; on 200 random orders every item is in exactly one sub-order and every sub-order fits a robot. | ⏳ Pending | | |
| **TC-06** (AC2) | Different robots | Automated | — | 1. Run `MultiRobotAssignerTest` (tests named `AC2 - ...`) | Each sub-order gets a different available robot that can carry it; refrigerated and larger sub-orders choose first; highest battery, then lowest id. | ⏳ Pending | | |
| **TC-07** (AC2) | Status and stations | Automated | — | 1. Run `MultiRobotAssignerTest` | The assigned robots change from READY to BUSY, the others keep their status; each station gets one free spot per robot that leaves it. | ⏳ Pending | | |
| **TC-08** (AC3) | Summary | Automated | — | 1. Run `MultiRobotAssignerTest` (tests named `AC3 - ...`) | `toString()` shows the original order, each sub-order and the robot of each one; not assigned and not splittable plans show why. | ⏳ Pending | | |
| **TC-09** (AC4) | Not enough robots | Automated | — | 1. Run `MultiRobotAssignerTest` (tests named `AC4 - ...`) | No sub-order is assigned, no robot and no station changes, and the message says how many robots are missing. | ⏳ Pending | | |
| **TC-10** | Real data | Automated | — | 1. Run `OrderSplitterTest` and `MultiRobotAssignerTest` | 9 orders not splittable, 191 assigned (each on the initial robots), 59 with one sub-order (the same 59 as USEI04). | ⏳ Pending | | |
| **TC-11** | Invalid arguments | Automated | — | 1. Run `SubOrderTest`, `OrderLoadTest`, `OrderSplitterTest`, `MultiRobotAssignerTest` | Null or empty order or sub-order, mixed item, minimum battery outside 0..100 → `IllegalArgumentException`. | ⏳ Pending | | |
| **TC-12** | USEI04 not broken | Automated | — | 1. Run `SingleRobotAssignerTest` | The 22 USEI04 tests pass unchanged. | ⏳ Pending | | |
| **TC-13** | Data structures and no heap | Code Review | — | 1. Review `SubOrder`, `OrderSplitter`, `MultiRobotAssigner`, `MultiRobotPlan` | `ArrayList` + `List.sort`, `HashSet`, `HashMap`; no `PriorityQueue` or other heap; occupancy derived, not stored. | ⏳ Pending | | |
| **TC-14** | Empirical study | Manual | — | 1. Review the report in `readme.md` 2. Optionally re-run the benchmark | The tables come from the benchmark (two runs, same counts); the real-data counts are 9 / 191 / 59 with K distribution `{1=59, 2=76, 3=26, 4=23, 5=7}`; the interpretation matches the complexity analysis and states where it does not (growth above about 1,000 robots, largest orders, noise between runs). Times depend on the machine. | ⏳ Pending | | |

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
- **Related Code:** `SubOrder`, `OrderLoad`, `SplitResult`, `OrderSplitter`, `MultiRobotPlan`, `MultiRobotAssigner`
- **Automated Tests:** `SubOrderTest` (6), `OrderLoadTest` (7, 2 new), `OrderSplitterTest` (17), `MultiRobotAssignerTest` (19), `SingleRobotAssignerTest` (22, unchanged)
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
- [ ] Each AC (AC1 to AC4) covered by at least one test with the AC id in the name
- [ ] Business rules validated with meaningful exceptions
- [ ] No failing tests in `main`

### Final QA Recommendation

> (approved / not approved, and why)

- [ ] **QA Sign-off Approved**
- **Signed By:**
- **Date:**
