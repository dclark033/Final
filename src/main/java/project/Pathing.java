package project;

import java.util.ArrayList;

public class Pathing {
    PathingNode[][] node = new PathingNode[10][10];
    PathingNode startNode, targetNode, currentNode;
    ArrayList<PathingNode> open = new ArrayList<>();
    ArrayList<PathingNode> checked = new ArrayList<>();
    boolean reached = false;
    int steps = 0;

    
    private void setStartNode(int x, int y) {
        node[x][y].setStart();
        startNode = node[x][y];
        currentNode = startNode;
    }
    private void setTargetNode(int x, int y) {
        node[x][y].setTarget();
        targetNode = node[x][y];
    }
    private void search () {
        while (!reached && steps < 200){
            int x = currentNode.col;
            int y = currentNode.row;
            //update current node
            currentNode.setChecked();
            checked.add(currentNode);
            open.remove(currentNode);
            //open the surrounding nodes
            if (y+1 <= 9){openNode(node[x][y+1]);}
            if (y-1 >= 0){openNode(node[x][y-1]);}
            if (x+1 <= 9){openNode(node[x+1][y]);}
            if (x+1 <= 9 && y+1 <= 9){openNode(node[x+1][y+1]);}
            if (x+1 <= 9 && y-1 >= 0){openNode(node[x+1][y-1]);}
            if (x-1 >= 0){openNode(node[x-1][y]);}
            if (x-1 >= 0 && y+1 <= 9){openNode(node[x-1][y+1]);}
            if (x-1 >= 0 && y-1 >= 0){openNode(node[x-1][y-1]);}
            //find the next node
            int bestNodeIndex = 0;
            int bestNodeFCost = 999;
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
            if (currentNode == targetNode) {
                reached = true;
            }
            steps++;
        }
    }
    private void openNode (PathingNode node) {
        if (!node.open && !node.checked && !node.solid) {
            node.setOpen();
            node.parent = currentNode;
            open.add(node);
        }
        else if (!node.open && !node.checked && steps >= 200){
            node.setOpen();
            node.parent = currentNode;
            open.add(node);
        }
    }
    public ArrayList<PathingNode> findPath (int startX, int startY, int endX, int endY) {
        //reset previous
        for (int i=0; i < 10; i++){
            for (int j=0; j < 10; j++){
                node[i][j].reset();
            }
            open = new ArrayList<>();
            checked = new ArrayList<>();
            reached = false;
            steps = 0;
        }
        //setup
        ArrayList<PathingNode> returnPath = new ArrayList<>();
        setStartNode(startX, startY);
        setTargetNode(endX, endY);
        for (int i=0; i < 10; i++){
            for (int j=0; j < 10; j++){
                int xDistance =Math.abs(targetNode.col - node[i][j].col);
                int yDistance =Math.abs(targetNode.row - node[i][j].row);
                node[i][j].hCost =10* (xDistance + yDistance);
            }
        }
        //search
        while (!reached && steps < 200) {
            //set costs
            if (currentNode.col-1 >= 0 && currentNode.row-1 >= 0){
                node[currentNode.col-1][currentNode.row-1].gCost+=14;
                node[currentNode.col-1][currentNode.row-1].fCost = node[currentNode.col-1][currentNode.row-1].gCost + node[currentNode.col-1][currentNode.row-1].hCost;
            }
            if (currentNode.col-1 >= 0 && currentNode.row >= 0){
                node[currentNode.col-1][currentNode.row].gCost+=10;
                node[currentNode.col-1][currentNode.row].fCost = node[currentNode.col-1][currentNode.row].gCost + node[currentNode.col-1][currentNode.row].hCost;
            }
            if (currentNode.col-1 >= 0 && currentNode.row+1 <= 9){
                node[currentNode.col-1][currentNode.row+1].gCost+=14;
                node[currentNode.col-1][currentNode.row+1].fCost = node[currentNode.col-1][currentNode.row+1].gCost + node[currentNode.col-1][currentNode.row+1].hCost;
            }
            if (currentNode.col >= 0 && currentNode.row-1 >= 0){
                node[currentNode.col][currentNode.row-1].gCost+=10;
                node[currentNode.col][currentNode.row-1].fCost = node[currentNode.col][currentNode.row-1].gCost + node[currentNode.col][currentNode.row-1].hCost;
            }
            if (currentNode.col >= 0 && currentNode.row+1 <= 9){
                node[currentNode.col][currentNode.row+1].gCost+=10;
                node[currentNode.col][currentNode.row+1].fCost = node[currentNode.col][currentNode.row+1].gCost + node[currentNode.col][currentNode.row+1].hCost;
            }
            if (currentNode.col+1 <= 9 && currentNode.row-1 >= 0){
                node[currentNode.col+1][currentNode.row-1].gCost+=14;
                node[currentNode.col+1][currentNode.row-1].fCost = node[currentNode.col+1][currentNode.row-1].gCost + node[currentNode.col+1][currentNode.row-1].hCost;
            }
            if (currentNode.col+1 <= 9 && currentNode.row >= 0){
                node[currentNode.col+1][currentNode.row].gCost+=10;
                node[currentNode.col+1][currentNode.row].fCost = node[currentNode.col+1][currentNode.row].gCost + node[currentNode.col+1][currentNode.row].hCost;
            }
            if (currentNode.col+1 <= 9 && currentNode.row+1 <= 9){
                node[currentNode.col+1][currentNode.row+1].gCost+=14;
                node[currentNode.col+1][currentNode.row+1].fCost = node[currentNode.col+1][currentNode.row+1].gCost + node[currentNode.col+1][currentNode.row+1].hCost;
            }
            search();
        }
        //path found
        PathingNode current = targetNode;
        while (current != startNode) {
            current = current.parent;
            if (current != startNode) {
                current.setPath();
                returnPath.add(current);
            }
        }
        return returnPath;
    }
    
}