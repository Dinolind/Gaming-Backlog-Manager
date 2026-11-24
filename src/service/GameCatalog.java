package service;

import model.Game;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class GameCatalog {

    private final Map<Integer, Game> games =
        new LinkedHashMap<>();

    public GameCatalog(Path filePath) throws IOException {
        loadGames(filePath);
    }

    private void loadGames(Path filePath) throws IOException {

        try (BufferedReader reader =
                 Files.newBufferedReader(filePath)) {

            String line = reader.readLine();

            if (line == null) {
                throw new IOException("Catalog file is empty.");
            }

            int lineNumber = 1;

            while ((line = reader.readLine()) != null) {

                lineNumber++;

                if (line.isBlank()) {
                    continue;
                }

                String[] fields = line.split(",", -1);

                if (fields.length != 6) {
                    throw new IOException(
                        "Invalid CSV row at line " + lineNumber
                    );
                }

                Game game;

                try {
                    game = new Game(
                        Integer.parseInt(fields[0].trim()),
                        fields[1].trim(),
                        Integer.parseInt(fields[2].trim()),
                        Integer.parseInt(fields[3].trim()),
                        fields[4].trim(),
                        fields[5].trim()
                    );
                } catch (IllegalArgumentException e) {
                    throw new IOException(
                        "Invalid game at line " + lineNumber, e
                    );
                }

                if (games.putIfAbsent(game.getId(), game) != null) {
                    throw new IOException(
                        "Duplicate game ID at line " + lineNumber
                    );
                }
            }
        }
    }

    public Game getGameById(int id) {
        return games.get(id);
    }

    public List<Game> getAllGames() {
        return new ArrayList<>(games.values());
    }

    public boolean containsGame(int id) {
        return games.containsKey(id);
    }

    public int size() {
        return games.size();
    }
}