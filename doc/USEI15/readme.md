# [USEI15] Maximum robot flow between two spaces and its bottlenecks

- **Priority:** P2
- **Story Points:** L (9 h: DEV 7.5 h + QA 1.5 h)
- **Sub-issues:** #388 to #394 (#394 is the QA, by Francisco Pires)
- **Module / Component:** `ESINF` / `shared-library` (graph module), `app-three` (Planning application)
- **Status:** Done (QA #394 by Carlos Pires on 2026-12-11: Passed; see [qa-readme.md](./qa-readme.md))

---

## 👤 User Story Description

**As a** System Planner,
**I want to** know how many robots per minute can travel between two spaces of the mall, and where the traffic gets stuck,
**So that** I can find the bottlenecks and judge how much the network can carry.

The spaces of the mall form a network: two spaces are linked when robots can move from one to the other, in both directions. Each space has a traffic capacity in robots per minute (from the spaces file). The System Planner chooses an origin and a destination. The system finds the largest flow of robots per minute from one to the other without exceeding the capacity of any space, the origin and the destination included, and shows the maximum flow, the flow through each space and the spaces of a minimum cut (the bottleneck).

**Source:** Project statement, Sprint 3, USEI15. Persona: "Infrastructure Administrator" in the statement = System Planner.

---

## 🚦 Definition of Ready (DoR)

- [x] **Clear User Story:** *As a / I want to / So that* format, persona System Planner.
- [x] **Acceptance Criteria Defined:** AC1 to AC5, copied from the issue.
- [x] **Dependencies Identified:** USEI11 (graph of the spaces, João Teixeira): the spaces, their links (shared vertices and vertical edges) and the capacity of each space.
- [x] **ESINF lesson graph classes and the Small, Medium and Large datasets in the repository** (`JavaApp/data/esinf`).
- [x] **Inputs/Outputs Mapped:** see the sections below.
- [x] **Estimation Complete:** Size L, sub-issues #388 to #394 (9 h).
- [x] **Planning application option number agreed with USEI11:** option 5 (D9).

---

## 💬 Customer Specifications & Clarifications

- Two spaces are linked when robots can move between them; a link works in **both directions** (AC2).
- The **spaces** have the capacity (robots per minute), not the links.
- The capacity of the **origin and the destination** also limits the flow (AC4).
- Result: maximum flow, flow through each space, spaces of a minimum cut (AC5).

### Assumptions

The statement does not say otherwise, so these four assumptions are adopted as decisions of this US. If the teacher decides differently, the place in the last column is the only one that changes.

| ID | Assumption | Reason | Where it is applied |
| :--- | :--- | :--- | :--- |
| A1 | A link has **no capacity of its own** (unlimited); only the spaces limit the flow. | The statement gives a capacity per space only. | D2 |
| A2 | The capacities are non-negative numbers. A space with capacity 0 blocks every path through it. | Robots per minute, column `capacity_robots_per_min` of `spaces.csv`. | D8 |
| A3 | The links are the ones of the USEI11 graph: shared vertices on the same level and vertical edges (elevators, stairs) between levels. | Sub-issue #389. | Construction of the network from the USEI11 graph |
| A4 | When no path exists, the maximum flow is 0 and the minimum cut has no space. This also holds when the path is blocked by a space with capacity 0: with no flow there is no bottleneck to show, the message says that there is no path. | AC5 must still give an answer. | TC-04 |

---

## ✅ Acceptance Criteria

- [x] **AC1 - Network of spaces:** Given I am a System Planner and the graph of USEI11, When the traffic network is built, Then it links the spaces that are connected, each with its traffic capacity from the data.
- [x] **AC2 - Both directions:** Given I am a System Planner and two linked spaces, When robots move between them, Then they can move in both directions.
- [x] **AC3 - Origin and destination:** Given I am a System Planner, When I start the analysis, Then I choose two different spaces as origin and destination.
- [x] **AC4 - Maximum flow:** Given I am a System Planner, an origin and a destination, When the flow is computed, Then it is the largest robot flow that does not exceed the capacity of any space, including the origin and the destination.
- [x] **AC5 - Result and bottlenecks:** Given I am a System Planner, When the analysis ends, Then I see the maximum flow in robots per minute, the flow through each space, and the spaces of a minimum cut.

---

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | **Vertex splitting:** each space `v` becomes two nodes, `v.in` and `v.out`, joined by the arc `v.in → v.out` with the capacity of `v`. | Max-flow algorithms limit **arcs**; splitting turns the capacity of a space into the capacity of one arc. Standard reduction. |
| **D2** | Each link `u — v` becomes two arcs, `u.out → v.in` and `v.out → u.in`, both with **infinite** capacity (A1). | AC2: both directions. Infinite arcs can never be in a minimum cut, so the cut is made only of spaces (AC5). |
| **D3** | Source = `origin.in`, sink = `destination.out`. | AC4: the flow must also pass the arcs of the origin and of the destination, so their capacity counts. |
| **D4** | **Edmonds–Karp** (Ford–Fulkerson with BFS to find each augmenting path, the shortest in number of arcs). | Polynomial bound O(V·E²) that does not depend on the capacities (they may have decimals, A2); simple to explain and to test. |
| **D5** | The network is a **directed graph of the ESINF lesson classes** (`MapGraph<FlowNode, Double>`): vertices are the split nodes, the edge weight is the capacity. The flow of each arc is kept apart in a `Map<Edge<FlowNode, Double>, Double>`: the `Edge` of the lessons is a good key because its `equals` and `hashCode` use only the two vertices, not the weight; the residual capacity of an arc is `capacity − flow`, and of its reverse is `flow`. | DoD: graph built with the classes of the ESINF lessons. The capacities are not changed, so the same network can be used for several analyses. |
| **D6** | **Minimum cut:** after the last BFS, `S` = nodes reachable from the source in the residual network. The cut spaces are the `v` with `v.in ∈ S` and `v.out ∉ S` (their arc is saturated). | Max-flow min-cut theorem: the saturated arcs that leave `S` form a minimum cut; by D2 they are always split arcs, so spaces. |
| **D7** | **Flow through each space** = flow of its arc `v.in → v.out`. Only spaces with flow > 0 are shown, sorted by flow (largest first), then by id. | AC5; a short list for the System Planner. |
| **D8** | Comparisons of doubles use `EPS = 1e-9` (residual > EPS). | Decimal capacities (A2): avoids loops on tiny residuals. |
| **D9** | Planning application option **5** (in `app-three`), agreed with USEI11. Feature flag `feature.maxFlow`. | Planning decision: graph module in `shared-library`, its options in the Planning application. |
| **D10** | Invalid requests are refused before the algorithm: same origin and destination, unknown space, graph not loaded (`IllegalArgumentException` with a clear message). | AC3; DoD asks for infeasible requests to be tested. |

---

## 🛠️ Implementation

| Class | Module | Responsibility |
| :--- | :--- | :--- |
| `FlowNode` (record) | `shared-library`, `com.example.graph.flow` | Space id and side (`IN` / `OUT`) (D1). |
| `TrafficNetwork` | `shared-library`, `com.example.graph.flow` | `of(navigationGraph)`: builds the split directed `MapGraph` from the USEI11 graph (`spaces()`, `linkedSpaces(id)`, `capacityRobotsPerMin`). `of(capacities, links)`: the same from two maps, used by the tests and the benchmark (AC1, AC2, D1, D2, D5). |
| `MaxFlow` | `shared-library`, `com.example.graph.flow` | `compute(network, origin, destination)`: Edmonds–Karp, then the cut (AC4, D3, D4, D6, D8). |
| `FlowResult` (record) | `shared-library`, `com.example.graph.flow` | Maximum flow, flow per space, cut spaces (AC5, D7). |
| `MaxFlowUI` | `app-three`, `com.example.appthree.ui` | Builds the network, asks origin and destination (Enter goes back, a wrong space is asked again), prints the result (AC3, AC5). |
| `PlanningConsoleUI` (USEI11) | `app-three` | Option 5 behind `feature.maxFlow` (D9). |
| `MaxFlowBenchmark` | `shared-library`, `src/test` | Empirical study with the three datasets and with grids of spaces (not a JUnit test). |

### Main methods

```java
public final class MaxFlow {

    static final double EPS = 1e-9;                                            // D8

    /** AC4, AC5: maximum flow from origin to destination, flow per space and minimum cut. */
    public static FlowResult compute(TrafficNetwork network, String origin, String destination)

    /** Arcs that enter each node, listed once in O(V + E). */
    private static Map<FlowNode, List<Edge<FlowNode, Double>>> incomingArcs(Graph<FlowNode, Double> graph)

    /** BFS on the residual network; returns the parent of each node reached (the source maps to itself). */
    private static Map<FlowNode, FlowNode> bfs(Graph<FlowNode, Double> graph,
                                               Map<FlowNode, List<Edge<FlowNode, Double>>> incoming,
                                               Map<Edge<FlowNode, Double>, Double> flow, FlowNode source)

    /** Residual of the step u -> v: capacity - flow of u -> v, or the flow of v -> u. */
    private static double residual(Graph<FlowNode, Double> graph, Map<Edge<FlowNode, Double>, Double> flow,
                                   FlowNode u, FlowNode v)
}
```

```java
public record FlowNode(String spaceId, Side side) { enum Side { IN, OUT } }

public record FlowResult(double maxFlow,
                         Map<String, Double> flowPerSpace,
                         List<String> cutSpaces) { }
```

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USEI11:** graph of the spaces (`NavigationGraph.spaces()`, `linkedSpaces(id)`) and their capacities; Planning application menu.
- **ESINF lessons:** `Graph`, `MapGraph`, `Edge` classes in the repository.

### Downstream Dependencies (Impacted by this story)
- **None** in Sprint 3.

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| Graph of the spaces | USEI11 graph | Yes | Planning application (loaded) | spaces, links, capacity per space |
| Origin | space id | Yes | Console | must exist; Enter goes back |
| Destination | space id | Yes | Console | must exist; different from the origin |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| Maximum flow | `double` | Console | "Maximum flow from A12 to B03: 7.50 robots/min" |
| Flow per space | list | Console | "A12 7.50, C01 4.00, C02 3.50, B03 7.50" |
| Minimum cut | list | Console | "Bottleneck (minimum cut): C01, C02" |
| Messages | String | Console | "Origin and destination must be different.", "Unknown space: X.", "No flow from A to B: maximum flow 0 (no path, or a space on the way has capacity 0).", "Load the spaces first." |

---

## ⚠️ Edge Cases

- **Same origin and destination:** refused (AC3).
- **Unknown space:** refused.
- **No path:** flow 0, no cut space (A4). In the datasets every space of the reference graph is reachable and no capacity is 0, so this case is covered by the unit tests (a space with capacity 0 in the way).
- **Direct link between origin and destination:** flow = min(capacity of the origin, capacity of the destination).
- **Origin or destination with the smallest capacity:** it is the bottleneck and appears in the cut (AC4).
- **Space with capacity 0:** blocks the paths through it.
- **Several minimum cuts:** the one closest to the origin is shown (D6).

---

## 🚧 Known Limitations

- **Steady flow:** robots per minute in a steady state; the time of each trip and the queues are not modelled.
- **One minimum cut:** when there are several, only the one closest to the origin is shown.
- **Links without capacity (A1):** narrow corridors between spaces are not limits unless the spaces file says so.
- **Spaces of the reference graph only:** `NavigationGraph.spaces()` gives the spaces of the reference graph of USEI11 (largest connected part), so spaces of other parts are not in the network ("Unknown space: X.").
- **Same network in the three datasets:** Small, Medium and Large have the same spaces (334) and almost the same links; they only change the detail of the vertices. The flow network hardly grows with the dataset (see the empirical study).

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC1) | Load the Small dataset, open the option | "Network built: 334 spaces, 709 links" |
| **TC-02** (AC3) | Same space as origin and destination | "Origin and destination must be different." |
| **TC-03** (AC4, AC5) | Small dataset, S0002 to S0282 | "Maximum flow from S0002 to S0282: 4.00 robots/min", 7 spaces with flow 4.00, "Bottleneck (minimum cut): S0332" |
| **TC-04** (A4) | Two spaces with no path (unit test: space with capacity 0 in the way) | "No flow ...: maximum flow 0 ..." |
| **TC-05** (D9) | `-Dfeature.maxFlow=false` | "This feature is not available yet." |

