package service;

import model.Game;
import model.ScoredGame;
import model.Preferences;
import structures.MyPriorityQueue;

import java.util.ArrayList;
import java.util.List;

public class RecommendationEngine {

    public ArrayList<ScoredGame> recommend(
            List<Game> games,
            Preferences preferences) {

        return recommend(games, preferences, 5);
    }

    public ArrayList<ScoredGame> recommend(
            List<Game> games,
            Preferences preferences,
            int limit) {

        if (games == null || preferences == null) {
            throw new IllegalArgumentException(
                "Games and preferences cannot be null."
            );
        }

        if (limit < 0) {
            throw new IllegalArgumentException(
                "Recommendation limit cannot be negative."
            );
        }

        MyPriorityQueue queue = new MyPriorityQueue();

        int activePreferences =
            preferences.countActivePreferences();

        for (Game game : games) {

            int score = preferences.calculateScore(game);

            if (score > 0 || activePreferences == 0) {

                ScoredGame scoredGame =
                    new ScoredGame(game, score);

                queue.offer(scoredGame);
            }
        }

        ArrayList<ScoredGame> recommendations =
            new ArrayList<>();

        while (!queue.isEmpty() &&
               recommendations.size() < limit) {

            recommendations.add(queue.poll());
        }

        return recommendations;
    }
}