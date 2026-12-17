# [USEI12] Reduced navigation graph and shortest-path distance matrix

- **Priority:** P0
- **Story Points:** L (10.5 h)
- **Spent:** 6.3 h = DEV 5.5 h (#363 1 h, #364 0.5 h, #365 1 h, #366 1 h, #367 0.5 h, #368 1 h, #369 0.5 h) + QA 0.8 h (#370)
- **Sub-issues:** #363 to #370 (#370 is the QA, by João Teixeira)
- **Module / Component:** `ESINF` / `shared-library` (`com.example.navigation.reduced`), `app-three` (Planning application, option 3)
- **Status:** Done (QA #370 by João Teixeira on 2026-12-13: Pass with remarks; see [qa-readme.md](./qa-readme.md))

---

## 👤 User Story Description

**As a** System Operator,
**I want** a smaller map that keeps only the important points of the mall, with the shortest distance between every pair of them,
**So that** distances can be found quickly when delivery routes are planned.

From the detailed graph of USEI11, the system keeps only the **relevant points**: entrances, robot stations, delivery spots, and the points that connect spaces or levels. Two relevant points are linked when a path of the detailed graph joins them, and the link has the length of that path, so connectivity and shortest distances stay the same. The reduced graph is built **without** first computing all the shortest distances. Then the shortest distance between every pair of its points is computed and kept in a **matrix**. Both are built when the network is loaded and kept in memory while it does not change. The system shows the size of both graphs and how much smaller the reduced one is.

**Source:** Project statement, Sprint 3, USEI12. Persona: "Logistics Operator" in the statement = System Operator.

---

## 🚦 Definition of Ready (DoR)

- [x] **Clear User Story:** *As a / I want / So that* format, persona System Operator.
- [x] **Acceptance Criteria Defined:** AC1 to AC8, copied from the issue.
- [x] **Dependencies Identified:** USEI11 (detailed graph, reference graph, locations, spaces, edge kinds), done.
- [x] **ESINF lesson graph classes and the Small, Medium and Large datasets in the repository** (`com.example.graph`, `data/esinf/{small,medium,large}`).
- [x] **Inputs/Outputs Mapped:** see the sections below.
- [x] **Estimation Complete:** sub-issues #363 to #370.
- [x] **Planning application option number:** option 3 of `PlanningConsoleUI` (D9).

---

## 💬 Customer Specifications & Clarifications

Answers of the teacher in the ESINF forum that apply to this story:

| Forum | Question | Answer used |
| :--- | :--- | :--- |
| "Relevant vertices in USEI12" (02/12) | Which vertices are relevant? | The union of: the vertices of `locations.csv`; the vertices of **two or more spaces** in `vertex_spaces.csv` (shared vertices); the **ends of the vertical edges**. Only the vertices of the reference graph count (D2). |
| Vertical edges (d=8240) | Are the vertical edges kept? | Yes, they must be kept in the reduced graph: their ends are relevant, so each one becomes a link (D2). |
| Reference graph (d=8232) | Which graph is reduced? | The reference graph (largest connected component), but the algorithm must work on a **disconnected** graph too, checked with unit tests (D1, tests AC3). |
| Edge count (d=8168) | How are edges counted? | After the repeated records are merged by USEI11; the lesson graph keeps each link in both directions, so the number shown is links, not directed edges (D7). |
| "USEI12 – Algorithm and structure for the shortest-path distance matrix" (d=8598, 15/12) | Must the matrix use Floyd-Warshall (`minDistGraph`) and `MatrixGraph`? | Neither is required: the algorithm and the structure are a choice of the team, justified by the complexity, measured times and a check that the result is right (D5, D7; [empirical-study.md](./empirical-study.md), `ReducedMatrixDatasetTest`). |

### Assumptions

| ID | Assumption | Reason |
| :--- | :--- | :--- |
| A1 | A **link** of the reduced graph joins two relevant vertices when the detailed graph has a path between them with **no other relevant vertex inside**. Its weight is the length of the shortest such path. | AC1, AC4 and AC5: a link is a real path, and the graph is built from local searches, not from all the distances. |
| A2 | The reduced graph is **undirected**, like the detailed one: the same path serves both directions. | Every segment of USEI11 can be walked both ways (AC1: "links in both directions"). |
| A3 | Distances are in **metres**, the sum of `distance_m` of the segments of the path. No geometric check of the lengths. | Forum (d=8345): the lengths of `edges.csv` are used as given. |
| A4 | Two relevant vertices in different parts of the graph have an **infinite** distance; in the Planning application this is "No path from A to B.". | AC3: they are connected in the reduced graph exactly when they are in the detailed one. |

---

## ✅ Acceptance Criteria

- [x] **AC1 - Reduced graph:** Given I am a System Operator and the detailed graph of USEI11, When the reduced graph is built, Then it keeps only the relevant points, with weighted links in both directions.
- [x] **AC2 - Relevant points:** Given I am a System Operator, When the relevant points are chosen, Then they are the entrances, robot stations, delivery spots and points that connect spaces or levels.
- [x] **AC3 - Same connections and distances:** Given I am a System Operator and two relevant points, When I compare the two graphs, Then the points are connected in the reduced graph exactly when they are connected in the detailed one, with the same shortest distance.
- [x] **AC4 - Each link is a real path:** Given I am a System Operator, When I look at a link of the reduced graph, Then it is a real path of the detailed graph and its length is the total length of that path.
- [x] **AC5 - No shortcut through all distances:** Given I am a System Operator, When the reduced graph is built, Then it is built without first computing the shortest distances between all the relevant points.
- [x] **AC6 - Distance matrix:** Given I am a System Operator and the reduced graph, When it is ready, Then the shortest distance between every pair of its points is computed.
- [x] **AC7 - Kept in memory:** Given I am a System Operator, When the network is loaded, Then the reduced graph and the matrix are built and kept while the network does not change.
- [x] **AC8 - Sizes reported:** Given I am a System Operator, When the reduced graph is ready, Then I see the number of vertices and edges of both graphs and the percentage reduction in vertices.

(The boxes are ticked by the QA, #370.)

---

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | The **reference graph** of USEI11 is reduced (`NavigationReducer.reduce(NavigationGraph)`), but the algorithm itself is the generic `reduce(Graph, Collection)`, which also works on a disconnected graph. | Forum d=8232. The generic method is what the unit tests use (two parts, a lonely vertex). |
| **D2** | **Relevant vertices** = location vertices ∪ vertices of 2 or more spaces ∪ ends of `BETWEEN_LEVELS` edges, only if they are in the reference graph (`relevantVertices`). | Forum 02/12 and d=8240. A vertex at the end of a horizontal segment between two spaces, but that belongs to one space only, is **not** relevant (test). |
| **D3** | **Bounded Dijkstra** from each relevant vertex on the detailed graph: when the search takes a relevant vertex out of the queue, it adds a link with the path found and **does not expand** it (does not go past it). | AC4 and AC5: each link is the shortest path with no relevant vertex inside, found by a local search. Nothing is computed between relevant vertices that have another relevant vertex between them, so it is not "all the distances first". |
| **D4** | The relevant vertices are processed **by id**, and each link keeps the path from the end with the smaller id; the search from the other end finds the same link, which the lesson `MapGraph` does not add twice. | The result is always the same (tests and QA repeatable). One path serves both directions (A2). |
| **D5** | **Distance matrix: n Dijkstras on the reduced graph** (one per row), with a binary heap (`PriorityQueue`). **Not Floyd-Warshall.** | Forum d=8598: the choice is free but must be justified. Floyd-Warshall is O(n³) with a full n² matrix; n Dijkstras is O(n · (E + n) log n) with half of it. Measured on the same reduced graph (empirical study): in Large, 94 s against 229 s and 396 MB against 792 MB. Floyd-Warshall only wins on Medium (4.2 s against 8.1 s), the densest graph with a small matrix. Both give the same matrix in the three datasets. |
| **D6** | Before the n Dijkstras, the reduced graph is copied to **arrays**: an index vertex → row (`HashMap`, built once), `int[][]` neighbours and `double[][]` lengths. | In the lesson classes `key()`/`vertex()` use `vertices.indexOf`, which is O(V). The first version took 86 s on Small; with the arrays it takes about 1.6 s. |
| **D7** | Only the **half matrix above the diagonal** is kept: `double[n(n−1)/2]`, cell (i, j) with i < j at `i·(2n−i−1)/2 + (j−i−1)` (computed in `long`). The diagonal is 0 and is not stored. | The matrix is symmetric (A2). Half the memory: 396 MB instead of 792 MB in Large. |
| **D8** | `distance(from, to)`: 0 for the same vertex, the cell of the matrix otherwise (O(1)), `POSITIVE_INFINITY` when not connected (A4); `IllegalArgumentException` for a vertex that is not in the reduced graph. | AC3, AC6. A wrong vertex is an error of the caller, not a "no path". |
| **D9** | **Built when the network is loaded** (Planning option 1) and kept in `PlanningConsoleUI` until another network is loaded (then it is rebuilt). Option **3** shows the sizes and asks for distances between two **location ids**. Feature flag `feature.reducedGraph` (on by default). Off: nothing is built and option 3 says "This feature is not available yet.". | AC7, AC8. Large takes about 1.5 minutes, so the option warns the user before it starts. Location ids are what the System Operator knows (e.g. `STATION_L-4`). |
| **D10** | **Sizes** in `ReductionReport`: vertices and edges of both graphs, edges counted as links (`numEdges / 2` for an undirected graph), and the vertex reduction `100 · (Vd − Vr) / Vd` (0 % for an empty detailed graph). | AC8, forum d=8168. |

---

## 🛠️ Implementation

| Class | Module | Responsibility |
| :--- | :--- | :--- |
| `NavigationReducer` | `shared-library`, `com.example.navigation.reduced` | `relevantVertices` (D2), `reduce` (bounded Dijkstras D3, matrix D5 and D6, report D10). |
| `ReducedNavigationGraph` | `shared-library`, `com.example.navigation.reduced` | The reduced graph, its relevant vertices, the half matrix (D7), `distance` (D8) and `report`. Immutable. |
| `ReducedEdge` (record) | `shared-library`, `com.example.navigation.reduced` | Weight of a link: the real path (`List<NavVertex>`) and its length (AC4). |
| `ReductionReport` (record) | `shared-library`, `com.example.navigation.reduced` | Sizes of both graphs and the vertex reduction (AC8). |
| `ReducedGraphUI` | `app-three`, `com.example.appthree.ui` | Option 3: prints the sizes and the distance between two locations. |
| `PlanningConsoleUI` (USEI11) | `app-three`, `com.example.appthree.ui` | Builds the reduced graph after each load, keeps it, option 3 behind `feature.reducedGraph` (D9). |
| `NavigationReducerStudy` | `shared-library`, `src/test` | Empirical study with the three datasets (#368). |
| `MatrixAlgorithmStudy` | `shared-library`, `src/test` | n Dijkstras against Floyd-Warshall on the three datasets, and both matrices compared pair by pair (forum d=8598). |

### Main signatures

```java
// com.example.navigation.reduced
public static Set<NavVertex> NavigationReducer.relevantVertices(NavigationGraph navigation)
public static ReducedNavigationGraph NavigationReducer.reduce(NavigationGraph navigation)        // reference graph
public static ReducedNavigationGraph NavigationReducer.reduce(Graph<NavVertex, NavEdge> detailed,
                                                              Collection<NavVertex> relevant)     // generic

public final class ReducedNavigationGraph {
    public Graph<NavVertex, ReducedEdge> graph()
    public Set<NavVertex> relevantVertices()
    public double distance(NavVertex from, NavVertex to)   // 0, metres, or POSITIVE_INFINITY
    public ReductionReport report()
}

public record ReducedEdge(List<NavVertex> path, double distanceM)
public record ReductionReport(int detailedVertices, int detailedEdges, int reducedVertices, int reducedEdges) {
    double vertexReductionPercent()
}

// com.example.appthree.ui
public Optional<ReducedNavigationGraph> PlanningConsoleUI.reducedGraph()
```

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USEI11 (done):** `NavigationGraph` with `referenceGraph()`, `locations()`, `vertex(id)`, `spaces()`, `verticesOf(space)`, `connections(graph)` and `EdgeKind.BETWEEN_LEVELS`; Planning application menu.
- **ESINF lessons:** `Graph`, `MapGraph`, `Edge` classes in the repository.
- **Datasets:** Small, Medium and Large CSV files in the repository.

### Downstream Dependencies (Impacted by this story)
- **USEI13:** uses the distance matrix (`PlanningConsoleUI.reducedGraph()` and `ReducedNavigationGraph.distance`) to plan the delivery routes.

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| Navigation graph | USEI11 graph | Yes | Planning option 1 (loaded) | reference graph, locations, spaces, edges with `distance_m` |
| From location | text | Yes (option 3) | Console | a location id of `locations.csv`, e.g. `STATION_L-4`; Enter goes back |
| To location | text | Yes (option 3) | Console | e.g. `DELIVERY_L-3` |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| Build messages | text | Console (option 1) | "Building the reduced graph and the distance matrix (about 1.5 minutes for the Large dataset)...", "Reduced graph ready in 1.8 s." |
| Sizes | text | Console (option 3) | detailed and reduced vertices and edges, vertex reduction (AC8) |
| Distance | text | Console (option 3) | "Shortest distance from A to B: 123.45 m" |
| Messages | text | Console | "Load the navigation graph first.", "No path from A to B.", "Unknown location: X", "This feature is not available yet." |

Example of option 3 with the Small dataset:

```
Detailed graph: 5360 vertices, 13453 edges
Reduced graph: 2653 vertices, 25019 edges
Vertex reduction: 50.50%
Distance from location (ID, Enter to go back): STATION_L-4
To location: DELIVERY_L-3
Shortest distance from STATION_L-4 to DELIVERY_L-3: ... m
```

---

## ⚠️ Edge Cases

- **Network not loaded:** option 3 says "Load the navigation graph first.".
- **No relevant vertex:** empty reduced graph, 100 % vertex reduction.
- **Empty detailed graph:** 0 vertices, 0 % reduction (no division by zero, D10).
- **Relevant vertices in different parts (or alone):** no link between them, infinite distance (A4, AC3).
- **Two paths with the same length:** one link with that length (D4).
- **Shortest path through another relevant vertex:** no direct link; the matrix adds the two links (AC5, AC6).
- **Relevant vertex that is not in the detailed graph:** refused with `IllegalArgumentException`.
- **Same location twice:** distance 0.
- **Unknown location id:** "Unknown location: X".
- **A new network loaded:** the old reduced graph is dropped and a new one is built (AC7).
- **Feature flag off:** nothing is built; option 3 says "This feature is not available yet.".

---

## 🚧 Known Limitations

- **The reduced graph has more edges than the detailed one** (454 293 links against 104 897 segments in Large). Most relevant vertices are shared vertices on the borders between spaces, close to each other, and each reaches many others without passing another relevant vertex. The vertices go down, but the graph gets denser.
- **Paths kept in each link:** each link keeps its full path (38 detailed vertices on average in Large), so the reduced graph takes 158 MB in Large. It is what AC4 asks; a lighter version could keep only the ids of the segments.
- **Large takes about 1.5 minutes and 555 MB** (graph and matrix) when the network is loaded. It fits in the default heap (4 GB on the test machine), but a machine with a small heap may need `-Xmx`.
- **Memory of the matrix is O(n²):** fine for 10 000 relevant vertices; a much bigger mall would need another approach (for example, distances computed on demand).
- **Built in a single thread:** see the possible improvements of the empirical study.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC7) | Option 1, Small dataset | "Building the reduced graph..." and "Reduced graph ready in X s." |
| **TC-02** (AC8) | Option 3 | "Detailed graph: 5360 vertices, 13453 edges", "Reduced graph: 2653 vertices, 25019 edges", "Vertex reduction: 50.50%" |
| **TC-03** (AC6) | Two location ids | "Shortest distance from A to B: d m" |
| **TC-04** | Unknown location id | "Unknown location: X" |
| **TC-05** | Option 3 before option 1 | "Load the navigation graph first." |
| **TC-06** (D9) | `-Dfeature.reducedGraph=false`, option 1 then 3 | Nothing is built; "This feature is not available yet." |
| **TC-07** (AC7) | Option 1 again with another dataset, then option 3 | New sizes |

How to run the Planning application (from `JavaApp`):

```
mvn -q clean install -DskipTests
mvn -q -pl app-three exec:java -Dexec.mainClass=com.example.appthree.PlanningMain
```

### Automated tests

The tests were written first (#363) with `@Disabled("USEI12 in progress: enabled in #36x")`; each sub-issue that implemented a part enabled its tests, which were first seen failing.

| Test class | Tests |
| :--- | :--- |
| `NavigationReducerTest` (11) | AC1: no relevant vertex gives an empty graph; the line 1-2-3-4-5 with relevant 1, 3, 5 stops at the relevant vertices (links 1-3 and 3-5 only). AC4, AC5: every link of the example is a real path with its length and no relevant vertex inside. AC3: two separate parts and a lonely vertex give no link between them; two paths of the same length give one link with that length; a relevant vertex outside the graph is refused. AC3, AC6: the matrix of the example has the shortest distances of the detailed graph; on the line, the matrix adds the links (1 to 5 = 10 m); separate parts have an infinite distance. AC8: sizes of the line (5 → 3 vertices, 4 → 2 edges, 40 %); no relevant vertex gives 100 %. |
| `RelevantVerticesTest` (4) | AC2 on the small mall of USEI11 (`NavFixture`): the relevant vertices of the reference graph; a plain vertex inside one space is not relevant; the end of a horizontal segment between two spaces that belongs to one space is not relevant; sizes of both graphs. |
| `ReducedMatrixDatasetTest` (2) | Real Small dataset (forum d=8598): AC6, the matrix equals Floyd-Warshall in all 3 517 878 pairs; AC3, from 27 relevant vertices, a plain Dijkstra on the detailed graph gives the same distance as the matrix to every relevant vertex. |
| `PlanningReducedGraphOptionTest` (6) | No graph loaded; flag off; sizes of the Small dataset (AC8); the same object until a new load, then another one (AC7); distance `STATION_L-4` → `DELIVERY_L-3` checked against a plain Dijkstra between vertices 5839 and 5842 (AC6); unknown location. |

Main example of `NavigationReducerTest` (relevant vertices 1, 4 and 6; lengths in metres):

```
 1 -2- 2 -2- 3 -2- 4
 |     |           |
 1     1           10
 |     |           |
 5 -1- 6 ----------+
```

Shortest distances: 1–6 = 2 (1-5-6), 1–4 = 6 (1-2-3-4), 6–4 = 5 (6-2-3-4). The bounded search from 1 reaches 6 (2 m) and 4 (6 m); the one from 6 reaches 4 through 2 and 3 (5 m), not by the direct segment of 10 m.

**Check with the real datasets (AC3, AC6):** `ReducedMatrixDatasetTest` compares the matrix of Small with a plain Dijkstra on the detailed graph and with Floyd-Warshall, in every `mvn test`. `MatrixAlgorithmStudy` compares it with Floyd-Warshall in Small, Medium and Large: 0 different pairs out of 3.5, 8.1 and 51.9 million.

---

## 📊 Data Structures, Algorithms and Complexity

V, E = vertices and segments of the detailed (reference) graph; L = locations; S = spaces, V_s = vertices of a space; R = relevant vertices; n = R = vertices of the reduced graph; E_r = links of the reduced graph; V_k, E_k = vertices and segments reached by the k-th bounded search.

| Step | Time | Space | Notes |
| :--- | :---: | :---: | :--- |
| Relevant vertices (D2) | **O(L + S · V_s + E)** | O(V) | one pass over the locations, the vertices of each space (a `HashMap` counts the spaces of each vertex) and the edges; hash sets |
| Sort the relevant vertices by id (D4) | O(R log R) | O(R) | `List.sort` |
| One bounded Dijkstra (D3) | O((V_k + E_k) log V_k) | O(V_k) | `HashMap` distance and previous, `HashSet` done, `PriorityQueue` (binary heap, lazy deletion); stops at relevant vertices |
| All bounded Dijkstras | **O(Σ (V_k + E_k) log V_k)** | O(V + E_r · p) | worst case R · (V + E) log V; in practice each search only covers the spaces around its start. p = average length of a path kept in a link |
| Index and adjacency arrays (D6) | O(n + E_r) | O(n + E_r) | built once, so each step of the Dijkstras is O(1) instead of the O(V) of `key()` |
| Distance matrix: n Dijkstras (D5) | **O(n · (E_r + n) log n)** | **O(n²)** | half matrix `double[n(n−1)/2]` (D7); per row: `double[]` distances, `boolean[]` done, `PriorityQueue` |
| `distance(from, to)` | O(1) | — | index lookup and one cell |
| **Total** | **O(Σ (V_k + E_k) log V_k + n · (E_r + n) log n)** | **O(V + E_r · p + n²)** | the matrix dominates (98 % of the time, empirical study) |

- **Why the reduced graph keeps the shortest distances (AC3):** take a shortest path between two relevant vertices in the detailed graph. Cut it at every relevant vertex inside it: each piece is a shortest path between two relevant vertices with no relevant vertex inside, so the bounded search from the start of that piece finds it (or another one of the same length) and adds a link with that length. So the reduced graph has a path of the same length. It cannot have a shorter one, because each link is a real path of the detailed graph (AC4). Two vertices in different parts never get a link, because no search crosses between parts.
- **Why it is not "all the distances first" (AC5):** each search stops at the first relevant vertices it meets; the distance between relevant vertices that have another relevant vertex in between is not computed while the graph is built. Only the matrix (AC6), after the graph is ready, computes all pairs, and it does so on the much smaller reduced graph.
- **Why Dijkstra:** all lengths are positive (metres), so Dijkstra is correct and faster than Bellman-Ford (O(V · E)). A binary heap with lazy deletion is used because Java's `PriorityQueue` has no decrease-key; old entries are skipped when they come out.
- **Why n Dijkstras and not Floyd-Warshall (D5):** the reduced graph is still sparse compared with n² (E_r ≈ 45 n in Large against n² ≈ 10⁸), and n · (E_r + n) log n is much smaller than n³. Measured (forum d=8598): Floyd-Warshall on arrays is faster than the theory suggests (about 4 minutes in Large, not hours) and even wins on Medium, but in Large it is 2.4 times slower and needs the full matrix (792 MB), so n Dijkstras is kept.
- **Graph (ESINF lessons, `MapGraph`):** adjacency maps, good for a sparse graph; used for the detailed and the reduced graph (DoD). Only the matrix step copies the reduced graph to arrays (D6), because of the O(V) `key()` of the lesson classes.
- **Matrix (D7):** a flat `double[]` of the cells above the diagonal: no array per row, half the memory, O(1) access.

### Empirical study (§7.2.3.1)

Full method, tables and analysis in [empirical-study.md](./empirical-study.md) (#368). Measured with `NavigationReducerStudy` (median of 3 runs after 1 warm-up) on a MacBook (macOS), JDK 21.0.12, 10 processors, 16 GB of RAM, max heap 4 GB, on 2026-12-07.

| Dataset | Detailed V / E | Reduced V / E | Vertex reduction | Relevant vertices (ms) | Reduced graph (ms) | Matrix (ms) | Total heap (MB) |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Small | 5 360 / 13 453 | 2 653 / 25 019 | 50.5 % | 1.4 | 32 | 1 642 | 34 |
| Medium | 10 179 / 27 474 | 4 021 / 83 550 | 60.5 % | 1.0 | 101 | 6 555 | 84 |
| Large | 36 377 / 104 897 | 10 189 / 454 293 | 72.0 % | 3.6 | 1 095 | 88 393 | 555 |

- **The finer the dataset, the bigger the reduction** (50.5 % to 72.0 %): the locations and vertical edges are the same in the three datasets; what grows is the number of vertices inside the spaces, which are removed.
- **The matrix takes 98 % of the time.** Its time divided by n · (2E_r + n) · log₂ n stays between 0.7 and 1.0 ns in the three datasets, with no growing trend, which agrees with O(n · (E_r + n) log n).
- **Memory:** the half matrix is 396 MB in Large (792 MB if it were full); with the reduced graph, 555 MB in total.
- **In the Planning application:** Small and Medium are ready in a few seconds after the load; Large in about 1.5 minutes (the option warns the user).
- **Against Floyd-Warshall (forum d=8598, measured on 2026-12-17 with `MatrixAlgorithmStudy`, one run):** Small 1.8 s against 3.4 s, Medium 8.1 s against 4.2 s, Large 94 s against 229 s; same matrix in every pair. Details in [empirical-study.md](./empirical-study.md).

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USEI12 Reduced navigation graph](./qa-readme.md) (#370).

---

## 🧩 Related Modules & Classes

- **Reduced graph (`shared-library`, `com.example.navigation.reduced`):** `NavigationReducer`, `ReducedNavigationGraph`, `ReducedEdge`, `ReductionReport`
- **Navigation graph (USEI11, `com.example.navigation`):** `NavigationGraph`, `NavVertex`, `NavEdge`, `EdgeKind`, `NavLocation`
- **ESINF lesson classes:** `Graph`, `MapGraph`, `Edge`
- **UI (`app-three`):** `ReducedGraphUI` (new), options 1 and 3 of `PlanningConsoleUI`
- **Tests:** `NavigationReducerTest`, `RelevantVerticesTest`, `ReducedMatrixDatasetTest`, `PlanningReducedGraphOptionTest`, `NavigationReducerStudy`, `MatrixAlgorithmStudy`

### Flow

```
Planning option 1 (USEI11 load)
└─ PlanningConsoleUI.buildReducedGraph(nav)            ← AC7, D9
   └─ NavigationReducer.reduce(nav)
      ├─ relevantVertices(nav)                         ← AC2, D2
      ├─ reducedGraph(reference, relevant)             ← AC1
      │  └─ linksFrom(start) for each relevant vertex  ← AC4, AC5, D3, D4
      └─ withMatrix(reference, reduced)
         ├─ distanceMatrix: n Dijkstras on arrays      ← AC3, AC6, D5, D6, D7
         └─ ReductionReport                            ← AC8, D10

Planning option 3
└─ ReducedGraphUI.run(nav, reduced)
   ├─ prints report()                                  ← AC8
   └─ distance(from, to) for two location ids          ← AC6, D8
```

---

## 🔄 Sequence Diagram

![USEI12 sequence diagram](./sequence-diagram.svg)

Source: [sequence-diagram.puml](./sequence-diagram.puml)

---

## 🤖 Generative AI Use

- **Tool:** Claude (Anthropic), Claude Code.
- **Purpose:** support for the code and the tests of #363 to #368 (`NavigationReducer`, `ReducedNavigationGraph`, `ReducedGraphUI`, the study), for reading the forum answers, and for this report and the sequence diagram.
- **What the author checked:** every decision was reviewed and explained by the author; the tests were seen failing before each part and the full build passes (`mvn clean verify`); the forum answers were checked against the code (d=8279, d=8240, d=8232, d=8168, d=8598). For d=8598 (2026-12-17), Claude also helped write `MatrixAlgorithmStudy` and `ReducedMatrixDatasetTest`; the author ran them and checked the measured times. Registered in the [AI usage log](../ai-usage-log.md).

---

## 🏁 Definition of Done (DoD)

- [x] Acceptance Criteria verified by someone other than the author (`doc/USEI12/qa-readme.md`, #370)
- [x] Javadoc and unit tests (TDD) written and passing (`mvn clean verify`), including boundary cases and infeasible requests (§7.2.3.3)
- [x] Unfinished code behind a feature flag, no failing tests in `main` (D9)
- [x] Graph built with the classes of the ESINF lessons (§7.2.3.3)
- [x] Technical report in this readme: data structures and algorithms with their justification, time complexity, assumptions and limitations (§7.2.3.3)
- [x] Empirical study with the Small, Medium and Large datasets: execution time and memory (§7.2.3.1)
- [x] `doc/USEI12/qa-readme.md` complete
- [x] Assigned Work table in `doc/readme.md` updated (DEV done, QA to add)
- [x] Available from the Planning application menu
- [x] Images and figures in SVG (NFR05)
- [x] Estimate (h) and Spent (h) filled in the story and its sub-issues (6.3h)
