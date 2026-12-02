# Archivist — Performance Analysis

## 1. How the experiments were designed

The goal was to determine how our custom BST and sorted array priority queue compare with Java's library classes, and whether measured growth agrees with theoretical complexity.

| Setting | Method |
|---|---|
| Main input sizes | 100, 150, 200, 300, 500, 750, 1,000, 1,500, 2,000, 3,000, 5,000, 7,500, 10,000, 15,000, 20,000, 30,000, 40,000, 50,000, 75,000, 100,000 |
| Trials | 2 warmups and 5 measured runs per configuration |
| Input | Synthetic games with unique IDs, ratings 0–100, scores 0–4 for PQ |
| Timing | System.nanoTime(); JVM -Xms512m -Xmx2g |
| Fairness | Identical inputs within each trial, fixed seeds, rotated implementation order in main tests |
| Results | Median time and interquartile range (middle 50% of trials) |

We collected 1,600 BST and 1,400 priority queue measurements. Data generation, input sorting, printing and correctness checks were outside timed regions. The machine details should be recorded in `results/environment.txt`.

**Revision after professor feedback:** Every main experiment now uses 20 sizes through 100,000, including LinkedList and the custom PQ. BST input-order experiments use 20 sizes from 100 to 2,000 in increments of 100 (to limit recursion risk). PQ input-order experiments use 100, 250, 500, 750, 1,000, 1,250, 1,500, 1,750, 2,000, 2,250, 2,500, 2,750, 3,000, 3,500, 4,000, 4,500, 5,000, 6,500, 8,000 and 10,000. Each series has 20 distinct size medians. There are 3,000 measured rows, not 3,000 distinct sizes. All recorded checksums agree across competing implementations for matching workloads. Primary timing plots use logarithmic axes to make fast and slow implementations visible; fits use original-scale least squares.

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

### Insertion

**Theoretical complexity:** MyBST O(log n) expected, O(n) worst case; TreeSet O(log n); LinkedList O(n) with duplicate checking.

**Figure 1. BST insertion — measured results**

![BST insertion — measured results](../results/plots/bst_insert.png)

| Games | MyBST (ns/op) | TreeSet (ns/op) | LinkedList (ns/op) |
|---:|---:|---:|---:|
| 10,000 | 268.01 | 209.10 | 8,787.38 |
| 100,000 | 417.29 | 501.29 | 100,577.41 |

The linked list checks for duplicates by scanning before appending; the trees avoid that full scan.

### Search

**Theoretical complexity:** MyBST O(log n) expected, O(n) worst case; TreeSet O(log n); LinkedList O(n).

**Figure 2. BST searching — measured results**

![BST searching — measured results](../results/plots/bst_search.png)

| Games | MyBST (ns/op) | TreeSet (ns/op) | LinkedList (ns/op) |
|---:|---:|---:|---:|
| 10,000 | 168.40 | 179.90 | 13,248.70 |
| 100,000 | 324.00 | 415.40 | 184,884.40 |

Tree-based lookup scales much better than list scanning. The observed tree timings do not cleanly follow logarithmic curves. At 100,000 games the list took 571 times as long as our BST.

### Removal

**Theoretical complexity:** MyBST O(log n) expected, O(n) worst case; TreeSet O(log n); LinkedList O(n).

**Figure 3. BST removal — measured results**

![BST removal — measured results](../results/plots/bst_remove.png)

| Games | MyBST (ns/op) | TreeSet (ns/op) | LinkedList (ns/op) |
|---:|---:|---:|---:|
| 10,000 | 273.80 | 181.10 | 7,927.30 |
| 100,000 | 638.90 | 450.60 | 136,510.10 |

The benchmark removes up to 1,000 entries from a shrinking structure; the trees avoid scanning the entire collection.

### Rating range search

**Theoretical complexity:** MyBST O(log n + k) expected, O(n) worst case; TreeSet O(log n + k); LinkedList O(n + k log k), where k is the number of matches. Random BST bounds assume random insertion. In this workload k grows roughly proportionally to n.

**Figure 4. BST rating range search — measured results**

![BST rating range search — measured results](../results/plots/bst_range_search.png)

| Games | MyBST (ns/op) | TreeSet (ns/op) | LinkedList (ns/op) |
|---:|---:|---:|---:|
| 10,000 | 10,654.00 | 9,953.00 | 145,346.00 |
| 100,000 | 219,955.00 | 225,013.00 | 1,992,043.00 |

