# Archivist — Performance Analysis

## 1. How the experiments were designed

The goal was to determine how our custom BST and sorted array priority queue compare with Java's library classes, and whether measured growth agrees with theoretical complexity.

| Setting | Method |
|---|---|
| Main input sizes | 100, 500, 1,000, 5,000, 10,000, 50,000, 100,000 |
| Trials | 2 warmups and 5 measured runs per configuration |
| Input | Synthetic games with unique IDs, ratings 0–100, scores 0–4 for PQ |
| Timing | System.nanoTime(); JVM -Xms512m -Xmx2g |
| Fairness | Identical inputs within each trial, fixed seeds, rotated implementation order in main tests |
| Results | Median time and interquartile range (middle 50% of trials) |

We collected 480 BST and 360 priority queue measurements. Data generation, input sorting, printing and correctness checks were outside timed regions. The machine details should be recorded in `results/environment.txt`.

**Coverage limitation:** LinkedList and the custom priority queue were capped at 10,000 in the main tests as a precaution against quadratic construction. Only MyBST, TreeSet and Java PriorityQueue reached 100,000. Thus not every implementation reaches all four minimum sizes in the assignment. BST input-order tests used 100, 250, 500, 1,000 and 2,000; PQ order tests used 100, 500, 1,000 and 5,000. These caps are not proven capacity limits.

## 2. Fair comparison with Java

We used adapters so each implementation performed equivalent operations through its public API.

| Difference | How we handled it |
|---|---|
| LinkedList allows duplicates | Check membership before insertion, matching the unique-game rule |
| TreeSet has no custom rating range method | Use tailSet and stop above the maximum rating |
| LinkedList has no ordered range method | Scan, collect and sort matching games to match tree output |
| Java PriorityQueue returns its least element | Reverse the priority comparator to return the highest priority first |
| TreeSet hides its internal height | Record height only for MyBST; do not access private fields |

Random input is our main workload because users need not add games in rating order and recommendation scores vary. Sorted input tests expose the effect of ordering. PQ tests also use descending priority. These synthetic inputs approximate rather than reproduce actual user behavior. Separate correctness tests cover duplicates; the performance datasets use unique IDs.

## 3. Binary search tree results

We compared MyBST, TreeSet and LinkedList. The benchmark builds each structure, runs 1,000 lookups (half successful), executes 100 rating-range queries and removes up to 1,000 games.

| Operation | MyBST expected / worst | TreeSet | LinkedList |
|---|---|---|---|
| Insert | O(log n) / O(n) | O(log n) | O(n), with duplicate check |
| Search | O(log n) / O(n) | O(log n) | O(n) |
| Remove | O(log n) / O(n) | O(log n) | O(n) |
| Range search | O(log n + k) / O(n) | O(log n + k) | O(n + k log k) |

Here k is the number of matching games. Random BST bounds assume random insertion. Range searches return roughly a fixed fraction of the dataset in these tests, so output size grows with n.

### Insertion

![BST insertion](../results/plots/bst_insert.png)

The trees avoid the sequential duplicate check needed by LinkedList. At 10,000 games, median insertion was 295 ns for MyBST, 249 ns for TreeSet and 9,927 ns for LinkedList.

### Search

![BST search](../results/plots/bst_search.png)

At 10,000 games, MyBST took 190 ns per search compared with 222 ns for TreeSet and 12,671 ns for LinkedList. Our BST was about 67 times faster than the list. Tree-based searches scale much better than sequential searches, although the measured tree timings do not cleanly fit logarithmic curves.

### Removal

![BST removal](../results/plots/bst_remove.png)

At 10,000 games, MyBST took 287 ns, TreeSet 212 ns and LinkedList 7,927 ns per removal. The trees generally avoid scanning the entire collection. The benchmark measures removals from a shrinking structure, not a fixed-size tree.

### Rating range search

![BST range search](../results/plots/bst_range_search.png)

At 10,000 games, MyBST took 12,142 ns per query, TreeSet 12,802 ns and LinkedList 142,601 ns. The trees can skip irrelevant keys, whereas the list scans all entries and sorts matching games. Returning more results also increases time.

### Effect of insertion order

![BST input order](../results/plots/bst_input_order.png)

![BST height](../results/plots/bst_height.png)

At 2,000 games, sorted insertion was about 19 times slower than random insertion for MyBST. Random insertion produced a median height of 24, while sorted insertion produced a height of 1,999. TreeSet did not show the same penalty because it balances itself. This is why Archivist shuffles saved backlog entries before rebuilding its BST.

## 4. Priority queue results

We compared our sorted array with Java's binary heap. We timed building the queue, draining it, repeated peek, and building a fresh queue to retrieve five recommendations. Games were pre-scored.

| Operation | Sorted array | Java heap |
|---|---|---|
| Offer | O(n) worst case | O(log n) amortized upper bound |
| Poll | O(1) | O(log n) worst case |
| Peek | O(1) | O(1) |
| Build and poll five | O(n²) worst case | O(n log n) upper bound |

### Insertion

![PQ insertion](../results/plots/pq_offer.png)

