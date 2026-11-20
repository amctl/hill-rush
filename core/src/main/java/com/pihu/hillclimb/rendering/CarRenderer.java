package com.pihu.hillclimb.rendering;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.pihu.hillclimb.car.Car;

/** Draws a bright, illustrated trail car using the map's flat color style. */
public final class CarRenderer {
    private static final Color TIRE = new Color(0.13f, 0.16f, 0.17f, 1f);
    private static final Color TIRE_EDGE = new Color(0.26f, 0.29f, 0.29f, 1f);
    private static final Color METAL_DARK = new Color(0.24f, 0.30f, 0.31f, 1f);
    private static final Color METAL = new Color(0.76f, 0.82f, 0.78f, 1f);
    private static final Color BODY = new Color(0.91f, 0.25f, 0.10f, 1f);
    private static final Color BODY_SHADE = new Color(0.65f, 0.15f, 0.09f, 1f);
    private static final Color BODY_LIGHT = new Color(1f, 0.43f, 0.17f, 1f);
    private static final Color TRIM = new Color(0.98f, 0.73f, 0.24f, 1f);
    private static final Color GLASS = new Color(0.57f, 0.83f, 0.84f, 1f);
    private static final Color GLASS_GLEAM = new Color(0.84f, 0.96f, 0.91f, 1f);
    private static final Color OUTLINE = new Color(0.22f, 0.17f, 0.15f, 1f);
    private static final Color HEADLIGHT = new Color(1f, 0.91f, 0.54f, 1f);
    private static final float WHEEL_RADIUS = 14f;

    private final ShapeRenderer shapeRenderer;
    private final OrthographicCamera camera;
    private final Vector2 position = new Vector2();
    private final Vector2 frontWheel = new Vector2();
    private final Vector2 rearWheel = new Vector2();
    private final float[] quad = new float[8];
    private final float[] line = new float[4];
    private float centerX;
    private float centerY;
    private float cosine;
    private float sine;

    public CarRenderer(ShapeRenderer shapeRenderer, OrthographicCamera camera) {
        if (shapeRenderer == null || camera == null) {
            throw new IllegalArgumentException("ShapeRenderer and camera are required");
        }
        this.shapeRenderer = shapeRenderer;
        this.camera = camera;
    }

    public void render(Car car) {
        if (car == null) {
            return;
        }

        car.getPosition(position);
        car.getFrontWheelPosition(frontWheel);
        car.getRearWheelPosition(rearWheel);
        centerX = position.x;
        centerY = position.y;
        float angle = car.getAngle();
        cosine = MathUtils.cosDeg(angle);
        sine = MathUtils.sinDeg(angle);

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        drawBody();
        drawWheel(frontWheel);
        drawWheel(rearWheel);
        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        drawBodyLines();
        drawWheelLines(frontWheel, car.getFrontWheelAngle());
        drawWheelLines(rearWheel, car.getRearWheelAngle());
        shapeRenderer.end();
    }

    private void drawBody() {
        // Dark undercarriage and rounded fender shapes sit behind the panels.
        shapeRenderer.setColor(METAL_DARK);
        drawRect(0f, -7f, 52f, 8f);

        shapeRenderer.setColor(BODY_SHADE);
        drawCircle(-22f, -7f, 17f);
        drawCircle(22f, -7f, 17f);

        shapeRenderer.setColor(BODY);
        drawRect(0f, 0f, 72f, 18f);
        drawRect(-25f, 4f, 19f, 11f);
        drawRect(20f, 5f, 27f, 10f);

        // Tall cabin silhouette and the sloped front of its roof.
        shapeRenderer.setColor(BODY_LIGHT);
        drawQuad(-17f, 8f, 9f, 8f, 7f, 27f, -9f, 27f);
        drawRect(-1f, 28f, 22f, 4f);
        drawRect(-1f, 24f, 17f, 3f);

        // Large side window, narrow windshield, and a simple reflected sky band.
        shapeRenderer.setColor(GLASS);
        drawQuad(-11f, 13f, 3f, 13f, 2f, 23f, -7f, 23f);
        drawQuad(4f, 13f, 10f, 13f, 7f, 22f, 4f, 23f);
        shapeRenderer.setColor(GLASS_GLEAM);
        drawQuad(-8f, 21f, -4f, 21f, 0f, 23f, -6f, 23f);

        // Side stripe, front/rear bumpers, grille, and lights.
        shapeRenderer.setColor(TRIM);
        drawRect(16f, -1f, 27f, 2.5f);
        drawRect(0f, 10f, 5f, 2f);

        shapeRenderer.setColor(METAL_DARK);
        drawRect(38f, -3f, 8f, 6f);
        drawRect(-38f, -3f, 7f, 6f);
        drawRect(33f, 2f, 3f, 9f);

        shapeRenderer.setColor(HEADLIGHT);
        drawRect(35f, 5f, 5f, 4f);
        shapeRenderer.setColor(BODY_SHADE);
        drawRect(-35f, 5f, 3f, 4f);

    }

    private void drawWheel(Vector2 wheel) {
        shapeRenderer.setColor(TIRE);
        shapeRenderer.circle(wheel.x, wheel.y, WHEEL_RADIUS);
        shapeRenderer.setColor(TIRE_EDGE);
        shapeRenderer.circle(wheel.x, wheel.y, 10.6f);
        shapeRenderer.setColor(METAL_DARK);
        shapeRenderer.circle(wheel.x, wheel.y, 8.2f);
        shapeRenderer.setColor(METAL);
        shapeRenderer.circle(wheel.x, wheel.y, 6.1f);
        shapeRenderer.setColor(TRIM);
        shapeRenderer.circle(wheel.x, wheel.y, 2.2f);
    }

