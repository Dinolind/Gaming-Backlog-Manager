package model;

import java.util.Objects;

public final class Preferences {

    private final Integer minimumRating;
    private final Integer maximumHours;
    private final String preferredDifficulty;
    private final String preferredGenre;

    public Preferences(Integer minimumRating,
                       Integer maximumHours,
                       String preferredDifficulty,
                       String preferredGenre) {

        if (minimumRating != null
                && (minimumRating < 0 || minimumRating > 100)) {
            throw new IllegalArgumentException(
                "Minimum rating must be between 0 and 100."
            );
        }

        if (maximumHours != null && maximumHours <= 0) {
            throw new IllegalArgumentException(
                "Maximum hours must be positive."
            );
        }

        this.minimumRating = minimumRating;
        this.maximumHours = maximumHours;
        this.preferredDifficulty = preferredDifficulty;
        this.preferredGenre = preferredGenre;
    }

    public Integer getMinimumRating() {
        return minimumRating;
    }

    public Integer getMaximumHours() {
        return maximumHours;
    }

    public String getPreferredDifficulty() {
        return preferredDifficulty;
    }

    public String getPreferredGenre() {
        return preferredGenre;
    }

    public int countActivePreferences() {

        int count = 0;

        if (minimumRating != null) {
            count++;
        }

        if (maximumHours != null) {
            count++;
        }

        if (preferredDifficulty != null) {
            count++;
        }

        if (preferredGenre != null) {
            count++;
        }

        return count;
    }

    public int calculateScore(Game game) {

        Objects.requireNonNull(game);

        int score = 0;

        if (minimumRating != null && game.getRating() >= minimumRating) {
            score++;
        }

        if (maximumHours != null && game.getCompletionHours() <= maximumHours) {
            score++;
        }

        if (preferredDifficulty != null && game.getDifficulty().equalsIgnoreCase(preferredDifficulty)) {
            score++;
        }

        if (preferredGenre != null && game.getGenre().equalsIgnoreCase(preferredGenre)) {
            score++;
        }

        return score;
    }
}