The trees skip irrelevant keys; the list scans and sorts matching games. Output size increases with n.

### Effect of insertion order

**Theoretical complexity:** MyBST O(log n) expected per insertion for random input and O(n) on sorted input; TreeSet O(log n) regardless of order.

**Figure 5. BST input-order sensitivity — measured results**

![BST input-order sensitivity — measured results](../results/plots/bst_input_order.png)

**Theoretical complexity:** Expected height O(log n) for random insertion; n − 1 for sorted insertion.

**Figure 6. BST height — measured results**

![BST height — measured results](../results/plots/bst_height.png)

At 2,000 games, sorted insertion took 15.0 times as long as random insertion for MyBST. Random insertion produced a median height of 24, compared with 1999 for sorted input. TreeSet did not show the same penalty because it balances itself. This motivates shuffling saved backlog entries before rebuilding the BST.

## 4. Priority queue results

We compared our sorted array with Java's binary heap. We timed building the queue, draining it, repeated peek, and building a fresh queue to retrieve five recommendations. Games were pre-scored.

### Insertion

**Theoretical complexity:** Sorted array O(n) worst case; Java heap O(log n) amortized upper bound, with expected constant heap-adjustment work for random input.

**Figure 7. Priority queue insertion — measured results**

![Priority queue insertion — measured results](../results/plots/pq_offer.png)

At 100,000 games, our queue took 266,699.27 ns per offer compared with 144.75 ns for Java (1,843 times as long). Array shifts dominate the custom queue; a heap usually moves only a few elements for random input.

### Removal

**Theoretical complexity:** Sorted array O(1); Java heap O(log n) worst case.

**Figure 8. Priority queue removal — measured results**

![Priority queue removal — measured results](../results/plots/pq_poll.png)

At 100,000 games, our queue took 4.07 ns per poll compared with 1,163.35 ns for Java. Removing the last occupied element is inexpensive; timings average the cost of draining the entire queue. Very small timings may be influenced by JVM optimization and timer/loop effects.

### Peek

**Theoretical complexity:** O(1) for both implementations.

**Figure 9. Priority queue peek — measured results**

![Priority queue peek — measured results](../results/plots/pq_peek.png)

Both implementations have O(1) theoretical peek. At 100,000 games median timings were 0.013 ns and 0.012 ns, respectively. These are implausible as individual method execution times, likely due to optimization of repeated reads from an unchanged queue. We preserve the measurements but exclude peek from fitting and timing conclusions.

### Effect of insertion order

**Theoretical complexity:** Per insertion: ascending O(1) amortized; random O(n) expected; descending O(n) amortized.

**Figure 10. Custom priority queue input order — measured results**

![Custom priority queue input order — measured results](../results/plots/pq_custom_order.png)

**Theoretical complexity:** Per insertion: ascending O(log n) amortized; random expected O(1) under the random-input model; descending O(1) amortized.

**Figure 11. Java priority queue input order — measured results**

![Java priority queue input order — measured results](../results/plots/pq_java_order.png)

At 5,000 games:

| Order | Custom (ns/offer) | Java (ns/offer) |
|---|---:|---:|
| Ascending | 13.00 | 168.54 |
| Random | 3,211.94 | 44.52 |
| Descending | 5,526.34 | 20.56 |

Ascending priority is best for the sorted array because it appends without shifting. Descending is worst because every existing element shifts. Java’s max-priority heap favors descending input instead. The custom queue took 425 times as long on descending as ascending input.

### Top-five recommendations: which queue is better for Archivist?

**Theoretical complexity:** Complete workload: sorted array O(n²) worst case; Java heap O(n log n) upper bound (expected O(n) for repeated random insertions followed by five removals).

**Figure 12. Top-five recommendation workload — measured results**

![Top-five recommendation workload — measured results](../results/plots/pq_top_five.png)

| Games | Custom (ms) | Java (ms) |
|---:|---:|---:|
| 100 | 0.046 | 0.015 |
| 500 | 0.227 | 0.043 |
| 1,000 | 0.480 | 0.067 |
| 10,000 | 79.354 | 0.919 |
| 100,000 | 19,556.207 | 16.496 |

Archivist inserts every qualifying game but removes only five, so Java’s heap is better suited to the insertion-heavy workload at scale. At 100,000 games the custom queue took 19.56 seconds versus 16.50 milliseconds for Java. At 100 and 500 games both queues completed the workload in under 1 ms. This suggests the custom queue remains practical for the 250-game catalog, although 250 was not directly measured in this workload. Scoring and GUI overhead are excluded.

