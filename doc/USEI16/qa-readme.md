# 🧪 QA & Test Documentation: [USEI16] Night cleaning route of one space for one robot

* **User Story Reference:** [USEI16: Night cleaning route](./readme.md) (issue #395, sub-issues #396 to #402; QA #403)
* **Author (DEV):** Carlos Pires
* **QA Lead / Owner:** Gonçalo Leite
* **Target Environment:** JDK 21; Maven; the Small, Medium and Large datasets in `JavaApp/data/esinf`. No database is needed.
* **Build / Release Version:** Sprint 3, `main` at `39ae03e`, tested on 2026-12-12 (macOS, JDK 21.0.12, 10 processors)
* **QA Status:** 🟢 **Pass with remarks** (17 of 17 test cases passed; 1 minor remark, no bug)

---

## 🎯 QA Strategy & Scope

### In-Scope
* Choice of the space and of the robot station (AC1).
* Nearest entrance by the shortest path from the station, and the same path back (AC2).
* Eulerian check of the map of the space, Eulerization with repeated segments and a closed tour from the entrance that goes through every segment of the space at least once (AC3).
* The reasons when no route exists (AC4, D7).
* The route on the console and in `output/usei16-cleaning-route.csv` (AC5, D9).
* Planning option 6 and its feature flag `feature.nightCleaning` (D10).
* The technical report and the empirical study (DoD §7.2.3.1 and §7.2.3.3).

### Out-of-Scope
* Reading the files and building the navigation graph and the map of each space (USEI11, verified in its own QA).
* Battery and time of the cleaning robot (readme, known limitations).

---

## 🛠️ Test Environment & Setup

* **Build and unit tests**, from the `JavaApp` folder, with JDK 21:
  ```bash
  mvn -B clean verify
  ```
* **Only the USEI16 tests:**
  ```bash
  mvn -B -pl shared-library test -Dtest='ShortestPathsTest,NearestEntranceTest,SpaceMeshTest,EulerizerTest,EulerCircuitTest,CleaningRoutePlannerTest,CleaningRouteCsvWriterTest'
  mvn -q -pl shared-library install -DskipTests
  mvn -B -pl app-three test -Dtest='CleaningRouteUITest,PlanningCleaningRouteOptionTest'
  ```
* **Run the Planning application**, from the `JavaApp` folder:
  ```bash
  mvn -q clean install -DskipTests
  mvn -q -pl app-three exec:java -Dexec.mainClass=com.example.appthree.PlanningMain
  ```
  Option **1** loads the navigation graph (dataset `1` Small, `2` Medium, `3` Large). Option **6** lists the spaces with segments and the robot stations by number (Enter goes back), prints the summary, saves the CSV and asks `Show the whole route? (y/n)`.
* **Feature flag off:** add `-Dfeature.nightCleaning=false` to the `exec:java` command.
* **Empirical study** (optional, about 1 minute):
  ```bash
  mvn -q test-compile
  java -cp shared-library/target/classes:shared-library/target/test-classes com.example.navigation.cleaning.CleaningRouteBenchmark data/esinf 10
  ```
  (On Windows, use `;` instead of `:` in the classpath.)

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

The expected values come from the readme (Small dataset unless said otherwise; station 1 is `STATION_L-4`).

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (D10) | Option 6 before loading | Functional | Application just started | 1. Option 6 | `Load the navigation graph first.` | 🟢 | 2026-12-12 |  |
| **TC-02** (AC1) | Spaces and stations listed | Functional | Option 1, dataset `1` | 1. Option 6 | 334 numbered spaces (`4. S0004 Galleria (corridor)`), then after a number 8 numbered stations (`1. STATION_L-4 ...`) | 🟢 | 2026-12-12 |  |
| **TC-03** (AC2, AC3) | Route of space 4 from station 1 | Functional | TC-02 | 1. `4` 2. `1` 3. `n` | `Nearest entrance: ENT_S0004_5733 at V5733, 135.68 m from the station`; `Cleaning: 480 segments, 1853.39 m (121 repeated, 253.35 m repeated)`; `Back to station: 30 segments, 135.68 m`; `Total: 540 segments, 2124.74 m`; `The full route was saved in output/usei16-cleaning-route.csv.` | 🟢 | 2026-12-12 | |
| **TC-04** (AC5) | Whole route | Functional | TC-02 | 1. `4` 2. `1` 3. `y` | Three blocks (`To the entrance:`, `Cleaning:`, `Back to the station:`), steps numbered 1 to 540; the cleaning block starts and ends at V5733; repeated steps end with `(repeated)` | 🟢 | 2026-12-12 |  |
| **TC-05** (AC5, D9) | CSV file | Functional | TC-03 | 1. Open `output/usei16-cleaning-route.csv` | Header `part;order;from;to;distance_m;space_ids;repeated`; 540 lines after the header; parts `out` (30), `cleaning` (480), `back` (30); 121 lines end with `true` | 🟢 | 2026-12-12 |  |
| **TC-06** (AC2) | Way back = way out reversed | Functional | TC-05 | 1. Compare the `out` and `back` lines | The `back` lines are the `out` lines in the opposite order, with `from` and `to` swapped | 🟢 | 2026-12-12 |  |
| **TC-07** (AC4) | Space without entrance | Functional | TC-02 | 1. Option 6 2. `149` 3. `1` | `The space S0149 has no entrance.`; no route printed | 🟢 | 2026-12-12 |  |
| **TC-08** | Invalid number and Enter | Functional | TC-02 | 1. Option 6 2. `999` 3. `abc` 4. Enter | `Invalid option! Choose a number from 1 to 334, or Enter to go back.` twice, then back to the menu | 🟢 | 2026-12-12 |  |
| **TC-09** (AC3) | Medium and Large | Functional / Performance | — | 1. Option 1, dataset `2`, option 6, space `3` (S0003), station `1` 2. Option 1, dataset `3`, option 6, space `268` (S0275), station `1` | Medium S0003: 3 172 cleaning steps (528 repeated); Large S0275: 14 555 cleaning steps (206 repeated); each route in about 1 s or less | 🟢 | 2026-12-12 |  |
| **TC-10** (D10) | Feature flag off | Functional | Run with `-Dfeature.nightCleaning=false` | 1. Option 6 | `This feature is not available yet.` | 🟢 | 2026-12-12 |  |
| **TC-11** (AC1 to AC5) | Unit tests | Automated | — | 1. `mvn -B clean verify` | The 64 USEI16 tests pass (6 + 9 + 6 + 6 + 6 + 13 + 4 in `shared-library`, 11 + 3 in `app-three`), none disabled | 🟢 | 2026-12-12 |  |
| **TC-12** (AC2, D1) | Own Dijkstra | Code Review | — | 1. Read `ShortestPaths` and `CleaningRoutePlanner.nearestEntrance` | `PriorityQueue` by distance; each vertex settled once; ties of entrances by vertex id, then location id; way back built by reversing the way out | 🟢 | 2026-12-12 |  |
| **TC-13** (AC3, D3, D5, D6) | Euler check, Eulerization and Hierholzer | Code Review | — | 1. Read `SpaceMesh`, `Eulerizer` and `EulerCircuit` | Connected ignoring vertices without segments and no odd vertex ⇔ Eulerian; odd vertices paired closest first, the path of each pair copied as *repeated*; Hierholzer with an explicit stack, each use walked once | 🟡 | 2026-12-12 | R1 (remark) |
| **TC-14** | ESINF lesson classes | Code Review | — | 1. Read the classes of `com.example.navigation.cleaning` | The graphs are `Graph`/`MapGraph` of the lessons | 🟢 | 2026-12-12 |  |
| **TC-15** | No rules in the UI | Code Review | — | 1. Read `CleaningRouteUI` and option 6 of `PlanningConsoleUI` | Only reads, calls `CleaningRoutePlanner` and `CleaningRouteCsvWriter`, and prints | 🟢 | 2026-12-12 |  |
| **TC-16** (DoD) | Technical report and empirical study | Documentation | — | 1. Read `readme.md` | Data structures and algorithms with their reasons, time complexity, assumptions and limitations; time and memory with Small, Medium and Large | 🟢 | 2026-12-12 |  |
| **TC-17** (NFR05) | Sequence diagram | Documentation | — | 1. Compare `sequence-diagram.svg` with the code | It matches option 6 | 🟢 | 2026-12-12 |  |

### Execution Log

* **TC-01:** `Option: Load the navigation graph first.`
* **TC-02:** 334 spaces, from `1.` to `334. S0345 Máquina a vapor de Paleão (area)`, with `4. S0004 Galleria (corridor)`; then 8 stations, from `1. STATION_L-4 (V5839, space S0295)` to `8. STATION_L1.5 (V5853, space S0259)`.
* **TC-03:** exactly the expected summary:
  ```
  Nearest entrance: ENT_S0004_5733 at V5733, 135.68 m from the station
  To the entrance: 30 segments, 135.68 m
  Cleaning:        480 segments, 1853.39 m (121 repeated, 253.35 m repeated)
  Back to station: 30 segments, 135.68 m
  Total:           540 segments, 2124.74 m
  The full route was saved in output/usei16-cleaning-route.csv.
  ```
* **TC-04:** three blocks; 540 steps numbered 1 to 540 with no gap; the cleaning block is steps 31 to 510, starts with `V5733 -> V914` and ends with `V914 -> V5733 ... (repeated)`; 121 lines end with `(repeated)`.
* **TC-05:** header as expected; 540 lines; `out` 30, `cleaning` 480, `back` 30; 121 lines end with `true`.
* **TC-06:** the `back` lines, read backwards with `from` and `to` swapped, are equal to the `out` lines (`diff` empty).
* **TC-07:** `The space S0149 has no entrance.`, no route.
* **TC-08:** `999` and `abc` each give `Invalid option! Choose a number from 1 to 334, or Enter to go back.`; Enter goes back to the Planning menu.
* **TC-09:** Medium S0003: `Cleaning: 3172 segments, 9991.33 m (528 repeated, 1053.65 m repeated)`, total 3200 segments, 10085.42 m. Large S0275: `Cleaning: 14555 segments, 32198.60 m (206 repeated, 344.95 m repeated)`, total 14675 segments, 32452.81 m. The benchmark on this machine gives 185.3 ms (Medium S0003) and 313.6 ms (Large S0275) per route; the slowest space of Large takes 1.1 s. (Loading the Large dataset with option 1 takes about 90 s; that is USEI11, out of scope.)
* **TC-10:** `Option: This feature is not available yet.`
* **TC-11:** `mvn -B clean verify`: BUILD SUCCESS. USEI16 tests: `ShortestPathsTest` 6, `NearestEntranceTest` 9, `SpaceMeshTest` 6, `EulerizerTest` 6, `EulerCircuitTest` 6, `CleaningRoutePlannerTest` 13, `CleaningRouteCsvWriterTest` 4, `CleaningRouteUITest` 11, `PlanningCleaningRouteOptionTest` 3 = **64, 0 failures**, no `@Disabled`.
* **TC-12 to TC-15:** see the Code Review section. `ShortestPaths`: `PriorityQueue` by distance then vertex id, a `done` set so each vertex is settled once; `nearestEntrance` breaks ties by vertex id, then location id; the way back is built by `reversed(wayOut)`. `Eulerizer`: one Dijkstra inside the mesh per odd vertex, pairs sorted by distance, closest first, path copied as repeated. `EulerCircuit`: Hierholzer with an explicit `ArrayDeque` stack, `walked[]` so each use is taken once. Graphs are the lesson `Graph`/`MapGraph`. `CleaningRouteUI` only reads, calls the planner and the writer, and prints.
* **TC-16:** the readme has the data structures, the algorithms with their reasons, the time complexity, the assumptions, the limitations and the empirical study with the three datasets. The benchmark on this machine gives the same spaces, segments, odd vertices, tour steps, repeated steps and total lengths as the readme; the times are lower (faster machine) and the ns columns stay flat across datasets, as the readme says.
* **TC-17:** the diagram follows option 6 call by call (`run`, `internalMapOf` for the list, `plan`, `nearestEntrance` with `ShortestPaths`, `isConnected`, `eulerize`, `EulerCircuit.from`, `CleaningRouteCsvWriter.write`).

**Extra test by the QA (all spaces × all stations).** A small program outside the repository called `CleaningRoutePlanner.plan` for every space with segments from each of the 8 stations, in the three datasets, and checked each route: the steps chain from the station back to the station; each step matches its segment; the way out ends at the entrance; the tour starts and ends at the entrance; the tour uses only segments of the space; every segment of the space is in the tour; the steps not marked repeated are exactly the segments of the space.

| Dataset | Plans | Correct routes | No route (reason) | Wrong routes | Other exceptions |
| :--- | ---: | ---: | :--- | ---: | ---: |
| Small | 2 672 | 2 640 | 32 (4 spaces × 8 stations: *has no entrance*) | 0 | 0 |
| Medium | 2 672 | 2 640 | 32 (*has no entrance*) | 0 | 0 |
| Large | 2 672 | 2 640 | 32 (*has no entrance*) | 0 | 0 |

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| R1 | **Remark, not a bug.** D3 says the connectivity BFS starts at the entrance, but `SpaceMesh.isConnected()` starts at the first vertex with segments, and `plan` never checks that the chosen entrance is a vertex of the mesh. If an entrance vertex had no segment of its space, `EulerCircuit.from` would throw `IllegalArgumentException` (`vertex … has no segments`), which `CleaningRouteUI` does not catch, so the application would stop. It never happens in the three datasets (7 920 plans, 0 such errors). Suggested: in `plan`, if the entrance vertex has no segment in the mesh, throw `NoCleaningRouteException` with a message, and add a unit test. | Low | Low | Open (for Carlos Pires to decide) | — | — |

**Known limitations (from the readme):**
* The pairing of the odd vertices is greedy: the repeated length is small but not always the minimum (Chinese Postman problem).
* A space whose map has separate parts cannot be cleaned in one tour.
* Spaces with many odd vertices are the slowest (up to about 3 s for one space of the Large dataset).

---

## 🤖 Unit Tests

* **Related App:** JavaApp (`shared-library`, `app-three`)
* **Related Code:** `ShortestPaths`, `EntranceAccess`, `SpaceMesh`, `EdgeUse`, `Eulerizer`, `EulerCircuit`, `RouteStep`, `CleaningRoute`, `CleaningRoutePlanner`, `NoCleaningRouteException`, `CleaningRouteCsvWriter`, `CleaningRouteUI`, `PlanningConsoleUI` (option 6)
* **Automated Tests:** `ShortestPathsTest` (6), `NearestEntranceTest` (9), `SpaceMeshTest` (6), `EulerizerTest` (6), `EulerCircuitTest` (6), `CleaningRoutePlannerTest` (13), `CleaningRouteCsvWriterTest` (4), `CleaningRouteUITest` (11), `PlanningCleaningRouteOptionTest` (3)
* **Execution:** `mvn -B clean verify` (JDK 21)
* **Author result:** all the tests above passing
* **QA result:** 64 of 64 passing, 0 disabled (`mvn -B clean verify`, 2026-12-12)

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 17 of 17
* **Passed:** 17 (TC-13 with remark R1)
* **Failed:** 0
* **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Space and station | 🟢 Pass | TC-02, TC-08, TC-11 | Chosen by number; wrong input asks again; Enter goes back. |
| AC2 - Nearest entrance, same way back | 🟢 Pass | TC-03, TC-06, TC-11, TC-12 | The way back is the way out reversed in all 7 920 routes. |
| AC3 - Every path of the space | 🟢 Pass | TC-03, TC-04, TC-09, TC-13 | Every segment of the space in the closed tour, in every route of the three datasets. Remark R1. |
| AC4 - No route | 🟢 Pass | TC-07, TC-11 | Only *has no entrance* appears with the datasets; the other reasons are covered by the unit tests. |
| AC5 - Route shown | 🟢 Pass | TC-04, TC-05 | Console and CSV agree (540 steps). |

### Code Review

* [x] Javadoc on classes and public methods (only the compact constructors of the records, the message constants of `CleaningRoutePlanner`, which have one comment for the group, and two one-line constructors have none)
* [x] Graph built with the ESINF lesson classes (TC-14)
* [x] No business rules in the UI (TC-15)
* [x] Feature flag works (TC-10)
* [x] Technical report and empirical study complete (TC-16)
* [x] Sequence diagram matches the code (TC-17)

### Final QA Recommendation

> **Pass with remarks.** The five acceptance criteria are met: the 17 test cases pass, the 64 unit tests pass, and every one of the 7 920 routes planned with the three datasets is a correct closed cleaning route. Remark R1 is a missing guard that the datasets never trigger; it does not block the story.

* [x] **QA Sign-off Approved**
* **Signed By:** Gonçalo Leite
* **Date:** 2026-12-12
