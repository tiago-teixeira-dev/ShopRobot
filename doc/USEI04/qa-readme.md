# 🧪 QA & Test Documentation: [USEI04] Feasibility Check and Single-Robot Assignment

- **User Story Reference:** [USEI04: Feasibility Check and Single-Robot Assignment](./readme.md)
- **Author (DEV):** João Teixeira
- **QA Lead / Owner:** (name of the colleague)
- **Target Environment:** Local, In-memory data structures (JCF)
- **Commit under test:** (hash)
- **Build / Release Version:** N/A
- **QA Status:** ⏳ Pending

---

## 🎯 QA Strategy & Scope

### In-Scope
- Boolean feasibility check with weight, volume, cooling rule and minimum battery, without changing any robot or station (AC1).
- Choice of the best robot: READY, enough capacity, highest battery, tie broken by the lowest id (AC2).
- Robot status READY → BUSY and station availability updated after an assignment (AC3).
- No robot and no station changes when the order is not feasible (AC4).
- Assumed decisions D1 to D8 described in [readme.md](./readme.md).
- Report: operations, data structures, complexity and empirical study.

### Out-of-Scope
- Splitting orders across several robots (USEI05).
- A console menu option for the System Operator (not implemented in this US).
- Saving assignments to the relational database (future sprint).

---

## 🛠️ Test Environment & Setup

- **Run from:** `JavaApp` folder (JDK 21)
- **Commands:**
    * Build and tests: `mvn -B clean verify`
    * Benchmark (optional): `mvn -pl shared-library -am -Dtest=SingleRobotAssignerBenchmark -Dsurefire.failIfNoSpecifiedTests=false -Dbenchmark=true test`
- **Test data:** the automated tests build their own robots, stations and orders in memory. The benchmark uses synthetic data (seed 42) and `data/robots.csv`, `data/stations.csv`, `data/orders.csv`.

---

## 📋 Test Matrix

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1) | Feasibility check: weight, volume, minimum battery | Automated | — | 1. Run `SingleRobotAssignerTest` (tests named `AC1 - ...`) | `isFeasible` is true only when a READY robot with battery ≥ minimum can carry the total weight and volume. | ⏳ Pending | | |
| **TC-02** (AC1) | Cooling rule | Automated | — | 1. Run `SingleRobotAssignerTest` | A refrigerated order needs a robot with cooling; a mixed order is not feasible for one robot. | ⏳ Pending | | |
| **TC-03** (AC1) | `isFeasible` is read-only | Automated | — | 1. Run `SingleRobotAssignerTest` | Robot statuses and station free spots are the same before and after `isFeasible`. | ⏳ Pending | | |
| **TC-04** (AC2) | Best robot | Automated | — | 1. Run `SingleRobotAssignerTest` (tests named `AC2 - ...`) | The READY robot with enough capacity and the highest battery is chosen; robots that are not READY or too small are ignored. | ⏳ Pending | | |
| **TC-05** (AC2) | Tie on battery | Automated | — | 1. Run `SingleRobotAssignerTest` | With equal battery, the robot with the lowest id is chosen. | ⏳ Pending | | |
| **TC-06** (AC3) | Status and station update | Automated | — | 1. Run `SingleRobotAssignerTest` (tests named `AC3 - ...`) and `SystemDataTest` | The chosen robot changes from READY to BUSY and its station has one more free spot; other robots and stations do not change. | ⏳ Pending | | |
| **TC-07** (AC4) | Not feasible changes nothing | Automated | — | 1. Run `SingleRobotAssignerTest` (tests named `AC4 - ...`) | No robot and no station changes; the result has no robot and a message with the order id. | ⏳ Pending | | |
| **TC-08** | Invalid status and invalid arguments | Automated | — | 1. Run `RobotTest`, `OrderLoadTest`, `SingleRobotAssignerTest` | An invalid status, a null or empty order, or a minimum battery outside 0..100 throws `IllegalArgumentException`. | ⏳ Pending | | |
| **TC-09** | Data structures and no heap | Code Review | — | 1. Review `SingleRobotAssigner`, `SystemData`, `OrderLoad` | One pass over the robots with a `Comparator`; no `PriorityQueue` or other heap; occupancy derived, not stored. | ⏳ Pending | | |
| **TC-10** | Empirical study | Manual | — | 1. Review the report in `readme.md` 2. Optionally re-run the benchmark | The tables come from the benchmark and the interpretation matches the O(Io + R) analysis. | ⏳ Pending | | |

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
- **Related Code:** `Robot`, `SystemData`, `OrderLoad`, `AssignmentResult`, `SingleRobotAssigner`
- **Automated Tests:** `RobotTest` (3), `SystemDataTest` (4), `OrderLoadTest` (5), `SingleRobotAssignerTest` (22)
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
