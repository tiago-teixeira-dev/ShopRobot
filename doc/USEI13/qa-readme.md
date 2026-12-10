# 🧪 QA & Test Documentation: [USEI13] Individual delivery route optimization

* **User Story Reference:** [USEI13: Individual delivery route optimization](./readme.md) (issue #371, sub-issues #372 to #378; QA #379)
* **Author (DEV):** Gonçalo Leite
* **QA Lead / Owner:** Tiago Teixeira
* **Target Environment:** JDK 21; Maven; the Small, Medium and Large datasets in `JavaApp/data/esinf`. No database is needed.
* **Build / Release Version:** Sprint 3, `main` at `________`, tested on ____-__-__
* **QA Status:** ⏳ **To run**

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
| **TC-01** | Option 4 before loading | Functional | Application just started | 1. Option 4 | `Load the navigation graph first.` | ⏳ | | |
| **TC-02** | Stations and spots listed | Functional | Small loaded | 1. Option 4 | `Robot stations: STATION_L-4, …, STATION_L1.5` (8) and `Delivery spots: DELIVERY_L-4, …, DELIVERY_L1.5` (8) | ⏳ | | |
| **TC-03** (AC2, AC7) | Optimal route, 5 stores | Functional | Small loaded | 1. `STATION_L0` 2. `S0018, S0020, S0030, S0040, S0045` 3. `DELIVERY_L0` | `Optimal route (24 stores or fewer: exact method)`, `Store order: S0018 -> S0020 -> S0045 -> S0040 -> S0030`, `Total distance: 648.31 m`, a computation time, the spaces and the points crossed | ⏳ | | |
| **TC-04** (AC2, AC7) | Optimal route, 3 stores on another level | Functional | Small loaded | 1. `STATION_L-4` 2. `S0044, S0098, S0210` 3. `DELIVERY_L-3` | `Optimal route`, `Store order: S0098 -> S0044 -> S0210`, `Total distance: 654.44 m`, `Spaces crossed (162)`, `Points crossed (182)` | ⏳ | | |
| **TC-05** (AC2, AC4) | K stores: still exact | Functional / Performance | Small loaded | 1. `STATION_L0` 2. the 24 stores 3. `DELIVERY_L0` | `Optimal route`, `Total distance: 805.28 m`, computation time about 10 to 15 s (12.2 s on the author's machine), never more than 30 s | ⏳ | | |
| **TC-06** (AC2) | K + 2 stores: heuristic | Functional | Small loaded | 1. `STATION_L0` 2. the 26 stores 3. `DELIVERY_L0` | `Approximate route (more than 24 stores: heuristic)`, 26 stores in the order, `Total distance: 845.51 m`, time about 0.01 s | ⏳ | | |
| **TC-07** (A5) | Repeated store | Functional | Small loaded | 1. `STATION_L0` 2. `S0018 S0018 S0020` 3. `DELIVERY_L0` | `Store order: S0018 -> S0020` (S0018 once), `Total distance: 423.52 m` | ⏳ | | |
| **TC-08** (AC6) | Unknown store | Functional | Small loaded | 1. `STATION_L-4` 2. `S0044, S9999` 3. `DELIVERY_L-3` | `No route: The store S9999 is not in the reference graph (unknown, or in a part of the mall that cannot be reached).` | ⏳ | | |
| **TC-09** (AC6) | Store in a part removed by USEI11 | Functional | Small loaded | 1. `STATION_L0` 2. `S0257` 3. `DELIVERY_L0` | `No route: The store S0257 is not in the reference graph …` (its main entrance is in a removed part: option 1 shows `locations: 9 of 1015` removed) | ⏳ | | |
| **TC-10** | Not a store | Functional | Small loaded | 1. `STATION_L0` 2. `S0001` 3. `DELIVERY_L0` | `Error: S0001 is a corridor, not a store.` | ⏳ | | |
| **TC-11** | Wrong station or spot | Functional | Small loaded | 1. Station `NOPE` 2. Option 4 again with station `DELIVERY_L0` 3. Option 4 again with spot `STATION_L0` | `Error: Unknown robot station: NOPE`; `Error: Unknown robot station: DELIVERY_L0`; `Error: Unknown delivery spot: STATION_L0` | ⏳ | | |
| **TC-12** (A5) | No store | Functional | Small loaded | 1. `STATION_L0` 2. Enter (empty) 3. `DELIVERY_L0` | `Error: A sub-order has at least one store.` | ⏳ | | |
| **TC-13** (D10) | Feature flag off | Functional | Run with `-Dfeature.deliveryRoute=false` | 1. Option 4 | `This feature is not available yet.` | ⏳ | | |
| **TC-14** (AC1, AC5) | Route through the main entrances | Functional | TC-03 | 1. In `locations.csv` find the `vertex_id` of `MAIN_S0018`, `MAIN_S0020`, `MAIN_S0045`, `MAIN_S0040`, `MAIN_S0030` 2. Look for them in `Points crossed` | They appear in that order; the points start at the vertex of `STATION_L0` and end at the vertex of `DELIVERY_L0` | ⏳ | | |
| **TC-15** (AC3, AC4) | Study of K | Performance | — | 1. Run `DeliveryRouteStudy` (setup) on at least one dataset | 10 sets for each number of stores; all `yes` up to 24 stores (max about 12 s); 25 stores `no: out of memory`; `K = 24`; the same as `doc/USEI13/k-study.md` (times may differ by machine) | ⏳ | | |
| **TC-16** (AC1 to AC7) | Unit tests | Automated | — | 1. `mvn -B clean verify` | BUILD SUCCESS; the 30 USEI13 tests pass (12 + 12 + 6), none disabled | ⏳ | | |
| **TC-17** (AC2) | Held-Karp | Code Review | — | 1. Read `StoreOrderSolver.optimal` and its tests | Dynamic programming over the subsets (bits of an `int`), table of 2^m · m, order rebuilt from the table; compared with trying every order on 40 random sets in `StoreOrderSolverTest` | ⏳ | | |
| **TC-18** (AC2) | Heuristic | Code Review | — | 1. Read `StoreOrderSolver.heuristic` | Nearest neighbour, then 2-opt that never moves the station or the spot; result marked `optimal = false` | ⏳ | | |
| **TC-19** (AC5, AC6) | Route and no route | Code Review | — | 1. Read `DeliveryRoutePlanner.plan` | Distances of the stops from the matrix of USEI12; exact up to K, heuristic above; one Dijkstra per leg on the reference graph; `RouteResult.none` with the reason | ⏳ | | |
| **TC-20** | ESINF lesson classes | Code Review | — | 1. Read `DeliveryRoutePlanner` | The detailed graph is the `Graph`/`MapGraph` of the lessons (USEI11) | ⏳ | | |
| **TC-21** | No rules in the UI | Code Review | — | 1. Read `DeliveryRouteUI` and the option 4 part of `PlanningConsoleUI` | Only reads, calls `DeliveryRoutePlanner` and prints | ⏳ | | |
| **TC-22** (DoD) | Technical report and study | Documentation | — | 1. Read `readme.md` and `k-study.md` | Data structures and algorithms with their reasons, time complexity, assumptions and limitations; K study with Small, Medium and Large | ⏳ | | |
| **TC-23** (NFR05) | Sequence diagram | Documentation | — | 1. Compare `sequence-diagram.svg` with the code | It matches option 4 | ⏳ | | |

### Execution Log

* _To fill by the QA: outputs seen, test counts, time of TC-05 on the QA machine, K found in TC-15, anything different from the expected results._

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| | | | | | | |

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
* **QA result:** _to fill (see TC-16)_

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** __ of 23
* **Passed:** __
* **Failed:** __
* **Blocked:** __

**Verdict per acceptance criterion** (to fill)

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Store visited at its main entrance | | TC-14, TC-16 | |
| AC2 - Best route up to K stores | | TC-03 to TC-06, TC-17, TC-18 | |
| AC3 - K measured with different store sets | | TC-15 | |
| AC4 - Value of K | | TC-05, TC-15 | |
| AC5 - Full route on the detailed graph | | TC-14, TC-16, TC-19 | |
| AC6 - No route | | TC-08, TC-09, TC-19 | |
| AC7 - Route result | | TC-03, TC-04 | |

### Code Review

* [ ] Javadoc on classes and public methods
* [ ] Graphs of the ESINF lesson classes (TC-20)
* [ ] No business rules in the UI (TC-21)
* [ ] Feature flag works (TC-13)
* [ ] Technical report and study of K complete (TC-22)
* [ ] Diagram in SVG matches the code (NFR05, TC-23)
* [ ] No failing tests in `main` (TC-16)

### Final QA Recommendation

> _To fill by the QA._

* [ ] **QA Sign-off Approved**
* **Signed By:**
* **Date:**
