package project;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseEvent;
import java.lang.ref.WeakReference;

import javax.swing.JPanel;
import javax.swing.event.MouseInputListener;

public class GamePanel extends JPanel implements Runnable, MouseInputListener{
    //setup
    int gridWidth = 1280;
    int gridHeight = 704;
    Thread updateThread;
    Thread drawThread;
    int mapWidth = 20;
    int mapHeight = 22;
    int tileWidth = 64;
    int tileHeight = 32;
    int maxRadius = 212;
    GridNode gridNodes[][] = new GridNode[gridWidth][gridHeight];
    int resourcesCollected = 0;
    int nextEntityID = 0;
    //KeyHandler keyHandler= new KeyHandler();
    MapLoader mapLoader = new MapLoader(this);
    Pathing pathing;
    WeakReference<Entity> selected;

    //constructor
    public GamePanel () {
        this.setPreferredSize(new Dimension(1280,704));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);
        this.setFocusable(true);
        this.resourcesCollected++;
        this.nextEntityID++;

        //test entity
        for (int i=0; i < gridWidth; i++){
            for (int j=0; j < gridHeight; j++){
                gridNodes[i][j] = new GridNode();
            }
        }
        Entity testE1 = new Entity(nextEntityID, true, 100, 100);
        this.nextEntityID++;
        Entity testE2 = new Entity(nextEntityID, true, 100, 300);
        this.nextEntityID++;
        selected = new WeakReference<>(testE2);
        Base testB = new Base(nextEntityID, true, 100,600);
        this.nextEntityID++;
        gridNodes[100][600].contained = testB;
        gridNodes[100][100].contained = testE1;
        gridNodes[100][300].contained = testE2;
        pathing = new Pathing();
    }
    //implement Runnable
    @Override
    public void run() {
        double drawInterval = 1000000000 / 20;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;
        while (updateThread != null) {
            currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            lastTime = currentTime;
            if (delta >= 1 && Thread.currentThread().getName().equals("update")){
                update(delta);
                delta--;
            }
            else if (Thread.currentThread().getName().equals("draw")) {
                repaint();
            }
        }
    }
    public void startThread() {
        updateThread = new Thread(this,"update");
        updateThread.start();
        drawThread = new Thread(this, "draw");
        drawThread.start();
    }
    //update logic
    public void update(double delta){
        for (int i=0; i < gridWidth - 1; i++){
            for (int j=0; j < gridHeight; j++){
                if(gridNodes[i][j] != null){gridNodes[i][j].update(pathing, delta, this);}
            }
        }
    }
    //draw
    @Override
    public void paintComponent(Graphics g) {
        //paint component
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D)g;
        //draw background
        for (int i=0; i < mapWidth; i++){
            for (int j=0; j < mapHeight; j++){
                mapLoader.tile[mapLoader.starsTileNum[i][j]].draw(g2, i*tileWidth, j*tileHeight);
                mapLoader.tile[mapLoader.mapTileNum[i][j]].draw(g2, i*tileWidth, j*tileHeight);
            }
        }
        //draw unit
        for (int i=0; i < gridWidth - 1; i++){
            for (int j=0; j < gridHeight; j++){
                if (gridNodes[i][j] != null) {
                    if (gridNodes[i][j].contained != null) {
                    gridNodes[i][j].contained.draw(g2,this);}
                }
            }
        }
        //draw UI
        //end
        g2.dispose();
    }
    //move unit
    public void moveUnit (int[] startPoint, int[] endPoint) {
        if (startPoint[0] != endPoint[0] && startPoint[1] != endPoint[1] && gridNodes[startPoint[0]][startPoint[1]].contained != null) {
            gridNodes[endPoint[0]][endPoint[1]].contained = gridNodes[startPoint[0]][startPoint[1]].contained;
            gridNodes[startPoint[0]][startPoint[1]].contained = null;   
        }
    }
    // //vision system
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
            if (location.x - maxRadius <0){minX = 0;}
            else {minX = location.x - maxRadius;}
            if (location.y - maxRadius <0){minY = 0;}
            else {minY = location.y - maxRadius;}
            if (location.x + maxRadius > gridWidth){maxX = gridWidth;}
            else {maxX = location.x + maxRadius;}
            if (location.y + maxRadius > gridHeight){maxY = gridHeight;}
            else {maxY = location.y + maxRadius;}
            for (int i = minX; i < maxX; i++) {
                for (int j = minY; j < maxY; j++) {
                    if (gridNodes[i][j].contained != null) {selected = new WeakReference<>(gridNodes[i][j].contained);}
                }
            }
            System.out.println("");
        }
        else if (e.getButton() == MouseEvent.BUTTON3) {
            if (selected != null) {
                selected.get().targetLocationX = e.getPoint().x;
                selected.get().targetLocationY = e.getPoint().y;
                selected.get().path = pathing.findPath(selected.get().gridX, selected.get().gridY, selected.get().targetLocationX, selected.get().targetLocationY);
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
}