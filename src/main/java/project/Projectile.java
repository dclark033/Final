package project;

import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.geom.Ellipse2D;
import java.io.IOException;

import javax.imageio.ImageIO;

public class Projectile extends Entity{
    int targetId;
    int targetHardpointID;
    int damage;
    int lifeTime = 165;

    public Projectile(int entityID, boolean player, int entityX, int entityY, int dmg, int target, int targetHardpoint) {
        super(entityID, player, entityX, entityY);
        targetId = target;
        damage = dmg;
        setup();
    }

    @SuppressWarnings("CallToPrintStackTrace")
    final void setup () {
        //
        width = 1;
        height = 1;
        name = "projectile";
        speed = 200;
        setSolidAread(new Ellipse2D.Float(gridX - (float) (width/2), gridY - (float) (height/2), (float) (width), (float) (height)));

        try {
            String filePath = "/projectile.png";
            images[0] = ImageIO.read(getClass().getResourceAsStream(filePath));
        } catch (IOException e) {
            e.printStackTrace();
        }
        @SuppressWarnings("unused")
        SoundPlayer sound = new SoundPlayer();
    }

    @Override
    public void update (Pathing pathing,double delta, GamePanel gamePanel) {
        if (path == null) {
            path = pathing.findPath(gridX, gridY, targetLocation.x, targetLocation.y, solidAread);
        }
        else {
            this.move(gamePanel, delta);
        }
        Point targetPoint = findTarget(gamePanel);
        if (checkCollision(gamePanel.gridNodes[targetPoint.x][targetPoint.y].contained.getSolidArea())) {
            gamePanel.gridNodes[targetPoint.x][targetPoint.y].contained.handleDamage(damage, targetHardpointID);
            lifeTime = 0;
        }
        lifeTime = (int) (lifeTime - (1 * delta));
        if (lifeTime <= 0) {gamePanel.gridNodes[gridX][gridY].contained = null;}
    }

    @Override
    public void draw (Graphics2D graphics, GamePanel gamePanel){
        int screenX = gridX - gamePanel.cameraPosition.x + (gamePanel.frameWidth / 2);
        int screenY = gridY - gamePanel.cameraPosition.y + (gamePanel.frameHeight / 2);
        graphics.drawImage(images[0], screenX - (images[0].getWidth() / 2), screenY - (images[0].getHeight() / 2), null);
    }

    Point findTarget (GamePanel gamePanel) {
        int targetX = -999;
        int targetY = -999;
        for (int i = 0; i < gamePanel.gridWidth; i++) {
            for (int j = 0; j < gamePanel.gridHeight; j++) {
                if (gamePanel.gridNodes[i][j].contained != null && gamePanel.gridNodes[i][j].contained.id == targetId) {
                    targetX = gamePanel.gridNodes[i][j].contained.gridX;
                    targetY = gamePanel.gridNodes[i][j].contained.gridY;
                }         
            }
        }
        return (new Point(targetX, targetY));
    }

    Boolean checkCollision (Ellipse2D.Float collider){
        Boolean collision;

        collision = collider.intersects(gridX - (width/2), gridY - (height/2), width, height);

        return collision;
    }
}