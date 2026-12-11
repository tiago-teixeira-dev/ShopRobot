# [USEI15] Maximum robot flow between two spaces and its bottlenecks

- **Priority:** P2
- **Story Points:** L (9 h: DEV 7.5 h + QA 1.5 h)
- **Sub-issues:** #388 to #394 (#394 is the QA, by Francisco Pires)
- **Module / Component:** `ESINF` / `shared-library` (graph module), `app-three` (Planning application)
- **Status:** To do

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
- [ ] **Dependencies Identified:** USEI11 (graph of the spaces, João Teixeira): the spaces, their links (shared vertices and vertical edges) and the capacity of each space.
- [ ] **ESINF lesson graph classes and the Small, Medium and Large datasets in the repository** (planning risk).
- [x] **Inputs/Outputs Mapped:** see the sections below.
- [x] **Estimation Complete:** Size L, sub-issues #388 to #394 (9 h).
- [ ] **Planning application option number agreed with USEI11** (D9).

---

## 💬 Customer Specifications & Clarifications

- Two spaces are linked when robots can move between them; a link works in **both directions** (AC2).
- The **spaces** have the capacity (robots per minute), not the links.
- The capacity of the **origin and the destination** also limits the flow (AC4).
- Result: maximum flow, flow through each space, spaces of a minimum cut (AC5).

### Assumptions (to be confirmed)

| ID | Assumption | Reason |
| :--- | :--- | :--- |
| A1 | A link has **no capacity of its own** (unlimited); only the spaces limit the flow. | The statement gives a capacity per space only. |
| A2 | The capacities are non-negative numbers. A space with capacity 0 blocks every path through it. | Robots per minute, column `capacity_robots_per_min` of `spaces.csv`. |
| A3 | The links are the ones of the USEI11 graph: shared vertices on the same level and vertical edges (elevators, stairs) between levels. | Sub-issue #389. |
| A4 | When no path exists, the maximum flow is 0 and the minimum cut has no space. | AC5 must still give an answer. |

---

## ✅ Acceptance Criteria

- [ ] **AC1 - Network of spaces:** Given I am a System Planner and the graph of USEI11, When the traffic network is built, Then it links the spaces that are connected, each with its traffic capacity from the data.
- [ ] **AC2 - Both directions:** Given I am a System Planner and two linked spaces, When robots move between them, Then they can move in both directions.
- [ ] **AC3 - Origin and destination:** Given I am a System Planner, When I start the analysis, Then I choose two different spaces as origin and destination.
- [ ] **AC4 - Maximum flow:** Given I am a System Planner, an origin and a destination, When the flow is computed, Then it is the largest robot flow that does not exceed the capacity of any space, including the origin and the destination.
- [ ] **AC5 - Result and bottlenecks:** Given I am a System Planner, When the analysis ends, Then I see the maximum flow in robots per minute, the flow through each space, and the spaces of a minimum cut.

