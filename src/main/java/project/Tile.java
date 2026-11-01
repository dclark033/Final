package project;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

public class Tile {
    String path;
    BufferedImage image;


    @SuppressWarnings("CallToPrintStackTrace")
    public Tile (String s) {
        path = s;
        try {
            image = ImageIO.read(getClass().getResourceAsStream(path));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public void draw(Graphics2D graphics, int screenX, int screenY){
        graphics.drawImage(image, screenX, screenY, null);
    }
}