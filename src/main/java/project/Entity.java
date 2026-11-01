package project;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;

import javax.imageio.ImageIO;

public class Entity {
    public int id;
    public boolean visible = true;
    public boolean playerUnit = true;
    public int visionRadius = 10;
    public int radius = 1;
    public ArrayList<PathingNode> path;
    public int gridX;
    public int gridY;
    public int facing; //0:up,1:up left,2:left,3:down left,4:down,5:down right,6: right,7:up right
    public int targetLocationX;
    public int targetLocationY;
    public BufferedImage[] images = new BufferedImage[8];
    int lastChanged = 0;
    @SuppressWarnings("CallToPrintStackTrace")
    public Entity (int i, boolean player, int x, int y) {
        id = i;
        playerUnit = player;
        gridX = x;
        gridY = y;
        targetLocationX = x;
        targetLocationY = y;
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
    public void update(Pathing pathing){
        if (path == null) {
            path = pathing.findPath(gridX, gridY, targetLocationX, targetLocationY);
        }
        if (gridX == targetLocationX && gridY == targetLocationY){
            //targetLocationX = ThreadLocalRandom.current().nextInt(0,1280);
            //targetLocationY = ThreadLocalRandom.current().nextInt(0,704);
            if (targetLocationX == 100){targetLocationX = 1180;}
            else if (targetLocationX == 1180){targetLocationX = 100;}
            if (targetLocationY == 100){targetLocationY = 604;}
            else if (targetLocationX == 604){targetLocationX = 100;}
            path = pathing.findPath(gridX,gridY,targetLocationX,targetLocationY);
        }
        else {
            lastChanged++;
        }
    }
    public void draw(Graphics2D graphics, GamePanel gamePanel){
        graphics.drawImage(images[facing], gridX, gridY, null);
    }
}