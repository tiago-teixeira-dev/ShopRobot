# [USEI14] Cable infrastructure: minimum set of walkable segments that connects the mall

- **Priority:** P1
- **Story Points:** M (6.5 h: DEV 5.5 h + QA 1 h)
- **Sub-issues:** #381 to #386 (#386 is the QA, by Gonçalo Leite)
- **Module / Component:** `ESINF` / `shared-library` (graph module), `app-three` (Planning application)
- **Status:** To do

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
- [ ] **Dependencies Identified:** USEI11 (detailed graph, João Teixeira): vertices, edges with their length, edge id and space ids, and the original graph before keeping the largest component (A1).
- [ ] **ESINF lesson graph classes and the Small, Medium and Large datasets in the repository** (planning risk).
- [x] **Inputs/Outputs Mapped:** see the sections below.
- [x] **Estimation Complete:** Size M, sub-issues #381 to #386 (6.5 h).
- [ ] **Planning application option number agreed with USEI11** (D8).

---

## 💬 Customer Specifications & Clarifications

- The plan uses the **detailed** navigation graph built in USEI11 (AC1), not the reduced graph of USEI12.
- Only **existing** segments can be chosen; their length is `distance_m` of `edges.csv` (3D Euclidean distance, in metres).
- The chosen segments must keep **every part** of the graph connected with the **smallest total length** (AC2).
- If the graph is disconnected: one minimum set per part and the number of parts (AC3).
- Output: the chosen segments and the total length in metres (AC4).

### Assumptions (to be confirmed)

| ID | Assumption | Reason |
| :--- | :--- | :--- |
| A1 | USEI11 keeps only the **largest connected component** as the reference graph, so that graph has **one part**. The option can also run on the **original graph loaded from the files** (before the largest component is kept), where there are several parts. | The statement asks for several parts (AC3) but USEI11 removes them from the reference graph. Both graphs come from USEI11. **To ask in the forum** which one the statement means. |
| A2 | Vertical segments (elevators between levels) are segments like the others: they can carry a cable and their length is their `distance_m`. | `edges.csv` gives a length to every segment, horizontal or vertical. |
| A3 | Several records between the same two vertices (a segment shared by two spaces) are **one** segment. If the lengths differ, the shortest one is used. | Statement §7.2.3.1: such records may be one graph edge when the weights are equal, keeping the space ids. A cable is laid once. |
| A4 | A vertex with no segment is a part on its own, with no cable (length 0). | It is a connected component of one vertex. |

---

## ✅ Acceptance Criteria

- [ ] **AC1 - Detailed graph:** Given I am a System Planner and the detailed graph of USEI11, When I plan the cables, Then the plan uses that graph.
- [ ] **AC2 - Least total length:** Given I am a System Planner, When the plan is computed, Then the chosen existing segments keep every part of the graph connected with the smallest total length.
- [ ] **AC3 - Several parts:** Given I am a System Planner and a graph with several separate parts, When the plan is computed, Then a minimum set is found for each part and I see the number of parts.
- [ ] **AC4 - Plan shown:** Given I am a System Planner, When the plan is ready, Then I see the chosen segments and the total length in metres.

