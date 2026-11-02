package project;

public class HardPoint {
    public String type;
    public int hitPointMax;
    public int currentHitPoints;
    
    public void HardPoint (String t, int hpMax) {
        type = t;
        hitPointMax = hpMax;
        currentHitPoints = hpMax;
    }
}