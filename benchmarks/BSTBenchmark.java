package benchmarks;

import model.Game;
import structures.MyBST;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import java.util.TreeSet;

import java.io.PrintWriter;

import java.nio.file.Files;
import java.nio.file.Path;

public class BSTBenchmark {

private static final int[] SIZES = {
    100,
    150,
    200,
    300,
    500,
    750,
    1000,
    1500,
    2000,
    3000,
    5000,
    7500,
    10000,
    15000,
    20000,
    30000,
    40000,
    50000,
    75000,
    100000
};

private static final int[] ORDER_SIZES = {
    100,
    200,
    300,
    400,
    500,
    600,
    700,
    800,
    900,
    1000,
    1100,
    1200,
    1300,
    1400,
    1500,
    1600,
    1700,
    1800,
    1900,
    2000
};
    private static final int TRIALS = 5;
    private static final int WARMUPS = 2;

    private static final int SEARCH_COUNT = 1000;
    private static final int REMOVE_COUNT = 1000;
    private static final int RANGE_COUNT = 100;

private static final int LIST_LIMIT = 100000;

    private static final int SEED = 42;

    private static volatile long blackhole;

    // =========================================
    // MAIN
    // =========================================

    public static void main(String[] args)
            throws Exception {

        Files.createDirectories(Path.of("results"));

        Path output = Path.of(
            "results", "bst_results.csv"
        );

        try (PrintWriter writer = new PrintWriter(
                Files.newBufferedWriter(output))) {

            writer.println(
                "implementation,operation,input_order," +
                "size,trial,operations,elapsed_ns," +
                "ns_per_operation,checksum,height"
            );

            System.out.println("BST BENCHMARK");
            System.out.println("==========================");

            for (int size : SIZES) {

                benchmarkSize(size, writer);

                writer.flush();
            }

            System.out.println();
            System.out.println("INPUT ORDER EXPERIMENT");
            System.out.println("==========================");

            for (int size : ORDER_SIZES) {

                benchmarkInputOrder(size, writer);

                writer.flush();
            }

            if (writer.checkError()) {
                throw new IllegalStateException(
                    "Unable to write benchmark results."
                );
            }
        }

        System.out.println();
        System.out.println("Benchmark complete.");
        System.out.println("Results: " + output);
    }

    // =========================================
    // BENCHMARK DATA GENERATION
    // =========================================

    private static ArrayList<Game> generateGames(
            int size, long seed) {

        Random random = new Random(seed);

        ArrayList<Game> games = new ArrayList<>();

        for (int i = 0; i < size; i++) {

            games.add(new Game(
                i + 1,
                "Game " + (i + 1),
                random.nextInt(101),
                1 + random.nextInt(100),
                "Medium",
                "Action"
            ));
        }

        Collections.shuffle(games, random);

        return games;
    }

    private static ArrayList<Game> generateSearches(
            List<Game> games, long seed) {

        Random random = new Random(seed);

        ArrayList<Game> queries = new ArrayList<>();

        for (int i = 0; i < SEARCH_COUNT / 2; i++) {

            // Successful search.

            queries.add(
                games.get(random.nextInt(games.size()))
            );

            // Unsuccessful search using an unused ID.

            queries.add(new Game(
                games.size() + i + 1,
                "Missing Game " + i,
                random.nextInt(101),
                20,
                "Medium",
                "Action"
            ));
        }

        Collections.shuffle(queries, random);

        return queries;
    }

    private static ArrayList<Game> generateRemovals(
            List<Game> games, long seed) {

        ArrayList<Game> shuffled =
            new ArrayList<>(games);

        Collections.shuffle(
            shuffled, new Random(seed)
        );

        int count = Math.min(
            REMOVE_COUNT, games.size()
        );

        return new ArrayList<>(
            shuffled.subList(0, count)
        );
    }

    private static int[][] generateRanges(long seed) {

        Random random = new Random(seed);

        int[][] ranges = new int[RANGE_COUNT][2];

        for (int i = 0; i < RANGE_COUNT; i++) {

            int minimum = random.nextInt(96);

            ranges[i][0] = minimum;
            ranges[i][1] = minimum + 4;
        }

        return ranges;
    }

    // =========================================
    // GENERAL BENCHMARK
    // =========================================