## 5. Curve fitting

All theoretical fit graphs are shown below; Sections 3 and 4 contain only the measured performance graphs. Peek is excluded for the measurement limitations explained above. The supplementary BST insertion, search and removal graphs reuse the existing fits, rather than adding new regression records.

We fit the median at each size to theoretical functions using least squares: constant, log n, n, n log n and n², selecting models appropriate to each measured workload. The fitted form is T(n) = a f(n) + b, with nonnegative growth and predictions over the measured range. R² measures how closely the curve follows the observations; values near 1 indicate a strong fit, not proof of complexity.

The additional sizes improve coverage, not necessarily R². Sorted BST height remains exactly n − 1, and the random-height logarithmic fit remains strong. LinkedList search still fits linear growth well. Custom PQ top-five construction still fits quadratic growth reasonably well, but the wider range reveals deviations. Linear growth **per insertion** corresponds to quadratic total construction. Several tree timing fits remain weak; more points do not eliminate JVM or hardware effects.

We also fit all five candidate growth functions to each of the 30 non-peek series (`results/candidate_fits.csv`, 150 fits). The highest R² is not automatically the true complexity: for example, custom PQ offer fits n² per insertion better than n over this finite range, but each insertion can shift at most n entries. Memory-access costs and timing variation can distort measured growth. The preselected theoretical models remain in the plots and `curve_fits.csv`. Constant fits have R² = 0 for nonconstant observations by construction. All fits use 20 medians, not the 100 individual trial rows per series.


### Curve-fitting graphs

Each graph is accompanied by its theoretical growth model and original and revised R² values for direct comparison.

#### BST insertion — theoretical curve fit

| Experiment | Expected model | Original R² | Revised R² |
|---|---|---:|---:|
| LinkedList — insert (random) | n | 0.9858 | 0.9967 |
| MyBST — insert (random) | log n | 0.4834 | 0.2626 |
| TreeSet — insert (random) | log n | 0.0000 | 0.0000 |

![BST insertion — theoretical curve fit](../results/plots/bst_insert_fit.png)

##### Supplementary BST insertion — MyBST vs TreeSet

![Supplementary BST insertion curve fit](../results/plots/bst_insert_trees_fit.png)

MyBST R² = 0.2626; TreeSet R² = 0.0000. The constrained logarithmic fit for TreeSet is flat because its fitted slope is zero. LinkedList is omitted solely to make the tree timings and fits easier to see.

#### BST searching — theoretical curve fit

| Experiment | Expected model | Original R² | Revised R² |
|---|---|---:|---:|
| LinkedList — search (random) | n | 0.9995 | 0.9785 |
| MyBST — search (random) | log n | 0.5617 | 0.3963 |
| TreeSet — search (random) | log n | 0.2695 | 0.3645 |

![BST searching — theoretical curve fit](../results/plots/bst_search_fit.png)

##### Supplementary BST searching — MyBST vs TreeSet

![Supplementary logarithmic curve fit — MyBST vs TreeSet](../results/plots/bst_search_trees_fit.png)

The supplementary graph isolates the two tree implementations so their measured medians and logarithmic fits are visible without the much larger LinkedList timings. The R² values are 0.3963 for MyBST and 0.3645 for TreeSet; these are the same fits as in the three-way graph.

#### BST removal — theoretical curve fit

| Experiment | Expected model | Original R² | Revised R² |
|---|---|---:|---:|
| LinkedList — remove (random) | n | 0.9930 | 0.9602 |
| MyBST — remove (random) | log n | 0.4717 | 0.4634 |
| TreeSet — remove (random) | log n | 0.0000 | 0.0000 |

![BST removal — theoretical curve fit](../results/plots/bst_remove_fit.png)

##### Supplementary BST removal — MyBST vs TreeSet

![Supplementary BST removal curve fit](../results/plots/bst_remove_trees_fit.png)

MyBST R² = 0.4634; TreeSet R² = 0.0000. The constrained logarithmic fit for TreeSet is flat because its fitted slope is zero. LinkedList is omitted solely to make the tree timings and fits easier to see.

#### BST rating range search — theoretical curve fit

