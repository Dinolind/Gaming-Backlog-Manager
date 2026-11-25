package structures;
import java.util.ArrayList;

import model.Game;

class TreeNode {
    public Game game;
    public TreeNode left;
    public TreeNode right;

    public TreeNode(Game game, TreeNode left, TreeNode right){
        this.game = game;
        this.left = left;
        this.right = right;
    }
    
}

public class MyBST{
    private TreeNode root;
    private int size;

    public MyBST(){
        this.root = null;
        this.size = 0;
    }

    public int size(){
        return this.size;
    }

    public boolean isEmpty(){
        return size == 0;
    }

    public void insert(Game game){
        if (game == null){
            throw new NullPointerException("Game cannot be null.");
        }   

        if (root == null){
            root = new TreeNode(game, null, null);
            this.size++;
            return;
        }
        
        if (this.contains(game)){
            return;
        }

        TreeNode cur = root;

        while (true){
            if (game.getRating() < cur.game.getRating() && cur.left != null){
                cur = cur.left;
            } else if (game.getRating() < cur.game.getRating() && cur.left == null){
                cur.left = new TreeNode(game, null, null);
                this.size++;
                return;
            } else if (game.getRating() > cur.game.getRating() && cur.right != null){
                cur = cur.right;
            } else if (game.getRating() > cur.game.getRating() && cur.right == null){
                cur.right = new TreeNode(game, null, null);
                this.size++;
                return;
            } else if (game.getRating() == cur.game.getRating() && game.getId() < cur.game.getId() && cur.left != null){
                cur = cur.left;
            } else if (game.getRating() == cur.game.getRating() && game.getId() < cur.game.getId() && cur.left == null){
                cur.left = new TreeNode(game, null, null);
                this.size++;
                return;
            } else if (game.getRating() == cur.game.getRating() && game.getId() > cur.game.getId() && cur.right != null){
                cur = cur.right;
            } else if (game.getRating() == cur.game.getRating() && game.getId() > cur.game.getId() && cur.right == null){
                cur.right = new TreeNode(game, null, null);
                this.size++;
                return;
            }
        }
    }

    public boolean contains(Game game){
        if (game == null){
            throw new NullPointerException("Game cannot be null.");
        }   
        
        TreeNode cur = root;

        while (cur != null){
            if (game.getId() == cur.game.getId()){
                return true;
            }

            if (game.getRating() < cur.game.getRating()){
                cur = cur.left;
            } else if (game.getRating() > cur.game.getRating()){
                cur = cur.right;
            } else if (game.getRating() == cur.game.getRating() && game.getId() < cur.game.getId()){
                cur = cur.left;
            } else if (game.getRating() == cur.game.getRating() && game.getId() > cur.game.getId()){
                cur = cur.right;
            }
        }
        return false;
    }

    private void inorder(TreeNode root, ArrayList<Game> games){
        if (root == null){
            return;
        }

        inorder(root.left, games);
        games.add(root.game);
        inorder(root.right, games);
    }

    public ArrayList<Game> inorder(){
        ArrayList<Game> games = new ArrayList<Game>();

        inorder(root, games);

        return games;
    }

    public void remove(Game game){
        if (game == null){
            throw new NullPointerException("Game cannot be null.");
        }   

        if (!this.contains(game)){
            return;
        }

        this.root = delete(root, game);
    }

    private TreeNode delete (TreeNode root, Game game){
        if (root == null){
            return null;
        } 
        
        if (game.getRating() < root.game.getRating()){
            root.left = delete(root.left, game);
        } else if (game.getRating() > root.game.getRating()){
            root.right = delete(root.right, game);
        } else if (game.getRating() == root.game.getRating() && game.getId() < root.game.getId()){
            root.left = delete(root.left, game);
        } else if (game.getRating() == root.game.getRating() && game.getId() > root.game.getId()){
            root.right = delete(root.right, game);
        }
        
        else {
            // 0 child
            if (root.left == null && root.right == null){
                this.size--;
                return null;
            } 
            // 1 Child
            else if (root.left == null){
                this.size--;
                return root.right;
            }
            else if (root.right == null){
                this.size--;
                return root.left;
            }
            // 2 child
            else {
                root.game= maxVal(root.left);
                root.left = delete(root.left, root.game);
            }
        }
        return root;
    }


    private Game maxVal(TreeNode root){
        while (root.right != null){
            root = root.right;
        }
        return root.game;
    }

    public ArrayList<Game> rangeSearch(int min, int max){
        if (min > max){
           throw new IllegalArgumentException(
             "Minimum rating cannot exceed maximum rating."
            );
        }

        ArrayList<Game> searchResults = new ArrayList<Game>();

        rangeSearch(root, min, max, searchResults);

        return searchResults;
    }

    private void rangeSearch(TreeNode root, int min, int max, ArrayList<Game> searchResults){
        if (root == null){
            return;
        }
        if (root.game.getRating() >= min){
            rangeSearch(root.left, min, max, searchResults);
        }
        if (min <= root.game.getRating() && root.game.getRating() <= max){
            searchResults.add(root.game);
        }
        if (root.game.getRating() <= max){
            rangeSearch(root.right, min, max, searchResults);
        }
    }

    public int height(){
        return height(root);
    }

    private int height(TreeNode root){
        if (root == null){
            return -1;
        }

        int leftHeight = height(root.left);
        int rightHeight = height(root.right);

        return Math.max(leftHeight, rightHeight) + 1;

    }
}