    private static void benchmarkSize(
            int size, PrintWriter writer) {

        System.out.println();
        System.out.println("Dataset size: " + size);

        String[] implementations;

        if (size <= LIST_LIMIT) {

            implementations = new String[] {
                "MyBST",
                "TreeSet",
                "LinkedList"
            };

        } else {

            implementations = new String[] {
                "MyBST",
                "TreeSet"
            };

            System.out.println(
                "LinkedList skipped above " + LIST_LIMIT
            );
        }

        for (int trial = -WARMUPS;
                trial < TRIALS; trial++) {

            long seed = SEED + trial + size;

            ArrayList<Game> games =
                generateGames(size, seed);

            ArrayList<Game> searches =
                generateSearches(games, seed + 1);

            ArrayList<Game> removals =
                generateRemovals(games, seed + 2);

            int[][] ranges =
                generateRanges(seed + 3);

            long[] expected = null;

            // Rotate implementation order to reduce
            // systematic advantages from running first.

            int offset = Math.floorMod(
                trial, implementations.length
            );

            for (int i = 0;
                    i < implementations.length; i++) {

                String implementation =
                    implementations[
                        (i + offset) %
                        implementations.length
                    ];

                long[] checksums = runTrial(
                    implementation,
                    games,
                    searches,
                    removals,
                    ranges,
                    trial,
                    writer
                );

                if (expected == null) {

                    expected = checksums;

                } else {

                    verifyChecksums(
                        expected,
                        checksums,
                        implementation
                    );
                }
            }

            if (trial >= 0) {

                System.out.println(
                    "  Completed trial " +
                    (trial + 1) + "/" + TRIALS
                );
            }
        }
    }

    // =========================================
    // INDIVIDUAL TRIAL
    // =========================================

    private static long[] runTrial(
            String implementation,
            List<Game> games,
            List<Game> searches,
            List<Game> removals,
            int[][] ranges,
            int trial,
            PrintWriter writer) {

        int size = games.size();

        BenchmarkStructure structure =
            createStructure(implementation);

        long start;
        long elapsed;

        long searchChecksum = 0;
        long rangeChecksum = 0;

        // -------------------------------------
        // INSERTION
        // -------------------------------------

        start = System.nanoTime();

        for (Game game : games) {

            structure.insert(game);
        }

        elapsed = System.nanoTime() - start;

        int inserted = structure.size();
        int height = structure.height();

        if (inserted != size) {

            throw new AssertionError(
                implementation +
                ": incorrect insertion count"
            );
        }

        record(
            writer,
            implementation,
            "insert",
            "random",
            size,
            trial,
            size,
            elapsed,
            inserted,
            height
        );

        // -------------------------------------
        // SEARCH
        // -------------------------------------

        start = System.nanoTime();

        for (Game game : searches) {

            if (structure.contains(game)) {

                searchChecksum++;
            }
        }

        elapsed = System.nanoTime() - start;

        blackhole = searchChecksum;

        if (searchChecksum != SEARCH_COUNT / 2) {

            throw new AssertionError(
                implementation +
                ": incorrect search results"
            );
        }

        record(
            writer,
            implementation,
            "search",
            "random",
            size,
            trial,
            searches.size(),
            elapsed,
            searchChecksum,
            height
        );

        // -------------------------------------
        // RANGE SEARCH
        // -------------------------------------

        start = System.nanoTime();

        for (int[] range : ranges) {

            List<Game> results = structure.rangeSearch(
                range[0], range[1]
            );

            rangeChecksum += results.size();
        }

        elapsed = System.nanoTime() - start;

        blackhole = rangeChecksum;

        record(
            writer,
            implementation,
            "range_search",
            "random",
            size,
            trial,
            ranges.length,
            elapsed,
            rangeChecksum,
            height
        );

        // -------------------------------------
        // REMOVAL
        // -------------------------------------

        start = System.nanoTime();

        for (Game game : removals) {

            structure.remove(game);
        }

        elapsed = System.nanoTime() - start;

        int remaining = structure.size();

        if (remaining != size - removals.size()) {

            throw new AssertionError(
                implementation +
                ": incorrect removal count"
            );
        }

        // Verify removals outside the timed region.

        for (Game game : removals) {

            if (structure.contains(game)) {

                throw new AssertionError(
                    implementation +
                    ": removed game still present"
                );
            }
        }

        record(
            writer,
            implementation,
            "remove",
            "random",
            size,
            trial,
            removals.size(),
            elapsed,
            remaining,
            structure.height()
        );

        return new long[] {
            inserted,
            searchChecksum,
            rangeChecksum,
            remaining
        };
    }

    // =========================================
    // INPUT ORDER EXPERIMENT
    // =========================================

    private static void benchmarkInputOrder(
            int size, PrintWriter writer) {

        System.out.println();
        System.out.println("Dataset size: " + size);

        for (int trial = -WARMUPS;
                trial < TRIALS; trial++) {

            ArrayList<Game> randomGames =
                generateGames(
                    size, SEED + size + trial
                );

            ArrayList<Game> sortedGames =
                new ArrayList<>(randomGames);

            sortedGames.sort(Game.BY_RATING);

            String[] implementations = {
                "MyBST", "TreeSet"
            };

            for (String implementation :
                    implementations) {

                measureInputOrder(
                    implementation,
                    randomGames,
                    "random",
                    trial,
                    writer
                );

                measureInputOrder(
                    implementation,
                    sortedGames,
                    "sorted",
                    trial,
                    writer
                );
            }

            if (trial >= 0) {

                System.out.println(
                    "  Completed trial " +
                    (trial + 1) + "/" + TRIALS
                );
            }
        }
    }

