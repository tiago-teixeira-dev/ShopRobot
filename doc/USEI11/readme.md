# [USEI11] Construction and Initialization of the Three-Dimensional Navigation Graph

- **Priority:** P1
- **Module / Component:** `ESINF`
- **Status:** QA done by Gonçalo Leite ([qa-readme.md](./qa-readme.md), passed with remarks); BUG-01 fixed, waiting for the re-test of TC-10

---

## 👤 User Story Description

**As a** System Planner,
**I want to** load the navigation files of the mall and build one connected map of every walkable path, inside spaces, between spaces and between levels,
**So that** robots can be guided and the other planning features work on the same map.

**Source:** Project statement, §7.2.3, USEI11. The statement calls this user an "Infrastructure Administrator", which is not an actor of Figure 2; in this project that is the System Planner.

---

## 🚦 Definition of Ready (DoR)

- [x] **Clear User Story:** Story follows the standard *As a / I want to / So that* format.
- [x] **Acceptance Criteria Defined:** AC1 to AC9 in the issue #353.
- [x] **Dependencies Identified:** None upstream. The lesson graph classes (`graph-incomplete.zip`) and the three datasets (Small, Medium, Large) come from Moodle (ESINF).
- [x] **Inputs/Outputs Mapped:** Five CSV files in, a navigation graph and its reports out; error states are documented below.
- [x] **Estimation Complete:** Sub-issues #354 to #360.
- [x] **Doubts answered in the ESINF clarification forum** (see Forum below).

---

## 💬 Customer Specifications & Clarifications

- The mall is described by five files: `spaces.csv`, `vertices.csv`, `edges.csv`, `vertex_spaces.csv` and `locations.csv`. The vertices have 3D coordinates; the edges are the walkable segments between two vertices, with their length in metres.
- A segment is **inside a space**, **between two spaces** or **between two levels** (vertical).
- The graph is **undirected** and **weighted** by the length of the segment.
- Rows with a wrong value or that point to something that does not exist are **reported and left out**; the load goes on.
- The graph may be in several disconnected parts. Only the **largest part** is the reference graph; what is left out is reported with counts and percentages.
- The reference graph is built **once** and is the one every next planning feature uses (USEI14 to USEI16).

---

## ✅ Acceptance Criteria

Summary of AC1 to AC9 of the issue #353; each one has its tests in the table of the Validation section.

- [x] **AC1 - Graph from the files:** Given the five files, When they are loaded, Then every valid segment is a connection of the graph with its length; rows of the same two vertices become one connection.
- [x] **AC2 - Kinds of connection:** Given the loaded graph, When the connections are counted, Then inside a space, between spaces and between levels are told apart.
- [x] **AC3 - Spaces:** Given a space, When it is asked for, Then its entrances and its internal map are found; the internal map has no vertical segments.
- [x] **AC4 - Locations:** Given the loaded graph, When locations are asked for, Then the robot stations, the delivery spots and the main entrance of a space are found.
- [x] **AC5 - Invalid data:** Given rows with wrong values or references to missing vertices or spaces, When the files are loaded, Then each invalid record and reference is reported with file and line and left out.
- [x] **AC6 - Parts and unreachable spaces:** Given the original graph, When it is built, Then every connected part is reported (vertices, edges, robot stations) and so are the spaces that no robot station can reach.
- [x] **AC7 - Largest part only:** Given several parts, When the reference graph is built, Then only the largest part is kept, with no link to something removed.
- [x] **AC8 - What was removed:** Given the removal, When it is reported, Then the number and the percentage of vertices, edges, spaces and locations removed are shown.
- [x] **AC9 - One map for all:** Given a loaded graph, When another planning feature asks for it, Then it gets the same reference graph.

