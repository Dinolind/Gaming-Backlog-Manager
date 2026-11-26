# Archivist — System and Data Structure Design

## System overview

Archivist is a Java Swing gaming backlog manager. A preloaded CSV catalog contains game IDs, titles, ratings, estimated completion hours, difficulty and genre. Users add available games to a personal backlog, search and filter the collection by rating, request ranked recommendations, mark games completed with optional notes, and remove completion records. The interface displays active, completed, and total game counts. Backlog and history persist locally between sessions. The completed implementation uses these counts instead of the monthly completion statistic proposed initially.

## Architecture

```text
Main → GameCatalog / StorageManager → BacklogManager
  └─ MainFrame (Swing) → BacklogManager → MyBST
                     └→ RecommendationEngine → MyPriorityQueue
                     └→ StorageManager → local CSV files
```

| Package | Responsibility |
|---|---|
| model | Game, ScoredGame, Preferences, CompletionRecord |
| structures | Student-written MyBST and MyPriorityQueue |
| service | Catalog, backlog management, recommendation scoring, persistence |
| ui | MainFrame, Theme; Swing interface and event handling |
| tests / benchmarks | Correctness tests and standard-library comparisons |

Game records are identified by a unique positive ID. The catalog supplies canonical game objects; a rating is fixed for each ID. The game comparator orders by ascending rating, then ascending ID, so distinct games with equal ratings can coexist. Completion history is a separate ArrayList of records containing a game, date, and notes.

## Custom binary search tree

The BST stores the active backlog. Its ordered node organization makes rating-based traversal and filtering natural, unlike a simple linked list. TreeSet served as the Java ordered-set reference; the custom API intentionally implements only needed operations, including domain-specific range search and height inspection.

| Custom method | Role / Java reference |
|---|---|
| insert(Game) | Add a unique game; TreeSet.add |
| contains(Game) | Membership; TreeSet.contains |
| remove(Game) | Remove a game; TreeSet.remove |
| inorder() | Return sorted games; TreeSet iteration |
| rangeSearch(int,int) | Inclusive rating range; ordered set range views |
| size(), isEmpty() | Standard collection queries |
| height() | Diagnostic tree height, in edges |

A node's left subtree contains lower keys, and its right subtree contains higher keys under the rating/ID order. Insertion maintains this invariant and avoids duplicates. Lookup follows comparisons down the tree. Removal handles leaves, one-child nodes, and two-child nodes (using the predecessor). In-order traversal returns sorted games. Range searching prunes subtrees whose ratings cannot satisfy the requested inclusive bounds. The service validates range endpoints before calling the structure. Tree height is -1 for an empty tree and zero for a single node.

Search, insertion, and removal take O(h+1) for height h; random insertion is expected to yield logarithmic height, but the worst case is linear. Full traversal takes O(n); range search takes O(h+1+k), with k returned games. Node storage takes O(n), and recursive operations may require O(h+1) stack space, plus result storage where applicable. No balancing rotations are implemented. This simplicity exposes the importance of insertion order; TreeSet provides a balanced alternative. LinkedList is also benchmarked as an unordered baseline, with duplicate checks and sorted range output for comparable semantics.

## Custom sorted-array priority queue

The recommendation engine constructs a temporary queue of scored backlog games. Each active criterion contributes one point if matched: minimum rating, maximum completion hours, preferred difficulty, and preferred genre. A game with no matches is excluded when preferences are active; with none selected, all active backlog games are eligible. The ranking favors higher match score, then higher rating, then lower game ID for deterministic ties. Up to five games are polled for display. Completed games are not considered because they are absent from the backlog.

Java PriorityQueue was the API reference. Java normally returns the least element under its comparator; the benchmark reverses the priority comparator to match the custom queue's highest-first behavior.

| Custom method | Role / Java reference |
|---|---|
| offer(ScoredGame) | Insert by priority; PriorityQueue.offer |
| peek() | Inspect highest priority without removal |
| poll() | Remove and return highest priority |
| size(), isEmpty() | Standard collection queries |

The custom storage is a resizable ScoredGame array with an initial capacity of 10, maintained from lowest to highest priority. Offer shifts higher-priority entries right as necessary; doubling capacity accommodates growth. Peek and poll access the final occupied slot; poll clears the vacated reference. Duplicates are permitted by the queue itself, although backlog games are unique. Unlike a heap, the entire occupied prefix remains sorted. Empty peek/poll return null; null offers are ignored in the custom implementation rather than rejected as in Java PriorityQueue. The comparator and benchmark inputs ensure equivalent ordering for valid entries.

Offer costs O(n) in the worst case, with amortized O(1) when ascending-priority inputs require no shifts. Random-order repeated insertion is expected quadratic; descending order is worst case. Peek and poll are O(1), space is O(n) for a queue built from n elements (allocated capacity may reflect its historical peak size). Java's heap offers O(log n) amortized worst-order insertion, O(log n) worst-case removal, and O(1) peek. The sorted array was selected as a straightforward course-appropriate implementation with a clear insertion/removal trade-off.

## Application rules and persistence

BacklogManager rejects duplicate additions and games already present in completion history. Completion removes the game from the BST and creates a dated record. Removing a history record makes a game available again, without automatically adding it to the backlog. The catalog displays Available, In backlog, or Completed. The GUI refreshes statistics after changes.

StorageManager saves game IDs to `data/backlog.csv` and IDs, dates, and escaped notes to `data/completed.csv`. The catalog remains in `data/games.csv`. Notes support commas, quotation marks and newlines. Startup restores completion history before backlog entries, preventing completed games from reentering the active collection. Backlog entries are shuffled with a fixed seed before insertion to avoid systematically recreating a degenerate tree from sorted output. Saves occur after mutations and on normal exit, with temporary files used to reduce partial-write risk. The two files are not a single atomic transaction. Preferences and exact BST shape are not persisted. Local save data is excluded from version control.

## Testing and scope

ModelTest, BSTTest, PriorityQueueTest, BackendTest, and StorageTest provide automated checks. Benchmarks use equivalent operations on Java collections and custom structures rather than duplicating the application. See [performance evaluation](PERFORMANCE.md) for the methodology, plots, theory, and limitations. See AI_USAGE.md for the division between student-authored data structures and AI-assisted peripheral work.
