package com.pihu.hillclimb.rendering;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.pihu.hillclimb.car.Car;
import com.pihu.hillclimb.car.VehicleCustomization;
import com.pihu.hillclimb.car.VehicleType;
import com.pihu.hillclimb.physics.GamePhysics;

/**
 * Draws all vehicle types, customization colors, suspension links,
 * rotating wheels, and the driver (including Driver Down visual state).
 */
public final class CarRenderer {
    private static final Color TIRE = new Color(0.13f, 0.16f, 0.17f, 1f);
    private static final Color TIRE_EDGE = new Color(0.26f, 0.29f, 0.29f, 1f);
    private static final Color METAL_DARK = new Color(0.24f, 0.30f, 0.31f, 1f);
    private static final Color METAL = new Color(0.76f, 0.82f, 0.78f, 1f);
    private static final Color GLASS = new Color(0.57f, 0.83f, 0.84f, 0.85f);
    private static final Color GLASS_GLEAM = new Color(0.84f, 0.96f, 0.91f, 0.90f);
    private static final Color OUTLINE = new Color(0.18f, 0.15f, 0.14f, 1f);
    private static final Color HEADLIGHT = new Color(1f, 0.91f, 0.54f, 1f);
    private static final Color TAIL_LIGHT = new Color(0.88f, 0.20f, 0.16f, 1f);
    private static final Color SUIT_DARK = new Color(0.18f, 0.21f, 0.26f, 1f);
    private static final Color VISOR_DARK = new Color(0.10f, 0.14f, 0.20f, 1f);
    private static final Color CRASH_STAR = new Color(1.0f, 0.84f, 0.20f, 1f);

    private final ShapeRenderer shapeRenderer;
    private final OrthographicCamera camera;
    private final Vector2 position = new Vector2();
    private final Vector2 frontWheel = new Vector2();
    private final Vector2 rearWheel = new Vector2();
    private final float[] quad = new float[8];
    private final float[] line = new float[4];

