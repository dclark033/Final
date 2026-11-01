package project;

public class GridNode {
    public Entity contained;
    //constructor
    public GridNode () {
        //do a thing
    }
    //update
    public void update() {
        if (contained != null) {
            contained.update();
        }
    }
}