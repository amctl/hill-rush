package com.pihu.hillclimb.collectibles;

public class FuelCan {

    private final float x;
    private final float y;
    private final float radius;
    private boolean collected;

    public FuelCan(float x, float y, float radius) {
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.collected = false;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getRadius() {
        return radius;
    }

    public boolean isCollected() {
        return collected;
    }

    public boolean collect() {
        if (collected) {
            return false;
        }
        collected = true;
        return true;
    }
}