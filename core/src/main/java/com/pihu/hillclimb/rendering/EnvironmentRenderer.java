
package com.pihu.hillclimb.rendering;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class EnvironmentRenderer implements BackgroundRenderer {

        private final ShapeRenderer shapeRenderer;
        private final OrthographicCamera camera;

        private final Color farMountainColor = new Color(0.48f, 0.67f, 0.72f, 1f);
        private final Color nearMountainColor = new Color(0.36f, 0.58f, 0.54f, 1f);
        private final Color farHillColor = new Color(0.47f, 0.72f, 0.36f, 1f);
        private final Color nearHillColor = new Color(0.31f, 0.62f, 0.27f, 1f);
        private final Color cloudColor = new Color(0.96f, 0.97f, 0.94f, 1f);
        private final Color snowColor = new Color(0.91f, 0.94f, 0.93f, 1f);

        public EnvironmentRenderer(
                        ShapeRenderer shapeRenderer,
                        OrthographicCamera camera) {

                if (shapeRenderer == null || camera == null) {
                        throw new IllegalArgumentException(
                                        "ShapeRenderer and camera are required");
                }

                this.shapeRenderer = shapeRenderer;
                this.camera = camera;
        }

        public void render() {

                shapeRenderer.setProjectionMatrix(camera.combined);
                shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

                drawClouds();

                drawMountains(
                                0.15f,
                                170f,
                                190f,
                                farMountainColor,
                                true);

                drawMountains(
                                0.30f,
                                115f,
                                150f,
                                nearMountainColor,
                                false);

                drawRollingHills(
                                0.45f,
                                75f,
                                210f,
                                farHillColor);

                drawRollingHills(
                                0.70f,
                                48f,
                                170f,
                                nearHillColor);

                shapeRenderer.end();
        }

        private void drawClouds() {

                shapeRenderer.setColor(cloudColor);

                float halfWidth = camera.viewportWidth * camera.zoom * 0.5f;
                float centerX = camera.position.x * 0.12f;
                float spacing = 260f;

                float startX = (float) Math.floor(
                                (centerX - halfWidth - spacing) / spacing) * spacing;

                float endX = centerX + halfWidth + spacing;

                float cloudY = camera.position.y
                                + camera.viewportHeight * camera.zoom * 0.30f;

                for (float x = startX; x < endX; x += spacing) {

                        int index = (int) Math.floor(x / spacing);
                        float variation = Math.floorMod(index, 3) * 18f;

                        float y = cloudY + variation;
                        float drawX = x + camera.position.x * (1f - 0.12f);

                        shapeRenderer.circle(drawX, y, 17f);
                        shapeRenderer.circle(drawX + 20f, y + 8f, 22f);
                        shapeRenderer.circle(drawX + 44f, y, 17f);

                        shapeRenderer.rect(
                                        drawX,
                                        y - 10f,
                                        44f,
                                        20f);
                }
        }

        private void drawMountains(
                        float parallax,
                        float height,
                        float width,
                        Color color,
                        boolean snowCaps) {

                shapeRenderer.setColor(color);

                float halfWidth = camera.viewportWidth * camera.zoom * 0.5f;
                float centerX = camera.position.x * parallax;
                float spacing = width * 0.72f;

                float startX = (float) Math.floor(
                                (centerX - halfWidth - width) / spacing) * spacing;

                float endX = centerX + halfWidth + width;

                float baseY = camera.position.y
                                - camera.viewportHeight * camera.zoom * 0.15f;

                for (float x = startX; x < endX; x += spacing) {

                        int index = (int) Math.floor(x / spacing);
                        float variation = Math.floorMod(index, 3) * 22f;

                        float mountainHeight = height + variation;
                        float drawX = x + camera.position.x * (1f - parallax);
                        float peakX = drawX + width * 0.5f;
                        float peakY = baseY + mountainHeight;

                        shapeRenderer.triangle(
                                        drawX, baseY,
                                        peakX, peakY,
                                        drawX + width, baseY);

                        if (snowCaps && mountainHeight > 180f) {

                                shapeRenderer.setColor(snowColor);

                                shapeRenderer.triangle(
                                                peakX,
                                                peakY,
                                                peakX - width * 0.09f,
                                                peakY - mountainHeight * 0.20f,
                                                peakX + width * 0.09f,
                                                peakY - mountainHeight * 0.20f);

                                shapeRenderer.setColor(color);
                        }
                }
        }

        private void drawRollingHills(
                        float parallax,
                        float height,
                        float width,
                        Color color) {

                shapeRenderer.setColor(color);

                float halfWidth = camera.viewportWidth * camera.zoom * 0.5f;
                float centerX = camera.position.x * parallax;
                float spacing = width * 0.7f;

                float startX = (float) Math.floor(
                                (centerX - halfWidth - width) / spacing) * spacing;

                float endX = centerX + halfWidth + width;

                float bottomY = camera.position.y
                                - camera.viewportHeight * camera.zoom * 0.5f;

                float baseY = camera.position.y
                                - camera.viewportHeight * camera.zoom * 0.22f;

                float worldOffset = camera.position.x * (1f - parallax);

                shapeRenderer.rect(
                                startX + worldOffset,
                                bottomY,
                                endX - startX + width,
                                baseY - bottomY);

                for (float x = startX; x < endX; x += spacing) {

                        int index = (int) Math.floor(x / spacing);
                        float variation = Math.floorMod(index, 3) * 5f;
                        float drawX = x + worldOffset;

                        shapeRenderer.circle(
                                        drawX + width * 0.5f,
                                        baseY + variation,
                                        height);

                        shapeRenderer.circle(
                                        drawX + width,
                                        baseY - 5f + variation,
                                        height * 0.8f);
                }
        }
}
