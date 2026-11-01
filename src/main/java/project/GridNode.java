package project;

public class GridNode {
    public Entity contained;
    //constructor
    public GridNode () {
        contained = null;
    }
    //update
    public void update(Pathing pathing) {
        if (contained != null) {
            contained.update(pathing);
        }
    }
}