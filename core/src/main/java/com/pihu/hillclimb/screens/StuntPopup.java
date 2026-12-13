package com.pihu.hillclimb.screens;

import com.badlogic.gdx.graphics.Color;

public final class StuntPopup {
    public final String text;
    public final Color color;
    public final float duration = 1.4f;
    public final int slotIndex;
    public float timer;

    public StuntPopup(String text, Color color, int slotIndex) {
        this.text = text;
        this.color = new Color(color);
        this.slotIndex = slotIndex;
    }
}
