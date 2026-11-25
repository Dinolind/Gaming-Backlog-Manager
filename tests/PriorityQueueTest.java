package tests;

import structures.MyPriorityQueue;
import model.Game;
import model.ScoredGame;

import java.util.PriorityQueue;
import java.util.Random;
import java.util.ArrayList;

public class PriorityQueueTest {

    private static int passed = 0;

    public static void main(String[] args) {

        testEmptyQueue();
        testInsertion();
        testScorePriority();
        testRatingPriority();
        testIdPriority();
        testPeek();
        testPoll();
        testDuplicates();
        testResize();
        testNullInput();
        testReuse();
        testRandomizedComparison();

        System.out.println();
        System.out.println("All " + passed + " tests passed.");
    }

    private static ScoredGame game(int id, int rating, int score) {

        Game game = new Game(
            id,
            "Game " + id,
            rating,
            20,
            "Medium",
            "Action"
        );

        return new ScoredGame(game, score);
    }

    private static void testEmptyQueue() {

        MyPriorityQueue queue = new MyPriorityQueue();

        check(queue.isEmpty(), "New queue is empty");
        check(queue.size() == 0, "Initial size is zero");
        check(queue.peek() == null, "Peek empty queue");
        check(queue.poll() == null, "Poll empty queue");
        check(queue.size() == 0, "Empty poll preserves size");
    }

    private static void testInsertion() {

        MyPriorityQueue queue = new MyPriorityQueue();

        ScoredGame a = game(1, 80, 2);
        ScoredGame b = game(2, 80, 4);
        ScoredGame c = game(3, 80, 1);
        ScoredGame d = game(4, 80, 3);

        queue.offer(a);

        check(queue.size() == 1, "Insert first game");
        check(!queue.isEmpty(), "Queue no longer empty");
        check(queue.peek() == a, "First game stored correctly");

        queue.offer(b);

        check(queue.peek() == b, "Insert highest priority");

        queue.offer(c);

        check(queue.peek() == b, "Insert lowest priority");

        queue.offer(d);

        check(queue.size() == 4, "Insert middle priority");

        check(queue.poll() == b &&
              queue.poll() == d &&
              queue.poll() == a &&
              queue.poll() == c,
              "Insertion preserves priority ordering");
    }

    private static void testScorePriority() {

        MyPriorityQueue queue = new MyPriorityQueue();

        ScoredGame a = game(1, 100, 1);
        ScoredGame b = game(2, 60, 4);
        ScoredGame c = game(3, 90, 2);

        queue.offer(a);
        queue.offer(b);
        queue.offer(c);

        check(queue.poll() == b, "Highest score comes first");
        check(queue.poll() == c, "Second-highest score");
        check(queue.poll() == a, "Rating does not override score");
    }

    private static void testRatingPriority() {

        MyPriorityQueue queue = new MyPriorityQueue();

        ScoredGame a = game(1, 80, 3);
        ScoredGame b = game(2, 95, 3);
        ScoredGame c = game(3, 90, 3);

        queue.offer(a);
        queue.offer(b);
        queue.offer(c);

        check(queue.poll() == b, "Higher rating wins score tie");
        check(queue.poll() == c, "Second-highest rating");
        check(queue.poll() == a, "Lowest rating comes last");
    }

    private static void testIdPriority() {

        MyPriorityQueue queue = new MyPriorityQueue();

        ScoredGame a = game(10, 90, 4);
        ScoredGame b = game(2, 90, 4);
        ScoredGame c = game(5, 90, 4);

        queue.offer(a);
        queue.offer(b);
        queue.offer(c);

        check(queue.poll() == b, "Lowest ID wins complete tie");
        check(queue.poll() == c, "Second-lowest ID");
        check(queue.poll() == a, "Highest ID comes last");
    }

    private static void testPeek() {

        MyPriorityQueue queue = new MyPriorityQueue();

        ScoredGame a = game(1, 80, 2);
        ScoredGame b = game(2, 90, 4);

        queue.offer(a);
        queue.offer(b);

        check(queue.peek() == b, "Peek returns highest priority");
        check(queue.size() == 2, "Peek preserves size");
        check(queue.peek() == b, "Repeated peek returns same game");
        check(queue.poll() == b, "Peek does not remove game");
    }

    private static void testPoll() {

        MyPriorityQueue queue = new MyPriorityQueue();

        ScoredGame a = game(1, 80, 1);
        ScoredGame b = game(2, 80, 2);
        ScoredGame c = game(3, 80, 3);

        queue.offer(a);
        queue.offer(b);
        queue.offer(c);

        check(queue.poll() == c, "Poll highest priority");
        check(queue.size() == 2, "Poll decrements size");
        check(queue.peek() == b, "Next game becomes highest priority");
        check(queue.poll() == b, "Poll second game");
        check(queue.poll() == a, "Poll final game");
        check(queue.isEmpty(), "Queue empty after all removals");
        check(queue.poll() == null, "Poll exhausted queue");
    }

