
package com.pihu.hillclimb.rendering;

import com.pihu.hillclimb.terrain.TerrainWorld;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.pihu.hillclimb.stage.TerrainPalette;

public class TerrainRenderer {

        private final TerrainWorld world;
        private final ShapeRenderer shapeRenderer;
        private final OrthographicCamera camera;

        private final Color groundColor = new Color(0.35f, 0.62f, 0.25f, 1f);
        private final Color soilColor = new Color(0.35f, 0.22f, 0.12f, 1f);
        private final Color surfaceColor = new Color(0.65f, 0.90f, 0.36f, 1f);

        private final Vector2 currentPoint = new Vector2();
        private final Vector2 nextPoint = new Vector2();

        private static final float GRASS_DEPTH = 12f;

        public TerrainRenderer(
                        TerrainWorld world,
                        ShapeRenderer shapeRenderer,
                        OrthographicCamera camera) {

                if (world == null || shapeRenderer == null || camera == null) {
                        throw new IllegalArgumentException(
                                        "World, ShapeRenderer and camera are required");
                }

                this.world = world;
                this.shapeRenderer = shapeRenderer;
                this.camera = camera;
        }

        public TerrainRenderer(
                        TerrainWorld world,
                        ShapeRenderer shapeRenderer,
                        OrthographicCamera camera,
                        TerrainPalette palette) {
                this(world, shapeRenderer, camera);
                if (palette != null) {
                        groundColor.set(palette.ground);
                        soilColor.set(palette.soil);
                        surfaceColor.set(palette.surface);
                }
        }

        public void render() {

                int pointCount = world.getPointCount();

                if (pointCount < 2) {
                        return;
                }

                float halfWidth = camera.viewportWidth * camera.zoom * 0.5f;

                float leftX = camera.position.x - halfWidth;
                float rightX = camera.position.x + halfWidth;

                int startIndex = Math.max(0, findSegment(leftX) - 1);
                int endIndex = Math.min(
                                pointCount - 2,
                                findSegment(rightX) + 1);

                if (startIndex > endIndex) {
                        return;
                }

                float bottomY = camera.position.y
                                - camera.viewportHeight * camera.zoom * 0.5f - 30f;

                renderGround(startIndex, endIndex, bottomY);
                renderSurface(startIndex, endIndex);
        }

        private void renderGround(
                        int startIndex,
                        int endIndex,
                        float bottomY) {

                shapeRenderer.setProjectionMatrix(camera.combined);
                shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

                shapeRenderer.setColor(groundColor);

                for (int i = startIndex; i <= endIndex; i++) {

                        world.getPoint(i, currentPoint);
                        world.getPoint(i + 1, nextPoint);

                        shapeRenderer.triangle(
                                        currentPoint.x, currentPoint.y,
                                        nextPoint.x, nextPoint.y,
                                        nextPoint.x, bottomY);

                        shapeRenderer.triangle(
                                        currentPoint.x, currentPoint.y,
                                        nextPoint.x, bottomY,
                                        currentPoint.x, bottomY);
                }

                shapeRenderer.setColor(soilColor);

                for (int i = startIndex; i <= endIndex; i++) {

                        world.getPoint(i, currentPoint);
                        world.getPoint(i + 1, nextPoint);

                        shapeRenderer.triangle(
                                        currentPoint.x, currentPoint.y - GRASS_DEPTH,
                                        nextPoint.x, nextPoint.y - GRASS_DEPTH,
                                        nextPoint.x, bottomY);

                        shapeRenderer.triangle(
                                        currentPoint.x, currentPoint.y - GRASS_DEPTH,
                                        nextPoint.x, bottomY,
                                        currentPoint.x, bottomY);
                }

                shapeRenderer.end();
        }

        private void renderSurface(int startIndex, int endIndex) {

                shapeRenderer.setProjectionMatrix(camera.combined);
                shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
                shapeRenderer.setColor(surfaceColor);

                for (int i = startIndex; i <= endIndex; i++) {

                        currentPoint.set(world.getPoint(i));
                        nextPoint.set(world.getPoint(i + 1));

                        shapeRenderer.line(
                                        currentPoint.x,
                                        currentPoint.y,
                                        nextPoint.x,
                                        nextPoint.y);
                }

                shapeRenderer.end();
        }

        private int findSegment(float x) {

                int low = 0;
                int high = world.getPointCount() - 1;

                while (low < high) {

                        int middle = (low + high) >>> 1;
                        if (world.getPointX(middle) < x) {
                                low = middle + 1;
                        } else {
                                high = middle;
                        }
                }

                return Math.max(0, low - 1);
        }

        public void renderDebugPoints() {

                int pointCount = world.getPointCount();

                if (pointCount == 0) {
                        return;
                }

                float halfWidth = camera.viewportWidth * camera.zoom * 0.5f;

                float leftX = camera.position.x - halfWidth;
                float rightX = camera.position.x + halfWidth;

                int startIndex = Math.max(0, findSegment(leftX) - 1);
                int endIndex = Math.min(
                                pointCount - 1,
                                findSegment(rightX) + 2);

                shapeRenderer.setProjectionMatrix(camera.combined);
                shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
                shapeRenderer.setColor(Color.YELLOW);

                for (int i = startIndex; i <= endIndex; i++) {

                        shapeRenderer.circle(
                                        world.getPointX(i),
                                        world.getPointY(i),
                                        3f);
                }

                shapeRenderer.end();
        }

        public void renderChunkBoundaries(float... boundaryXs) {

                if (boundaryXs == null || boundaryXs.length == 0) {
                        return;
                }

                float halfHeight = camera.viewportHeight * camera.zoom * 0.5f;

                float upperY = camera.position.y + halfHeight;
                float lowerY = camera.position.y - halfHeight;

                shapeRenderer.setProjectionMatrix(camera.combined);
                shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

                for (int i = 0; i < boundaryXs.length; i++) {

                        shapeRenderer.setColor(
                                        i == 0 ? Color.CYAN : Color.RED);

                        shapeRenderer.circle(
                                        boundaryXs[i],
                                        upperY - 30f,
                                        12f);
                }

                shapeRenderer.end();

                shapeRenderer.begin(ShapeRenderer.ShapeType.Line);

                for (int i = 0; i < boundaryXs.length; i++) {

                        shapeRenderer.setColor(
                                        i == 0 ? Color.CYAN : Color.RED);

                        shapeRenderer.line(
                                        boundaryXs[i],
                                        lowerY,
                                        boundaryXs[i],
                                        upperY);
                }

                shapeRenderer.end();
        }
}