### Automated tests (TDD, #388 and #391)

| Test class | Tests |
| :--- | :--- |
| `TrafficNetworkTest` (18) | `AC1_eachSpaceIsSplitWithItsCapacity`, `AC1_graphIsDirectedWithTwoNodesPerSpace`, `AC1_noArcFromOutBackToInOfTheSameSpace`, `AC1_countsSpacesAndLinks`, `AC1_capacityAndHasSpace`, `AC2_eachLinkIsTwoInfiniteArcs`, `AC2_totalArcsAreOnePerSpaceAndTwoPerLink`, `AC2_linkGivenInBothDirectionsIsCountedOnce`, `linkToItselfIsIgnored`, `spaceWithoutLinksIsStillInTheNetwork`, `zeroCapacityIsAccepted`, `capacityOfUnknownSpaceIsRefused`, `negativeCapacityIsRefused`, `nullCapacityIsRefused`, `infiniteOrNaNCapacityIsRefused`, `linkToUnknownSpaceIsRefused`, `nullMapsAreRefused`, `nullNavigationGraphIsRefused` |
| `MaxFlowTest` (20) | `AC3_sameOriginAndDestinationIsRefused`, `unknownSpaceIsRefused`, `nullSpaceIsRefused`, `nullNetworkIsRefused`, `AC4_readmeExampleGivesSeven`, `AC4_parallelPathsAreAdded`, `AC4_originCapacityLimits`, `AC4_destinationCapacityLimits`, `AC4_directLinkGivesTheSmallerCapacity`, `zeroCapacitySpaceBlocksItsPaths`, `decimalCapacities`, `AC2_flowUsesBothDirections`, `noPathGivesZero`, `zeroCapacityOriginGivesZeroAndNoCut`, `AC5_cutIsTheSaturatedSpaces`, `AC5_flowPerSpace`, `D7_flowPerSpaceIsSortedByFlowThenById`, `cutCapacityEqualsMaxFlow`, `cutCapacityEqualsMaxFlowInTheReadmeExample`, `D5_sameNetworkCanBeUsedTwice` |
| `MaxFlowUITest` (7) | `resultIsPrinted`, `invalidInputAsksAgain`, `noPathShowsFlow0`, `noGraphAsksToLoadFirst`, `enterGoesBack`, `option5IsInTheMenu`, `flagOffShowsMessage` |

