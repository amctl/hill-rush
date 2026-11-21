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
    private final Rectangle brakePedalBounds = new Rectangle(22f, 12f, 86f, 128f);
    private final Rectangle gasPedalBounds = new Rectangle(672f, 12f, 106f, 96f);

    private boolean brakeTouchActive = false;
    private boolean gasTouchActive = false;

    public DashboardHudRenderer(ShapeRenderer shapeRenderer, SpriteBatch batch, BitmapFont font) {
        this.shapeRenderer = shapeRenderer;
        this.batch = batch;
        this.font = font;
        this.hudCamera = new OrthographicCamera();
        this.hudCamera.setToOrtho(false, HUD_WIDTH, HUD_HEIGHT);
    }

    /**
     * Polls mouse/multi-touch input against the on-screen Brake and Gas pedals.
     * Call this BEFORE car.update() in HillClimbGame.render().
     */
    public void updateInput() {
        brakeTouchActive = false;
        gasTouchActive = false;

        // Supports multi-touch (e.g., holding brake + gas simultaneously) and desktop
        // mouse
        for (int i = 0; i < 5; i++) {
            if (Gdx.input.isTouched(i)) {
                touchPoint.set(Gdx.input.getX(i), Gdx.input.getY(i), 0f);
                hudCamera.unproject(touchPoint);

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

    public void render(Car car, FuelManager fuelManager, int distanceMeters,
            boolean visualGasPressed, boolean visualBrakePressed) {
        hudCamera.update();
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.setProjectionMatrix(hudCamera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // 1. Draw Brake Pedal (Bottom-Left) & Gas Pedal (Bottom-Right)
        drawBrakePedal(visualBrakePressed);
        drawGasPedal(visualGasPressed);

        // 2. Draw 3 Analog Dashboard Gauges (Center Bottom)
        float fuelRatio = fuelManager.getFuelPercentage();
        float rpmRatio = MathUtils.clamp(car.getRpmRatio(), 0f, 1f);
        float speedRatio = MathUtils.clamp(Math.abs(car.getSpeed()) / 450f, 0f, 1f);

        // Left Dial: RPM + Distance
        drawGauge(305f, 56f, 52f, rpmRatio, true);
        // Center Dial: Fuel (E - F)
        drawGauge(400f, 40f, 42f, fuelRatio, false);
        // Right Dial: Boost / Speed
        drawGauge(495f, 56f, 52f, speedRatio, true);

        shapeRenderer.end();

        // 3. Draw Gauge Labels ("RPM", "307m", "E", "F", "BOOST")
        batch.setProjectionMatrix(hudCamera.combined);
        batch.begin();

        font.getData().setScale(0.85f);
        font.setColor(Color.WHITE);
        drawCenteredText("RPM", 305f, 74f);

        font.setColor(new Color(1f, 0.85f, 0.2f, 1f)); // Golden distance text inside RPM dial
        drawCenteredText(distanceMeters + "m", 305f, 43f);

        font.getData().setScale(0.75f);
        font.setColor(new Color(0.95f, 0.35f, 0.35f, 1f));
        drawCenteredText("E", 377f, 34f);
        font.setColor(Color.WHITE);
        drawCenteredText("F", 423f, 34f);

        font.getData().setScale(0.8f);
        drawCenteredText("SPEED", 495f, 74f);

        font.getData().setScale(1f);
        batch.end();
    }

    private void drawBrakePedal(boolean pressed) {
        float pressOffsetY = pressed ? -6f : 0f;
        float x = brakePedalBounds.x;
        float y = brakePedalBounds.y + pressOffsetY;
        float w = brakePedalBounds.width;
        float h = brakePedalBounds.height;

        // Metal pedal stem at bottom
        shapeRenderer.setColor(0.22f, 0.24f, 0.28f, 1f);
        shapeRenderer.rect(x + w * 0.34f, 0f, w * 0.32f, y + 12f);

        // Dark outline
        shapeRenderer.setColor(0.12f, 0.13f, 0.16f, 1f);
        shapeRenderer.rect(x - 3f, y - 3f, w + 6f, h + 6f);

        // Metallic pedal face (slightly darker when depressed)
        if (pressed) {
            shapeRenderer.setColor(0.62f, 0.65f, 0.70f, 1f);
        } else {
            shapeRenderer.setColor(0.82f, 0.85f, 0.90f, 1f);
        }
        shapeRenderer.rect(x, y, w, h);

        // 6 rubber grip holes (2 columns x 3 rows)
        shapeRenderer.setColor(0.24f, 0.26f, 0.30f, 1f);
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 2; col++) {
                float holeX = x + 24f + col * 38f;
                float holeY = y + 26f + row * 38f;
                shapeRenderer.circle(holeX, holeY, 10f, 20);
            }
        }
    }

    private void drawGasPedal(boolean pressed) {
        float pressOffsetY = pressed ? -6f : 0f;
        float x = gasPedalBounds.x;
        float y = gasPedalBounds.y + pressOffsetY;
        float w = gasPedalBounds.width;
        float h = gasPedalBounds.height;

        // Metal pedal stem
        shapeRenderer.setColor(0.22f, 0.24f, 0.28f, 1f);
        shapeRenderer.rect(x + w * 0.36f, 0f, w * 0.28f, y + 12f);

        // Dark outline
        shapeRenderer.setColor(0.12f, 0.13f, 0.16f, 1f);
        shapeRenderer.rect(x - 3f, y - 3f, w + 6f, h + 6f);

        // Metallic pedal face
        if (pressed) {
            shapeRenderer.setColor(0.62f, 0.65f, 0.70f, 1f);
        } else {
            shapeRenderer.setColor(0.82f, 0.85f, 0.90f, 1f);
        }
        shapeRenderer.rect(x, y, w, h);

        // 6 rubber grip holes (3 columns x 2 rows)
        shapeRenderer.setColor(0.24f, 0.26f, 0.30f, 1f);
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 3; col++) {
                float holeX = x + 22f + col * 31f;
                float holeY = y + 28f + row * 38f;
                shapeRenderer.circle(holeX, holeY, 9f, 20);
            }
        }
    }

    private void drawGauge(float cx, float cy, float radius, float ratio, boolean highIsRed) {
        shapeRenderer.setColor(0.10f, 0.11f, 0.14f, 1f);
        shapeRenderer.circle(cx, cy, radius + 4f, 36);
        shapeRenderer.setColor(0.75f, 0.78f, 0.82f, 1f);
        shapeRenderer.circle(cx, cy, radius, 36);
        shapeRenderer.setColor(0.18f, 0.20f, 0.24f, 1f);
        shapeRenderer.circle(cx, cy, radius - 4f, 36);
        int ticks = 9;
        for (int i = 0; i <= ticks; i++) {
            float t = (float) i / ticks;
            float angleDeg = MathUtils.lerp(215f, -35f, t);
            float rad = angleDeg * MathUtils.degreesToRadians;

            boolean isWarningZone = highIsRed ? (t >= 0.75f) : (t <= 0.25f);
            shapeRenderer.setColor(isWarningZone ? Color.RED : Color.WHITE);

            float innerR = radius - 13f;
            float outerR = radius - 6f;
            shapeRenderer.rectLine(
                    cx + MathUtils.cos(rad) * innerR,
                    cy + MathUtils.sin(rad) * innerR,
                    cx + MathUtils.cos(rad) * outerR,
                    cy + MathUtils.sin(rad) * outerR,
                    2.2f);
        }
        float needleAngle = MathUtils.lerp(215f, -35f, ratio) * MathUtils.degreesToRadians;
        shapeRenderer.setColor(0.95f, 0.18f, 0.18f, 1f);
        shapeRenderer.rectLine(
                cx,
                cy,
                cx + MathUtils.cos(needleAngle) * (radius - 9f),
                cy + MathUtils.sin(needleAngle) * (radius - 9f),
                3f);
        shapeRenderer.setColor(0.12f, 0.13f, 0.15f, 1f);
        shapeRenderer.circle(cx, cy, 6f, 16);
    }

    private void drawCenteredText(String text, float cx, float cy) {
        layout.setText(font, text);
        font.draw(batch, text, cx - layout.width * 0.5f, cy + layout.height * 0.5f);
    }
}