| Experiment | Expected model | Original R² | Revised R² |
|---|---|---:|---:|
| LinkedList — range search (random) | n log n | 0.9916 | 0.9948 |
| MyBST — range search (random) | n | 0.9708 | 0.9619 |
| TreeSet — range search (random) | n | 0.9244 | 0.9449 |

![BST rating range search — theoretical curve fit](../results/plots/bst_range_search_fit.png)

#### BST input-order sensitivity — theoretical curve fit

| Experiment | Expected model | Original R² | Revised R² |
|---|---|---:|---:|
| MyBST — input order insert (random) | log n | 0.0000 | 0.0354 |
| MyBST — input order insert (sorted) | n | 0.9972 | 0.9060 |
| TreeSet — input order insert (random) | log n | 0.0000 | 0.0000 |
| TreeSet — input order insert (sorted) | log n | 0.0000 | 0.0000 |

![BST input-order sensitivity — theoretical curve fit](../results/plots/bst_input_order_fit.png)

#### BST height — theoretical curve fit

| Experiment | Expected model | Original R² | Revised R² |
|---|---|---:|---:|
| MyBST — height (random) | log n | 0.9794 | 0.9481 |
| MyBST — height (sorted) | n | 1.0000 | 1.0000 |

![BST height — theoretical curve fit](../results/plots/bst_height_fit.png)

#### Priority queue insertion — theoretical curve fit

| Experiment | Expected model | Original R² | Revised R² |
|---|---|---:|---:|
| MyPriorityQueue — offer (random) | n | 0.9835 | 0.8957 |
| PriorityQueue — offer (random) | constant | 0.0000 | 0.0000 |

![Priority queue insertion — theoretical curve fit](../results/plots/pq_offer_fit.png)

#### Priority queue removal — theoretical curve fit

| Experiment | Expected model | Original R² | Revised R² |
|---|---|---:|---:|
| MyPriorityQueue — poll (random) | constant | 0.0000 | 0.0000 |
| PriorityQueue — poll (random) | log n | 0.0414 | 0.3404 |

![Priority queue removal — theoretical curve fit](../results/plots/pq_poll_fit.png)

#### Custom priority queue input order — theoretical curve fit

| Experiment | Expected model | Original R² | Revised R² |
|---|---|---:|---:|
| MyPriorityQueue — input order offer (ascending) | constant | 0.0000 | 0.0000 |
| MyPriorityQueue — input order offer (descending) | n | 0.9944 | 0.9273 |
| MyPriorityQueue — input order offer (random) | n | 0.9995 | 0.9479 |

![Custom priority queue input order — theoretical curve fit](../results/plots/pq_custom_order_fit.png)

#### Java priority queue input order — theoretical curve fit

| Experiment | Expected model | Original R² | Revised R² |
|---|---|---:|---:|
| PriorityQueue — input order offer (ascending) | log n | 0.0000 | 0.0000 |
| PriorityQueue — input order offer (descending) | constant | 0.0000 | 0.0000 |
| PriorityQueue — input order offer (random) | constant | 0.0000 | 0.0000 |

![Java priority queue input order — theoretical curve fit](../results/plots/pq_java_order_fit.png)

#### Top-five recommendation workload — theoretical curve fit

| Experiment | Expected model | Original R² | Revised R² |
|---|---|---:|---:|
| MyPriorityQueue — top five (random) | n^2 | 0.9988 | 0.9372 |
| PriorityQueue — top five (random) | n | 0.9271 | 0.8408 |

![Top-five recommendation workload — theoretical curve fit](../results/plots/pq_top_five_fit.png)

## 6. Limitations and conclusion

Timing varies with JVM compilation, garbage collection, cache effects and system scheduling. We retain outliers and use medians rather than deleting unfavorable measurements. The datasets are synthetic, only five measured trials per size are available, and input-order experiments still have smaller maximum sizes than the main experiments. Memory consumption was not measured. These are lightweight benchmarks, not formal JMH experiments.

The BST is useful for ordered backlog storage and filtering but can degenerate on sorted input. TreeSet provides more reliable scalability, and LinkedList is much slower for large membership-search workloads. The sorted array priority queue is effective for cheap removals, but Java's heap is better for Archivist's insertion-heavy recommendation workload. Both custom structures remain suitable for the small application and demonstrate the practical trade-offs between data structures.

To reproduce the graphs and fits, run `python scripts/analyze.py` from the project root after installing numpy, pandas and matplotlib. Raw CSV files are preserved in `results/`.