Small example used in the tests (capacities in robots/min):

```
A(10) — B(4) — D(10)
A(10) — C(3) — D(10)
B — C
```

From A to D: maximum flow 7 (4 through B, 3 through C); minimum cut {B, C}.

---

## 📊 Data Structures, Algorithms and Complexity

n = spaces, m = links of the USEI11 graph. After the split: V = 2n nodes, E = n + 2m arcs (each with its residual reverse).

| Operation | Time | Space | Notes |
| :--- | :---: | :---: | :--- |
| `TrafficNetwork.of` | O(n + m) | O(n + m) | one arc per space, two per link |
| One BFS | O(V + E) = O(n + m) | O(n) | queue and parents |
| Incoming arcs | O(V + E) | O(V + E) | listed once before the first BFS |
| Edmonds–Karp | O(V · E²) = O(n · (n + m)²) | O(n + m) | at most O(V·E) augmenting paths |
| Minimum cut | O(n + m) | O(n) | one more BFS |
| Flow per space | O(n log n) | O(n) | sort by flow |

- **Graph (ESINF lessons, `MapGraph`):** adjacency maps, so the neighbours of a node are read in O(degree); good for a sparse network like the mall.
- **Vertex splitting:** turns the capacity of a space into an arc capacity, so the normal max-flow theory applies.
- **BFS (Edmonds–Karp):** the shortest augmenting path gives a bound that does not depend on the capacities.
- **Incoming arcs listed once:** the BFS also follows reverse arcs, so it needs the arcs that enter a node. In a directed `MapGraph`, `incomingEdges` visits every vertex (O(V) per call), which would make each BFS O(V²). `MaxFlow` lists the incoming arcs of every node once (O(V + E)), so each BFS stays O(V + E).
- **Flow kept apart (`HashMap<Edge, Double>`):** the capacities in the graph never change, so the same network can be used for several analyses (D5); a missing key means flow 0.

