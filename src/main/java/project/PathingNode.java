package project;

@SuppressWarnings("LeakingThisInConstructor")
public class PathingNode {
    PathingNode parent;
    int col;
    int row;
    int gCost;
    int hCost;
    int fCost;
    boolean solid;
    boolean open;
    boolean checked;

    public PathingNode(int col, int row){
        this.col = col;
        this.row = row;
        this.fCost = 0;
        this.gCost = 0;
        this.hCost = 0;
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
    public void reset() {
        fCost = 0;
        gCost = 0;
        hCost = 0;
        open = false;
        checked = false;
        parent = null;
    }
}