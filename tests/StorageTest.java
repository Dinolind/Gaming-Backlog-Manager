package tests;

import model.Game;
import model.CompletionRecord;

import service.GameCatalog;
import service.BacklogManager;
import service.StorageManager;

import java.nio.file.Files;
import java.nio.file.Path;

import java.time.LocalDate;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class StorageTest {

    private static int passed = 0;

    public static void main(String[] args)
            throws Exception {

        Path directory =
            Files.createTempDirectory("archivist-test-");

        try {

            GameCatalog catalog = new GameCatalog(
                Path.of("data", "games.csv")
            );

            StorageManager storage =
                new StorageManager(directory);

            ArrayList<Game> games = new ArrayList<>();

            for (Game game : catalog.getAllGames()) {
                games.add(game);
            }

            if (games.size() < 3) {

                throw new AssertionError(
                    "Storage tests require at least three games."
                );
            }

            Game a = games.get(0);
            Game b = games.get(1);
            Game c = games.get(2);

            // Test loading without existing save files.

            BacklogManager manager = storage.load(catalog);

            check(manager.isBacklogEmpty(),
                  "Missing save files produce empty backlog");

            check(manager.getCompletedCount() == 0,
                  "Missing save files produce empty history");

            // Populate the collection.

            manager.addGame(a);
            manager.addGame(b);
            manager.addGame(c);

            String notes =
                "Excellent game, especially the ending.\n" +
                "My rating: \"Amazing\".\n" +
                "Would play again.";

            manager.completeGame(c, notes);

            LocalDate originalDate =
                LocalDate.of(2025, 1, 15);

            manager.addCompletionRecord(
                new CompletionRecord(
                    c,
                    originalDate,
                    ""
                )
            );

            List<Game> expectedBacklog =
                manager.getBacklog();

            // Save the collection.

            storage.save(manager);

            check(Files.exists(
                directory.resolve("backlog.csv")),
                "Backlog file created");

            check(Files.exists(
                directory.resolve("completed.csv")),
                "Completed file created");

            // Restore the collection.

            BacklogManager restored =
                storage.load(catalog);

            check(restored.getBacklogSize() == 2,
                  "Restore correct backlog size");

            check(restored.containsGame(a),
                  "Restore first active game");

            check(restored.containsGame(b),
                  "Restore second active game");

            check(!restored.containsGame(c),
                  "Completed game remains outside backlog");

            check(restored.getBacklog().equals(
                expectedBacklog),
                "Preserve sorted backlog ordering");

            check(restored.getCompletedCount() == 2,
                  "Restore completion history");

            CompletionRecord record =
                restored.getCompletedGames().get(0);

            check(record.getGame().equals(c),
                  "Restore completed game");

            check(record.getNotes().equals(notes),
                  "Preserve multiline notes with commas and quotes");

            check(record.getCompletionDate().equals(
                manager.getCompletedGames()
                    .get(0).getCompletionDate()),
                "Preserve completion date");

            CompletionRecord historicalRecord =
                restored.getCompletedGames().get(1);

            check(historicalRecord.getCompletionDate()
                    .equals(originalDate),
                  "Preserve historical completion date");

            check(historicalRecord.getNotes().isEmpty(),
                  "Preserve empty completion notes");

            // Modify and save again.

            restored.removeGame(a);

            storage.save(restored);

            BacklogManager updated =
                storage.load(catalog);

            check(updated.getBacklogSize() == 1,
                  "Overwrite previous backlog save");

            check(!updated.containsGame(a),
                  "Removed game remains removed");

            check(updated.containsGame(b),
                  "Preserve remaining game");

            check(updated.getCompletedCount() == 2,
                  "Preserve completion history after update");

            // Save and reload an empty collection.

            storage.save(new BacklogManager());

            BacklogManager empty =
                storage.load(catalog);

            check(empty.isBacklogEmpty(),
                  "Save and restore empty backlog");

            check(empty.getCompletedCount() == 0,
                  "Save and restore empty history");

            System.out.println();

            System.out.println(
                "All " + passed +
                " storage tests passed."
            );

        } finally {

            // Remove temporary test files.

            try (Stream<Path> paths =
                    Files.walk(directory)) {

                for (Path path : paths
                        .sorted(Comparator.reverseOrder())
                        .toList()) {

                    Files.deleteIfExists(path);
                }
            }
        }
    }

    private static void check(
            boolean condition, String name) {

        if (!condition) {

            throw new AssertionError(
                "FAILED: " + name
            );
        }

        passed++;

        System.out.println("PASS: " + name);
    }
}