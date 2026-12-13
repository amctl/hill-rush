// Rescaled and repositioned analog dashboard meters (RPM, Fuel E/F, Speed) according to exact proportions of reference image
package com.pihu.hillclimb.rendering;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.pihu.hillclimb.car.Car;
import com.pihu.hillclimb.collectibles.FuelManager;

public class DashboardHudRenderer {
    private static final float HUD_WIDTH = 800f;
    private static final float HUD_HEIGHT = 450f;

    private final ShapeRenderer shapeRenderer;
    private final SpriteBatch batch;
    private final BitmapFont font;
    private final OrthographicCamera hudCamera;
    private final GlyphLayout layout = new GlyphLayout();
    private final Vector3 touchPoint = new Vector3();

    // Interactive pedal hitboxes in 800x450 HUD space
    private final Rectangle brakePedalBounds = new Rectangle(22f, 12f, 100f, 88f);
    private final Rectangle gasPedalBounds = new Rectangle(678f, 12f, 100f, 88f);

    private boolean brakeTouchActive = false;
    private boolean gasTouchActive = false;
    private float animTime = 0f;

    public DashboardHudRenderer(ShapeRenderer shapeRenderer, SpriteBatch batch, BitmapFont font) {
        this.shapeRenderer = shapeRenderer;
        this.batch = batch;
        this.font = font;
        this.hudCamera = new OrthographicCamera();
        this.hudCamera.setToOrtho(false, HUD_WIDTH, HUD_HEIGHT);
    }

    /**
     * Polls mouse/multi-touch input against the on-screen Brake and Gas pedals.
     * Call this BEFORE car.update() in GamePlayScreen.render().
     */
    public void updateInput() {
        updateInput(null);
    }

    /**
     * Polls mouse/multi-touch input against the on-screen Brake and Gas pedals,
     * accounting for FitViewport letterbox bounds when provided.
     */
    public void updateInput(Viewport viewport) {
        brakeTouchActive = false;
        gasTouchActive = false;

        boolean hasViewportBounds = viewport != null
                && viewport.getScreenWidth() > 0
                && viewport.getScreenHeight() > 0;

        // Supports multi-touch (e.g., holding brake + gas simultaneously) and desktop
        // mouse
        for (int i = 0; i < 5; i++) {
            if (Gdx.input.isTouched(i)) {
                touchPoint.set(Gdx.input.getX(i), Gdx.input.getY(i), 0f);
                if (hasViewportBounds) {
                    hudCamera.unproject(
                            touchPoint,
                            viewport.getScreenX(),
                            viewport.getScreenY(),
                            viewport.getScreenWidth(),
                            viewport.getScreenHeight());
                } else {
                    hudCamera.unproject(touchPoint);
                }

                if (brakePedalBounds.contains(touchPoint.x, touchPoint.y)) {
                    brakeTouchActive = true;
                }
                if (gasPedalBounds.contains(touchPoint.x, touchPoint.y)) {
                    gasTouchActive = true;
                }
            }
        }
    }

    public boolean isBrakePressed() {
        return brakeTouchActive;
    }

    public boolean isGasPressed() {
        return gasTouchActive;
    }

    public void resize(int width, int height) {
        hudCamera.setToOrtho(false, HUD_WIDTH, HUD_HEIGHT);
        hudCamera.update();
    }

