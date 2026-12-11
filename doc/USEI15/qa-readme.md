# 🧪 QA & Test Documentation: [USEI15] Maximum robot flow between two spaces and its bottlenecks

* **User Story Reference:** [USEI15: Maximum robot flow](./readme.md) (sub-issues #388 to #393; QA #394)
* **Author (DEV):** Tiago Teixeira
* **QA Lead / Owner:** Francisco Pires
* **Target Environment:** JDK 21; Maven; the Small, Medium and Large datasets in `JavaApp/data/esinf`. No database is needed.
* **Build / Release Version:** Sprint 3, `main` at `________`, tested on ____-__-__
* **QA Status:** ⏳ **To run**

---

## 🎯 QA Strategy & Scope

### In-Scope
* Traffic network built from the graph of USEI11: each space split in two nodes with its capacity, each link as two infinite arcs (AC1, AC2, D1, D2).
* Choice of two different spaces; wrong spaces refused and asked again (AC3, D10).
* Maximum flow with Edmonds–Karp, limited also by the origin and the destination (AC4, D3, D4).
* Flow per space and spaces of a minimum cut (AC5, D6, D7).
* No path: maximum flow 0 and no cut space (A4).
* Planning option 5 and its feature flag `feature.maxFlow` (D9).
* The technical report and the empirical study (DoD §7.2.3.1 and §7.2.3.3).

### Out-of-Scope
* Reading the files and building the graph of the spaces (USEI11, verified in its own QA).
* Trip times and queues: the flow is a steady flow in robots per minute (readme, known limitations).

---

## 🛠️ Test Environment & Setup

* **Build and unit tests**, from the `JavaApp` folder, with JDK 21:
  ```bash
  mvn -B clean verify
  ```
* **Only the USEI15 tests:**
  ```bash
  mvn -B -pl shared-library test -Dtest='TrafficNetworkTest,MaxFlowTest'
  mvn -q -pl shared-library install -DskipTests
  mvn -B -pl app-three test -Dtest='MaxFlowUITest'
  ```
* **Run the Planning application**, from the `JavaApp` folder:
  ```bash
  mvn -q clean install -DskipTests
  mvn -q -pl app-three exec:java -Dexec.mainClass=com.example.appthree.PlanningMain
  ```
  Option **1** loads the navigation graph (dataset `1` Small, `2` Medium, `3` Large). Option **5** builds the network, asks the origin and the destination (Enter goes back) and prints the result.
* **Feature flag off:** add `-Dfeature.maxFlow=false` to the `exec:java` command.
* **Empirical study** (optional):
  ```bash
  mvn -q -pl shared-library test-compile
  java -cp shared-library/target/classes:shared-library/target/test-classes com.example.graph.flow.MaxFlowBenchmark
  ```
  (On Windows, use `;` instead of `:` in the classpath.)

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

The expected values were taken by running the code on the datasets of the repository.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (D10) | Option 5 before loading | Functional | Application just started | 1. Option 5 | `Load the spaces first.` and back to the menu | ⏳ | | |
| **TC-02** (AC1, AC4, AC5) | Bottleneck in the middle, Small | Functional | Option 1, dataset `1` | 1. Option 5 2. `S0002` 3. `S0282` | `Network built: 334 spaces, 709 links`; `Maximum flow from S0002 to S0282: 4.00 robots/min`; `Flow per space: S0002 4.00, S0003 4.00, S0282 4.00, S0283 4.00, S0331 4.00, S0332 4.00, S0333 4.00`; `Bottleneck (minimum cut): S0332` | ⏳ | | |
| **TC-03** (AC4) | Origin limits the flow | Functional | TC-02 | 1. Option 5 2. `S0001` 3. `S0345` | `Maximum flow from S0001 to S0345: 15.00 robots/min` (capacity of S0001); `Bottleneck (minimum cut): S0001` | ⏳ | | |
| **TC-04** (AC4) | Destination limits the flow | Functional | TC-02 | 1. Option 5 2. `S0002` 3. `S0003` | `Maximum flow from S0002 to S0003: 15.00 robots/min`; `Flow per space: S0002 15.00, S0003 15.00`; `Bottleneck (minimum cut): S0003` | ⏳ | | |
| **TC-05** (AC3) | Same space twice | Functional | TC-02 | 1. Option 5 2. `S0002` 3. `S0002` 4. `S0003` | `Origin and destination must be different.`, the destination is asked again, then the result of TC-04 | ⏳ | | |
| **TC-06** (D10) | Unknown space | Functional | TC-02 | 1. Option 5 2. `X999` 3. `S0002` 4. `S0003` | `Unknown space: X999.`, the origin is asked again, then the result of TC-04 | ⏳ | | |
| **TC-07** | Enter goes back | Functional | TC-02 | 1. Option 5 2. Enter | Back to the menu, no result | ⏳ | | |
| **TC-08** (AC1) | Medium and Large | Functional / Performance | — | 1. Option 1, dataset `2`, option 5 with `S0002` and `S0282` 2. The same with dataset `3` | `Network built: 334 spaces, 738 links` in both; the same result as TC-02; each answer in well under 1 s | ⏳ | | |
| **TC-09** (D9) | Feature flag off | Functional | Run with `-Dfeature.maxFlow=false` | 1. Option 5 | `This feature is not available yet.` | ⏳ | | |
| **TC-10** (AC1 to AC5, A4) | Unit tests | Automated | — | 1. `mvn -B clean verify` | The 45 USEI15 tests pass (18 + 20 + 7), none disabled; the no-path case (A4) is `noPathGivesZero`, `zeroCapacitySpaceBlocksItsPaths` and `noPathShowsFlow0` | ⏳ | | |
| **TC-11** (AC1, AC2, D1, D2) | Split network | Code Review | — | 1. Read `TrafficNetwork.of` | One arc `v.in → v.out` with the capacity of each space; two arcs `INFINITE` per link; each link counted once; negative, NaN and infinite capacities refused | ⏳ | | |
| **TC-12** (AC4, D3, D4, D5, D8) | Edmonds–Karp | Code Review | — | 1. Read `MaxFlow.compute`, `bfs`, `residual` and `incomingArcs` | Source `origin.in`, sink `destination.out`; BFS on the residual (`capacity − flow > EPS`, reverse if `flow > EPS`); bottleneck added on forward arcs and taken from reverse arcs; the flow is in a `HashMap<Edge, Double>` and the graph is not changed; incoming arcs listed once | ⏳ | | |
| **TC-13** (AC5, D6, D7) | Minimum cut and flow per space | Code Review | — | 1. Read the end of `MaxFlow.compute` | Cut = spaces with `in` reached and `out` not reached by the last BFS, sorted by id; empty when the flow is 0; flow per space > EPS, largest first, then by id | ⏳ | | |
| **TC-14** | ESINF lesson classes | Code Review | — | 1. Read `TrafficNetwork` and `MaxFlow` | The network is a `MapGraph<FlowNode, Double>` of the lessons; the keys of the flow are `Edge` of the lessons | ⏳ | | |
| **TC-15** | No rules in the UI | Code Review | — | 1. Read `MaxFlowUI` and option 5 of `PlanningConsoleUI` | Only reads, calls `TrafficNetwork.of` and `MaxFlow.compute`, and prints | ⏳ | | |
| **TC-16** (DoD) | Technical report and empirical study | Documentation | — | 1. Read `readme.md` | Data structures and algorithms with their reasons, time complexity, assumptions and limitations; time and memory with Small, Medium and Large, the grids and a conclusion | ⏳ | | |
| **TC-17** (NFR05) | Sequence diagram | Documentation | — | 1. Compare `sequence-diagram.svg` with the code | It matches option 5 | ⏳ | | |

### Execution Log

* _To fill by the QA: outputs seen, test counts, anything different from the expected results._

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| | | | | | | |

**Known limitations (from the readme):**
* Steady flow in robots per minute; trip times and queues are not modelled.
* When there are several minimum cuts, only the one closest to the origin is shown.
* Links have no capacity of their own (A1).
* Only the spaces of the reference graph of USEI11 are in the network.
* The three datasets have the same 334 spaces, so the network hardly changes between them.

---

## 🤖 Unit Tests

* **Related App:** JavaApp (`shared-library`, `app-three`)
* **Related Code:** `FlowNode`, `FlowResult`, `TrafficNetwork`, `MaxFlow`, `MaxFlowUI`, `PlanningConsoleUI` (option 5)
* **Automated Tests:** `TrafficNetworkTest` (18), `MaxFlowTest` (20), `MaxFlowUITest` (7)
* **Execution:** `mvn -B clean verify` (JDK 21)
* **Author result:** all the tests above passing
* **QA result:** _to fill (see TC-10)_

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** __ of 17
* **Passed:** __
* **Failed:** __
* **Blocked:** __

**Verdict per acceptance criterion** (to fill)

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Network of spaces | | TC-02, TC-08, TC-10, TC-11 | |
| AC2 - Both directions | | TC-10, TC-11 | |
| AC3 - Origin and destination | | TC-05, TC-06, TC-10 | |
| AC4 - Maximum flow | | TC-02, TC-03, TC-04, TC-10, TC-12 | |
| AC5 - Result and bottlenecks | | TC-02, TC-04, TC-10, TC-13 | |

### Code Review

* [ ] Javadoc on classes and public methods
* [ ] Graph built with the ESINF lesson classes (TC-14)
* [ ] No business rules in the UI (TC-15)
* [ ] Feature flag works (TC-09)
* [ ] Technical report and empirical study complete (TC-16)
* [ ] Sequence diagram matches the code (TC-17)

### Final QA Recommendation

> _(to fill: Pass / Pass with remarks / Fail, and why)_

* [ ] **QA Sign-off Approved**
* **Signed By:** Francisco Pires
* **Date:**