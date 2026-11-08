package project;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.LinkedList;

import javax.imageio.ImageIO;

public class Base extends Entity {
    LinkedList<BuildItem> queue = new LinkedList<>();
    String imagePath;
    int timer;
    BufferedImage image;

    @SuppressWarnings("CallToPrintStackTrace")
    public Base(int i, boolean player, int x, int y) {
        super(i, player, x, y);
        imagePath = "/Base.png";

        try {
            image = ImageIO.read(getClass().getResourceAsStream(imagePath));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleTimer(GamePanel gamePanel, double delta){
        timer -= 1 * delta;
        if (timer <= 0 && !queue.isEmpty()) {
            advanceQueue(gamePanel);
        }

    }

    private void advanceQueue(GamePanel gamePanel){
        Entity spawn = new Entity(gamePanel.nextEntityID, playerUnit, gridX+1, gridY);
        gamePanel.gridNodes[gridX+1][gridY].contained = spawn;
        gamePanel.nextEntityID++;
        gamePanel.gridNodes[gridX+1][gridY].contained.targetLocationX = gridX +100;
        gamePanel.gridNodes[gridX+1][gridY].contained.targetLocationY = gridY +100;
        queue.remove(0);
    }

    public void addToQueue(String unitType){
        BuildItem item = new BuildItem();
        if (unitType.equals("type")) {
            if (queue.size() < 5) {queue.add(item);}
        }
        if (queue.size() == 1) {timer = 120;}
    }

    @Override
    public void keyPressed(int Key) {
        if (Key == KeyEvent.VK_Q){addToQueue("type");}
    }

    @Override
    public void update(Pathing pathing,double delta, GamePanel gamePanel){
        handleTimer(gamePanel, delta);
    }

    @Override
    public void draw(Graphics2D graphics, GamePanel gamePanel) {
        graphics.drawImage(image, gridX - (image.getWidth() / 2), gridY- (image.getHeight() / 2), null);
    }

}

class BuildItem {
    public String type;
    public int resourceCost;
    public int supplyCost;
    public int buildTime;

    public void BuildItem () {
        type = "type";
        resourceCost = 100;
        supplyCost = 10;
        buildTime = 120;
    }
}