Verified by the DEV (see Validation) and by the QA (#361, see [qa-readme.md](./qa-readme.md)).

---

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | The graph is `Graph<NavVertex, NavEdge>`, implemented by `MapGraph` (undirected) of the ESINF lessons. `NavVertex` is the vertex; `NavEdge` is the **weight** of the edge and holds the id, the length, the kind and the spaces. | DoD: graph built with the lesson classes. The weight carries the data of the segment, so USEI14 to USEI16 read it from the graph itself. |
| **D2** | Rows of `edges.csv` that describe the same two vertices (in any direction) become **one** connection. It keeps the id of the first row and **all** the spaces (`space_id` and `other_space_id`) of its rows. If the lengths differ (tolerance 1e-6 m), the rows are inconsistent: **every** row of that segment is left out of the graph and reported as an invalid record; neither the shortest nor the first length is chosen. | AC1; statement §7.2.3.1; teacher's answer in the forum ("USEI11 - Repeated edge records, excluded locations and edge percentage"). In the three datasets repeated rows always have the same length (checked). |
| **D3** | Kind of a connection (AC2): `BETWEEN_LEVELS` if any of its rows is `vertical`; else `BETWEEN_SPACES` if any row has `other_space_id` **or the merged rows list two or more spaces**; else `INSIDE_SPACE`. | `edges.csv` marks the vertical segments with `type`. In the three datasets `other_space_id` is filled only in the vertical rows; a segment between two spaces comes as repeated rows with the same vertices and a different `space_id` (found by the QA, BUG-01), so the spaces of the merged rows decide. |
| **D4** | A vertex **belongs to** a space when it is in `vertex_spaces.csv` (forum: the internal subgraph uses these vertices). A space **touches** a vertex when it belongs to it, when a location of the space is there, or when a segment that lists the space ends there. A space stays in the reference graph if it touches a vertex of the largest part. | `vertex_spaces.csv` is the source named by the teacher; the extra "touches" rule only avoids losing a space that is described by the other files and keeps the graph without broken links. In the three datasets both give the same result (checked). |
| **D4b** | **Internal map of a space** (AC3): the vertices of the space in `vertex_spaces.csv` that are in the reference graph, and the **horizontal** segments of the space with both ends among them (shared ones included). **Vertical segments are never in it**, but they stay in the reference graph. | Forum answer to the thread "USEI11". |
| **D4c** | Counts of removed edges use the connections **after** validation and merging, not the rows of the file; merged repeats and rejected rows are not "removed". All location types outside the largest part are removed. Unreachable spaces are computed on the original graph with all the stations (15 spaces); 19 spaces are removed. | Forum answers, same two threads. |
| **D5** | Largest part = most vertices; ties: most connections, then smallest vertex id. | The statement does not say what happens in a tie; this makes the result always the same. |
| **D6** | The reference graph is a **new** graph with the vertices and connections of the largest part. The original graph is kept too. A space stays when it touches a vertex of the largest part; a location stays when its vertex does. | O(V + E). Removing vertex by vertex with `removeVertex` is O(V) each (`ArrayList.remove`). The original graph is kept for the stories that may need it. Keeping a space by D4 guarantees that no kept segment, location or vertex points to something removed (AC7); `brokenLinks()` checks it. |
| **D7** | A space is **unreachable** when no vertex it touches is in a part that has a robot station. A space with no vertex is unreachable. Computed on the original graph, before removing the small parts. | AC6 asks for it when the graph is built. |
| **D8** | Rows with a wrong value, a repeated id, a length of 0 or less, a segment from a vertex to itself or an unknown type are **invalid records**. Rows that point to a vertex or space that does not exist are **invalid references**. Both are reported with file and line and left out. A file that is missing, empty or without a needed column stops the reading (`NavigationReadException`). | AC5. |
| **D9** | `numEdges()` of the lesson graph counts **two** edges per segment (one per direction). `NavigationGraph.connections(graph)` returns `numEdges() / 2`. All reports use connections. | Otherwise the numbers in AC6 and AC8 would be doubled. |
| **D10** | Planning application: option 1 of `PlanningConsoleUI`, feature flag `feature.navigationGraph` (on by default, like the other flags). `PlanningConsoleUI.navigationGraph()` gives the loaded graph to the other options (AC9). Entry point `PlanningMain`. | The template `Main` and its test are not changed. |

---

## 🛠️ Implementation

| Class | Module | Responsibility |
| :--- | :--- | :--- |
| `Graph`, `Edge`, `CommonGraph`, `MapGraph`, `MapVertex`, `MatrixGraph`, `Algorithms` | `shared-library`, `com.example.graph` | Classes of the ESINF lessons, package renamed. Implemented here: `MapGraph.adjVertices`, `MapGraph.incomingEdges`, `Algorithms.connectedComponents`. The other lesson methods are left as the lessons gave them (`Not supported yet`) for the stories that need them. |
| `NavVertex`, `NavEdge`, `NavSpace`, `NavLocation`, `LocationType`, `EdgeKind` | `shared-library`, `com.example.navigation` | Data of the files. |
| `NavigationReader`, `NavigationData`, `DataIssue`, `NavigationReadException`, `CsvLine` | `shared-library`, `com.example.navigation` | Reads and validates the five files (AC1, AC5). |
| `NavigationGraph` | `shared-library`, `com.example.navigation` | Builds the original and the reference graph; parts; unreachable spaces; queries by space and location (AC1 to AC4, AC6 to AC8). |
| `ComponentInfo`, `RemovalReport` | `shared-library`, `com.example.navigation` | Reports (AC6, AC8). |
| `PlanningConsoleUI`, `PlanningMain` | `app-three`, `com.example.appthree` | Planning application: option 1 behind `feature.navigationGraph` (AC9, D10). |
| `NavigationGraphStudy` | `shared-library`, `src/test` | Empirical study (not a JUnit test). |

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **None** in the code. Moodle (ESINF): `graph-incomplete.zip` and the Small, Medium and Large datasets (`JavaApp/data/esinf/`).

### Downstream Dependencies (Impacted by this story)
- **USEI14, USEI15, USEI16:** use `PlanningConsoleUI.navigationGraph()` and the reference graph (largest part). The original graph is also kept, as an extra.
- **USEI12 and others** that need the spaces of a vertex may ask for a small getter later.

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| Dataset | Folder | Yes | Console | `1` Small, `2` Medium, `3` Large (Enter = Small), or the path of a folder with the five files |
| `spaces.csv` | CSV | Yes | File | `space_id, osm_id, name, type, level, area_m2, capacity_robots_per_min` |
| `vertices.csv` | CSV | Yes | File | `vertex_id, longitude, latitude, x_m, y_m, z_m, level` |
| `edges.csv` | CSV | Yes | File | `edge_id, source_id, target_id, distance_m, space_id, other_space_id, type` (`horizontal` or `vertical`) |
| `vertex_spaces.csv` | CSV | Yes | File | `vertex_id, space_id` |
| `locations.csv` | CSV | Yes | File | `location_id, type, vertex_id, space_id` |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| Invalid records and references | `List<DataIssue>` | Console | "Invalid records and references: 30", then each one with file and line, for example "edges.csv line 31: invalid reference: vertex 99 does not exist" |
| Original graph and its parts | `NavigationGraph` | Console | "Original graph: 5854 vertices, 14501 edges, 18 connected parts", then each part with its vertices, edges and robot stations |
| Unreachable spaces | `List<String>` | Console | "Spaces no robot station can reach: 15 (...)" |
| Reference graph and removal report | `NavigationGraph` | Console, `navigationGraph()` | "Largest part kept (reference graph): 5360 vertices, 13453 edges, 334 spaces", then vertices, edges, spaces and locations removed with the percentage |
| Messages | String | Console | "Error: The folder ... does not exist.", "Invalid option! Please try again.", "This feature is not available yet." |

### The provided datasets

| Measure | Small | Medium | Large |
| :--- | ---: | ---: | ---: |
| Vertices | 5 854 | 11 180 | 40 238 |
| Connections (after merging) | 14 501 | 29 871 | 115 353 |
| Connected parts | 18 | 18 | 18 |
| Vertices of the largest part | 5 360 | 10 179 | 36 377 |
| Connections of the largest part | 13 453 | 27 474 | 104 897 |
| Spaces kept / removed | 334 / 19 | 334 / 19 | 334 / 19 |
| Locations removed | 9 of 1 015 | 9 of 1 015 | 9 of 1 015 |
| Spaces no robot station can reach | 15 | 15 | 15 |

These numbers were also counted with an independent script (not the Java code) and match the test `NavigationDatasetsTest`. Eight of the ten robot stations are in the largest part.

---

## ⚠️ Edge Cases

- **Missing, empty file or missing column:** the load stops with a clear error; the menu goes on (`NavigationReadException`).
- **Folder that does not exist or has an invalid name:** "Error: ..." and the menu goes on.
- **Repeated rows of the same segment (AC1):** one connection with all the spaces; if the lengths differ, every row of it is reported and left out.
- **Same segment in the opposite direction:** one connection.
- **Row that points to a missing vertex or space (AC5):** invalid reference, with file and line; all of them are shown, none is cut.
- **Length of 0 or less, repeated id, segment from a vertex to itself:** invalid record.
- **Two parts of the same size (AC7):** the one with more connections is kept, then the smallest vertex id.
- **Only one part:** nothing is removed; 0% in every line.
- **Space with no vertex (AC6):** unreachable.
- **No robot station:** every space is unreachable.
- **Space in two parts (AC7):** kept, with the vertices of the largest part.
- **Space with an elevator (AC3):** the vertical segments are in the reference graph but not in the internal map of the space.
- **Feature flag off:** "This feature is not available yet."
- **Input ends without `0`:** the menu stops.

---

## 🚧 Known Limitations

- Only the **largest** part is kept, as the statement asks. Two of the 10 robot stations are in small parts and are removed with them.
- Straight segments: the length is `distance_m`; there is no path around obstacles inside a space.
- `distance_m` is only checked to be greater than 0, not against the 3D distance of the two vertices (forum answer of 2026-12-04: not required; `distance_m` must be a finite number greater than 0).
- A space that is in no row of `vertex_spaces.csv`, no location and no segment is removed (it cannot be reached).
- Memory is about 1.8 KB per vertex (both graphs, rows and maps).
- The graph is kept only while the application runs; it is built again at the next load.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC1, AC6, AC7, AC8) | Planning application, option 1, dataset `1` (Small) | "Invalid records and references: 0"; "Original graph: 5854 vertices, 14501 edges, 18 connected parts"; "Part 1: 5360 vertices, 13453 edges, 8 robot stations"; "Spaces no robot station can reach: 15"; "Largest part kept (reference graph): 5360 vertices, 13453 edges, 334 spaces"; vertices removed "494 of 5854 (8.44%)", spaces "19 of 353 (5.38%)" |
| **TC-02** (AC9) | Option 1, dataset `2` (Medium) | The reference graph has 10 179 vertices; every other feature gets the same loaded graph |
| **TC-03** (AC5) | Option 1 with a folder whose `edges.csv` has 30 rows that point to vertex 99 | "Invalid records and references: 30"; every row is listed, nothing is cut |
| **TC-04** | Option 1 with `no-such-folder` | "Error: The folder no-such-folder does not exist."; the menu goes on |
| **TC-05** | Option 1 with `<>\|?*` | "Error: ..."; the menu goes on |
| **TC-06** (D10) | Run with `-Dfeature.navigationGraph=false`, option 1 | "This feature is not available yet." |
| **TC-07** | Option `7` | "Invalid option! Please try again." |

