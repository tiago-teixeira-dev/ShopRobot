# 🧪 QA & Test Documentation: [USEI04] Feasibility Check and Single-Robot Assignment

- **User Story Reference:** [USEI04: Feasibility Check and Single-Robot Assignment](./readme.md)
- **Author (DEV):** João Teixeira
- **QA Lead / Owner:** Gonçalo Leite
- **Target Environment:** Local, In-memory data structures (JCF)
- **Commit under test:** `(hash)`
- **Build / Release Version:** N/A
- **QA Status:** 🟢 Passed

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
| **TC-01** (AC1) | Feasibility check: weight, volume, minimum battery | Automated | — | 1. Run `SingleRobotAssignerTest` (tests named `AC1 - ...`) | `isFeasible` is true only when a READY robot with battery ≥ minimum can carry the total weight and volume. | 🟢 PASS | 2026-10-20 | None |
| **TC-02** (AC1) | Cooling rule | Automated | — | 1. Run `SingleRobotAssignerTest` | A refrigerated order needs a robot with cooling; a mixed order is not feasible for one robot. | 🟢 PASS | 2026-10-20 | None |
| **TC-03** (AC1) | `isFeasible` is read-only | Automated | — | 1. Run `SingleRobotAssignerTest` | Robot statuses and station free spots are the same before and after `isFeasible`. | 🟢 PASS | 2026-10-20 | None |
| **TC-04** (AC2) | Best robot | Automated | — | 1. Run `SingleRobotAssignerTest` (tests named `AC2 - ...`) | The READY robot with enough capacity and the highest battery is chosen; robots that are not READY or too small are ignored. | 🟢 PASS | 2026-10-20 | None |
| **TC-05** (AC2) | Tie on battery | Automated | — | 1. Run `SingleRobotAssignerTest` | With equal battery, the robot with the lowest id is chosen. | 🟢 PASS | 2026-10-20 | None |
| **TC-06** (AC3) | Status and station update | Automated | — | 1. Run `SingleRobotAssignerTest` (tests named `AC3 - ...`) and `SystemDataTest` | The chosen robot changes from READY to BUSY and its station has one more free spot; other robots and stations do not change. | 🟢 PASS | 2026-10-20 | None |
| **TC-07** (AC4) | Not feasible changes nothing | Automated | — | 1. Run `SingleRobotAssignerTest` (tests named `AC4 - ...`) | No robot and no station changes; the result has no robot and a message with the order id. | 🟢 PASS | 2026-10-20 | None |
| **TC-08** | Invalid status and invalid arguments | Automated | — | 1. Run `RobotTest`, `OrderLoadTest`, `SingleRobotAssignerTest` | An invalid status, a null or empty order, or a minimum battery outside 0..100 throws `IllegalArgumentException`. | 🟢 PASS | 2026-10-20 | None |
| **TC-09** | Data structures and no heap | Code Review | — | 1. Review `SingleRobotAssigner`, `SystemData`, `OrderLoad` | One pass over the robots with a `Comparator`; no `PriorityQueue` or other heap; occupancy derived, not stored. | 🟢 PASS | 2026-10-20 | None |
| **TC-10** | Empirical study | Manual | — | 1. Review the report in `readme.md` 2. Optionally re-run the benchmark | The tables come from the benchmark and the interpretation matches the O(Io + R) analysis. | 🟢 PASS | 2026-10-20 | None |

### Execution Log

