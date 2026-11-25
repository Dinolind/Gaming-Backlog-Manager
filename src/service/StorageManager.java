package service;

import model.Game;
import model.CompletionRecord;

import java.io.IOException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;

import java.time.LocalDate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class StorageManager {

    private final Path dataDirectory;
    private final Path backlogFile;
    private final Path completedFile;

    public StorageManager(Path dataDirectory) {

        this.dataDirectory = dataDirectory;

        this.backlogFile =
            dataDirectory.resolve("backlog.csv");

        this.completedFile =
            dataDirectory.resolve("completed.csv");
    }

    // =========================================
    // SAVE APPLICATION DATA
    // =========================================

    public void save(BacklogManager manager)
            throws IOException {

        Files.createDirectories(dataDirectory);

        saveBacklog(manager);
        saveCompleted(manager);
    }

    private void saveBacklog(BacklogManager manager)
            throws IOException {

        StringBuilder content = new StringBuilder();

        content.append("game_id\n");

        for (Game game : manager.getBacklog()) {

            content.append(game.getId())
                   .append("\n");
        }

        writeFile(backlogFile, content.toString());
    }

    private void saveCompleted(BacklogManager manager)
            throws IOException {

        StringBuilder content = new StringBuilder();

        content.append(
            "game_id,completion_date,notes\n"
        );

        for (CompletionRecord record :
                manager.getCompletedGames()) {

            content.append(record.getGame().getId())
                   .append(",");

            content.append(record.getCompletionDate())
                   .append(",");

            content.append(escapeCsv(record.getNotes()))
                   .append("\n");
        }

        writeFile(completedFile, content.toString());
    }

    // =========================================
    // LOAD APPLICATION DATA
    // =========================================

    public BacklogManager load(GameCatalog catalog)
            throws IOException {

        BacklogManager manager = new BacklogManager();

        loadCompleted(catalog, manager);
        loadBacklog(catalog, manager);

        return manager;
    }

    private void loadBacklog(
            GameCatalog catalog,
            BacklogManager manager) throws IOException {

        if (!Files.exists(backlogFile)) {
            return;
        }

        List<String> lines =
            Files.readAllLines(backlogFile);

        ArrayList<Game> games = new ArrayList<>();

        for (int i = 1; i < lines.size(); i++) {

            String line = lines.get(i).trim();

            if (line.isEmpty()) {
                continue;
            }

            try {

                int id = Integer.parseInt(line);

                Game game = catalog.getGameById(id);

                if (game == null) {

                    throw new IOException(
                        "Unknown backlog game ID: " + id
                    );
                }

                games.add(game);

            } catch (IllegalArgumentException e) {

                throw new IOException(
                    "Invalid backlog record at line " + (i + 1),
                    e
                );
            }
        }

        // Avoid inserting games in sorted rating order.
        // A fixed seed makes reconstruction reproducible.

        Collections.shuffle(games, new Random(42));

        for (Game game : games) {

            manager.addGame(game);
        }
    }

    private void loadCompleted(
            GameCatalog catalog,
            BacklogManager manager) throws IOException {

        if (!Files.exists(completedFile)) {
            return;
        }

        String content = Files.readString(completedFile);

        List<List<String>> records = parseCsv(content);

        for (int i = 1; i < records.size(); i++) {

            List<String> fields = records.get(i);

            if (fields.size() == 1 &&
                    fields.get(0).isBlank()) {

                continue;
            }

            if (fields.size() != 3) {

                throw new IOException(
                    "Invalid completion record: " + (i + 1)
                );
            }

            try {

                int id = Integer.parseInt(
                    fields.get(0).trim()
                );

                LocalDate date = LocalDate.parse(
                    fields.get(1).trim()
                );

                String notes = fields.get(2);

                Game game = catalog.getGameById(id);

                if (game == null) {

                    throw new IOException(
                        "Unknown completed game ID: " + id
                    );
                }

                CompletionRecord record =
                    new CompletionRecord(
                        game,
                        date,
                        notes
                    );

                manager.addCompletionRecord(record);

            } catch (RuntimeException e) {

                throw new IOException(
                    "Invalid completion record: " + (i + 1),
                    e
                );
            }
        }
    }

    // =========================================
    // SAFE FILE WRITING
    // =========================================

    private void writeFile(Path target, String content)
            throws IOException {

        Path temporaryFile = Files.createTempFile(
            dataDirectory,
            target.getFileName().toString(),
            ".tmp"
        );

        try {

            Files.writeString(temporaryFile, content);

            try {

                Files.move(
                    temporaryFile,
                    target,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE
                );

            } catch (AtomicMoveNotSupportedException e) {

                Files.move(
                    temporaryFile,
                    target,
                    StandardCopyOption.REPLACE_EXISTING
                );
            }

        } finally {

            Files.deleteIfExists(temporaryFile);
        }
    }

    // =========================================
    // CSV FORMATTING
    // =========================================

    private String escapeCsv(String value) {

        if (value == null) {
            value = "";
        }

        return "\"" +
            value.replace("\"", "\"\"") +
            "\"";
    }

    // =========================================
    // CSV PARSING
    // =========================================

    private List<List<String>> parseCsv(String content)
            throws IOException {

        List<List<String>> records =
            new ArrayList<>();

        List<String> fields = new ArrayList<>();

        StringBuilder field = new StringBuilder();

        boolean insideQuotes = false;

        for (int i = 0; i < content.length(); i++) {

            char character = content.charAt(i);

            if (character == '"') {

                if (insideQuotes &&
                        i + 1 < content.length() &&
                        content.charAt(i + 1) == '"') {

                    field.append('"');
                    i++;

                } else {

                    insideQuotes = !insideQuotes;
                }

            } else if (character == ',' && !insideQuotes) {

                fields.add(field.toString());
                field.setLength(0);

            } else if (
                (character == '\n' || character == '\r') &&
                !insideQuotes
            ) {

                if (character == '\r' &&
                        i + 1 < content.length() &&
                        content.charAt(i + 1) == '\n') {

                    i++;
                }

                fields.add(field.toString());

                records.add(fields);

                fields = new ArrayList<>();

                field.setLength(0);

            } else {

                field.append(character);
            }
        }

        if (insideQuotes) {

            throw new IOException(
                "Unclosed quotation mark in CSV file."
            );
        }

        if (field.length() > 0 || !fields.isEmpty()) {

            fields.add(field.toString());
            records.add(fields);
        }

        return records;
    }
}