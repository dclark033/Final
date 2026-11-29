package project;

import java.awt.Point;

public class Stop extends Order {
    Point locationOne;
    Point locationTwo;
    int speed;

    public Stop (int code, String name, Point point) {
        super(code, name, point);
        locationOne = new Point(point.x, point.y + 10);
        locationTwo = new Point(point.x, point.y - 10);
        speed = 1;
    }

    public Point getNextLocation (Point point) {
        if (point == locationOne) {return locationTwo;}
        else if (point == locationOne) {return locationTwo;}
        else {return targetLocation;}
    }

    public int getSpeed () {
        return speed;
    }
}