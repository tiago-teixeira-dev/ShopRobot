# USEI12: empirical study (§7.2.3.1)

Time and memory of the reduced navigation graph and of its distance matrix with the Small, Medium and Large datasets (#368). It is used in the technical report of [readme.md](./readme.md) (#369).

## How it was measured

Measured with `NavigationReducerStudy` (`shared-library`, `src/test`; not a JUnit test, so `mvn test` does not run it). Each dataset is loaded once (USEI11, reference graph). Then each step of `NavigationReducer` is timed with `System.nanoTime`: 1 warm-up run, then the **median of 3 runs**.

1. **Relevant vertices** (#364): `relevantVertices`.
2. **Reduced graph** (#365): one bounded Dijkstra from each relevant vertex.
3. **Matrix** (#366): one Dijkstra from each vertex of the reduced graph.

Memory kept = used heap after `System.gc()` with the object alive minus without it. Matrix (MB) = n × (n − 1) / 2 doubles of 8 bytes (only the cells above the diagonal are kept).

```
cd JavaApp
mvn -q test-compile
java -cp shared-library/target/classes:shared-library/target/test-classes com.example.navigation.reduced.NavigationReducerStudy data/esinf 3
```

(On Windows, use `;` instead of `:` in the classpath.)

Machine: MacBook (macOS), JDK 21.0.12, 10 processors, 16 GB of RAM, max heap 4 GB (the JVM default). Run on 2026-12-07.

## Sizes

| Dataset | Detailed vertices | Detailed edges | Reduced vertices (relevant) | Reduced edges | Vertex reduction | Edges per reduced vertex | Detailed vertices per link (average) |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Small | 5 360 | 13 453 | 2 653 | 25 019 | 50.5 % | 18.9 | 7.6 |
| Medium | 10 179 | 27 474 | 4 021 | 83 550 | 60.5 % | 41.6 | 14.2 |
| Large | 36 377 | 104 897 | 10 189 | 454 293 | 72.0 % | 89.2 | 38.0 |

## Time and memory

| Dataset | Relevant vertices (ms) | Reduced graph (ms) | Matrix (ms) | Total (ms) | Reduced graph heap (MB) | Matrix (MB) | Total heap (MB) | Matrix time / (n · (2E + n) · log₂ n) (ns) |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Small | 1.4 | 32 | 1 642 | 1 675 | 6 | 27 | 34 | 1.03 |
| Medium | 1.0 | 101 | 6 555 | 6 657 | 22 | 62 | 84 | 0.80 |
| Large | 3.6 | 1 095 | 88 393 | 89 491 | 158 | 396 | 555 | 0.71 |

n = vertices and E = edges of the reduced graph (2E directed edges in the adjacency arrays).

## Analysis

- **The finer the dataset, the bigger the reduction:** 50.5 % of the vertices are removed in Small, 60.5 % in Medium and 72.0 % in Large. The three datasets describe the same mall, so the locations (372 vertices) and the vertical edges are the same; what grows with the resolution is the number of vertices inside the spaces, which are the ones removed.
- **Fewer vertices but more edges:** the reduced graph has more edges than the detailed one (454 293 against 104 897 in Large). Most relevant vertices are shared vertices (on the borders between spaces, as answered in the forum on 02/12), so many of them are close together, and each one reaches many others without passing through another relevant vertex. Each link keeps its real path (38 detailed vertices on average in Large), which is why the graph takes 158 MB in Large.
- **Relevant vertices:** a few milliseconds, O(L + S · V_s + E), as expected for one pass over the locations, spaces and edges.
- **Reduced graph (bounded searches):** 32 ms, 101 ms and 1.1 s. It grows faster than the detailed graph (6.8 times more vertices from Small to Large, 34 times more time), because each search goes further when the spaces have more inner vertices before it reaches the next relevant vertex, and there are more searches (one per relevant vertex). It is still much cheaper than computing all the distances of the detailed graph.
- **The matrix takes 98 % of the time:** 1.6 s, 6.6 s and 88 s. From Small to Large, n grows 3.8 times and the time 54 times. The last column (time divided by n · (2E + n) · log₂ n, the cost of n Dijkstras) stays between 0.7 and 1.0 ns with no growing trend, which agrees with the expected complexity O(n · (E + n) log n). It decreases a little because the JIT and the CPU cache work better on the longer runs.
- **Memory of the matrix:** O(n²). Keeping only half of it (it is symmetric) saves 396 MB in Large (396 MB instead of 792 MB). The whole result (graph and matrix) takes 555 MB, which fits in the default heap of 4 GB.
- **In the Planning application:** Small and Medium are ready in a few seconds after the network is loaded; Large takes about 1.5 minutes, so the option warns the user before it starts (AC7: it is built once when the network is loaded and then kept in memory).

## n Dijkstras against Floyd-Warshall (forum d=8598, 15/12)

The forum answer asks to justify the algorithm of the matrix with the complexity, the measured times and a check that the result is right. `MatrixAlgorithmStudy` (`shared-library`, `src/test`, not a JUnit test) computes the matrix of the same reduced graph in both ways and compares every pair of vertices:

* **n Dijkstras:** `NavigationReducer.withMatrix`, what USEI12 uses (D5), O(n · (E + n) log n), half matrix (n(n−1)/2 doubles).
* **Floyd-Warshall:** written in the study on a full `double[n][n]` array, O(n³), full matrix (n² doubles). `Algorithms.minDistGraph` of the lessons is not implemented, and a `MatrixGraph` would need one `Edge` object per pair (about 10⁸ in Large).

```
cd JavaApp
mvn -q test-compile
java -cp shared-library/target/classes:shared-library/target/test-classes com.example.navigation.reduced.MatrixAlgorithmStudy data/esinf small medium large
```

Same machine, one run of each (no warm-up), 2026-12-17:

| Dataset | n | Reduced edges | n Dijkstras (ms) | Floyd-Warshall (ms) | Floyd-Warshall / Dijkstras | Matrix memory, Dijkstras (MB) | Matrix memory, Floyd-Warshall (MB) | Pairs compared | Different pairs |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| Small | 2 653 | 25 019 | 1 813 | 3 400 | 1.9 | 27 | 54 | 3 517 878 | 0 |
| Medium | 4 021 | 83 550 | 8 108 | 4 203 | 0.5 | 62 | 123 | 8 082 210 | 0 |
| Large | 10 189 | 454 293 | 94 123 | 228 654 | 2.4 | 396 | 792 | 51 902 766 | 0 |

* **Both give the same matrix:** in the three datasets every pair of relevant vertices has the same distance (difference 0, tolerance 10⁻⁶ m), including the pairs with no path (infinite in both). This checks the matrix of USEI12 on the real data (AC3, AC6).
* **Floyd-Warshall is faster than expected:** 10¹² steps in Large take about 4 minutes, not hours, because each step is one addition and one comparison over a row of an array, which the JVM runs very fast.
* **It depends on the graph:** n Dijkstras costs about n · E log n and Floyd-Warshall n³, so Dijkstras wins on a sparse graph. Small is sparse (E ≈ 9 n): Dijkstras is 1.9 times faster. Medium is denser (E ≈ 21 n) and its matrix (123 MB) is still small: Floyd-Warshall wins (0.5). From Medium to Large, n³ grows 16 times but the time of Floyd-Warshall grows 54 times, because its full matrix (792 MB) is read n times and no longer fits in the processor caches; the time of the Dijkstras grows 12 times.
* **Choice kept: n Dijkstras (D5).** In the largest dataset, the one that limits the application, it is 2.4 times faster (1.5 minutes against almost 4) and needs half the memory (396 MB against 792 MB), because each row is computed alone and only the cells above the diagonal are kept.

## Possible improvements (not done)

- **Fewer links:** a link longer than the path through another relevant vertex could be removed after the matrix is ready; the distances would stay the same and the reduced graph would be smaller.
- **Parallel matrix:** each row of the matrix is one independent Dijkstra, so the 10 processors could compute rows at the same time (about 10 times faster in theory).
