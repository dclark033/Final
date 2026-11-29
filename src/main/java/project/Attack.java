package project;

import java.awt.Point;

public class Attack extends Order {
    int targetID;
    public Attack (int code, String name, Point point, int id) {
        super(code, name, point);
        targetID = id;
    }

    public int getTargetID () {
        return targetID;
    }
}