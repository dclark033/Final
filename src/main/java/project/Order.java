package project;

import java.awt.Point;

public class Order {
    int code;
    String name;
    Point targetLocation;

    public Order (int code, String name, Point point) {
        this.code = code;
        this.name = name;
        this.targetLocation = point;
    }

    public String getName() {
        return name;
    }

    public int getCode () {
        return code;
    }

    public Point getTargetLocation () {
        return targetLocation;
    }

    public Point reachedLocation (Point currentLocation) {
        return currentLocation;
    }
}