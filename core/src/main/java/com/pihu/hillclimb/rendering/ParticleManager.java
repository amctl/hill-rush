package com.pihu.hillclimb.rendering;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.graphics.g2d.ParticleEffectPool;
import com.badlogic.gdx.graphics.g2d.ParticleEffectPool.PooledEffect;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;

public class ParticleManager implements Disposable {
    private final Texture particleTexture;
    private final TextureAtlas particleAtlas;
    private final ParticleEffect tireDirtEffect;
    private final ParticleEffect coinTemplate;
    private final ParticleEffectPool coinSparkPool;
    private final Array<PooledEffect> activeEffects;

    public ParticleManager() {
        // Generates a soft 16x16 white circle in memory so no particle.png is needed
        particleTexture = createCircleTexture(16);
        particleAtlas = new TextureAtlas();
        particleAtlas.addRegion("particle", new TextureRegion(particleTexture));

        // 1. Continuous rear-tire dirt emitter
        tireDirtEffect = new ParticleEffect();
        tireDirtEffect.load(Gdx.files.internal("particles/tire_dirt.p"), particleAtlas);

        // 2. Pooled one-shot coin pickup burst emitter
        coinTemplate = new ParticleEffect();
        coinTemplate.load(Gdx.files.internal("particles/coin_spark.p"), particleAtlas);

        coinSparkPool = new ParticleEffectPool(coinTemplate, 5, 20);
        activeEffects = new Array<>();
    }

    private Texture createCircleTexture(int size) {
        Pixmap pixmap = new Pixmap(size, size, Pixmap.Format.RGBA8888);
        float center = size / 2f;
        float radius = size / 2f;

        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                float dx = x - center + 0.5f;
                float dy = y - center + 0.5f;
                float dist = (float) Math.sqrt(dx * dx + dy * dy);
                if (dist <= radius) {
                    float alpha = 1f - (dist / radius);
                    pixmap.setColor(1f, 1f, 1f, alpha);
                    pixmap.drawPixel(x, y);
                }
            }
        }
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    /**
     * Call each frame to update position and emission of the rear tire dirt trail.
     */
    public void updateTireDirt(float rearWheelX, float rearWheelY, boolean isAcceleratingOnGround) {
        tireDirtEffect.setPosition(rearWheelX, rearWheelY);
        if (isAcceleratingOnGround) {
            if (tireDirtEffect.isComplete()) {
                tireDirtEffect.start();
            }
            tireDirtEffect.allowCompletion();
        }
    }

    /**
     * Call when a coin is collected to spawn a radial golden spark burst.
     */
    public void spawnCoinBurst(float x, float y) {
        PooledEffect effect = coinSparkPool.obtain();
        effect.setPosition(x, y);
        effect.start();
        activeEffects.add(effect);
    }

    /**
     * Updates and draws all active particle emitters onto the SpriteBatch.
     */
    public void updateAndRender(SpriteBatch batch, float delta) {
        tireDirtEffect.update(delta);
        tireDirtEffect.draw(batch);

        for (int i = activeEffects.size - 1; i >= 0; i--) {
            PooledEffect effect = activeEffects.get(i);
            effect.update(delta);
            effect.draw(batch);

            if (effect.isComplete()) {
                effect.free();
                activeEffects.removeIndex(i);
            }
        }
    }

    /**
     * Optional helper if your world coordinates are in meters instead of pixels.
     */
    public void setScale(float scaleFactor) {
        tireDirtEffect.scaleEffect(scaleFactor);
        coinTemplate.scaleEffect(scaleFactor);
    }

    @Override
    public void dispose() {
        tireDirtEffect.dispose();
        coinTemplate.dispose();
        for (PooledEffect effect : activeEffects) {
            effect.free();
        }
        activeEffects.clear();
        particleAtlas.dispose();
        particleTexture.dispose();
    }
}