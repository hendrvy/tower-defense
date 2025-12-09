package com.hens.towerdefense;

import com.badlogic.gdx.math.Vector2;
import java.util.ArrayList;

public class Path {

    private ArrayList<Vector2> waypoints;
    public Path() {
        waypoints = new ArrayList<>();
    }

    public void addWaypoint(float x, float y) {
        waypoints.add(new Vector2(x, y));
    }

    public Vector2 getWaypoint(int index) {
        if (index >= 0 && index < waypoints.size()) {
            return waypoints.get(index);
        }
        return null;
    }

    public int getWaypointCount() {
        return waypoints.size();
    }
}
