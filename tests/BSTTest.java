package tests;

import structures.MyBST;
import model.Game;
import service.BacklogManager;

import java.util.List;
import java.util.ArrayList;
import java.util.TreeSet;
import java.util.Random;

public class BSTTest {

    private static int passed = 0;

    public static void main(String[] args) {

        testEmptyTree();
        testInsertion();
        testContains();
        testInorder();
        testEqualRatings();
        testRemoval();
        testRootRemoval();
        testPredecessorWithChild();
        testRangeSearch();
        testHeight();
        testRandomizedComparison();
        testRemoveCompletion();

        System.out.println();
        System.out.println("All " + passed + " tests passed.");
    }

    private static Game game(int id, int rating) {
        return new Game(
            id,
            "Game " + id,
            rating,
            20,
            "Medium",
            "Action"
        );
    }

    private static MyBST createTree() {

        MyBST tree = new MyBST();

        tree.insert(game(1, 50));
        tree.insert(game(2, 30));
        tree.insert(game(3, 70));
        tree.insert(game(4, 20));
        tree.insert(game(5, 40));
        tree.insert(game(6, 60));
        tree.insert(game(7, 80));

        return tree;
    }

    private static List<Integer> ratings(List<Game> games) {

        ArrayList<Integer> result = new ArrayList<>();

        for (Game game : games) {
            result.add(game.getRating());
        }

        return result;
    }

    private static void testEmptyTree() {

        MyBST tree = new MyBST();

        check(tree.isEmpty(), "New tree is empty");
        check(tree.size() == 0, "Empty tree size");
        check(tree.height() == -1, "Empty tree height");
        check(!tree.contains(game(1, 50)),
              "Search empty tree");
        check(tree.inorder().isEmpty(),
              "Traverse empty tree");
        check(tree.rangeSearch(0, 100).isEmpty(),
              "Range search empty tree");

        tree.remove(game(1, 50));

        check(tree.size() == 0,
              "Remove from empty tree");
    }

    private static void testInsertion() {

        MyBST tree = new MyBST();

        tree.insert(game(1, 50));

        check(tree.size() == 1, "Insert root");
        check(!tree.isEmpty(), "Tree no longer empty");

        tree.insert(game(2, 30));
        tree.insert(game(3, 70));

        check(tree.size() == 3, "Insert left and right");

        tree.insert(game(2, 30));

        check(tree.size() == 3, "Reject duplicate");
    }

    private static void testContains() {

        MyBST tree = createTree();

        check(tree.contains(game(1, 50)),
              "Find root");
        check(tree.contains(game(4, 20)),
              "Find left leaf");
        check(tree.contains(game(7, 80)),
              "Find right leaf");
        check(!tree.contains(game(99, 55)),
              "Reject nonexistent game");
        check(!tree.contains(game(99, 50)),
              "Reject missing ID with existing rating");
    }

    private static void testInorder() {

        MyBST tree = createTree();

        check(ratings(tree.inorder()).equals(
            List.of(20, 30, 40, 50, 60, 70, 80)),
            "Inorder traversal is sorted");

        check(tree.inorder().size() == tree.size(),
              "Traversal contains every game");

        check(tree.size() == 7,
              "Traversal does not modify size");

        ArrayList<Game> result = tree.inorder();
        result.clear();

        check(tree.size() == 7 &&
              tree.inorder().size() == 7,
              "Returned list is independent of tree");
    }

    private static void testEqualRatings() {

        MyBST tree = new MyBST();

        Game a = game(5, 90);
        Game b = game(2, 90);
        Game c = game(8, 90);

        tree.insert(a);
        tree.insert(b);
        tree.insert(c);

        check(tree.size() == 3,
              "Allow games with identical ratings");

        check(tree.inorder().equals(List.of(b, a, c)),
              "Equal ratings ordered by ID");

        check(tree.contains(b), "Find lower ID");
        check(tree.contains(c), "Find higher ID");

        tree.insert(a);

        check(tree.size() == 3,
              "Reject identical game");

        tree.remove(c);

        check(!tree.contains(c),
              "Remove correct equally rated game");

        check(tree.contains(a) && tree.contains(b),
              "Preserve other equally rated games");

        check(tree.size() == 2,
              "Correct size after equal-rating removal");

        tree.remove(a);

        check(tree.inorder().equals(List.of(b)),
              "Remove equal-rating root");
    }

    private static void testRemoval() {

        MyBST tree = createTree();

        tree.remove(game(4, 20));

        check(!tree.contains(game(4, 20)),
              "Remove leaf");

        check(tree.size() == 6,
              "Size after leaf removal");

        tree.remove(game(2, 30));

        check(!tree.contains(game(2, 30)),
              "Remove node with one child");

        check(tree.contains(game(5, 40)),
              "Preserve remaining child");

        tree.remove(game(1, 50));

        check(!tree.contains(game(1, 50)),
              "Remove node with two children");

        check(ratings(tree.inorder()).equals(
            List.of(40, 60, 70, 80)),
            "Ordering preserved after deletion");

        check(tree.size() == 4,
              "Size after multiple removals");

        tree.remove(game(99, 50));

        check(tree.size() == 4,
              "Missing removal leaves size unchanged");

        for (Game game : tree.inorder()) {
            tree.remove(game);
        }

        check(tree.isEmpty(),
              "Remove all games");

        check(tree.size() == 0,
              "Size after removing all games");

        check(tree.height() == -1,
              "Height after removing all games");

        check(tree.inorder().isEmpty(),
              "Traversal after removing all games");

        tree.insert(game(100, 90));

        check(tree.size() == 1,
              "Reuse emptied tree");
    }

