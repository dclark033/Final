package project;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;

import javax.imageio.ImageIO;

public class Entity {
    public HardPoint[] hardPoints;
    public int id;
    public boolean visible = true;
    public boolean playerUnit = true;
    public int visionRadius = 1000;
    public ArrayList<PathingNode> path;
    public int gridX;
    public int gridY;
    public int width = 423;
    public int height = 215;
    public int facing; //0:up,1:up left,2:left,3:down left,4:down,5:down right,6: right,7:up right
    public int targetLocationX;
    public int targetLocationY;
    public BufferedImage[] images = new BufferedImage[8];
    public Ellipse2D.Float solidAread = new Ellipse2D.Float();
    int speed = 20;
    int currentHealth;
    int maxHealth;
    String name;

    //test sound

    //test projectile
    int range = 1000;
    int cooldown = 100;

    @SuppressWarnings("CallToPrintStackTrace")
    public Entity (int entityID, boolean player, int entityX, int entityY) {
        id = entityID;
        playerUnit = player;
        gridX = entityX;
        gridY = entityY;
        targetLocationX = entityX;
        targetLocationY = entityY;
        facing = 0;
        currentHealth = 100;
        maxHealth = 100;
        name = "Entity";

        try {
            for (int j=0; j < 8; j++) {
                String filePath = "/triangle/" + (j+1) + ".png";
                images[j] = ImageIO.read(getClass().getResourceAsStream(filePath));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        setSolidAread(new Ellipse2D.Float(gridX - (float) (width*0.75/2), gridY - (float) (height*0.75/2), (float) (width*0.75), (float) (height*0.75)));
    }

    public void update(Pathing pathing,double delta, GamePanel gamePanel){
        if (path == null) {
            path = pathing.findPath(gridX, gridY, targetLocationX, targetLocationY, solidAread);
        }
        
        if (gridX == targetLocationX && gridY == targetLocationY){
            //targetLocationX = ThreadLocalRandom.current().nextInt(0,1280);
            //targetLocationY = ThreadLocalRandom.current().nextInt(0,704);
            if (targetLocationX == 100){targetLocationX = 1180;}
            else if (targetLocationX == 1180){targetLocationX = 100;}
            if (targetLocationY == 100){targetLocationY = 604;}
            else if (targetLocationY == 604){targetLocationY = 100;}
            path = pathing.findPath(gridX,gridY,targetLocationX,targetLocationY, solidAread);
        }
        else {move(gamePanel, delta);}
        
        

        //test projectile
        Point targetLocation = checkForTarget(range, gamePanel);
        int targetID = -1;
        if(targetLocation.x != -999 && targetLocation.y != -999){targetID = gamePanel.gridNodes[targetLocation.x][targetLocation.y].contained.id;}
        if(targetID != -1 && playerUnit && cooldown <= 0){
            gamePanel.gridNodes[gridX+1][gridY+1].contained = new Projectile(gamePanel.nextEntityID, true, gridX+1, gridY+1, 10, targetID, -999);
            gamePanel.nextEntityID++;
            gamePanel.playSound();
            cooldown = 100;
        }
        else {cooldown = (int) (cooldown - (1 * delta));}

        //check if dead
        if (currentHealth <= 0){gamePanel.gridNodes[gridX][gridY].contained = null;}
    }

    public final void setSolidAread(Ellipse2D.Float solidAread) {
        this.solidAread = solidAread;
    }

    public void draw(Graphics2D graphics, GamePanel gamePanel){
        int screenX = gridX - gamePanel.cameraPosition.x + (gamePanel.frameWidth / 2);
        int screenY = gridY - gamePanel.cameraPosition.y + (gamePanel.frameHeight / 2);
        Ellipse2D.Double screenSolid = new Ellipse2D.Double(screenX - (width*0.75/2), screenY - (height*0.75/2), (width*0.75), (height*0.75));
        if (path != null) {
            for (int i=0; i< (path.size()-2); i++){
                graphics.drawLine(path.get(i).col  - gamePanel.cameraPosition.x + (gamePanel.frameWidth / 2), 
                                  path.get(i).row - gamePanel.cameraPosition.y + (gamePanel.frameHeight / 2), 
                                  path.get(i+1).col - gamePanel.cameraPosition.x + (gamePanel.frameWidth / 2), 
                                  path.get(i+1).row - gamePanel.cameraPosition.y + (gamePanel.frameHeight / 2));
            }
        }
        if (this.playerUnit) {graphics.setColor(Color.GREEN);}
        else {graphics.setColor(Color.RED);}
        if (gamePanel.selected[0] == gridX && gamePanel.selected[1] == gridY) {graphics.draw(screenSolid);}
        graphics.setColor(Color.GRAY);
        graphics.drawImage(images[facing], screenX - (images[facing].getWidth() / 2), screenY - (images[facing].getHeight() / 2), null);
    }

    public String getName() {
        return name;
    }

    void move (GamePanel gamePanel, double delta) {
        int moved = 0;
        int pathIndex = 0;
        while (moved < (speed * delta) && (speed * delta) > 1 && (pathIndex < path.size()-1)){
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
        setSolidAread(new Ellipse2D.Float(gridX - (float) (width*0.75/2), gridY - (float) (height*0.75/2), (float) (width*0.75), (float) (height*0.75)));
    }

    public Ellipse2D.Float getSolidArea () {
        return solidAread;
    }

    public void handleDamage (int damage, int hardpointID) {
        currentHealth -= damage;
    }

    public int getMaxHealth () {return maxHealth;}

    public int getCurrentHealth () {return currentHealth;}

    Point checkForTarget (int range, GamePanel gamePanel) {
        Point target = new Point(-999, -999);
        int minX = gridX - visionRadius;
        int maxX = gridX + visionRadius;
        int minY = gridY - visionRadius;
        int maxY = gridY + visionRadius;
        if (minX < 0){minX = 0;}
        if (minY < 0){minY = 0;}
        if (maxX > gamePanel.gridWidth){maxX = gamePanel.gridWidth;}
        if (maxY > gamePanel.gridHeight){maxY = gamePanel.gridHeight;}
        for (int i = minX; i < maxX; i++){
            for (int j = minY; j < maxY; j++){
                if (gamePanel.gridNodes[i][j].contained != null && !gamePanel.gridNodes[i][j].contained.playerUnit && !gamePanel.gridNodes[i][j].contained.getName().equals("resourceNode")){
                    target.x = gamePanel.gridNodes[i][j].contained.gridX;
                    target.y = gamePanel.gridNodes[i][j].contained.gridY;
                    break;
                }
            }
        }

        return target;
    }

    public void handleKeyPress (int code) {
        if (code == KeyEvent.VK_S) {
            targetLocationX = gridX;
            targetLocationY = gridY;
        }
    }
}

