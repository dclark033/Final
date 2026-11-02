package project;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.JPanel;

public class GamePanel extends JPanel implements Runnable{
    //setup
    int gridWidth = 1280;
    int gridHeight = 704;
    Thread gameThread;
    int mapWidth = 20;
    int mapHeight = 22;
    int tileWidth = 64;
    int tileHeight = 32;
    GridNode gridNodes[][] = new GridNode[gridWidth][gridHeight];
    int resourcesCollected = 0;
    int nextEntityID = 0;
    //KeyHandler keyHandler= new KeyHandler();
    MapLoader mapLoader = new MapLoader(this);
    Pathing pathing;

    //test findPath
    // PathingNode[][] node = new PathingNode[10][10];
    // PathingNode startNode, targetNode, currentNode;
    // ArrayList<PathingNode> open = new ArrayList<>();
    // ArrayList<PathingNode> checked = new ArrayList<>();
    // boolean reached = false;
    // int steps = 0;
    // ArrayList<PathingNode> path = new ArrayList<>();

    
    //constructor
    public GamePanel () {
        this.setPreferredSize(new Dimension(1280,704));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);
        this.setFocusable(true);
        this.resourcesCollected++;
        this.nextEntityID++;

        //test findPath
        // this.setLayout(new GridLayout(10,10));
        // for (int i=0; i < 10; i++){
        //     for (int j=0; j < 10; j++){
        //         node[i][j] = new PathingNode(i,j);
        //         this.add(node[i][j]);
        //     }
        // }