---

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | **Vertex splitting:** each space `v` becomes two nodes, `v.in` and `v.out`, joined by the arc `v.in → v.out` with the capacity of `v`. | Max-flow algorithms limit **arcs**; splitting turns the capacity of a space into the capacity of one arc. Standard reduction. |
| **D2** | Each link `u — v` becomes two arcs, `u.out → v.in` and `v.out → u.in`, both with **infinite** capacity (A1). | AC2: both directions. Infinite arcs can never be in a minimum cut, so the cut is made only of spaces (AC5). |
| **D3** | Source = `origin.in`, sink = `destination.out`. | AC4: the flow must also pass the arcs of the origin and of the destination, so their capacity counts. |
| **D4** | **Edmonds–Karp** (Ford–Fulkerson with BFS to find each augmenting path, the shortest in number of arcs). | Polynomial bound O(V·E²) that does not depend on the capacities (they may have decimals, A2); simple to explain and to test. |
| **D5** | The network is a **directed graph of the ESINF lesson classes** (`MapGraph<FlowNode, Double>`): vertices are the split nodes, the edge weight is the capacity. The flow of each arc is kept apart in a `Map<arc, Double>`; the residual capacity of an arc is `capacity − flow`, and of its reverse is `flow`. | DoD: graph built with the classes of the ESINF lessons. The capacities are not changed, so the same network can be used for several analyses. |
| **D6** | **Minimum cut:** after the last BFS, `S` = nodes reachable from the source in the residual network. The cut spaces are the `v` with `v.in ∈ S` and `v.out ∉ S` (their arc is saturated). | Max-flow min-cut theorem: the saturated arcs that leave `S` form a minimum cut; by D2 they are always split arcs, so spaces. |
| **D7** | **Flow through each space** = flow of its arc `v.in → v.out`. Only spaces with flow > 0 are shown, sorted by flow (largest first), then by id. | AC5; a short list for the System Planner. |
| **D8** | Comparisons of doubles use `EPS = 1e-9` (residual > EPS). | Decimal capacities (A2): avoids loops on tiny residuals. |
| **D9** | Planning application option (in `app-three`), number agreed with USEI11. Feature flag `feature.maxFlow`. | Planning decision: graph module in `shared-library`, its options in the Planning application. |
| **D10** | Invalid requests are refused before the algorithm: same origin and destination, unknown space, graph not loaded (`IllegalArgumentException` with a clear message). | AC3; DoD asks for infeasible requests to be tested. |

---

## 🛠️ Implementation

| Class | Module | Responsibility |
| :--- | :--- | :--- |
| `FlowNode` (record) | `shared-library`, `com.example.graph.flow` | Space id and side (`IN` / `OUT`) (D1). |
| `TrafficNetwork` | `shared-library`, `com.example.graph.flow` | `of(spaceGraph)`: builds the split directed `MapGraph` from the USEI11 graph and the capacities (AC1, AC2, D1, D2, D5). |
| `MaxFlow` | `shared-library`, `com.example.graph.flow` | `compute(network, origin, destination)`: Edmonds–Karp, then the cut (AC4, D3, D4, D6, D8). |
| `FlowResult` (record) | `shared-library`, `com.example.graph.flow` | Maximum flow, flow per space, cut spaces (AC5, D7). |
| `MaxFlowUI` | `app-three`, `com.example.appthree.ui` | Asks origin and destination, prints the result (AC3, AC5). |
| `PlanningConsoleUI` (USEI11) | `app-three` | New option behind `feature.maxFlow` (D9). |
| `MaxFlowBenchmark` | `shared-library`, `src/test` | Empirical study with the three datasets. |

### Skeletons

```java
public final class MaxFlow {

    private static final double EPS = 1e-9;

    /** AC4, AC5: maximum flow from origin to destination, flow per space and minimum cut. */
    public static FlowResult compute(TrafficNetwork network, String origin, String destination) {
        // TODO D10: refuse same, unknown
        // source = origin.in, sink = destination.out (D3)
        // while (path = bfs(residual)) != null:
        //     bottleneck = min residual on path
        //     push bottleneck on each arc (and take it from the reverse)
        // cut = spaces with in ∈ reachable and out ∉ reachable (D6)
        return null;
    }

    /** BFS on the residual network; returns the parent of each node reached, or null if sink is not reached. */
    private static Map<FlowNode, FlowNode> bfs(TrafficNetwork network, Map<Arc, Double> flow,
                                               FlowNode source, FlowNode sink) {
        // TODO: queue; follow an arc if capacity - flow > EPS, a reverse arc if flow > EPS
        return null;
    }
}
```

```java
public record FlowResult(double maxFlow,
                         Map<String, Double> flowPerSpace,
                         List<String> cutSpaces) { }
```

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USEI11:** graph of the spaces and their capacities; Planning application menu.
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
| Messages | String | Console | "Origin and destination must be different.", "Unknown space: X.", "No path from A to B: maximum flow 0.", "Load the spaces first." |

---

## ⚠️ Edge Cases

- **Same origin and destination:** refused (AC3).
- **Unknown space:** refused.
- **No path:** flow 0, no cut space (A4).
- **Direct link between origin and destination:** flow = min(capacity of the origin, capacity of the destination).
- **Origin or destination with the smallest capacity:** it is the bottleneck and appears in the cut (AC4).
- **Space with capacity 0:** blocks the paths through it.
- **Several minimum cuts:** the one closest to the origin is shown (D6).

