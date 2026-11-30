package project;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Point;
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
    JPanel miniMap;
    JPanel orderButtons;
    JPanel mainPanel;
    JPanel resources;

    @SuppressWarnings("Convert2Lambda")
    public UI (GamePanel g) {
        super();
        //setup UI container
        this.setPreferredSize(new Dimension(width, height));
        this.setBackground(Color.DARK_GRAY);
        this.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        this.gamePanel = g;

        //setup sub-containers
        this.resources = new JPanel();
        resources.setPreferredSize(new Dimension(width, 20));
        resources.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));

        this.miniMap = new JPanel();
        miniMap.setPreferredSize(new Dimension(300,300));
        miniMap.setBackground(Color.BLACK);

        this.orderButtons = new JPanel();
        orderButtons.setPreferredSize(new Dimension(100,300));
        orderButtons.setBackground(Color.DARK_GRAY);
        orderButtons.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));

        this.mainPanel = new JPanel();
        mainPanel.setPreferredSize(new Dimension(width-300-100, 300));
        mainPanel.setBackground(Color.GRAY);
        mainPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));

        //add sub-containers to UI container
        this.add(resources);
        this.add(miniMap);
        this.add(orderButtons);
        this.add(mainPanel);

        //add buttons to button container
        JButton attack = new JButton();
        attack.setPreferredSize(new Dimension(100, 300/4));
        JButton attackMove = new JButton();
        attackMove.setPreferredSize(new Dimension(100, 300/4));
        JButton stop = new JButton();
        stop.setPreferredSize(new Dimension(100, 300/4));
        JButton move = new JButton();
        move.setPreferredSize(new Dimension(100, 300/4));
        orderButtons.add(attack, BorderLayout.CENTER);
        orderButtons.add(attackMove, BorderLayout.CENTER);
        orderButtons.add(stop, BorderLayout.CENTER);
        orderButtons.add(move, BorderLayout.CENTER);

        //base unit building buttons
        JButton large = new JButton();
        large.setPreferredSize(new Dimension(100, 150));
        JButton medium = new JButton();
        medium.setPreferredSize(new Dimension(100, 150));
        JButton small = new JButton();
        small.setPreferredSize(new Dimension(100, 150));

        //add images to buttons
        attack.setIcon(new ImageIcon(loadImage("/icons/attack.png")));
        attackMove.setIcon(new ImageIcon(loadImage("/icons/attackMove.png")));
        stop.setIcon(new ImageIcon(loadImage("/icons/stop.png")));
        move.setIcon(new ImageIcon(loadImage("/icons/move.png")));
        large.setIcon(new ImageIcon(loadImage("/triangle/4.png")));
        medium.setIcon(new ImageIcon(loadImage("/Medium/4.png")));
        small.setIcon(new ImageIcon(loadImage("/small/4.png")));

        //add action listeners to buttons 
        large.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                gamePanel.handleKeyPress(KeyEvent.VK_Q);
            }
            
        });
        medium.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                gamePanel.handleKeyPress(KeyEvent.VK_W);
            }
            
        });
        small.addActionListener(new ActionListener() {

            @Override
            public void actionPerformed(ActionEvent e) {
                gamePanel.handleKeyPress(KeyEvent.VK_E);
            }
            
        });

        //test unitcard 
        addSelected(); 
        //base buttons
        if (gamePanel.gridNodes[gamePanel.selected[0].x][gamePanel.selected[0].y].contained.getName().equals("base")) {
            mainPanel.add(large);
            mainPanel.add(medium);
            mainPanel.add(small);
        }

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
            UnitCard unitCard = new UnitCard(name, maxHealth, currentHealth);
            mainPanel.add(unitCard);
        }
    }

    void addResources () {
        JLabel resourcesIcon = new JLabel(new ImageIcon(loadImage("/icons/ingot.png")));
        JLabel resourcesAmount = new JLabel(" " + gamePanel.resourcesCollected);
        JLabel time = new JLabel(" " + gamePanel.testDelta);
        resources.add(resourcesIcon);
        resources.add(resourcesAmount);
        resources.add(time);
    }

   public void update () {
        //update resources
        resources.removeAll();
        addResources();

        //update mainPanel
        mainPanel.removeAll();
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

    public UnitCard (String name, int healthMax, int healthCurrent) {
        this.setLayout(new GridLayout(3, 1));
        this.setPreferredSize(new Dimension(100,150));
        text = new JLabel(name, JLabel.CENTER);
        healthBar = new JProgressBar(0, healthMax);
        healthBar.setValue(healthCurrent);
        healthBar.setPreferredSize(new Dimension(100, 20));
        unitIcon = new JLabel(new ImageIcon(loadImage("/icons/entity.png")));
        this.add(unitIcon);
        this.add(text);
        this.add(healthBar);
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