    private final Color bodyColor = new Color();
    private final Color bodyLight = new Color();
    private final Color bodyShade = new Color();
    private final Color trimColor = new Color();
    private final Color rimColor = new Color();
    private final Color helmetColor = new Color();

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
        render(car, false, 0f);
    }

    public void render(Car car, boolean driverCrashed, float crashAnimTime) {
        if (car == null) {
            return;
        }

        car.getPosition(position);
        car.getFrontWheelPosition(frontWheel);
        car.getRearWheelPosition(rearWheel);
        renderInternal(
                car.getCustomization(),
                position.x,
                position.y,
                car.getAngle(),
                frontWheel,
                rearWheel,
                car.getFrontWheelAngle(),
                car.getRearWheelAngle(),
                driverCrashed,
                crashAnimTime);
    }

    /** Renders a standalone vehicle preview (used by the Garage / Vehicle Select screen). */
    public void renderPreview(
            VehicleCustomization customization,
            float worldCenterX,
            float worldCenterY,
            float chassisAngleDeg,
            float wheelAngleDeg,
            float suspensionOffsetPx) {
        if (customization == null) {
            return;
        }
        VehicleType type = customization.getVehicleType();
        float cos = MathUtils.cosDeg(chassisAngleDeg);
        float sin = MathUtils.sinDeg(chassisAngleDeg);
        float axleOffsetX = type.wheelOffsetXMeters * GamePhysics.PIXELS_PER_METER;
        float axleOffsetY = -type.chassisHeightAboveAxleMeters * GamePhysics.PIXELS_PER_METER + suspensionOffsetPx;

        frontWheel.set(
                worldCenterX + axleOffsetX * cos - axleOffsetY * sin,
                worldCenterY + axleOffsetX * sin + axleOffsetY * cos);
        rearWheel.set(
                worldCenterX + (-axleOffsetX) * cos - axleOffsetY * sin,
                worldCenterY + (-axleOffsetX) * sin + axleOffsetY * cos);

        renderInternal(
                customization,
                worldCenterX,
                worldCenterY,
                chassisAngleDeg,
                frontWheel,
                rearWheel,
                wheelAngleDeg,
                wheelAngleDeg,
                false,
                0f);
    }

    private void renderInternal(
            VehicleCustomization customization,
            float posX,
            float posY,
            float angleDeg,
            Vector2 frontWheelPos,
            Vector2 rearWheelPos,
            float frontWheelAngle,
            float rearWheelAngle,
            boolean driverCrashed,
            float crashAnimTime) {

        VehicleType type = customization.getVehicleType();
        bodyColor.set(customization.getBodyColor());
        customization.getBodyLightColor(bodyLight);
        customization.getBodyShadeColor(bodyShade);
        trimColor.set(customization.getTrimColor());
        rimColor.set(customization.getRimColor());
        helmetColor.set(customization.getHelmetColor());

        centerX = posX;
        centerY = posY;
        cosine = MathUtils.cosDeg(angleDeg);
        sine = MathUtils.sinDeg(angleDeg);

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        switch (type) {
            case DUNE_BUGGY -> drawDuneBuggyFilled(driverCrashed, crashAnimTime);
            case MONSTER_TRUCK -> drawMonsterTruckFilled(frontWheelPos, rearWheelPos, driverCrashed, crashAnimTime);
            case TRAIL_JEEP -> drawTrailJeepFilled(driverCrashed, crashAnimTime);
        }
        drawWheel(frontWheelPos, type);
        drawWheel(rearWheelPos, type);
        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        switch (type) {
            case DUNE_BUGGY -> drawDuneBuggyLines(driverCrashed);
            case MONSTER_TRUCK -> drawMonsterTruckLines(driverCrashed);
            case TRAIL_JEEP -> drawTrailJeepLines(driverCrashed);
        }
        drawWheelLines(frontWheelPos, frontWheelAngle, type);
        drawWheelLines(rearWheelPos, rearWheelAngle, type);
        shapeRenderer.end();
    }

    // =========================================================================
    // 1. TRAIL JEEP
    // =========================================================================
    private void drawTrailJeepFilled(boolean driverCrashed, float crashAnimTime) {
        shapeRenderer.setColor(METAL_DARK);
        drawRect(0f, -7f, 52f, 8f);

        shapeRenderer.setColor(bodyShade);
        drawCircle(-22f, -7f, 17f);
        drawCircle(22f, -7f, 17f);

        shapeRenderer.setColor(bodyColor);
        drawRect(0f, 0f, 72f, 18f);
        drawRect(-25f, 4f, 19f, 11f);
        drawRect(20f, 5f, 27f, 10f);

        // Cabin frame and roof
        shapeRenderer.setColor(bodyLight);
        drawQuad(-18f, 8f, 10f, 8f, 8f, 27f, -11f, 27f);
        drawRect(-1f, 28f, 22f, 4f);
        drawRect(-1f, 24f, 17f, 3f);

        // Cabin interior background behind driver
        shapeRenderer.setColor(0.14f, 0.18f, 0.22f, 1f);
        drawQuad(-13f, 11f, 6f, 11f, 4f, 24f, -9f, 24f);

        // Driver sits inside the cabin
        drawDriverFilled(VehicleType.TRAIL_JEEP, driverCrashed, crashAnimTime);

        // Subtle windshield / side glass overlay
        shapeRenderer.setColor(GLASS.r, GLASS.g, GLASS.b, 0.35f);
        drawQuad(-12f, 12f, 3f, 12f, 2f, 23f, -8f, 23f);
        drawQuad(4f, 12f, 10f, 12f, 7f, 22f, 4f, 23f);
        shapeRenderer.setColor(GLASS_GLEAM.r, GLASS_GLEAM.g, GLASS_GLEAM.b, 0.45f);
        drawQuad(-9f, 21f, -5f, 21f, -1f, 23f, -7f, 23f);

        // Side trim stripe, door handle, bumpers, grille, lights
        shapeRenderer.setColor(trimColor);
        drawRect(15f, -1f, 28f, 2.8f);
        drawRect(-1f, 10f, 6f, 2f);

        shapeRenderer.setColor(METAL_DARK);
        drawRect(38f, -3f, 8f, 6f);
        drawRect(-38f, -3f, 7f, 6f);
        drawRect(33f, 2f, 3f, 9f);

        shapeRenderer.setColor(HEADLIGHT);
        drawRect(35f, 5f, 5f, 4f);
        shapeRenderer.setColor(TAIL_LIGHT);
        drawRect(-35f, 5f, 3.5f, 4f);
    }

    private void drawTrailJeepLines(boolean driverCrashed) {
        shapeRenderer.setColor(OUTLINE);
        drawRectOutline(0f, 0f, 72f, 18f);
        drawQuadOutline(-18f, 8f, 10f, 8f, 8f, 27f, -11f, 27f);
        drawRectOutline(-1f, 28f, 22f, 4f);

        drawLine(-10f, 12f, -10f, 5f);
        drawLine(-10f, 5f, 5f, 5f);
        drawLine(5f, 5f, 5f, 12f);
        drawLine(-8f, 3f, -2f, 3f);
        drawLine(16f, 3f, 28f, 3f);
        drawLine(29f, -7f, 29f, 8f);

        shapeRenderer.setColor(bodyShade);
        drawLine(-14f, -5f, -5f, -5f);
        drawLine(7f, -5f, 15f, -5f);

        drawDriverLines(VehicleType.TRAIL_JEEP, driverCrashed);
    }

    // =========================================================================
    // 2. DUNE BUGGY
    // =========================================================================
    private void drawDuneBuggyFilled(boolean driverCrashed, float crashAnimTime) {
        // Underbody skid plate & rear engine housing
        shapeRenderer.setColor(METAL_DARK);
        drawQuad(-33f, -5f, 30f, -5f, 34f, 0f, -31f, 2f);
        drawRect(-26f, 4f, 14f, 10f);

        // Angled exhaust pipe
        shapeRenderer.setColor(METAL);
        drawQuad(-32f, 5f, -26f, 5f, -35f, 12f, -39f, 10f);

        // Sleek tapered buggy body & side pods
        shapeRenderer.setColor(bodyShade);
        drawQuad(-31f, -2f, 33f, -2f, 36f, 4f, -28f, 6f);
        shapeRenderer.setColor(bodyColor);
        drawQuad(-24f, 0f, 18f, 0f, 35f, 5f, -22f, 9f);
        shapeRenderer.setColor(bodyLight);
        drawQuad(8f, 4f, 34f, 4f, 29f, 9f, 6f, 9f);

        // Trim side racing stripe & number plate
        shapeRenderer.setColor(trimColor);
        drawQuad(-14f, 2f, 22f, 2f, 25f, 4.5f, -12f, 4.5f);

        // Rear wing spoiler
        shapeRenderer.setColor(METAL_DARK);
        drawQuad(-25f, 8f, -21f, 8f, -25f, 21f, -29f, 21f);
        shapeRenderer.setColor(bodyColor);
        drawQuad(-34f, 20f, -19f, 20f, -17f, 23f, -36f, 24f);
        shapeRenderer.setColor(trimColor);
        drawRect(-26f, 22f, 15f, 1.8f);

        // Visible driver inside open rollcage
        drawDriverFilled(VehicleType.DUNE_BUGGY, driverCrashed, crashAnimTime);

        // Tubular rollcage bars in trim color
        shapeRenderer.setColor(trimColor);
        drawThickLine(-19f, 8f, -13f, 23f, 3.2f);
        drawThickLine(-13f, 23f, 3f, 23f, 3.2f);
        drawThickLine(3f, 23f, 13f, 8f, 3.0f);
        drawThickLine(-17f, 14f, -24f, 8f, 2.6f);

        // Front bumper & dual desert lights
        shapeRenderer.setColor(METAL_DARK);
        drawQuad(32f, -4f, 38f, -2f, 36f, 4f, 31f, 3f);
        shapeRenderer.setColor(HEADLIGHT);
        drawCircle(32f, 6f, 3.2f);
        shapeRenderer.setColor(TAIL_LIGHT);
        drawRect(-32f, 3f, 3f, 3f);
    }

    private void drawDuneBuggyLines(boolean driverCrashed) {
        shapeRenderer.setColor(OUTLINE);
        drawQuadOutline(-24f, 0f, 18f, 0f, 35f, 5f, -22f, 9f);
        drawQuadOutline(-34f, 20f, -19f, 20f, -17f, 23f, -36f, 24f);
        drawLine(-19f, 8f, -13f, 23f);
        drawLine(-13f, 23f, 3f, 23f);
        drawLine(3f, 23f, 13f, 8f);
        drawDriverLines(VehicleType.DUNE_BUGGY, driverCrashed);
    }

    // =========================================================================
    // 3. MONSTER TRUCK
    // =========================================================================
    private void drawMonsterTruckFilled(
            Vector2 frontWheelPos,
            Vector2 rearWheelPos,
            boolean driverCrashed,
            float crashAnimTime) {

        // Lifted suspension struts connecting chassis undercarriage to wheel axles
        drawSuspensionStrut(17f, -6f, frontWheelPos);
        drawSuspensionStrut(-17f, -6f, rearWheelPos);

        // Heavy steel undercarriage frame
        shapeRenderer.setColor(METAL_DARK);
        drawRect(0f, -8f, 58f, 8f);
        drawQuad(-14f, -12f, 14f, -12f, 20f, -6f, -20f, -6f);

        // Main lifted pickup body & wheel arches
        shapeRenderer.setColor(bodyShade);
        drawRect(-22f, -4f, 24f, 10f);
        drawRect(22f, -4f, 24f, 10f);

        shapeRenderer.setColor(bodyColor);
        drawRect(0f, 3f, 76f, 18f);
        drawQuad(14f, 9f, 36f, 9f, 34f, 15f, 14f, 15f);

        // Pickup cab
        shapeRenderer.setColor(bodyLight);
        drawQuad(-10f, 11f, 16f, 11f, 13f, 29f, -8f, 29f);
        drawRect(3f, 30f, 22f, 4f);

        // Cab interior behind driver
        shapeRenderer.setColor(0.14f, 0.18f, 0.22f, 1f);
        drawQuad(-5f, 13f, 12f, 13f, 10f, 26f, -4f, 26f);

        // Driver inside pickup cab
        drawDriverFilled(VehicleType.MONSTER_TRUCK, driverCrashed, crashAnimTime);

        // Cab window glass
        shapeRenderer.setColor(GLASS.r, GLASS.g, GLASS.b, 0.36f);
        drawQuad(-4f, 14f, 11f, 14f, 9f, 25f, -3f, 25f);
        shapeRenderer.setColor(GLASS_GLEAM.r, GLASS_GLEAM.g, GLASS_GLEAM.b, 0.45f);
        drawQuad(-2f, 23f, 4f, 23f, 7f, 25f, -1f, 25f);

        // Truck bed rollbar + twin floodlights
        shapeRenderer.setColor(METAL_DARK);
        drawThickLine(-11f, 11f, -16f, 27f, 3.2f);
        drawThickLine(-16f, 27f, -9f, 27f, 3.0f);
        shapeRenderer.setColor(HEADLIGHT);
        drawCircle(-14f, 29f, 3.0f);
        drawCircle(-9f, 29f, 3.0f);

        // Accent racing stripe, bullbar bumper, headlights
        shapeRenderer.setColor(trimColor);
        drawRect(0f, 2f, 70f, 3.2f);
        drawRect(-26f, 12f, 18f, 2.2f);

        shapeRenderer.setColor(METAL_DARK);
        drawRect(39f, -1f, 8f, 10f);
        drawRect(-39f, -1f, 7f, 9f);
        shapeRenderer.setColor(METAL);
        drawRect(41f, 5f, 4f, 8f);

        shapeRenderer.setColor(HEADLIGHT);
        drawRect(37f, 8f, 5f, 4.5f);
        shapeRenderer.setColor(TAIL_LIGHT);
        drawRect(-37f, 7f, 3.5f, 4.5f);
    }

    private void drawMonsterTruckLines(boolean driverCrashed) {
        shapeRenderer.setColor(OUTLINE);
        drawRectOutline(0f, 3f, 76f, 18f);
        drawQuadOutline(-10f, 11f, 16f, 11f, 13f, 29f, -8f, 29f);
        drawRectOutline(3f, 30f, 22f, 4f);
        drawLine(-10f, 11f, -10f, -4f);
        drawLine(14f, 11f, 14f, -4f);
        drawDriverLines(VehicleType.MONSTER_TRUCK, driverCrashed);
    }

    private void drawSuspensionStrut(float localX, float localY, Vector2 wheelWorldPos) {
        float attachX = centerX + localX * cosine - localY * sine;
        float attachY = centerY + localX * sine + localY * cosine;
        shapeRenderer.setColor(METAL_DARK);
        shapeRenderer.rectLine(attachX, attachY, wheelWorldPos.x, wheelWorldPos.y, 4.2f);

        float midX = (attachX + wheelWorldPos.x) * 0.5f;
        float midY = (attachY + wheelWorldPos.y) * 0.5f;
        shapeRenderer.setColor(trimColor);
        shapeRenderer.rectLine(attachX, attachY, midX, midY, 5.4f);
    }

    // =========================================================================
    // DRIVER FIGURE & DRIVER-DOWN FEEDBACK
    // =========================================================================
    private void drawDriverFilled(VehicleType type, boolean driverCrashed, float crashAnimTime) {
        float headX = type.driverHeadOffsetXMeters * GamePhysics.PIXELS_PER_METER;
        float headY = type.driverHeadOffsetYMeters * GamePhysics.PIXELS_PER_METER;
        float headRadius = 6.2f;

        if (driverCrashed) {
            headX += 3.5f;
            headY -= 4.2f;
        }

        // Torso
        shapeRenderer.setColor(SUIT_DARK);
        float torsoTilt = driverCrashed ? 4.5f : 1.0f;
        drawQuad(headX - 5f, headY - 13f, headX + 4f, headY - 13f,
                headX + 3f + torsoTilt, headY - 3f, headX - 4f + torsoTilt, headY - 3f);

        // Arm reaching forward toward steering wheel
        shapeRenderer.setColor(bodyLight);
        drawThickLine(headX + torsoTilt, headY - 6f, headX + 8.5f, headY - 8.5f, 2.6f);

        // Helmet shell
        shapeRenderer.setColor(helmetColor);
        drawCircle(headX, headY, headRadius);

        // Helmet trim stripe
        shapeRenderer.setColor(trimColor);
        drawQuad(headX - 4f, headY + 2f, headX + 2f, headY + 3.5f,
                headX + 1f, headY + 5.5f, headX - 4.5f, headY + 4f);

        // Visor
        shapeRenderer.setColor(VISOR_DARK);
        drawQuad(headX + 1f, headY - 2f, headX + 6.0f, headY - 1.5f,
                headX + 5.8f, headY + 2.4f, headX + 1f, headY + 2.2f);

        // Driver Down dizzy stars orbiting above the helmet
        if (driverCrashed) {
            shapeRenderer.setColor(CRASH_STAR);
            for (int i = 0; i < 3; i++) {
                float orbit = crashAnimTime * 5.2f + i * (MathUtils.PI2 / 3f);
                float sx = headX + MathUtils.cos(orbit) * 9.5f;
                float sy = headY + 10.5f + MathUtils.sin(orbit) * 3.5f;
                drawCircle(sx, sy, 2.0f);
            }
        }
    }

    private void drawDriverLines(VehicleType type, boolean driverCrashed) {
        float headX = type.driverHeadOffsetXMeters * GamePhysics.PIXELS_PER_METER;
        float headY = type.driverHeadOffsetYMeters * GamePhysics.PIXELS_PER_METER;
        if (driverCrashed) {
            headX += 3.5f;
            headY -= 4.2f;
            // Small red X across visor
            shapeRenderer.setColor(TAIL_LIGHT);
            drawLine(headX + 1.5f, headY - 1.5f, headX + 5.2f, headY + 1.8f);
            drawLine(headX + 1.5f, headY + 1.8f, headX + 5.2f, headY - 1.5f);
        } else {
            // Steering wheel line
            shapeRenderer.setColor(METAL_DARK);
            drawLine(headX + 7f, headY - 11f, headX + 10f, headY - 6f);
        }
    }

    // =========================================================================
    // WHEELS
    // =========================================================================
    private void drawWheel(Vector2 wheel, VehicleType type) {
        float r = type.wheelVisualRadiusPx;
        shapeRenderer.setColor(TIRE);
        shapeRenderer.circle(wheel.x, wheel.y, r);
        shapeRenderer.setColor(TIRE_EDGE);
        shapeRenderer.circle(wheel.x, wheel.y, r * 0.76f);
        shapeRenderer.setColor(METAL_DARK);
        shapeRenderer.circle(wheel.x, wheel.y, r * 0.59f);
        shapeRenderer.setColor(rimColor);
        shapeRenderer.circle(wheel.x, wheel.y, r * 0.44f);
        shapeRenderer.setColor(trimColor);
        shapeRenderer.circle(wheel.x, wheel.y, Math.max(2.0f, r * 0.16f));
    }

    private void drawWheelLines(Vector2 wheel, float angle, VehicleType type) {
        float r = type.wheelVisualRadiusPx;
        shapeRenderer.setColor(TIRE_EDGE);
        shapeRenderer.circle(wheel.x, wheel.y, r * 0.94f);
        shapeRenderer.setColor(OUTLINE);
        shapeRenderer.circle(wheel.x, wheel.y, r * 0.59f);

        int treadCount = (type == VehicleType.MONSTER_TRUCK) ? 14 : 12;
        float treadStep = 360f / treadCount;
        shapeRenderer.setColor(METAL);
        for (int i = 0; i < treadCount; i++) {
            float treadAngle = angle + i * treadStep;
            float innerX = wheel.x + MathUtils.cosDeg(treadAngle) * (r * 0.76f);
            float innerY = wheel.y + MathUtils.sinDeg(treadAngle) * (r * 0.76f);
            float outerX = wheel.x + MathUtils.cosDeg(treadAngle) * (r * 0.94f);
            float outerY = wheel.y + MathUtils.sinDeg(treadAngle) * (r * 0.94f);
            shapeRenderer.line(innerX, innerY, outerX, outerY);
        }

        int spokeCount = (type == VehicleType.DUNE_BUGGY) ? 5 : 6;
        float spokeStep = 360f / spokeCount;
        shapeRenderer.setColor(OUTLINE);
        for (int i = 0; i < spokeCount; i++) {
            float spokeAngle = angle + i * spokeStep;
            shapeRenderer.line(
                    wheel.x + MathUtils.cosDeg(spokeAngle) * (r * 0.18f),
                    wheel.y + MathUtils.sinDeg(spokeAngle) * (r * 0.18f),
                    wheel.x + MathUtils.cosDeg(spokeAngle) * (r * 0.40f),
                    wheel.y + MathUtils.sinDeg(spokeAngle) * (r * 0.40f));
        }
    }

    // =========================================================================
    // LOCAL-TO-WORLD SHAPE HELPERS
    // =========================================================================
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

    private void drawThickLine(float x1, float y1, float x2, float y2, float thickness) {
        float wx1 = centerX + x1 * cosine - y1 * sine;
        float wy1 = centerY + x1 * sine + y1 * cosine;
        float wx2 = centerX + x2 * cosine - y2 * sine;
        float wy2 = centerY + x2 * sine + y2 * cosine;
        shapeRenderer.rectLine(wx1, wy1, wx2, wy2, thickness);
    }
}