---

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | **Kruskal's algorithm**: sort all segments by length (shortest first) and take each one that joins two vertices that are not yet connected. | Kruskal gives a minimum spanning **forest** directly: run on a disconnected graph, it builds one tree per part with no extra work (AC3). Prim starts from one vertex and would have to be run again for each part. |
| **D2** | "Already connected?" is answered with a **Union-Find** (disjoint sets) over the vertices, with **path compression** and **union by size**. | Each check is almost O(1) (inverse Ackermann), so the sort is the most expensive part: O(E log E). |
| **D3** | **Number of parts** = number of sets left in the Union-Find at the end (= V − number of chosen segments). The parts are listed with their vertices, chosen segments and length. | AC3 without a second traversal of the graph; the identity `edges = V − parts` is also a check in the tests. |
| **D4** | **Ties** (segments with the same length) are broken by the ids of the two vertices (smallest first), so the result is always the same. | Several minimum forests may exist; the **total length is the same** for all of them. A fixed order makes the tests and the QA repeatable (sub-issue #381 "equal lengths"). |
| **D5** | The graph is the **ESINF lesson classes** (`Graph` / `MapGraph`) built by USEI11; this story only **reads** it (`vertices()`, `edges()`). The result is a new `CablePlan` object; the graph is not changed. | DoD: graph built with the ESINF lesson classes. The reference graph is used by other stories. |
| **D6** | `CablePlan` (record): chosen segments (`edge id`, the two vertices, length, space ids), number of parts, total length, and one `CablePart` per part (vertices, segments, length). | AC3, AC4: everything the screen and the QA need, tested without the console. |
| **D7** | Console: the summary (segments chosen of the total, parts, total length with 2 decimals, length per part) and then, if the System Planner answers `y`, every chosen segment. The full list is always written to `output/usei14-cable-plan.csv`. | The Large dataset has thousands of segments: the console stays readable and the full list is kept in a file (NFR03: integration through files). |
| **D8** | Planning application option (in `app-three`), number agreed with USEI11, with the choice of graph (A1): `1. Reference graph (largest part)`, `2. Original graph (all parts)`. Feature flag `feature.cablePlan`. Off: "This feature is not available yet." | Planning decision: graph module in `shared-library`, options in the Planning application. |
| **D9** | Lengths are added as `double` and shown with 2 decimals; comparisons of equal lengths use the exact value read from the file. | `distance_m` already has decimals; the error of adding thousands of doubles is far below 1 cm. |
| **D10** | Graph not loaded → `IllegalStateException("Load the navigation graph first.")`; empty graph → plan with 0 segments and 0 parts. | DoD asks for infeasible requests to be tested. |

---

## 🛠️ Implementation

| Class | Module | Responsibility |
| :--- | :--- | :--- |
| `UnionFind<V>` | `shared-library`, `com.example.graph.cable` | `find`, `union` (by size), `count` of sets (D2). Generic, reusable. |
| `CableSegment` (record) | `shared-library`, `com.example.graph.cable` | Edge id, vertex A, vertex B, length, space ids (D6). |
| `CablePart` (record) | `shared-library`, `com.example.graph.cable` | Vertices of one part, its segments and its length (AC3). |
| `CablePlan` (record) | `shared-library`, `com.example.graph.cable` | All segments, number of parts, total length, parts (AC3, AC4). |
| `CablePlanner` | `shared-library`, `com.example.graph.cable` | `plan(graph)`: Kruskal with Union-Find (AC1, AC2, AC3, D1 to D4). |
| `CablePlanCsvWriter` | `shared-library`, `com.example.graph.cable` | Writes `output/usei14-cable-plan.csv` (D7). |
| `CablePlanUI` | `app-three`, `com.example.appthree.ui` | Asks the graph (A1), prints the summary and, on `y`, the segments (AC4, D7). |
| Planning menu (USEI11) | `app-three` | New option behind `feature.cablePlan` (D8). |
| `CablePlannerBenchmark` | `shared-library`, `src/test` | Empirical study with the three datasets (#384). |

### Skeletons

```java
public final class CablePlanner {

    /** AC1 to AC3: minimum spanning forest of the graph (Kruskal + Union-Find). */
    public static CablePlan plan(Graph<NavVertex, NavEdge> graph) {
        // TODO D10: graph null → IllegalStateException
        // 1. one segment per pair of vertices, the shortest (A3)
        // 2. sort by length, then by the ids of the two vertices (D4)
        // 3. uf = new UnionFind<>(graph.vertices())
        // 4. for each segment: if uf.union(a, b) → chosen.add(segment)
        // 5. parts = group the vertices by uf.find(v) (D3); total = sum of the lengths
        return null;
    }
}
```

```java
public final class UnionFind<V> {
    private final Map<V, V> parent = new HashMap<>();
    private final Map<V, Integer> size = new HashMap<>();
    private int count;

    public V find(V v) { /* TODO: path compression */ return null; }

    /** Joins the sets of a and b; false if they were already together. */
    public boolean union(V a, V b) { /* TODO: smaller set under the bigger one */ return false; }

    public int count() { return count; }
}
```

`NavVertex` and `NavEdge` are the vertex and edge types of the USEI11 graph (names to confirm with USEI11).

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USEI11:** detailed navigation graph (reference graph and original graph, A1), edge length, edge id and space ids; Planning application menu.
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
Cable plan (original graph, Small dataset)
Segments chosen: 812 of 1490
Parts: 3
Total length: 6542.31 m
  Part 1: 790 vertices, 789 segments, 6390.02 m
  Part 2:  22 vertices,  21 segments,  151.29 m
  Part 3:   3 vertices,   2 segments,    1.00 m
The full plan was saved in output/usei14-cable-plan.csv.
Show every chosen segment? (y/n)
```

(The numbers are only an example; the real ones come from the datasets.)

---

## ⚠️ Edge Cases

- **Graph not loaded:** "Load the navigation graph first." (D10).
- **Empty graph:** 0 segments, 0 parts, 0.00 m.
- **One vertex, no segments:** 1 part, 0 segments, 0.00 m (A4).
- **Several parts (AC3):** one tree per part; number of parts shown.
- **Segments with the same length (D4):** always the same choice; the total length does not depend on it.
- **Two records between the same vertices (A3):** one segment, the shortest.
- **Reference graph (one part):** "Parts: 1".

---

## 🚧 Known Limitations

- **Straight segments of the navigation graph:** the real path of a cable tray (walls, ceilings) is not modelled; the length is the length of the walkable segment.
- **One minimum forest:** when several exist (equal lengths), only one is shown (D4).
- **Which graph (A1):** the answer of the forum may remove option 2.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC1, AC2) | Load the Small dataset, option, graph 1 | Parts: 1; segments = vertices − 1; total length shown |
| **TC-02** (AC3) | Same with graph 2 | Parts = number of components of USEI11; one line per part |
| **TC-03** (AC4) | Answer `y` | Every chosen segment with its length; CSV written |
| **TC-04** (D10) | Option before loading the graph | "Load the navigation graph first." |
| **TC-05** (D8) | `-Dfeature.cablePlan=false` | "This feature is not available yet." |

### Automated tests (planned, TDD #381)

| Test class | Tests |
| :--- | :--- |
| `UnionFindTest` | `findOfNewVertexIsItself`, `unionJoinsTwoSets`, `unionOfSameSetIsFalse`, `countDecreasesOnUnion` |
| `CablePlannerTest` | `AC2_oneComponentMinimumLength`, `AC2_edgesAreVerticesMinusOne`, `AC2_noCycleIsChosen`, `AC3_severalComponentsOneTreeEach`, `AC3_numberOfParts`, `singleVertexIsOnePartWithNoCable`, `emptyGraph`, `equalLengthsAlwaysSameChoice`, `parallelSegmentsUseTheShortest`, `graphNotLoadedIsRefused`, `totalEqualsBruteForceOnSmallGraph`, `graphIsNotChanged` |
| `CablePlanCsvWriterTest` | `writesOneLinePerSegment` |
| `CablePlanUITest` | `AC4_summaryIsPrinted`, `answerYesPrintsSegments`, `flagOffShowsMessage` |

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
| Read the segments, keep the shortest per pair (A3) | O(E) | O(E) | `HashMap` keyed by the pair of vertices |
| Sort the segments (D4) | **O(E log E)** | O(E) | `List.sort` (TimSort) with a `Comparator` |
| Union-Find: create | O(V) | O(V) | two `HashMap`s (parent, size) |
| Kruskal loop | O(E · α(V)) | O(V) | α = inverse Ackermann, ≤ 4 in practice |
| Group the parts (D3) | O(V + V − P) | O(V) | `HashMap` from root to part |
| **Total** | **O(E log E)** | **O(V + E)** | the sort dominates |

- **Why Kruskal and not Prim:** both are O(E log V) on a sparse graph, but Kruskal builds the forest of a disconnected graph in one run (AC3) and its result does not depend on a start vertex.
- **Why Union-Find:** without it, each "already connected?" would need a BFS/DFS, O(V) per segment, O(E · V) in total.
- **Graph (ESINF lessons, `MapGraph`):** adjacency maps; `edges()` gives every segment once in O(E). The navigation graph is sparse (each point has a few neighbours), so maps use much less memory than a matrix.

### Empirical study (§7.2.3.1)

Measured with `CablePlannerBenchmark`: warm-up runs, then the mean of 10 runs (`System.nanoTime`); memory = used heap (`totalMemory − freeMemory`) after `System.gc()`, before and after the plan. Both graphs of A1.

| Dataset | V (vertices) | E (segments) | Parts | Time (ms) | Memory (MB) | Time / (E log₂ E) |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| Small (10 m) | | | | | | |
| Medium (5 m) | | | | | | |
| Large (2 m) | | | | | | |

The last column should stay nearly constant if the time grows as O(E log E). Conclusion: to be written after the measurements (#384).

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USEI14 Cable infrastructure](./qa-readme.md)

---

## 🧩 Related Modules & Classes

- **Graph module (`shared-library`, `com.example.graph.cable`):** `UnionFind`, `CableSegment`, `CablePart`, `CablePlan`, `CablePlanner`, `CablePlanCsvWriter`
- **ESINF lesson classes:** `Graph`, `MapGraph`, `Edge`
- **UI (`app-three`):** `CablePlanUI` (new), Planning menu (USEI11)
- **Tests:** `UnionFindTest`, `CablePlannerTest`, `CablePlanCsvWriterTest`, `CablePlanUITest`, `CablePlannerBenchmark`

### Flow of a plan

```
Planning option (USEI14)
└─ CablePlanUI.run(navigation)
   ├─ asks the graph: reference or original     ← A1
   ├─ CablePlanner.plan(graph)                   ← AC1
   │  ├─ shortest segment per pair               ← A3
   │  ├─ sort by length, then vertex ids         ← D4
   │  ├─ Kruskal with UnionFind                  ← AC2
   │  └─ group by root → parts                   ← AC3
   ├─ CablePlanCsvWriter.write(plan)             ← D7
   └─ prints the summary, and the segments on y  ← AC4
```

---

## 🔄 Sequence Diagram

To be added with the code (`sequence-diagram.puml` + `sequence-diagram.svg`, #385).

---

## 🤖 Generative AI Use

- **Tool:** Claude (Anthropic).
- **Purpose:** support for this documentation (structure, decisions, complexity and planned tests). The author reviewed every decision.

---

## 🏁 Definition of Done (DoD)

- [ ] Acceptance Criteria verified by someone other than the author (`doc/USEI14/qa-readme.md`, #386)
- [ ] Javadoc and unit tests (TDD) written and passing (`mvn clean verify`), including boundary cases and infeasible requests (§7.2.3.3)
- [ ] Unfinished code behind a feature flag, no failing tests in `main` (D8)
- [ ] Graph built with the classes of the ESINF lessons (§7.2.3.3)
- [ ] Technical report in this readme: data structures and algorithms with their justification, time complexity, assumptions and limitations (§7.2.3.3)
- [ ] Empirical study with the Small, Medium and Large datasets: execution time and memory (§7.2.3.1)
- [ ] `doc/USEI14/qa-readme.md` complete
- [ ] Assigned Work table in `doc/readme.md` updated (DEV and QA)
- [ ] Available from the Planning application menu
- [ ] Images and figures in SVG (NFR05)
- [ ] Estimate (h) and Spent (h) filled in the story and its sub-issues
