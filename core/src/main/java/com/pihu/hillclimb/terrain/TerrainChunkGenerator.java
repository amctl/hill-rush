
package com.pihu.hillclimb.terrain;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class TerrainChunkGenerator {

        private final TerrainGenerator generator;
        private final TerrainPatternSelector patternSelector;

        public TerrainChunkGenerator(TerrainConfig config) {

                if (config == null) {
                        throw new IllegalArgumentException(
                                        "TerrainConfig cannot be null");
                }

                this.generator = new TerrainGenerator(config);

                this.patternSelector = new TerrainPatternSelector(config.getSeed());
        }

        public TerrainChunk generateFirstChunk(float startY) {

                TerrainPattern pattern = patternSelector.select(0f);

                Array<Vector2> points = generator.generateControlPoints(
                                0f,
                                startY,
                                pattern);

                return new TerrainChunk(0, points, pattern);
        }

        public TerrainChunk generateNextChunk(
                        TerrainChunk previousChunk) {

                if (previousChunk == null) {
                        throw new IllegalArgumentException(
                                        "Previous chunk cannot be null");
                }

                Vector2 lastPoint = previousChunk.getEndPoint();

                TerrainPattern pattern = patternSelector.select(lastPoint.x);

                Array<Vector2> points = generator.generateControlPoints(
                                lastPoint.x,
                                lastPoint.y,
                                pattern);

                return new TerrainChunk(
                                previousChunk.getChunkIndex() + 1,
                                points,
                                pattern);
        }
}
