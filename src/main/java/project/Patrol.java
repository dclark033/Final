package project;

import java.awt.Point;

public class Patrol extends Order {
    Point locationOne;
    Point locationTwo;

    public Patrol (int code, String name, Point point, Point location1, Point location2) {
        super(code, name, point);
        locationOne = location1;
        locationTwo = location2;
    }

    @Override 
    public Point getTargetLocation () {
        return locationOne;
    }

    @Override
    public Point reachedLocation (Point currentPoint) {
        if (currentPoint.x == locationOne.x && currentPoint.y == locationOne.y) {return locationTwo;}
        else {return locationOne;}
    }
}