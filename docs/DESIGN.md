# Archivist — Design

## What the application does

Archivist is a Java Swing gaming backlog manager. Users can add games from a 250-game catalog, search and filter their backlog, generate five recommendations, mark games completed with notes, and remove completion records. Active, completed, and total game counts update automatically. Changes are saved locally.

## Application structure

```text
MainFrame (GUI)
  ├── GameCatalog → games.csv
  ├── BacklogManager → MyBST + completion history (ArrayList)
  ├── RecommendationEngine → MyPriorityQueue
  └── StorageManager → backlog.csv + completed.csv
```

The `model` package contains Game, ScoredGame, Preferences and CompletionRecord. The `structures` package contains the two student-written data structures. The `service` package connects them to the application, and `ui` contains the interface and theme.

## 1. Binary search tree (MyBST)

**Purpose:** Store active backlog games and support searching, removal, sorted display and rating filters.

Games are ordered by rating, then by unique game ID. This lets games with the same rating coexist while preventing duplicate entries. Lower keys go left and higher keys go right.

```text
          85
         /  \
       70    95
         \   /
         80 90
```

Illustrative ratings (IDs omitted). In-order traversal returns 70, 80, 85, 90, 95.

| Method | What it does | Time complexity |
|---|---|---|
| insert | Find the correct position and insert a unique game | O(h) |
| contains | Follow comparisons to find a game | O(h) |
| remove | Remove a node; use its predecessor if it has two children | O(h) |
| inorder | Visit left subtree, node, then right subtree | O(n) |
| rangeSearch | Skip subtrees outside the inclusive rating range | O(h + k) |
| height | Recursively calculate height in edges | O(n) |
| size / isEmpty | Read stored count | O(1) |

Here n is the number of games, h is the tree height (use h + 1 for an exact bound covering a single node), and k is the number of matches. Random insertion gives expected logarithmic height; sorted insertion can give linear height. The tree uses O(n) node storage and recursive operations can use O(h + 1) stack space.

**Why a BST?** It naturally keeps games ordered and can avoid scanning the entire backlog when searching or filtering. The disadvantage is that it does not balance itself. Java TreeSet offers automatic balancing, while LinkedList is a simpler sequential alternative. Both are used in our benchmarks.

## 2. Sorted array priority queue (MyPriorityQueue)

**Purpose:** Rank backlog games and retrieve up to five recommendations.

Each active preference contributes one point when matched: minimum rating, maximum completion hours, difficulty and genre. Games with zero matches are excluded if any preferences are active. With no preferences, all backlog games qualify. Higher score wins, then higher rating, then lower game ID.

The queue stores entries from lowest to highest priority:

```text
[ low | ... | medium | ... | high ]
                               ↑
                          peek / poll
```

The initial capacity is 10 and doubles when full. Insertion shifts higher-priority entries to the right to keep the array sorted. Removal reads the final occupied slot, clears it and decreases the size. Empty peek and poll return null. Duplicate queue entries are allowed, though the application backlog contains unique games. Null offers are ignored (unlike Java PriorityQueue, which rejects them).

| Method | Time complexity |
|---|---|
| offer | O(n) worst case; amortized O(1) for ascending-priority input |
| poll | O(1) |
| peek | O(1) |
| size / isEmpty | O(1) |

Space is O(n) for a queue built from n games; capacity may remain at its historical peak. Random or descending insertion takes quadratic total construction time. Java's heap-based PriorityQueue is more scalable for repeated insertions, but its removal takes O(log n) in the worst case.

**Why a sorted array?** It is a straightforward implementation with a clear trade-off: expensive insertion but cheap removal. Archivist inserts all qualifying games and removes only five, so Java's heap is better suited to large recommendation workloads. The custom queue is expected to remain practical for the current 250-game catalog, although the complete application was not timed at that exact size.

## Application rules and storage

Completed games cannot be added to the backlog. Removing a completion record makes that game available again, without automatically restoring it to the backlog. Completion dates and notes are stored in a separate ArrayList of records.

- `games.csv`: catalog of 250 games. The original 60 IDs and entries are preserved, so existing save files remain compatible. New metadata is illustrative.
- `backlog.csv`: active game IDs.
- `completed.csv`: completed IDs, dates and notes (including commas, quotes and newlines).

The application loads history first, then restores active games in shuffled order to avoid rebuilding the BST from sorted input. It saves after changes and on exit. Temporary files reduce partial-write risk, but the two CSV files are not one atomic transaction. Preferences and exact tree shape are not preserved.

The original proposal included monthly statistics; the final interface instead displays active, completed and total counts.

## Testing

ModelTest, BSTTest, PriorityQueueTest, BackendTest and StorageTest cover models, data structures, application rules and persistence. The benchmark programs compare the custom structures with Java alternatives without modifying their implementations. See [Performance](PERFORMANCE.md) and [AI disclosure](AI_USAGE.md).
