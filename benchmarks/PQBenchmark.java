package benchmarks;

import model.Game;
import model.ScoredGame;
import structures.MyPriorityQueue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.PriorityQueue;
import java.util.Collections;

import java.io.PrintWriter;

import java.nio.file.Files;
import java.nio.file.Path;

public class PQBenchmark {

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
    250,
    500,
    750,
    1000,
    1250,
    1500,
    1750,
    2000,
    2250,
    2500,
    2750,
    3000,
    3500,
    4000,
    4500,
    5000,
    6500,
    8000,
    10000
};

    private static final int TRIALS = 5;
    private static final int WARMUPS = 2;

private static final int CUSTOM_LIMIT = 100000;
    private static final int PEEK_COUNT = 100000;
    private static final int TOP_COUNT = 5;

    private static final int SEED = 42;

    private static volatile long blackhole;

    // =========================================
    // MAIN
    // =========================================

    public static void main(String[] args)
            throws Exception {

        Files.createDirectories(Path.of("results"));

        Path output = Path.of(
            "results", "pq_results.csv"
        );

        try (PrintWriter writer = new PrintWriter(
                Files.newBufferedWriter(output))) {

            writer.println(
                "implementation,operation,input_order," +
                "size,trial,operations,elapsed_ns," +
                "ns_per_operation,checksum"
            );

            System.out.println("PRIORITY QUEUE BENCHMARK");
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
    // DATA GENERATION
    // =========================================

    private static ArrayList<ScoredGame> generateGames(
            int size, long seed) {

        Random random = new Random(seed);

        ArrayList<ScoredGame> games =
            new ArrayList<>();

        for (int i = 0; i < size; i++) {

            Game game = new Game(
                i + 1,
                "Game " + (i + 1),
                random.nextInt(101),
                1 + random.nextInt(100),
                "Medium",
                "Action"
            );

            int score = random.nextInt(5);

            games.add(new ScoredGame(game, score));
        }

        Collections.shuffle(games, random);

        return games;
    }

    private static ArrayList<ScoredGame> expectedOrder(
            List<ScoredGame> games) {

        ArrayList<ScoredGame> expected =
            new ArrayList<>(games);

        expected.sort(
            ScoredGame.BY_PRIORITY.reversed()
        );

        return expected;
    }

    // =========================================
    // GENERAL BENCHMARK
    // =========================================

    private static void benchmarkSize(
            int size, PrintWriter writer) {

        System.out.println();
        System.out.println("Dataset size: " + size);

        String[] implementations;

        if (size <= CUSTOM_LIMIT) {

            implementations = new String[] {
                "MyPriorityQueue",
                "PriorityQueue"
            };

        } else {

            implementations = new String[] {
                "PriorityQueue"
            };

            System.out.println(
                "MyPriorityQueue skipped above " +
                CUSTOM_LIMIT
            );
        }

        for (int trial = -WARMUPS;
                trial < TRIALS; trial++) {

            ArrayList<ScoredGame> games =
                generateGames(
                    size,
                    SEED + size + trial
                );

            ArrayList<ScoredGame> expected =
                expectedOrder(games);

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

                runTrial(
                    implementation,
                    games,
                    expected,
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

    // =========================================
    // INDIVIDUAL TRIAL
    // =========================================

    private static void runTrial(
            String implementation,
            List<ScoredGame> games,
            List<ScoredGame> expected,
            int trial,
            PrintWriter writer) {

        int size = games.size();

        BenchmarkQueue queue =
            createQueue(implementation);

        long start;
        long elapsed;

        // -------------------------------------
        // OFFER
        // -------------------------------------

        start = System.nanoTime();

        for (ScoredGame game : games) {

            queue.offer(game);
        }

        elapsed = System.nanoTime() - start;

        if (queue.size() != size) {

            throw new AssertionError(
                implementation +
                ": incorrect queue size"
            );
        }

        verifyGame(
            expected.get(0),
            queue.peek(),
            implementation
        );

        record(
            writer,
            implementation,
            "offer",
            "random",
            size,
            trial,
            size,
            elapsed,
            queue.size()
        );

        // -------------------------------------
        // PEEK
        // -------------------------------------

        long peekChecksum = 0;

        start = System.nanoTime();

        for (int i = 0; i < PEEK_COUNT; i++) {

            ScoredGame result = queue.peek();

            peekChecksum +=
                result.getGame().getId();
        }

        elapsed = System.nanoTime() - start;

        blackhole = peekChecksum;

        long expectedPeekChecksum =
            (long) expected.get(0).getGame().getId()
                * PEEK_COUNT;

        if (peekChecksum != expectedPeekChecksum) {

            throw new AssertionError(
                implementation +
                ": incorrect peek result"
            );
        }

        if (queue.size() != size) {

            throw new AssertionError(
                implementation +
                ": peek changed queue size"
            );
        }

        record(
            writer,
            implementation,
            "peek",
            "random",
            size,
            trial,
            PEEK_COUNT,
            elapsed,
            peekChecksum
        );

        // -------------------------------------
        // POLL
        // -------------------------------------

        ScoredGame[] removed =
            new ScoredGame[size];

        start = System.nanoTime();

        for (int i = 0; i < size; i++) {

            removed[i] = queue.poll();
        }

        elapsed = System.nanoTime() - start;

        long pollChecksum = 0;

        // Verify every returned game outside
        // the timed region.

        for (int i = 0; i < size; i++) {

            verifyGame(
                expected.get(i),
                removed[i],
                implementation
            );

            pollChecksum +=
                removed[i].getGame().getId();
        }

        blackhole = pollChecksum;

        if (queue.size() != 0) {

            throw new AssertionError(
                implementation +
                ": queue not empty after polling"
            );
        }

        record(
            writer,
            implementation,
            "poll",
            "random",
            size,
            trial,
            size,
            elapsed,
            pollChecksum
        );

        // -------------------------------------
        // TOP FIVE RECOMMENDATIONS
        // -------------------------------------

        BenchmarkQueue recommendationQueue =
            createQueue(implementation);

        int count = Math.min(TOP_COUNT, size);

        ScoredGame[] recommendations =
            new ScoredGame[count];

        start = System.nanoTime();

        for (ScoredGame game : games) {

            recommendationQueue.offer(game);
        }

        for (int i = 0; i < count; i++) {

            recommendations[i] =
                recommendationQueue.poll();
        }

        elapsed = System.nanoTime() - start;

        long recommendationChecksum = 0;

        for (int i = 0; i < count; i++) {

            verifyGame(
                expected.get(i),
                recommendations[i],
                implementation
            );

            recommendationChecksum +=
                recommendations[i].getGame().getId();
        }

        blackhole = recommendationChecksum;

        record(
            writer,
            implementation,
            "top_five",
            "random",
            size,
            trial,
            1,
            elapsed,
            recommendationChecksum
        );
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

            ArrayList<ScoredGame> randomGames =
                generateGames(
                    size,
                    SEED + size + trial
                );

            ArrayList<ScoredGame> ascending =
                new ArrayList<>(randomGames);

            ascending.sort(
                ScoredGame.BY_PRIORITY
            );

            ArrayList<ScoredGame> descending =
                new ArrayList<>(ascending);

            Collections.reverse(descending);

            String[] implementations = {
                "MyPriorityQueue",
                "PriorityQueue"
            };

            int offset = Math.floorMod(trial, 2);

            for (int i = 0; i < 2; i++) {

                String implementation =
                    implementations[(i + offset) % 2];

                measureInputOrder(
                    implementation,
                    randomGames,
                    descending.get(0),
                    "random",
                    trial,
                    writer
                );

                measureInputOrder(
                    implementation,
                    ascending,
                    descending.get(0),
                    "ascending",
                    trial,
                    writer
                );

                measureInputOrder(
                    implementation,
                    descending,
                    descending.get(0),
                    "descending",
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
            List<ScoredGame> games,
            ScoredGame expectedFirst,
            String order,
            int trial,
            PrintWriter writer) {

        BenchmarkQueue queue =
            createQueue(implementation);

        long start = System.nanoTime();

        for (ScoredGame game : games) {

            queue.offer(game);
        }

        long elapsed = System.nanoTime() - start;

        if (queue.size() != games.size()) {

            throw new AssertionError(
                implementation +
                ": incorrect input-order queue size"
            );
        }

        verifyGame(
            expectedFirst,
            queue.peek(),
            implementation
        );

        record(
            writer,
            implementation,
            "input_order_offer",
            order,
            games.size(),
            trial,
            games.size(),
            elapsed,
            queue.size()
        );
    }

    // =========================================
    // CORRECTNESS VERIFICATION
    // =========================================

    private static void verifyGame(
            ScoredGame expected,
            ScoredGame actual,
            String implementation) {

        if (actual == null ||
                expected.getGame().getId() !=
                    actual.getGame().getId() ||
                expected.getScore() !=
                    actual.getScore()) {

            throw new AssertionError(
                implementation +
                ": incorrect priority ordering"
            );
        }
    }

    // =========================================
    // CSV OUTPUT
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
            long checksum) {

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
            checksum
        );
    }

    // =========================================
    // BENCHMARK INTERFACE
    // =========================================

    private interface BenchmarkQueue {

        void offer(ScoredGame game);

        ScoredGame poll();

        ScoredGame peek();

        int size();
    }

    private static BenchmarkQueue createQueue(
            String implementation) {

        switch (implementation) {

            case "MyPriorityQueue":
                return new CustomQueueAdapter();

            case "PriorityQueue":
                return new JavaQueueAdapter();

            default:
                throw new IllegalArgumentException(
                    "Unknown implementation: " +
                    implementation
                );
        }
    }

    // =========================================
    // CUSTOM PRIORITY QUEUE ADAPTER
    // =========================================

    private static class CustomQueueAdapter
            implements BenchmarkQueue {

        private final MyPriorityQueue queue =
            new MyPriorityQueue();

        public void offer(ScoredGame game) {

            queue.offer(game);
        }

        public ScoredGame poll() {

            return queue.poll();
        }

        public ScoredGame peek() {

            return queue.peek();
        }

        public int size() {

            return queue.size();
        }
    }

    // =========================================
    // JAVA PRIORITY QUEUE ADAPTER
    // =========================================

    private static class JavaQueueAdapter
            implements BenchmarkQueue {

        private final PriorityQueue<ScoredGame> queue =
            new PriorityQueue<>(
                ScoredGame.BY_PRIORITY.reversed()
            );

        public void offer(ScoredGame game) {

            queue.offer(game);
        }

        public ScoredGame poll() {

            return queue.poll();
        }

        public ScoredGame peek() {

            return queue.peek();
        }

        public int size() {

            return queue.size();
        }
    }
}