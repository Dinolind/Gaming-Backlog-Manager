package service;

import model.Game;
import model.CompletionRecord;
import structures.MyBST;

import java.util.ArrayList;
import java.time.LocalDate;

public class BacklogManager {

    private final MyBST backlog;
    private final ArrayList<CompletionRecord> completedGames;

    public BacklogManager() {
        this.backlog = new MyBST();
        this.completedGames = new ArrayList<>();
    }

public boolean addGame(Game game) {

    if (game == null || backlog.contains(game) || isCompleted(game)) {
        return false;
    }

    backlog.insert(game);
    return true;
}

    public boolean removeGame(Game game) {

        if (game == null || !backlog.contains(game)) {
            return false;
        }

        backlog.remove(game);
        return true;
    }

    public boolean containsGame(Game game) {

        if (game == null) {
            return false;
        }

        return backlog.contains(game);
    }

    public ArrayList<Game> getBacklog() {
        return backlog.inorder();
    }

    public ArrayList<Game> filterByRating(int min, int max) {

        if (min > max) {
            throw new IllegalArgumentException(
                "Minimum rating cannot exceed maximum rating."
            );
        }

        return backlog.rangeSearch(min, max);
    }

    public boolean completeGame(Game game, String notes) {

        if (game == null || !backlog.contains(game)) {
            return false;
        }

        if (notes == null) {
            notes = "";
        }

        CompletionRecord record = new CompletionRecord(
            game,
            LocalDate.now(),
            notes
        );

        backlog.remove(game);
        completedGames.add(record);

        return true;
    }

    public ArrayList<CompletionRecord> getCompletedGames() {
        return new ArrayList<>(completedGames);
    }

    public void addCompletionRecord(CompletionRecord record) {

        if (record != null) {
            completedGames.add(record);
        }
    }

    public boolean isCompleted(Game game) {

    if (game == null) {
        return false;
    }

    for (CompletionRecord record : completedGames) {
        if (record.getGame().equals(game)) {
            return true;
        }
    }

    return false;
    }

    public boolean removeCompletionRecord(CompletionRecord record) {

    if (record == null) {
        return false;
    }

    return completedGames.remove(record);
    }

    public int getBacklogSize() {
        return backlog.size();
    }

    public int getCompletedCount() {
        return completedGames.size();
    }

    public boolean isBacklogEmpty() {
        return backlog.isEmpty();
    }

    public int getTreeHeight() {
        return backlog.height();
    }
}