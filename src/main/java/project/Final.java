/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package project;
import javax.swing.JFrame;

import static com.sun.java.accessibility.util.AWTEventMonitor.addMouseListener;

/**
 *
 * @author Dallin
 */
public class Final {

    public static void main(String[] args) {
        //create window
        JFrame window = new JFrame();
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setTitle("RTS Project");
        window.setExtendedState(JFrame.MAXIMIZED_BOTH);

        //create game panel
        GamePanel gamePanel = new GamePanel();

        //add mouse listener
        gamePanel.addMouseListener(gamePanel);
        addMouseListener(gamePanel);
        gamePanel.addKeyListener(gamePanel);

        //frame setup
        window.add(gamePanel);
        window.pack();
        window.setLocationRelativeTo(null);
        window.setVisible(true);
        window.setResizable(true);

        gamePanel.startThread();
    }
}
