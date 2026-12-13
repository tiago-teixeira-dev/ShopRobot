# [USEI16] Night cleaning route of one space for one robot

- **Priority:** P2
- **Story Points:** L (9.5 h: DEV 8 h + QA 1.5 h)
- **Sub-issues:** #396 to #403 (#403 is the QA, by Gonçalo Leite)
- **Module / Component:** `ESINF` / `shared-library` (graph module), `app-three` (Planning application)
- **Status:** Done (QA #403 by Gonçalo Leite on 2026-12-12: Pass with remarks; see [qa-readme.md](./qa-readme.md))

---

## 👤 User Story Description

**As a** Maintenance Operator,
**I want** a night cleaning route for one robot that leaves its station, goes through every path of one space at least once and comes back,
**So that** the whole space is cleaned.

The Maintenance Operator chooses a space and the robot station where the cleaning robot starts. The robot goes to the entrance of the space nearest to that station, by the shortest path, and comes back from the same entrance by the same path. Inside the space, the robot must go through every path (edge) of the space's own map at least once and end at the entrance. The system checks whether that map allows a closed tour that uses each path exactly once (an **Eulerian circuit**: connected and every point with an even number of paths). If not, it repeats some of its paths until it does (**Eulerization**) and then builds the tour. The result is the ordered list of paths, with their spaces, that the robot follows. If no cleaning route exists, the system says so.

**Source:** Project statement, Sprint 3, USEI16. Persona: "Maintenance Manager" in the statement = Maintenance Operator.

---

## 🚦 Definition of Ready (DoR)

- [x] **Clear User Story:** *As a / I want / So that* format, persona Maintenance Operator.
- [x] **Acceptance Criteria Defined:** AC1 to AC5, copied from the issue.
- [x] **Dependencies Identified:** USEI11 (reference graph, João Teixeira): vertices, edges with length and space ids, the vertices of each space, the entrances and the robot stations (`locations.csv`).
- [x] **ESINF lesson graph classes and the Small, Medium and Large datasets in the repository** (the shortest path of the lessons is not implemented, so the story has its own Dijkstra, D1).
- [x] **Inputs/Outputs Mapped:** see the sections below.
- [x] **Estimation Complete:** Size L, sub-issues #396 to #403 (9.5 h).
- [x] **Planning application option number agreed with USEI11:** option 6 (D10).

---

## 💬 Customer Specifications & Clarifications

- The Maintenance Operator chooses the **space** and the **robot station** (AC1).
- The robot goes to the **entrance with the shortest path** from the station; the way back uses **the same path** (AC2).
- Inside the space: every edge of the space's **internal mesh** at least once, a **closed** tour that starts and ends at that entrance (AC3).
- **Eulerian** = connected (isolated vertices ignored) and every vertex with even degree; otherwise **Eulerization** before the circuit (AC3).
- If no cleaning route exists, say so (AC4).
- Output: ordered list of edges and their spaces (AC5).

### Assumptions

| ID | Assumption | Reason |
| :--- | :--- | :--- |
| A1 | The **internal mesh** of a space = `NavigationGraph.internalMapOf(space)` of USEI11: the vertices of the space in `vertex_spaces.csv` that are in the reference graph, and the horizontal segments of the space whose two ends are among them (including the ones shared with a neighbour space). Vertical segments (elevators) are never in it. | Answer of the teacher in the forum; the same map is used by every story. |
| A2 | The **entrances** of a space are the locations of type `entrance` or `main_entrance` of that space (`locations.csv`). The **station** is a location of type `robot_station`. | Statement §7.2.3.1 (`locations.csv`). |
| A3 | The path from the station to the entrance uses the **whole reference graph** of USEI11 (it may cross other spaces and elevators); its length is the sum of `distance_m`. | The station is usually in another space. |
| A4 | **Eulerization** only repeats edges of the **space's own mesh**. If the mesh is **not connected**, it cannot be made Eulerian inside the space, and no route exists (AC4). | The robot must stay inside the space while cleaning; joining two separate parts would need paths of other spaces. |
| A5 | Repeating edges should add **as little length as possible**, but the statement does not ask for the optimum. The odd vertices are paired by the **nearest pair first** (greedy, D5). | The optimal pairing (Chinese Postman problem) needs a minimum-weight perfect matching, much harder to implement and explain. |

---

## ✅ Acceptance Criteria

- [x] **AC1 - Space and station:** Given I am a Maintenance Operator, When I plan a cleaning route, Then I choose the space to clean and the robot station where the robot starts.
- [x] **AC2 - Nearest entrance, same way out and back:** Given I am a Maintenance Operator, a space and a station, When the route is planned, Then the robot goes to the entrance with the shortest path from the station and comes back by that same path.
- [x] **AC3 - Every path of the space:** Given I am a Maintenance Operator, When the route inside the space is planned, Then the system checks whether the map of the space allows a closed tour with each path once, adds repeated paths if it does not, and builds a closed tour that starts and ends at the chosen entrance.
- [x] **AC4 - No route:** Given I am a Maintenance Operator and a space or station for which no cleaning route exists, When the route is planned, Then I am told so.
- [x] **AC5 - Route shown:** Given I am a Maintenance Operator, When the route is ready, Then I see the ordered list of paths and their spaces that the robot follows.

---

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | **Nearest entrance (AC2):** one **Dijkstra** from the station vertex on the reference graph (lengths ≥ 0). The entrance with the smallest distance wins; ties → smallest vertex id, then smallest location id. The way back is the **same path reversed**. | One run gives the distance to every entrance at once. Dijkstra is correct because all lengths are non-negative. Own Dijkstra with a `PriorityQueue` and `HashMap`s on the lesson `Graph`: `Algorithms.shortestPath` of the lesson classes is not implemented yet and its `key()` lookup is O(V). |
| **D2** | **Internal mesh (A1):** the new small graph returned by `internalMapOf` (`MapGraph` of the lesson classes), wrapped by `SpaceMesh`. The reference graph is not changed. | DoD: graph built with the ESINF classes; other stories use the reference graph. |
| **D3** | **Eulerian check (AC3):** (1) the mesh is connected, ignoring vertices without edges: one BFS from the entrance reaches every vertex with degree > 0; (2) count the vertices with **odd degree**. Eulerian ⇔ connected and 0 odd vertices. | Euler's theorem for undirected graphs. Both checks are O(V + E). |
| **D4** | The circuit is built on a **multigraph** (adjacency lists of edge uses), because Eulerization adds copies of existing edges and the lesson `MapGraph` keeps one edge per pair of vertices. Each use keeps the original edge, so the result lists real paths. | A repeated path must appear twice in the tour. |
| **D5** | **Eulerization (A5):** the number of odd vertices is always even. Compute the shortest distances between the odd vertices **inside the mesh** (one Dijkstra per odd vertex); repeatedly pair the two closest odd vertices that are not yet paired; for each pair, **add a copy of every edge of the shortest path** between them. After that, every vertex has even degree. | Adding a copy of a path changes the parity of only its two ends, so each pair fixes two odd vertices. Greedy pairing is simple and usually close to the optimum. |
| **D6** | **Circuit:** **Hierholzer's algorithm**, iterative, starting at the chosen entrance: follow unused edges until stuck, then back up and splice the sub-tours. Every edge use is taken exactly once. | O(E); the iterative version (with a stack) avoids a `StackOverflowError` on the Large dataset. |
| **D7** | **No route (AC4)**, checked in this order, the first one gives the message: unknown space; unknown station (or a location that is not a robot station); space with no mesh edges; space with no entrance; mesh not connected (A4). Spaces and stations outside the reference graph are **unknown**: the reference graph is one connected part, so every entrance can be reached from every station. The messages are constants of `CleaningRoutePlanner`. | One clear reason; each one is a test (sub-issue #396). |
| **D8** | **Result** `CleaningRoute` (record): station, entrance, way out (edges), tour (edges, each marked *repeated* or not), way back (edges), and the lengths: out, inside, repeated, back, total. | AC5; tested without the console. |
| **D9** | Console: summary (entrance, lengths, number of edges, repeated edges), then the ordered list `# from → to  length  space  (repeated)` in three blocks: *To the entrance*, *Cleaning*, *Back to the station*. The full list is also written to `output/usei16-cleaning-route.csv`. | AC5; the Large dataset can give long tours (NFR03: integration through files). |
| **D10** | Planning application **option 6** (in `app-three`); option 5 is left for USEI15. The spaces and the stations are listed numbered and chosen by number. Feature flag `feature.nightCleaning`. Off: "This feature is not available yet." | AC1; planning decision: options in the Planning application. |
| **D11** | Lengths are `double`, shown with 2 decimals; Dijkstra uses a `PriorityQueue` keyed by distance. | Same units as `distance_m`. |

---

## 🛠️ Implementation

| Class | Module | Responsibility |
| :--- | :--- | :--- |
| `SpaceMesh` | `shared-library`, `com.example.navigation.cleaning` | `of(nav.internalMapOf(spaceId))`: internal mesh of a space (A1, D2); `edges()`, `oddVertices()`, `isConnected()`, `isEulerian()` (D3). |
| `EdgeUse` (record) | `shared-library`, `com.example.navigation.cleaning` | One use of a segment in the multigraph, marked *repeated* when added by the Eulerization (D4). |
| `ShortestPaths` | `shared-library`, `com.example.navigation.cleaning` | Own Dijkstra (`PriorityQueue` and `HashMap`s) on a lesson `Graph`: distances and the steps of the shortest path (D1, D11). Used for the way to the entrance and for the Eulerization. |
| `EntranceAccess` (record) | `shared-library`, `com.example.navigation.cleaning` | Nearest entrance, way out and way back (AC2, D1), returned by `CleaningRoutePlanner.nearestEntrance`. |
| `Eulerizer` | `shared-library`, `com.example.navigation.cleaning` | Pairs the odd vertices and adds the repeated edges (D5). |
| `EulerCircuit` | `shared-library`, `com.example.navigation.cleaning` | Hierholzer from a start vertex on the multigraph (D4, D6). |
| `CleaningRoutePlanner` | `shared-library`, `com.example.navigation.cleaning` | `plan(graph, spaceId, stationId)`: entrance (D1), mesh, Eulerization, circuit, way back; the reasons of D7. |
| `CleaningRoute`, `RouteStep` (records) | `shared-library`, `com.example.navigation.cleaning` | Result of D8. |
| `NoCleaningRouteException` | `shared-library`, `com.example.navigation.cleaning` | Carries the reason of D7 (AC4). |
| `CleaningRouteCsvWriter` | `shared-library`, `com.example.navigation.cleaning` | Writes `output/usei16-cleaning-route.csv` (D9). |
| `CleaningRouteUI` | `app-three`, `com.example.appthree.ui` | Lists the spaces with segments and the stations, asks one of each by number (Enter goes back, a wrong number asks again), prints the summary and, on `y`, the route; saves the CSV (AC1, AC5, D9). |
| `PlanningConsoleUI` (USEI11) | `app-three` | Option 6 behind `feature.nightCleaning` (D10). |
| `CleaningRouteBenchmark` | `shared-library`, `src/test` | Empirical study with the three datasets (#401). |

### Main signatures

```java
// com.example.navigation.cleaning
public static CleaningRoute CleaningRoutePlanner.plan(NavigationGraph nav, String spaceId, String stationId)
        // NoCleaningRouteException with one of the messages of D7
public static EntranceAccess CleaningRoutePlanner.nearestEntrance(NavigationGraph nav, NavLocation station,
                                                                  List<NavLocation> entrances)
public static SpaceMesh SpaceMesh.of(Graph<NavVertex, NavEdge> map)   // edges(), oddVertices(), isConnected(), isEulerian()
public static List<EdgeUse> Eulerizer.eulerize(SpaceMesh mesh)
public static List<RouteStep> EulerCircuit.from(List<EdgeUse> uses, int startVertexId)
public static void CleaningRouteCsvWriter.write(CleaningRoute route, Path file) throws IOException

public record EdgeUse(NavEdge edge, boolean repeated)
public record RouteStep(int fromVertex, int toVertex, NavEdge edge, boolean repeated) { double lengthM() }
public record EntranceAccess(NavLocation entrance, List<RouteStep> wayOut, List<RouteStep> wayBack) { double lengthM() }
public record CleaningRoute(NavLocation station, NavLocation entrance, List<RouteStep> wayOut,
                            List<RouteStep> tour, List<RouteStep> wayBack)
        // wayOutLengthM(), tourLengthM(), repeatedLengthM(), repeatedSteps(), wayBackLengthM(), totalLengthM()
```

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USEI11 (done):** reference graph, `internalMapOf(space)`, entrances and robot stations; Planning application menu.
- **ESINF lessons:** `Graph`, `MapGraph`, `Edge` classes; Dijkstra written for this story (D1).
- **Datasets:** Small, Medium and Large CSV files in the repository.

### Downstream Dependencies (Impacted by this story)
- **None** in Sprint 3.

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| Navigation graph | USEI11 graph | Yes | Planning application (loaded) | reference graph |
| Space | number in the list | Yes | Console | only spaces with internal edges are listed; Enter goes back |
| Robot station | number in the list | Yes | Console | locations of type `robot_station` |
| Show the whole route | `y` / `n` | Yes | Console | D9 |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| Summary | text | Console | entrance, lengths, edges, repeated edges |
| Ordered route | text | Console (on `y`) | `12  V451 -> V452  2.00 m  S0034 (repeated)` |
| Full route | CSV | `output/usei16-cleaning-route.csv` | `part;order;from;to;distance_m;space_ids;repeated` (part: `out`, `cleaning`, `back`; `space_ids` separated by commas) |
| Messages | text | Console | the reasons of D7 |

Example of the summary (Small dataset, space 4, station 1):

```
Night cleaning route of space S0004 Galleria (corridor) from station STATION_L-4
Nearest entrance: ENT_S0004_5733 at V5733, 135.68 m from the station
To the entrance: 30 segments, 135.68 m
Cleaning:        480 segments, 1853.39 m (121 repeated, 253.35 m repeated)
Back to station: 30 segments, 135.68 m
Total:           540 segments, 2124.74 m
The full route was saved in output/usei16-cleaning-route.csv.
Show the whole route? (y/n):
```

On the Small dataset, 330 of the 334 spaces have a route from the first station; the other 4 have no entrance.

---

## ⚠️ Edge Cases

- **Space already Eulerian:** no repeated edges; the tour uses each edge exactly once.
- **Space with odd vertices:** repeated edges are added (D5) and marked *repeated*.
- **Space with one edge (two odd vertices):** the edge is repeated: entrance → other end → entrance.
- **Mesh not connected (A4):** "The map of S… is not connected, so one robot cannot clean it."
- **Space without internal edges:** "The space S… has no segments to clean."
- **Space without entrance:** "The space S… has no entrance."
- **Space or station outside the reference graph:** unknown (D7), so there is always a path from the station to the entrances.
- **Station inside the space, at the entrance:** way out and back with 0 edges.
- **Two entrances at the same distance:** the smallest vertex id (D1).
- **Unknown space or station:** refused (D7).

---

## 🚧 Known Limitations

- **Greedy pairing (A5, D5):** the repeated length is small but not always the minimum (the optimum is the Chinese Postman problem).
- **Cleaning inside the space only (A4):** a space whose map has separate parts cannot be cleaned in one tour.
- **Battery and time** of the cleaning robot are not considered.
- **Spaces with many odd vertices:** the Eulerization runs one Dijkstra per odd vertex inside the space, so it is the slowest step (up to about 3 s for one space of the Large dataset, see the empirical study). Stopping each Dijkstra when every other odd vertex is reached would make it faster.
- **Parallel segments:** the lesson `MapGraph` keeps one segment per pair of vertices, so if the data had two segments between the same two vertices of a space only one would be cleaned (USEI11 already merges repeated records).

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC1) | Load the Small dataset, open the option | Spaces and stations listed and chosen by number |
| **TC-02** (AC2) | Space with two entrances | The entrance with the shorter path is used; way back = way out reversed |
| **TC-03** (AC3) | Space with odd vertices | Repeated edges marked; every edge of the mesh appears at least once; tour starts and ends at the entrance |
| **TC-04** (AC4) | Space with a map in separate parts | "is not connected, so one robot cannot clean it" |
| **TC-05** (AC5) | Answer `y` | Ordered list in three blocks; CSV written |
| **TC-06** (D10) | `-Dfeature.nightCleaning=false` | "This feature is not available yet." |
| **TC-07** (D10) | Option 6 before option 1 | "Load the navigation graph first." |

### Automated tests (TDD #396)

Written first in #396 against skeletons that throw `UnsupportedOperationException`; each test has `@Disabled` until the sub-issue that implements it (#397, #398, #399), so the `main` build stays green. #397 added `ShortestPathsTest` and `NearestEntranceTest` and enabled the D7 checks of the unknown space and station. #398 enabled `SpaceMeshTest`, `EulerizerTest` and the D7 checks of a space without segments, without entrance and not connected; #399 enabled the rest (`EulerCircuitTest` and the whole planner): no test of the story is disabled any more.

| Test class | Tests |
| :--- | :--- |
| `SpaceMeshTest` | `edgesAreListedOnceByEdgeId`, `squareIsEulerian`, `pathHasTwoOddVertices`, `connectedIgnoringVerticesWithoutSegments`, `separatePiecesAreNotConnected`, `mapWithoutSegments` |
| `EulerizerTest` | `alreadyEulerianAddsNothing`, `pathOfTwoSegmentsRepeatsBoth`, `singleSegmentIsRepeated`, `pairsTheClosestOddVertices`, `afterEulerizationEveryVertexIsEven`, `separatePiecesAreRefused` |
| `EulerCircuitTest` | `squareIsWalkedOnceAround`, `startsAndEndsAtTheChosenVertex`, `everyUseIsWalkedOnce`, `longCycleHasNoStackOverflow`, `noUsesGiveAnEmptyTour`, `oddVerticesOrUnknownStartAreRefused` |
| `ShortestPathsTest` (#397) | `shortestByLengthNotBySegments`, `stepsKeepTheSegmentsAndTheMark`, `sourceHasNoSteps`, `otherPartIsNotReached`, `sourceOutsideTheGraphReachesNothing`, `graphIsNotChanged` |
| `NearestEntranceTest` (#397) | `ac2_nearestEntranceByLength`, `ac2_wayBackIsTheWayOutReversed`, `wayCrossesOtherSpaces`, `tieGoesToTheSmallerVertexId`, `tieDoesNotDependOnTheOrder`, `sameVertexGoesToTheSmallerLocationId`, `stationAtTheEntrance`, `noEntranceIsRefused`, `graphIsNotChanged` |
| `CleaningRoutePlannerTest` | `ac2_nearestEntrance`, `ac2_tieGoesToTheSmallerVertexId`, `ac2_wayBackIsTheWayOutReversed`, `ac3_alreadyEulerianSpace`, `ac3_oddVerticesAreMadeEven`, `ac3_everySegmentAtLeastOnce`, `stationAtTheEntrance`, `ac4_spaceNotConnected`, `ac4_noEntrance`, `ac4_noSegments`, `ac4_unknownSpaceOrStation`, `ac4_reasonsAreCheckedInOrder`, `graphIsNotChanged` |
| `CleaningRouteCsvWriterTest` (#400) | `writesTheThreeParts`, `repeatedStepsAreMarked`, `createsTheFolder`, `blockedPathThrows` |
| `CleaningRouteUITest` (#400) | `ac1_spacesAndStationsAreListed`, `ac2_ac3_summaryIsPrinted`, `ac5_routeIsPrinted`, `answerNo_stepsAreNotPrinted`, `d9_csvIsWritten`, `invalidChoiceAsksAgain`, `enterGoesBack`, `ac4_noRouteShowsTheReason`, `ac4_noEntranceShowsTheReason`, `noGraph_askToLoadFirst`, `fileCannotBeWritten_errorIsShown` |
| `PlanningCleaningRouteOptionTest` (#400) | `givenNoGraphLoaded_whenOption6_thenAskToLoadFirst`, `givenFlagOff_whenOption6_thenNotAvailable`, `givenSmallDataset_whenSpaceAndStationChosen_thenRouteIsShownAndSaved` |

Small examples used in the tests (lengths in metres, entrance A):

```
Square (Eulerian):   A —1— B —1— C —1— D —1— A
  → tour A, B, C, D, A: 4 edges, 4 m, nothing repeated

Path (odd A and C):  A —2— B —3— C
  → odd vertices A and C; the shortest path A–B–C is repeated
  → tour A, B, C, B, A: 4 edges, 10 m, 2 repeated (5 m)
```

---

## 📊 Data Structures, Algorithms and Complexity

V, E = vertices and edges of the reference graph; Vs, Es = vertices and edges of the space's mesh; k = odd vertices of the mesh.

| Operation | Time | Space | Notes |
| :--- | :---: | :---: | :--- |
| Dijkstra from the station (D1) | O((V + E) log V) | O(V) | `PriorityQueue`; distances to every entrance at once |
| Build the mesh (D2) | O(Vs + Es) | O(Vs + Es) | `internalMapOf`: the segments of the space are kept by USEI11 in a map by space |
| Degrees, odd vertices, BFS (D3) | O(Vs log Vs + Es) | O(Vs) | `outDegree` of the lesson graph, odd vertices sorted by id, `ArrayDeque` for the BFS |
| Distances between odd vertices (D5) | O(k · (Vs + Es) log Vs) | O(k²) | one Dijkstra per odd vertex inside the mesh |
| Greedy pairing (D5) | O(k² log k) | O(k²) | all pairs sorted by distance |
| Repeated edges (D5) | O(k · Vs) | O(Es) | at most one path of ≤ Vs edges per pair |
| Hierholzer (D6) | O(Vs + Es′) | O(Es′) | Es′ = edges after Eulerization (≤ Es + k·Vs/2); `HashMap` of use indexes per vertex, `ArrayDeque` stack |
| List the spaces in the UI (AC1) | O(S · (Vs + Es)) | O(Vs + Es) | one `internalMapOf` per space, S = spaces |
| **Total** | **O((V + E) log V + k · (Vs + Es) log Vs)** | O(V + E) | the Dijkstras dominate |

- **Dijkstra:** the shortest path with non-negative lengths; the priority queue keeps the next closest vertex in O(log V).
- **Multigraph with adjacency lists of edge uses (D4):** each use is marked once, so Hierholzer is linear.
- **Iterative Hierholzer (D6):** an explicit stack instead of recursion, safe for long tours.
- **Graph (ESINF lessons, `MapGraph`):** adjacency maps; the neighbours of a vertex are read in O(degree), good for the sparse navigation graph.

### Empirical study (§7.2.3.1)

Measured with `CleaningRouteBenchmark` (`shared-library`, `src/test`; not a JUnit test). Each dataset is loaded once; then only the planning is timed. For each dataset: the **space with the most segments**, from the first robot station (`STATION_L-4`): 3 warm-up runs, then the **mean of 10 runs** (`System.nanoTime`), split into the way to the entrance (`nearestEntrance`) and the rest (mesh, Eulerization, Hierholzer). Memory allocated = bytes allocated by one plan while it runs (`ThreadMXBean`), released when the route is ready. Then **every space** with segments, once.

```
java -cp shared-library/target/classes;shared-library/target/test-classes com.example.navigation.cleaning.CleaningRouteBenchmark data/esinf 10
```

Machine: JDK 21.0.13, 2 processors, max heap 1.5 GB (Linux).

**Largest space of each dataset**

| Dataset | V | E | Space | Vs | Es | k (odd) | Tour steps | Repeated | Total (m) | Entrance (ms) | Inside (ms) | Total (ms) | Memory allocated (MB) | Entrance / ((V + E) log₂ V) (ns) | Inside / (k (Vs + Es) log₂ Vs) (ns) |
| :--- | ---: | ---: | :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Small | 5 360 | 13 453 | S0003 | 727 | 1 482 | 422 | 1 865 | 383 | 8 185.72 | 4.2 | 108.8 | 112.9 | 114.5 | 17.9 | 12.3 |
| Medium | 10 179 | 27 474 | S0003 | 1 195 | 2 644 | 654 | 3 172 | 528 | 10 085.42 | 9.7 | 299.4 | 309.2 | 300.5 | 19.4 | 11.7 |
| Large | 36 377 | 104 897 | S0275 | 4 904 | 14 349 | 240 | 14 555 | 206 | 32 452.81 | 36.9 | 818.8 | 855.7 | 486.6 | 17.2 | 14.5 |

**Every space with segments** (one run after one warm-up pass)

| Dataset | Spaces | Routes | No route | Total (s) | Mean per space (ms) | Slowest (ms) |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| Small | 334 | 330 | 4 | 1.11 | 3.3 | 100.5 |
| Medium | 334 | 330 | 4 | 2.80 | 8.4 | 328.8 |
| Large | 334 | 330 | 4 | 18.24 | 54.6 | 3 214.9 |

- **Correctness check:** in every dataset 330 of the 334 spaces get a route; the other 4 have no entrance (D7). In each tour the number of steps is Es plus the repeated ones (for example 1 482 + 383 = 1 865), as D5 expects.
- **Way to the entrance:** one Dijkstra on the whole reference graph, 4.2 ms (Small) to 36.9 ms (Large). The column divided by (V + E) log₂ V stays at about 17 to 19 ns, with no growing trend, which agrees with O((V + E) log V).
- **Inside the space:** the k Dijkstras of the Eulerization dominate (more than 95 % of the time). Divided by k (Vs + Es) log₂ Vs the time stays at about 12 to 15 ns, which agrees with O(k (Vs + Es) log Vs). This is why the largest space of Medium (654 odd vertices) is slower per segment than the one of Large (240 odd vertices): the number of odd vertices matters as much as the size of the space.
- **Memory:** the route itself only points to existing segments (O(Es′)). While it runs, the plan allocates temporary maps for each Dijkstra, which grow with k · Vs (115 MB to 487 MB in total, freed by the garbage collector when the route is ready).
- **In the application** one route takes less than 1 s for the largest spaces of the three datasets (54.6 ms on average in Large), so the option answers at once; planning every space of Large takes about 18 s.

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USEI16 Night cleaning route](./qa-readme.md)

---

## 🧩 Related Modules & Classes

- **Cleaning route (`shared-library`, `com.example.navigation.cleaning`):** `ShortestPaths`, `EntranceAccess`, `SpaceMesh`, `EdgeUse`, `Eulerizer`, `EulerCircuit`, `CleaningRoutePlanner`, `CleaningRoute`, `RouteStep`, `NoCleaningRouteException`, `CleaningRouteCsvWriter`
- **ESINF lesson classes:** `Graph`, `MapGraph`, `Edge` (own Dijkstra, D1)
- **UI (`app-three`):** `CleaningRouteUI` (new), option 6 of `PlanningConsoleUI` (USEI11)
- **Tests:** `ShortestPathsTest`, `NearestEntranceTest`, `SpaceMeshTest`, `EulerizerTest`, `EulerCircuitTest`, `CleaningRoutePlannerTest`, `CleaningRouteCsvWriterTest`, `CleaningRouteUITest`, `PlanningCleaningRouteOptionTest`; empirical study `CleaningRouteBenchmark`

### Flow of a cleaning route

```
Planning option 6 (USEI16)
└─ CleaningRouteUI.run(navigationGraph)
   ├─ chooses the space and the station              ← AC1
   ├─ CleaningRoutePlanner.plan(nav, space, station)
   │  ├─ SpaceMesh.of(internalMapOf(space))          ← A1, D2
   │  ├─ nearestEntrance: ShortestPaths (Dijkstra)   ← AC2, D1
   │  │  └─ way back = way out reversed              ← AC2
   │  ├─ mesh.isConnected()? odd vertices?           ← AC3 check, D3
   │  ├─ Eulerizer.eulerize(mesh)                    ← AC3 repeated segments, D5
   │  ├─ EulerCircuit.from(uses, entrance)           ← AC3 closed tour, D6
   │  └─ or NoCleaningRouteException                 ← AC4, D7
   ├─ CleaningRouteCsvWriter.write(route)            ← D9
   └─ prints the summary, and the route on y         ← AC5
```

---

## 🔄 Sequence Diagram

![Sequence diagram of USEI16](./sequence-diagram.svg)

Source: [sequence-diagram.puml](./sequence-diagram.puml)

---

## 🤖 Generative AI Use

- **Tool:** Claude (Anthropic).
- **Purpose:** support for this documentation (structure, decisions, complexity, tests, empirical study and sequence diagram) and for the code of #396 to #401 (tests first, `ShortestPaths`, `SpaceMesh`, `Eulerizer`, `EulerCircuit`, `CleaningRoutePlanner`, `CleaningRouteCsvWriter`, `CleaningRouteUI`, option 6, benchmark). The author reviewed every decision and changed some of them (the map of the space from `internalMapOf`, as the forum answered; an own Dijkstra; `@Disabled` on every test until its sub-issue, so `main` never had failing tests).

---

## 🏁 Definition of Done (DoD)

- [x] Acceptance Criteria verified by someone other than the author (`doc/USEI16/qa-readme.md`, #403)
- [x] Javadoc and unit tests (TDD) written and passing (`mvn clean verify`), including boundary cases and infeasible requests (§7.2.3.3)
- [x] Unfinished code behind a feature flag (`feature.nightCleaning`), no failing tests in `main`: tests written first with `@Disabled` until their sub-issue (D10)
- [x] Graph built with the classes of the ESINF lessons (§7.2.3.3)
- [x] Technical report in this readme: data structures and algorithms with their justification, time complexity, assumptions and limitations (§7.2.3.3)
- [x] Empirical study with the Small, Medium and Large datasets: execution time and memory (§7.2.3.1)
- [x] `doc/USEI16/qa-readme.md` complete
- [x] Assigned Work table in `doc/readme.md` updated (DEV)
- [x] Available from the Planning application menu (option 6)
- [x] Images and figures in SVG (NFR05)
- [x] Estimate (h) and Spent (h) filled in the story and its sub-issues