### Automated tests

| AC | Tests |
| :--- | :--- |
| AC1 | `NavigationGraphTest`: `givenFiveValidFiles_whenLoaded_thenEveryConnectionAndLengthIsKept`, `givenRepeatedRecordsOfASegment_whenLoaded_thenOneConnectionKeepsAllSpaces`, `givenSameSegmentInOppositeDirection_whenLoaded_thenOneConnection`, `givenRepeatedSegmentWithDifferentLengths_whenLoaded_thenEveryRowIsLeftOutAndReported`, `givenRepeatedSegmentWithEqualLengthsWithinTolerance_whenLoaded_thenOneConnection` |
| AC2 | `givenGraph_whenConnectionsAreCounted_thenInsideSpacesBetweenSpacesAndBetweenLevelsExist`, `givenSegmentOfTwoSpacesWithoutOtherSpaceId_whenLoaded_thenItIsBetweenSpaces`, `givenTwoSpaces_whenTheyShareAVertex_thenTheyAreLinked` |
| AC3 | `givenSpace_whenAsked_thenEntrancesAndInternalMapAreFound`, `givenSpaceWithElevator_whenInternalMapAsked_thenVerticalSegmentsAreNotInIt`, `givenUnknownSpace_whenAsked_thenNothingIsFound` |
| AC4 | `givenGraph_whenLookingForLocations_thenStationsDeliverySpotsAndMainEntranceAreFound` |
| AC5 | `NavigationReaderTest` (15 tests: invalid records, invalid references, empty and missing files) |
| AC6 | `givenSeveralParts_whenBuilt_thenEachPartHasItsVerticesAndEdges`, `givenSpaceWithoutReachableStation_whenBuilt_thenItIsReported`, `givenNoStation_whenBuilt_thenEverySpaceIsUnreachable`, `givenSpaceWithoutVertices_whenBuilt_thenItIsUnreachable` |
| AC7 | `givenSeveralParts_whenBuilt_thenOnlyTheLargestIsKept`, `givenLargestPartKept_whenChecked_thenNoBrokenLink`, `givenSpaceInTwoParts_whenBuilt_thenKeptWithTheVerticesOfTheLargest`, `givenTwoPartsOfTheSameSize_whenBuilt_thenTheOneWithMoreEdgesIsKept`, `givenOnePart_whenBuilt_thenNothingIsRemoved`, `givenEmptyFiles_whenBuilt_thenNoPartsAndNoFailure` |
| AC8 | `givenLargestPartKept_whenReported_thenCountsAndPercentagesOfRemovedAreRight`, `givenInconsistentSegment_whenReported_thenItIsNotCountedAsRemoved`, `givenNoRemoval_whenReported_thenZeroPercent` |
| AC9 | `PlanningConsoleUITest`: `givenLoadedGraph_whenAnotherFeatureAsksForIt_thenItGetsTheSameReferenceGraph` |
| Datasets | `NavigationDatasetsTest` (3 tests: Small, Medium and Large against an independent count) |
| Graph classes | `ConnectedComponentsTest` (9 tests, including a path of 50 000 vertices to prove there is no stack overflow) |
| Planning option | `PlanningConsoleUITest` (9 tests: report, graph for other features, nothing loaded, unknown folder, 30 invalid rows, invalid folder name, flag off, unknown option, input ends) |

