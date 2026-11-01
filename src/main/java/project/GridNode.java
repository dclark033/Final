package project;

public class GridNode {
    public Entity contained;
    //constructor
    public GridNode () {
        contained = null;
    }
    //update
    public void update(Pathing pathing, double delta, GamePanel gamePanel) {
        if (contained != null) {
            contained.update(pathing, delta, gamePanel);
        }
    }
}