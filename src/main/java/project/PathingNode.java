package project;

import java.awt.Rectangle;

@SuppressWarnings("unused")
public class PathingNode {
    
    PathingNode parent;
    public int col;
    public int row;
    int gCost;
    int hCost;
    public int fCost;
    boolean solid;
    boolean open;
    boolean checked;
    boolean asteroid;
    public Rectangle collider;

    public PathingNode(int col, int row){
        this.col = col;
        this.row = row;
        this.fCost = 0;
        this.gCost = 0;
        this.hCost = 0;
        collider = new Rectangle(col,row,1,1);
    }

    public void setSolid() {
        solid = true;
    }
    public void setOpen() {
        open = true;
    }
    public void setChecked() {
        checked = true;
    }
    public void setAsteroid() {
        asteroid = true;
    }
    public void reset() {
        fCost = 0;
        gCost = 0;
        hCost = 0;
        open = false;
        checked = false;
        parent = null;
        solid = false;
    }
}