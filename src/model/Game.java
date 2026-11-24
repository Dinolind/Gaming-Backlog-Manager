package model;

import java.util.Comparator;
import java.util.Objects;

public final class Game {

    private final int id;
    private final String title;
    private final int rating;
    private final int completionHours;
    private final String difficulty;
    private final String genre;

    public static final Comparator<Game> BY_RATING =
        Comparator.comparingInt(Game::getRating)
                  .thenComparingInt(Game::getId);

    public Game(int id, String title, int rating,
                int completionHours, String difficulty,
                String genre) {

        if (id <= 0) {
            throw new IllegalArgumentException(
                "Game ID must be positive."
            );
        }

        if (rating < 0 || rating > 100) {
            throw new IllegalArgumentException(
                "Rating must be between 0 and 100."
            );
        }

        if (completionHours <= 0) {
            throw new IllegalArgumentException(
                "Completion time must be positive."
            );
        }

        this.id = id;
        this.title = requireText(title, "Title");
        this.rating = rating;
        this.completionHours = completionHours;
        this.difficulty = requireText(difficulty, "Difficulty");
        this.genre = requireText(genre, "Genre");
    }

    private static String requireText(String value, String field) {
        Objects.requireNonNull(value, field + " cannot be null.");

        if (value.isBlank()) {
            throw new IllegalArgumentException(
                field + " cannot be blank."
            );
        }

        return value.trim();
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public int getRating() {
        return rating;
    }

    public int getCompletionHours() {
        return completionHours;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getGenre() {
        return genre;
    }

    @Override
    public boolean equals(Object obj) {

        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Game other)) {
            return false;
        }

        return id == other.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return title + " | Rating: " + rating
            + " | Hours: " + completionHours
            + " | Difficulty: " + difficulty
            + " | Genre: " + genre;
    }
}