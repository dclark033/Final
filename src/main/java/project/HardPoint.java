package project;

public class HardPoint {
    public String type;
    public int hitPointMax;
    public int currentHitPoints;
    int hardpointID;
    
    public void HardPoint (String t, int hpMax, int id) {
        type = t;
        hitPointMax = hpMax;
        currentHitPoints = hpMax;
        hardpointID = id;
    }

    public int getHardpointID () {
        return hardpointID;
    }
}