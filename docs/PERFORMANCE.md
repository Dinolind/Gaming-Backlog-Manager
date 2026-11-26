# Archivist — Performance Evaluation

## Objective

This evaluation compares the student-written unbalanced binary search tree (MyBST) and sorted-array priority queue (MyPriorityQueue) with Java standard-library alternatives. The goal is to assess correctness, scalability, and suitability for a gaming backlog manager, not simply to identify the fastest implementation.

## Experimental methodology

`benchmarks/BSTBenchmark.java` compares MyBST with TreeSet (red-black tree) and LinkedList (duplicate-checked, with sorted range results). `benchmarks/PQBenchmark.java` compares MyPriorityQueue with PriorityQueue configured to return the highest-priority game first. Adapters provide equivalent workloads without changing the custom structures. Synthetic games have unique positive IDs, uniformly generated integer ratings from 0 to 100, and completion times from 1 to 100 hours. Priority scores range from 0 to 4. All implementations receive identical data within each trial. Seeds are derived from 42, dataset size, and trial number.

The main dataset sizes are 100, 500, 1,000, 5,000, 10,000, 50,000, and 100,000. LinkedList and MyPriorityQueue are capped at 10,000 because of quadratic construction costs; these are precautionary limits, not demonstrated maximum capacities. BST input-order experiments use 100, 250, 500, 1,000, and 2,000 elements to limit the cost and recursion depth of degenerate trees. PQ input-order experiments use 100, 500, 1,000, and 5,000 elements. Each configuration includes two unreported warmups and five measured trials. Implementation order rotates in the main experiments. Elapsed time is measured with System.nanoTime(), using JVM options `-Xms512m -Xmx2g`. See `results/environment.txt` for the local machine and Java version (verify this file is included).

The BST benchmark builds an empty structure, performs 1,000 searches (500 hits and 500 misses), performs 100 inclusive rating-range queries spanning five rating values, then removes up to 1,000 randomly selected games. The PQ benchmark builds an empty queue, performs 100,000 repeated peeks, drains the entire queue, and separately measures construction plus extraction of five games. Scores are precomputed. Input generation, sorting of input workloads, output, and post-operation correctness verification are outside timed intervals; result construction and LinkedList range-result sorting are inside them.

The raw CSVs contain 480 BST and 360 PQ measurements. The analysis uses medians and interquartile ranges rather than the originally proposed arithmetic means because timings exhibit substantial variability. The original trials remain available. `scripts/analyze.py` creates 12 primary plots and 11 fit plots and exports summary and fit tables. Values below are medians across five trials unless stated otherwise.

## Correctness

The automated tests cover model behavior, tree and queue operations, application logic, and persistence. The BST benchmark checks insertion size, successful search count, range-result counts across implementations, and removal of the requested elements. The PQ benchmark compares the entire poll sequence and top-five results against an independently sorted reference and verifies peek behavior and sizes. These checks complement the standalone tests; matching range counts alone do not establish equality of all returned elements. Run the test suites before submission to confirm the final source passes.

## Binary search tree

Let n be the current number of elements, h the tree height, and k the number returned by a range query.

| Operation | MyBST | TreeSet | LinkedList baseline |
|---|---|---|---|
| Insert, search, remove | O(h+1); expected O(log n) under random insertion; worst O(n) | O(log n) | O(n) with duplicate checking on insert |
| Sorted range query | O(h+1+k) | O(log n+k) | O(n+k log k) worst case |
| Storage | O(n) | O(n) | O(n) |

Repeated construction is expected O(n log n) for randomly inserted MyBST, O(n²) for sorted MyBST, O(n log n) upper bound for TreeSet, and O(n²) for duplicate-checked LinkedList. An unrestricted linked-list append would be O(1), but would not provide equivalent uniqueness behavior.

### Main results

| Operation at n=10,000 | MyBST (ns/op) | TreeSet (ns/op) | LinkedList (ns/op) |
|---|---:|---:|---:|
| Insert | 294.70 | 249.09 | 9,926.93 |
| Search | 190.10 | 222.20 | 12,671.30 |
| Remove | 286.50 | 212.10 | 7,927.00 |
| Range search | 12,142 | 12,802 | 142,601 |