    private static void measureInputOrder(
            String implementation,
            List<Game> games,
            String order,
            int trial,
            PrintWriter writer) {

        BenchmarkStructure structure =
            createStructure(implementation);

        long start = System.nanoTime();

        for (Game game : games) {

            structure.insert(game);
        }

        long elapsed = System.nanoTime() - start;

        if (structure.size() != games.size()) {

            throw new AssertionError(
                "Input order experiment: incorrect size"
            );
        }

        record(
            writer,
            implementation,
            "input_order_insert",
            order,
            games.size(),
            trial,
            games.size(),
            elapsed,
            structure.size(),
            structure.height()
        );
    }

    // =========================================
    // RESULTS AND VERIFICATION
    // =========================================

    private static void record(
            PrintWriter writer,
            String implementation,
            String operation,
            String order,
            int size,
            int trial,
            int operations,
            long elapsed,
            long checksum,
            int height) {

        // Negative trial numbers represent warmups.

        if (trial < 0) {
            return;
        }

        double average =
            (double) elapsed / operations;

        writer.println(
            implementation + "," +
            operation + "," +
            order + "," +
            size + "," +
            (trial + 1) + "," +
            operations + "," +
            elapsed + "," +
            average + "," +
            checksum + "," +
            height
        );
    }

    private static void verifyChecksums(
            long[] expected,
            long[] actual,
            String implementation) {

        for (int i = 0; i < expected.length; i++) {

            if (expected[i] != actual[i]) {

                throw new AssertionError(
                    implementation +
                    ": inconsistent benchmark results"
                );
            }
        }
    }

    // =========================================
    // STRUCTURE INTERFACE
    // =========================================

    private interface BenchmarkStructure {

        void insert(Game game);

        boolean contains(Game game);

        void remove(Game game);

        List<Game> rangeSearch(int min, int max);

        int size();

        int height();
    }

    private static BenchmarkStructure createStructure(
            String implementation) {

        switch (implementation) {

            case "MyBST":
                return new BSTAdapter();

            case "TreeSet":
                return new TreeSetAdapter();

            case "LinkedList":
                return new LinkedListAdapter();

            default:
                throw new IllegalArgumentException(
                    "Unknown implementation: " +
                    implementation
                );
        }
    }

    // =========================================
    // CUSTOM BST ADAPTER
    // =========================================

    private static class BSTAdapter
            implements BenchmarkStructure {

        private final MyBST tree = new MyBST();

        public void insert(Game game) {

            tree.insert(game);
        }

        public boolean contains(Game game) {

            return tree.contains(game);
        }

        public void remove(Game game) {

            tree.remove(game);
        }

        public List<Game> rangeSearch(
                int min, int max) {

            return tree.rangeSearch(min, max);
        }

        public int size() {

            return tree.size();
        }

        public int height() {

            return tree.height();
        }
    }

    // =========================================
    // JAVA TREESET ADAPTER
    // =========================================

    private static class TreeSetAdapter
            implements BenchmarkStructure {

        private final TreeSet<Game> tree =
            new TreeSet<>(Game.BY_RATING);

        public void insert(Game game) {

            tree.add(game);
        }

        public boolean contains(Game game) {

            return tree.contains(game);
        }

        public void remove(Game game) {

            tree.remove(game);
        }

        public List<Game> rangeSearch(
                int min, int max) {

            Game lowerBound = new Game(
                1,
                "Lower Bound",
                min,
                1,
                "Medium",
                "Action"
            );

            ArrayList<Game> results =
                new ArrayList<>();

            for (Game game :
                    tree.tailSet(lowerBound, true)) {

                if (game.getRating() > max) {

                    break;
                }

                results.add(game);
            }

            return results;
        }

        public int size() {

            return tree.size();
        }

        public int height() {

            // TreeSet does not expose its tree height.

            return -1;
        }
    }

    // =========================================
    // JAVA LINKEDLIST ADAPTER
    // =========================================

    private static class LinkedListAdapter
            implements BenchmarkStructure {

        private final LinkedList<Game> list =
            new LinkedList<>();

        public void insert(Game game) {

            if (!list.contains(game)) {

                list.add(game);
            }
        }

        public boolean contains(Game game) {

            return list.contains(game);
        }

        public void remove(Game game) {

            list.remove(game);
        }

        public List<Game> rangeSearch(
                int min, int max) {

            ArrayList<Game> results =
                new ArrayList<>();

            for (Game game : list) {

                if (game.getRating() >= min &&
                        game.getRating() <= max) {

                    results.add(game);
                }
            }

            // Match the sorted output of the trees.

            results.sort(Game.BY_RATING);

            return results;
        }

        public int size() {

            return list.size();
        }

        public int height() {

            // A linked list has no tree height.

            return -1;
        }
    }
}