# [USEI14] Cable infrastructure: minimum set of walkable segments that connects the mall

- **Priority:** P1
- **Story Points:** M (6.5 h: DEV 5.5 h + QA 1 h)
- **Sub-issues:** #381 to #386 (#386 is the QA, by Gonçalo Leite)
- **Module / Component:** `ESINF` / `shared-library` (`com.example.graph`: `Algorithms.kruskal`, `UnionFind`; `com.example.navigation.cable`), `app-three` (Planning application, option 2)
- **Status:** Done (QA #386 by Gonçalo Leite on 2026-12-12: Pass with remarks; see [qa-readme.md](./qa-readme.md))

---

## 👤 User Story Description

**As a** System Planner,
**I want** the set of existing walkable segments that connects every point of the mall with the least total length,
**So that** the cable trays of the communication network use as little cable as possible.

The cables follow the walkable segments (edges) of the detailed navigation graph of USEI11. The system chooses some of those segments so that every point (vertex) stays connected, with the smallest total length: a **minimum spanning tree**. If the graph has several separate parts (connected components), a minimum tree is found for each part, which gives a **minimum spanning forest**, and the number of parts is reported. The result lists the chosen segments and the total length in metres.

**Source:** Project statement, Sprint 3, USEI14. Persona: "Infrastructure Administrator" in the statement = System Planner.

---

## 🚦 Definition of Ready (DoR)

- [x] **Clear User Story:** *As a / I want / So that* format, persona System Planner.
- [x] **Acceptance Criteria Defined:** AC1 to AC4, copied from the issue.
- [x] **Dependencies Identified:** USEI11 (detailed graph, João Teixeira), done: `Graph<NavVertex, NavEdge>` with `edgeId`, `distanceM` and `spaceIds`, and both `referenceGraph()` and `originalGraph()` (A1).
- [x] **ESINF lesson graph classes and the Small, Medium and Large datasets in the repository** (`com.example.graph`, `data/esinf/{small,medium,large}`).
- [x] **Inputs/Outputs Mapped:** see the sections below.
- [x] **Estimation Complete:** Size M, sub-issues #381 to #386 (6.5 h).
- [x] **Planning application option number agreed with USEI11:** option 2 of `PlanningConsoleUI` (D8).

---

## 💬 Customer Specifications & Clarifications

- The plan uses the **detailed** navigation graph built in USEI11 (AC1), not the reduced graph of USEI12.
- Only **existing** segments can be chosen; their length is `distance_m` of `edges.csv` (3D Euclidean distance, in metres).
- The chosen segments must keep **every part** of the graph connected with the **smallest total length** (AC2).
- If the graph is disconnected: one minimum set per part and the number of parts (AC3).
- Output: the chosen segments and the total length in metres (AC4).

### Assumptions

| ID | Assumption | Reason |
| :--- | :--- | :--- |
| A1 | USEI11 keeps two graphs: `referenceGraph()`, only the **largest connected component** (one part), and `originalGraph()`, everything read from the files (several parts). The option runs on the **reference graph** by default (Enter or `1`); the original graph is an extra (`2`). | **Forum answer:** USEI14 uses the reference graph, like the other planning features; the original graph is kept as an extra, because it is the one that shows AC3 (several parts) working. Both graphs exist in `NavigationGraph`. |
| A2 | Vertical segments (elevators between levels) are segments like the others: they can carry a cable and their length is their `distance_m`. | `edges.csv` gives a length to every segment, horizontal or vertical. |
| A3 | Several records between the same two vertices never reach USEI14: USEI11 (`NavigationGraph.mergeSegments`) already merges them into **one** segment that keeps all its spaces, and when their lengths differ it leaves all of them out and reports them as invalid records (teacher's answer in the forum). The lesson `MapGraph` also refuses a second edge between the same two vertices. | So there is no "shortest of several segments" to choose, and the planned test `parallelSegmentsUseTheShortest` was dropped. |
| A4 | A vertex with no segment is a part on its own, with no cable (length 0). | It is a connected component of one vertex. |

---

## ✅ Acceptance Criteria

- [x] **AC1 - Detailed graph:** Given I am a System Planner and the detailed graph of USEI11, When I plan the cables, Then the plan uses that graph.
- [x] **AC2 - Least total length:** Given I am a System Planner, When the plan is computed, Then the chosen existing segments keep every part of the graph connected with the smallest total length.
- [x] **AC3 - Several parts:** Given I am a System Planner and a graph with several separate parts, When the plan is computed, Then a minimum set is found for each part and I see the number of parts.
- [x] **AC4 - Plan shown:** Given I am a System Planner, When the plan is ready, Then I see the chosen segments and the total length in metres.

The boxes mark the acceptance criteria implemented by the developer; the verification is in [qa-readme.md](./qa-readme.md).

---

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | **Kruskal's algorithm**: sort all segments by length (shortest first) and take each one that joins two vertices that are not yet connected. Implemented as the generic `Algorithms.kruskal(Graph<V, E>, Comparator<E>)` in the lesson algorithms, next to `connectedComponents`, which returns a new undirected `MapGraph` with every vertex and only the edges of the forest. | Kruskal gives a minimum spanning **forest** directly: run on a disconnected graph, it builds one tree per part with no extra work (AC3). Prim starts from one vertex and would have to be run again for each part. In `Algorithms` the algorithm is generic and reusable; the rules of this story stay in `CablePlanner`. |
| **D2** | "Already connected?" is answered with a generic **Union-Find** (`com.example.graph.UnionFind<V>`, disjoint sets) over the vertices, with **path compression** and **union by size**. `find` is iterative (two passes: find the root, then point the path at it) and elements are compared with `equals`. | Each check is almost O(1) (inverse Ackermann), so the sort is the most expensive part: O(E log E). No recursion, so no stack overflow on long paths; `HashMap`s because the vertex ids are not 0..n-1. |
| **D3** | **Parts** = connected components of the forest (`Algorithms.connectedComponents`), so their number is V − number of chosen segments. They are **numbered like USEI11**: most vertices first, then most connections in the graph, then the smallest vertex id. | AC3; "Part N" means the same part in options 1 and 2 of the Planning application. The identity `segments = V − parts` is also a check in the tests. |
| **D4** | **Ties** (segments with the same length) are broken by the **smaller** and then the **larger** id of the two vertices of the segment (`Math.min` / `Math.max` of `vertexA` and `vertexB`), so the result is always the same. | Several minimum forests may exist; the **total length is the same** for all of them. A fixed order makes the tests and the QA repeatable. `NavEdge` does not check that `vertexA < vertexB` (only `mergeSegments` does), so the order does not rely on it. |
| **D5** | The graph is `Graph<NavVertex, NavEdge>` of the **ESINF lesson classes** (`MapGraph`) built by USEI11; this story only **reads** it. The undirected `MapGraph` keeps each segment in both directions (`numEdges()` = 2 × segments): in Kruskal the second direction always finds its ends already joined, so each segment is taken once. The result is a new `CablePlan`; the graph is not changed. | DoD: graph built with the ESINF lesson classes. The reference graph is used by other stories. `g.key()` is not used to remove the duplicates because it is O(V) in the lesson classes. |
| **D6** | `CablePlan(parts)` and `CablePart(vertices, segments)` (records). The chosen segments are the `NavEdge`s of USEI11 (no `CableSegment` copy). The number of parts, the list of segments and the lengths are methods worked out from the parts. | AC3, AC4. `NavEdge` already has the edge id, the two vertices, the length and the spaces (DRY). Values worked out from the parts can never disagree with them. |
| **D7** | Console: the summary (segments chosen of the total, parts, total length with 2 decimals, length per part) and then, if the System Planner answers `y`, every chosen segment. The full list is always written to `output/usei14-cable-plan.csv`. | The Large dataset has thousands of segments: the console stays readable and the full list is kept in a file (NFR03: integration through files). |
| **D8** | Option **2** of the Planning application (`PlanningConsoleUI`, `app-three`), with the choice of graph (A1): `1. Reference graph (largest part)`, `2. Original graph (all parts)`. Feature flag `feature.cablePlan`, on by default like the other flags. Off: "This feature is not available yet." | Planning decision: graph module in `shared-library`, options in the Planning application. |
| **D9** | Lengths are added as `double` and shown with 2 decimals; comparisons of equal lengths use the exact value read from the file. | `distance_m` already has decimals; the error of adding thousands of doubles is far below 1 cm. |
| **D10** | Graph `null` → `IllegalArgumentException("Load the navigation graph first.")`; directed graph → `IllegalArgumentException("The cable plan needs an undirected graph.")`; empty graph → plan with 0 segments and 0 parts. In the Planning application, no graph loaded → "Load the navigation graph first." | DoD asks for infeasible requests to be tested. A null or directed graph is an invalid argument; a spanning tree is only defined for an undirected graph. |

---

## 🛠️ Implementation

| Class | Module | Responsibility |
| :--- | :--- | :--- |
| `Algorithms.kruskal` | `shared-library`, `com.example.graph` | Generic Kruskal: minimum spanning forest of an undirected graph (D1). |
| `UnionFind<V>` | `shared-library`, `com.example.graph` | `find` (iterative, path compression), `union` (by size), `count` of sets (D2). Generic, reusable. |
| `CablePart` (record) | `shared-library`, `com.example.navigation.cable` | Vertices of one part (by id), its chosen segments (`NavEdge`, in Kruskal's order) and its length (AC3). |
| `CablePlan` (record) | `shared-library`, `com.example.navigation.cable` | The parts; number of parts, all chosen segments and total length (AC3, AC4). |
| `CablePlanner` | `shared-library`, `com.example.navigation.cable` | `plan(graph)`: order of the segments (D4), `Algorithms.kruskal`, parts numbered like USEI11 (AC1 to AC3, D3, D10). |
| `CablePlanCsvWriter` | `shared-library`, `com.example.navigation.cable` | Writes `output/usei14-cable-plan.csv` (D7). |
| `CablePlanUI` | `app-three`, `com.example.appthree.ui` | Asks the graph (A1), prints the summary and, on `y`, the segments (AC4, D7). |
| `PlanningConsoleUI` (USEI11) | `app-three`, `com.example.appthree.ui` | New option 2 behind `feature.cablePlan` (D8). |
| `CablePlannerBenchmark` | `shared-library`, `src/test` | Empirical study with the three datasets (#384). |

### Main signatures

```java
// com.example.graph
public static <V, E> Graph<V, E> Algorithms.kruskal(Graph<V, E> g, Comparator<E> ce)

public final class UnionFind<V> {
    public UnionFind(Collection<V> elements)
    public V find(V element)              // IllegalArgumentException if unknown
    public boolean union(V a, V b)        // false if already together
    public int count()
}

// com.example.navigation.cable
public record CablePart(List<NavVertex> vertices, List<NavEdge> segments) { double lengthM() }
public record CablePlan(List<CablePart> parts) { int numberOfParts(); List<NavEdge> segments(); double totalLengthM() }
public static CablePlan CablePlanner.plan(Graph<NavVertex, NavEdge> graph)
```

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USEI11 (done):** detailed navigation graph (reference graph and original graph, A1), edge length, edge id and space ids; Planning application menu.
- **ESINF lessons:** `Graph`, `MapGraph`, `Edge` classes in the repository.
- **Datasets:** Small, Medium and Large CSV files in the repository.

### Downstream Dependencies (Impacted by this story)
- **None** in Sprint 3.

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| Navigation graph | USEI11 graph | Yes | Planning application (loaded) | vertices and segments with `distance_m` |
| Graph to use | `1` / `2` | Yes | Console | reference (one part) or original (all parts), A1 |
| Show all segments | `y` / `n` | Yes | Console | D7 |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| Summary | text | Console | segments chosen, parts, total length, length per part |
| Chosen segments | text | Console (on `y`) | `E0123  V0045 – V0046  4.87 m  (S012)` |
| Full plan | CSV | `output/usei14-cable-plan.csv` | `part;edge_id;vertex_a;vertex_b;distance_m;space_ids` |
| Messages | text | Console | "Load the navigation graph first.", "This feature is not available yet." |

Example of the summary:

```
Graph: 1 Reference graph (largest part), 2 Original graph (all parts) [1]: 1
Cable plan (reference graph)
Segments chosen: 5359 of 13453
Parts: 1
Total length: 16422.70 m
  Part 1: 5360 vertices, 5359 segments, 16422.70 m
The full plan was saved in output/usei14-cable-plan.csv.
Show every chosen segment? (y/n): y
  Part 1  E<id>  V<a> - V<b>  <length> m  (<spaces>)
  ...
```

(Small dataset. With graph `2`, the original graph, the plan has 18 parts and 5 836 segments, 18 299.24 m; see the empirical study.)

---

## ⚠️ Edge Cases

- **Graph not loaded:** "Load the navigation graph first." (D10).
- **Empty graph:** 0 segments, 0 parts, 0.00 m.
- **One vertex, no segments:** 1 part, 0 segments, 0.00 m (A4).
- **Several parts (AC3):** one tree per part; number of parts shown.
- **Segments with the same length (D4):** always the same choice; the total length does not depend on it.
- **Two records between the same vertices (A3):** already merged (or left out) by USEI11; each segment is counted once although the lesson graph keeps it in both directions (D5).
- **Directed graph:** refused (D10).
- **Reference graph (one part):** "Parts: 1".

---

## 🚧 Known Limitations

- **Straight segments of the navigation graph:** the real path of a cable tray (walls, ceilings) is not modelled; the length is the length of the walkable segment.
- **One minimum forest:** when several exist (equal lengths), only one is shown (D4).
- **Which graph (A1):** the reference graph is the default, as the forum answered; the original graph stays as an extra choice.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC1, AC2) | Load the Small dataset, option, graph 1 | Parts: 1; segments = vertices − 1; total length shown |
| **TC-02** (AC3) | Same with graph 2 | Parts = number of components of USEI11; one line per part |
| **TC-03** (AC4) | Answer `y` | Every chosen segment with its length; CSV written |
| **TC-04** (D10) | Option before loading the graph | "Load the navigation graph first." |
| **TC-05** (D8) | `-Dfeature.cablePlan=false` | "This feature is not available yet." |

### Automated tests

The tests were written first (#381) against stubs that threw `UnsupportedOperationException`, so all of them failed until #382.

| Test class | Tests |
| :--- | :--- |
| `UnionFindTest` (8) | `givenNewElements_whenCreated_thenEachElementIsItsOwnSet`, `givenTwoSeparateElements_whenUnion_thenSameSet`, `givenElementsAlreadyTogether_whenUnion_thenFalseAndCountUnchanged`, `givenNElements_whenUnionsSucceed_thenCountDecreasesByOne`, `givenNoElements_whenCreated_thenCountIsZero`, `givenRepeatedElements_whenCreated_thenEachIsCountedOnce`, `givenUnknownElement_whenFindOrUnion_thenIllegalArgument`, `givenManyElements_whenAllJoinedInAChain_thenOneSet` (200 000 elements) |
| `KruskalTest` (4) | minimum forest of a generic graph with three parts, same parts as the graph, directed graph refused, graph not changed |
| `CablePlannerTest` (14) | AC2: one component, a 4×4 grid gives a spanning tree, total length equal to a brute-force minimum on 40 random graphs (fixed seed, so repeatable); AC3: the three parts of the example below, segments = V − parts, parts numbered like USEI11; single vertex, empty graph, equal lengths always give the same choice, segment with the larger id first (D4), each segment counted once, null and directed graph refused, graph not changed |
| `CablePlanOnNavigationGraphTest` (2) | AC1 on the USEI11 graph (`NavFixture`): original graph (3 parts numbered like `components()`, 16.5 m) and reference graph (1 part) |
| `CablePlanCsvWriterTest` (4) | header and one line per segment with its part, folder created, file replaced |
| `CablePlanUITest` (8) | summary of the reference and the original graph, CSV saved, segments shown only on `y`, invalid graph option, no graph loaded |
| `PlanningCablePlanOptionTest` (4) | option 2 in the Planning menu, before and after loading the graph, feature flag off |

Small example used in the tests (lengths in metres):

```
Part 1:  A —1— C,  B —2— C,  A —4— B,  B —5— D,  C —8— D
Part 2:  E —3— F
Part 3:  G (alone)
```

Kruskal, shortest first: A–C (1) ✔, B–C (2) ✔, E–F (3) ✔, A–B (4) ✘ (A and B already connected), B–D (5) ✔, C–D (8) ✘.
Result: 4 segments (= 7 vertices − 3 parts), 3 parts, total length 1 + 2 + 3 + 5 = **11 m** (part 1: 8 m, part 2: 3 m, part 3: 0 m).

---

## 📊 Data Structures, Algorithms and Complexity

V = vertices, E = segments of the graph, P = parts.

| Operation | Time | Space | Notes |
| :--- | :---: | :---: | :--- |
| Copy the edges of the graph (both directions, D5) | O(E) | O(E) | `ArrayList` of `graph.edges()` |
| Sort the segments (D4) | **O(E log E)** | O(E) | `List.sort` (TimSort) with a `Comparator` |
| Union-Find: create | O(V) | O(V) | two `HashMap`s (parent, size) |
| Kruskal loop | O(E · α(V)) | O(V) | α = inverse Ackermann, ≤ 4 in practice |
| Parts of the forest (D3) | O(V log V + E) | O(V) | `Algorithms.connectedComponents` (BFS) on the forest; vertices of each part sorted by id |
| **Total** | **O(E log E + V log V)** | **O(V + E)** | the sort of the segments dominates |

- **Why Kruskal and not Prim:** both are O(E log V) on a sparse graph, but Kruskal builds the forest of a disconnected graph in one run (AC3) and its result does not depend on a start vertex.
- **Why Union-Find:** without it, each "already connected?" would need a BFS/DFS, O(V) per segment, O(E · V) in total.
- **Graph (ESINF lessons, `MapGraph`):** adjacency maps; `edges()` gives every segment once in O(E). The navigation graph is sparse (each point has a few neighbours), so maps use much less memory than a matrix.

### Empirical study (§7.2.3.1)

Measured with `CablePlannerBenchmark` (`shared-library`, `src/test`; not a JUnit test). Each dataset is loaded once; then only `CablePlanner.plan` is timed: 3 warm-up runs, then the **mean of 10 runs** (`System.nanoTime`). Memory kept = used heap after `System.gc()` with the plan alive minus without it. Memory allocated = bytes allocated by one plan while it runs (`ThreadMXBean`), released when the plan is ready. Both graphs of A1.

```
java -cp shared-library/target/classes;shared-library/target/test-classes com.example.navigation.cable.CablePlannerBenchmark data/esinf 10
```

Machine: JDK 21.0.13, 2 processors, max heap 1.5 GB (Linux).

| Dataset | Graph | V (vertices) | E (segments) | Parts | Chosen | Total (m) | Time (ms) | Memory kept (MB) | Memory allocated (MB) | Time / (E log₂ E) (ns) |
| :--- | :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Small | reference | 5 360 | 13 453 | 1 | 5 359 | 16 422.70 | 19.6 | 0.0 | 4.8 | 106.0 |
| Small | original | 5 854 | 14 501 | 18 | 5 836 | 18 299.24 | 18.9 | 0.0 | 4.9 | 94.1 |
| Medium | reference | 10 179 | 27 474 | 1 | 10 178 | 24 990.95 | 36.2 | 0.1 | 8.7 | 89.3 |
| Medium | original | 11 180 | 29 871 | 18 | 11 162 | 27 935.45 | 37.7 | 0.1 | 9.5 | 85.0 |
| Large | reference | 36 377 | 104 897 | 1 | 36 376 | 53 659.31 | 124.9 | 0.3 | 31.7 | 71.4 |
| Large | original | 40 238 | 115 353 | 18 | 40 220 | 59 898.47 | 168.7 | 0.3 | 34.7 | 87.0 |

- **Correctness check:** in every line, chosen segments = V − parts (D3), and the original graph has the 18 parts of USEI11.
- **Time:** from Small to Large the segments grow about 7.8 times and the time about 6.4 to 8.9 times. The last column stays in the same range (about 70 to 106 ns), with no growing trend, which agrees with O(E log E): the sort of the segments dominates. The small differences come from the JVM (JIT, garbage collector), not from the algorithm.
- **Memory:** the plan itself keeps almost nothing (0.3 MB in the Large dataset), because it only points to vertices and segments that already exist in the graph. While it runs, it allocates memory that grows linearly with V + E (about 0.3 KB per segment: the sorted list of the 2E edges, the Union-Find maps and the forest graph), O(V + E) as expected.
- **Even the Large dataset takes less than 0.2 s**, so the option answers at once in the Planning application.

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USEI14 Cable infrastructure](./qa-readme.md)

---

## 🧩 Related Modules & Classes

- **Graph module (`shared-library`, `com.example.graph`):** `Algorithms.kruskal`, `UnionFind`
- **Cable plan (`shared-library`, `com.example.navigation.cable`):** `CablePart`, `CablePlan`, `CablePlanner`, `CablePlanCsvWriter`
- **ESINF lesson classes:** `Graph`, `MapGraph`, `Edge`
- **UI (`app-three`):** `CablePlanUI` (new), option 2 of `PlanningConsoleUI` (USEI11)
- **Tests:** `UnionFindTest`, `KruskalTest`, `CablePlannerTest`, `CablePlanOnNavigationGraphTest`, `CablePlanCsvWriterTest`, `CablePlanUITest`, `CablePlannerBenchmark`

### Flow of a plan

```
Planning option 2 (USEI14)
└─ CablePlanUI.run(navigationGraph)
   ├─ asks the graph: reference or original          ← A1
   ├─ CablePlanner.plan(graph)                        ← AC1
   │  ├─ Algorithms.kruskal(graph, SHORTEST_FIRST)    ← AC2, D1, D4
   │  │  └─ UnionFind.union(a, b) for each segment    ← D2
   │  └─ connectedComponents(forest) → parts          ← AC3, D3
   ├─ CablePlanCsvWriter.write(plan)                  ← D7
   └─ prints the summary, and the segments on y       ← AC4
```

---

## 🔄 Sequence Diagram

![Sequence diagram of USEI14](./sequence-diagram.svg)

Source: [sequence-diagram.puml](./sequence-diagram.puml)

---

## 🤖 Generative AI Use

- **Tool:** Claude (Anthropic).
- **Purpose:** support for this documentation (structure, decisions, complexity, tests and sequence diagram) and for the code of #381 to #384 (tests, `UnionFind`, `Algorithms.kruskal`, `CablePlanner`, `CablePlanCsvWriter`, `CablePlanUI`, option 2, benchmark). The author reviewed every decision and changed some of them (Kruskal in `Algorithms`, ties by the smaller and larger vertex id, comments on every test helper).

---

## 🏁 Definition of Done (DoD)

- [x] Acceptance Criteria verified by someone other than the author (`doc/USEI14/qa-readme.md`, #386)
- [x] Javadoc and unit tests (TDD) written and passing (`mvn clean verify`), including boundary cases and infeasible requests (§7.2.3.3)
- [x] Unfinished code behind a feature flag (`feature.cablePlan`, D8); the 44 USEI14 tests pass (the only failure in `main` on Windows is `option10SearchesTheLoadedMap`, of another story)
- [x] Graph built with the classes of the ESINF lessons (§7.2.3.3)
- [x] Technical report in this readme: data structures and algorithms with their justification, time complexity, assumptions and limitations (§7.2.3.3)
- [x] Empirical study with the Small, Medium and Large datasets: execution time and memory (§7.2.3.1)
- [x] `doc/USEI14/qa-readme.md` complete
- [x] Assigned Work table in `doc/readme.md` updated (DEV and QA)
- [x] Available from the Planning application menu
- [x] Images and figures in SVG (NFR05)
- [x] Estimate (h) and Spent (h) filled in the story and its sub-issues
