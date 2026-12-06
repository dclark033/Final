package project;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

class ResourceNode extends Entity {
    String imagePath;
    BufferedImage image;
    int captureTimer = 500;
    int resourceTimer = 120;
    int captureDistance = 600;
    Ellipse2D.Float captureArea = new Ellipse2D.Float(gridX - (captureDistance/2), gridY - (captureDistance / 4), captureDistance, captureDistance / 2);

    public ResourceNode(int entityID, boolean player, int entityX, int entityY) {
        super(entityID, player, entityX, entityY);
        name = "resourceNode";
        setup();
    }

    @SuppressWarnings("CallToPrintStackTrace")
    final void setup () {
        imagePath = "/refinery.png";

        try {
            image = ImageIO.read(getClass().getResourceAsStream(imagePath));
        } catch (IOException e) {
            e.printStackTrace();
        }
        width = 172;
        height = 84;
        Ellipse2D.Float ellipse = new Ellipse2D.Float(gridX - (float) (width*0.75/2), gridY - (float) (height*0.75/2), (float) (width*0.75), (float) (height*0.75));
        this.setSolidAread(ellipse);
    }

    @Override
    public void update(Pathing pathing,double delta, GamePanel gamePanel){
        //if not player owned check for capture
        if (!playerUnit) {
            if (captureTimer <= 0) {playerUnit = true;}
            else {
                boolean playerUnitInArea = false;
                for (int i = gridX - 200; i < gridX + 200; i++) {
                    for (int j = gridY - 200; j < gridY + 200; j++) {
                        if (i > 0 && i < gamePanel.gridWidth && j > 0 && j < gamePanel.gridHeight && gamePanel.gridNodes[i][j].contained != null && gamePanel.gridNodes[i][j].contained.playerUnit) {
                            if (captureArea.intersects(gamePanel.gridNodes[i][j].contained.solidAread.getBounds())) {playerUnitInArea = true;}
                        }
                    }
                }
                if (playerUnitInArea) {captureTimer -= delta;}
            }
        }
        //if player owned add to resources
        else {
            if (resourceTimer <= 0) {
                gamePanel.addResources();
                resourceTimer = 120;
            }
            else {resourceTimer -= delta;}
        }
    }

    @Override
    public void draw(Graphics2D graphics, GamePanel gamePanel) {
        int screenX = gridX - gamePanel.cameraPosition.x + (gamePanel.frameWidth / 2);
        int screenY = gridY - gamePanel.cameraPosition.y + (gamePanel.frameHeight / 2);
        Ellipse2D.Double screenSolid = new Ellipse2D.Double(screenX - (width*0.75/2), screenY - (height*0.75/2), (width*0.75), (height*0.75));
        if (this.playerUnit) {graphics.setColor(Color.GREEN);}
        else {graphics.setColor(Color.ORANGE);}
        if (gamePanel.selected[0].x == gridX && gamePanel.selected[0].y == gridY) {
            graphics.draw(screenSolid);
            graphics.draw(captureArea);
        }
        graphics.setColor(Color.GRAY);
        graphics.drawImage(image, screenX - (image.getWidth() / 2), screenY- (image.getHeight() / 2), null);
    }
}