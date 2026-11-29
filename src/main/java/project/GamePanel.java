package project;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.util.ArrayList;

import javax.swing.JPanel;
import javax.swing.event.MouseInputListener;

public class GamePanel extends JPanel implements Runnable, MouseInputListener, KeyListener{
    //setup
    Thread gameThread;
    int mapWidth = 80;
    int mapHeight = 70;
    int tileWidth = 64;
    int tileHeight = 32;
    int gridWidth = mapWidth * tileWidth;
    int gridHeight = mapHeight * tileHeight;
    int maxRadius = 106;
    GridNode gridNodes[][] = new GridNode[gridWidth][gridHeight];
    int resourcesCollected = 0;
    int nextEntityID = 0;
    Pathing pathing;
    MapLoader mapLoader;
    int[] selected = new int[2];
    SoundPlayer sound = new SoundPlayer();
    int clickcooldown = 1;
    int frameWidth;
    int frameHeight;
    Point cameraPosition;
    boolean cameraLeft = false;
    boolean cameraRight = false;
    boolean cameraUp = false;
    boolean cameraDown = false;

    //test runspeed
    String testDelta = "";

    //constructor
    public GamePanel () {
        this.setPreferredSize(new Dimension(2560,1120));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);
        this.setFocusable(true);
        frameWidth = 2560;
        frameHeight = 1049;
        cameraPosition = new Point(1280, 524);
        pathing = new Pathing(gridWidth,gridHeight);
        mapLoader  = new MapLoader(this,pathing);
        resourcesCollected++;
        nextEntityID++;
        

