package project;

import java.awt.geom.Ellipse2D;
import java.io.IOException;

import javax.imageio.ImageIO;

public class Medium extends Entity {
    
    @SuppressWarnings("CallToPrintStackTrace")
    public Medium(int entityID, boolean player, int gridX, int gridY) {
        super(entityID, player, gridX, gridY);
        currentHealth = 100;
        maxHealth = 100;
        width = 162;
        height = 81;
        speed = 20;
        range = 500;

        try {
            for (int j=0; j < 8; j++) {
                String filePath = "/Medium/" + (j+1) + ".png";
                images[j] = ImageIO.read(getClass().getResourceAsStream(filePath));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        setSolidAread(new Ellipse2D.Float(gridX - (float) (width*0.75/2), gridY - (float) (height*0.75/2), (float) (width*0.75), (float) (height*0.75)));
    }
    
}