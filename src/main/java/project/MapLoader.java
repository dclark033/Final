package project;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;

public class MapLoader {
    String mapPath;
    String starsPath;
    GamePanel gamePanel;
    Tile[] tile;
    int mapTileNum[][] = new int[20][22];
    int starsTileNum[][] = new int[20][22];

    @SuppressWarnings({"UseSpecificCatch", "CallToPrintStackTrace"})
    public MapLoader (GamePanel gp) {
        gamePanel = gp;
        mapTileNum = new int[gamePanel.mapWidth][gamePanel.mapHeight];
        tile = new Tile[11];
        mapPath = "/map.txt";
        starsPath = "/stars.txt";

        //load empty space
        tile[0] = new Tile("/Transparent.png");
        //load asteroids images
        tile[1] = new Tile("/Asteroids/Center1.png");
        tile[2] = new Tile("/Asteroids/Bottom left.png");
        tile[3] = new Tile("/Asteroids/Bottom right.png");
        tile[4] = new Tile("/Asteroids/Top left.png");
        tile[5] = new Tile("/Asteroids/Top right.png");

        //nebula
        tile[6] = new Tile("/Stars/1.png");
        tile[7] = new Tile("/Stars/2.png");
        tile[8] = new Tile("/Stars/3.png");
        tile[9] = new Tile("/Stars/4.png");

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
            // System.out.print
        } catch (Exception e) {
            e.printStackTrace();
        }

        //read stars file
        try {
            InputStream is = getClass().getResourceAsStream(starsPath);
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            int col = 0;
            int row = 0;
            while (col < gamePanel.mapWidth && row < gamePanel.mapHeight) {
                String line = br.readLine();

                while (col < gamePanel.mapWidth) {
                    String numbers[] = line.split(",");
                    int num = Integer.parseInt(numbers[col]);
                    starsTileNum[col][row] = num;
                    col ++;
                }
                if (col == gamePanel.mapWidth) {
                    col = 0;
                    row ++;
                }
            }
            // System.out.print
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}