---

## 🚧 Known Limitations

- **Steady flow:** robots per minute in a steady state; the time of each trip and the queues are not modelled.
- **One minimum cut:** when there are several, only the one closest to the origin is shown.
- **Links without capacity (A1):** narrow corridors between spaces are not limits unless the spaces file says so.

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC1) | Load the Small dataset, open the option | Network built: n spaces, m links |
| **TC-02** (AC3) | Same space as origin and destination | "Origin and destination must be different." |
| **TC-03** (AC4, AC5) | Two spaces of the Small dataset | Maximum flow, flow per space, cut spaces |
| **TC-04** (A4) | Two spaces with no path | "No path ...: maximum flow 0." |
| **TC-05** (D9) | `-Dfeature.maxFlow=false` | "This feature is not available yet." |

### Automated tests (planned, TDD #388)

| Test class | Tests |
| :--- | :--- |
| `TrafficNetworkTest` | `AC1_eachSpaceIsSplitWithItsCapacity`, `AC2_eachLinkIsTwoInfiniteArcs` |
| `MaxFlowTest` | `AC3_sameOriginAndDestinationIsRefused`, `unknownSpaceIsRefused`, `AC4_originCapacityLimits`, `AC4_destinationCapacityLimits`, `AC4_parallelPathsAreAdded`, `AC2_flowUsesBothDirections`, `noPathGivesZero`, `AC5_cutIsTheSaturatedSpaces`, `AC5_flowPerSpace`, `decimalCapacities`, `cutCapacityEqualsMaxFlow` |
| `MaxFlowUITest` | `resultIsPrinted`, `invalidInputAsksAgain`, `flagOffShowsMessage` |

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
| Edmonds–Karp | O(V · E²) = O(n · (n + m)²) | O(n + m) | at most O(V·E) augmenting paths |
| Minimum cut | O(n + m) | O(n) | one more BFS |
| Flow per space | O(n log n) | O(n) | sort by flow |

- **Graph (ESINF lessons, `MapGraph`):** adjacency maps, so the neighbours of a node are read in O(degree); good for a sparse network like the mall.
- **Vertex splitting:** turns the capacity of a space into an arc capacity, so the normal max-flow theory applies.
- **BFS (Edmonds–Karp):** the shortest augmenting path gives a bound that does not depend on the capacities.

### Empirical study (§7.2.3.1)

Measured with `MaxFlowBenchmark` (warm-up runs, then the mean of 10; memory = used heap after `System.gc()`). Origin and destination fixed per dataset.

| Dataset | n (spaces) | m (links) | Time (ms) | Memory (MB) |
| :--- | ---: | ---: | ---: | ---: |
| Small | | | | |
| Medium | | | | |
| Large | | | | |

Conclusion: to be written after the measurements (#392).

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

To be added with the code (`sequence-diagram.puml` + `sequence-diagram.svg`, #393).

---

## 🤖 Generative AI Use

---

## 🏁 Definition of Done (DoD)

- [ ] Acceptance Criteria verified by someone other than the author (`doc/USEI15/qa-readme.md`, #394)
- [ ] Javadoc and unit tests (TDD) written and passing (`mvn clean verify`), including boundary cases and infeasible requests (§7.2.3.3)
- [ ] Unfinished code behind a feature flag, no failing tests in `main` (D9)
- [ ] Graph built with the classes of the ESINF lessons (§7.2.3.3)
- [ ] Technical report in this readme: data structures and algorithms with their justification, time complexity, assumptions and limitations (§7.2.3.3)
- [ ] Empirical study with the Small, Medium and Large datasets: execution time and memory (§7.2.3.1)
- [ ] `doc/USEI15/qa-readme.md` complete
- [ ] Assigned Work table in `doc/readme.md` updated (DEV and QA)
- [ ] Available from the Planning application menu
- [ ] Images and figures in SVG (NFR05)
- [ ] Estimate (h) and Spent (h) filled in the story and its sub-issues
