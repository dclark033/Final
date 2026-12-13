package project;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.Timer;

public class UI extends JPanel implements ActionListener {
    GamePanel gamePanel;
    int width = 2560;
    int height = 320;
    MiniMap miniMap;
    JPanel orderButtons;
    JPanel mainPanel;
    JPanel resources;
    JPanel unitsFrame;

    @SuppressWarnings("Convert2Lambda")
    public UI (GamePanel g) {
        super();
        //setup UI container
        this.setPreferredSize(new Dimension(width, height));
        this.setBackground(Color.DARK_GRAY);
        this.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        gamePanel = g;

        //setup sub-containers
        miniMap = new MiniMap(gamePanel);
        miniMap.setPreferredSize(new Dimension(320,320));
        miniMap.setBackground(Color.BLACK);

        mainPanel = new JPanel();
        mainPanel.setPreferredSize(new Dimension(width-320, 320));
        mainPanel.setBackground(Color.BLACK);
        mainPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));

        resources = new JPanel();
        resources.setPreferredSize(new Dimension(width - 320, 20));
        resources.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));

        orderButtons = new JPanel();
        orderButtons.setPreferredSize(new Dimension(100,300));
        orderButtons.setBackground(Color.DARK_GRAY);
        orderButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));

        unitsFrame = new JPanel();
        unitsFrame.setPreferredSize(new Dimension(width-320-100, 300));
        unitsFrame.setBackground(Color.GRAY);
        unitsFrame.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));

        mainPanel.add(resources);
        mainPanel.add(orderButtons);
        mainPanel.add(unitsFrame);

        //add sub-containers to UI container
        this.add(miniMap);
        this.add(mainPanel);

        //add buttons to button container
        JButton attack = new JButton();
        attack.setPreferredSize(new Dimension(100, 300/4));
        JButton patrol = new JButton();
        patrol.setPreferredSize(new Dimension(100, 300/4));
        JButton stop = new JButton();
        stop.setPreferredSize(new Dimension(100, 300/4));
        JButton move = new JButton();
        move.setPreferredSize(new Dimension(100, 300/4));
        orderButtons.add(attack, BorderLayout.CENTER);
        orderButtons.add(patrol, BorderLayout.CENTER);
        orderButtons.add(stop, BorderLayout.CENTER);
        orderButtons.add(move, BorderLayout.CENTER);

        //add images to buttons
        attack.setIcon(new ImageIcon(loadImage("/icons/attack.png")));
        patrol.setIcon(new ImageIcon(loadImage("/icons/attackMove.png")));
        stop.setIcon(new ImageIcon(loadImage("/icons/stop.png")));
        move.setIcon(new ImageIcon(loadImage("/icons/move.png")));

        //add actionlisteners to order buttons
        attack.addActionListener((ActionEvent e) -> {
                    gamePanel.handleKeyPress(KeyEvent.VK_A);
                });
        stop.addActionListener((ActionEvent e) -> {
                    gamePanel.handleKeyPress(KeyEvent.VK_S);
                });
        patrol.addActionListener((ActionEvent e) -> {
                    gamePanel.handleKeyPress(KeyEvent.VK_R);
                });
        move.addActionListener((ActionEvent e) -> {
                    gamePanel.handleKeyPress(KeyEvent.VK_M);
                });


        //test unitcard 
        addSelected(); 
        

        //update
        Timer t = new Timer(500, this);
        t.start();
    }
    @SuppressWarnings("CallToPrintStackTrace")
    private Image loadImage (String path) {
        Image img = null;
        try {
            img = ImageIO.read(getClass().getResource(path));            
        } catch (IOException e) {
            e.printStackTrace();
        }
        return img;
    }

    final void addSelected () {
        Point location = new Point(gamePanel.selected[0]);
        if (gamePanel.gridNodes[location.x][location.y].contained != null) {
            String name = gamePanel.gridNodes[location.x][location.y].contained.getName();
            int maxHealth = gamePanel.gridNodes[location.x][location.y].contained.maxHealth;
            int currentHealth = gamePanel.gridNodes[location.x][location.y].contained.currentHealth;
            
            
            //base buttons
            if (gamePanel.gridNodes[gamePanel.selected[0].x][gamePanel.selected[0].y].contained.getName().equals("base")) {
                //base unit building buttons
                JButton large = new JButton();
                large.setPreferredSize(new Dimension(100, 150));
                JButton medium = new JButton();
                medium.setPreferredSize(new Dimension(100, 150));
                JButton small = new JButton();
                small.setPreferredSize(new Dimension(100, 150));
                large.setIcon(new ImageIcon(loadImage("/triangle/4.png").getScaledInstance(100, 50, Image.SCALE_DEFAULT)));
                medium.setIcon(new ImageIcon(loadImage("/Medium/4.png").getScaledInstance(100, 50, Image.SCALE_DEFAULT)));
                small.setIcon(new ImageIcon(loadImage("/small/4.png")));
                //add action listeners to buttons 
                large.addActionListener((ActionEvent e) -> {
                    gamePanel.handleKeyPress(KeyEvent.VK_Q);
                });
                medium.addActionListener((ActionEvent e) -> {
                    gamePanel.handleKeyPress(KeyEvent.VK_W);
                });
                small.addActionListener((ActionEvent e) -> {
                    gamePanel.handleKeyPress(KeyEvent.VK_E);
                });
                int percent = (120 - gamePanel.gridNodes[gamePanel.selected[0].x][gamePanel.selected[0].y].contained.getTimer()) / 120;
                UnitCard unitCard = new UnitCard(name, maxHealth, currentHealth, percent);
                unitsFrame.add(unitCard);
                unitsFrame.add(large);
                unitsFrame.add(medium);
                unitsFrame.add(small);
            }
            else {
                UnitCard unitCard = new UnitCard(name, maxHealth, currentHealth, -1);
                unitsFrame.add(unitCard);
            }
        }
    }

    void addResources () {
        JLabel resourcesIcon = new JLabel(new ImageIcon(loadImage("/icons/ingot.png")));
        JLabel resourcesAmount = new JLabel("     " + gamePanel.resourcesCollected);
        JLabel time = new JLabel("     " + gamePanel.testDelta);
        resources.add(resourcesIcon);
        resources.add(resourcesAmount);
        resources.add(time);
    }

   public void update () {
        //update resources
        resources.removeAll();
        addResources();

        //update mainPanel
        unitsFrame.removeAll();
        addSelected();

        //trigger repaint
        revalidate();
        repaint();
   }
   
    @Override
    public void actionPerformed(ActionEvent e) {
        update();
    }
}