![BST search](../results/plots/bst_search.png)

At 10,000 games, MyBST search is about 66.7 times faster than LinkedList search. The linked list must scan elements sequentially, while the tree can discard one subtree at each comparison. At 100,000 games, MyBST and TreeSet search take 469.4 and 406.2 ns respectively. The custom tree is competitive but does not consistently outperform the balanced library structure. At that size, MyBST removal and range queries record 782.6 and 295,872 ns, compared with 948.3 and 375,607 ns for TreeSet; these are workload-specific medians, not universal advantages.

Range queries return approximately 5/101 of the games under the synthetic rating distribution, so k grows proportionally with n. Consequently, the trees' output-sensitive O(log n+k) expected behavior is approximately linear in this experiment. LinkedList additionally sorts matches to produce equivalent ordered output. This explains why the fitting script uses linear models for tree range queries and an n log n reference for the list. The remaining plots are `bst_insert.png`, `bst_remove.png`, and `bst_range_search.png` in `results/plots/`.

### Input order and height

![BST height](../results/plots/bst_height.png)

![BST insertion order](../results/plots/bst_input_order.png)

At n=2,000, random insertion produces median height 24, whereas sorted insertion produces height 1,999. Sorted insertion takes 3,669.2 ns per game versus 192.25 ns for random insertion (about 19.1 times slower). TreeSet takes 131.6 ns with sorted input and 155.25 ns with random input at the same size. A sorted sequence creates a single branch in MyBST, while rotations in a red-black tree limit its height. This is also why the application shuffles persisted backlog entries before reinsertion. Randomization does not guarantee balance.

## Priority queue

| Operation | MyPriorityQueue | PriorityQueue |
|---|---|---|
| Offer | O(n) worst case, O(1) amortized for ascending input | O(log n) amortized upper bound; resizing can cost O(n) |
| Peek | O(1) | O(1) |
| Poll | O(1) | O(log n) worst case |
| Build by repeated offers | O(n²) worst/expected random | O(n log n) worst-case upper bound; expected O(n) for random priority order |
| Retrieve five from built queue | O(1) | O(log n) upper bound |
| Storage | O(n) | O(n) |

The custom queue stores elements from lowest to highest priority. Insertion may shift many references to preserve order, but removal and peek access the final occupied position. Java uses a heap, which avoids maintaining a fully sorted array.

### Main results

| Operation at n=10,000 | MyPriorityQueue | PriorityQueue |
|---|---:|---:|
| Offer (ns/op) | 10,427.81 | 111.46 |
| Poll (ns/op) | 36.21 | 444.41 |
| Build and retrieve top five (ms) | 86.8816 | 1.1987 |

![PQ insertion](../results/plots/pq_offer.png)

![PQ removal](../results/plots/pq_poll.png)

Java's queue is about 93.6 times faster at insertion at n=10,000. The custom queue is about 12.3 times faster at removal, consistent with constant-time access to the last element. The removal experiment drains the queue, so the values represent average cost over decreasing queue sizes, not a fixed-size deletion. Timing variation precludes treating these ratios as universal constants.

![Top-five workload](../results/plots/pq_top_five_fit.png)

Java is about 72.5 times faster for the complete top-five workload at n=10,000. Construction dominates because only five elements are retrieved. At n=100, the medians are 0.0646 ms and 0.0373 ms, respectively. Both are small relative to human interaction time, suggesting the custom design is adequate for the current 60-game catalog. These measurements exclude scoring, filtering, and GUI overhead. The Java heap is preferable for large or frequently rebuilt queues; a sorted array is attractive for workloads with cheap ordered insertion or many removals after construction.

### Input order

![Custom PQ order](../results/plots/pq_custom_order.png)

At n=5,000, custom queue ascending, random, and descending offer medians are 25.80, 4,293.44, and 7,550.44 ns. Descending input is about 293 times slower than ascending input. The corresponding Java medians are 175.00, 89.16, and 32.76 ns. The custom array appends in ascending order (apart from resizing), while descending input requires shifting every previous element. For a max-priority heap, descending input usually needs no upward movement, while ascending input causes repeated movement toward the root. The `pq_java_order.png` plot shows the contrasting behavior.

