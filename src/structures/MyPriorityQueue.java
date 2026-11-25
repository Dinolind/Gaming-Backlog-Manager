package structures;

import model.ScoredGame;


public class MyPriorityQueue{
    private ScoredGame[] queue;
    private int size;

    public MyPriorityQueue(){
        this.queue = new ScoredGame[10];
        this.size = 0;
    }

    public int size(){
        return this.size;
    }

    public boolean isEmpty(){
        return size == 0;
    }

    private boolean prioritize(ScoredGame game1, ScoredGame game2){
        if (game1.getScore() > game2.getScore()){
            return true;
        } else if (game1.getScore() < game2.getScore()){
            return false;
        } else if (game1.getScore() == game2.getScore() && game1.getGame().getRating() > game2.getGame().getRating()){
            return true;
        } else if (game1.getScore() == game2.getScore() && game1.getGame().getRating() < game2.getGame().getRating()){
            return false;
        } else if (game1.getScore() == game2.getScore() && game1.getGame().getRating() == game2.getGame().getRating() && game1.getGame().getId() < game2.getGame().getId()){
            return true;
        } else {
            return false;
        } 
    }

    private void resize(){
        ScoredGame[] newArray = new ScoredGame[queue.length * 2];
        for (int i = 0; i < queue.length; i++){
            newArray[i] = queue[i];
        }

        this.queue = newArray;
    }

    public void offer(ScoredGame game){
        if (game == null){
            return;
        }

        if(this.size == queue.length){
            resize();
        }

        int i = size - 1;

        while (i >= 0 && prioritize(queue[i], game)){
            queue[i + 1] = queue[i];
            i--;
        }

        queue[i + 1] = game;
        size++;
    }

    public ScoredGame peek(){
        if (this.isEmpty()){
            return null;
        }
        return queue[size - 1];
    }

    public ScoredGame poll(){
        if (this.isEmpty()){
            return null;
        }
        ScoredGame game = queue[size-1];
        queue[size - 1] = null;
        size--;
        return game;
    }
}