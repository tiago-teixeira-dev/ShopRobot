# 🧪 QA & Test Documentation: [USEI13] Individual delivery route optimization

* **User Story Reference:** [USEI13: Individual delivery route optimization](./readme.md) (issue #371, sub-issues #372 to #378; QA #379)
* **Author (DEV):** Gonçalo Leite
* **QA Lead / Owner:** Tiago Teixeira
* **Target Environment:** JDK 21; Maven; the Small, Medium and Large datasets in `JavaApp/data/esinf`. No database is needed.
* **Build / Release Version:** Sprint 3, `main` at `f7bbc36`, tested on 2026-12-11; re-test of TC-05 after the fix of B1 (`8104405`) on 2026-12-12 (Linux Mint, JDK 21.0.13, 4 processors, 11 GB of RAM, default max heap 2964 MB)
* **QA Status:** 🟡 **Pass with remarks** (bug B1 fixed and re-tested; R1 on K and the memory)

---

## 🎯 QA Strategy & Scope

### In-Scope
* Each store visited at its main entrance (AC1).
* Shortest route up to K stores (Held-Karp), approximate route above K (nearest neighbour and 2-opt) (AC2).
* The measure of K: different store sets for each number of stores, and K = the largest number of stores always solved in at most 30 s (AC3, AC4).
* The route rebuilt on the detailed graph from the station, through every store, to the delivery spot (AC5).
* "No route" when a store or the spot cannot be reached (AC6).
* The result: method, store order, points and spaces crossed, total distance in metres, computation time in seconds (AC7).
* Planning option 4 and its feature flag `feature.deliveryRoute` (D10).
* The technical report and the study of K (DoD §7.2.3.1 and §7.2.3.3).

### Out-of-Scope
* The detailed graph (USEI11) and the reduced graph and its matrix (USEI12), verified in their own QA.
* Reading the sub-orders from the database: the System Operator types the sub-order (A2 of the readme).
* Travel time, speed of the robots and other robots (A7).

---

## 🛠️ Test Environment & Setup

* **Build and unit tests**, from the `JavaApp` folder, with JDK 21:
  ```bash
  mvn -B clean verify
  ```
* **Only the USEI13 tests:**
  ```bash
  mvn -B -pl shared-library test -Dtest='StoreOrderSolverTest,DeliveryRoutePlannerTest'
  mvn -q -pl shared-library install -DskipTests
  mvn -B -pl app-three test -Dtest='PlanningDeliveryRouteOptionTest'
  ```
* **Run the Planning application**, from the `JavaApp` folder:
  ```bash
  mvn -q clean install -DskipTests
  mvn -q -pl app-three exec:java -Dexec.mainClass=com.example.appthree.PlanningMain
  ```
  First option **1** with dataset `1` (Small, or Enter), and wait for `Reduced graph ready in X s.` (about 2 s). Then option **4 - Delivery route of a sub-order**: it lists the robot stations and the delivery spots, then asks the station (location id), the stores (space ids separated by commas or spaces) and the delivery spot (location id). After the answer it goes back to the menu.
* **Feature flag off:** add `-Dfeature.deliveryRoute=false` to the `exec:java` command.
* **Lists of stores used below:**
  * 24 stores: `S0018, S0019, S0020, S0022, S0023, S0024, S0025, S0026, S0027, S0028, S0029, S0030, S0031, S0032, S0033, S0034, S0035, S0036, S0038, S0039, S0040, S0041, S0042, S0043`
  * 26 stores: the 24 above plus `S0044, S0045`
* **Study of K** (optional, about 12 minutes for the three datasets):
  ```bash
  mvn -q test-compile
  java -cp shared-library/target/classes:shared-library/target/test-classes com.example.navigation.route.DeliveryRouteStudy data/esinf 10
  ```
  (On Windows, use `;` instead of `:` in the classpath.) To run only one dataset, add its name at the end, e.g. `... data/esinf 10 small`.

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

The expected values below were seen by the author with the Small dataset on 2026-12-10. The times depend on the machine.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** | Option 4 before loading | Functional | Application just started | 1. Option 4 | `Load the navigation graph first.` | 🟢 | 2026-12-11 |  |
| **TC-02** | Stations and spots listed | Functional | Small loaded | 1. Option 4 | `Robot stations: STATION_L-4, …, STATION_L1.5` (8) and `Delivery spots: DELIVERY_L-4, …, DELIVERY_L1.5` (8) | 🟢 | 2026-12-11 |  |
| **TC-03** (AC2, AC7) | Optimal route, 5 stores | Functional | Small loaded | 1. `STATION_L0` 2. `S0018, S0020, S0030, S0040, S0045` 3. `DELIVERY_L0` | `Optimal route (24 stores or fewer: exact method)`, `Store order: S0018 -> S0020 -> S0045 -> S0040 -> S0030`, `Total distance: 648.31 m`, a computation time, the spaces and the points crossed | 🟢 | 2026-12-11 |  |
| **TC-04** (AC2, AC7) | Optimal route, 3 stores on another level | Functional | Small loaded | 1. `STATION_L-4` 2. `S0044, S0098, S0210` 3. `DELIVERY_L-3` | `Optimal route`, `Store order: S0098 -> S0044 -> S0210`, `Total distance: 654.44 m`, `Spaces crossed (162)`, `Points crossed (182)` | 🟢 | 2026-12-11 |  |
| **TC-05** (AC2, AC4) | K stores: still exact | Functional / Performance | Small loaded | 1. `STATION_L0` 2. the 24 stores 3. `DELIVERY_L0` | `Optimal route`, `Total distance: 805.28 m`, computation time about 10 to 15 s (12.2 s on the author's machine), never more than 30 s | 🟡 | 2026-12-12 | B1 (fixed), R1 |
| **TC-06** (AC2) | K + 2 stores: heuristic | Functional | Small loaded | 1. `STATION_L0` 2. the 26 stores 3. `DELIVERY_L0` | `Approximate route (more than 24 stores: heuristic)`, 26 stores in the order, `Total distance: 845.51 m`, time about 0.01 s | 🟢 | 2026-12-11 |  |
| **TC-07** (A5) | Repeated store | Functional | Small loaded | 1. `STATION_L0` 2. `S0018 S0018 S0020` 3. `DELIVERY_L0` | `Store order: S0018 -> S0020` (S0018 once), `Total distance: 423.52 m` | 🟢 | 2026-12-11 |  |
| **TC-08** (AC6) | Unknown store | Functional | Small loaded | 1. `STATION_L-4` 2. `S0044, S9999` 3. `DELIVERY_L-3` | `No route: The store S9999 is not in the reference graph (unknown, or in a part of the mall that cannot be reached).` | 🟢 | 2026-12-11 |  |
| **TC-09** (AC6) | Store in a part removed by USEI11 | Functional | Small loaded | 1. `STATION_L0` 2. `S0257` 3. `DELIVERY_L0` | `No route: The store S0257 is not in the reference graph …` (its main entrance is in a removed part: option 1 shows `locations: 9 of 1015` removed) | 🟢 | 2026-12-11 |  |
| **TC-10** | Not a store | Functional | Small loaded | 1. `STATION_L0` 2. `S0001` 3. `DELIVERY_L0` | `Error: S0001 is a corridor, not a store.` | 🟢 | 2026-12-11 |  |
| **TC-11** | Wrong station or spot | Functional | Small loaded | 1. Station `NOPE` 2. Option 4 again with station `DELIVERY_L0` 3. Option 4 again with spot `STATION_L0` | `Error: Unknown robot station: NOPE`; `Error: Unknown robot station: DELIVERY_L0`; `Error: Unknown delivery spot: STATION_L0` | 🟢 | 2026-12-11 |  |
| **TC-12** (A5) | No store | Functional | Small loaded | 1. `STATION_L0` 2. Enter (empty) 3. `DELIVERY_L0` | `Error: A sub-order has at least one store.` | 🟢 | 2026-12-11 |  |
| **TC-13** (D10) | Feature flag off | Functional | Run with `-Dfeature.deliveryRoute=false` | 1. Option 4 | `This feature is not available yet.` | 🟢 | 2026-12-11 |  |
| **TC-14** (AC1, AC5) | Route through the main entrances | Functional | TC-03 | 1. In `locations.csv` find the `vertex_id` of `MAIN_S0018`, `MAIN_S0020`, `MAIN_S0045`, `MAIN_S0040`, `MAIN_S0030` 2. Look for them in `Points crossed` | They appear in that order; the points start at the vertex of `STATION_L0` and end at the vertex of `DELIVERY_L0` | 🟢 | 2026-12-11 |  |
| **TC-15** (AC3, AC4) | Study of K | Performance | — | 1. Run `DeliveryRouteStudy` (setup) on at least one dataset | 10 sets for each number of stores; all `yes` up to 24 stores (max about 12 s); 25 stores `no: out of memory`; `K = 24`; the same as `doc/USEI13/k-study.md` (times may differ by machine) | 🟡 | 2026-12-11 | B1 |
| **TC-16** (AC1 to AC7) | Unit tests | Automated | — | 1. `mvn -B clean verify` | BUILD SUCCESS; the 30 USEI13 tests pass (12 + 12 + 6), none disabled | 🟢 | 2026-12-11 |  |
| **TC-17** (AC2) | Held-Karp | Code Review | — | 1. Read `StoreOrderSolver.optimal` and its tests | Dynamic programming over the subsets (bits of an `int`), table of 2^m · m, order rebuilt from the table; compared with trying every order on 40 random sets in `StoreOrderSolverTest` | 🟢 | 2026-12-11 |  |
| **TC-18** (AC2) | Heuristic | Code Review | — | 1. Read `StoreOrderSolver.heuristic` | Nearest neighbour, then 2-opt that never moves the station or the spot; result marked `optimal = false` | 🟢 | 2026-12-11 |  |
| **TC-19** (AC5, AC6) | Route and no route | Code Review | — | 1. Read `DeliveryRoutePlanner.plan` | Distances of the stops from the matrix of USEI12; exact up to K, heuristic above; one Dijkstra per leg on the reference graph; `RouteResult.none` with the reason | 🟢 | 2026-12-11 |  |
| **TC-20** | ESINF lesson classes | Code Review | — | 1. Read `DeliveryRoutePlanner` | The detailed graph is the `Graph`/`MapGraph` of the lessons (USEI11) | 🟢 | 2026-12-11 |  |
| **TC-21** | No rules in the UI | Code Review | — | 1. Read `DeliveryRouteUI` and the option 4 part of `PlanningConsoleUI` | Only reads, calls `DeliveryRoutePlanner` and prints | 🟢 | 2026-12-11 |  |
| **TC-22** (DoD) | Technical report and study | Documentation | — | 1. Read `readme.md` and `k-study.md` | Data structures and algorithms with their reasons, time complexity, assumptions and limitations; K study with Small, Medium and Large | 🟢 | 2026-12-11 |  |
| **TC-23** (NFR05) | Sequence diagram | Documentation | — | 1. Compare `sequence-diagram.svg` with the code | It matches option 4 | 🟢 | 2026-12-11 |  |

### Execution Log

* The cases were run with a script that types the answers into the Planning application (`printf ... | mvn -q -pl app-three exec:java ...`); the outputs were kept with the QA.
* **TC-01 to TC-04:** as expected. `Robot stations` and `Delivery spots`: 8 each. TC-03: `S0018 -> S0020 -> S0045 -> S0040 -> S0030`, `648.31 m`, 0.030 s. TC-04: `S0098 -> S0044 -> S0210`, `654.44 m`, `Spaces crossed (162)`, `Points crossed (182)`. Option 1 built the reduced graph in 5.3 s.
* **TC-05 (default heap, 2964 MB):** after the delivery spot is typed, the whole Planning application stops: `Failed to execute goal ... exec-maven-plugin ... An exception occurred while executing the Java class. Java heap space`, exit code 1. The loaded graph is lost and the menu does not come back. Same result in a second run.
* **TC-05 with `MAVEN_OPTS=-Xmx6g`:** `Optimal route`, `Total distance: 805.28 m` (as expected), `Computation time: 29.285 s` (the machine was using swap), back to the menu.
* **TC-05 re-test after the fix of B1 (`8104405`, 2026-12-12, default heap 2964 MB):** the application no longer stops. It shows `Approximate route (not enough memory for the exact method with 24 stores: heuristic; for the exact route start the application with more heap, e.g. -Xmx6g)`, the 24 stores in order, `Total distance: 805.28 m` (the same as the optimal route), `Computation time: 0.145 s`, and goes back to the menu; exit code 0, at most 280 MB of memory used. A route of 3 stores (`S0018, S0019, S0020`) right after still gives `Optimal route (24 stores or fewer: exact method)`, `430.24 m`. Full build again: BUILD SUCCESS.
* **TC-06:** `Approximate route`, 26 stores, `845.51 m`, 0.029 s. **TC-07:** `S0018 -> S0020`, `423.52 m`. **TC-08, TC-09:** the expected `No route: ...` messages. **TC-10, TC-11, TC-12:** the expected `Error: ...` messages. **TC-13:** `This feature is not available yet.`
* **TC-14:** in the points of TC-03 the main entrances are at positions 76 (`MAIN_S0018`, vertex 5472), 90 (`MAIN_S0020`, 5464), 125 (`MAIN_S0045`, 5495), 141 (`MAIN_S0040`, 5534) and 165 (`MAIN_S0030`, 5581), in that order; the points start at 5847 (`STATION_L0`) and end at 5848 (`DELIVERY_L0`).
* **TC-15 (Small, default heap):** all `yes` up to 23 stores (23 stores: average 14.2 s, max 19.8 s); 24 stores `no: out of memory`; **K (small) = 23** on this machine, not 24.
* **TC-16:** `mvn -B clean verify` BUILD SUCCESS; `StoreOrderSolverTest` 12, `DeliveryRoutePlannerTest` 12, `PlanningDeliveryRouteOptionTest` 6, all passing (shared-library 877 tests, app-three 56, 0 failures).
* **Code review:** `optimal` keeps one table of 2^m · m doubles indexed by the bits of an `int` and rebuilds the order from it; `heuristic` is nearest neighbour then 2-opt between positions 1 and n − 2 (station and spot never move), `optimal = false`; `plan` takes the distances from the matrix of USEI12, uses `optimal` when m ≤ min(K, 25) and `heuristic` above, one Dijkstra per leg on `navigation.referenceGraph()`, `RouteResult.none` with the reason; `DeliveryRouteUI` only reads, calls the planner and prints.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| B1 | **The application stops with `Java heap space` for 24 stores (TC-05).** `K = 24` is fixed in `DeliveryRoutePlanner`, but the Held-Karp table for 24 stores needs about 3 GB (2^24 · 24 doubles). With the default heap of the JVM on a machine with less than about 13 GB of RAM (here 11 GB, heap 2964 MB), `StoreOrderSolver.optimal` throws `OutOfMemoryError`, which nobody catches: the whole Planning application ends and the loaded graph is lost. AC4 asks for a K that the system can always solve. Suggested fix: before Held-Karp, compare the size of the table (2^m · m · 8 bytes) with `Runtime.getRuntime().maxMemory()` and use the heuristic when it does not fit (or choose K from the memory at start-up); and/or document the `-Xmx` needed to run the Planning application. | High | High | Fixed | `8104405` (Gonçalo Leite): the free heap is checked before Held-Karp and the heuristic is used when the table does not fit, with a message | 🟢 Pass (2026-12-12) |

**Remarks:**
* **R1 (low):** the exact method up to K = 24 depends on the memory. With the default heap of this machine (2964 MB), 24 stores use the heuristic (here with the same distance as the optimum, 805.28 m); with `-Xmx6g` they use the exact method. The message tells the user how to get the exact route. It is worth one line in the readme (how to start the Planning application with `-Xmx6g`).

**Known limitations (from the readme):**
* K = 24 is limited by the memory (4 GB heap), not by the 30 s: with 25 stores the table of Held-Karp needs 6.4 GB. On a machine with a smaller heap, K may be lower.
* The heuristic gives no guarantee: on average 1 % to 5 % longer than the optimum, up to 23 % in one set of the study.
* Some segments along the border of a corridor and a store are labelled with both spaces in the datasets, so the store can appear in `Spaces crossed` although the robot does not go into it.
* An unknown store id and a store of a part removed by USEI11 give the same "No route" message (TC-08, TC-09).
* The route length is in metres; the travel time of the robot is not computed.

---

## 🤖 Unit Tests

* **Related App:** JavaApp (`shared-library`, `app-three`)
* **Related Code:** `StoreOrderSolver`, `StoreOrder`, `DeliveryRoutePlanner`, `DeliveryRoute`, `RouteResult`, `DeliveryRouteUI`, `PlanningConsoleUI` (option 4)
* **Automated Tests:** `StoreOrderSolverTest` (12), `DeliveryRoutePlannerTest` (12), `PlanningDeliveryRouteOptionTest` (6)
* **Execution:** `mvn -B clean verify` (JDK 21)
* **Author result:** all the tests above passing (2026-12-10; full build 1068 tests, 0 failures)
* **QA result:** all 30 USEI13 tests pass (TC-16); full build: BUILD SUCCESS, 0 failures

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 23 of 23
* **Passed:** 21
* **Failed:** 0
* **Passed with remarks:** 2 (TC-05 after the fix of B1, TC-15)
* **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Store visited at its main entrance | 🟢 Pass | TC-14, TC-16 | |
| AC2 - Best route up to K stores | 🟡 Pass with remarks | TC-03 to TC-06, TC-17, TC-18 | B1 fixed: with 24 stores and a small heap the heuristic is used, with a message (R1) |
| AC3 - K measured with different store sets | 🟢 Pass | TC-15 | |
| AC4 - Value of K | 🟡 Pass with remarks | TC-05, TC-15 | K = 24 with a heap of about 4 GB; with less memory the system still answers at once with the heuristic (R1) |
| AC5 - Full route on the detailed graph | 🟢 Pass | TC-14, TC-16, TC-19 | |
| AC6 - No route | 🟢 Pass | TC-08, TC-09, TC-19 | |
| AC7 - Route result | 🟢 Pass | TC-03, TC-04 | |

### Code Review

* [ ] Javadoc on classes and public methods
* [x] Graphs of the ESINF lesson classes (TC-20)
* [x] No business rules in the UI (TC-21)
* [x] Feature flag works (TC-13)
* [x] Technical report and study of K complete (TC-22)
* [x] Diagram in SVG matches the code (NFR05, TC-23)
* [x] No failing tests in `main` (TC-16)

### Final QA Recommendation

> **Pass with remarks.** Every case passes. TC-05 failed on 2026-12-11 because a sub-order of 24 stores stopped the whole Planning application with `Java heap space` (bug B1). After the fix (`8104405`) the application checks the memory before Held-Karp and uses the heuristic with a clear message when the table does not fit; re-tested on 2026-12-12 with the default heap: no crash, 805.28 m, back to the menu. Remark R1: on a machine with a small heap the exact method stops at 23 stores; the readme should say how to start with `-Xmx6g`.

* [x] **QA Sign-off Approved**
* **Signed By:** Tiago Teixeira
* **Date:** 2026-12-12