class UnitCard extends JPanel {
    JLabel unitIcon;
    JProgressBar healthBar;
    JLabel text;
    JProgressBar queue;

    public UnitCard (String name, int healthMax, int healthCurrent, int percent) {
        this.setLayout(new GridLayout(4, 1));
        this.setPreferredSize(new Dimension(100,150));
        text = new JLabel(name, JLabel.CENTER);
        healthBar = new JProgressBar(0, healthMax);
        healthBar.setValue(healthCurrent);
        healthBar.setPreferredSize(new Dimension(100, 20));
        unitIcon = new JLabel(new ImageIcon(loadImage("/icons/entity.png")));
        this.add(unitIcon);
        this.add(text);
        this.add(healthBar);
        if (percent != -1) {
            queue = new JProgressBar(percent, 100);
            this.add(queue);
        }
    }

    @SuppressWarnings("CallToPrintStackTrace")
    private Image loadImage (String path) {
        Image img = null;
        try {
            img = ImageIO.read(getClass().getResource(path));            
        } catch (IOException e) {
            e.printStackTrace();
        }
        return img;
    }
}

class MiniMap extends JPanel {
    GamePanel gamePanel;
    public MiniMap (GamePanel g) {
        gamePanel = g;
    }

    @Override 
    public void paintComponent (Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D)g;

        //draw tiles
        g2.setColor(new Color(46,22,5));
        for (int i = 0; i < gamePanel.mapWidth; i++) {
            for (int j = 0; j < gamePanel.mapHeight; j++) {
                if (gamePanel.mapLoader.mapTileNum[i][j] == 1 || gamePanel.mapLoader.mapTileNum[i][j] == 2 || gamePanel.mapLoader.mapTileNum[i][j] == 3) {
                    g2.draw(new Rectangle(i * 4, j * 2, 4, 2));
                }
                if (gamePanel.mapLoader.mapTileNum[i][j] == 4) {
                    int[] xpoints = {0,4,4};
                    int[] ypoints = {0,0,2};
                    Polygon triangle = new Polygon(xpoints,ypoints,3);
                    triangle.translate(i * 4, j * 2);
                    g2.draw(triangle);
                }
                if (gamePanel.mapLoader.mapTileNum[i][j] == 5) {
                    int[] xpoints = {0,4,0};
                    int[] ypoints = {0,0,2};
                    Polygon triangle = new Polygon(xpoints,ypoints,3);
                    triangle.translate(i * 4, j * 2);
                    g2.draw(triangle);
                }
                if (gamePanel.mapLoader.mapTileNum[i][j] == 6) {
                    int[] xpoints = {4,0,4};
                    int[] ypoints = {0,2,2};
                    Polygon triangle = new Polygon(xpoints,ypoints,3);
                    triangle.translate(i * 4, j * 2);
                    g2.draw(triangle);
                }
                if (gamePanel.mapLoader.mapTileNum[i][j] == 7) {
                    int[] xpoints = {0,0,4};
                    int[] ypoints = {0,2,2};
                    Polygon triangle = new Polygon(xpoints,ypoints,3);
                    triangle.translate(i * 4, j * 2);
                    g2.draw(triangle);
                }
            }
        }
        //draw units
        g2.setColor(Color.gray);
        for (int i = 0; i < gamePanel.gridWidth; i++) {
            for (int j = 0; j < gamePanel.gridHeight; j++) {
                if (gamePanel.gridNodes[i][j].contained != null) {
                    if (gamePanel.gridNodes[i][j].contained.playerUnit) {g2.setColor(Color.GREEN);}
                    else if (!gamePanel.gridNodes[i][j].contained.playerUnit && gamePanel.gridNodes[i][j].contained.getName().equals("resourceNode")) {g2.setColor(Color.orange);}
                    else {g2.setColor(Color.red);}
                    if (gamePanel.gridNodes[i][j].contained.visible) {
                        g2.draw(new Rectangle(i / 16, j / 16, 1, 1));
                    }
                    g2.setColor(Color.gray);
                }
            }
        }

        g2.dispose();
    }
}