62 tests of this story (`ConnectedComponentsTest` 9, `NavigationReaderTest` 15, `NavigationGraphTest` 26, `NavigationDatasetsTest` 3, `PlanningConsoleUITest` 9), all passing on 10/12/2026 after the fix of BUG-01 (`mvn test`, JDK 21, `DB_URL` empty).

### How to run

From the `JavaApp` folder (the datasets are read from `data/esinf`):

```
mvn -q -B test -pl shared-library,app-three -am
mvn -pl app-three -am compile exec:java -Dexec.mainClass=com.example.appthree.PlanningMain
```

Then option 1 and the dataset.

---

## 📊 Operations and Complexity

V = vertices, E = segments, R = rows of `edges.csv`, S = spaces, P = parts.

| Step | Algorithm | Time | Memory |
| :--- | :--- | :---: | :---: |
| Read and validate | One pass per file; references checked with `HashSet`s | O(rows) | O(rows) |
| Merge repeated segments | `LinkedHashMap` keyed by the pair (smaller id, larger id) | O(R) | O(E) |
| Original graph | `MapGraph.addVertex` / `addEdge` (hash maps) | O(V + E) | O(V + E) |
| Connected parts | Breadth-first search with an explicit queue and a `HashSet` (`Algorithms.connectedComponents`) | O(V + E) | O(V) |
| Order of the parts | Sort by (vertices, connections, smallest id) | O(P log P) | O(P) |
| Spaces: belong, touch, reachable | One pass over `vertex_spaces`, locations and segments | O(rows) | O(rows) |
| Reference graph | Copy of the vertices and segments of the largest part | O(V + E) | O(V + E) |
| Internal map of a space | New graph with the vertices and inside segments of the space | O(V_s + E_s) | O(V_s + E_s) |

