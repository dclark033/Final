package project;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.geom.Ellipse2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.LinkedList;

import javax.imageio.ImageIO;

public class Base extends Entity {
    LinkedList<BuildItem> queue = new LinkedList<>();
    String imagePath;
    int timer;
    BufferedImage image;

    public Base(int i, boolean player, int x, int y) {
        super(i, player, x, y);
        setup();
        name = "base";
    }

    @SuppressWarnings("CallToPrintStackTrace")
    final void setup () {
        imagePath = "/Base.png";

        try {
            image = ImageIO.read(getClass().getResourceAsStream(imagePath));
        } catch (IOException e) {
            e.printStackTrace();
        }
        this.width = 256;
        this.height = 128;
        this.name = "base";
        Ellipse2D.Float ellipse = new Ellipse2D.Float(gridX - (float) (width*0.75/2), gridY - (float) (height*0.75/2), (float) (width*0.75), (float) (height*0.75));
        this.setSolidAread(ellipse);
        timer = 60;
    }

    private void handleTimer(GamePanel gamePanel, double delta){
        timer -= 1 * delta;
        if (timer <= 0 && !queue.isEmpty()) {
            advanceQueue(gamePanel);
            timer = 120;
        }

    }

    private void advanceQueue(GamePanel gamePanel){
        Entity spawn = null;
        if (!queue.isEmpty()) {
            switch (queue.get(0).type) {
                case "large":
                    spawn = new Entity(gamePanel.getNextEntityID(), playerUnit, gridX+100, gridY);
                    break;
                case "medium":
                    spawn = new Medium(gamePanel.getNextEntityID(), playerUnit, gridX+100, gridY);
                    break;
                case "small":
                    spawn = new Small(gamePanel.getNextEntityID(), playerUnit, gridX+100, gridY);
                    break;
                default:
                    break;
            }
        }
        if (spawn != null) {
            spawn.targetLocation.x = gridX +200;
            spawn.targetLocation.y = gridY;
            spawn.path = null;
            gamePanel.gridNodes[gridX+100][gridY].contained = spawn;
            queue.remove(0);
        }
    }

    @Override
    public int getTimer () {
        return timer;
    }

    public void addToQueue(String unitType){
        BuildItem item = new BuildItem(unitType);
        if (unitType.equals("large") || unitType.equals("medium") || unitType.equals("small")) {
            if (queue.size() < 5) {queue.add(item);}
        }
        if (queue.size() == 1) {timer = 120;}
    }

    @Override
    public void handleKeyPress(int key) {
        switch (key) {
            case KeyEvent.VK_Q:
                addToQueue("large");
                break;
            case KeyEvent.VK_W:
                addToQueue("medium");
                break;
            case KeyEvent.VK_E:
                addToQueue("small");
                break;
            default:
                break;
        }
    }

    @Override
    public void update(Pathing pathing,double delta, GamePanel gamePanel){
        handleTimer(gamePanel, delta);
    }

    @Override
    public void draw(Graphics2D graphics, GamePanel gamePanel) {
        int screenX = gridX - gamePanel.cameraPosition.x + (gamePanel.frameWidth / 2);
        int screenY = gridY - gamePanel.cameraPosition.y + (gamePanel.frameHeight / 2);
        Ellipse2D.Double screenSolid = new Ellipse2D.Double(screenX - (width*0.75/2), screenY - (height*0.75/2), (width*0.75), (height*0.75));
        if (this.playerUnit) {graphics.setColor(Color.GREEN);}
        if (gamePanel.selected[0].x == gridX && gamePanel.selected[0].y == gridY) {graphics.draw(screenSolid);}
        graphics.setColor(Color.GRAY);
        if (gamePanel.selected[0].x == gridX && gamePanel.selected[0].y == gridY) {
            if (path != null) {
            for (int i=0; i< (path.size()-2); i++){
                graphics.drawLine(path.get(i).col, path.get(i).row, path.get(i+1).col, path.get(i+1).row);
            }
        }
        }
        graphics.drawImage(image, screenX - (image.getWidth() / 2), screenY- (image.getHeight() / 2), null);
    }

}

class BuildItem {
    public String type;
    public int resourceCost;
    public int supplyCost;
    public int buildTime;

    public BuildItem (String type) {
        this.type = type;
        resourceCost = 100;
        supplyCost = 10;
        buildTime = 120;
    }
}