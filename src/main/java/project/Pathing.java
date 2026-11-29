package project;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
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
    public ArrayList<Point> corners = new ArrayList<>();

    public Pathing (int width, int height) {
        this.width = width;
        this.height = height;
        nodes = new PathingNode[width][height];
        for (int i=0; i < width; i++){
            for (int j=0; j < height; j++){
                nodes[i][j] = new PathingNode(i,j);
            }
        }
        startNode = nodes[100][100];
        targetNode = nodes[100][100];
        currentNode = nodes[100][100];
        for (int i=0; i < width; i++){
            for (int j=0; j < height; j++){
                nodes[i][j].reset();
                int xDistance =Math.abs(targetNode.col - nodes[i][j].col);
                int yDistance =Math.abs(startNode.row - nodes[i][j].row);
                nodes[i][j].hCost =10* (xDistance + yDistance);
            }
        }
    }
    
    public void setSolid(Point location, Shape collider) {}
    
    public void removeDuplicateCorners () {
        ArrayList<Point> newList = new ArrayList<>();
        for (Point point : corners) {
            if (!newList.contains(point)) {
                newList.add(point);
            }
        }
        corners = newList;
    }

    void setFlags (Shape collider) {
        for (Point p : corners) {
            int positionX = (int) (p.x - (collider.getBounds().getWidth() / 2));
            int positionY = (int) (p.y - (collider.getBounds().getHeight() / 2));
            int lengthX = (int) collider.getBounds().getWidth();
            int lengthY = (int) collider.getBounds().getHeight();
            int minX = 0;
            int minY = 0;
            int maxX = width;
            int maxY = height;
            if (positionX > minX) {minX = positionX;}
            if (positionY > minY) {minY = positionY;}
            if (positionX + lengthX < maxX) {maxX = positionX + lengthX;}
            if (positionY + lengthY < maxY) {maxY = positionY + lengthY;}
            Ellipse2D.Double area = new Ellipse2D.Double(positionX, positionY, lengthX, lengthY);
            for (int x=minX; x < maxX; x++) {
                for (int y=minY; y < maxY; y++) {
                    if(area.intersects(nodes[x][y].collider)) {nodes[x][y].setAsteroidFlag();}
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
        if (y+1 < height){openNode(nodes[x][y+1], avoidAsteroids);}                     //down
        if (y-1 >= 0){openNode(nodes[x][y-1], avoidAsteroids);}                         //up
        if (x+1 < width){openNode(nodes[x+1][y], avoidAsteroids);}                      //right
        if (x+1 < width && y+1 < height){openNode(nodes[x+1][y+1], avoidAsteroids);}    //down-right
        if (x+1 < width && y-1 >= 0){openNode(nodes[x+1][y-1], avoidAsteroids);}        //up-right
        if (x-1 >= 0){openNode(nodes[x-1][y], avoidAsteroids);}                         //left
        if (x-1 >= 0 && y+1 < height){openNode(nodes[x-1][y+1], avoidAsteroids);}       //down-left
        if (x-1 >= 0 && y-1 >= 0){openNode(nodes[x-1][y-1], avoidAsteroids);}           //up-left
        //find the next node
        int bestNodeIndex = -1;
        int bestNodeFCost = -1;
        for (int i=0; i < open.size(); i++) {
            //if first time always best node
            if (bestNodeIndex == -1) {
                bestNodeIndex = i;
                bestNodeFCost = open.get(i).fCost;
            }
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
        if (bestNodeIndex != -1) {currentNode = open.get(bestNodeIndex);}
        if (currentNode == targetNode) {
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
    
    private void reset() {
        for (int i=0; i < width; i++){
            for (int j=0; j < height; j++){
                nodes[i][j].reset();
                int xDistance =Math.abs(targetNode.col - nodes[i][j].col);
                int yDistance =Math.abs(targetNode.row - nodes[i][j].row);
                nodes[i][j].hCost =10* (xDistance + yDistance);
            }
        }
        // for (PathingNode node : checked) {
        //     node.reset();
        //     int xDistance = Math.abs(targetNode.col - node.col);
        //     int yDistance = Math.abs(targetNode.col - node.col);
        //     node.hCost = 10 * (xDistance + yDistance);
        // }
        // for (PathingNode node : open) {
        //     node.reset();
        //     int xDistance = Math.abs(targetNode.col - node.col);
        //     int yDistance = Math.abs(targetNode.col - node.col);
        //     node.hCost = 10 * (xDistance + yDistance);
        // }
        open = new ArrayList<>();
        checked = new ArrayList<>();
        reached = false;
        steps = 0;
    }

    private ArrayList<PathingNode> buildPath () {
        ArrayList<PathingNode> returnPath = new ArrayList<>();
        currentNode = targetNode;
        if (currentNode == startNode){
            returnPath.add(currentNode);
        }
        while (currentNode != startNode) {
            returnPath.add(0, currentNode);
            currentNode = currentNode.parent;
        }
        return returnPath;
    }
    
    private void searchLoop (Boolean avoidAsteroids) {
        while (!reached && steps < width * height / 10) {
            //set costs
            if (currentNode.col-1 >= 0 && currentNode.row-1 >= 0){ //up-left
                nodes[currentNode.col-1][currentNode.row-1].gCost+=14;
                nodes[currentNode.col-1][currentNode.row-1].fCost = nodes[currentNode.col-1][currentNode.row-1].gCost + nodes[currentNode.col-1][currentNode.row-1].hCost;
            }
            if (currentNode.col-1 >= 0 && currentNode.row >= 0){ //left
                nodes[currentNode.col-1][currentNode.row].gCost+=10;
                nodes[currentNode.col-1][currentNode.row].fCost = nodes[currentNode.col-1][currentNode.row].gCost + nodes[currentNode.col-1][currentNode.row].hCost;
            }
            if (currentNode.col-1 >= 0 && currentNode.row+1 < height){ //down-left
                nodes[currentNode.col-1][currentNode.row+1].gCost+=14;
                nodes[currentNode.col-1][currentNode.row+1].fCost = nodes[currentNode.col-1][currentNode.row+1].gCost + nodes[currentNode.col-1][currentNode.row+1].hCost;
            }
            if (currentNode.col >= 0 && currentNode.row-1 >= 0){ //up
                nodes[currentNode.col][currentNode.row-1].gCost+=10;
                nodes[currentNode.col][currentNode.row-1].fCost = nodes[currentNode.col][currentNode.row-1].gCost + nodes[currentNode.col][currentNode.row-1].hCost;
            }
            if (currentNode.col >= 0 && currentNode.row+1 < height){ //down
                nodes[currentNode.col][currentNode.row+1].gCost+=10;
                nodes[currentNode.col][currentNode.row+1].fCost = nodes[currentNode.col][currentNode.row+1].gCost + nodes[currentNode.col][currentNode.row+1].hCost;
            }
            if (currentNode.col+1 < width && currentNode.row-1 >= 0){ //up-right
                nodes[currentNode.col+1][currentNode.row-1].gCost+=14;
                nodes[currentNode.col+1][currentNode.row-1].fCost = nodes[currentNode.col+1][currentNode.row-1].gCost + nodes[currentNode.col+1][currentNode.row-1].hCost;
            }
            if (currentNode.col+1 < width && currentNode.row >= 0){ //right
                nodes[currentNode.col+1][currentNode.row].gCost+=10;
                nodes[currentNode.col+1][currentNode.row].fCost = nodes[currentNode.col+1][currentNode.row].gCost + nodes[currentNode.col+1][currentNode.row].hCost;
            }
            if (currentNode.col+1 < width && currentNode.row+1 < height){ //down-right
                nodes[currentNode.col+1][currentNode.row+1].gCost+=14;
                nodes[currentNode.col+1][currentNode.row+1].fCost = nodes[currentNode.col+1][currentNode.row+1].gCost + nodes[currentNode.col+1][currentNode.row+1].hCost;
            }
            search(avoidAsteroids);
        }
    }
    
    public ArrayList<PathingNode> findPath (int startX, int startY, int endX, int endY, Shape collider) {
        //setup
        startNode = nodes[startX][startY];
        targetNode = nodes[endX][endY];
        currentNode = nodes[startX][startY];
        reset();
        //setFlags(collider);
        
        //search
        if (startNode.col == targetNode.col && startNode.row == targetNode.row){reached = true;}
        if (targetNode.asteroidFlag || startNode.asteroidFlag) {
            searchLoop(false);
        }
        else {
            searchLoop(true);
        }
        if (!reached) {
            reset();
            searchLoop(false);
        }
        return buildPath();
    }
    
    public void draw (Graphics2D graphics, GamePanel gamePanel) {
        graphics.setColor(Color.RED);
        for (Point vertex : corners) {
            Point screenPoint = new Point(vertex.x - gamePanel.cameraPosition.x + (gamePanel.frameWidth / 2), vertex.y - gamePanel.cameraPosition.y + (gamePanel.frameHeight / 2));
            graphics.drawRect(screenPoint.x, screenPoint.y, 1, 1);
        }
        graphics.setColor(Color.GRAY);
    }
}