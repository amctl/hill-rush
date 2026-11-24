// Teman starting here: Centered game over banners (DRIVER DOWN and OUT OF FUEL) and top-right BEST distance HUD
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
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.math.MathUtils;

public class FuelAndHudRenderer {

    private final ShapeRenderer shapeRenderer;
    private final OrthographicCamera camera;
    private final SpriteBatch batch;
    private final BitmapFont font;
    private final GlyphLayout layout = new GlyphLayout();
    private final Matrix4 hudMatrix = new Matrix4();
    private float animTime = 0f;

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
        animTime += Gdx.graphics.getDeltaTime();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (FuelCan can : fuelManager.getFuelCans()) {
            if (!can.isCollected()) {
                float hoverY = MathUtils.sin(animTime * 3.5f + can.getX() * 0.02f) * 4f;
                drawJerryCan(can.getX(), can.getY() + 6f + hoverY, 28f, 34f);
            }
        }

        shapeRenderer.end();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        float oldScaleX = font.getData().scaleX;
        float oldScaleY = font.getData().scaleY;
        float fontFactorCan = 15f / Math.max(12f, font.getCapHeight());
        font.getData().setScale(0.58f * fontFactorCan);
        font.setColor(Color.WHITE);

        for (FuelCan can : fuelManager.getFuelCans()) {
            if (!can.isCollected()) {
                float hoverY = MathUtils.sin(animTime * 3.5f + can.getX() * 0.02f) * 4f;
                layout.setText(font, "FUEL");
                font.draw(batch, layout,
                        can.getX() - layout.width * 0.5f,
                        can.getY() + 4f + hoverY + layout.height * 0.5f);
            }
        }

        font.getData().setScale(oldScaleX, oldScaleY);
        batch.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void drawJerryCan(float cx, float cy, float w, float h) {
        float left = cx - w * 0.5f;
        float bottom = cy - h * 0.5f;

        // 1. Soft golden pickup aura behind the can
        float pulse = 24f + MathUtils.sin(animTime * 5f) * 3f;
        shapeRenderer.setColor(1.0f, 0.85f, 0.20f, 0.22f);
        shapeRenderer.circle(cx, cy + 2f, pulse, 24);

        // 2. Dark outer silhouette
        shapeRenderer.setColor(0.18f, 0.03f, 0.03f, 1f);
        shapeRenderer.rect(left - 2.5f, bottom - 2.5f, w + 5f, h + 5f);

        // 3. Main crimson Jerrycan body
        shapeRenderer.setColor(0.90f, 0.14f, 0.14f, 1f);
        shapeRenderer.rect(left, bottom, w, h);

        // 4. Left-side highlight strip for 3D depth
        shapeRenderer.setColor(1.0f, 0.36f, 0.32f, 1f);
        shapeRenderer.rect(left + 2f, bottom + 2f, 4f, h - 4f);

        // 5. Top carrying handle with dark inner cutout
        shapeRenderer.setColor(0.75f, 0.10f, 0.10f, 1f);
        shapeRenderer.rect(left + 3f, bottom + h, w * 0.48f, 6f);
        shapeRenderer.setColor(0.22f, 0.05f, 0.05f, 1f);
        shapeRenderer.rect(left + 6f, bottom + h + 1f, w * 0.26f, 3f);

        // 6. Nozzle neck & bright yellow screw cap on top-right
        shapeRenderer.setColor(0.65f, 0.68f, 0.72f, 1f);
        shapeRenderer.rect(left + w * 0.64f, bottom + h, 5f, 4f);
        shapeRenderer.setColor(1.0f, 0.86f, 0.15f, 1f);
        shapeRenderer.rect(left + w * 0.60f, bottom + h + 4f, 8f, 4f);

        // 7. Dark inner badge strip where "FUEL" text sits
        shapeRenderer.setColor(0.55f, 0.06f, 0.06f, 1f);
        shapeRenderer.rect(left + 3f, cy - 8f, w - 6f, 12f);
    }

    public void renderHUD(FuelManager fuelManager, int distanceMeters, int bestDistanceMeters) {
        renderHUD(fuelManager, distanceMeters, bestDistanceMeters, false);
    }

    public void renderHUD(FuelManager fuelManager, int distanceMeters, int bestDistanceMeters, boolean driverCrashed) {
        hudMatrix.setToOrtho2D(0, 0, camera.viewportWidth, camera.viewportHeight);
        float fuelPct = fuelManager.getFuelPercentage();
        boolean isGameOver = fuelManager.isOutOfFuel() || driverCrashed;

        // Draw high-contrast banner behind OUT OF FUEL or DRIVER DOWN alert
        if (isGameOver) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            shapeRenderer.setProjectionMatrix(hudMatrix);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(0.08f, 0.08f, 0.10f, 0.78f);
            shapeRenderer.rect(camera.viewportWidth * 0.5f - 210f, camera.viewportHeight * 0.53f, 420f, 46f);
            shapeRenderer.end();
            Gdx.gl.glDisable(GL20.GL_BLEND);
        }

        batch.setProjectionMatrix(hudMatrix);
        batch.setColor(Color.WHITE);
        batch.begin();

        float oldScaleX = font.getData().scaleX;
        float oldScaleY = font.getData().scaleY;

        // Top-right Best Distance readout matching reference image
        float fontFactor = 15f / Math.max(12f, font.getCapHeight());
        font.getData().setScale(0.88f * fontFactor);
        String distText = "BEST: " + bestDistanceMeters + " m";
        layout.setText(font, distText);
        float distX = camera.viewportWidth - layout.width - 24f;
        float distY = camera.viewportHeight - 20f;

        font.setColor(Color.WHITE);
        font.draw(batch, layout, distX, distY);

        // Blinking LOW FUEL alert above dashboard OR Out of Fuel / Driver Down restart banner
        if (fuelManager.isOutOfFuel()) {
            font.getData().setScale(1.25f * fontFactor);
            String gameOverText = "OUT OF FUEL! Press R to Restart";
            layout.setText(font, gameOverText);
            float centerX = (camera.viewportWidth - layout.width) * 0.5f;
            float centerY = camera.viewportHeight * 0.58f + 4f;

            font.setColor(1.0f, 0.32f, 0.25f, 1f);
            font.draw(batch, layout, centerX, centerY);
        } else if (driverCrashed) {
            font.getData().setScale(1.25f * fontFactor);
            String crashText = "DRIVER DOWN! Press R to Restart";
            layout.setText(font, crashText);
            float centerX = (camera.viewportWidth - layout.width) * 0.5f;
            float centerY = camera.viewportHeight * 0.58f + 4f;

            font.setColor(1.0f, 0.32f, 0.25f, 1f);
            font.draw(batch, layout, centerX, centerY);
        } else if (fuelPct <= 0.22f && MathUtils.sin(animTime * 10f) > 0f) {
            font.getData().setScale(0.95f * fontFactor);
            String lowText = "LOW FUEL!";
            layout.setText(font, lowText);
            font.setColor(1.0f, 0.28f, 0.22f, 1f);
            font.draw(batch, layout, (camera.viewportWidth - layout.width) * 0.5f, 118f);
        }

        font.getData().setScale(oldScaleX, oldScaleY);
        font.setColor(Color.WHITE);
        batch.end();
    }
}