        //test entity
        for (int i=0; i < gridWidth; i++){
            for (int j=0; j < gridHeight; j++){
                gridNodes[i][j] = new GridNode();
            }
        }
        Entity testE = new Entity(nextEntityID, true, 100, 100);
        Base testB = new Base(nextEntityID, true, 100,600);
        gridNodes[100][600].contained = testB;
        gridNodes[100][100].contained = testE;
        pathing = new Pathing();
    }
    //implement Runnable
    @Override
    public void run() {
        double drawInterval = 1000000000 / 20;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;
        while (gameThread != null) {
            currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            lastTime = currentTime;
            if (delta >= 1){
                update(delta);
                repaint();
                delta--;
            }
        }
    }
    public void startThread() {
        gameThread = new Thread(this);
        gameThread.start();
    }
    //update logic
    public void update(double delta){
        for (int i=0; i < gridWidth - 1; i++){
            for (int j=0; j < gridHeight; j++){
                if(gridNodes[i][j] != null){gridNodes[i][j].update(pathing, delta, this);}
            }
        }

        /*
        test findPath
        findPath(1, 1, 8, 8);
        for (int i=0; i < 10; i++){
            for (int j=0; j < 10; j++){
                node[i][j].setText("G:" + node[i][j].gCost + "     F:" + node[i][j].fCost + "     H:" + node[i][j].hCost);
            }
        }
        */
    }
    //draw
    @Override
    public void paintComponent(Graphics g) {
        //paint component
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D)g;
        //draw background
        for (int i=0; i < mapWidth; i++){
            for (int j=0; j < mapHeight; j++){
                mapLoader.tile[mapLoader.starsTileNum[i][j]].draw(g2, i*tileWidth, j*tileHeight);
                mapLoader.tile[mapLoader.mapTileNum[i][j]].draw(g2, i*tileWidth, j*tileHeight);
            }
        }
        //draw unit
        for (int i=0; i < gridWidth - 1; i++){
            for (int j=0; j < gridHeight; j++){
                if (gridNodes[i][j] != null) {
                    if (gridNodes[i][j].contained != null) {
                    gridNodes[i][j].contained.draw(g2,this);}
                }
            }
        }
        //draw UI
        //end
        g2.dispose();
    }
    //move unit
    public void moveUnit (int[] startPoint, int[] endPoint) {
        if (startPoint[0] != endPoint[0] && startPoint[1] != endPoint[1]) {
            gridNodes[startPoint[0]][startPoint[1]].contained.gridX = endPoint[0];
            gridNodes[startPoint[0]][startPoint[1]].contained.gridY = endPoint[1];
            gridNodes[endPoint[0]][endPoint[1]].contained = gridNodes[startPoint[0]][startPoint[1]].contained;
            gridNodes[startPoint[0]][startPoint[1]].contained = null;   
        }
    }
    //pathing system
    // private void setStartNode(int x, int y) {
    //     node[x][y].setStart();
    //     startNode = node[x][y];
    //     currentNode = startNode;
    // }
    // private void setTargetNode(int x, int y) {
    //     node[x][y].setTarget();
    //     targetNode = node[x][y];
    // }
    // private void search () {
    //     while (!reached && steps < 200){
    //         int x = currentNode.col;
    //         int y = currentNode.row;
    //         //update current node
    //         currentNode.setChecked();
    //         checked.add(currentNode);
    //         open.remove(currentNode);
    //         //open the surrounding nodes
    //         if (y+1 <= 9){openNode(node[x][y+1]);}
    //         if (y-1 >= 0){openNode(node[x][y-1]);}
    //         if (x+1 <= 9){openNode(node[x+1][y]);}
    //         if (x+1 <= 9 && y+1 <= 9){openNode(node[x+1][y+1]);}
    //         if (x+1 <= 9 && y-1 >= 0){openNode(node[x+1][y-1]);}
    //         if (x-1 >= 0){openNode(node[x-1][y]);}
    //         if (x-1 >= 0 && y+1 <= 9){openNode(node[x-1][y+1]);}
    //         if (x-1 >= 0 && y-1 >= 0){openNode(node[x-1][y-1]);}
    //         //find the next node
    //         int bestNodeIndex = 0;
    //         int bestNodeFCost = 999;
    //         for (int i=0; i<open.size(); i++) {
    //             //check f cost
    //             if (open.get(i).fCost < bestNodeFCost) {
    //                 bestNodeIndex = i;
    //                 bestNodeFCost = open.get(i).fCost;
    //             }
    //             //if f cost the same
    //             else if (open.get(i).fCost == bestNodeFCost) {
    //                 if (open.get(i).gCost < open.get(bestNodeIndex).gCost) {
    //                     bestNodeIndex = i;
    //                 }
    //             }
    //         }
    //         currentNode = open.get(bestNodeIndex);
    //         if (currentNode == targetNode) {
    //             reached = true;
    //         }
    //         steps++;
    //     }
    // }
    // private void openNode (PathingNode node) {
    //     if (!node.open && !node.checked && !node.solid) {
    //         node.setOpen();
    //         node.parent = currentNode;
    //         open.add(node);
    //     }
    //     else if (!node.open && !node.checked && steps >= 200){
    //         node.setOpen();
    //         node.parent = currentNode;
    //         open.add(node);
    //     }
    // }
    // public ArrayList<PathingNode> findPath (int startX, int startY, int endX, int endY) {
    //     //reset previous
    //     for (int i=0; i < 10; i++){
    //         for (int j=0; j < 10; j++){
    //             node[i][j].reset();
    //         }
    //         open = new ArrayList<>();
    //         checked = new ArrayList<>();
    //         reached = false;
    //         steps = 0;
    //     }
    //     //setup
    //     ArrayList<PathingNode> returnPath = new ArrayList<>();
    //     setStartNode(startX, startY);
    //     setTargetNode(endX, endY);
    //     for (int i=0; i < 10; i++){
    //         for (int j=0; j < 10; j++){
    //             int xDistance =Math.abs(targetNode.col - node[i][j].col);
    //             int yDistance =Math.abs(targetNode.row - node[i][j].row);
    //             node[i][j].hCost =10* (xDistance + yDistance);
    //         }
    //     }
    //     //search
    //     while (!reached && steps < 200) {
    //         //set costs
    //         if (currentNode.col-1 >= 0 && currentNode.row-1 >= 0){
    //             node[currentNode.col-1][currentNode.row-1].gCost+=14;
    //             node[currentNode.col-1][currentNode.row-1].fCost = node[currentNode.col-1][currentNode.row-1].gCost + node[currentNode.col-1][currentNode.row-1].hCost;
    //         }
    //         if (currentNode.col-1 >= 0 && currentNode.row >= 0){
    //             node[currentNode.col-1][currentNode.row].gCost+=10;
    //             node[currentNode.col-1][currentNode.row].fCost = node[currentNode.col-1][currentNode.row].gCost + node[currentNode.col-1][currentNode.row].hCost;
    //         }
    //         if (currentNode.col-1 >= 0 && currentNode.row+1 <= 9){
    //             node[currentNode.col-1][currentNode.row+1].gCost+=14;
    //             node[currentNode.col-1][currentNode.row+1].fCost = node[currentNode.col-1][currentNode.row+1].gCost + node[currentNode.col-1][currentNode.row+1].hCost;
    //         }
    //         if (currentNode.col >= 0 && currentNode.row-1 >= 0){
    //             node[currentNode.col][currentNode.row-1].gCost+=10;
    //             node[currentNode.col][currentNode.row-1].fCost = node[currentNode.col][currentNode.row-1].gCost + node[currentNode.col][currentNode.row-1].hCost;
    //         }
    //         if (currentNode.col >= 0 && currentNode.row+1 <= 9){
    //             node[currentNode.col][currentNode.row+1].gCost+=10;
    //             node[currentNode.col][currentNode.row+1].fCost = node[currentNode.col][currentNode.row+1].gCost + node[currentNode.col][currentNode.row+1].hCost;
    //         }
    //         if (currentNode.col+1 <= 9 && currentNode.row-1 >= 0){
    //             node[currentNode.col+1][currentNode.row-1].gCost+=14;
    //             node[currentNode.col+1][currentNode.row-1].fCost = node[currentNode.col+1][currentNode.row-1].gCost + node[currentNode.col+1][currentNode.row-1].hCost;
    //         }
    //         if (currentNode.col+1 <= 9 && currentNode.row >= 0){
    //             node[currentNode.col+1][currentNode.row].gCost+=10;
    //             node[currentNode.col+1][currentNode.row].fCost = node[currentNode.col+1][currentNode.row].gCost + node[currentNode.col+1][currentNode.row].hCost;
    //         }
    //         if (currentNode.col+1 <= 9 && currentNode.row+1 <= 9){
    //             node[currentNode.col+1][currentNode.row+1].gCost+=14;
    //             node[currentNode.col+1][currentNode.row+1].fCost = node[currentNode.col+1][currentNode.row+1].gCost + node[currentNode.col+1][currentNode.row+1].hCost;
    //         }
    //         search();
    //     }
    //     //path found
    //     PathingNode current = targetNode;
    //     while (current != startNode) {
    //         current = current.parent;
    //         if (current != startNode) {
    //             current.setPath();
    //             returnPath.add(current);
    //         }
    //     }
    //     return returnPath;
    // }
    // //vision system
    public void checkVision(int radius, int x, int y) {
        for (int i= x- radius; i < x + radius -1; i++){
            for (int j= y - radius; j < y + radius -1; j++){
                if (gridNodes[i][j].contained != null) {
                    if (gridNodes[i][j].contained.playerUnit == true) {
                        gridNodes[i][j].contained.visible = true;
                        i = x + radius -1;
                        j = y + radius -1;
                    }
                }
            }
        }
    }
}