        //test entity
        for (int i=0; i < gridWidth; i++){
            for (int j=0; j < gridHeight; j++){
                gridNodes[i][j] = new GridNode();
            }
        }
        Entity testE1 = new Entity(nextEntityID, true, 1180, 600);
        testE1.targetLocationX = 100;
        testE1.targetLocationY = 100;
        this.nextEntityID++;
        Entity testE2 = new Entity(nextEntityID, true, 100, 600);
        testE2.targetLocationX = 1180;
        testE2.targetLocationY = 600;
        this.nextEntityID++;
        selected[0] = 100;
        selected[1] = 100;
        Base testB = new Base(nextEntityID, true, 100,300);
        this.nextEntityID++;
        ResourceNode testR = new ResourceNode(nextEntityID, false, 1180, 100);
        this.nextEntityID++;
        gridNodes[1180][100].contained = testR;
        gridNodes[100][300].contained = testB;
        gridNodes[1180][600].contained = testE1;
        gridNodes[100][600].contained = testE2;
    }
    //implement Runnable
    @Override
    public void run() {
        double drawInterval = 1000000000 / 60;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;
        while (gameThread != null) {
            currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            lastTime = currentTime;
            if (delta >= 1) {
                testDelta = Double.toString(delta);
                update(delta);
                repaint();
                delta = 0;
            }
            if (clickcooldown > 0) {clickcooldown -= delta;}
        }
    }
    
    public void startThread() {
        frameWidth = this.getWidth();
        frameHeight = this.getHeight();
        cameraPosition = new Point(frameWidth / 2, frameHeight / 2);
        gameThread = new Thread(this);
        gameThread.start();
    }
    
    //update logic
    public void update(double delta){
        ArrayList<int[]> needUpdate = new ArrayList();
        for (int i=0; i < gridWidth - 1; i++){
            for (int j=0; j < gridHeight; j++){
                if(gridNodes[i][j].contained != null){
                    int[] location = {i,j};
                    needUpdate.add(location);
                }
            }
        }
        for (int[] location : needUpdate) {
            if (location[0] != gridNodes[location[0]][location[1]].contained.gridX && location[1] != gridNodes[location[0]][location[1]].contained.gridY) {System.err.println("mismatch");}
            gridNodes[location[0]][location[1]].update(pathing,delta,this);
        }
        if (cameraUp && cameraPosition.y > (frameHeight / 2) + 10) {cameraPosition.y-= 10;}
        if (cameraDown && cameraPosition.y < gridHeight - (frameHeight / 2) - 10) {cameraPosition.y+= 10;}
        if (cameraLeft && cameraPosition.x > (frameWidth / 2) + 10) {cameraPosition.x-= 10;}
        if (cameraRight && cameraPosition.x < gridWidth - (frameWidth / 2) - 10) {cameraPosition.x+= 10;}
    }
    
    //draw
    @Override  
    public void paintComponent(Graphics g) {
        //paint component
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D)g;
        g2.setColor(Color.GRAY);
        //draw background
        for (int i=0; i <= (frameWidth / tileWidth); i++){
            for (int j=0; j <= (frameHeight / tileHeight + 2); j++){
                mapLoader.tile[mapLoader.starsTileNum[i][j]].draw(g2, i*tileWidth, j*tileHeight);
            }
        }
        //draw terrain
        Point topLeft = new Point(cameraPosition.x - (frameWidth/2), cameraPosition.y - (frameHeight / 2));
        topLeft.x = (int) (topLeft.x / tileWidth);
        topLeft.y = (int) (topLeft.y / tileWidth);
        int maxX = (int) (topLeft.x + (frameWidth / tileWidth));
        int maxY = (int) (topLeft.y + (frameHeight / tileHeight));
        for (int i = topLeft.x; i <= maxX; i ++) {
            for (int j = topLeft.y; j <= maxY; j++) {
                mapLoader.tile[mapLoader.mapTileNum[i][j]].draw(g2, i * tileWidth - cameraPosition.x + (frameWidth / 2), j * tileHeight - cameraPosition.y + (frameHeight / 2));
            }
        }

        //draw unit
        for (int i=cameraPosition.x - (frameWidth/2); i < cameraPosition.x + (frameWidth/2); i++){
            for (int j=cameraPosition.y - (frameHeight / 2); j < cameraPosition.y + (frameHeight / 2); j++){
                if (gridNodes[i][j] != null) {
                    if (gridNodes[i][j].contained != null) {
                    gridNodes[i][j].contained.draw(g2,this);}
                }
            }
        }
        //test corners
        pathing.draw(g2, this);
        //end
        g2.dispose();
    }
    
    //move unit
    public void moveUnit (int[] startPoint, int[] endPoint) {
        if (startPoint[0] != endPoint[0] || startPoint[1] != endPoint[1] && gridNodes[startPoint[0]][startPoint[1]].contained != null && gridNodes[endPoint[0]][endPoint[1]].contained == null) {
            gridNodes[endPoint[0]][endPoint[1]].contained = gridNodes[startPoint[0]][startPoint[1]].contained;
            gridNodes[endPoint[0]][endPoint[1]].contained.gridX = endPoint[0];
            gridNodes[endPoint[0]][endPoint[1]].contained.gridY = endPoint[1];
            gridNodes[startPoint[0]][startPoint[1]].contained = null;
            if (startPoint[0] == selected[0] && startPoint[1] == selected[1]) {
                selected[0] = endPoint[0];
                selected[1] = endPoint[1];
            }   
        }
    }
    
    //vision system
    public void checkVision(int radius, int x, int y) {
        for (int i= x- radius; i < x + radius -1; i++){
            for (int j= y - radius; j < y + radius -1; j++){
                if (gridNodes[i][j].contained != null) {
                    if (gridNodes[i][j].contained.playerUnit == true) {
                        gridNodes[i][j].contained.visible = true;
                        i = x + radius -1;
                        j = y + radius -1;
                    }
                }
            }
        }
    }

    public void addResources () {
        resourcesCollected++;
    }
    
    @Override
    public void mouseClicked(MouseEvent e) {
        //
    }

    @Override
    public void mousePressed(MouseEvent e) {
        //throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) {
            Point location = e.getPoint();
            int minX;
            int minY;
            int maxX;
            int maxY;
            if (location.x - maxRadius < 0){minX = 0;}
            else {minX = location.x - maxRadius;}
            if (location.y - maxRadius < 0){minY = 0;}
            else {minY = location.y - maxRadius;}
            if (location.x + maxRadius > gridWidth){maxX = gridWidth;}
            else {maxX = location.x + maxRadius;}
            if (location.y + maxRadius > gridHeight){maxY = gridHeight;}
            else {maxY = location.y + maxRadius;}
            for (int i = minX; i < maxX; i++) {
                for (int j = minY; j < maxY; j++) {
                    if (gridNodes[i][j].contained != null) {
                        selected[0] = i;
                        selected[1] = j;
                    }
                }
            }
        }
        else if (e.getButton() == MouseEvent.BUTTON3) {
            Point gridPoint = new Point(e.getLocationOnScreen().x - cameraPosition.x + (frameWidth / 2), e.getPoint().y - cameraPosition.y + (frameWidth / 2));
            if (gridNodes[selected[0]][selected[1]].contained != null && clickcooldown <= 0) {
                gridNodes[selected[0]][selected[1]].contained.targetLocationX = gridPoint.x;
                gridNodes[selected[0]][selected[1]].contained.targetLocationY = gridPoint.y;
                gridNodes[selected[0]][selected[1]].contained.path = pathing.findPath(gridNodes[selected[0]][selected[1]].contained.gridX, gridNodes[selected[0]][selected[1]].contained.gridY, gridNodes[selected[0]][selected[1]].contained.targetLocationX, gridNodes[selected[0]][selected[1]].contained.targetLocationY, gridNodes[selected[0]][selected[1]].contained.getSolidArea());
                clickcooldown = 5;
            }
        }
    }

    @Override
    public void mouseEntered(MouseEvent e) {
        //throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void mouseExited(MouseEvent e) {
        //throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        //throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        //throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void keyTyped(KeyEvent e) {
        //throw new UnsupportedOperationException("Not supported yet.");
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        switch (code) {
            case KeyEvent.VK_NUMPAD2 -> {cameraDown = true;}
            case KeyEvent.VK_NUMPAD4 -> {cameraLeft = true;}
            case KeyEvent.VK_NUMPAD6 -> {cameraRight = true;}
            case KeyEvent.VK_NUMPAD8 -> {cameraUp = true;}
            default -> {}
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        if (gridNodes[selected[0]][selected[1]].contained != null) {gridNodes[selected[0]][selected[1]].contained.handleKeyPress(code);}
        switch (code) {
            case KeyEvent.VK_NUMPAD2 -> {cameraDown = false;}
            case KeyEvent.VK_NUMPAD4 -> {cameraLeft = false;}
            case KeyEvent.VK_NUMPAD6 -> {cameraRight = false;}
            case KeyEvent.VK_NUMPAD8 -> {cameraUp = false;}
            default -> {}
        }
    }

    public void playSound () {
        sound.setFile();
        sound.play();
    }
}