package com.pihu.hillclimb.rendering;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.pihu.hillclimb.collectibles.FuelCan;
import com.pihu.hillclimb.collectibles.FuelManager;

public class FuelAndHudRenderer {

    private final ShapeRenderer shapeRenderer;
    private final OrthographicCamera camera;
    private final SpriteBatch batch;
    private final BitmapFont font;
    private final GlyphLayout layout = new GlyphLayout();
    private final Matrix4 hudMatrix = new Matrix4();

    public FuelAndHudRenderer(
            ShapeRenderer shapeRenderer,
            OrthographicCamera camera,
            SpriteBatch batch,
            BitmapFont font) {
        this.shapeRenderer = shapeRenderer;
        this.camera = camera;
        this.batch = batch;
        this.font = font;
    }

    public void renderFuelCans(FuelManager fuelManager) {
        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (FuelCan can : fuelManager.getFuelCans()) {
            if (!can.isCollected()) {
                drawJerryCan(can.getX(), can.getY(), 24f, 30f);
            }
        }

        shapeRenderer.end();
    }

    private void drawJerryCan(float cx, float cy, float w, float h) {
        float left = cx - w * 0.5f;
        float bottom = cy - h * 0.5f;

        // Dark outline
        shapeRenderer.setColor(0.25f, 0.04f, 0.04f, 1f);
        shapeRenderer.rect(left - 2f, bottom - 2f, w + 4f, h + 4f);

        // Main crimson body
        shapeRenderer.setColor(0.88f, 0.14f, 0.14f, 1f);
        shapeRenderer.rect(left, bottom, w, h);

        // Top handle & yellow cap
        shapeRenderer.setColor(0.72f, 0.10f, 0.10f, 1f);
        shapeRenderer.rect(left + 3f, bottom + h, w * 0.45f, 4f);
        shapeRenderer.setColor(1.0f, 0.85f, 0.15f, 1f);
        shapeRenderer.rect(left + w * 0.62f, bottom + h, 6f, 4f);

        // Classic white X / stripe embossing
        shapeRenderer.setColor(0.96f, 0.96f, 0.96f, 1f);
        shapeRenderer.rectLine(left + 5f, bottom + 5f, left + w - 5f, bottom + h - 5f, 2.5f);
        shapeRenderer.rectLine(left + w - 5f, bottom + 5f, left + 5f, bottom + h - 5f, 2.5f);
    }

    public void renderHUD(FuelManager fuelManager, int distanceMeters, int bestDistanceMeters) {
        hudMatrix.setToOrtho2D(0, 0, camera.viewportWidth, camera.viewportHeight);

        float fuelPct = fuelManager.getFuelPercentage();
        float barX = 18f;
        float barY = camera.viewportHeight - 68f;
        float barW = 165f;
        float barH = 18f;

        // 1. Draw Fuel Bar & Mini Fuel Icon
        shapeRenderer.setProjectionMatrix(hudMatrix);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Outer border
        shapeRenderer.setColor(0.12f, 0.12f, 0.14f, 1f);
        shapeRenderer.rect(barX - 2f, barY - 2f, barW + 4f, barH + 4f);

        // Dark background track
        shapeRenderer.setColor(0.24f, 0.24f, 0.28f, 1f);
        shapeRenderer.rect(barX, barY, barW, barH);

        // Color shifts Green -> Yellow -> Red as fuel drops
        if (fuelPct > 0.5f) {
            shapeRenderer.setColor(0.22f, 0.82f, 0.30f, 1f);
        } else if (fuelPct > 0.25f) {
            shapeRenderer.setColor(0.98f, 0.78f, 0.14f, 1f);
        } else {
            shapeRenderer.setColor(0.92f, 0.18f, 0.18f, 1f);
        }
        shapeRenderer.rect(barX, barY, barW * fuelPct, barH);

        shapeRenderer.end();

        // 2. Draw Fuel Label, Distance Counter & Low-Fuel Alert
        batch.setProjectionMatrix(hudMatrix);
        batch.setColor(Color.WHITE);
        batch.begin();

        float oldScaleX = font.getData().scaleX;
        float oldScaleY = font.getData().scaleY;

        // "FUEL" inside bar
        font.getData().setScale(0.95f);
        font.setColor(Color.WHITE);
        font.draw(batch, "FUEL", barX + 6f, barY + 14f);

        // Top-right Distance & Best Distance readout
        font.getData().setScale(1.2f);
        String distText = distanceMeters + " m  (BEST: " + bestDistanceMeters + " m)";
        layout.setText(font, distText);
        float distX = camera.viewportWidth - layout.width - 22f;
        float distY = camera.viewportHeight - 24f;

        font.setColor(0.15f, 0.10f, 0.05f, 1f);
        font.draw(batch, layout, distX + 1.5f, distY - 1.5f);
        font.setColor(Color.WHITE);
        font.draw(batch, layout, distX, distY);

        // Low Fuel / Out of Fuel warning
        if (fuelManager.isOutOfFuel()) {
            font.getData().setScale(1.6f);
            String gameOverText = "OUT OF FUEL! Press R to Restart";
            layout.setText(font, gameOverText);
            float centerX = (camera.viewportWidth - layout.width) * 0.5f;
            float centerY = camera.viewportHeight * 0.58f;

            font.setColor(0.15f, 0.02f, 0.02f, 1f);
            font.draw(batch, layout, centerX + 2f, centerY - 2f);
            font.setColor(1.0f, 0.30f, 0.25f, 1f);
            font.draw(batch, layout, centerX, centerY);
        } else if (fuelPct <= 0.25f) {
            font.getData().setScale(1.1f);
            font.setColor(1.0f, 0.30f, 0.25f, 1f);
            font.draw(batch, "LOW FUEL!", barX + barW + 12f, barY + 15f);
        }

        font.getData().setScale(oldScaleX, oldScaleY);
        font.setColor(Color.WHITE);
        batch.end();
    }
}