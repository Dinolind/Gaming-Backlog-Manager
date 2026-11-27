package tests;

import model.Game;
import model.ScoredGame;
import model.Preferences;
import model.CompletionRecord;
import service.GameCatalog;

import java.nio.file.Path;
import java.time.LocalDate;

public class ModelTest {

    private static int passed = 0;

    public static void main(String[] args) throws Exception {

        GameCatalog catalog =
            new GameCatalog(Path.of("data", "games.csv"));

        check(catalog.size() == 250,
              "Catalog contains 250 games");

        Game eldenRing = catalog.getGameById(1);
        Game hades = catalog.getGameById(6);
        Game baldursGate = catalog.getGameById(2);

        check(eldenRing != null,
              "Retrieve Elden Ring by ID");

        check(eldenRing.getRating() == 96,
              "Correct game rating");

        check(catalog.getGameById(999) == null,
              "Nonexistent game returns null");

        check(Game.BY_RATING.compare(hades, eldenRing) < 0,
              "Compare games by rating");

        check(Game.BY_RATING.compare(
                  eldenRing, baldursGate) < 0,
              "Equal ratings resolved by ID");

        Preferences preferences = new Preferences(
            90,
            30,
            "Hard",
            "Action"
        );

        check(preferences.countActivePreferences() == 4,
              "Count active preferences");

        check(preferences.calculateScore(hades) == 4,
              "Hades matches all four preferences");

        check(preferences.calculateScore(eldenRing) == 2,
              "Elden Ring matches two preferences");

        ScoredGame scoredHades = new ScoredGame(hades, 4);
        ScoredGame scoredEldenRing =
            new ScoredGame(eldenRing, 2);

        check(ScoredGame.BY_PRIORITY.compare(
                  scoredHades, scoredEldenRing) > 0,
              "Higher recommendation score has priority");

        Preferences emptyPreferences =
            new Preferences(null, null, null, null);

        check(emptyPreferences.countActivePreferences() == 0,
              "Handle inactive preferences");

        check(emptyPreferences.calculateScore(hades) == 0,
              "No selected preferences produces zero score");

        CompletionRecord record = new CompletionRecord(
            hades,
            LocalDate.now(),
            "Great game!"
        );

        check(record.getGame().equals(hades),
              "Completion record stores correct game");

        check(record.getNotes().equals("Great game!"),
              "Completion record stores notes");

        boolean invalidRejected = false;

        try {
            new Game(1000, "Invalid Game", 110,
                     10, "Easy", "Action");
        } catch (IllegalArgumentException e) {
            invalidRejected = true;
        }

        check(invalidRejected, "Reject invalid game rating");

        System.out.println();
        System.out.println("All " + passed + " tests passed.");
    }

    private static void check(boolean condition, String name) {

        if (!condition) {
            throw new AssertionError("FAILED: " + name);
        }

        passed++;
        System.out.println("PASS: " + name);
    }
}