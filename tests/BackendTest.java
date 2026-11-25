package tests;

import model.Game;
import model.Preferences;
import model.ScoredGame;
import service.BacklogManager;
import service.RecommendationEngine;

import java.util.ArrayList;

public class BackendTest {

    private static int passed = 0;

    public static void main(String[] args) {

        testBacklogManager();
        testCompletion();
        testRecommendations();
        testRecommendationLimit();
        testNoPreferences();
        testNoMatches();

        System.out.println();
        System.out.println("All " + passed + " backend tests passed.");
    }

    private static void testBacklogManager() {

        BacklogManager manager = new BacklogManager();

        Game a = new Game(1, "Game A", 90, 20, "Medium", "Action");
        Game b = new Game(2, "Game B", 80, 40, "Hard", "RPG");

        check(manager.isBacklogEmpty(), "Initially empty backlog");
        check(manager.addGame(a), "Add first game");
        check(manager.addGame(b), "Add second game");
        check(!manager.addGame(a), "Reject duplicate game");
        check(manager.getBacklogSize() == 2, "Correct backlog size");
        check(manager.containsGame(a), "Find existing game");

        check(manager.getBacklog().get(0).equals(b),
              "Backlog sorted by rating");

        check(manager.filterByRating(85, 100).size() == 1,
              "Filter by rating");

        check(manager.removeGame(a), "Remove existing game");
        check(!manager.containsGame(a), "Removed game no longer exists");
        check(!manager.removeGame(a), "Reject nonexistent removal");
        check(manager.getBacklogSize() == 1, "Size after removal");
    }

    private static void testCompletion() {

        BacklogManager manager = new BacklogManager();

        Game game = new Game(
            1, "Game A", 90, 20, "Medium", "Action"
        );

        manager.addGame(game);

        check(manager.completeGame(game, "Enjoyed it"),
              "Complete existing game");

        check(manager.isBacklogEmpty(),
              "Completed game removed from backlog");

        check(manager.getCompletedCount() == 1,
              "Completion history updated");

        check(manager.getCompletedGames().size() == 1,
              "Retrieve completion history");

        check(!manager.completeGame(game, ""),
              "Reject completing absent game");

        check(manager.isCompleted(game),
      "Recognize completed game");

        check(!manager.addGame(game),
      "Prevent completed game from reentering backlog");

        check(manager.isBacklogEmpty(),
      "Backlog remains empty after rejected addition");
    }

    private static void testRecommendations() {

        BacklogManager manager = new BacklogManager();
        RecommendationEngine engine = new RecommendationEngine();

        Game a = new Game(1, "Game A", 90, 20, "Medium", "Action");
        Game b = new Game(2, "Game B", 95, 20, "Hard", "Action");
        Game c = new Game(3, "Game C", 70, 60, "Hard", "RPG");

        manager.addGame(a);
        manager.addGame(b);
        manager.addGame(c);

        Preferences preferences =
            new Preferences(85, 30, "Medium", "Action");

        ArrayList<ScoredGame> results =
            engine.recommend(manager.getBacklog(), preferences);

        check(results.size() == 2, "Exclude zero-match games");
        check(results.get(0).getGame().equals(a),
              "Highest recommendation ranked first");
        check(results.get(0).getScore() == 4,
              "Calculate four matching preferences");
        check(results.get(1).getGame().equals(b),
              "Second recommendation ranked correctly");
        check(results.get(1).getScore() == 3,
              "Calculate three matching preferences");
        check(manager.getBacklogSize() == 3,
              "Recommendations preserve original backlog");
    }

    private static void testRecommendationLimit() {

        BacklogManager manager = new BacklogManager();
        RecommendationEngine engine = new RecommendationEngine();

        for (int i = 1; i <= 10; i++) {
            manager.addGame(new Game(
                i, "Game " + i, 80 + i,
                20, "Medium", "Action"
            ));
        }

        Preferences preferences =
            new Preferences(80, null, null, null);

        ArrayList<ScoredGame> results =
            engine.recommend(manager.getBacklog(), preferences);

        check(results.size() == 5, "Default top-five limit");
        check(results.get(0).getGame().getRating() == 90,
              "Rating breaks equal-score ties");

        check(engine.recommend(
            manager.getBacklog(), preferences, 3
        ).size() == 3, "Custom recommendation limit");

        check(engine.recommend(
            manager.getBacklog(), preferences, 0
        ).isEmpty(), "Zero recommendation limit");
    }

    private static void testNoPreferences() {

        BacklogManager manager = new BacklogManager();
        RecommendationEngine engine = new RecommendationEngine();

        manager.addGame(new Game(
            1, "Game A", 80, 20, "Medium", "Action"
        ));

        manager.addGame(new Game(
            2, "Game B", 95, 40, "Hard", "RPG"
        ));

        Preferences preferences =
            new Preferences(null, null, null, null);

        ArrayList<ScoredGame> results =
            engine.recommend(manager.getBacklog(), preferences);

        check(results.size() == 2,
              "Include games when no preferences are selected");

        check(results.get(0).getGame().getRating() == 95,
              "Default recommendations ordered by rating");
    }

    private static void testNoMatches() {

        BacklogManager manager = new BacklogManager();
        RecommendationEngine engine = new RecommendationEngine();

        manager.addGame(new Game(
            1, "Game A", 60, 100, "Hard", "RPG"
        ));

        Preferences preferences =
            new Preferences(90, 10, "Easy", "Action");

        check(engine.recommend(
            manager.getBacklog(), preferences
        ).isEmpty(), "No matching recommendations");

        check(engine.recommend(
            new ArrayList<Game>(), preferences
        ).isEmpty(), "Recommend from empty backlog");
    }

    private static void check(boolean condition, String name) {

        if (!condition) {
            throw new AssertionError("FAILED: " + name);
        }

        passed++;
        System.out.println("PASS: " + name);
    }
}