- Maven run on the QA machine (2026-10-20, 15:02), limited to the four classes of this US (14 test sources compiled): `OrderLoadTest` 5, `SingleRobotAssignerTest` 22, `SystemDataTest` 4, `RobotTest` 3. **Tests run: 34, Failures: 0, Errors: 0, Skipped: 0. BUILD SUCCESS.** The number of tests of each class matches `readme.md`, and every AC (AC1 to AC4) has tests with its id in the `@DisplayName`. TC-01 to TC-08 are based on this run.
- Stack trace in the output: `IllegalClassFormatException ... Unsupported class file major version 71` printed by JaCoCo 0.8.13 while a test called `String.format` (`notFeasibleReason`). It is a warning from the coverage agent, not a test failure: JaCoCo could not instrument a JDK internal class (version 71 is newer than Java 21), the test went on and passed, and the build is green. It shows the QA machine runs a JDK newer than the JDK 21 of the project; on JDK 21 it should not appear. Not a defect of the US.
- TC-03 and TC-07: the tests compare robot statuses and free spots of every station before and after the call (`isFeasible`, and `assign` with a not feasible order), for a `true` and a `false` answer, and for a mixed-cooling order.
- TC-09 (code review): `SingleRobotAssigner.findBestRobot` makes one pass over `systemData.getRobots().values()` and keeps the best robot with the `Comparator` "highest battery, then lowest id". A search for `PriorityQueue` and heap-based classes in `domain` and `planning` found nothing. `SystemData.countParkedRobots` derives the occupancy from the robots (station id matches and status is not BUSY); no counter is stored. The compatibility rule is only in `canCarryAlone`. `OrderLoad.of` reads the items once.
- Extra check with the real data in `JavaApp/data` (loaded with `CsvImporter`): 30 robots, 6 stations, 200 orders, 739 item lines; `isFeasible` is true for 59 of the 200 orders and 131 orders mix cooling and non-cooling items. These numbers are the same as the ones in the report. Assigning all the orders one after another gave 16 assignments, the number of BUSY robots grew by exactly 16 (2 were already BUSY), no robot was taken twice, and the free spots grew in the stations of the assigned robots only.
- TC-10: the real-data row of the report (R, O, I, feasible) was reproduced. The values quoted in the interpretation were recalculated and are correct: 0.0082 and 0.0083 us per extra item, 0.0072 and 0.0658 us per robot, and the ratios in both series. The timings themselves were not re-run: they depend on the machine, and the report states the environment used (JDK 21.0.7, i7-1355U, 2026-10-15).

**Observations (not defects, no action needed to approve):**
- No test assigns two orders one after another to check that the second order gets a different robot. The behaviour is correct (checked with the real data above); a test for it would be a good addition.
- In Series A the time per robot grows after about 1,000 robots. The report says this is "likely" cache effects and "was not measured", which is a fair way to state it.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| — | No defects found | | | | | |

**Known limitations:** see "Known Limitations" in [readme.md](./readme.md). QA agrees they are described correctly and none of them breaks AC1 to AC4.

---

## 🤖 Unit Tests

- **Related App:** JavaApp (`shared-library`)
- **Related Code:** `Robot`, `SystemData`, `OrderLoad`, `AssignmentResult`, `SingleRobotAssigner`
- **Automated Tests:** `RobotTest` (3), `SystemDataTest` (4), `OrderLoadTest` (5), `SingleRobotAssignerTest` (22)
- **Execution:** `mvn -B clean verify`
- **Author result:** BUILD SUCCESS
- **QA result:** BUILD SUCCESS, 34 tests, 0 failures, 0 errors, 0 skipped (see Execution Log)

---

## 📊 Summary & QA Sign-Off

### Execution Results
- **Total Executed:** 10
- **Passed:** 10
- **Failed:** 0
- **Blocked:** 0

### Code Review

- [x] Javadoc on classes and public methods
- [x] No `PriorityQueue` or heap-based structures used
- [x] Each AC (AC1 to AC4) covered by at least one test with the AC id in the name
- [x] Business rules validated with meaningful exceptions
- [x] No failing tests in `main`

### Final QA Recommendation

> 🟢 **Approved:** the feasibility check answers `true` only for a READY robot with enough battery, weight, volume and the right cooling, and changes nothing (AC1). The best robot is the READY one with the highest battery, and a tie goes to the lowest id (AC2). The chosen robot becomes BUSY and its station gets one more free spot (AC3). A not feasible order changes no robot and no station, and the result says why (AC4). No `PriorityQueue` is used, and the report and the empirical study agree with the O(Io + R) analysis.

- [x] **QA Sign-off Approved**
- **Signed By:** Gonçalo Leite (QA Lead)
- **Date:** 2026-10-20

---

## 🔁 Addendum: cooling rule rework (#107)

The sign-off above covers the first version, where a mixed order was never feasible for one robot (old D4). Task #107 changed the rule after the forum answers (client 19/10, ESINF teacher 22/10). The rules are R1 to R3, described in "Clarifications" and decisions D4 and D9 of [readme.md](./readme.md). The acceptance criteria of #6 do not change. This addendum is for the QA review of the rework.