The complexity of each method is also written in its Javadoc. A recursive search was not used: a path of 50 000 vertices (and the Large dataset) would overflow the stack; the test `givenLongPath_whenConnectedComponents_thenNoStackOverflow` covers it.

### Empirical study (§7.2.3.1)

Median of 7 runs after 2 warm-ups. Windows 11, 12 processors, JDK 21.0.7, max heap 4 GB. Class `NavigationGraphStudy`:

```
java -cp shared-library/target/classes;shared-library/target/test-classes com.example.navigation.NavigationGraphStudy data/esinf 7
```

| Dataset | Vertices | Edge rows | Connections | Read (ms) | Graph + parts + keep largest (ms) | Parts only (ms) | Total (ms) | Heap (MB) |
|---|---:|---:|---:|---:|---:|---:|---:|---:|
| Small | 5 854 | 17 634 | 14 501 | 61 | 100 | 5 | 161 | 10.0 |
| Medium | 11 180 | 36 041 | 29 871 | 102 | 187 | 7 | 289 | 19.4 |
| Large | 40 238 | 141 253 | 115 353 | 471 | 969 | 28 | 1 441 | 71.7 |

From Small to Large, vertices grow 6.9 times and rows 8.0 times; time grows 8.9 times and memory 7.2 times. The growth is close to linear, as O(V + E) predicts. The search of the connected parts is a small part of the total (28 ms of 1 441 ms in the Large dataset); most of the time is reading the files and building the graph.

