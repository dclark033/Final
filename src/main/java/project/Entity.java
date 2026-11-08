package project;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;

import javax.imageio.ImageIO;

public class Entity {
    public HardPoint[] hardPoints;
    public int id;
    public boolean visible = true;
    public boolean playerUnit = true;
    public int visionRadius = 10;
    public int radius = 212;
    public ArrayList<PathingNode> path;
    public int gridX;
    public int gridY;
    public int facing; //0:up,1:up left,2:left,3:down left,4:down,5:down right,6: right,7:up right
    public int targetLocationX;
    public int targetLocationY;
    public BufferedImage[] images = new BufferedImage[8];
    int speed = 60;

    @SuppressWarnings("CallToPrintStackTrace")
    public Entity (int entityID, boolean player, int entityX, int entityY) {
        id = entityID;
        playerUnit = player;
        gridX = entityX;
        gridY = entityY;
        targetLocationX = entityX;
        targetLocationY = entityY;
        facing = 0;

        try {
            for (int j=0; j < 8; j++) {
                String filePath = "/triangle/" + (j+1) + ".png";
                images[j] = ImageIO.read(getClass().getResourceAsStream(filePath));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public void keyPressed (int key) {}
    public void update(Pathing pathing,double delta, GamePanel gamePanel){
        //facing = (facing + 1) % 8;
        if (path == null) {
            path = pathing.findPath(gridX, gridY, targetLocationX, targetLocationY);
        }
        if (gridX == targetLocationX && gridY == targetLocationY){
            //targetLocationX = ThreadLocalRandom.current().nextInt(0,1280);
            //targetLocationY = ThreadLocalRandom.current().nextInt(0,704);
            if (targetLocationX == 100){targetLocationX = 1180;}
            else if (targetLocationX == 1180){targetLocationX = 100;}
            if (targetLocationY == 100){targetLocationY = 604;}
            else if (targetLocationY == 604){targetLocationY = 100;}
            path = pathing.findPath(gridX,gridY,targetLocationX,targetLocationY);
        }
        int moved = 0;
        int pathIndex = 0;
        while (moved < (speed * delta) && (pathIndex < path.size()-1)){
                if (path.get(pathIndex+1).col > path.get(pathIndex).col && path.get(pathIndex+1).row > path.get(pathIndex).row){facing = 5; moved +=14;}      //down-right
                else if (path.get(pathIndex+1).col > path.get(pathIndex).col && path.get(pathIndex+1).row == path.get(pathIndex).row){facing = 6; moved +=10;}//right
                else if (path.get(pathIndex+1).col > path.get(pathIndex).col && path.get(pathIndex+1).row < path.get(pathIndex).row){facing = 7; moved +=14;} //up-right
                else if (path.get(pathIndex+1).col == path.get(pathIndex).col && path.get(pathIndex+1).row > path.get(pathIndex).row){facing = 4; moved +=10;}//down
                else if (path.get(pathIndex+1).col == path.get(pathIndex).col && path.get(pathIndex+1).row < path.get(pathIndex).row){facing = 0; moved +=10;}//up
                else if (path.get(pathIndex+1).col < path.get(pathIndex).col && path.get(pathIndex+1).row > path.get(pathIndex).row){facing = 3; moved +=14;} //down-left
                else if (path.get(pathIndex+1).col < path.get(pathIndex).col && path.get(pathIndex+1).row == path.get(pathIndex).row){facing = 2; moved +=10;}//left
                else if (path.get(pathIndex+1).col < path.get(pathIndex).col && path.get(pathIndex+1).row < path.get(pathIndex).row){facing = 1; moved +=14;} //up-left
                pathIndex++;
            }
        int[] startPoint = {gridX,gridY};
        int[] endPoint = {path.get(pathIndex).col,path.get(pathIndex).row};
        for (int i=0; i<pathIndex; i++){
            path.remove(0);
        }
        gamePanel.moveUnit(startPoint, endPoint);
        }
    public void draw(Graphics2D graphics, GamePanel gamePanel){
        graphics.drawImage(images[facing], gridX - (images[facing].getWidth() / 2), gridY- (images[facing].getHeight() / 2), null);
        if (path != null) {
            for (int i=0; i< (path.size()-2); i++){
                graphics.drawLine(path.get(i).col, path.get(i).row, path.get(i+1).col, path.get(i+1).row);
            }
        }
    }
}