At 10,000 games, the custom queue took 10,428 ns per offer, versus 111 ns for Java. Java was about 94 times faster. Maintaining a sorted array requires shifting entries, while a heap usually moves only a few elements for random input.

### Removal

![PQ removal](../results/plots/pq_poll.png)

At 10,000 games, the custom queue took 36 ns per poll and Java took 444 ns. Our queue was about 12 times faster, because the highest-priority element is already at the end of the array. These timings average the cost of draining the entire queue.

### Peek

![PQ peek](../results/plots/pq_peek.png)

Both implementations have O(1) theoretical peek. Some Java timings were implausibly low (0.011 ns at 100,000), likely because the JVM simplified repeated reads from an unchanged queue. We preserve these measurements but do not use them to draw timing conclusions or fit curves.

### Effect of insertion order

![Custom PQ input order](../results/plots/pq_custom_order.png)

![Java PQ input order](../results/plots/pq_java_order.png)

At 5,000 games:

| Order | Custom (ns/offer) | Java (ns/offer) |
|---|---:|---:|
| Ascending | 25.80 | 175.00 |
| Random | 4,293.44 | 89.16 |
| Descending | 7,550.44 | 32.76 |

Ascending priority is best for the sorted array because it appends without shifting. Descending is worst because every existing element shifts. Java's max-priority heap favors descending input instead. The custom queue was about 293 times slower on descending than ascending input.

### Top-five recommendations: which queue is better for Archivist?

![Top-five workload](../results/plots/pq_top_five.png)

| Games | Custom | Java |
|---:|---:|---:|
| 100 | 0.065 ms | 0.037 ms |
| 1,000 | 0.630 ms | 0.132 ms |
| 10,000 | 86.882 ms | 1.199 ms |

Archivist inserts every qualifying game but removes only five. Insertion is therefore the dominant operation, and Java's heap is the better choice at large scales. At 10,000 games it completed the workload about 72 times faster. Both queues were under 0.1 ms at 100 games. At 500 games, the custom queue took approximately 0.338 ms and Java’s queue 0.078 ms. These nearby measurements suggest the custom queue remains practical for the expanded 250-game catalog, although 250 was not directly measured in this workload. This benchmark excludes scoring and GUI overhead. The catalog expansion does not change the benchmark results because the experiments use synthetic datasets.

## 5. Curve fitting

We fit the median at each size to theoretical functions using least squares: constant, log n, n, n log n and n², selecting models appropriate to each measured workload. The fitted form is T(n) = a f(n) + b, with nonnegative growth and predictions over the measured range. R² measures how closely the curve follows the observations; values near 1 indicate a strong fit, not proof of complexity.

| Experiment | Expected model | R² |
|---|---|---:|
| BST sorted height | Linear | 1.0000 |
| BST random height | Logarithmic | 0.9794 |
| BST sorted insertion (per operation) | Linear | 0.9972 |
| LinkedList search | Linear | 0.9995 |
| LinkedList sorted range query | n log n | 0.9916 |
| MyBST range query | Linear | 0.9708 |
| Custom PQ random offer (main test) | Linear | 0.9835 |
| Custom PQ descending offer | Linear | 0.9944 |
| Custom PQ top five (total) | Quadratic | 0.9988 |
| Java PQ top five (total) | Linear, expected random input | 0.9271 |
| MyBST search | Logarithmic | 0.5617 |
| TreeSet search | Logarithmic | 0.2695 |
| MyBST removal | Logarithmic | 0.4717 |
| TreeSet insertion | Logarithmic | 0.0000 |
| Java PQ removal | Logarithmic | 0.0414 |

![BST height fits](../results/plots/bst_height_fit.png)

![Search fits](../results/plots/bst_search_fit.png)

![Custom PQ input-order fits](../results/plots/pq_custom_order_fit.png)

![Top-five fits](../results/plots/pq_top_five_fit.png)

The strongest fits show that sorted BST height is exactly n − 1, list search is linear, and custom PQ construction is quadratic. Linear growth in time **per insertion** means quadratic growth in **total construction**. The weak fits show that measured tree operation timings and Java PQ removal do not reliably distinguish logarithmic growth on these datasets. Constant fits have R² = 0 for nonconstant observations by construction. All coefficients and additional plots are available in `results/curve_fits.csv` and `results/plots/`.

## 6. Limitations and conclusion

Timing varies with JVM compilation, garbage collection, cache effects and system scheduling. We retain outliers and use medians rather than deleting unfavorable measurements. The datasets are synthetic, the number of sizes and trials is limited, and not every implementation was measured through 100,000. Memory consumption was not measured. These are lightweight benchmarks, not formal JMH experiments.

The BST is useful for ordered backlog storage and filtering but can degenerate on sorted input. TreeSet provides more reliable scalability, and LinkedList is much slower for large membership-search workloads. The sorted array priority queue is effective for cheap removals, but Java's heap is better for Archivist's insertion-heavy recommendation workload. Both custom structures remain suitable for the small application and demonstrate the practical trade-offs between data structures.

To reproduce the graphs and fits, run `python scripts/analyze.py` from the project root after installing numpy, pandas and matplotlib. Raw CSV files are preserved in `results/`.
