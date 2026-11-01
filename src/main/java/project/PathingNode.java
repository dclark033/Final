package project;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;

@SuppressWarnings("LeakingThisInConstructor")
public class PathingNode extends JButton implements ActionListener {
    PathingNode parent;
    int col;
    int row;
    int gCost;
    int hCost;
    int fCost;
    boolean solid;
    boolean open;
    boolean checked;

    public PathingNode(int col, int row){
        this.col = col;
        this.row = row;
        this.fCost = 0;
        this.gCost = 0;
        this.hCost = 0;

        setBackground(Color.GRAY);
        setForeground(Color.BLACK);
        addActionListener(this);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        this.setSolid();        
    }

    public void setStart() {
        setBackground(Color.BLUE);
        setForeground(Color.WHITE);
        setText("Start");
    }
    public void setTarget() {
        setBackground(Color.YELLOW);
        setForeground(Color.BLACK);
        setText("Target");
    }
    public void setSolid() {
        setBackground(Color.DARK_GRAY);
        solid = true;
    }
    public void setOpen() {
        open = true;
    }
    public void setChecked() {
        checked = true;
    }
    public void setPath() {
        setBackground(Color.GREEN);
        setForeground(Color.WHITE);
    }
    public void reset() {
        if(!solid){setBackground(Color.GRAY);}
        if(!solid){setForeground(Color.BLACK);}
        fCost = 0;
        gCost = 0;
        hCost = 0;
        open = false;
        checked = false;
        parent = null;
    }
}