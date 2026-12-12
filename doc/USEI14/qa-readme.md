# 🧪 QA & Test Documentation: [USEI14] Cable infrastructure: minimum set of walkable segments that connects the mall

* **User Story Reference:** [USEI14: Cable infrastructure](./readme.md) (issue #380, sub-issues #381 to #385; QA #386)
* **Author (DEV):** Carlos Pires
* **QA Lead / Owner:** Gonçalo Leite
* **Target Environment:** JDK 21; Maven; the Small, Medium and Large datasets in `JavaApp/data/esinf`. No database is needed.
* **Build / Release Version:** Sprint 3, `main` at `c7e5a1a`, tested on 2026-12-12 (macOS, JDK 21.0.12, 10 processors)
* **QA Status:** 🟢 **Pass with remarks** (15 of 15 test cases passed; 1 minor remark, no bug)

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
| **TC-01** (D10) | Option 2 before loading | Functional | Application just started | 1. Option 2 | `Load the navigation graph first.` | 🟢 | 2026-12-12 |  |
| **TC-02** (AC1, AC2, AC4) | Reference graph, Small | Functional | Option 1, dataset `1` | 1. Option 2 2. Enter (graph 1) 3. `n` | `Cable plan (reference graph)`, `Segments chosen: 5359 of 13453`, `Parts: 1`, `Total length: 16422.70 m`; `The full plan was saved in output/usei14-cable-plan.csv.` | 🟢 | 2026-12-12 |  |
| **TC-03** (AC3) | Original graph, Small | Functional | TC-02 | 1. Option 2 2. `2` 3. `n` | `Parts: 18`, 5 836 segments chosen, `Total length: 18299.24 m`; one line per part, numbered like the parts of option 1 | 🟢 | 2026-12-12 |  |
| **TC-04** (AC4) | Every chosen segment | Functional | TC-02 | 1. Option 2 2. Enter 3. `y` | One line per segment: part, `E<id>`, the two vertices, the length with 2 decimals and the spaces | 🟢 | 2026-12-12 |  |
| **TC-05** (AC4, D7) | CSV file | Functional | TC-03 | 1. Open `output/usei14-cable-plan.csv` | Header `part;edge_id;vertex_a;vertex_b;distance_m;space_ids`; one line per chosen segment (5 836 lines after the header); parts 1 to 18 | 🟡 | 2026-12-12 | R1 (remark) |
| **TC-06** | Invalid graph option | Functional | TC-02 | 1. Option 2 2. `5` | `Invalid option! Choose 1 or 2.` and back to the menu | 🟢 | 2026-12-12 |  |
| **TC-07** (AC2, AC3) | Medium and Large | Functional / Performance | — | 1. Option 1, dataset `2`, option 2 with `1` and `2` 2. The same with dataset `3` | Medium: 10 178 and 11 162 segments, 1 and 18 parts; Large: 36 376 and 40 220 segments, 1 and 18 parts; each plan in well under 1 s | 🟢 | 2026-12-12 |  |
| **TC-08** (D8) | Feature flag off | Functional | Run with `-Dfeature.cablePlan=false` | 1. Option 2 | `This feature is not available yet.` | 🟢 | 2026-12-12 |  |
| **TC-09** (AC1 to AC4) | Unit tests | Automated | — | 1. `mvn -B clean verify` | The 44 USEI14 tests pass (8 + 4 + 14 + 2 + 4 + 8 + 4), none disabled | 🟢 | 2026-12-12 |  |
| **TC-10** (AC2, D1, D2) | Kruskal and Union-Find | Code Review | — | 1. Read `Algorithms.kruskal` and `UnionFind` | Edges sorted once; an edge is taken only when `union` joins two different sets; `find` iterative with path compression, `union` by size | 🟢 | 2026-12-12 |  |
| **TC-11** (AC3, D3, D5) | Parts and segments counted once | Code Review | — | 1. Read `CablePlanner.plan`, `part` and `connections` | Parts from `connectedComponents` of the forest, numbered like USEI11; each segment once (`vertex.id() < destination id`); chosen = V − parts | 🟢 | 2026-12-12 |  |
| **TC-12** | ESINF lesson classes | Code Review | — | 1. Read `CablePlanner` and `Algorithms.kruskal` | The graph and the forest are `Graph`/`MapGraph` of the lessons | 🟢 | 2026-12-12 |  |
| **TC-13** | No rules in the UI | Code Review | — | 1. Read `CablePlanUI` and option 2 of `PlanningConsoleUI` | Only reads, calls `CablePlanner` and `CablePlanCsvWriter`, and prints | 🟢 | 2026-12-12 |  |
| **TC-14** (DoD) | Technical report and empirical study | Documentation | — | 1. Read `readme.md` | Data structures and algorithms with their reasons, time complexity, assumptions and limitations; time and memory with Small, Medium and Large | 🟢 | 2026-12-12 |  |
| **TC-15** (NFR05) | Sequence diagram | Documentation | — | 1. Compare `sequence-diagram.svg` with the code | It matches option 2 | 🟢 | 2026-12-12 |  |

### Execution Log

* **TC-01:** `Option: Load the navigation graph first.`
* **TC-02:** dataset `1`, option 2, Enter:
  ```
  Cable plan (reference graph)
  Segments chosen: 5359 of 13453
  Parts: 1
  Total length: 16422.70 m
    Part 1: 5360 vertices, 5359 segments, 16422.70 m
  The full plan was saved in output/usei14-cable-plan.csv.
  ```
* **TC-03:** `2` → `Cable plan (original graph)`, `Segments chosen: 5836 of 14501`, `Parts: 18`, `Total length: 18299.24 m`; one line per part, from `Part 1: 5360 vertices, 5359 segments, 16422.70 m` to `Part 18: 9 vertices, 8 segments, 23.71 m`. The vertex counts of the 18 parts are the same, in the same order, as the 18 parts listed by option 1 (`Part 2: 103 vertices`, `Part 3: 82 vertices`, …, `Part 18: 9 vertices`).
* **TC-04:** `y` → 5 359 lines like `Part 1  E16922  V1321 - V5498  0.00 m  (S0008, S0311)`, shortest first. (The first segments have 0.00 m because their two vertices are almost at the same place in the data.)
* **TC-05:** after TC-03, header `part;edge_id;vertex_a;vertex_b;distance_m;space_ids`; **5 836 lines**; parts 1 to 18 with 5359, 102, 81, 46, 40, 34, 31, 21, 17, 17, 13, 13, 12, 12, 11, 11, 8 and 8 lines (the segments of each part of TC-03); no edge id repeated; the `distance_m` column adds up to 18 299.24 m. Remark R1 on the format of `distance_m`.
* **TC-06:** `5` → `Invalid option! Choose 1 or 2.` and back to the menu.
* **TC-07:** in the application: Medium reference `10178 of 27474`, 1 part, 24 990.95 m; Medium original `11162 of 29871`, 18 parts, 27 935.45 m; Large reference `36376 of 104897`, 1 part, 53 659.31 m; Large original `40220 of 115353`, 18 parts, 59 898.47 m. The plan itself takes 16 ms (Small) to 181 ms (Large original) on this machine (timed with the check below).
* **TC-08:** `Option: This feature is not available yet.`
* **TC-09:** `mvn -B clean verify`: BUILD SUCCESS. `UnionFindTest` 8, `KruskalTest` 4, `CablePlannerTest` 14, `CablePlanOnNavigationGraphTest` 2, `CablePlanCsvWriterTest` 4, `CablePlanUITest` 8, `PlanningCablePlanOptionTest` 4 = **44, 0 failures**, no `@Disabled`.
* **TC-10:** `Algorithms.kruskal` copies every vertex to a new undirected `MapGraph`, sorts the edges once with the comparator and adds an edge only when `UnionFind.union` returns `true` (two different sets). `find` is iterative in two passes (find the root, then point the path at it); `union` hangs the smaller set under the larger one.
* **TC-11:** `CablePlanner.plan` takes the parts from `Algorithms.connectedComponents(forest)`, sorts them by most vertices, then most connections in the graph, then the smallest vertex id (as USEI11); `part` takes each segment once with `vertex.id() < destination id`. In the check below, chosen segments = V − parts in all six cases.
* **TC-12:** the input graph, the forest and the parts use `Graph`/`MapGraph` of the lessons; `kruskal` and `UnionFind` are generic in `com.example.graph`.
* **TC-13:** `CablePlanUI` only reads the answers, calls `CablePlanner.plan` and `CablePlanCsvWriter.write`, and prints.
* **TC-14:** the readme has the data structures, the algorithms with their reasons, the complexity, the assumptions, the limitations and the empirical study with the three datasets; its segments, parts and lengths are the ones found in TC-02, TC-03 and TC-07, and its times (19 ms to 169 ms) are close to the ones measured here.
* **TC-15:** the diagram follows option 2 call by call (flag, `run`, graph choice, `plan`, `kruskal` with `union`, `connectedComponents`, the parts numbered, the CSV).

**Extra test by the QA (independent check of AC2 and AC3).** A small program outside the repository ran `CablePlanner.plan` on the reference and the original graph of the three datasets and compared it with an own **Prim** (priority queue, one tree per part) and an own union-find:

| Graph | V | Segments | Plan: chosen, parts, length | Own Prim: chosen, parts, length | Forest of graph segments, no cycle | One tree per part |
| :--- | ---: | ---: | :--- | :--- | :---: | :---: |
| Small reference | 5 360 | 13 453 | 5 359, 1, 16 422.701732 m | 5 359, 1, 16 422.701732 m | yes | yes |
| Small original | 5 854 | 14 501 | 5 836, 18, 18 299.238983 m | 5 836, 18, 18 299.238983 m | yes | yes |
| Medium reference | 10 179 | 27 474 | 10 178, 1, 24 990.950840 m | 10 178, 1, 24 990.950840 m | yes | yes |
| Medium original | 11 180 | 29 871 | 11 162, 18, 27 935.445960 m | 11 162, 18, 27 935.445960 m | yes | yes |
| Large reference | 36 377 | 104 897 | 36 376, 1, 53 659.311690 m | 36 376, 1, 53 659.311690 m | yes | yes |
| Large original | 40 238 | 115 353 | 40 220, 18, 59 898.470409 m | 40 220, 18, 59 898.470409 m | yes | yes |

Two different algorithms give the same minimum total length to the micrometre, so the plan is a minimum spanning forest in every case.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| R1 | **Remark, not a bug.** `CablePlanCsvWriter` writes `distance_m` with `String` concatenation of the `double`, so the values have many decimals and the shortest segments come out in scientific notation, for example `1;16922;1321;5498;5.039408444462438E-7;S0008,S0311`. Java and spreadsheets read it, but it is not the same as the console (2 decimals) and the format is not written in the readme. Suggested: write it with a fixed format (for example `String.format(Locale.ROOT, "%.2f", …)` or more decimals) and say it in D7. | Low | Low | Open (for Carlos Pires to decide) | — | — |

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
* **QA result:** 44 of 44 passing, 0 disabled (`mvn -B clean verify`, 2026-12-12)

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 15 of 15
* **Passed:** 15 (TC-05 with remark R1)
* **Failed:** 0
* **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Detailed graph | 🟢 Pass | TC-02, TC-09 | Plan made on the graph of USEI11 (reference or original). |
| AC2 - Least total length | 🟢 Pass | TC-02, TC-07, TC-09, TC-10 | Same total as an own Prim in the six graphs. |
| AC3 - Several parts | 🟢 Pass | TC-03, TC-07, TC-11 | 18 parts in the original graph, numbered as in option 1. |
| AC4 - Plan shown | 🟢 Pass | TC-02, TC-04, TC-05 | Console and CSV agree. Remark R1 on the CSV format. |

### Code Review

* [x] Javadoc on classes and public methods (only the constructors and the compact constructors of the records have none)
* [x] Graph built with the ESINF lesson classes (TC-12)
* [x] No business rules in the UI (TC-13)
* [x] Feature flag works (TC-08)
* [x] Technical report and empirical study complete (TC-14)
* [x] Sequence diagram matches the code (TC-15)

### Final QA Recommendation

> **Pass with remarks.** The four acceptance criteria are met: the 15 test cases pass, the 44 unit tests pass, and in the six graphs of the three datasets the plan is a forest of existing segments with one tree per part and the same total length as an independent Prim. Remark R1 is only the number format of the CSV; it does not block the story.

* [x] **QA Sign-off Approved**
* **Signed By:** Gonçalo Leite
* **Date:** 2026-12-12
