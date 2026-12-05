package project;

import java.awt.Point;
import java.awt.Polygon;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

public class MapLoader {
    String mapPath;
    String starsPath;
    GamePanel gamePanel;
    Tile[] tile;
    int mapTileNum[][];
    int starsTileNum[][];

    @SuppressWarnings({"UseSpecificCatch", "CallToPrintStackTrace"})
    public MapLoader (GamePanel gp, Pathing pathing) {
        gamePanel = gp;
        mapTileNum = new int[gamePanel.mapWidth][gamePanel.mapHeight];
        starsTileNum = new int[gamePanel.mapWidth][gamePanel.mapHeight];
        tile = new Tile[12];
        mapPath = "/map.txt";
        starsPath = "/stars.txt";

        //load empty space
        tile[0] = new Tile("/Transparent.png", new Polygon());
        //load asteroid tiles
        int[] xpoints = {0,64,64,0};
        int[] ypoints = {0,0,32,32};
        tile[1] = new Tile("/Asteroids/Center1.png",new Polygon(xpoints,ypoints,4));
        tile[2] = new Tile("/Asteroids/Center2.png",new Polygon(xpoints,ypoints,4));
        tile[3] = new Tile("/Asteroids/Center3.png",new Polygon(xpoints,ypoints,4));
        tile[4] = new Tile("/Asteroids/Bottom left.png", new Polygon(xpoints,ypoints,3));
        xpoints[0] = 0;
        xpoints[1] = 64;
        xpoints[2] = 0;
        ypoints[0] = 0;
        ypoints[1] = 0;
        ypoints[2] = 32;
        tile[5] = new Tile("/Asteroids/Bottom right.png", new Polygon(xpoints,ypoints,3));
        xpoints[0] = 64;
        xpoints[1] = 0;
        xpoints[2] = 64;
        ypoints[0] = 0;
        ypoints[1] = 32;
        ypoints[2] = 32;
        tile[6] = new Tile("/Asteroids/Top left.png", new Polygon(xpoints,ypoints,3));
        xpoints[0] = 0;
        xpoints[1] = 0;
        xpoints[2] = 64;
        ypoints[0] = 0;
        ypoints[1] = 32;
        ypoints[2] = 32;
        tile[7] = new Tile("/Asteroids/Top right.png", new Polygon(xpoints,ypoints,3));

        //stars
        tile[8] = new Tile("/Stars/1.png",new Polygon());
        tile[9] = new Tile("/Stars/2.png",new Polygon());
        tile[10] = new Tile("/Stars/3.png",new Polygon());
        tile[11] = new Tile("/Stars/4.png",new Polygon());

        //read map file
        try {
            InputStream is = getClass().getResourceAsStream(mapPath);
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            int col = 0;
            int row = 0;
            while (col < gamePanel.mapWidth && row < gamePanel.mapHeight) {
                String line = br.readLine();

                while (col < gamePanel.mapWidth) {
                    String numbers[] = line.split(",");
                    int num = Integer.parseInt(numbers[col]);
                    mapTileNum[col][row] = num;
                    col ++;
                }
                if (col == gamePanel.mapWidth) {
                    col = 0;
                    row ++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        //read stars file
        try {
            InputStream is = getClass().getResourceAsStream(starsPath);
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            int col = 0;
            int row = 0;
            while (col < (gamePanel.frameWidth / gamePanel.tileWidth) && row < (gamePanel.frameHeight / gamePanel.tileHeight)+4) {
                String line = br.readLine();

                while (col < (gamePanel.frameWidth / gamePanel.tileWidth)) {
                    String numbers[] = line.split(",");
                    int num = Integer.parseInt(numbers[col]);
                    starsTileNum[col][row] = num;
                    col ++;
                }
                if (col == (gamePanel.frameWidth / gamePanel.tileWidth)) {
                    col = 0;
                    row ++;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        //set pathing asteroid flags true
        for (int i=0; i< gamePanel.mapWidth; i++) {
            for (int j=0; j< gamePanel.mapHeight; j++) {
                if (mapTileNum[i][j] != 0) {
                    //move polygon
                    tile[mapTileNum[i][j]].solidArea.translate(i*gamePanel.tileWidth, j*gamePanel.tileHeight);

                    //add vertexes to pathing.corners
                    Boolean left = false;
                    Boolean right = false;
                    Boolean up = false;
                    Boolean down = false;
                    Boolean upLeft = false;
                    Boolean upRight = false;
                    Boolean downLeft = false;
                    Boolean downRight = false;
                    Boolean inside = false;
                    if (i - 1 > 0 && mapTileNum[i-1][j] != 0) {left = true;}
                    else if (i - 1 <= 0) {left = true;}
                    if (i + 1 < gamePanel.mapWidth && mapTileNum[i+1][j] != 0) {right = true;}
                    else if (i + 1 >= gamePanel.mapWidth) {right = true;}
                    if (j -1 > 0 && mapTileNum[i][j-1] != 0) {up = true;}
                    else if (j - 1 <= 0) {up = true;}
                    if (j + 1 < gamePanel.mapHeight && mapTileNum[i][j+1] != 0) {down = true;}
                    else if (j + 1 >= gamePanel.mapWidth) {down = true;}
                    if (i-1 > 0 && j-1 > 0 && mapTileNum[i-1][j-1] != 0) { upLeft = true;}
                    else if (i-1 <= 0 || j-1 <= 0) {upLeft = true;}
                    if (i-1 > 0 && j+1 < gamePanel.mapHeight && mapTileNum[i-1][j+1] != 0) { downLeft = true;}
                    else if (i-1 <= 0 || j+1 >= gamePanel.mapHeight) {downLeft = true;}
                    if (i+1 < gamePanel.mapWidth && j-1 > 0 && mapTileNum[i+1][j-1] != 0) { upRight = true;}
                    else if (i+1 > gamePanel.mapWidth || j-1 <= 0) {upRight = true;}
                    if (i+1 < gamePanel.mapWidth && j+1 < gamePanel.mapHeight && mapTileNum[i+1][j+1] != 0) { downRight = true;}
                    else if (i+1 >= gamePanel.mapWidth || j+1 >= gamePanel.mapHeight) {downRight = true;}
                    if (left && right && down && up && upLeft && upRight && downLeft && downRight) {inside = true;}
                    if (inside) {}
                    else if (mapTileNum[i][j] != 6 && (!up || !left)) {
                        Point vertex = new Point(tile[mapTileNum[i][j]].solidArea.xpoints[2], tile[mapTileNum[i][j]].solidArea.ypoints[2]);
                        pathing.corners.add(vertex);
                    }
                    else if (mapTileNum[i][j] != 4 && (!left || !down)) {
                        Point vertex = new Point(tile[mapTileNum[i][j]].solidArea.xpoints[0], tile[mapTileNum[i][j]].solidArea.ypoints[0]);
                        pathing.corners.add(vertex);
                    }
                    else if (mapTileNum[i][j] != 7 && (!up || !right)) {
                        Point vertex = new Point(tile[mapTileNum[i][j]].solidArea.xpoints[2], tile[mapTileNum[i][j]].solidArea.ypoints[2]);
                        pathing.corners.add(vertex);
                    }
                    else if (mapTileNum[i][j] != 5 && (!right || !down)) {
                        Point vertex = new Point(tile[mapTileNum[i][j]].solidArea.xpoints[2], tile[mapTileNum[i][j]].solidArea.ypoints[2]);
                        pathing.corners.add(vertex);
                    }
                    else {
                        for (int t=0; t < tile[mapTileNum[i][j]].solidArea.npoints; t++) {
                            Point vertex = new Point(tile[mapTileNum[i][j]].solidArea.xpoints[t], tile[mapTileNum[i][j]].solidArea.ypoints[t]);
                            pathing.corners.add(vertex);
                        }
                    }

                    //test intersect
                    for (int x=0; x< gamePanel.tileWidth; x++){
                        for (int y=0; y<gamePanel.tileHeight; y++){
                            int pointX = i*gamePanel.tileWidth + x;
                            int pointY = j*gamePanel.tileHeight + y;
                            if (tile[mapTileNum[i][j]].solidArea.intersects(pathing.nodes[pointX][pointY].collider)) {
                                pathing.nodes[pointX][pointY].setAsteroid();
                                pathing.nodes[pointX][pointY].setAsteroidFlag();
                            }
                        }
                    }

                    //reset move polygon
                    tile[mapTileNum[i][j]].solidArea.translate(-i*gamePanel.tileWidth, -j*gamePanel.tileHeight);
                }
            }
        }
        //remove duplicates in pathing.corners
        pathing.removeDuplicateCorners();
    }
}