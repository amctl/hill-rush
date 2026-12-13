package com.pihu.hillclimb.rendering;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;

public class MoonBackground implements BackgroundRenderer {
    private final ShapeRenderer shapeRenderer;
    private final OrthographicCamera camera;

    private final Color spaceTop = new Color(0.02f, 0.03f, 0.09f, 1f);
    private final Color spaceMid = new Color(0.08f, 0.08f, 0.20f, 1f);
    private final Color spaceHorizon = new Color(0.15f, 0.16f, 0.29f, 1f);

    private final Color farRidge = new Color(0.14f, 0.16f, 0.25f, 1f);
    private final Color midRidge = new Color(0.22f, 0.24f, 0.33f, 1f);
    private final Color peakLight = new Color(0.54f, 0.54f, 0.56f, 1f);
    private final Color peakMid = new Color(0.38f, 0.39f, 0.44f, 1f);
    private final Color peakShadow = new Color(0.21f, 0.23f, 0.30f, 1f);

    private final Color mistBottom = new Color(0.26f, 0.28f, 0.38f, 0.42f);
    private final Color mistTop = new Color(0.26f, 0.28f, 0.38f, 0f);
    private final Color craterDark = new Color(0.16f, 0.18f, 0.24f, 1f);
    private final Color craterRim = new Color(0.56f, 0.57f, 0.60f, 0.55f);

    private static final float[] FAR_PROFILE = {
            0.25f, 0.55f, 0.38f, 0.85f, 0.60f, 0.32f, 0.72f, 0.95f, 0.45f, 0.28f
    };

    private static final float[] MID_PROFILE = {
            0.30f, 0.62f, 0.90f, 0.48f, 0.34f, 0.74f, 0.56f, 0.88f, 0.42f, 0.24f
    };

    private static final float[] PEAK_HEIGHTS = { 135f, 95f, 165f, 110f, 148f, 88f };
    private static final float[] PEAK_WIDTHS = { 190f, 150f, 220f, 165f, 200f, 145f };

    private float time = 0f;

    public MoonBackground(ShapeRenderer shapeRenderer, OrthographicCamera camera) {
        this.shapeRenderer = shapeRenderer;
        this.camera = camera;
    }

