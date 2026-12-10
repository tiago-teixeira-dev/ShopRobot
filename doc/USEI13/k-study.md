# USEI13: measure of K and empirical study (§7.2.3.1)

How K was measured (#376, AC3 and AC4), with the time and memory of the routes in the Small, Medium and Large datasets. It is used in the technical report of [readme.md](./readme.md) (#378).

## How it was measured

Measured with `DeliveryRouteStudy` (`shared-library`, `src/test`; not a JUnit test, so `mvn test` does not run it). Each dataset is loaded once (USEI11, reference graph) and its reduced graph and matrix are built (USEI12). Then:

1. For each number of stores m = 1, 2, 3, …, **10 different sub-orders** are drawn at random (AC3): m different stores among the stores with a main entrance, a random robot station and a random delivery spot. The seed is fixed (376), so every run draws the same sub-orders.
2. Each sub-order is planned with the **exact method** (Held-Karp). The time is measured with `System.nanoTime` around `DeliveryRoutePlanner.plan`, so it includes the matrix of the stops, the order of the stores and the route on the detailed graph. Memory: bytes allocated by the thread during the plan (`ThreadMXBean`); the Held-Karp table alone is 2^m × m doubles of 8 bytes.
3. The same sub-orders are planned with the **heuristic** (nearest neighbour and 2-opt), to see how much longer its route is than the optimum.
4. The study stops at the first m where one sub-order takes more than 30 s or runs out of memory. **K is the largest m for which all 10 sub-orders got the shortest route in at most 30 s (AC4).**

20 plans of 8 stores are run first, so that the JIT has compiled the code before the measures.

```
cd JavaApp
mvn -q test-compile
java -cp shared-library/target/classes:shared-library/target/test-classes com.example.navigation.route.DeliveryRouteStudy data/esinf 10
```

(On Windows, use `;` instead of `:` in the classpath.)

Machine: MacBook (macOS), JDK 21.0.12, 10 processors, 16 GB of RAM, max heap 4 GB (the JVM default). Run on 2026-12-10.

## Results

"Excess" of the heuristic = (heuristic length − optimal length) / optimal length.


### small: 255 stores with a main entrance, 8 robot stations, 8 delivery spots

| Stores (m) | Sets | Min (s) | Average (s) | Max (s) | Held-Karp table (MB) | Allocated, max (MB) | Heuristic: average excess | Heuristic: max excess | Heuristic: max (s) | All optimal in ≤ 30 s |
|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|:---:|
| 1 | 10 | 0.001 | 0.002 | 0.003 | 0.0 | 3 | 0.00 % | 0.00 % | 0.003 | yes |
| 2 | 10 | 0.001 | 0.002 | 0.003 | 0.0 | 3 | 0.00 % | 0.00 % | 0.003 | yes |
| 3 | 10 | 0.002 | 0.002 | 0.003 | 0.0 | 4 | 0.00 % | 0.00 % | 0.003 | yes |
| 4 | 10 | 0.002 | 0.003 | 0.004 | 0.0 | 5 | 0.00 % | 0.00 % | 0.004 | yes |
| 5 | 10 | 0.002 | 0.003 | 0.004 | 0.0 | 5 | 1.94 % | 13.03 % | 0.004 | yes |
| 6 | 10 | 0.002 | 0.003 | 0.004 | 0.0 | 4 | 0.00 % | 0.00 % | 0.003 | yes |
| 7 | 10 | 0.002 | 0.003 | 0.004 | 0.0 | 5 | 0.06 % | 0.61 % | 0.004 | yes |
| 8 | 10 | 0.002 | 0.003 | 0.004 | 0.0 | 5 | 0.00 % | 0.00 % | 0.005 | yes |
| 9 | 10 | 0.002 | 0.003 | 0.004 | 0.0 | 5 | 0.00 % | 0.00 % | 0.004 | yes |
| 10 | 10 | 0.003 | 0.004 | 0.004 | 0.1 | 5 | 1.36 % | 6.35 % | 0.004 | yes |
| 11 | 10 | 0.003 | 0.004 | 0.005 | 0.2 | 5 | 1.30 % | 8.07 % | 0.005 | yes |
| 12 | 10 | 0.003 | 0.004 | 0.005 | 0.4 | 5 | 1.86 % | 6.56 % | 0.004 | yes |
| 13 | 10 | 0.005 | 0.006 | 0.007 | 0.8 | 7 | 0.75 % | 3.34 % | 0.005 | yes |
| 14 | 10 | 0.008 | 0.008 | 0.009 | 1.8 | 7 | 3.51 % | 22.78 % | 0.005 | yes |
| 15 | 10 | 0.012 | 0.013 | 0.014 | 3.8 | 9 | 3.18 % | 9.53 % | 0.006 | yes |
| 16 | 10 | 0.024 | 0.025 | 0.028 | 8.0 | 14 | 2.09 % | 7.83 % | 0.005 | yes |
| 17 | 10 | 0.050 | 0.051 | 0.053 | 17.0 | 22 | 3.94 % | 13.73 % | 0.005 | yes |
| 18 | 10 | 0.102 | 0.106 | 0.109 | 36.0 | 42 | 1.91 % | 6.89 % | 0.005 | yes |
| 19 | 10 | 0.223 | 0.241 | 0.297 | 76.0 | 82 | 2.25 % | 11.02 % | 0.008 | yes |
| 20 | 10 | 0.465 | 0.491 | 0.522 | 160.0 | 166 | 1.67 % | 6.17 % | 0.005 | yes |
| 21 | 10 | 1.006 | 1.050 | 1.114 | 336.0 | 342 | 1.98 % | 7.67 % | 0.005 | yes |
| 22 | 10 | 2.158 | 2.230 | 2.342 | 704.0 | 709 | 3.00 % | 13.03 % | 0.005 | yes |
| 23 | 10 | 4.599 | 4.822 | 5.295 | 1472.0 | 1478 | 3.29 % | 9.01 % | 0.013 | yes |
| 24 | 10 | 10.206 | 10.773 | 11.406 | 3072.0 | 3077 | 3.30 % | 7.99 % | 0.014 | yes |
| 25 | — | — | — | — | 6400 | — | — | — | — | no: out of memory (set 1) |

K (small) = 24

### medium: 255 stores with a main entrance, 8 robot stations, 8 delivery spots

| Stores (m) | Sets | Min (s) | Average (s) | Max (s) | Held-Karp table (MB) | Allocated, max (MB) | Heuristic: average excess | Heuristic: max excess | Heuristic: max (s) | All optimal in ≤ 30 s |
|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|:---:|
| 1 | 10 | 0.002 | 0.004 | 0.006 | 0.0 | 5 | 0.00 % | 0.00 % | 0.008 | yes |
| 2 | 10 | 0.001 | 0.006 | 0.012 | 0.0 | 6 | 0.00 % | 0.00 % | 0.016 | yes |
| 3 | 10 | 0.004 | 0.007 | 0.010 | 0.0 | 7 | 0.00 % | 0.00 % | 0.015 | yes |
| 4 | 10 | 0.004 | 0.007 | 0.015 | 0.0 | 9 | 0.00 % | 0.00 % | 0.009 | yes |
| 5 | 10 | 0.004 | 0.008 | 0.013 | 0.0 | 9 | 0.63 % | 6.35 % | 0.014 | yes |
| 6 | 10 | 0.004 | 0.008 | 0.018 | 0.0 | 8 | 0.00 % | 0.00 % | 0.028 | yes |
| 7 | 10 | 0.005 | 0.006 | 0.008 | 0.0 | 9 | 0.64 % | 6.45 % | 0.013 | yes |
| 8 | 10 | 0.004 | 0.009 | 0.022 | 0.0 | 11 | 0.13 % | 1.35 % | 0.011 | yes |
| 9 | 10 | 0.005 | 0.007 | 0.010 | 0.0 | 10 | 0.00 % | 0.00 % | 0.013 | yes |
| 10 | 10 | 0.006 | 0.009 | 0.015 | 0.1 | 10 | 2.40 % | 9.81 % | 0.014 | yes |
| 11 | 10 | 0.006 | 0.010 | 0.016 | 0.2 | 9 | 2.73 % | 8.67 % | 0.016 | yes |
| 12 | 10 | 0.005 | 0.009 | 0.014 | 0.4 | 9 | 2.33 % | 13.87 % | 0.011 | yes |
| 13 | 10 | 0.007 | 0.009 | 0.012 | 0.8 | 12 | 1.37 % | 6.40 % | 0.011 | yes |
| 14 | 10 | 0.011 | 0.012 | 0.013 | 1.8 | 10 | 1.32 % | 4.95 % | 0.008 | yes |
| 15 | 10 | 0.015 | 0.017 | 0.019 | 3.8 | 13 | 3.26 % | 8.94 % | 0.009 | yes |
| 16 | 10 | 0.028 | 0.031 | 0.037 | 8.0 | 20 | 0.61 % | 2.11 % | 0.009 | yes |
| 17 | 10 | 0.057 | 0.065 | 0.080 | 17.0 | 27 | 3.76 % | 14.80 % | 0.010 | yes |
| 18 | 10 | 0.115 | 0.123 | 0.138 | 36.0 | 46 | 5.23 % | 20.89 % | 0.011 | yes |
| 19 | 10 | 0.248 | 0.261 | 0.280 | 76.0 | 86 | 3.48 % | 13.83 % | 0.018 | yes |
| 20 | 10 | 0.482 | 0.512 | 0.541 | 160.0 | 170 | 1.15 % | 5.26 % | 0.014 | yes |
| 21 | 10 | 1.032 | 1.070 | 1.101 | 336.0 | 347 | 1.53 % | 7.32 % | 0.009 | yes |
| 22 | 10 | 2.175 | 2.296 | 2.458 | 704.0 | 713 | 2.98 % | 12.25 % | 0.012 | yes |
| 23 | 10 | 4.618 | 4.781 | 5.061 | 1472.0 | 1483 | 3.18 % | 8.69 % | 0.010 | yes |
| 24 | 10 | 9.858 | 10.281 | 10.849 | 3072.0 | 3082 | 3.51 % | 10.51 % | 0.019 | yes |
| 25 | — | — | — | — | 6400 | — | — | — | — | no: out of memory (set 1) |

K (medium) = 24

### large: 255 stores with a main entrance, 8 robot stations, 8 delivery spots

| Stores (m) | Sets | Min (s) | Average (s) | Max (s) | Held-Karp table (MB) | Allocated, max (MB) | Heuristic: average excess | Heuristic: max excess | Heuristic: max (s) | All optimal in ≤ 30 s |
|---:|---:|---:|---:|---:|---:|---:|---:|---:|---:|:---:|
| 1 | 10 | 0.009 | 0.017 | 0.028 | 0.0 | 19 | 0.00 % | 0.00 % | 0.030 | yes |
| 2 | 10 | 0.004 | 0.024 | 0.038 | 0.0 | 23 | 0.00 % | 0.00 % | 0.034 | yes |
| 3 | 10 | 0.015 | 0.027 | 0.036 | 0.0 | 25 | 0.00 % | 0.00 % | 0.038 | yes |
| 4 | 10 | 0.017 | 0.027 | 0.035 | 0.0 | 29 | 0.00 % | 0.00 % | 0.034 | yes |
| 5 | 10 | 0.012 | 0.024 | 0.035 | 0.0 | 32 | 1.32 % | 12.33 % | 0.034 | yes |
| 6 | 10 | 0.016 | 0.022 | 0.030 | 0.0 | 27 | 0.00 % | 0.00 % | 0.029 | yes |
| 7 | 10 | 0.017 | 0.025 | 0.034 | 0.0 | 31 | 0.60 % | 5.99 % | 0.034 | yes |
| 8 | 10 | 0.012 | 0.024 | 0.039 | 0.0 | 35 | 0.00 % | 0.00 % | 0.038 | yes |
| 9 | 10 | 0.016 | 0.023 | 0.035 | 0.0 | 33 | 0.00 % | 0.00 % | 0.035 | yes |
| 10 | 10 | 0.018 | 0.025 | 0.036 | 0.1 | 30 | 2.71 % | 10.66 % | 0.036 | yes |
| 11 | 10 | 0.018 | 0.027 | 0.035 | 0.2 | 32 | 2.43 % | 8.43 % | 0.037 | yes |
| 12 | 10 | 0.013 | 0.024 | 0.033 | 0.4 | 30 | 2.49 % | 14.16 % | 0.042 | yes |
| 13 | 10 | 0.021 | 0.029 | 0.042 | 0.8 | 38 | 1.62 % | 8.14 % | 0.044 | yes |
| 14 | 10 | 0.025 | 0.030 | 0.035 | 1.8 | 31 | 1.43 % | 4.72 % | 0.031 | yes |
| 15 | 10 | 0.027 | 0.037 | 0.048 | 3.8 | 33 | 3.30 % | 10.55 % | 0.036 | yes |
| 16 | 10 | 0.043 | 0.059 | 0.081 | 8.0 | 49 | 0.70 % | 2.28 % | 0.057 | yes |
| 17 | 10 | 0.082 | 0.089 | 0.097 | 17.0 | 47 | 2.98 % | 9.86 % | 0.046 | yes |
| 18 | 10 | 0.145 | 0.155 | 0.165 | 36.0 | 71 | 1.77 % | 8.71 % | 0.052 | yes |
| 19 | 10 | 0.259 | 0.281 | 0.315 | 76.0 | 109 | 2.00 % | 7.92 % | 0.051 | yes |
| 20 | 10 | 0.508 | 0.539 | 0.571 | 160.0 | 195 | 1.04 % | 5.45 % | 0.048 | yes |
| 21 | 10 | 1.062 | 1.099 | 1.134 | 336.0 | 373 | 2.48 % | 8.72 % | 0.055 | yes |
| 22 | 10 | 2.180 | 2.279 | 2.326 | 704.0 | 733 | 2.76 % | 12.32 % | 0.034 | yes |
| 23 | 10 | 4.608 | 4.894 | 5.121 | 1472.0 | 1507 | 3.15 % | 6.93 % | 0.054 | yes |
| 24 | 10 | 10.399 | 11.178 | 12.128 | 3072.0 | 3103 | 3.24 % | 10.42 % | 0.058 | yes |
| 25 | — | — | — | — | 6400 | — | — | — | — | no: out of memory (set 1) |

K (large) = 24

## Analysis

- **K = 24 in the three datasets.** With 24 stores every sub-order got the shortest route; the slowest took 12.1 s (Large), well below 30 s. With 25 stores the Held-Karp table needs 2^25 × 25 × 8 bytes = 6.4 GB, more than the heap of 4 GB, so the first sub-order runs out of memory. **The limit is the memory, not the 30 seconds**: by time alone (it doubles with each store), 25 stores would take about 25 s and 26 about 50 s.
- **The time grows as O(2^m · m²):** from one m to the next it multiplies by about 2.1 to 2.2 (for example 2.28 s, 4.89 s and 11.18 s for 22, 23 and 24 stores in Large), which is 2 × ((m + 1)/m)².
- **The dataset hardly matters:** the order is chosen on the matrix of the stops, whose size depends only on m. The dataset only changes the route on the detailed graph (one Dijkstra per leg), which is why Large is a few tens of milliseconds slower for small m.
- **Different sub-orders of the same size take almost the same time** (from 18 stores on, the min and the max are within about 20 %): Held-Karp does the same work for any set of stores of the same size, unlike a search that cuts branches.
- **Memory:** the allocated memory is almost exactly the table (3 072 MB for 24 stores), O(2^m · m); the rest (matrix of the stops, route) is a few MB.
- **The heuristic** takes at most 0.06 s at any size and its route is on average 1 % to 5 % longer than the optimum (at most 23 % in one set of 14 stores). So above K the System Operator still gets a good route at once.
- **If the heap were larger** (for example `-Xmx8g`), K could be 25 (about 25 s); 26 stores would need 13 GB and about 50 s, beyond the limit of 30 s anyway.
