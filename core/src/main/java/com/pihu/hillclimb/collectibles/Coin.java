
package com.pihu.hillclimb.collectibles;

public class Coin {

    private final float x;
    private final float y;
    private final float radius;
    private final int value;

    private boolean collected;

    public Coin(float x, float y, float radius, int value) {

        if (!Float.isFinite(x) || !Float.isFinite(y)) {
            throw new IllegalArgumentException("Coin position must be finite");
        }

        if (!Float.isFinite(radius) || radius <= 0f) {
            throw new IllegalArgumentException("Coin radius must be positive");
        }

        if (value <= 0) {
            throw new IllegalArgumentException("Coin value must be positive");
        }

        this.x = x;
        this.y = y;
        this.radius = radius;
        this.value = value;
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

    public int getValue() {
        return value;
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