- **Author (DEV):** João Teixeira
- **QA:** (name)
- **Commit under test:** `(hash)`
- **QA Status:** ⏳ Waiting for QA

### What changed
- `OrderLoad.needsCooling()`: true when at least one item needs cooling.
- `SingleRobotAssigner.canCarryAlone`: a load that needs cooling needs a robot with cooling (R1); a mixed order fits one robot with cooling that can carry its total weight and volume (R2).
- Robot choice: for an order without refrigerated items, robots without cooling come first, then the highest battery, then the lowest id (R3, `WITHOUT_COOLING_FIRST`). For an order with refrigerated items, the rule is the highest battery, then the lowest id, as before.
- USEI05: `OrderSplitterTest.ac1RealData` and `MultiRobotAssignerTest.ac2OrderThatFitsOneRobotGetsTheUsei04Robot` are disabled with `@Disabled` and a reason pointing to #108, because they compare USEI05 with the old USEI04 rule. Nothing else in USEI05 changed.

### Test Matrix (addendum)

| Test ID | Title / Scenario | Type | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-11** (AC1, R2) | Mixed order with a robot with cooling | Automated | Run `SingleRobotAssignerTest`, `AC1 - a mixed order is feasible ...` | Feasible when the robot with cooling can carry the total weight and volume (limits inclusive). | ⏳ To run | | |
| **TC-12** (AC1, R1, R2) | Mixed order without a suitable robot with cooling | Automated | Run `SingleRobotAssignerTest`, `AC1 - a mixed order is not feasible ...` (2 tests) and `AC1 - canCarryAlone ...` | Not feasible with only robots without cooling, however big, or when the robot with cooling cannot carry the total. `canCarryAlone` is false for a robot without cooling and any refrigerated item. | ⏳ To run | | |
| **TC-13** (AC2, R1, R2) | Best robot for a mixed or refrigerated order | Automated | Run `SingleRobotAssignerTest`, `AC2 - a mixed order ...` and `AC2 - a refrigerated order ...` | The robot with cooling with the highest battery is chosen, even if a robot without cooling has more battery. | ⏳ To run | | |
| **TC-14** (AC2, R3) | Order without refrigerated items | Automated | Run `SingleRobotAssignerTest`, `AC2 - an order without refrigerated items ...` (3 tests) | A robot without cooling is chosen even with a lower battery; a robot with cooling only when no robot without cooling can take it; a tie between robots without cooling goes to the lowest id. | ⏳ To run | | |
| **TC-15** (AC4, R1) | Mixed order not assigned | Automated | Run `SingleRobotAssignerTest`, `AC4 - a mixed order without a READY robot with cooling ...` | No robot, message with `MIXED`, no robot and no station changed. | ⏳ To run | | |
| **TC-16** | `needsCooling` | Automated | Run `OrderLoadTest`, `AC1 - the load needs cooling ...` | True for a mixed load and for a load where every item needs cooling, also for a sub-order; false without refrigerated items. | ⏳ To run | | |
| **TC-17** | Real data and empirical study | Manual | Review the report in `readme.md`; optionally re-run the benchmark | Real data: 134 of 200 orders feasible (41 of 50 without refrigerated items, 18 of 19 refrigerated, 75 of 131 mixed). Complexity still O(Io + R); no heap. | ⏳ To run | | |
| **TC-18** | Build | Automated | `mvn -B clean verify` (JDK 21) | BUILD SUCCESS; the only skipped tests are the two USEI05 tests disabled for #108. | ⏳ To run | | |
| **TC-19** | Sequence diagram matches the code | Code Review | Compare `sequence-diagram.svg` (readme, "Sequence Diagram") with `SingleRobotAssigner.assign`, `isFeasible`, `findBestRobot`, `OrderLoad.of`, `Robot.setStatus` and `AssignmentResult` | Every arrow is a real call, in the same order; the `alt`, `loop` and `opt` fragments match the code (preference chosen by `needsCooling`, R1/R3; not feasible changes nothing; feasible sets the robot to BUSY). | ⏳ To run | | |

### QA Sign-Off (addendum)
- [ ] **QA Sign-off Approved** for the rework
- **Signed By:**
- **Date:**
