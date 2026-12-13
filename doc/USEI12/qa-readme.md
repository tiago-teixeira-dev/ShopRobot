# 🧪 QA & Test Documentation: [USEI12] Reduced navigation graph and shortest-path distance matrix

* **User Story Reference:** [USEI12: Reduced navigation graph and shortest-path distance matrix](./readme.md) (issue #362, sub-issues #363 to #369; QA #370)
* **Author (DEV):** Gonçalo Leite
* **QA Lead / Owner:** João Teixeira
* **Target Environment:** JDK 21; Maven; the Small, Medium and Large datasets in `JavaApp/data/esinf`. No database is needed.
* **Build / Release Version:** Sprint 3, `main` at `3ef42fa`, tested on 2026-12-12 with JDK 21, `DB_URL` empty
* **QA Status:** 🟢 **PASS WITH REMARKS** (2026-12-13). AC1 to AC8 checked with the Small, Medium and Large datasets and the 21 unit tests; the Large build took longer than the readme says (QA-R1); the diagram (TC-23) was not reviewed.

---

## 🎯 QA Strategy & Scope

### In-Scope
* Relevant vertices: locations, vertices of two or more spaces and ends of vertical edges, only in the reference graph (AC2, forum 02/12 and d=8240).
* Reduced graph with only the relevant vertices, undirected, each link a real path of the detailed graph with its length (AC1, AC4).
* Same connections and shortest distances as the detailed graph (AC3), also on a disconnected graph (forum d=8232).
* Built with bounded searches, not from all the distances (AC5).
* Distance matrix between every pair of relevant vertices (AC6).
* Built once when the network is loaded and kept until another load (AC7).
* Sizes of both graphs and vertex reduction (AC8), with the edges counted as links (forum d=8168).
* Planning option 3 and its feature flag `feature.reducedGraph` (D9).
* The technical report and the empirical study (DoD §7.2.3.1 and §7.2.3.3).

### Out-of-Scope
* Reading the files and building the detailed graph (USEI11, verified in its own QA).
* The delivery routes that use the matrix (USEI13).
* Geometric check of the lengths of `edges.csv` (forum d=8345: used as given).

---

## 🛠️ Test Environment & Setup

* **Build and unit tests**, from the `JavaApp` folder, with JDK 21:
  ```bash
  mvn -B clean verify
  ```
* **Only the USEI12 tests:**
  ```bash
  mvn -B -pl shared-library test -Dtest='NavigationReducerTest,RelevantVerticesTest'
  mvn -q -pl shared-library install -DskipTests
  mvn -B -pl app-three test -Dtest='PlanningReducedGraphOptionTest'
  ```
* **Run the Planning application**, from the `JavaApp` folder:
  ```bash
  mvn -q clean install -DskipTests
  mvn -q -pl app-three exec:java -Dexec.mainClass=com.example.appthree.PlanningMain
  ```
  Option **1 - Load the navigation graph** (dataset `1` Small, `2` Medium, `3` Large) builds the reduced graph at the end. Option **3 - Reduced graph and distance matrix** shows the sizes, then asks for two location ids (column `location_id` of `locations.csv`, for example `STATION_L-4`); Enter goes back to the menu.
* **Feature flag off:** add `-Dfeature.reducedGraph=false` to the `exec:java` command.
* **Empirical study** (optional, about 2 minutes with Large):
  ```bash
  mvn -q test-compile
  java -cp shared-library/target/classes:shared-library/target/test-classes com.example.navigation.reduced.NavigationReducerStudy data/esinf 3
  ```
  (On Windows, use `;` instead of `:` in the classpath.)

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

The expected values below were seen by the author with the Small dataset on 2026-12-07.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** | Option 3 before loading | Functional | Application just started | 1. Option 3 | `Load the navigation graph first.` | 🟢 | 2026-12-12 |  |
| **TC-02** (AC7) | Built when the network is loaded | Functional | — | 1. Option 1, dataset `1` | After the USEI11 summary: `Building the reduced graph and the distance matrix (about 1.5 minutes for the Large dataset)...` and `Reduced graph ready in X s.` (a few seconds) | 🟢 | 2026-12-12 |  |
| **TC-03** (AC1, AC8) | Sizes of both graphs | Functional | TC-02 | 1. Option 3 | `Detailed graph: 5360 vertices, 13453 edges`, `Reduced graph: 2653 vertices, 25019 edges`, `Vertex reduction: 50.50%`; the detailed sizes are those of the reference graph of option 1 | 🟢 | 2026-12-12 |  |
| **TC-04** (AC6) | Distance between two locations | Functional | TC-03 | 1. `STATION_L-4` 2. `DELIVERY_L-3` | `Shortest distance from STATION_L-4 to DELIVERY_L-3: 136.73 m` | 🟢 | 2026-12-12 |  |
| **TC-05** (AC1, AC6) | Same distance both ways | Functional | TC-03 | 1. `DELIVERY_L-3` 2. `STATION_L-4` | `136.73 m`, the same as TC-04 | 🟢 | 2026-12-12 |  |
| **TC-06** (AC6) | Distances between levels | Functional | TC-03 | 1. `STATION_L-3` → `STATION_L-4` 2. `STATION_L0` → `STATION_L-4` 3. `STATION_L-4` → `STATION_L1.5` | `35.54 m`, `426.67 m`, `231.37 m` (they go through vertical edges, AC2) | 🟢 | 2026-12-12 |  |
| **TC-07** | Same location twice | Functional | TC-03 | 1. `STATION_L-4` 2. `STATION_L-4` | `Shortest distance from STATION_L-4 to STATION_L-4: 0.00 m` | 🟢 | 2026-12-12 |  |
| **TC-08** | Unknown location | Functional | TC-03 | 1. `NOPE` | `Unknown location: NOPE`, then the question again | 🟢 | 2026-12-12 |  |
| **TC-09** (AC2, D1) | Location outside the reference graph | Functional | TC-03 | 1. `STATION_L1.25` 2. `STATION_L2` | `Unknown location: …` for both (they are in small parts that USEI11 removed, `locations: 9 of 1015` in option 1) | 🟢 | 2026-12-12 |  |
| **TC-10** | Back to the menu | Functional | TC-03 | 1. Enter on the first question | The Planning menu again | 🟢 | 2026-12-12 |  |
| **TC-11** (AC7) | Kept while the network does not change | Functional | TC-02 | 1. Option 3, Enter 2. Option 3 again | The sizes at once, with no new "Building..." message | 🟢 | 2026-12-12 |  |
| **TC-12** (AC7) | New network, new reduced graph | Functional | TC-11 | 1. Option 1, dataset `2` (Medium) 2. Option 3 | "Building..." again; `Detailed graph: 10179 vertices, 27474 edges`, `Reduced graph: 4021 vertices, 83550 edges`, vertex reduction about 60.5 % | 🟢 | 2026-12-12 |  |
| **TC-13** (AC7, AC8) | Large dataset | Functional / Performance | — | 1. Option 1, dataset `3` 2. Option 3 | Ready in about 1.5 minutes (depends on the machine); `Detailed graph: 36377 vertices, 104897 edges`, `Reduced graph: 10189 vertices, 454293 edges`, vertex reduction about 72.0 % | 🟡 | 2026-12-13 | QA-R1 |
| **TC-14** (D9) | Feature flag off | Functional | Run with `-Dfeature.reducedGraph=false` | 1. Option 1, dataset `1` 2. Option 3 | No "Building..." message; option 3 says `This feature is not available yet.` | 🟢 | 2026-12-12 |  |
| **TC-15** (AC1 to AC8) | Unit tests | Automated | — | 1. `mvn -B clean verify` | BUILD SUCCESS; the 21 USEI12 tests pass (11 + 4 + 6), none disabled | 🟢 | 2026-12-12 |  |
| **TC-16** (AC4, AC5) | Bounded search | Code Review | — | 1. Read `NavigationReducer.linksFrom` | A Dijkstra from one relevant vertex that adds a link when it takes another relevant vertex out of the queue and does **not** expand it; the link keeps the path and its length | 🟢 | 2026-12-12 |  |
| **TC-17** (AC2) | Relevant vertices as in the forum | Code Review | — | 1. Read `NavigationReducer.relevantVertices` and `RelevantVerticesTest` | Locations ∪ vertices of 2 or more spaces ∪ ends of `BETWEEN_LEVELS` edges, only in the reference graph; a vertex of one space at the end of a horizontal segment between spaces is not relevant | 🟢 | 2026-12-13 |  |
| **TC-18** (AC6) | Distance matrix | Code Review | — | 1. Read `distanceMatrix` and `ReducedNavigationGraph` | One Dijkstra per row on adjacency arrays; half matrix `double[n(n−1)/2]`; `distance` gives 0, the cell, or infinity, and refuses a vertex outside the reduced graph | 🟢 | 2026-12-13 |  |
| **TC-19** (AC3) | Disconnected graph | Code Review | — | 1. Read the tests `givenDisconnectedRelevantVertices_*` | No link between separate parts; infinite distance (forum d=8232) | 🟢 | 2026-12-13 |  |
| **TC-20** | ESINF lesson classes | Code Review | — | 1. Read `NavigationReducer` | The detailed and the reduced graphs are `Graph`/`MapGraph` of the lessons | 🟢 | 2026-12-12 |  |
| **TC-21** | No rules in the UI | Code Review | — | 1. Read `ReducedGraphUI` and the option 3 part of `PlanningConsoleUI` | Only reads, calls `ReducedNavigationGraph` and prints | 🟢 | 2026-12-12 |  |
| **TC-22** (DoD) | Technical report and empirical study | Documentation | — | 1. Read `readme.md` and `empirical-study.md` | Data structures and algorithms with their reasons, time complexity, assumptions and limitations; time and memory with Small, Medium and Large | 🟢 | 2026-12-13 |  |
| **TC-23** (NFR05) | Sequence diagram | Documentation | — | 1. Compare `sequence-diagram.svg` with the code | It matches options 1 and 3 | ⏳ | — |  |

### Execution Log

* **TC-01:** `printf '3\n0\n' | mvn -q -pl app-three exec:java -Dexec.mainClass=com.example.appthree.PlanningMain` → `Option: Load the navigation graph first.` (with input piped from PowerShell the first line carries a BOM and the answer is `Invalid option!`; not a defect of the US).
* **TC-02:** option 1, dataset 1: `Building the reduced graph and the distance matrix (about 1.5 minutes for the Large dataset)...` / `Reduced graph ready in 3.6 s.`
* **TC-03:** `Detailed graph: 5360 vertices, 13453 edges` / `Reduced graph: 2653 vertices, 25019 edges` / `Vertex reduction: 50.50%`
* **TC-04 to TC-07:** `Shortest distance from STATION_L-4 to DELIVERY_L-3: 136.73 m`; `DELIVERY_L-3 to STATION_L-4: 136.73 m`; `STATION_L-3 to STATION_L-4: 35.54 m`; `STATION_L0 to STATION_L-4: 426.67 m`; `STATION_L-4 to STATION_L1.5: 231.37 m`; `STATION_L-4 to STATION_L-4: 0.00 m`.
* **TC-08, TC-09:** `Unknown location: NOPE`, `Unknown location: STATION_L1.25`, `Unknown location: STATION_L2`, each followed by the question again.
* **TC-10, TC-11:** Enter → Planning menu; option 3 again shows the same sizes at once, only one "Building..." line in the whole run.
* **TC-12:** option 1, dataset 2: `Reduced graph ready in 13.7 s.`, `Detailed graph: 10179 vertices, 27474 edges`, `Reduced graph: 4021 vertices, 83550 edges`, `Vertex reduction: 60.50%`.
* **TC-13:** option 1, dataset 3, then option 3: `Reduced graph ready in 299.4 s.`, `Detailed graph: 36377 vertices, 104897 edges`, `Reduced graph: 10189 vertices, 454293 edges`, `Vertex reduction: 71.99%`. Sizes as expected; the time is about 5 minutes on the QA PC (with a VM and Docker running at the same time), not "about 1.5 minutes" as the message and the empirical study (89.2 s) say (QA-R1).
* **TC-14:** `-Dfeature.reducedGraph=false`: no "Building..." after loading; option 3 → `This feature is not available yet.`
* **TC-15:** `mvn -B clean verify` (JDK 21, `DB_URL` empty): BUILD SUCCESS; `shared-library` 881 tests, `app-one` 69, `app-two` 176 (1 skipped), `app-three` 56; 0 failures. `NavigationReducerTest` 11, `RelevantVerticesTest` 4, `PlanningReducedGraphOptionTest` 6 = 21, none skipped.
* **TC-16:** `NavigationReducer.linksFrom` (`shared-library/.../reduced/NavigationReducer.java:254-272`): Dijkstra with a `PriorityQueue` from one relevant vertex; `continue` without expanding when a relevant vertex is taken out of the queue (bounded search).
* **TC-20:** the detailed and the reduced graphs are `Graph`/`MapGraph` of the lessons (`NavigationReducer.java:5`, `:133`).
* **TC-21:** `ReducedGraphUI` only reads the ids, calls the reduced graph and prints.
* **TC-17:** `NavigationReducer.relevantVertices` (`NavigationReducer.java:65-80`): locations, vertices in more than one space (`spacesOfVertex`, `spaces > 1`) and both ends of `BETWEEN_LEVELS` edges, only if `reference.validVertex`.
* **TC-18:** `distanceMatrix` (`:181-205`): one Dijkstra per row, half matrix `double[n(n−1)/2]`, `POSITIVE_INFINITY` when not reached.
* **TC-19:** `givenDisconnectedRelevantVertices_whenReduced_thenNoLinkBetweenThem` and `..._thenInfiniteDistance` (`NavigationReducerTest.java:143`, `:208`) pass in TC-15.
* **TC-22:** `empirical-study.md` has time and memory for Small, Medium and Large and the conclusions; `readme.md` has the technical report.
* **TC-23:** ⏳ not reviewed in this pass.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| | | | | | | |

**Known limitations (from the readme):**
* The reduced graph has more edges than the detailed one (25 019 against 13 453 in Small): most relevant vertices are shared vertices on the borders between spaces, as the forum asked.
* Large takes about 1.5 minutes and about 555 MB (graph and matrix) when the network is loaded.
* A location of a part removed by USEI11 shows `Unknown location` (TC-09), not a "not in the reference graph" message.

---

## 🤖 Unit Tests

* **Related App:** JavaApp (`shared-library`, `app-three`)
* **Related Code:** `NavigationReducer`, `ReducedNavigationGraph`, `ReducedEdge`, `ReductionReport`, `ReducedGraphUI`, `PlanningConsoleUI` (options 1 and 3)
* **Automated Tests:** `NavigationReducerTest` (11), `RelevantVerticesTest` (4), `PlanningReducedGraphOptionTest` (6)
* **Execution:** `mvn -B clean verify` (JDK 21)
* **Author result:** all the tests above passing (2026-12-07; full build 1027 tests, 0 failures)
* **QA result:** 21/21 pass (TC-15)

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 22 of 23
* **Passed:** 21 (+1 with a remark, TC-13)
* **Failed:** 0
* **Blocked:** 1 (TC-23 not reviewed)

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Reduced graph | 🟢 | TC-03, TC-05, TC-15 | |
| AC2 - Relevant points | 🟢 | TC-06, TC-09, TC-17 | |
| AC3 - Same connections and distances | 🟢 (unit tests) | TC-15, TC-19 | |
| AC4 - Each link is a real path | 🟢 | TC-15, TC-16 | |
| AC5 - No shortcut through all distances | 🟢 | TC-15, TC-16 | |
| AC6 - Distance matrix | 🟢 | TC-04 to TC-07, TC-18 | |
| AC7 - Kept in memory | 🟢 | TC-02, TC-11, TC-12 | |
| AC8 - Sizes reported | 🟢 | TC-03, TC-12, TC-13 | Large slower than stated (QA-R1) |

### Code Review

* [ ] Javadoc on classes and public methods
* [x] Graphs built with the ESINF lesson classes (TC-20)
* [x] No business rules in the UI (TC-21)
* [x] Feature flag works (TC-14)
* [x] Technical report and empirical study complete (TC-22)
* [ ] Diagram in SVG matches the code (NFR05, TC-23)
* [x] No failing tests in `main` (TC-15)

### Final QA Recommendation

> AC1 to AC8 are met with the Small, Medium and Large datasets and the 21 unit tests; the values match the expected ones of the author. Verdict: 🟢 PASS WITH REMARKS. QA-R1: the Large build took 299.4 s on the QA PC, while the message and the empirical study say about 1.5 minutes (machine-dependent; worth saying so in the message). TC-23 (diagram) left for the group review. No defect found.

* [x] **QA Sign-off Approved**
* **Signed By:** João Teixeira
* **Date:** 2026-12-13
