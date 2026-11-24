package model;

import java.time.LocalDate;
import java.util.Objects;

public final class CompletionRecord {

    private final Game game;
    private final LocalDate completionDate;
    private final String notes;

    public CompletionRecord(Game game,
                            LocalDate completionDate,
                            String notes) {

        this.game = Objects.requireNonNull(game);
        this.completionDate = Objects.requireNonNull(
            completionDate
        );
        this.notes = notes == null ? "" : notes;
    }

    public Game getGame() {
        return game;
    }

    public LocalDate getCompletionDate() {
        return completionDate;
    }

    public String getNotes() {
        return notes;
    }

    @Override
    public String toString() {
        return game.getTitle()
            + " | Completed: " + completionDate
            + " | Notes: " + notes;
    }
}