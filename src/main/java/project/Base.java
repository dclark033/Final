package project;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

public class Base extends Entity {
    BuildItem[] queue = new BuildItem[5];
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

    private void handleTimer(){
        timer--;
        if (timer <= 0) {
            advanceQueue();
        }

    }

    private void advanceQueue(){
        for (int i=0; i<5; i++){
            if (i+1 < 5 && queue[i+1] != null){
                queue[0] = queue[1];
                timer = queue[0].buildTime;
            }
        }
    }

    @Override
    public void update(Pathing pathing,double delta, GamePanel gamePanel){
        handleTimer();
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