    @Override
    public void render() {
        time += Gdx.graphics.getDeltaTime();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        drawSpaceSky();
        drawStars(0.02f, 75f, 0.9f, 5);
        drawStars(0.05f, 115f, 1.3f, 19);
        drawStars(0.09f, 175f, 2.0f, 37);
        drawPlanets(0.05f);
        drawSoftRidge(0.12f, 165f, 85f, FAR_PROFILE, farRidge);
        drawSoftRidge(0.22f, 125f, 70f, MID_PROFILE, midRidge);
        drawShadedPeaks(0.36f);
        drawHorizonMist();
        drawCraters(0.52f);

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void drawSpaceSky() {
        float halfW = camera.viewportWidth * camera.zoom * 0.5f;
        float halfH = camera.viewportHeight * camera.zoom * 0.5f;
        float left = camera.position.x - halfW;
        float bottom = camera.position.y - halfH;
        float midY = camera.position.y - halfH * 0.1f;

        shapeRenderer.rect(
                left, midY, halfW * 2f, halfH * 1.1f,
                spaceMid, spaceMid, spaceTop, spaceTop);
        shapeRenderer.rect(
                left, bottom, halfW * 2f, midY - bottom,
                spaceHorizon, spaceHorizon, spaceMid, spaceMid);
    }

    private void drawStars(float parallax, float spacing, float size, int seedShift) {
        float halfW = camera.viewportWidth * camera.zoom * 0.5f;
        float halfH = camera.viewportHeight * camera.zoom * 0.5f;
        float camX = camera.position.x * parallax;
        float startX = (float) Math.floor((camX - halfW - spacing) / spacing) * spacing;
        float endX = camX + halfW + spacing;
        float baseY = camera.position.y - halfH * 0.02f;

        for (float x = startX; x < endX; x += spacing) {
            int col = (int) Math.floor(x / spacing) + seedShift;
            for (int row = 0; row < 4; row++) {
                int hash = Math.abs(col * 31 + row * 17 + seedShift);
                float offsetX = (hash % 75) * 1.15f;
                float offsetY = ((hash * 7) % 225);
                float twinkle = 0.45f + 0.55f * MathUtils.sin(time * 2.1f + hash);
                float drawX = x + offsetX + camera.position.x * (1f - parallax);
                float drawY = baseY + offsetY;

                if (hash % 5 == 0) {
                    shapeRenderer.setColor(0.68f, 0.86f, 1f, twinkle * 0.9f);
                } else if (hash % 7 == 0) {
                    shapeRenderer.setColor(1f, 0.85f, 0.72f, twinkle * 0.9f);
                } else {
                    shapeRenderer.setColor(1f, 0.98f, 0.92f, twinkle * 0.85f);
                }
                shapeRenderer.circle(drawX, drawY, size, 8);

                if (size > 1.5f && hash % 11 == 0) {
                    shapeRenderer.setColor(1f, 1f, 1f, twinkle * 0.85f);
                    shapeRenderer.rectLine(drawX - 6f, drawY, drawX + 6f, drawY, 1.3f);
                    shapeRenderer.rectLine(drawX, drawY - 6f, drawX, drawY + 6f, 1.3f);
                }
            }
        }
    }

    private void drawPlanets(float parallax) {
        float halfW = camera.viewportWidth * camera.zoom * 0.5f;
        float spacing = 520f;
        float camX = camera.position.x * parallax;
        float startX = (float) Math.floor((camX - halfW - spacing) / spacing) * spacing;
        float endX = camX + halfW + spacing;
        float shift = camera.position.x * (1f - parallax);

        for (float x = startX; x < endX; x += spacing) {
            int slot = (int) Math.floor(x / spacing);
            int type = Math.floorMod(slot, 5);
            float drawX = x + shift + 220f;
            float drawY = camera.position.y
                    + camera.viewportHeight * camera.zoom * (0.20f + (Math.floorMod(slot, 2) * 0.07f));

            if (type == 0) {
                drawEarth(drawX, drawY);
            } else if (type == 1) {
                drawMars(drawX, drawY);
            } else if (type == 2) {
                drawJupiter(drawX, drawY);
            } else if (type == 3) {
                drawSaturn(drawX, drawY);
            } else {
                drawNeptune(drawX, drawY);
            }
        }
    }

    private void drawEarth(float x, float y) {
        float r = 40f;

        shapeRenderer.setColor(0.25f, 0.65f, 1f, 0.10f);
        shapeRenderer.circle(x, y, r + 14f, 36);
        shapeRenderer.setColor(0.38f, 0.78f, 1f, 0.18f);
        shapeRenderer.circle(x, y, r + 6f, 36);

        shapeRenderer.setColor(0.06f, 0.22f, 0.58f, 1f);
        shapeRenderer.circle(x, y, r, 36);
        shapeRenderer.setColor(0.11f, 0.40f, 0.80f, 0.85f);
        shapeRenderer.circle(x - 5f, y + 5f, r * 0.85f, 32);
        shapeRenderer.setColor(0.20f, 0.56f, 0.94f, 0.55f);
        shapeRenderer.circle(x - 10f, y + 10f, r * 0.58f, 28);

        shapeRenderer.setColor(0.24f, 0.62f, 0.36f, 0.92f);
        shapeRenderer.ellipse(x - 20f, y + 6f, 18f, 14f, -20f);
        shapeRenderer.ellipse(x - 10f, y - 4f, 11f, 16f, 15f);
        shapeRenderer.ellipse(x + 4f, y - 16f, 13f, 11f, -15f);
        shapeRenderer.ellipse(x + 6f, y + 12f, 12f, 8f, 10f);

        shapeRenderer.setColor(1f, 1f, 1f, 0.40f);
        shapeRenderer.ellipse(x - 26f, y + 14f, 24f, 4.5f, -12f);
        shapeRenderer.ellipse(x - 12f, y + 2f, 30f, 4f, -8f);
        shapeRenderer.ellipse(x - 16f, y - 14f, 22f, 3.5f, -14f);
    }

    private void drawMars(float x, float y) {
        float r = 28f;

        shapeRenderer.setColor(0.92f, 0.42f, 0.22f, 0.12f);
        shapeRenderer.circle(x, y, r + 8f, 32);

        shapeRenderer.setColor(0.56f, 0.20f, 0.12f, 1f);
        shapeRenderer.circle(x, y, r, 32);
        shapeRenderer.setColor(0.78f, 0.34f, 0.20f, 0.85f);
        shapeRenderer.circle(x - 4f, y + 4f, r * 0.82f, 28);
        shapeRenderer.setColor(0.90f, 0.48f, 0.30f, 0.55f);
        shapeRenderer.circle(x - 8f, y + 8f, r * 0.52f, 24);

        shapeRenderer.setColor(0.44f, 0.16f, 0.10f, 0.65f);
        shapeRenderer.ellipse(x - 12f, y - 6f, 14f, 8f, 15f);
        shapeRenderer.ellipse(x + 2f, y + 4f, 10f, 6f, -20f);

        shapeRenderer.setColor(0.95f, 0.95f, 0.98f, 0.78f);
        shapeRenderer.ellipse(x - 9f, y + 19f, 16f, 5f, 0f);
    }

    private void drawJupiter(float x, float y) {
        float r = 36f;

        shapeRenderer.setColor(0.92f, 0.72f, 0.48f, 0.10f);
        shapeRenderer.circle(x, y, r + 8f, 36);

        shapeRenderer.setColor(0.62f, 0.42f, 0.26f, 1f);
        shapeRenderer.circle(x, y, r, 36);
        shapeRenderer.setColor(0.84f, 0.64f, 0.44f, 0.85f);
        shapeRenderer.circle(x - 5f, y + 5f, r * 0.84f, 32);

        shapeRenderer.setColor(0.94f, 0.84f, 0.68f, 0.75f);
        shapeRenderer.ellipse(x - 30f, y + 8f, 58f, 7f, -8f);
        shapeRenderer.ellipse(x - 28f, y - 10f, 54f, 6f, -8f);

        shapeRenderer.setColor(0.76f, 0.38f, 0.22f, 0.78f);
        shapeRenderer.ellipse(x - 32f, y - 2f, 62f, 6f, -8f);

        shapeRenderer.setColor(0.82f, 0.28f, 0.18f, 0.92f);
        shapeRenderer.ellipse(x - 8f, y - 10f, 13f, 8f, -8f);
    }

    private void drawSaturn(float x, float y) {
        float r = 22f;

        drawPlanetRingHalf(x, y, 48f, 13f, 16f, true);

        shapeRenderer.setColor(0.66f, 0.54f, 0.36f, 1f);
        shapeRenderer.circle(x, y, r, 28);
        shapeRenderer.setColor(0.88f, 0.76f, 0.54f, 0.85f);
        shapeRenderer.circle(x - 3f, y + 3f, r * 0.82f, 24);
        shapeRenderer.setColor(0.96f, 0.88f, 0.70f, 0.55f);
        shapeRenderer.ellipse(x - 16f, y + 2f, 32f, 6f, 16f);

        drawPlanetRingHalf(x, y, 48f, 13f, 16f, false);
    }

    private void drawNeptune(float x, float y) {
        float r = 27f;

        shapeRenderer.setColor(0.24f, 0.66f, 1f, 0.14f);
        shapeRenderer.circle(x, y, r + 9f, 32);

        shapeRenderer.setColor(0.10f, 0.24f, 0.62f, 1f);
        shapeRenderer.circle(x, y, r, 32);
        shapeRenderer.setColor(0.18f, 0.44f, 0.88f, 0.85f);
        shapeRenderer.circle(x - 4f, y + 4f, r * 0.82f, 28);
        shapeRenderer.setColor(0.32f, 0.68f, 0.98f, 0.55f);
        shapeRenderer.circle(x - 8f, y + 8f, r * 0.50f, 24);

        shapeRenderer.setColor(0.75f, 0.92f, 1f, 0.45f);
        shapeRenderer.ellipse(x - 18f, y + 4f, 24f, 4f, -10f);
        shapeRenderer.ellipse(x - 10f, y - 10f, 18f, 3.5f, -10f);
    }

    private void drawPlanetRingHalf(float cx, float cy, float rx, float ry, float tiltDeg, boolean backHalf) {
        float cos = MathUtils.cosDeg(tiltDeg);
        float sin = MathUtils.sinDeg(tiltDeg);
        float startDeg = backHalf ? 0f : 180f;
        float endDeg = backHalf ? 180f : 360f;
        int steps = 20;

        for (int band = 0; band < 2; band++) {
            float scale = band == 0 ? 1f : 0.78f;
            float width = band == 0 ? 3.2f : 2.0f;
            if (band == 0) {
                shapeRenderer.setColor(0.92f, 0.84f, 0.68f, backHalf ? 0.35f : 0.78f);
            } else {
                shapeRenderer.setColor(0.78f, 0.68f, 0.54f, backHalf ? 0.25f : 0.58f);
            }

            float prevX = 0f;
            float prevY = 0f;
            for (int i = 0; i <= steps; i++) {
                float deg = MathUtils.lerp(startDeg, endDeg, i / (float) steps);
                float lx = MathUtils.cosDeg(deg) * rx * scale;
                float ly = MathUtils.sinDeg(deg) * ry * scale;
                float wx = cx + lx * cos - ly * sin;
                float wy = cy + lx * sin + ly * cos;
                if (i > 0) {
                    shapeRenderer.rectLine(prevX, prevY, wx, wy, width);
                }
                prevX = wx;
                prevY = wy;
            }
        }
    }

    private void drawSoftRidge(float parallax, float maxHeight, float stepWidth, float[] profile, Color color) {
        float halfW = camera.viewportWidth * camera.zoom * 0.5f;
        float camX = camera.position.x * parallax;
        float startX = (float) Math.floor((camX - halfW - stepWidth * 2f) / stepWidth) * stepWidth;
        float endX = camX + halfW + stepWidth * 2f;
        float baseY = camera.position.y - camera.viewportHeight * camera.zoom * 0.24f;
        float bottomY = camera.position.y - camera.viewportHeight * camera.zoom * 0.55f;
        float shift = camera.position.x * (1f - parallax);

        int len = profile.length;
        shapeRenderer.setColor(color);
        for (float x = startX; x < endX; x += stepWidth) {
            int idx = (int) Math.floor(x / stepWidth);
            float h1 = profile[Math.floorMod(idx, len)] * maxHeight;
            float h2 = profile[Math.floorMod(idx + 1, len)] * maxHeight;
            float x1 = x + shift;
            float x2 = x1 + stepWidth;
            shapeRenderer.triangle(x1, bottomY, x1, baseY + h1, x2, baseY + h2);
            shapeRenderer.triangle(x1, bottomY, x2, baseY + h2, x2, bottomY);
        }
    }

    private void drawShadedPeaks(float parallax) {
        float halfW = camera.viewportWidth * camera.zoom * 0.5f;
        float camX = camera.position.x * parallax;
        float spacing = 145f;
        float startX = (float) Math.floor((camX - halfW - 260f) / spacing) * spacing;
        float endX = camX + halfW + 260f;
        float baseY = camera.position.y - camera.viewportHeight * camera.zoom * 0.26f;
        float bottomY = camera.position.y - camera.viewportHeight * camera.zoom * 0.55f;
        float shift = camera.position.x * (1f - parallax);

        shapeRenderer.setColor(peakShadow);
        shapeRenderer.rect(startX + shift, bottomY, endX - startX + 260f, baseY - bottomY);

        for (float x = startX; x < endX; x += spacing) {
            int idx = Math.floorMod((int) Math.floor(x / spacing), PEAK_HEIGHTS.length);
            float h = PEAK_HEIGHTS[idx];
            float w = PEAK_WIDTHS[idx];
            float leftX = x + shift;
            float rightX = leftX + w;
            float peakX = leftX + w * 0.44f;
            float peakY = baseY + h;
            float ridgeX = leftX + w * 0.52f;
            float shoulderX = leftX + w * 0.22f;
            float shoulderY = baseY + h * 0.46f;

            shapeRenderer.setColor(peakLight);
            shapeRenderer.triangle(leftX, baseY, shoulderX, shoulderY, ridgeX, baseY);
            shapeRenderer.triangle(shoulderX, shoulderY, peakX, peakY, ridgeX, baseY);

            shapeRenderer.setColor(peakMid);
            shapeRenderer.triangle(peakX, peakY, ridgeX + 12f, baseY + h * 0.35f, ridgeX, baseY);

            shapeRenderer.setColor(peakShadow);
            shapeRenderer.triangle(peakX, peakY, ridgeX, baseY, rightX, baseY);

            if (idx % 2 == 0) {
                float cx = leftX + w * 0.34f;
                float cy = baseY + h * 0.32f;
                shapeRenderer.setColor(craterDark);
                shapeRenderer.ellipse(cx - 10f, cy - 5f, 20f, 10f, 20f);
                shapeRenderer.setColor(craterRim);
                shapeRenderer.ellipse(cx - 11f, cy - 4f, 16f, 6f, 20f);
            }
        }
    }

    private void drawHorizonMist() {
        float halfW = camera.viewportWidth * camera.zoom * 0.5f;
        float left = camera.position.x - halfW;
        float baseY = camera.position.y - camera.viewportHeight * camera.zoom * 0.26f;
        shapeRenderer.rect(
                left, baseY - 12f, halfW * 2f, 58f,
                mistBottom, mistBottom, mistTop, mistTop);
    }

    private void drawCraters(float parallax) {
        float halfW = camera.viewportWidth * camera.zoom * 0.5f;
        float camX = camera.position.x * parallax;
        float spacing = 190f;
        float startX = (float) Math.floor((camX - halfW - spacing) / spacing) * spacing;
        float endX = camX + halfW + spacing;
        float baseY = camera.position.y - camera.viewportHeight * camera.zoom * 0.27f;
        float shift = camera.position.x * (1f - parallax);

        for (float x = startX; x < endX; x += spacing) {
            int idx = (int) Math.floor(x / spacing);
            float r = 16f + Math.floorMod(idx, 3) * 10f;
            float drawX = x + shift;
            float drawY = baseY - (Math.floorMod(idx, 2) * 18f);

            shapeRenderer.setColor(craterRim);
            shapeRenderer.ellipse(drawX - 2f, drawY - 2f, r * 2f + 4f, r * 0.72f + 3f);
            shapeRenderer.setColor(craterDark);
            shapeRenderer.ellipse(drawX, drawY, r * 2f, r * 0.68f);
        }
    }
}