    private static void testRootRemoval() {

        MyBST tree = new MyBST();

        tree.insert(game(1, 50));
        tree.insert(game(2, 30));

        tree.remove(game(1, 50));

        check(tree.inorder().equals(
            List.of(game(2, 30))),
            "Replace root with left child");

        tree.remove(game(2, 30));

        check(tree.isEmpty() &&
              tree.inorder().isEmpty() &&
              tree.height() == -1,
              "Remove only remaining root");

        tree.insert(game(1, 50));
        tree.insert(game(3, 70));

        tree.remove(game(1, 50));

        check(tree.inorder().equals(
            List.of(game(3, 70))),
            "Replace root with right child");
    }

    private static void testPredecessorWithChild() {

        MyBST tree = new MyBST();

        tree.insert(game(1, 50));
        tree.insert(game(2, 30));
        tree.insert(game(3, 70));
        tree.insert(game(4, 40));
        tree.insert(game(5, 35));

        tree.remove(game(1, 50));

        check(ratings(tree.inorder()).equals(
            List.of(30, 35, 40, 70)),
            "Preserve predecessor's left child");

        check(tree.size() == 4,
              "Two-child deletion decrements size once");
    }

    private static void testRangeSearch() {

        MyBST tree = createTree();

        check(ratings(tree.rangeSearch(30, 60)).equals(
            List.of(30, 40, 50, 60)),
            "Inclusive range search");

        check(ratings(tree.rangeSearch(50, 50)).equals(
            List.of(50)),
            "Identical range boundaries");

        check(tree.rangeSearch(81, 100).isEmpty(),
              "Range with no matching games");

        check(tree.rangeSearch(0, 100).equals(
            tree.inorder()),
            "Range containing entire tree");

        check(ratings(tree.rangeSearch(31, 59)).equals(
            List.of(40, 50)),
            "Bounds not present in tree");

        MyBST duplicates = new MyBST();

        Game a = game(5, 90);
        Game b = game(2, 90);
        Game c = game(8, 90);

        duplicates.insert(a);
        duplicates.insert(b);
        duplicates.insert(c);

        check(duplicates.rangeSearch(90, 90).equals(
            List.of(b, a, c)),
            "Include all games sharing boundary rating");
    }

    private static void testHeight() {

        MyBST tree = new MyBST();

        check(tree.height() == -1, "Empty height");

        tree.insert(game(1, 50));

        check(tree.height() == 0, "Single-node height");

        check(createTree().height() == 2,
              "Balanced seven-node height");

        MyBST sorted = new MyBST();

        for (int i = 1; i <= 10; i++) {
            sorted.insert(game(i, i));
        }

        check(sorted.height() == 9,
              "Unbalanced tree height");
    }

    private static void testRandomizedComparison() {

        MyBST tree = new MyBST();

        TreeSet<Game> reference =
            new TreeSet<>(Game.BY_RATING);

        Random random = new Random(42);

        ArrayList<Game> dataset = new ArrayList<>();

        for (int i = 1; i <= 1000; i++) {
            dataset.add(game(i, random.nextInt(101)));
        }

        // Perform randomized insertions and removals.

        for (int i = 0; i < 5000; i++) {

            Game game = dataset.get(
                random.nextInt(dataset.size())
            );

            if (random.nextBoolean()) {
                tree.insert(game);
                reference.add(game);
            } else {
                tree.remove(game);
                reference.remove(game);
            }

            if (tree.size() != reference.size()) {
                throw new AssertionError(
                    "Size mismatch at operation " + i
                );
            }

            if (tree.contains(game) !=
                    reference.contains(game)) {
                throw new AssertionError(
                    "Contains mismatch at operation " + i
                );
            }

            if (!tree.inorder().equals(
                    new ArrayList<>(reference))) {
                throw new AssertionError(
                    "Ordering mismatch at operation " + i
                );
            }
        }

        check(true,
              "Match TreeSet across 5000 randomized operations");

        // Compare randomized range searches.

        for (int i = 0; i < 100; i++) {

            int a = random.nextInt(101);
            int b = random.nextInt(101);

            int min = Math.min(a, b);
            int max = Math.max(a, b);

            ArrayList<Game> expected = new ArrayList<>();

            for (Game game : reference) {
                if (game.getRating() >= min &&
                    game.getRating() <= max) {
                    expected.add(game);
                }
            }

            if (!tree.rangeSearch(min, max).equals(expected)) {
                throw new AssertionError(
                    "Range search mismatch: " + min + "-" + max
                );
            }
        }

        check(true,
              "Match reference across 100 random ranges");
    }

    private static void testRemoveCompletion() {

    BacklogManager manager = new BacklogManager();

    Game game = new Game(
        1, "Game A", 90, 20, "Medium", "Action"
    );

    manager.addGame(game);
    manager.completeGame(game, "Completed.");

    check(manager.isCompleted(game),
          "Game appears in completion history");

    check(!manager.addGame(game),
          "Completed game cannot be added");

    check(manager.removeCompletionRecord(
        manager.getCompletedGames().get(0)),
        "Remove completion record");

    check(manager.getCompletedCount() == 0,
          "Completion count decreases");

    check(!manager.isCompleted(game),
          "Game no longer marked completed");

    check(manager.isBacklogEmpty(),
          "Removal does not automatically restore backlog");

    check(manager.addGame(game),
          "Previously completed game can be added again");

    check(!manager.removeCompletionRecord(null),
          "Reject null completion removal");
}

    private static void check(boolean condition, String name) {

        if (!condition) {
            throw new AssertionError("FAILED: " + name);
        }

        passed++;
        System.out.println("PASS: " + name);
    }
}