### Empirical study (§7.2.3.1)

Small, Medium and Large have the **same 334 spaces**, so the flow network does not grow with the dataset: they only change the number of vertices of the USEI11 graph. For this reason the growth of the time with n is shown with grids of spaces, after the table of the datasets.

Measured with `MaxFlowBenchmark` (3 warm-up runs, then the mean of 10; memory = used heap after `System.gc()`), Java 21.0.13.1, 4 processors, max heap 2964 MB. Origin and destination fixed per dataset: the first and the last space id (S0001 to S0345). Build = `TrafficNetwork.of`; Flow = `MaxFlow.compute`.

| Dataset | Graph vertices | n (spaces) | m (links) | V = 2n | E = n + 2m | Max flow | Build (ms) | Flow (ms) | Memory (MB) |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Small | 5 854 | 334 | 709 | 668 | 1 752 | 15.00 | 11.76 | 6.33 | 0.34 |
| Medium | 11 180 | 334 | 738 | 668 | 1 810 | 15.00 | 9.70 | 3.65 | 0.34 |
| Large | 40 238 | 334 | 738 | 668 | 1 810 | 15.00 | 10.36 | 1.77 | 0.34 |

The three datasets have the same spaces and almost the same links, so the flow network does not grow with them. To see how the time grows with n, the benchmark also runs square grids of spaces (k × k, each space linked to its right and lower neighbours, capacities 1 to 20 with a fixed seed, from one corner to the opposite one):

