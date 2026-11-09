
package com.pihu.hillclimb.rendering;

import com.pihu.hillclimb.terrain.Terrain;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.graphics.Color;

public class TerrainRenderer {

    private Terrain terrain;
    private ShapeRenderer shapeRenderer;

    public TerrainRenderer(Terrain terrain, ShapeRenderer shapeRenderer) {

        this.terrain = terrain;
        this.shapeRenderer = shapeRenderer;
    }

    public void render() {

        // Draw filled ground
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.BROWN);

        for (int i = 0; i < terrain.getSmoothPointCount() - 1; i++) {

            Vector2 current = terrain.getSmoothPoint(i);
            Vector2 next = terrain.getSmoothPoint(i + 1);

            shapeRenderer.triangle(
                    current.x, current.y,
                    next.x, next.y,
                    next.x, 0);

            shapeRenderer.triangle(
                    current.x, current.y,
                    next.x, 0,
                    current.x, 0);
        }

        shapeRenderer.end();

        // Draw smooth green boundary
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.GREEN);

        for (int i = 0; i < terrain.getSmoothPointCount() - 1; i++) {

            Vector2 current = terrain.getSmoothPoint(i);
            Vector2 next = terrain.getSmoothPoint(i + 1);

            shapeRenderer.line(
                    current.x, current.y,
                    next.x, next.y);
        }

        shapeRenderer.end();
    }

}