---

## 💬 Forum (ESINF clarifications) used in this story

- Repeated rows with different lengths: excluded and reported (D2). Edge percentage over the validated, merged edges (D4c). All location types outside the largest part are excluded.
- Unreachable spaces on the original graph with all stations: 15; spaces excluded from the operational network: 19 (D4c).
- Internal subgraph of a space: no vertical edges (D4b).
- USEI14 must use the reference graph (largest part); the original graph is kept by this story but is only an extra.
- Answered on 2026-12-04 (thread of Tiago Pinto, 2DJ02): `distance_m` does not have to be checked against the 3D distance of the vertices. Implemented as asked: only a finite `distance_m > 0` is checked.

---

# 🧪 QA & Test Documentation

QA #361 (Gonçalo Leite): see [qa-readme.md](./qa-readme.md) (22 test cases, one defect, BUG-01, fixed in the code and in D3).

---

## 🧩 Related Modules & Classes

- **Lesson graph (`shared-library`, `com.example.graph`):** `Graph`, `MapGraph`, `Algorithms.connectedComponents` and the other lesson classes
- **New (`shared-library`, `com.example.navigation`):** `NavigationReader`, `NavigationGraph`, `NavVertex`, `NavEdge`, `NavSpace`, `NavLocation`, `ComponentInfo`, `RemovalReport`, `DataIssue`
- **UI (`app-three`):** `PlanningConsoleUI` (option 1, `NAVIGATION_FLAG`), `PlanningMain`
- **Tests:** `ConnectedComponentsTest`, `NavigationReaderTest`, `NavigationGraphTest`, `NavigationDatasetsTest`, `PlanningConsoleUITest`, `NavigationGraphStudy`

---

## 🔄 Sequence Diagram

![Sequence diagram](sequence-diagram.svg)

(Source: `sequence-diagram.puml`)

Every arrow is a call in the current code, for option 1 of the Planning application: the reading of the files, the building of the original graph, the connected parts and the reference graph.

---

## 🤖 Generative AI Use

- **Tool:** Claude, used as support for the code, the tests and the documentation.

---

## 🏁 Definition of Done (DoD)

- [ ] Acceptance Criteria verified by someone other than the author (`qa-readme.md`, #361)
- [x] Javadoc and unit tests (TDD) written and passing (`mvn test`)
- [x] Unfinished code behind a feature flag, no failing tests in `main`
- [ ] Merged into `main` through a reviewed PR linked to this issue
- [x] `doc/USEI11/readme.md` complete, with the diagram (.puml + SVG)
- [ ] `qa-readme.md` complete (QA #361)
- [ ] Assigned Work table in `doc/readme.md` updated (DEV and QA)
- [x] Available from the Planning application menu (option 1)
- [x] Graph built with the classes of the ESINF lessons (§7.2.3)
- [x] Empirical study with the Small, Medium and Large datasets (§7.2.3.1)
- [x] Operations and complexity noted in the readme
- [x] Images and figures in SVG (NFR05)
- [x] Generative AI use declared (§3.6)
- [ ] Hours registered, sub-issues closed, Status set to Done
