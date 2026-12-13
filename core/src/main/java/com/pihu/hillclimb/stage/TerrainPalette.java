package com.pihu.hillclimb.stage;

import com.badlogic.gdx.graphics.Color;

public class TerrainPalette {
    public final Color sky;
    public final Color ground;
    public final Color soil;
    public final Color surface;

    public TerrainPalette(Color sky, Color ground, Color soil, Color surface) {
        this.sky = sky;
        this.ground = ground;
        this.soil = soil;
        this.surface = surface;
    }
}