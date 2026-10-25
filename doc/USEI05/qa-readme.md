# 🧪 QA & Test Documentation: [USEI05] Split Orders into Sub-Orders

- **User Story Reference:** [USEI05: Split Orders into Sub-Orders](./readme.md)
- **Author (DEV):** João Teixeira
- **QA Lead / Owner:** Gonçalo Leite
- **Target Environment:** Local, In-memory data structures (JCF)
- **Build / Release Version:** Sprint 1
- **QA Status:** 🟢 PASS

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
    * Only this US: `mvn -pl shared-library -am -Dtest=SubOrderTest,OrderLoadTest,OrderSplitterTest,MultiRobotAssignerTest,SingleRobotAssignerTest -Dsurefire.failIfNoSpecifiedTests=false test`
    * Benchmark (optional): `mvn -pl shared-library -am -Dtest=MultiRobotAssignerBenchmark -Dsurefire.failIfNoSpecifiedTests=false -Dbenchmark=true test`
- **Test data:** the automated tests build their own robots, stations and orders in memory; `OrderSplitterTest` and `MultiRobotAssignerTest` also load `data/robots.csv`, `data/stations.csv` and `data/orders.csv`. The benchmark uses synthetic data (seed 42) and the same real data.

---

## 📋 Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1) | Grouping by cooling | Automated | — | 1. Run `OrderSplitterTest` and `SubOrderTest` | Refrigerated items never share a sub-order with non-refrigerated items; refrigerated sub-orders come first. | 🟢 PASS | 2026-10-23 | None |
| **TC-02** (AC1) | Weight and volume limits, first fit | Automated | — | 1. Run `OrderSplitterTest` (tests named `AC1 - ...`) | Each sub-order fits the largest available robot of its class; items go largest first (dominant size) into the first sub-order where they fit; ties by weight, then name. | 🟢 PASS | 2026-10-23 | None |
| **TC-03** (AC1) | Order that fits one robot | Automated | — | 1. Run `OrderSplitterTest` | Exactly one sub-order, `<orderId>-1`, also when the robot that fits is not the largest one. | 🟢 PASS | 2026-10-23 | None |
| **TC-04** (AC1) | Not splittable | Automated | — | 1. Run `OrderSplitterTest` | No robot available, refrigerated item without a robot with cooling, item bigger than the largest robot: three different messages, the item is named, nothing changes. | 🟢 PASS | 2026-10-23 | None |
| **TC-05** (AC1) | `split` is read-only and keeps every item | Automated | — | 1. Run `OrderSplitterTest` | Statuses and free spots unchanged; on 200 random orders every item is in exactly one sub-order and every sub-order fits a robot. | 🟢 PASS | 2026-10-23 | None |
| **TC-06** (AC2) | Different robots | Automated | — | 1. Run `MultiRobotAssignerTest` (tests named `AC2 - ...`) | Each sub-order gets a different available robot that can carry it; refrigerated and larger sub-orders choose first; highest battery, then lowest id. | 🟢 PASS | 2026-10-23 | None |
| **TC-07** (AC2) | Status and stations | Automated | — | 1. Run `MultiRobotAssignerTest` | The assigned robots change from READY to BUSY, the others keep their status; each station gets one free spot per robot that leaves it. | 🟢 PASS | 2026-10-23 | None |
| **TC-08** (AC3) | Summary | Automated | — | 1. Run `MultiRobotAssignerTest` (tests named `AC3 - ...`) | `toString()` shows the original order, each sub-order and the robot of each one; not assigned and not splittable plans show why. | 🟢 PASS | 2026-10-23 | None |
| **TC-09** (AC4) | Not enough robots | Automated | — | 1. Run `MultiRobotAssignerTest` (tests named `AC4 - ...`) | No sub-order is assigned, no robot and no station changes, and the message says how many robots are missing. | 🟢 PASS | 2026-10-23 | None |
| **TC-10** | Real data | Automated | — | 1. Run `OrderSplitterTest` and `MultiRobotAssignerTest` | 9 orders not splittable, 191 assigned (each on the initial robots), 59 with one sub-order (the same 59 as USEI04). | 🟢 PASS | 2026-10-23 | None |
| **TC-11** | Invalid arguments | Automated | — | 1. Run `SubOrderTest`, `OrderLoadTest`, `OrderSplitterTest`, `MultiRobotAssignerTest` | Null or empty order or sub-order, mixed item, minimum battery outside 0..100 → `IllegalArgumentException`. | 🟢 PASS | 2026-10-23 | None |
| **TC-12** | USEI04 not broken | Automated | — | 1. Run `SingleRobotAssignerTest` | The 22 USEI04 tests pass unchanged. | 🟢 PASS | 2026-10-23 | None |
| **TC-13** | Data structures and no heap | Code Review | — | 1. Review `SubOrder`, `OrderSplitter`, `MultiRobotAssigner`, `MultiRobotPlan` | `ArrayList` + `List.sort`, `HashSet`, `HashMap`; no `PriorityQueue` or other heap; occupancy derived, not stored. | 🟢 PASS | 2026-10-23 | None |
| **TC-14** | Empirical study | Manual | — | 1. Review the report in `readme.md` 2. Optionally re-run the benchmark | The tables come from the benchmark (two runs, same counts); the real-data counts are 9 / 191 / 59 with K distribution `{1=59, 2=76, 3=26, 4=23, 5=7}`; the interpretation matches the complexity analysis and states where it does not. | 🟢 PASS | 2026-10-23 | None |
| **TC-15** | Sequence diagram matches the code (#108) | Code Review | — | 1. Compare `sequence-diagram.svg` (readme, "Sequence Diagram") with `MultiRobotAssigner.assign`, `OrderSplitter.split`, `SingleRobotAssigner.isFeasible`, `SplitResult` and `MultiRobotPlan` | Every arrow is a real call, in the same order; the `break`, `opt`, `loop` and `alt` fragments match the code (R2 shortcut, R4 sharing, robot preference by load R1/R3, all or nothing). | ⏳ To run | | |

### Execution Log

- **Automated Tests Execution (2026-10-23):**  
  Ran command: `mvn -pl shared-library -am -Dtest=SubOrderTest,OrderLoadTest,OrderSplitterTest,MultiRobotAssignerTest,SingleRobotAssignerTest -Dsurefire.failIfNoSpecifiedTests=false test`.  
  **Result:** `Tests run: 71, Failures: 0, Errors: 0, Skipped: 0. BUILD SUCCESS.`  
  Breakdown:
  - `SubOrderTest`: 6 tests passed
  - `OrderLoadTest`: 7 tests passed (including 2 new tests for sub-order loads)
  - `OrderSplitterTest`: 17 tests passed (AC1 scenarios, read-only guarantees, real data checks)
  - `MultiRobotAssignerTest`: 19 tests passed (AC2, AC3, AC4 scenarios, summary formatting)
  - `SingleRobotAssignerTest`: 22 tests passed (confirming zero regression on USEI04)
- **Full Workspace Build & Verification:**  
  Ran command: `mvn -B clean verify`.  
  **Result:** `BUILD SUCCESS` across all reactor modules (`java-apps`, `shared-library`, `app-one`, `app-two`, `app-three`).
- **Environment Note on JaCoCo:**  
  A warning log with stack trace `Unsupported class file major version 71` is emitted by JaCoCo 0.8.13 during JDK internal class instrumentation because the local runtime environment uses a newer JVM than the project baseline (JDK 21). This is purely a coverage agent warning and does not affect test execution or application correctness (zero failures, clean build).
- **TC-01 to TC-05 (AC1 - Splitting into Sub-Orders):**  
  Verified that items requiring cooling never share sub-orders with non-cooling items, and refrigerated sub-orders are numbered first. First-fit decreasing (FFD) heuristics by dominant size properly fit items within the capacity of the largest available robot of each class. Orders fitting a single robot produce exactly one sub-order (`<orderId>-1`). Orders with items exceeding robot capacities or lacking cooling robots cleanly abort with descriptive messages naming the offending item. Verified that `split` is strictly read-only and mutates neither robot statuses nor station occupancies.
- **TC-06 to TC-07 (AC2 - Multi-Robot Assignment & State Updates):**  
  Verified that each sub-order receives a distinct available robot that can carry its load. Refrigerated and larger sub-orders are scheduled first, selecting available robots by highest battery and lowest id tie-breaking. Assigned robots transition from READY to BUSY, releasing their station parking spots. Unaffected robots and stations remain unchanged.
- **TC-08 (AC3 - Summary Representation):**  
  `MultiRobotPlan.toString()` verified: outputs original order id, list of sub-orders with item contents, and assigned robot id for each, or clear failure explanations when not splittable or not assigned.
- **TC-09 (AC4 - All-or-Nothing Assignment):**  
  When available robots are insufficient to fulfill all sub-orders, zero robots are assigned, robot statuses remain READY, station spots remain occupied, and the plan message explicitly specifies the shortfall of robots.
- **TC-10 (Real Data Verification):**  
  Tested against `data/robots.csv` (30 robots), `data/stations.csv` (6 stations), and `data/orders.csv` (200 orders). Verified exact counts: 9 orders not splittable (single items exceed largest robot), 191 successfully assigned (on initial fleet), and 59 orders require exactly 1 sub-order (matching the 59 single-robot feasible orders of USEI04). Sub-order count distribution: `{1=59, 2=76, 3=26, 4=23, 5=7}`.
- **TC-11 to TC-12 (Business Validation & Upstream Compatibility):**  
  Verified strict NFR01 validations: null or blank ids, empty items, mixed cooling items, and invalid battery percentages throw `IllegalArgumentException`. Confirmed full regression suite of USEI04 (`SingleRobotAssignerTest`, 22 tests) passes without any modification.
- **TC-13 (Code Review - Data Structures & No Heap Rule):**  
  Inspected `SubOrder`, `SplitResult`, `OrderSplitter`, `MultiRobotPlan`, and `MultiRobotAssigner`. All structures use standard JCF collections (`ArrayList`, `HashSet`, `HashMap`) combined with `List.sort` and `Comparator`. Zero usage of `PriorityQueue` or heap-based structures, adhering to the Sprint 1 requirement. Station spots are derived dynamically from robot statuses without redundant counters.
- **TC-14 (Empirical Study Benchmark Re-Run):**  
  Executed command: `mvn -pl shared-library -am -Dtest=MultiRobotAssignerBenchmark -Dsurefire.failIfNoSpecifiedTests=false -Dbenchmark=true test`.  
  Benchmark completed successfully in 72.37s. Replicated all growth patterns and confirmed exact real data distribution `{1=59, 2=76, 3=26, 4=23, 5=7}`:
  - Series A: scaling in $R$ matches $O(R)$ for split and $K \cdot R$ for assignment.
  - Series B: scaling in $I_o$ aligns with $O(I_o \log I_o + I_o \cdot K)$.
  - Series C: scaling in $K$ confirms $O(K \cdot R)$ robot matching.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| — | No defects found | — | — | — | — | — |

**Known limitations:** see "Known Limitations" in [readme.md](./readme.md). QA verified that the documented limitations (FFD heuristic nature for bin packing, greedy assignment without backtracking, largest-robot sub-order sizing, in-memory status) are accurately analyzed and do not compromise acceptance criteria AC1 to AC4.

---

## 🤖 Unit Tests

- **Related App:** JavaApp (`shared-library`)
- **Related Code:** `SubOrder`, `OrderLoad`, `SplitResult`, `OrderSplitter`, `MultiRobotPlan`, `MultiRobotAssigner`
- **Automated Tests:** `SubOrderTest` (6), `OrderLoadTest` (7, 2 new), `OrderSplitterTest` (17), `MultiRobotAssignerTest` (19), `SingleRobotAssignerTest` (22, unchanged)
- **Execution:** `mvn -B clean verify`
- **Author result:** BUILD SUCCESS
- **QA result:** BUILD SUCCESS, 71 tests run, 0 failures, 0 errors, 0 skipped (see Execution Log)

---

## 📊 Summary & QA Sign-Off

### Execution Results
- **Total Executed:** 14
- **Passed:** 14
- **Failed:** 0
- **Blocked:** 0

### Code Review

- [x] Javadoc on classes and public methods
- [x] No `PriorityQueue` or heap-based structures used
- [x] Each AC (AC1 to AC4) covered by at least one test with the AC id in the name
- [x] Business rules validated with meaningful exceptions
- [x] No failing tests in `main`

### Final QA Recommendation

> 🟢 **Approved:** All acceptance criteria (AC1, AC2, AC3, AC4) and non-functional requirements (NFR01, Sprint 1 heap prohibition) verified and passing. The split algorithm cleanly segregates cooling requirements, sizes sub-orders appropriately via first-fit decreasing by dominant size, and handles edge cases with clear descriptive feedback. Multi-robot assignment guarantees distinct robots per sub-order, prioritizes larger/refrigerated sub-orders, and strictly respects all-or-nothing atomicity. 71/71 automated tests pass, zero regressions on USEI04, and benchmark execution fully verified complexity bounds.

- [x] **QA Sign-off Approved**
- **Signed By:** Gonçalo Leite (QA Lead)
- **Date:** 2026-10-23

---