| Grid | n (spaces) | m (links) | V = 2n | E = n + 2m | Max flow | Flow (ms) | Flow / (V·E²) (ns) |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 10 × 10 | 100 | 180 | 200 | 460 | 7.00 | 2.06 | 0.048649 |
| 20 × 20 | 400 | 760 | 800 | 1 920 | 1.00 | 3.67 | 0.001243 |
| 40 × 40 | 1 600 | 3 120 | 3 200 | 7 840 | 6.00 | 20.88 | 0.000106 |
| 80 × 80 | 6 400 | 12 640 | 12 800 | 31 680 | 2.00 | 38.41 | 0.000003 |

**Conclusion.**
- With the mall datasets the analysis takes a few milliseconds and about 0.3 MB: the network has only 334 spaces. The size of the dataset changes the number of vertices of USEI11 (5 854 to 40 238), not the number of spaces, so it hardly changes the flow network. The small differences in time come from the JIT and the garbage collector, not from the data.
- With the grids, n grows 64 times (100 to 6 400) and the time grows about 19 times (2 ms to 38 ms). The ratio time / (V·E²) falls very fast, so O(V·E²) is a loose upper bound: in practice the number of augmenting paths is small, because the flow is limited by the capacity of the origin and of the destination (at most 20 robots/min), and each BFS costs O(V + E).
- Memory grows with V + E: the graph, the flow map (one entry per arc with flow) and the lists of incoming arcs.

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USEI15 Maximum robot flow](./qa-readme.md)

---

## 🧩 Related Modules & Classes

- **Graph module (`shared-library`, `com.example.graph.flow`):** `FlowNode`, `TrafficNetwork`, `MaxFlow`, `FlowResult`
- **ESINF lesson classes:** `Graph`, `MapGraph`, `Edge`
- **UI (`app-three`):** `MaxFlowUI` (new), Planning menu (USEI11)
- **Tests:** `TrafficNetworkTest`, `MaxFlowTest`, `MaxFlowUITest`, `MaxFlowBenchmark`

### Flow of an analysis

```
Planning option (USEI15)
└─ MaxFlowUI.run(spaceGraph)
   ├─ TrafficNetwork.of(spaceGraph)          ← AC1, AC2 (split + two arcs per link)
   ├─ asks origin and destination            ← AC3
   ├─ MaxFlow.compute(network, o, d)         ← AC4
   │  ├─ while bfs finds a path: augment
   │  └─ last bfs → reachable set → cut      ← AC5
   └─ prints FlowResult                      ← AC5
```

---

## 🔄 Sequence Diagram

![Sequence diagram of USEI15](./sequence-diagram.svg)

Source: [`sequence-diagram.puml`](./sequence-diagram.puml).

---

## 🤖 Generative AI Use

- **Tool:** Claude, used as support for the documentation and the design.

---

## 🏁 Definition of Done (DoD)

- [x] Acceptance Criteria verified by someone other than the author (`doc/USEI15/qa-readme.md`, #394)
- [x] Javadoc and unit tests (TDD) written and passing (`mvn clean verify`), including boundary cases and infeasible requests (§7.2.3.3)
- [x] Unfinished code behind a feature flag, no failing tests in `main` (D9)
- [x] Graph built with the classes of the ESINF lessons (§7.2.3.3)
- [x] Technical report in this readme: data structures and algorithms with their justification, time complexity, assumptions and limitations (§7.2.3.3)
- [x] Empirical study with the Small, Medium and Large datasets: execution time and memory (§7.2.3.1)
- [x] `doc/USEI15/qa-readme.md` complete
- [x] Assigned Work table in `doc/readme.md` updated (DEV and QA)
- [x] Available from the Planning application menu (option 5)
- [x] Images and figures in SVG (NFR05)
- [x] Estimate (h) and Spent (h) filled in the story and its sub-issues