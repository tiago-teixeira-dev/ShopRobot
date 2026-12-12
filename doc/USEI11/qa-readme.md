# 🧪 QA & Test Documentation: [USEI11] Construction and Initialization of the Three-Dimensional Navigation Graph

* **User Story Reference:** [USEI11: Construction and Initialization of the Three-Dimensional Navigation Graph](./readme.md) (issue #353, sub-issues #354 to #360; QA #361)
* **Author (DEV):** João Teixeira
* **QA Lead / Owner:** Gonçalo Leite
* **Target Environment:** macOS, JDK 21.0.12, Maven, 10 processors, 16 GB of RAM; the Small, Medium and Large datasets in `JavaApp/data/esinf`. No database is needed.
* **Build / Release Version:** Sprint 3, `main` at `35c4c82`, tested on 2026-12-10; BUG-01 re-tested on `main` at `e4f95da` (fix `e2137f2`) on 2026-12-12
* **QA Status:** 🟢 **Passed** (BUG-01 in AC2 fixed in `e2137f2` and re-tested on 2026-12-12)

---

## 🎯 QA Strategy & Scope

### In-Scope
* Loading the five files and keeping every connection and length; repeated rows of a segment merged (AC1).
* Paths inside spaces, between spaces and between levels (AC2).
* Entrances and internal map of a space (AC3).
* Robot stations, delivery spots and main entrances (AC4).
* Invalid records and references reported with file and line (AC5).
* Connected parts and spaces no robot station can reach (AC6).
* Only the largest part kept, with no broken link (AC7).
* Number and percentage of what was removed (AC8).
* The same reference graph for the other planning features (AC9).
* Planning option 1, its feature flag, the technical report and the empirical study (DoD).

### Out-of-Scope
* Geometric check of `distance_m` against the coordinates: not required (forum answer of 2026-12-04).
* The features that use the graph (USEI12 to USEI16), verified in their own QA.

### Method
* Black-box: option 1 of the Planning application with the three datasets, a copy of Small with broken rows, and wrong folders.
* Independent count: a Python script (not the Java code) that merges the rows of `edges.csv` and finds the connected parts, to check the numbers of the application.
* Queries on the graph with a small Java class (scratch, not committed): kinds of connection, `internalMapOf`, `entrancesOf`, `mainEntranceOf`, `linkedSpaces`, `brokenLinks`.
* Code review of `NavigationReader`, `NavigationGraph`, `Algorithms.connectedComponents` and option 1 of `PlanningConsoleUI`.
* Check against the four ESINF forum threads about USEI11 and USEI14.

---

## 🛠️ Test Environment & Setup

From the `JavaApp` folder, with JDK 21:

```bash
mvn -B clean verify
```

```bash
mvn -q clean install -DskipTests
```

```bash
mvn -q -pl app-three exec:java -Dexec.mainClass=com.example.appthree.PlanningMain
```

Option **1**, then the dataset: `1` Small (or Enter), `2` Medium, `3` Large, or the path of a folder with the five files. Flag off: add `-Dfeature.navigationGraph=false`.

**Broken copy of Small** (for TC-07): the five files of `data/esinf/small` copied to a new folder, with these changes in `edges.csv`:
* line 2: `distance_m` = `NaN`
* line 3: `distance_m` = `-1`
* new line `999991,4,99999999,0.6777654712786898,S0001,,horizontal` (vertex 99999999 does not exist)
* new line `999992,7,5,7.286577169783413,S0001,,horizontal` (segment 5-7 again, with another length than line 11)

**Empirical study:**

```bash
java -Xmx4g -cp shared-library/target/classes:shared-library/target/test-classes com.example.navigation.NavigationGraphStudy data/esinf 3
```

---

## 📋 Test Matrix

Status key: 🟢 PASS; 🔴 FAIL; 🟡 REMARKS.

| Test ID | Title / Scenario | Type | Pre-conditions | Test Steps | Expected Result | Actual Result | Status | Execution Date | Bugs Filed |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :---: | :---: | :--- |
| **TC-01** (AC1, AC6, AC7, AC8) | Small | Functional | Application started | 1. Option 1 2. `1` | 0 invalid; 5854 vertices, 14501 edges, 18 parts; part 1 5360 / 13453 / 8 stations; 15 unreachable spaces; kept 5360 / 13453 / 334 spaces; removed vertices 494 (8.44 %), edges 1048 (7.23 %), spaces 19 (5.38 %), locations 9 (0.89 %) | As expected; the 18 parts are listed with vertices, edges and robot stations; 8 stations and 8 delivery spots in the reference graph | 🟢 | 2026-12-10 | |
| **TC-02** (AC1, AC6 to AC8) | Medium | Functional | Application started | 1. Option 1 2. `2` | 11180 / 29871 / 18 parts; kept 10179 / 27474 / 334 | As expected; removed vertices 1001 (8.95 %), edges 2397 (8.02 %), spaces 19, locations 9 | 🟢 | 2026-12-10 | |
| **TC-03** (AC1, AC6 to AC8) | Large | Functional | Application started | 1. Option 1 2. `3` | 40238 / 115353 / 18 parts; kept 36377 / 104897 / 334 | As expected; removed vertices 3861 (9.60 %), edges 10456 (9.06 %), spaces 19, locations 9 | 🟢 | 2026-12-10 | |
| **TC-04** (AC1, AC7) | Independent count | Data check | Python 3 | 1. Merge the rows of `edges.csv` by pair of vertices 2. Find the parts with a search | Same numbers as TC-01 to TC-03 | Small 5854 / 14501 / 18 / 5360 / 13453; Medium 11180 / 29871 / 18 / 10179 / 27474; Large 40238 / 115353 / 18 / 36377 / 104897; no segment with rows of different lengths | 🟢 | 2026-12-10 | |
| **TC-05** (AC6) | Unreachable spaces | Functional | TC-01 | 1. Read the list | 15 spaces, computed on the original graph with all 10 stations (forum, 2026-12-02) | `S0270, S0273, S0274, S0284, S0288, S0289, S0293, S0346` to `S0353`, the same in the three datasets | 🟢 | 2026-12-10 | |
| **TC-06** (AC7) | No broken link | Functional | Small loaded | 1. `brokenLinks()` 2. `space("S0353")` (removed) | No broken link; a removed space is not found | 0 broken links; `Optional.empty`; its internal map is empty | 🟢 | 2026-12-10 | |
| **TC-07** (AC5, AC1) | Invalid records and references | Functional | Broken copy of Small | 1. Option 1 2. The path of the folder | Each bad row reported with file and line; the load goes on; both rows of the inconsistent segment left out (forum, 2026-11-26) | `Invalid records and references: 5`: line 2 `'NaN' is not a number`; line 3 `must be more than 0 but is -1`; line 17637 `vertex 99999999 does not exist`; lines 11 and 17638 `segment 5-7 has rows with different lengths … every row of the segment was left out`. 14498 edges (14501 − 3), 19 parts (vertex 1 is cut off) | 🟢 | 2026-12-10 | |
| **TC-08** | Wrong folder | Functional | Application started | 1. Option 1 2. `/nope/x` 3. Option 1 again with `foo` | `Error: …` and the menu goes on | `Error: The folder /nope/x does not exist.`; `Error: The folder foo does not exist.`; menu shown again | 🟢 | 2026-12-10 | |
| **TC-09** (D10) | Feature flag off | Functional | `-Dfeature.navigationGraph=false` | 1. Option 1 | `This feature is not available yet.` | As expected | 🟢 | 2026-12-10 | |
| **TC-10** (AC2) | Kinds of connection on real data | Functional | Small, Medium and Large loaded | 1. `connectionCount` for each `EdgeKind` | Inside spaces, between spaces and between levels all present | **Re-test (2026-12-12, after `e2137f2`):** Small `INSIDE_SPACE = 10480`, `BETWEEN_SPACES = 2949`, `BETWEEN_LEVELS = 24` (total 13453, the same as before); Medium 22170 / 5280 / 24; Large 86528 / 18345 / 24. First run (2026-12-10): `BETWEEN_SPACES = 0`, because `other_space_id` is filled only in the 24 vertical rows (BUG-01) | 🟢 | 2026-12-12 | BUG-01 (fixed) |
| **TC-11** (AC2) | Spaces joined to each other | Functional | Small loaded | 1. `linkedSpaces("S0044")` and `linkedSpaces("S0145")` | The neighbour spaces are found | 3 and 3 neighbour spaces; the segments between spaces are in the graph and keep both spaces | 🟢 | 2026-12-10 | |
| **TC-12** (AC3) | Store: entrances and internal map | Functional | Small loaded | 1. `entrancesOf`, `internalMapOf("S0044")` | Its entrances; a map with its vertices and horizontal segments | 2 entrances; map 10 vertices, 17 connections, no vertical segment | 🟢 | 2026-12-10 | |
| **TC-13** (AC3) | Elevator: no vertical segment in its map | Functional | Small loaded | 1. `internalMapOf("S0145")` (elevator) | No vertical segment (forum, 2026-12-02); vertical segments still in the reference graph | 9 vertices, 13 connections, 0 vertical; 24 vertical connections in the reference graph | 🟢 | 2026-12-10 | |
| **TC-14** (AC4) | Stations, spots, main entrance | Functional | Small loaded | 1. `robotStations()`, `deliverySpots()`, `mainEntranceOf("S0044")` | Found | 8 stations, 8 delivery spots; `MAIN_S0044`; `mainEntranceOf("S0145")` empty (an elevator has none) | 🟢 | 2026-12-10 | |
| **TC-15** (AC9) | Same graph for the other features | Functional | Small loaded | 1. Option 1 2. Options 2, 3 and 4 | They use the loaded graph without loading again; the same object each time | Options 3 and 4 work on the loaded graph (QA of USEI12, USEI13); `referenceGraph()` returns the same object; test `givenLoadedGraph_whenAnotherFeatureAsksForIt_thenItGetsTheSameReferenceGraph` passes | 🟢 | 2026-12-10 | |
| **TC-16** (AC1 to AC9) | Unit tests | Automated | — | 1. `mvn -B clean verify` | BUILD SUCCESS; the USEI11 tests pass | BUILD SUCCESS. `ConnectedComponentsTest` 9, `NavigationReaderTest` 15, `NavigationGraphTest` 25, `NavigationDatasetsTest` 3, `PlanningConsoleUITest` 9 = 61, 0 failures, 0 skipped. Re-test on `e4f95da`: 62 (`NavigationGraphTest` now 26, with `givenSegmentOfTwoSpacesWithoutOtherSpaceId_whenLoaded_thenItIsBetweenSpaces`), 0 failures, BUILD SUCCESS | 🟢 | 2026-12-12 | |
| **TC-17** | ESINF lesson classes | Code Review | — | 1. Read `NavigationGraph` | Graphs are `Graph` / `MapGraph` of the lessons | `new MapGraph<>(false)` for the original graph, the reference graph and the internal maps; parts with `Algorithms.connectedComponents` | 🟢 | 2026-12-10 | |
| **TC-18** (AC6) | Search of the parts | Code Review | — | 1. Read `Algorithms.connectedComponents` | O(V + E), no stack overflow on Large | Breadth-first search with an `ArrayDeque` and a `HashSet` (not the O(V) `key()` of the lessons); a test with a path of 50 000 vertices | 🟢 | 2026-12-10 | |
| **TC-19** | No rules in the UI | Code Review | — | 1. Read option 1 of `PlanningConsoleUI` | Only reads the dataset, calls the graph and prints | Reads the choice, calls `NavigationReader` and `NavigationGraph.from`, prints the reports | 🟢 | 2026-12-10 | |
| **TC-20** (§7.2.3.1) | Empirical study | Performance | — | 1. Run `NavigationGraphStudy` with 3 runs | Time and memory for the three datasets, close to linear | Total 39 / 68 / 238 ms, heap 10.0 / 19.4 / 71.6 MB (Small / Medium / Large). Faster than the readme (161 / 289 / 1441 ms on Windows) because of the machine; the memory is the same and the growth is still close to linear | 🟢 | 2026-12-10 | |
| **TC-21** (DoD) | Technical report | Documentation | — | 1. Read `readme.md` | Structures, algorithms with reasons, complexity, assumptions, limitations, forum | Complete. Remarks: D3 says `other_space_id` marks segments between spaces, which is not true in the datasets (BUG-01); the forum thread about `distance_m` is listed as unanswered but was answered on 2026-12-04 (the code already does what it asks: finite and > 0, see TC-07); "Merged into `main` through a reviewed PR" is still unchecked. **Re-check (2026-12-12):** D3 now also counts two or more spaces, and the forum answer of 2026-12-04 is registered; only the PR item is still unchecked | 🟡 | 2026-12-12 | |
| **TC-22** (NFR05) | Sequence diagram | Documentation | — | 1. Compare `sequence-diagram.svg` with the code | It matches option 1 | Matches: reader, `NavigationGraph.from`, parts, reference graph, reports | 🟢 | 2026-12-10 | |

### Execution Log

* `mvn -B clean verify` on `35c4c82`: shared-library 788 tests, app-one 69, app-two 176 (1 skipped, not USEI11), app-three 35; BUILD SUCCESS.
* Option 1 run once with each dataset; the output of Small is the one in TC-01, with the 18 parts listed.
* The independent count (TC-04) and the queries (TC-06, TC-10 to TC-14) were run with throw-away scripts, not committed.
* **Re-test of BUG-01 (2026-12-12):** `main` at `e4f95da`, fix `e2137f2` (João Teixeira, #481): a horizontal segment whose merged rows list two or more spaces is now `BETWEEN_SPACES`. The USEI11 tests were run with `mvn -B -pl shared-library,app-three -am test -Dtest=…`: 62 tests, 0 failures. `connectionCount` was run again with a throw-away program on the three datasets (TC-10). The totals per dataset did not change; only the kind moved from `INSIDE_SPACE` to `BETWEEN_SPACES`.
* Forum threads checked: "USEI11 - Repeated edge records, excluded locations and edge percentage" (2026-11-26), "USEI11" (2026-12-02), "USEI14 - Reference graph (largest component) or original graph", "USEI11 – Inaccessible spaces, edge distances and the reduction to the largest component" (2026-12-04). The implementation follows all of them.

---

## 🐞 Defect & Bug Tracking

| Bug ID | Summary / Description | Severity | Priority | Status | Linked Commit / Fix | Re-test Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| **BUG-01** | **No connection is labelled `BETWEEN_SPACES` with the real datasets (AC2).** `NavigationGraph` (merge of the rows, around line 286) labels a segment `BETWEEN_SPACES` only when a row has `other_space_id`. In Small, Medium and Large that column is filled only in the 24 vertical rows. A segment between two spaces is written as two rows with the same vertices and a different `space_id` (2959 of the 14501 segments of Small), so it is labelled `INSIDE_SPACE`. The segments are in the graph and keep both spaces, so the graph and the other features are right; only the kind is wrong. Suggested fix: also label `BETWEEN_SPACES` a horizontal segment whose rows list two or more spaces, add a test with two rows of different `space_id`, and correct D3 in the readme. | Medium | P2 | Fixed | `e2137f2` (#481, João Teixeira) | 🟢 Passed (2026-12-12) |

**Known limitations (from the readme, confirmed):**
* Only the largest part is kept: 2 of the 10 robot stations (in parts 3 and 8) are removed.
* `distance_m` is not checked against the coordinates (not required, forum 2026-12-04).
* The graph is built again at each load and kept only while the application runs.

---

## 🤖 Unit Tests

* **Related App:** JavaApp (`shared-library`, `app-three`)
* **Related Code:** `NavigationReader`, `NavigationData`, `DataIssue`, `NavigationGraph`, `ComponentInfo`, `RemovalReport`, `Algorithms.connectedComponents`, `PlanningConsoleUI` (option 1)
* **Automated Tests:** `ConnectedComponentsTest` (9), `NavigationReaderTest` (15), `NavigationGraphTest` (25), `NavigationDatasetsTest` (3), `PlanningConsoleUITest` (9)
* **Execution:** `mvn -B clean verify` (JDK 21)
* **QA result:** 61 of 61 passing (2026-12-10). The AC2 test `givenGraph_whenConnectionsAreCounted_…` passed because its fixture fills `other_space_id`, which the real datasets do not (BUG-01). Re-test (2026-12-12): 62 of 62, with a new test for a segment listed by two spaces without `other_space_id`.

---

## 📊 Summary & QA Sign-Off

### Execution Results
* **Total Executed:** 22 of 22
* **Passed:** 21 (TC-10 after the BUG-01 re-test)
* **Passed with remarks:** 1 (TC-21)
* **Failed:** 0
* **Blocked:** 0

**Verdict per acceptance criterion**

| AC | Verdict | Test cases | Remarks |
| :--- | :--- | :--- | :--- |
| AC1 - Five files loaded | 🟢 PASS | TC-01 to TC-04, TC-07 | Repeated rows merged; inconsistent ones left out and reported |
| AC2 - Inside spaces, between spaces, between levels | 🟢 PASS | TC-10, TC-11 | BUG-01 fixed in `e2137f2`: 2949 / 5280 / 18345 connections between spaces in Small / Medium / Large |
| AC3 - Entrances and internal map | 🟢 PASS | TC-12, TC-13 | No vertical segment in the map |
| AC4 - Stations, spots, main entrances | 🟢 PASS | TC-14 | |
| AC5 - Invalid data | 🟢 PASS | TC-07 | File and line for each one |
| AC6 - Connected parts | 🟢 PASS | TC-01 to TC-05, TC-18 | 15 unreachable spaces on the original graph |
| AC7 - Largest part kept | 🟢 PASS | TC-01 to TC-04, TC-06 | No broken link |
| AC8 - Removed data reported | 🟢 PASS | TC-01 to TC-03 | Percentages over the merged connections (forum) |
| AC9 - Reference map | 🟢 PASS | TC-15 | |

### Code Review

* [x] Javadoc on classes and public methods
* [x] Graphs of the ESINF lesson classes (TC-17)
* [x] No business rules in the UI (TC-19)
* [x] Feature flag works (TC-09)
* [x] Technical report and empirical study (TC-20, TC-21; remarks in TC-21)
* [x] Diagram in SVG matches the code (NFR05, TC-22)
* [x] No failing tests in `main` (TC-16)

### Final QA Recommendation

> USEI11 does what the statement and the forum ask: the three datasets give the same numbers as an independent count, invalid data is reported line by line, the largest part is kept without broken links, and the 61 tests pass. One defect: with the real datasets no connection is labelled "between spaces" (BUG-01), although those connections are in the graph and the other features work. Recommendation: fix BUG-01 and the two readme remarks (D3, forum thread), then re-test TC-10.
>
> **Re-test (2026-12-12): Passed.** BUG-01 was fixed in `e2137f2` and D3 and the forum thread were updated in the readme. TC-10 now finds connections between spaces in the three datasets, and the 62 tests pass. Only the PR item of the DoD is still open (TC-21).

* [x] **QA Sign-off Approved**
* **Signed By:** Gonçalo Leite
* **Date:** 2026-12-12