    public void render(Car car, FuelManager fuelManager, int distanceMeters,
            boolean visualGasPressed, boolean visualBrakePressed) {
        animTime += Gdx.graphics.getDeltaTime();
        hudCamera.update();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.setProjectionMatrix(hudCamera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // 1. Draw Brake Pedal (Bottom-Left) & Gas Pedal (Bottom-Right)
        drawBrakePedal(visualBrakePressed);
        drawGasPedal(visualGasPressed);

        // 2. Draw 3 Analog Dashboard Gauges scaled and positioned matching reference image
        float fuelRatio = fuelManager.getFuelPercentage();
        float rpmRatio = MathUtils.clamp(car.getRpmRatio(), 0f, 1f);
        float speedRatio = MathUtils.clamp(Math.abs(car.getSpeed()) / 450f, 0f, 1f);
        boolean lowFuel = fuelRatio <= 0.25f;

        drawGauge(322.5f, 60f, 41.0f, rpmRatio, true);
        drawGauge(400f, 55f, 28.0f, fuelRatio, false);
        drawGauge(477.5f, 60f, 41.0f, speedRatio, true);

        shapeRenderer.end();
        if (lowFuel) {
            float pulse = 0.45f + 0.35f * (0.5f + 0.5f * MathUtils.sin(animTime * 10f));
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            shapeRenderer.setColor(1f, 0.12f, 0.10f, pulse);
            shapeRenderer.circle(400f, 55f, 32f + pulse * 2f, 36);
            shapeRenderer.end();
        }
        Gdx.gl.glDisable(GL20.GL_BLEND);

        // 2. Draw Gauge Labels scaled to fit comfortably inside the dials
        batch.setProjectionMatrix(hudCamera.combined);
        batch.begin();
        float oldScaleX = font.getData().scaleX;
        float oldScaleY = font.getData().scaleY;

        float fontFactor = 15f / Math.max(12f, font.getCapHeight());
        font.getData().setScale(0.65f * fontFactor);
        font.setColor(Color.WHITE);
        drawCenteredText("RPM", 322.5f, 75f);

        // Fuel Dial text
        font.getData().setScale(0.52f * fontFactor);
        font.setColor(new Color(0.95f, 0.35f, 0.35f, 1f));
        drawCenteredText("E", 385.0f, 47.0f);
        font.setColor(Color.WHITE);
        drawCenteredText("F", 415.0f, 47.0f);
        font.getData().setScale(0.58f * fontFactor);
        drawCenteredText("FUEL", 400f, 14f);

        // Speed Dial text
        font.getData().setScale(0.65f * fontFactor);
        font.setColor(Color.WHITE);
        drawCenteredText("SPEED", 477.5f, 75f);

        // Numerical speed readout inside SPEED dial in cyan
        int displaySpeed = Math.max(0, Math.round(Math.abs(car.getSpeed()) / 25f));
        font.getData().setScale(0.78f * fontFactor);
        font.setColor(new Color(0.35f, 0.85f, 0.95f, 1f));
        drawCenteredText(String.valueOf(displaySpeed), 477.5f, 51f);

        font.getData().setScale(0.62f * fontFactor);
        font.setColor(Color.WHITE);
        drawPedalText("BRAKE", "[A]", brakePedalBounds);
        drawPedalText("GAS", "[D]", gasPedalBounds);

        font.getData().setScale(oldScaleX, oldScaleY);
        font.setColor(Color.WHITE);
        batch.end();
    }

    private void drawBrakePedal(boolean pressed) {
        float pressOffsetY = pressed ? -4f : 0f;
        float x = brakePedalBounds.x;
        float y = brakePedalBounds.y + pressOffsetY;
        float w = brakePedalBounds.width;
        float h = brakePedalBounds.height;

        // Metal pedal stem at bottom
        shapeRenderer.setColor(0.22f, 0.24f, 0.28f, 0.75f);
        shapeRenderer.rect(x + w * 0.34f, 0f, w * 0.32f, y + 12f);

        // Dark outline
        shapeRenderer.setColor(0.12f, 0.13f, 0.16f, pressed ? 0.95f : 0.72f);
        shapeRenderer.rect(x - 3f, y - 3f, w + 6f, h + 6f);

        if (pressed) {
            shapeRenderer.setColor(0.62f, 0.65f, 0.70f, 0.95f);
        } else {
            shapeRenderer.setColor(0.82f, 0.85f, 0.90f, 0.65f);
        }
        shapeRenderer.rect(x, y, w, h);

        shapeRenderer.setColor(0.24f, 0.26f, 0.30f, 0.25f);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 2; col++) {
                float holeX = x + 29f + col * 42f;
                float holeY = y + 54f + row * 14f;
                shapeRenderer.circle(holeX, holeY, 4f, 16);
            }
        }
    }

    private void drawGasPedal(boolean pressed) {
        float pressOffsetY = pressed ? -4f : 0f;
        float x = gasPedalBounds.x;
        float y = gasPedalBounds.y + pressOffsetY;
        float w = gasPedalBounds.width;
        float h = gasPedalBounds.height;

        // Metal pedal stem
        shapeRenderer.setColor(0.22f, 0.24f, 0.28f, 0.75f);
        shapeRenderer.rect(x + w * 0.36f, 0f, w * 0.28f, y + 12f);

        shapeRenderer.setColor(0.12f, 0.13f, 0.16f, pressed ? 0.95f : 0.72f);
        shapeRenderer.rect(x - 3f, y - 3f, w + 6f, h + 6f);

        if (pressed) {
            shapeRenderer.setColor(0.62f, 0.65f, 0.70f, 0.95f);
        } else {
            shapeRenderer.setColor(0.82f, 0.85f, 0.90f, 0.65f);
        }
        shapeRenderer.rect(x, y, w, h);

        shapeRenderer.setColor(0.24f, 0.26f, 0.30f, 0.25f);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 2; col++) {
                float holeX = x + 29f + col * 42f;
                float holeY = y + 54f + row * 14f;
                shapeRenderer.circle(holeX, holeY, 4f, 16);
            }
        }
    }

    private void drawPedalText(String label, String key, Rectangle bounds) {
        float centerX = bounds.x + bounds.width * 0.5f;
        float labelY = bounds.y + 39f;
        float keyY = bounds.y + 20f;
        font.setColor(Color.WHITE);
        layout.setText(font, label);
        font.draw(batch, layout, centerX - layout.width * 0.5f, labelY);
        font.setColor(Color.WHITE);
        layout.setText(font, key);
        font.setColor(Color.WHITE);
        font.draw(batch, layout, centerX - layout.width * 0.5f, keyY);
        font.setColor(Color.WHITE);
    }

    private void drawGauge(float cx, float cy, float radius, float ratio, boolean highIsRed) {
        // Outer dark housing rim
        shapeRenderer.setColor(0.18f, 0.20f, 0.24f, 1f);
        shapeRenderer.circle(cx, cy, radius + radius * 0.08f, 36);

        // Metallic bezel ring
        shapeRenderer.setColor(0.58f, 0.62f, 0.68f, 1f);
        shapeRenderer.circle(cx, cy, radius, 36);

        // Dark matte gauge face
        shapeRenderer.setColor(0.14f, 0.16f, 0.19f, 1f);
        shapeRenderer.circle(cx, cy, radius - radius * 0.08f, 36);

        int ticks = 9;
        for (int i = 0; i <= ticks; i++) {
            float t = (float) i / ticks;
            float angleDeg = MathUtils.lerp(215f, -35f, t);
            float rad = angleDeg * MathUtils.degreesToRadians;

            boolean isWarningZone = highIsRed ? (t >= 0.75f) : (t <= 0.25f);
            shapeRenderer.setColor(isWarningZone ? Color.RED : Color.WHITE);

            float innerR = radius * 0.72f;
            float outerR = radius * 0.88f;
            shapeRenderer.rectLine(
                    cx + MathUtils.cos(rad) * innerR,
                    cy + MathUtils.sin(rad) * innerR,
                    cx + MathUtils.cos(rad) * outerR,
                    cy + MathUtils.sin(rad) * outerR,
                    Math.max(1.6f, radius * 0.045f));
        }

        // Indicator needle
        float needleAngle = MathUtils.lerp(215f, -35f, ratio) * MathUtils.degreesToRadians;
        shapeRenderer.setColor(0.95f, 0.18f, 0.18f, 1f);
        shapeRenderer.rectLine(
                cx,
                cy,
                cx + MathUtils.cos(needleAngle) * (radius * 0.76f),
                cy + MathUtils.sin(needleAngle) * (radius * 0.76f),
                Math.max(2.0f, radius * 0.055f));

        // Center needle pivot cap
        shapeRenderer.setColor(0.10f, 0.11f, 0.14f, 1f);
        shapeRenderer.circle(cx, cy, Math.max(3.5f, radius * 0.11f), 16);
    }

    private void drawCenteredText(String text, float cx, float cy) {
        layout.setText(font, text);
        font.draw(batch, text, cx - layout.width * 0.5f, cy + layout.height * 0.5f);
    }
}