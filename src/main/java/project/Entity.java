package project;

import java.awt.Graphics2D;
import java.util.ArrayList;

public class Entity {
    public int id;
    public boolean visible = true;
    public boolean playerUnit = true;
    public int visionRadius = 10;
    public int radius = 1;
    public ArrayList<PathingNode> path;
    public Entity (int i, boolean player) {
        id = i;
        playerUnit = player;
    }
    public void update(){}
    public void draw(Graphics2D graphics, GamePanel gamePanel){}
}