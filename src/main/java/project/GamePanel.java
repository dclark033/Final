package project;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.MouseInfo;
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
    private int nextEntityID = 0;
    Pathing pathing;
    MapLoader mapLoader;
    Point selected[] = new Point[5];
    SoundPlayer sound = new SoundPlayer();
    int clickcooldown = 1;
    int frameWidth;
    int frameHeight;
    Point cameraPosition;
    boolean cameraLeft = false;
    boolean cameraRight = false;
    boolean cameraUp = false;
    boolean cameraDown = false;
    Boolean orderKeyPressed = false;
    int orderKeyCode = KeyEvent.VK_M;
    int cameraSpeed = 40;

    //test runspeed
    public String testDelta = "";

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
        for (int i=0; i < gridWidth; i++){
            for (int j=0; j < gridHeight; j++){
                gridNodes[i][j] = new GridNode();
            }
        }


        //add starter ship and base
        Small testE3 = new Small(getNextEntityID(), true, 500, 300);
        testE3.setOrder(new Patrol(KeyEvent.VK_R, "patrol",new Point(1180,300), new Point (1180, 300), new Point (500,300)));
        gridNodes[500][300].contained = testE3;
        Base testB = new Base(getNextEntityID(), true, 100,300);
        selected[0] = new Point(100,300);
        gridNodes[100][300].contained = testB;

        //add enemies
        Entity testE1 = new Entity(getNextEntityID(), false, 2560, 1120);
        testE1.setOrder(new Patrol(KeyEvent.VK_R, "patrol",new Point(2560,1120), new Point (2560, 1120), new Point (2560,2140)));
        Medium testE2 = new Medium(getNextEntityID(), false, 2460, 1020);
        testE2.setOrder(new Patrol(KeyEvent.VK_R, "patrol",new Point(2460,1020), new Point (2460, 1020), new Point (2560,300)));
        Base testB2 = new Base(getNextEntityID(), false, 4920, 2040);
        gridNodes[2560][1120].contained = testE1;
        gridNodes[2460][1020].contained = testE2;
        gridNodes[4920][2040].contained = testB2;
        
        //add resource nodes
        ResourceNode testR1 = new ResourceNode(getNextEntityID(), false, 1300, 100);
        gridNodes[1300][100].contained = testR1;
        ResourceNode testR2 = new ResourceNode(getNextEntityID(), false, 448, 2010);
        gridNodes[448][2010].contained = testR2;
        ResourceNode testR3 = new ResourceNode(getNextEntityID(), false, 4672, 230);
        gridNodes[4672][230].contained = testR3;
        ResourceNode testR4 = new ResourceNode(getNextEntityID(), false, 3840, 2140);
        gridNodes[3840][2140].contained = testR4;
        
        
        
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
        //update units
        ArrayList<int[]> needUpdate = new ArrayList<>();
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

        //update frame size
        frameHeight = this.getHeight();
        frameWidth = this.getWidth();

        //check if mouse at edge of screen
         int mouseX = MouseInfo.getPointerInfo().getLocation().x;
        int mouseY = MouseInfo.getPointerInfo().getLocation().y;
        Boolean mouseLeft = false;
        Boolean mouseRight = false;
        Boolean mouseUp = false;
        Boolean mouseDown = false;
        if (mouseX <= 30 && mouseY > 20) {mouseLeft = true;}
        if (mouseX >= frameWidth - 30 && mouseY > 20) {mouseRight = true;}
        if (mouseY <= 60 && mouseY > 20) {mouseUp = true;}
        if (mouseY >= frameHeight - 30 && mouseY < frameHeight + 20) {mouseDown = true;}
        

        //move camera
        if ((cameraUp || mouseUp) && cameraPosition.y > (frameHeight / 2) + cameraSpeed) {cameraPosition.y-= 10;}
        if ((cameraDown || mouseDown) && cameraPosition.y < gridHeight - (frameHeight / 2) - cameraSpeed) {cameraPosition.y+= 10;}
        if ((cameraLeft || mouseLeft) && cameraPosition.x > (frameWidth / 2) + cameraSpeed) {cameraPosition.x-= 10;}
        if ((cameraRight || mouseRight) && cameraPosition.x < gridWidth - (frameWidth / 2) - cameraSpeed) {cameraPosition.x+= 10;}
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
        topLeft.x = topLeft.x / tileWidth;
        topLeft.y = topLeft.y / tileHeight;
        int maxX = topLeft.x + (frameWidth / tileWidth);
        int maxY = topLeft.y + (frameHeight / tileHeight);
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
            if (startPoint[0] == selected[0].x && startPoint[1] == selected[0].y) {
                selected[0].x = endPoint[0];
                selected[0].y = endPoint[1];
            }
            if (gridNodes[endPoint[0]][endPoint[1]].contained.gridX != endPoint[0] || gridNodes[endPoint[0]][endPoint[1]].contained.gridY != endPoint[1]) {
                System.out.println("mismatch grid x:" + endPoint[0] + " Y:" + endPoint[1] + "entity x:" + gridNodes[endPoint[0]][endPoint[1]].contained.gridX + " y:" + gridNodes[endPoint[0]][endPoint[1]].contained.gridY);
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

    public final int getNextEntityID () {
        nextEntityID++;
        return nextEntityID;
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
            Point gridPoint = new Point(cameraPosition.x - (frameWidth / 2) + e.getPoint().x, cameraPosition.y - (frameHeight / 2) + e.getPoint().y);
            if (orderKeyPressed) {
                if (gridNodes[selected[0].x][selected[0].y].contained != null) {
                    switch (orderKeyCode) {
                        case KeyEvent.VK_A : {
                            Attack order = new Attack(orderKeyCode, "atttack", gridPoint, 1);
                            gridNodes[selected[0].x][selected[0].y].contained.setOrder(order);
                            break;
                        }
                        case KeyEvent.VK_R : {
                            Point currentLocation = new Point(gridNodes[selected[0].x][selected[0].y].contained.gridX,
                                                                gridNodes[selected[0].x][selected[0].y].contained.gridY
                                                            );
                            Patrol order = new Patrol(orderKeyCode, "patrol", selected[0], gridPoint, currentLocation);
                            gridNodes[selected[0].x][selected[0].y].contained.setOrder(order);
                            break;
                        }
                        case KeyEvent.VK_S : {
                            gridNodes[selected[0].x][selected[0].y].contained.handleKeyPress(KeyEvent.VK_S);
                            break;
                        }
                        case KeyEvent.VK_M : {
                            Move order = new Move(orderKeyCode, "move", gridPoint);
                            gridNodes[selected[0].x][selected[0].y].contained.setOrder(order);
                            break;
                        }
                    }
                }
                orderKeyPressed = false;
            }
            else {
                int minX;
                int minY;
                int maxX;
                int maxY;
                if (gridPoint.x - maxRadius < 0){minX = 0;}
                else {minX = gridPoint.x - maxRadius;}
                if (gridPoint.y - maxRadius < 0){minY = 0;}
                else {minY = gridPoint.y - maxRadius;}
                if (gridPoint.x + maxRadius > gridWidth){maxX = gridWidth;}
                else {maxX = gridPoint.x + maxRadius;}
                if (gridPoint.y + maxRadius > gridHeight){maxY = gridHeight;}
                else {maxY = gridPoint.y + maxRadius;}
                for (int i = minX; i < maxX; i++) {
                    for (int j = minY; j < maxY; j++) {
                        if (gridNodes[i][j].contained != null) {
                            selected[0].x = i;
                            selected[0].y = j;
                        }
                    }
                }
            }
        }
        else if (e.getButton() == MouseEvent.BUTTON3) {
            Point gridPoint = new Point(cameraPosition.x - (frameWidth / 2) + e.getPoint().x, cameraPosition.y - (frameHeight / 2) + e.getPoint().y);
            if (gridNodes[selected[0].x][selected[0].y].contained != null && clickcooldown <= 0) {
                gridNodes[selected[0].x][selected[0].y].contained.setOrder(new Move(KeyEvent.VK_M, "move", gridPoint));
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
            case KeyEvent.VK_NUMPAD2 : {
                cameraDown = true;
                break;
            }
            case KeyEvent.VK_NUMPAD4 : {
                cameraLeft = true;
                break;
            }
            case KeyEvent.VK_NUMPAD6 : {
                cameraRight = true;
                break;
            }
            case KeyEvent.VK_NUMPAD8 : {
                cameraUp = true;
                break;
            }
            default : {break;}
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        //check orders
        switch (code) {
            case KeyEvent.VK_A : {orderKeyCode = code; orderKeyPressed = true; break;}
            case KeyEvent.VK_R : {orderKeyCode = code; orderKeyPressed = true; break;}
            case KeyEvent.VK_M : {orderKeyCode = code; orderKeyPressed = true; break;}
        }
        //check camera
        switch (code) {
            case KeyEvent.VK_NUMPAD2 : {cameraDown = false;}
            case KeyEvent.VK_NUMPAD4 : {cameraLeft = false;}
            case KeyEvent.VK_NUMPAD6 : {cameraRight = false;}
            case KeyEvent.VK_NUMPAD8 : {cameraUp = false;}
            default : {}
        }
        //pass to selected entity
        if (gridNodes[selected[0].x][selected[0].y].contained != null) {gridNodes[selected[0].x][selected[0].y].contained.handleKeyPress(code);}
    }

    public void playSound () {
        sound.setFile();
        sound.play();
    }

    public void handleKeyPress (int code) {
        switch (code) {
            case KeyEvent.VK_A : {orderKeyCode = code; orderKeyPressed = true;}
            case KeyEvent.VK_S : {
                gridNodes[selected[0].x][selected[0].y].contained.handleKeyPress(KeyEvent.VK_S);
                orderKeyPressed = false;
            }
            case KeyEvent.VK_R : {orderKeyCode = code; orderKeyPressed = true;}
            case KeyEvent.VK_M : {orderKeyCode = code; orderKeyPressed = true;}
        }
        
    }
}