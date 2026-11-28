package project;

import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.util.ArrayList;

public class Pathing {
    public PathingNode[][] nodes;
    PathingNode startNode, targetNode, currentNode;
    ArrayList<PathingNode> open = new ArrayList<>();
    ArrayList<PathingNode> checked = new ArrayList<>();
    boolean reached = false;
    int steps = 0;
    int width;
    int height;

    public Pathing () {
        width = 1280;
        height = 704;
        nodes = new PathingNode[width][height];
        for (int i=0; i < 1280; i++){
            for (int j=0; j < 704; j++){
                nodes[i][j] = new PathingNode(i,j);
            }
        }
    }

    private void setStartNode(int x, int y) {
        startNode = nodes[x][y];
        currentNode = startNode;
    }
    
    private void setTargetNode(int x, int y) {
        targetNode = nodes[x][y];
    }
    
    public void setSolids() {}
    
    void setFlags (Shape collider) {
        for (int i=0; i < width; i++) {
            for (int j=0; j < height; j++) {
                if (nodes[i][j].solid) {
                    if (collider instanceof Ellipse2D) {
                        Ellipse2D.Double pathingEllipse = new Ellipse2D.Double(i - (collider.getBounds().getWidth() / 2), j - (collider.getBounds().getHeight() / 2), collider.getBounds().getWidth(), collider.getBounds().getHeight());
                        if (pathingEllipse.intersects(nodes[i][j].collider)) {
                            nodes[i][j].setSolidFlag();
                        }
                    }
                }
                if (nodes[i][j].asteroid) {
                    if (collider != null) {
                        int left = (int) (i - (collider.getBounds().getWidth() / 2));
                        int top = (int) (j - (collider.getBounds().getHeight() / 2));
                        Ellipse2D.Double pathingEllipse = new Ellipse2D.Double(left, top, collider.getBounds().getWidth(), collider.getBounds().getHeight());
                        for (int x = left; x < left + collider.getBounds().getWidth(); x++) {
                            for (int y = top; y < top + collider.getBounds().getHeight(); y++) {
                                if (pathingEllipse.intersects(nodes[i][j].collider)) {
                                    nodes[x][y].setAsteroidFlag();
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void search (boolean avoidAsteroids) {
        int x = currentNode.col;
        int y = currentNode.row;
        //update current node
        currentNode.setChecked();
        checked.add(currentNode);
        open.remove(currentNode);
        //open the surrounding nodes
        if (y+1 < 704){openNode(nodes[x][y+1], avoidAsteroids);}
        if (y-1 >= 0){openNode(nodes[x][y-1], avoidAsteroids);}
        if (x+1 < 1280){openNode(nodes[x+1][y], avoidAsteroids);}
        if (x+1 < 1280 && y+1 < 704){openNode(nodes[x+1][y+1], avoidAsteroids);}
        if (x+1 < 1280 && y-1 >= 0){openNode(nodes[x+1][y-1], avoidAsteroids);}
        if (x-1 >= 0){openNode(nodes[x-1][y], avoidAsteroids);}
        if (x-1 >= 0 && y+1 < 704){openNode(nodes[x-1][y+1], avoidAsteroids);}
        if (x-1 >= 0 && y-1 >= 0){openNode(nodes[x-1][y-1], avoidAsteroids);}
        //find the next node
        int bestNodeIndex = 0;
        int bestNodeFCost = 99999999;
        for (int i=0; i<open.size(); i++) {
            //check f cost
            if (open.get(i).fCost < bestNodeFCost) {
                bestNodeIndex = i;
                bestNodeFCost = open.get(i).fCost;
            }
            //if f cost the same
            else if (open.get(i).fCost == bestNodeFCost) {
                if (open.get(i).gCost < open.get(bestNodeIndex).gCost) {
                    bestNodeIndex = i;
                }
            }
        }
        currentNode = open.get(bestNodeIndex);
        if (currentNode.col == targetNode.col && currentNode.row == targetNode.row) {
            reached = true;
        }
        steps++;
    }
    
    private void openNode (PathingNode node, boolean avoidAsteroids) {
        if (!node.open && !node.checked && !node.solid) {
            if (!avoidAsteroids){
                node.setOpen();
                node.parent = currentNode;
                open.add(node);
            }
            else {
                if (!node.asteroidFlag) {
                    node.setOpen();
                    node.parent = currentNode;
                    open.add(node);
                }
            }
            
        }
    }
    
    public ArrayList<PathingNode> findPath (int startX, int startY, int endX, int endY, Shape collider) {
        //reset previous
        for (int i=0; i < 1280; i++){
            for (int j=0; j < 704; j++){
                nodes[i][j].reset();
            }
        }
        open = new ArrayList<>();
        checked = new ArrayList<>();
        reached = false;
        steps = 0;
        currentNode = startNode;
        //setup
        setFlags(collider);
        ArrayList<PathingNode> returnPath = new ArrayList<>();
        setStartNode(startX, startY);
        setTargetNode(endX, endY);
        if (startNode == targetNode){reached = true;}
        for (int i=0; i < 1280; i++){
            for (int j=0; j < 704; j++){
                int xDistance =Math.abs(targetNode.col - nodes[i][j].col);
                int yDistance =Math.abs(targetNode.row - nodes[i][j].row);
                nodes[i][j].hCost =10* (xDistance + yDistance);
            }
        }
        //search
        while (!reached && steps < 901120) {
            //set costs
            if (currentNode.col-1 >= 0 && currentNode.row-1 >= 0){ //up-left
                nodes[currentNode.col-1][currentNode.row-1].gCost+=14;
                nodes[currentNode.col-1][currentNode.row-1].fCost = nodes[currentNode.col-1][currentNode.row-1].gCost + nodes[currentNode.col-1][currentNode.row-1].hCost;
            }
            if (currentNode.col-1 >= 0 && currentNode.row >= 0){ //left
                nodes[currentNode.col-1][currentNode.row].gCost+=10;
                nodes[currentNode.col-1][currentNode.row].fCost = nodes[currentNode.col-1][currentNode.row].gCost + nodes[currentNode.col-1][currentNode.row].hCost;
            }
            if (currentNode.col-1 >= 0 && currentNode.row+1 < 704){ //down-left
                nodes[currentNode.col-1][currentNode.row+1].gCost+=14;
                nodes[currentNode.col-1][currentNode.row+1].fCost = nodes[currentNode.col-1][currentNode.row+1].gCost + nodes[currentNode.col-1][currentNode.row+1].hCost;
            }
            if (currentNode.col >= 0 && currentNode.row-1 >= 0){ //up
                nodes[currentNode.col][currentNode.row-1].gCost+=10;
                nodes[currentNode.col][currentNode.row-1].fCost = nodes[currentNode.col][currentNode.row-1].gCost + nodes[currentNode.col][currentNode.row-1].hCost;
            }
            if (currentNode.col >= 0 && currentNode.row+1 < 704){ //down
                nodes[currentNode.col][currentNode.row+1].gCost+=10;
                nodes[currentNode.col][currentNode.row+1].fCost = nodes[currentNode.col][currentNode.row+1].gCost + nodes[currentNode.col][currentNode.row+1].hCost;
            }
            if (currentNode.col+1 < 1250 && currentNode.row-1 >= 0){ //up-right
                nodes[currentNode.col+1][currentNode.row-1].gCost+=14;
                nodes[currentNode.col+1][currentNode.row-1].fCost = nodes[currentNode.col+1][currentNode.row-1].gCost + nodes[currentNode.col+1][currentNode.row-1].hCost;
            }
            if (currentNode.col+1 < 1250 && currentNode.row >= 0){ //right
                nodes[currentNode.col+1][currentNode.row].gCost+=10;
                nodes[currentNode.col+1][currentNode.row].fCost = nodes[currentNode.col+1][currentNode.row].gCost + nodes[currentNode.col+1][currentNode.row].hCost;
            }
            if (currentNode.col+1 < 1250 && currentNode.row+1 < 704){ //down-right
                nodes[currentNode.col+1][currentNode.row+1].gCost+=14;
                nodes[currentNode.col+1][currentNode.row+1].fCost = nodes[currentNode.col+1][currentNode.row+1].gCost + nodes[currentNode.col+1][currentNode.row+1].hCost;
            }
            search(true);
        }
        //path found
        currentNode = targetNode;
        if (currentNode.col == startNode.col && currentNode.row == startNode.row){
            returnPath.add(currentNode);
        }
        while ((currentNode.col != startNode.col) || (currentNode.row != startNode.row)) {
            returnPath.add(0, currentNode);
            currentNode = currentNode.parent;
        }
        return returnPath;
    }
    
}