    private void drawBodyLines() {
        shapeRenderer.setColor(OUTLINE);
        drawRectOutline(0f, 0f, 72f, 18f);
        drawQuadOutline(-17f, 8f, 9f, 8f, 7f, 27f, -9f, 27f);
        drawRectOutline(-1f, 28f, 22f, 4f);

        drawLine(-10f, 12f, -10f, 5f);
        drawLine(-10f, 5f, 5f, 5f);
        drawLine(5f, 5f, 5f, 12f);
        drawLine(-8f, 3f, -2f, 3f);
        drawLine(16f, 3f, 28f, 3f);
        drawLine(29f, -7f, 29f, 8f);

        shapeRenderer.setColor(BODY_SHADE);
        drawLine(-14f, -5f, -5f, -5f);
        drawLine(7f, -5f, 15f, -5f);
    }

    private void drawWheelLines(Vector2 wheel, float angle) {
        shapeRenderer.setColor(TIRE_EDGE);
        shapeRenderer.circle(wheel.x, wheel.y, 13.2f);
        shapeRenderer.setColor(OUTLINE);
        shapeRenderer.circle(wheel.x, wheel.y, 8.3f);

        // Short radial grooves give the tires a visible tread that rotates with the wheel.
        shapeRenderer.setColor(METAL);
        for (int i = 0; i < 12; i++) {
            float treadAngle = angle + i * 30f;
            float innerX = wheel.x + MathUtils.cosDeg(treadAngle) * 10.7f;
            float innerY = wheel.y + MathUtils.sinDeg(treadAngle) * 10.7f;
            float outerX = wheel.x + MathUtils.cosDeg(treadAngle) * 13.1f;
            float outerY = wheel.y + MathUtils.sinDeg(treadAngle) * 13.1f;
            shapeRenderer.line(innerX, innerY, outerX, outerY);
        }

        shapeRenderer.setColor(OUTLINE);
        for (int i = 0; i < 6; i++) {
            float spokeAngle = angle + i * 60f;
            shapeRenderer.line(
                    wheel.x + MathUtils.cosDeg(spokeAngle) * 2.5f,
                    wheel.y + MathUtils.sinDeg(spokeAngle) * 2.5f,
                    wheel.x + MathUtils.cosDeg(spokeAngle) * 5.4f,
                    wheel.y + MathUtils.sinDeg(spokeAngle) * 5.4f);
        }
    }

    private void drawRect(float x, float y, float width, float height) {
        drawQuad(x - width / 2f, y - height / 2f,
                x + width / 2f, y - height / 2f,
                x + width / 2f, y + height / 2f,
                x - width / 2f, y + height / 2f);
    }

    private void drawRectOutline(float x, float y, float width, float height) {
        drawQuadOutline(x - width / 2f, y - height / 2f,
                x + width / 2f, y - height / 2f,
                x + width / 2f, y + height / 2f,
                x - width / 2f, y + height / 2f);
    }

    private void drawQuad(float x1, float y1, float x2, float y2,
                          float x3, float y3, float x4, float y4) {
        transformQuad(x1, y1, x2, y2, x3, y3, x4, y4);
        shapeRenderer.triangle(quad[0], quad[1], quad[2], quad[3], quad[4], quad[5]);
        shapeRenderer.triangle(quad[4], quad[5], quad[6], quad[7], quad[0], quad[1]);
    }

    private void drawQuadOutline(float x1, float y1, float x2, float y2,
                                 float x3, float y3, float x4, float y4) {
        transformQuad(x1, y1, x2, y2, x3, y3, x4, y4);
        shapeRenderer.line(quad[0], quad[1], quad[2], quad[3]);
        shapeRenderer.line(quad[2], quad[3], quad[4], quad[5]);
        shapeRenderer.line(quad[4], quad[5], quad[6], quad[7]);
        shapeRenderer.line(quad[6], quad[7], quad[0], quad[1]);
    }

    private void transformQuad(float x1, float y1, float x2, float y2,
                               float x3, float y3, float x4, float y4) {
        transformPoint(x1, y1, 0);
        transformPoint(x2, y2, 2);
        transformPoint(x3, y3, 4);
        transformPoint(x4, y4, 6);
    }

    private void transformPoint(float x, float y, int index) {
        quad[index] = centerX + x * cosine - y * sine;
        quad[index + 1] = centerY + x * sine + y * cosine;
    }

    private void drawCircle(float x, float y, float radius) {
        float worldX = centerX + x * cosine - y * sine;
        float worldY = centerY + x * sine + y * cosine;
        shapeRenderer.circle(worldX, worldY, radius);
    }

    private void drawLine(float x1, float y1, float x2, float y2) {
        line[0] = centerX + x1 * cosine - y1 * sine;
        line[1] = centerY + x1 * sine + y1 * cosine;
        line[2] = centerX + x2 * cosine - y2 * sine;
        line[3] = centerY + x2 * sine + y2 * cosine;
        shapeRenderer.line(line[0], line[1], line[2], line[3]);
    }
}
