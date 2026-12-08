# 🧪 QA & Test Documentation: [USEI14] Cable infrastructure: minimum set of walkable segments that connects the mall

* **User Story Reference:** [USEI14: Cable infrastructure](./readme.md) (issue #380, sub-issues #381 to #385; QA #386)
* **Author (DEV):** Carlos Pires
* **QA Lead / Owner:** Gonçalo Leite
* **Target Environment:** JDK 21; Maven; the Small, Medium and Large datasets in `JavaApp/data/esinf`. No database is needed.
* **Build / Release Version:** Sprint 3, `main` at `________`, tested on ____-__-__
* **QA Status:** ⏳ **To run**

---

## 🎯 QA Strategy & Scope

### In-Scope
* Plan made on the detailed navigation graph of USEI11 (AC1).
* Existing segments that keep every part connected with the least total length: minimum spanning forest with Kruskal and Union-Find (AC2).
* One minimum set per part and the number of parts, with the original graph (AC3).
* Chosen segments and total length in metres, on the console and in `output/usei14-cable-plan.csv` (AC4).
* Choice of graph: reference (default, forum) or original (A1).
* Planning option 2 and its feature flag `feature.cablePlan` (D8).
* The technical report and the empirical study (DoD §7.2.3.1 and §7.2.3.3).

### Out-of-Scope
* Reading the files and building the detailed graph (USEI11, verified in its own QA).
* The real path of a cable tray (walls, ceilings): the length is the length of the walkable segment (readme, known limitations).

---

## 🛠️ Test Environment & Setup

* **Build and unit tests**, from the `JavaApp` folder, with JDK 21:
  ```bash
  mvn -B clean verify
  ```
* **Only the USEI14 tests:**
  ```bash
  mvn -B -pl shared-library test -Dtest='UnionFindTest,KruskalTest,CablePlannerTest,CablePlanOnNavigationGraphTest,CablePlanCsvWriterTest'
  mvn -q -pl shared-library install -DskipTests
  mvn -B -pl app-three test -Dtest='CablePlanUITest,PlanningCablePlanOptionTest'
  ```
* **Run the Planning application**, from the `JavaApp` folder:
  ```bash
  mvn -q clean install -DskipTests
  mvn -q -pl app-three exec:java -Dexec.mainClass=com.example.appthree.PlanningMain
  ```
  Option **1** loads the navigation graph (dataset `1` Small, `2` Medium, `3` Large). Option **2** asks the graph (`1` or Enter = reference, `2` = original), prints the summary, saves the CSV and asks `Show every chosen segment? (y/n)`.
* **Feature flag off:** add `-Dfeature.cablePlan=false` to the `exec:java` command.
* **Empirical study** (optional):
  ```bash
  mvn -q test-compile
  java -cp shared-library/target/classes:shared-library/target/test-classes com.example.navigation.cable.CablePlannerBenchmark data/esinf 10
  ```
  (On Windows, use `;` instead of `:` in the classpath.)

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS; ⏳ To run.

The expected values come from the empirical study of the readme (Small, Medium and Large datasets).

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (D10) | Option 2 before loading | Functional | Application just started | 1. Option 2 | `Load the navigation graph first.` | ⏳ | | |
| **TC-02** (AC1, AC2, AC4) | Reference graph, Small | Functional | Option 1, dataset `1` | 1. Option 2 2. Enter (graph 1) 3. `n` | `Cable plan (reference graph)`, `Segments chosen: 5359 of 13453`, `Parts: 1`, `Total length: 16422.70 m`; `The full plan was saved in output/usei14-cable-plan.csv.` | ⏳ | | |
| **TC-03** (AC3) | Original graph, Small | Functional | TC-02 | 1. Option 2 2. `2` 3. `n` | `Parts: 18`, 5 836 segments chosen, `Total length: 18299.24 m`; one line per part, numbered like the parts of option 1 | ⏳ | | |
| **TC-04** (AC4) | Every chosen segment | Functional | TC-02 | 1. Option 2 2. Enter 3. `y` | One line per segment: part, `E<id>`, the two vertices, the length with 2 decimals and the spaces | ⏳ | | |
| **TC-05** (AC4, D7) | CSV file | Functional | TC-03 | 1. Open `output/usei14-cable-plan.csv` | Header `part;edge_id;vertex_a;vertex_b;distance_m;space_ids`; one line per chosen segment (5 836 lines after the header); parts 1 to 18 | ⏳ | | |
| **TC-06** | Invalid graph option | Functional | TC-02 | 1. Option 2 2. `5` | `Invalid option! Choose 1 or 2.` and back to the menu | ⏳ | | |
| **TC-07** (AC2, AC3) | Medium and Large | Functional / Performance | — | 1. Option 1, dataset `2`, option 2 with `1` and `2` 2. The same with dataset `3` | Medium: 10 178 and 11 162 segments, 1 and 18 parts; Large: 36 376 and 40 220 segments, 1 and 18 parts; each plan in well under 1 s | ⏳ | | |
| **TC-08** (D8) | Feature flag off | Functional | Run with `-Dfeature.cablePlan=false` | 1. Option 2 | `This feature is not available yet.` | ⏳ | | |
| **TC-09** (AC1 to AC4) | Unit tests | Automated | — | 1. `mvn -B clean verify` | The 44 USEI14 tests pass (8 + 4 + 14 + 2 + 4 + 8 + 4), none disabled | ⏳ | | |
| **TC-10** (AC2, D1, D2) | Kruskal and Union-Find | Code Review | — | 1. Read `Algorithms.kruskal` and `UnionFind` | Edges sorted once; an edge is taken only when `union` joins two different sets; `find` iterative with path compression, `union` by size | ⏳ | | |
| **TC-11** (AC3, D3, D5) | Parts and segments counted once | Code Review | — | 1. Read `CablePlanner.plan`, `part` and `connections` | Parts from `connectedComponents` of the forest, numbered like USEI11; each segment once (`vertex.id() < destination id`); chosen = V − parts | ⏳ | | |
| **TC-12** | ESINF lesson classes | Code Review | — | 1. Read `CablePlanner` and `Algorithms.kruskal` | The graph and the forest are `Graph`/`MapGraph` of the lessons | ⏳ | | |
| **TC-13** | No rules in the UI | Code Review | — | 1. Read `CablePlanUI` and option 2 of `PlanningConsoleUI` | Only reads, calls `CablePlanner` and `CablePlanCsvWriter`, and prints | ⏳ | | |
| **TC-14** (DoD) | Technical report and empirical study | Documentation | — | 1. Read `readme.md` | Data structures and algorithms with their reasons, time complexity, assumptions and limitations; time and memory with Small, Medium and Large | ⏳ | | |
| **TC-15** (NFR05) | Sequence diagram | Documentation | — | 1. Compare `sequence-diagram.svg` with the code | It matches option 2 | ⏳ | | |

### Execution Log

* _To fill by the QA: outputs seen, test counts, anything different from the expected results._

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| | | | | | | |

**Known limitations (from the readme):**
* The length is the length of the walkable segment, not the real path of a cable tray.
* When several minimum forests exist (equal lengths), only one is shown; the total length is the same (D4).
* On a Windows machine with `JAVA_TOOL_OPTIONS=-Dfile.encoding=IBM850`, `BackOfficeConsoleUITest.option10SearchesTheLoadedMap` (another story) fails and the full build stops before `app-three`; run the USEI14 tests with the commands of the setup.

---

## 🤖 Unit Tests

* **Related App:** JavaApp (`shared-library`, `app-three`)
* **Related Code:** `UnionFind`, `Algorithms.kruskal`, `CablePart`, `CablePlan`, `CablePlanner`, `CablePlanCsvWriter`, `CablePlanUI`, `PlanningConsoleUI` (option 2)
* **Automated Tests:** `UnionFindTest` (8), `KruskalTest` (4), `CablePlannerTest` (14), `CablePlanOnNavigationGraphTest` (2), `CablePlanCsvWriterTest` (4), `CablePlanUITest` (8), `PlanningCablePlanOptionTest` (4)
* **Execution:** `mvn -B clean verify` (JDK 21)
* **Author result:** all the tests above passing
* **QA result:** _to fill (see TC-09)_

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** __ of 15
* **Passed:** __
* **Failed:** __
* **Blocked:** __

**Verdict per acceptance criterion** (to fill)

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Detailed graph | | TC-02, TC-09 | |
| AC2 - Least total length | | TC-02, TC-07, TC-09, TC-10 | |
| AC3 - Several parts | | TC-03, TC-07, TC-11 | |
| AC4 - Plan shown | | TC-02, TC-04, TC-05 | |

### Code Review

* [ ] Javadoc on classes and public methods
* [ ] Graph built with the ESINF lesson classes (TC-12)
* [ ] No business rules in the UI (TC-13)
* [ ] Feature flag works (TC-08)
* [ ] Technical report and empirical study complete (TC-14)
* [ ] Sequence diagram matches the code (TC-15)

### Final QA Recommendation

> _(to fill: Pass / Pass with remarks / Fail, and why)_

* [ ] **QA Sign-off Approved**
* **Signed By:** Gonçalo Leite
* **Date:**
