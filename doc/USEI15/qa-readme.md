# 🧪 QA & Test Documentation: [USEI15] Maximum robot flow between two spaces and its bottlenecks

* **User Story Reference:** [USEI15: Maximum robot flow](./readme.md) (sub-issues #388 to #393; QA #394)
* **Author (DEV):** Tiago Teixeira
* **QA Lead / Owner:** Carlos Pires
* **Target Environment:** JDK 21; Maven; the Small, Medium and Large datasets in `JavaApp/data/esinf`. No database is needed.
* **Build / Release Version:** Sprint 3, `main` at `3b18488`, tested on 2026-12-11
* **QA Status:** 🟢 **Passed**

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
| **TC-01** (D10) | Option 5 before loading | Functional | Application just started | 1. Option 5 | `Load the spaces first.` and back to the menu | 🟢 | 2026-12-11 | |
| **TC-02** (AC1, AC4, AC5) | Bottleneck in the middle, Small | Functional | Option 1, dataset `1` | 1. Option 5 2. `S0002` 3. `S0282` | `Network built: 334 spaces, 709 links`; `Maximum flow from S0002 to S0282: 4.00 robots/min`; `Flow per space: S0002 4.00, S0003 4.00, S0282 4.00, S0283 4.00, S0331 4.00, S0332 4.00, S0333 4.00`; `Bottleneck (minimum cut): S0332` | 🟢 | 2026-12-11 | |
| **TC-03** (AC4) | Origin limits the flow | Functional | TC-02 | 1. Option 5 2. `S0001` 3. `S0345` | `Maximum flow from S0001 to S0345: 15.00 robots/min` (capacity of S0001); `Bottleneck (minimum cut): S0001` | 🟢 | 2026-12-11 | |
| **TC-04** (AC4) | Destination limits the flow | Functional | TC-02 | 1. Option 5 2. `S0002` 3. `S0003` | `Maximum flow from S0002 to S0003: 15.00 robots/min`; `Flow per space: S0002 15.00, S0003 15.00`; `Bottleneck (minimum cut): S0003` | 🟢 | 2026-12-11 | |
| **TC-05** (AC3) | Same space twice | Functional | TC-02 | 1. Option 5 2. `S0002` 3. `S0002` 4. `S0003` | `Origin and destination must be different.`, the destination is asked again, then the result of TC-04 | 🟢 | 2026-12-11 | |
| **TC-06** (D10) | Unknown space | Functional | TC-02 | 1. Option 5 2. `X999` 3. `S0002` 4. `S0003` | `Unknown space: X999.`, the origin is asked again, then the result of TC-04 | 🟢 | 2026-12-11 | |
| **TC-07** | Enter goes back | Functional | TC-02 | 1. Option 5 2. Enter | Back to the menu, no result | 🟢 | 2026-12-11 | |
| **TC-08** (AC1) | Medium and Large | Functional / Performance | — | 1. Option 1, dataset `2`, option 5 with `S0002` and `S0282` 2. The same with dataset `3` | `Network built: 334 spaces, 738 links` in both; the same result as TC-02; each answer in well under 1 s | 🟢 | 2026-12-11 | |
| **TC-09** (D9) | Feature flag off | Functional | Run with `-Dfeature.maxFlow=false` | 1. Option 5 | `This feature is not available yet.` | 🟢 | 2026-12-11 | |
| **TC-10** (AC1 to AC5, A4) | Unit tests | Automated | — | 1. `mvn -B clean verify` | The 45 USEI15 tests pass (18 + 20 + 7), none disabled; the no-path case (A4) is `noPathGivesZero`, `zeroCapacitySpaceBlocksItsPaths` and `noPathShowsFlow0` | 🟢 | 2026-12-11 | |
| **TC-11** (AC1, AC2, D1, D2) | Split network | Code Review | — | 1. Read `TrafficNetwork.of` | One arc `v.in → v.out` with the capacity of each space; two arcs `INFINITE` per link; each link counted once; negative, NaN and infinite capacities refused | 🟢 | 2026-12-11 | |
| **TC-12** (AC4, D3, D4, D5, D8) | Edmonds–Karp | Code Review | — | 1. Read `MaxFlow.compute`, `bfs`, `residual` and `incomingArcs` | Source `origin.in`, sink `destination.out`; BFS on the residual (`capacity − flow > EPS`, reverse if `flow > EPS`); bottleneck added on forward arcs and taken from reverse arcs; the flow is in a `HashMap<Edge, Double>` and the graph is not changed; incoming arcs listed once | 🟢 | 2026-12-11 | |
| **TC-13** (AC5, D6, D7) | Minimum cut and flow per space | Code Review | — | 1. Read the end of `MaxFlow.compute` | Cut = spaces with `in` reached and `out` not reached by the last BFS, sorted by id; empty when the flow is 0; flow per space > EPS, largest first, then by id | 🟢 | 2026-12-11 | |
| **TC-14** | ESINF lesson classes | Code Review | — | 1. Read `TrafficNetwork` and `MaxFlow` | The network is a `MapGraph<FlowNode, Double>` of the lessons; the keys of the flow are `Edge` of the lessons | 🟢 | 2026-12-11 | |
| **TC-15** | No rules in the UI | Code Review | — | 1. Read `MaxFlowUI` and option 5 of `PlanningConsoleUI` | Only reads, calls `TrafficNetwork.of` and `MaxFlow.compute`, and prints | 🟢 | 2026-12-11 | |
| **TC-16** (DoD) | Technical report and empirical study | Documentation | — | 1. Read `readme.md` | Data structures and algorithms with their reasons, time complexity, assumptions and limitations; time and memory with Small, Medium and Large, the grids and a conclusion | 🟢 | 2026-12-11 | |
| **TC-17** (NFR05) | Sequence diagram | Documentation | — | 1. Compare `sequence-diagram.svg` with the code | It matches option 5 | 🟢 | 2026-12-11 | |

### Execution Log

* **TC-10:** `TrafficNetworkTest` 18, `MaxFlowTest` 20 and `MaxFlowUITest` 7: **45 passed, 0 failed, none disabled**.
* **TC-01:** option 5 before option 1 printed `Load the spaces first.`
* **TC-02 (Small):** `Network built: 334 spaces, 709 links`; `Maximum flow from S0002 to S0282: 4.00 robots/min`; `Flow per space: S0002 4.00, S0003 4.00, S0282 4.00, S0283 4.00, S0331 4.00, S0332 4.00, S0333 4.00`; `Bottleneck (minimum cut): S0332`. The same as expected.
* **TC-03:** `Maximum flow from S0001 to S0345: 15.00 robots/min`, flow through S0001, S0006, S0007, S0011, S0013 and S0345, `Bottleneck (minimum cut): S0001`.
* **TC-04:** `Maximum flow from S0002 to S0003: 15.00 robots/min`; `Flow per space: S0002 15.00, S0003 15.00`; `Bottleneck (minimum cut): S0003`.
* **TC-05:** `Origin and destination must be different.`, the destination asked again, then the result of TC-04.
* **TC-06:** `Unknown space: X999.`, the origin asked again, then the result of TC-04.
* **TC-07:** Enter at the origin went back to the menu with no result.
* **TC-08:** Medium and Large: `Network built: 334 spaces, 738 links` and the same result as TC-02. Building the network and computing the flow took 11 ms (Medium) and 15 ms (Large).
* **TC-09:** with `-Dfeature.maxFlow=false`, option 5 printed `This feature is not available yet.`
* **TC-11 to TC-15:** code read: as expected (details in Code Review below).
* **TC-16:** complexity table, decisions, assumptions, limitations, the empirical study with Small, Medium and Large plus the grids, and a conclusion are in the readme.
* **TC-17:** the sequence diagram follows `PlanningConsoleUI` → `MaxFlowUI` → `TrafficNetwork.of` → `MaxFlow.compute` (`incomingArcs`, `bfs`, `residual`) as in the code.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| — | No defects found | | | | | |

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
* **QA result:** 45 tests passed, 0 failed (TC-10)

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 17 of 17
* **Passed:** 17
* **Failed:** 0
* **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Network of spaces | 🟢 Pass | TC-02, TC-08, TC-10, TC-11 | 334 spaces, 709 links (Small) and 738 (Medium, Large) |
| AC2 - Both directions | 🟢 Pass | TC-10, TC-11 | Two infinite arcs per link, each link counted once |
| AC3 - Origin and destination | 🟢 Pass | TC-05, TC-06, TC-10 | Same space and unknown space refused and asked again |
| AC4 - Maximum flow | 🟢 Pass | TC-02, TC-03, TC-04, TC-10, TC-12 | Origin (TC-03) and destination (TC-04) limit the flow |
| AC5 - Result and bottlenecks | 🟢 Pass | TC-02, TC-04, TC-10, TC-13 | Flow per space and cut shown; cut empty when the flow is 0 |

### Code Review

* [x] Javadoc on classes and public methods
* [x] Graph built with the ESINF lesson classes (TC-14)
* [x] No business rules in the UI (TC-15)
* [x] Feature flag works (TC-09)
* [x] Technical report and empirical study complete (TC-16)
* [x] Sequence diagram matches the code (TC-17)

### Final QA Recommendation

> **Pass.** The five acceptance criteria are met: the 45 tests pass, and option 5 gives the expected maximum flow, flow per space and minimum cut on Small, Medium and Large, including the cases limited by the origin (S0001) and by the destination (S0003). Wrong input is refused and asked again, and the feature flag works. The code splits each space into `in → out` with its capacity, uses two infinite arcs per link and runs Edmonds–Karp on a separate flow map, so the network of USEI11 is never changed. No defects found.

* [x] **QA Sign-off Approved**
* **Signed By:** Carlos Pires
* **Date:** 2026-12-11
