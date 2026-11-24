package model;

import java.util.Comparator;
import java.util.Objects;

public final class ScoredGame {

    private final Game game;
    private final int score;

    public static final Comparator<ScoredGame> BY_PRIORITY =
        Comparator.comparingInt(ScoredGame::getScore)
                  .thenComparingInt(
                      scored -> scored.getGame().getRating()
                  )
                  .thenComparing(
                      scored -> scored.getGame().getId(),
                      Comparator.reverseOrder()
                  );

    public ScoredGame(Game game, int score) {

        if (score < 0 || score > 4) {
            throw new IllegalArgumentException(
                "Score must be between 0 and 4."
            );
        }

        this.game = Objects.requireNonNull(game);
        this.score = score;
    }

    public Game getGame() {
        return game;
    }

    public int getScore() {
        return score;
    }

    @Override
    public String toString() {
        return game.getTitle() + " | Score: " + score;
    }
}