    private static void testDuplicates() {

        MyPriorityQueue queue = new MyPriorityQueue();

        ScoredGame a = game(1, 90, 4);

        queue.offer(a);
        queue.offer(a);
        queue.offer(a);

        check(queue.size() == 3, "Duplicate entries allowed");
        check(queue.poll() == a, "Remove first duplicate");
        check(queue.poll() == a, "Remove second duplicate");
        check(queue.poll() == a, "Remove third duplicate");
        check(queue.isEmpty(), "All duplicates removed");
    }

    private static void testResize() {

        MyPriorityQueue queue = new MyPriorityQueue();

        for (int i = 1; i <= 10; i++) {
            queue.offer(game(i, 90, 3));
        }

        check(queue.size() == 10, "Fill initial capacity");

        queue.offer(game(11, 90, 3));

        check(queue.size() == 11, "Resize beyond initial capacity");

        for (int i = 12; i <= 1000; i++) {
            queue.offer(game(i, 90, 3));
        }

        check(queue.size() == 1000, "Multiple successful resizes");

        for (int i = 1; i <= 1000; i++) {

            ScoredGame result = queue.poll();

            if (result == null || result.getGame().getId() != i) {
                throw new AssertionError(
                    "Incorrect ordering after resize at ID " + i
                );
            }
        }

        check(true, "Preserve all 1000 elements and their ordering");
        check(queue.isEmpty(), "Queue empty after resize test");
    }

    private static void testNullInput() {

        MyPriorityQueue queue = new MyPriorityQueue();

        queue.offer(null);

        check(queue.isEmpty(), "Reject null input");

        queue.offer(game(1, 90, 4));
        queue.offer(null);

        check(queue.size() == 1, "Null input preserves existing queue");
    }

    private static void testReuse() {

        MyPriorityQueue queue = new MyPriorityQueue();

        queue.offer(game(1, 80, 2));
        queue.poll();

        ScoredGame a = game(2, 90, 4);

        queue.offer(a);

        check(queue.size() == 1, "Reuse emptied queue");
        check(queue.poll() == a, "Retrieve newly inserted game");
        check(queue.isEmpty(), "Reused queue becomes empty");
    }

    private static boolean samePriority(ScoredGame a, ScoredGame b) {

        if (a == null || b == null) {
            return a == b;
        }

        return a.getScore() == b.getScore() &&
               a.getGame().getRating() == b.getGame().getRating() &&
               a.getGame().getId() == b.getGame().getId();
    }

    private static void testRandomizedComparison() {

        MyPriorityQueue custom = new MyPriorityQueue();

        PriorityQueue<ScoredGame> reference =
            new PriorityQueue<>(ScoredGame.BY_PRIORITY.reversed());

        Random random = new Random(42);

        ArrayList<ScoredGame> dataset = new ArrayList<>();

        for (int i = 1; i <= 1000; i++) {
            dataset.add(game(
                i,
                random.nextInt(101),
                random.nextInt(5)
            ));
        }

        // Randomized insertions, peeks, and removals.

        for (int i = 0; i < 10000; i++) {

            int operation = random.nextInt(4);

            if (operation <= 1) {

                ScoredGame game = dataset.get(
                    random.nextInt(dataset.size())
                );

                custom.offer(game);
                reference.offer(game);

            } else if (operation == 2) {

                if (!samePriority(custom.poll(), reference.poll())) {
                    throw new AssertionError(
                        "Poll mismatch at operation " + i
                    );
                }

            } else {

                if (!samePriority(custom.peek(), reference.peek())) {
                    throw new AssertionError(
                        "Peek mismatch at operation " + i
                    );
                }
            }

            if (custom.size() != reference.size()) {
                throw new AssertionError(
                    "Size mismatch at operation " + i
                );
            }

            if (custom.isEmpty() != reference.isEmpty()) {
                throw new AssertionError(
                    "Empty status mismatch at operation " + i
                );
            }

            if (!samePriority(custom.peek(), reference.peek())) {
                throw new AssertionError(
                    "Highest priority mismatch at operation " + i
                );
            }
        }

        check(true,
            "Match Java PriorityQueue across 10000 random operations");

        while (!reference.isEmpty()) {

            if (!samePriority(custom.poll(), reference.poll())) {
                throw new AssertionError(
                    "Mismatch while draining queues"
                );
            }
        }

        check(true, "Match complete remaining removal sequence");
        check(custom.isEmpty(), "Custom queue completely drained");
        check(custom.size() == 0, "Final size is zero");
    }

    private static void check(boolean condition, String name) {

        if (!condition) {
            throw new AssertionError("FAILED: " + name);
        }

        passed++;
        System.out.println("PASS: " + name);
    }
}
