# [USEI13] Individual delivery route optimization

- **Priority:** P1
- **Story Points:** L (11 h: DEV 9.5 h + QA 1.5 h)
- **Spent:** 8.5 h = DEV 7.5 h (#372 1 h, #373 1.5 h, #374 1 h, #375 1 h, #376 2 h, #377 0.5 h, #378 0.5 h) + QA 1 h (#379)
- **Sub-issues:** #372 to #379 (#379 is the QA, by Tiago Teixeira)
- **Module / Component:** `ESINF` / `shared-library` (`com.example.navigation.route`), `app-three` (Planning application, option 4)
- **Status:** Done (QA #379 by Tiago Teixeira on 2026-12-12: Pass with remarks; bug B1 fixed and re-tested)

---

## 👤 User Story Description

**As a** System Operator,
**I want** the shortest delivery route of a sub-order, from the robot's station through every shop of the sub-order to the delivery spot,
**So that** the robot travels as little as possible.

For a sub-order, the System Operator gives the robot station, the stores to visit and the delivery spot. A store counts as visited when the robot reaches its **main entrance**. The order of the stores is chosen with the distances of USEI12. Up to **K** stores the system finds the best order; above K it uses a faster method that gives a good but not always the best route. K is measured by experiment: the largest number of stores for which the best route is always found in at most 30 seconds, trying different sets of stores for each number of stores. The chosen route is then rebuilt on the detailed graph, point by point. The result shows the store order, every point and space crossed, the total distance in metres, the computation time in seconds and whether the route is the best one or an approximation. If no route exists, the system says so.

**Source:** Project statement, Sprint 3, USEI13. Persona: "Logistics Operator" in the statement = System Operator.

---

## 🚦 Definition of Ready (DoR)

- [x] **Clear User Story:** *As a / I want / So that* format, persona System Operator.
- [x] **Acceptance Criteria Defined:** AC1 to AC7, copied from the issue.
- [x] **Dependencies Identified:** USEI12 (reduced graph and distance matrix, done) and USEI11 (detailed graph, locations, spaces, done).
- [x] **ESINF lesson graph classes and the Small, Medium and Large datasets in the repository** (`com.example.graph`, `data/esinf/{small,medium,large}`).
- [x] **Inputs/Outputs Mapped:** see the sections below.
- [x] **Estimation Complete:** L, 11 h, sub-issues #372 to #379.
- [x] **Planning application option number:** option 4 of `PlanningConsoleUI` (D10).

---

## 💬 Customer Specifications & Clarifications

- No question about USEI13 was asked in the ESINF forum (checked on 2026-12-10).
- The answers given for USEI12 apply, because USEI13 uses its matrix: the **reference graph** (largest connected component) is used, and the algorithm must also work when stops cannot be reached (AC6).

### Assumptions

| ID | Assumption | Reason |
| :--- | :--- | :--- |
| A1 | A **store** is a space of type `store` in `spaces.csv`; it is visited at its **main entrance** (`main_entrance` in `locations.csv`). In the three datasets each store has at most one main entrance (256 main entrances for 257 stores). | AC1. |
| A2 | The System Operator gives the station and the delivery spot by their **location id** (`STATION_L-4`, `DELIVERY_L-3`) and the stores by their **space id** (`S0044`). The sub-order is typed in the console, not read from the orders of the database. | The issue: "the System Operator gives the robot station, the stores to visit and the delivery spot". |
| A3 | The distance between two stops is the shortest distance of the matrix of USEI12, in metres. It is the same in both directions (undirected graph). | USEI12 AC6; the 2-opt of the heuristic needs it (D4). |
| A4 | A store whose main entrance is not in the reference graph (in a part removed by USEI11, or no main entrance at all) cannot be reached: **no route** (AC6). `NavigationGraph` only keeps the spaces of the reference graph, so an unknown space id gives the same answer. | AC6; USEI11 keeps only the reference graph for the planning features. |
| A5 | A store typed twice is visited once. A sub-order has at least one store. | A store is visited when its main entrance is reached. |
| A6 | The **computation time** is measured around the whole plan: matrix of the stops, order of the stores and route on the detailed graph. The reduced graph and its matrix are not included: they are built once when the network is loaded (USEI12 AC7). | AC7. |
| A7 | The **route length** is the length in metres, not the travel time of the robot. | "the robot travels as little as possible". |

---

## ✅ Acceptance Criteria

- [x] **AC1 - Store visited at its main entrance:** Given I am a System Operator and a sub-order with several stores, When the route is computed, Then each store is visited at its main entrance.
- [x] **AC2 - Best route up to K stores:** Given I am a System Operator and a sub-order with K stores or fewer, When the route is computed, Then it is the shortest one; with more than K stores an approximate method may be used.
- [x] **AC3 - K measured with different store sets:** Given I am a System Operator, When K is measured, Then different sets of stores are tried for each number of stores.
- [x] **AC4 - Value of K:** Given I am a System Operator, When the experiment ends, Then K is the largest number of stores for which the shortest route is always found in at most 30 seconds.
- [x] **AC5 - Full route on the detailed graph:** Given I am a System Operator and the chosen store order, When the route is shown, Then it is rebuilt on the detailed graph from the station, through every store, to the delivery spot.
- [x] **AC6 - No route:** Given I am a System Operator and a sub-order whose stores or spot cannot be reached, When the route is computed, Then I am told that no route exists.
- [x] **AC7 - Route result:** Given I am a System Operator, When a route is found, Then I see the store order, every point and space crossed in order, the total distance in metres, the computation time in seconds, and whether it is the best route or an approximation.

(The boxes are ticked by the QA, #379.)

---

## 🧭 Decisions

| ID | Decision | Reason |
| :--- | :--- | :--- |
| **D1** | The problem is a **shortest Hamiltonian path with fixed ends** (station → every store once → spot) over a small **complete matrix of the stops**: row and column 0 the station, 1 to m the main entrances, m + 1 the spot. Each cell is read from the matrix of USEI12 in O(1). | The order only needs the distances between the stops, not the whole graph. USEI12 already has all the shortest distances between relevant vertices, and every location (station, main entrance, spot) is a relevant vertex. |
| **D2** | **Exact method: Held-Karp** dynamic programming over the subsets of stores (`StoreOrderSolver.optimal`). `best[S][j]` = shortest route from the station through exactly the stores of S, ending at store j. The subsets are the bits of an `int`; the table is one flat `double[2^m · m]`. | Exact (AC2) and much faster than trying every order: O(2^m · m²) instead of O(m!). For 15 stores, 7.4 × 10⁶ steps instead of 1.3 × 10¹² orders. The time does not depend on which stores are chosen, so K is stable (AC4). |
| **D3** | The order is rebuilt **from the table itself** (the store before j is the one whose value plus d(i, j) gives exactly `best[S][j]`), with no second table of "previous store". | Halves the memory, which is what limits K (D6). |
| **D4** | **Heuristic above K: nearest neighbour, then 2-opt** (`StoreOrderSolver.heuristic`). 2-opt reverses a block of stores (`a b … c e` → `a c … b e`) while that makes the route shorter; each try costs O(1) because only two joins change. The station and the spot never move. | Very fast (at most 0.06 s in the study) and on average 1 % to 5 % longer than the optimum (k-study). The nearest neighbour alone makes clear mistakes (going forward and then coming back), which 2-opt corrects. |
| **D5** | **Route on the detailed graph:** one **Dijkstra** on the reference graph of USEI11 between each two stops in a row (with hash maps, stopping when the destination leaves the queue); the legs are joined. | AC5. The matrix of USEI12 keeps only distances (keeping the next vertex of every pair would add n² ints, about 400 MB in Large). m + 1 short searches are cheap compared with the order. |
| **D6** | **K = 24** (`DeliveryRoutePlanner.K`), measured in #376 with 10 random sub-orders for each number of stores in the three datasets. With 25 stores the table of Held-Karp needs 6.4 GB and does not fit in the 4 GB heap. | AC3, AC4. See the empirical study. |
| **D7** | Exact method if m ≤ min(K, `MAX_EXACT_STORES` = 25) **and its table fits in the free heap**, heuristic otherwise. The result says which one was used (`optimal`). | AC2, AC7. |
| **D11** | **Fix of bug B1 (QA #379):** before Held-Karp, `DeliveryRoutePlanner.usesExactMethod(m)` compares the size of the table (`StoreOrderSolver.exactTableBytes(m)` = 2^m · m · 8 bytes) plus 64 MB with the free heap (`maxMemory` minus the heap in use; one `System.gc()` and a second look when it seems not to fit). If it does not fit, the heuristic is used and the UI says why ("not enough memory for the exact method … e.g. -Xmx6g"). An `OutOfMemoryError` of Held-Karp is also caught and the heuristic is used. | With K = 24 fixed, 24 stores needed 3 GB: on a machine with a 2.9 GB heap the whole Planning application stopped with `Java heap space` and the loaded graph was lost. Now it never stops; the exact method is used whenever the machine can, so the real K is the memory of the machine (23 there, 24 with 4 GB or more). |
| **D8** | **Spaces crossed** = the spaces of each **segment** walked (`space_id` and `other_space_id` of `edges.csv`), written again only when they change. For a segment between two spaces, the space the route is already in comes first. | AC7. The spaces of the **vertices** would list the store at every border vertex the route passes along a corridor (about twice as many spaces for a route with one store in Small). |
| **D9** | `plan` returns a `RouteResult`: the route, or the reason why there is none (AC6). Invalid input (unknown station or spot, no store, a space that is not a store, negative K, no graph) throws `IllegalArgumentException`; the UI prints `Error: …`. | "No route" is a normal answer, not an error of the caller; a typing error is. |
| **D10** | Option **4** of the Planning application, "Delivery route of a sub-order", behind the feature flag `feature.deliveryRoute` (on by default). It lists the stations and the spots, asks the station, the stores (separated by commas or spaces) and the spot. | Planning decision: graph features in `shared-library`, options in the Planning application. |

---

## 🛠️ Implementation

| Class | Module | Responsibility |
| :--- | :--- | :--- |
| `StoreOrderSolver` | `shared-library`, `com.example.navigation.route` | `optimal` (Held-Karp, D2 and D3) and `heuristic` (nearest neighbour and 2-opt, D4) over a matrix of stops. |
| `StoreOrder` (record) | `shared-library`, `com.example.navigation.route` | The order of the store stops, its length and whether it is optimal. |
| `DeliveryRoutePlanner` | `shared-library`, `com.example.navigation.route` | Checks the request, builds the matrix of the stops from USEI12, chooses the method (D7), rebuilds the route (D5) and the spaces (D8). Holds `K = 24`. |
| `DeliveryRoute` (record) | `shared-library`, `com.example.navigation.route` | Store order, vertices, spaces, distance, time, optimal (AC7). |
| `RouteResult` (record) | `shared-library`, `com.example.navigation.route` | A route or the reason why there is none (AC6). |
| `DeliveryRouteUI` | `app-three`, `com.example.appthree.ui` | Option 4: asks the sub-order and prints the route. |
| `PlanningConsoleUI` (USEI11) | `app-three`, `com.example.appthree.ui` | New option 4 behind `feature.deliveryRoute` (D10). |
| `DeliveryRouteStudy` | `shared-library`, `src/test` | Measure of K and empirical study (#376). |

### Main signatures

```java
// com.example.navigation.route
public static Optional<StoreOrder> StoreOrderSolver.optimal(double[][] distances)    // Held-Karp
public static Optional<StoreOrder> StoreOrderSolver.heuristic(double[][] distances)  // nearest neighbour + 2-opt
public static long StoreOrderSolver.exactTableBytes(int stores)                    // 2^m · m · 8 bytes (B1)
public record StoreOrder(List<Integer> stores, double distanceM, boolean optimal)

public final class DeliveryRoutePlanner {
    public static final int K = 24;
    public DeliveryRoutePlanner(NavigationGraph navigation, ReducedNavigationGraph reduced, int k)
    public DeliveryRoutePlanner(NavigationGraph navigation, ReducedNavigationGraph reduced, int k,
                                LongSupplier freeMemory)                          // tests of bug B1
    public boolean usesExactMethod(int stores)                                     // m ≤ K and the table fits (B1)
    public RouteResult plan(String stationId, List<String> storeIds, String spotId)
}
public record DeliveryRoute(List<String> storeOrder, List<NavVertex> vertices, List<String> spaces,
                            double distanceM, double seconds, boolean optimal)
public record RouteResult(DeliveryRoute route, String noRouteReason) { Optional<DeliveryRoute> optionalRoute() }
```

---

## 🔗 Found Out Dependencies

### Upstream Dependencies (Required before starting)
- **USEI12 (done):** `ReducedNavigationGraph.distance(a, b)` in O(1), built when the network is loaded and kept in `PlanningConsoleUI.reducedGraph()`.
- **USEI11 (done):** `NavigationGraph`: `referenceGraph()`, `robotStations()`, `deliverySpots()`, `space(id)`, `mainEntranceOf(space)`, `spaces()`, `verticesOf(space)`; Planning application menu.
- **ESINF lessons:** `Graph`, `MapGraph`, `Edge` classes in the repository.

### Downstream Dependencies (Impacted by this story)
- **None** in Sprint 3.

---

## 📥 Input & Output Data

### Inputs
| Field Name | Data Type | Required | Source | Example / Constraints |
| :--- | :--- | :--- | :--- | :--- |
| Navigation network | USEI11 + USEI12 | Yes | Planning option 1 (loaded) | reference graph, reduced graph and matrix |
| Robot station | text | Yes | Console | location id of a robot station of the reference graph, e.g. `STATION_L0` |
| Stores | text | Yes | Console | space ids separated by commas or spaces, e.g. `S0018, S0020, S0030` |
| Delivery spot | text | Yes | Console | location id of a delivery spot, e.g. `DELIVERY_L0` |

### Outputs
| Field Name | Data Type | Destination | Example / Description |
| :--- | :--- | :--- | :--- |
| Method | text | Console | `Optimal route (24 stores or fewer: exact method)` or `Approximate route (more than 24 stores: heuristic)` |
| Store order | text | Console | `Store order: S0018 -> S0020 -> S0045 -> S0040 -> S0030` |
| Distance | text | Console | `Total distance: 648.31 m` |
| Time | text | Console | `Computation time: 0.004 s` |
| Spaces | text | Console | `Spaces crossed (n): S0295 -> S0328 -> S0329 -> ...` |
| Points | text | Console | `Points crossed (n): 5839 -> 5206 -> ...` (vertex ids) |
| Messages | text | Console | "Load the navigation graph first.", "No route: …", "Error: …", "This feature is not available yet." |

Example with the Small dataset:

```
Robot stations: STATION_L-4, STATION_L-3, STATION_L-2, STATION_L-1, STATION_L0, STATION_L0.5, STATION_L1, STATION_L1.5
Delivery spots: DELIVERY_L-4, DELIVERY_L-3, DELIVERY_L-2, DELIVERY_L-1, DELIVERY_L0, DELIVERY_L0.5, DELIVERY_L1, DELIVERY_L1.5
Robot station (location ID): STATION_L-4
Stores of the sub-order (space IDs separated by commas, e.g. S0044, S0098): S0044, S0098, S0210
Delivery spot (location ID): DELIVERY_L-3
Optimal route (24 stores or fewer: exact method)
Store order: S0098 -> S0044 -> S0210
Total distance: 654.44 m
Computation time: 0.014 s
Spaces crossed (162): S0295 -> S0328 -> S0329 -> ...
Points crossed (182): 5839 -> 5206 -> 5200 -> ...
```

---

## ⚠️ Edge Cases

- **Network not loaded:** "Load the navigation graph first.".
- **One store:** station → its main entrance → spot.
- **Exactly K stores:** exact method; **K + 1 stores:** heuristic, marked as approximate (AC2).
- **Repeated store:** visited once (A5).
- **Store in a part removed by USEI11, store without main entrance, unknown space id:** "No route: …" with the store id (AC6, A4).
- **Stops in different parts of the graph:** infinite distance in the matrix → "No route" (AC6); tested on matrices in `StoreOrderSolverTest`.
- **No store, unknown station or spot, station given as spot (or the reverse), a corridor given as a store:** "Error: …".
- **Feature flag off:** "This feature is not available yet.".
- **More than 25 stores with K set higher:** the planner uses the heuristic anyway (D7); `optimal` refuses more than 25 stores.
- **K stores or fewer but not enough free heap for the table (bug B1):** heuristic, "Approximate route (not enough memory for the exact method with N stores: heuristic; … e.g. -Xmx6g)"; the application and the loaded graph stay (D11).

---

## 🚧 Known Limitations

- **K is limited by memory, not by time:** the Held-Karp table is 2^m · m doubles (1.5 GB for 23 stores, 3 GB for 24). K = 24 needs a heap of about 3.2 GB or more (the default heap is ¼ of the RAM, so about 13 GB of RAM, or `-Xmx4g`); with less, the exact method stops where the table no longer fits and the heuristic is used (D11). With `-Xmx8g` K could be 25 (about 25 s); 26 would need 13 GB and about 50 s.
- **The heuristic gives no guarantee:** on average 1 % to 5 % longer than the optimum, but up to 23 % in one set of 14 stores of the study. It is only used above 24 stores, or when the table of the exact method does not fit in the heap (D11).
- **Spaces crossed:** some segments of the datasets that run along the border of a corridor and a store are labelled with both spaces, so the store can appear in the list (e.g. `S0008 -> S0297 -> S0008`) although the robot does not go into it.
- **Unknown store id and store of a removed part look the same** (A4): both give "No route" with the same message.
- **Length, not time:** the speed of the robot, the capacity of the spaces and other robots are not modelled.
- **One sub-order at a time**, typed in the console (A2).

---

## 🧪 Functional Tests / Validation

| Scenario ID | Test Case / Steps | Expected Result |
| :--- | :--- | :--- |
| **TC-01** (AC2, AC7) | Small; option 4; `STATION_L0`; `S0018, S0020, S0030, S0040, S0045`; `DELIVERY_L0` | Optimal route, `S0018 -> S0020 -> S0045 -> S0040 -> S0030`, 648.31 m |
| **TC-02** (AC2) | Same with the 26 stores with a main entrance from `S0018` to `S0045` | Approximate route, 845.51 m, about 0.01 s |
| **TC-03** (AC4) | Same with the first 24 of those stores | Optimal route in about 10 s (heap of 4 GB or more, e.g. `MAVEN_OPTS=-Xmx6g`) |
| **TC-03b** (B1) | TC-03 with `MAVEN_OPTS=-Xmx2964m` (the heap of the QA machine) | "Approximate route (not enough memory for the exact method with 24 stores …)", 805.28 m, about 0.03 s; the menu comes back and the graph is still loaded. With 23 stores (without `S0043`): optimal, 777.02 m, about 5.6 s |
| **TC-04** (AC6) | Stores `S0044, S9999` | "No route: The store S9999 is not in the reference graph …" |
| **TC-05** | Station `NOPE`; then no store | "Error: Unknown robot station: NOPE"; "Error: A sub-order has at least one store." |
| **TC-06** | Option 4 before option 1 | "Load the navigation graph first." |
| **TC-07** (D10) | `-Dfeature.deliveryRoute=false` | "This feature is not available yet." |

How to run the Planning application (from `JavaApp`):

```
mvn -q clean install -DskipTests
mvn -q -pl app-three exec:java -Dexec.mainClass=com.example.appthree.PlanningMain
```

### Automated tests

The tests of the solver and of the planner were written first (#372) with `@Disabled("USEI13 in progress: enabled in #37x")` and seen failing (23 tests) before #373, #374 and #375 enabled them.

| Test class | Tests |
| :--- | :--- |
| `StoreOrderSolverTest` (13) | Exact (#373): stops on a line where the best route goes back first (order 2, 1, 3, 10 m); no store; one store; **40 random sets of up to 7 stores equal to trying every order**; store or spot unreachable → empty (AC6); wrong matrix and 40 stores refused. Heuristic (#374): 2-opt corrects the nearest neighbour on the line example (12 m → 10 m), marked approximate; 40 random sets: every store once and never shorter than the optimum; 60 stores in less than 2 s; unreachable store → empty; wrong matrix refused. Bug B1: size of the table (3 221 225 472 bytes for 24 stores, 1 543 503 872 for 23). |
| `DeliveryRoutePlannerTest` (15) | On a small mall written as the five files (corridor V1–V5, stores S2, S3, S4 with main entrances V6, V7, V8, store S5 in a removed part, store S6 without main entrance): K stores → shortest order S2, S3, S4 with 15 m, optimal (AC2, AC7); K + 1 stores → approximate; exactly K stores → optimal; one store; repeated store; **route 1, 2, 6, 2, 3, 4, 7, 4, 5, 8, 5 through each main entrance, every step a segment of the detailed graph and their sum equal to the distance** (AC1, AC5); spaces S1, S2, S1, S3, S1, S4, S1 (AC7); store of a removed part, unknown space and store without main entrance → no route (AC6); invalid requests and planner refused. Bug B1: K stores with no free memory → approximate route with every store; with enough memory → optimal; with the 2964 MB heap of the QA machine the exact method goes up to 23 stores, with 6 GB up to 24. |
| `PlanningDeliveryRouteOptionTest` (6) | Option 4 with Small: no graph loaded; flag off; two stores → optimal route with the same order, distance and spaces as the planner (AC7); 25 stores → approximate (AC2); unreachable store → "No route" (AC6); unknown station and no store → "Error". |

---

## 📊 Data Structures, Algorithms and Complexity

m = stores of the sub-order; L = locations; V, E = vertices and segments of the detailed (reference) graph.

| Step | Time | Space | Notes |
| :--- | :---: | :---: | :--- |
| Spaces of each vertex (constructor) | O(Σ V_s) | O(Σ V_s) | `HashMap<NavVertex, TreeSet<String>>`, from `spaces()` and `verticesOf` |
| Check the station, the spot and the stores | O(L + m · L) | O(m) | `robotStations()`, `deliverySpots()` and `mainEntranceOf` scan the locations; `LinkedHashSet` removes repeated stores and keeps their order |
| Matrix of the stops | O(m²) | O(m²) | `double[m+2][m+2]`, each cell one O(1) look-up in the half matrix of USEI12 |
| **Exact order (Held-Karp), m ≤ K** | **O(2^m · m²)** | **O(2^m · m)** | flat `double[]` table; subsets as bits of an `int`; order rebuilt from the table in O(m²) (D3) |
| Heuristic order, m > K | O(m²) + O(m²) per 2-opt pass | O(m) | `int[]` route and `boolean[]` visited; a few passes in practice |
| Route on the detailed graph | O(m · (V + E) log V) worst case | O(V) | one Dijkstra per leg (`HashMap`, `HashSet`, `PriorityQueue`), stopping at the destination, so usually much less |
| Spaces crossed | O(route length) | O(route length) | `ArrayList`, one look-up per segment |
| **Total (m ≤ K)** | **O(2^m · m² + m · (V + E) log V)** | **O(2^m · m + V)** | for m ≥ about 15 the table dominates |

- **Why Held-Karp:** it is the classical exact algorithm for this problem. Trying every order costs O(m!), which already takes hours for 15 stores; Held-Karp reuses the best route of each subset, so each (subset, last store) pair is computed once. Its time depends only on m, not on the stores chosen, which makes K repeatable (the 10 sets of each size took almost the same time). A branch-and-bound search would use little memory but its time would depend a lot on the stores, and its worst case is still O(m!).
- **Why nearest neighbour + 2-opt:** both O(m²) per pass, so even 1 000 stores take 0.01 s. 2-opt removes the crossings and back-and-forth moves that the nearest neighbour leaves. Its result is never better than the optimum (tested) and on real sub-orders is on average 1 % to 5 % longer.
- **Why the matrix of USEI12:** every distance between two stops is read in O(1), so choosing the order never touches the detailed graph. Without it, each of the (m + 2)² distances would need a Dijkstra.
- **Why Dijkstra only at the end:** the order only needs distances; the detailed route is needed only for the m + 1 legs of the chosen order (AC5). All lengths are positive, so Dijkstra is correct. Hash maps are used because `key()` of the lesson graph is O(V).
- **Graph (ESINF lessons, `MapGraph`):** the detailed graph of USEI11 and the reduced graph of USEI12 are lesson graphs (DoD); this story only reads them.

### Empirical study and value of K (§7.2.3.1, AC3, AC4)

Full method, tables and analysis in [k-study.md](./k-study.md) (#376). Measured with `DeliveryRouteStudy`: for each number of stores, **10 random sub-orders** (random stores with a main entrance, random station and spot, fixed seed), planned with the exact method and then with the heuristic. MacBook (macOS), JDK 21.0.12, 10 processors, 16 GB of RAM, max heap 4 GB, 2026-12-10.

| Stores (m) | Small max (s) | Medium max (s) | Large max (s) | Held-Karp table (MB) | Heuristic: average excess (Large) |
| ---: | ---: | ---: | ---: | ---: | ---: |
| 16 | 0.028 | 0.037 | 0.081 | 8 | 0.70 % |
| 18 | 0.109 | 0.138 | 0.165 | 36 | 1.77 % |
| 20 | 0.522 | 0.541 | 0.571 | 160 | 1.04 % |
| 22 | 2.342 | 2.458 | 2.326 | 704 | 2.76 % |
| 23 | 5.295 | 5.061 | 5.121 | 1 472 | 3.15 % |
| **24** | **11.406** | **10.849** | **12.128** | **3 072** | 3.24 % |
| 25 | out of memory | out of memory | out of memory | 6 400 | — |

- **K = 24 in the three datasets:** every one of the 10 sub-orders of 24 stores got the shortest route in at most 12.1 s; with 25 stores the table does not fit in the heap.
- **Time:** it multiplies by about 2.2 from one m to the next, as expected from O(2^m · m²) (2 × ((m + 1)/m)²).
- **The dataset hardly matters:** the order is chosen on the matrix of the stops, whose size depends only on m; the dataset only changes the Dijkstras of the route, a few tens of milliseconds in Large.
- **Memory:** the memory allocated by a plan is almost exactly the table, O(2^m · m).
- **Heuristic:** at most 0.06 s for any size, on average 1 % to 5 % longer than the optimum.

---

# 🧪 QA & Test Documentation

See Report at [QA & Test Documentation: USEI13 Individual delivery route optimization](./qa-readme.md) (#379).

---

## 🧩 Related Modules & Classes

- **Route (`shared-library`, `com.example.navigation.route`):** `StoreOrderSolver`, `StoreOrder`, `DeliveryRoutePlanner`, `DeliveryRoute`, `RouteResult`
- **Reduced graph (USEI12, `com.example.navigation.reduced`):** `ReducedNavigationGraph`
- **Navigation graph (USEI11, `com.example.navigation`):** `NavigationGraph`, `NavVertex`, `NavEdge`, `NavLocation`, `NavSpace`
- **ESINF lesson classes:** `Graph`, `MapGraph`, `Edge`
- **UI (`app-three`):** `DeliveryRouteUI` (new), option 4 of `PlanningConsoleUI`
- **Tests:** `StoreOrderSolverTest`, `DeliveryRoutePlannerTest`, `PlanningDeliveryRouteOptionTest`, `DeliveryRouteStudy`

### Flow

```
Planning option 4
└─ DeliveryRouteUI.run(nav, reduced)
   └─ DeliveryRoutePlanner.plan(station, stores, spot)
      ├─ main entrance of each store                   ← AC1
      ├─ matrix of the stops from USEI12               ← D1
      ├─ m ≤ K: StoreOrderSolver.optimal (Held-Karp)    ← AC2, D2, D3, D6
      │  m > K: StoreOrderSolver.heuristic (NN + 2-opt) ← AC2, D4
      ├─ empty → RouteResult.none                      ← AC6
      ├─ Dijkstra on the detailed graph for each leg   ← AC5, D5
      └─ spaces of the segments                        ← AC7, D8
   └─ prints method, order, metres, seconds, spaces, points  ← AC7
```

---

## 🔄 Sequence Diagram

![USEI13 sequence diagram](./sequence-diagram.svg)

Source: [sequence-diagram.puml](./sequence-diagram.puml)

---

## 🤖 Generative AI Use

- **Tool:** Claude (Anthropic), Claude Code.
- **Purpose:** support for the design (Held-Karp, heuristic, rebuild of the route), the code and the tests of #372 to #377, the study of K (#376), and this report and the sequence diagram.
- **What the author checked:** the exact method was chosen by the author between Held-Karp and branch and bound; the tests were seen failing before #373 to #375; the full build passes (`mvn clean verify`). Registered in the [AI usage log](../ai-usage-log.md).

---

## 🏁 Definition of Done (DoD)

- [x] Acceptance Criteria verified by someone other than the author (`doc/USEI13/qa-readme.md`, #379, Tiago Teixeira: Pass with remarks)
- [x] Javadoc and unit tests (TDD) written and passing (`mvn clean verify`), including boundary cases and infeasible requests (§7.2.3.3)
- [x] Unfinished code behind a feature flag, no failing tests in `main` (D10)
- [x] Graph built with the classes of the ESINF lessons (§7.2.3.3)
- [x] Technical report in this readme: data structures and algorithms with their justification, time complexity, assumptions and limitations (§7.2.3.3)
- [x] Empirical study with the Small, Medium and Large datasets: execution time and memory (§7.2.3.1)
- [x] `doc/USEI13/qa-readme.md` complete
- [x] Assigned Work table in `doc/readme.md` updated (DEV and QA)
- [x] Available from the Planning application menu
- [x] Images and figures in SVG (NFR05)
- [x] Estimate (h) and Spent (h) filled in the story and its sub-issues (11 h estimated, 8.5 h spent)