## Curve fitting

The analysis fits T(n)=a f(n)+b to the median observations using least squares with nonnegative slope and nonnegative predictions over the observed domain. Candidate functions are constant, log2(n), n, n log2(n), and n², selected according to theoretical expectations and the measured workload. The coefficient of determination is R² = 1 − SSE/SST, calculated on the original measurement scale. R² measures descriptive agreement, not proof of an asymptotic bound. The independent observations in these regressions are the medians at distinct sizes (four to seven points), not all individual timings.

| Experiment | Model | R² |
|---|---|---:|
| BST sorted height | n | 1.0000 |
| BST random height | log n | 0.9794 |
| BST sorted insertion, per offer | n | 0.9972 |
| LinkedList search | n | 0.9995 |
| LinkedList sorted range query | n log n | 0.9916 |
| MyBST range query | n | 0.9708 |
| TreeSet range query | n | 0.9244 |
| Custom PQ random insertion, main | n | 0.9835 |
| Custom PQ random insertion, order experiment | n | 0.9995 |
| Custom PQ descending insertion | n | 0.9944 |
| Custom PQ top five, total | n² | 0.9988 |
| Java PQ top five, total | n | 0.9271 |
| MyBST search | log n | 0.5617 |
| TreeSet search | log n | 0.2695 |
| MyBST removal | log n | 0.4717 |
| TreeSet insertion | log n | 0.0000 |
| Java PQ removal | log n | 0.0414 |

![BST height fit](../results/plots/bst_height_fit.png)

Sorted BST height fits h=n−1 exactly. Strong linear fits for per-insertion cost in sorted BST and random/descending custom PQ experiments are consistent with quadratic total construction. LinkedList search is strongly linear. The custom PQ top-five quadratic fit is approximately T(n)=8.6264×10⁻⁷ n²−0.0086264 ms over the observed range. The Java top-five linear fit reflects expected random-input heap insertion cost, not its worst-case bound. The fitted intercepts are empirical terms and should not be extrapolated to zero or beyond measured sizes.

Weak logarithmic fits for tree operations and Java removal indicate that these timing data do not cleanly resolve the expected growth; they do not invalidate the theoretical algorithms. Constant fits use the mean of medians, so R²=0 is expected for nonconstant observations. Full coefficients and results are in `results/curve_fits.csv`.

## Limitations and improvements

- Lightweight JVM microbenchmarks are susceptible to JIT compilation, garbage collection, CPU cache effects, and scheduling. Two warmups may not fully stabilize the runtime. No independent process forks or formal JMH controls were used.
- Repeated peek on unchanged data produced implausibly small medians (Java: 0.011 ns at 100,000). The loop may have been optimized away or simplified. Peek is plotted but excluded from curve fitting and quantitative comparisons. Both algorithms still have theoretical O(1) peek. Future tests could use JMH and varying queue states.
- TreeSet range search at n=10,000 includes a 90,944 ns trial, and LinkedList removal at that size includes a 27,295.7 ns trial. Medians and interquartile ranges mitigate the influence of such observations without deleting them. Their precise causes are unknown.
- Dataset caps reduce direct large-scale comparisons. Sorted-tree tests are particularly limited by recursion and quadratic construction. No timings beyond the caps are claimed.
- The distribution of ratings and preference scores is synthetic. Real catalogs may be clustered differently. Benchmarks isolate structures, not CSV I/O or the full GUI workflow.
- Removal workloads shrink the structure. Results for small n are particularly sensitive to measurement overhead and changing sizes.
- Memory consumption was not measured; space bounds are theoretical. The number of sizes and trials limits the strength of regression conclusions.

## Conclusion

The experiments support the central design trade-offs. The unbalanced BST provides ordered traversal and efficient range searching and usually avoids the sequential search cost of a list, but it is vulnerable to sorted input. The sorted array priority queue offers very cheap retrieval and removal while incurring quadratic expected construction under random order. Java's balanced tree and heap provide stronger scalability guarantees. For Archivist's modest catalog, both custom implementations are suitable educational choices, with the results clarifying when a production implementation should favor the standard library.
