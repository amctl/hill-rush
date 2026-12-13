//Styled top-left HUD coin card and coins with balanced, non-chunky typography matching reference games
package com.pihu.hillclimb.rendering;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.utils.Array;
import com.pihu.hillclimb.collectibles.Coin;
import com.pihu.hillclimb.collectibles.CoinManager;

public class CoinRenderer {

    public static class FloatingText {
        public float x;
        public float y;
        public String text;
        public final Color color = new Color();
        public float elapsed;
        public float duration;
    }

    public static class CollectRing {
        public float x;
        public float y;
        public float currentRadius;
        public float targetRadius;
        public final Color color = new Color();
        public float elapsed;
        public float duration;
    }

    private static final int COIN_CIRCLE_SEGMENTS = 36;

    private final ShapeRenderer shapeRenderer;
    private final OrthographicCamera camera;
    private final SpriteBatch batch;
    private final BitmapFont font;
    private final GlyphLayout layout = new GlyphLayout();
    private final Color tempColor = new Color();
    private final Matrix4 hudMatrix = new Matrix4();

    private final Array<FloatingText> floatingTexts = new Array<>();
    private final Array<CollectRing> collectRings = new Array<>();

    public CoinRenderer(
            ShapeRenderer shapeRenderer,
            OrthographicCamera camera,
            SpriteBatch batch,
            BitmapFont font) {

        if (shapeRenderer == null || camera == null
                || batch == null || font == null) {
            throw new IllegalArgumentException(
                    "Rendering dependencies cannot be null");
        }

        this.shapeRenderer = shapeRenderer;
        this.camera = camera;
        this.batch = batch;
        this.font = font;
    }

    public void addCollectionEffect(float x, float y, int value) {
        FloatingText ft = new FloatingText();
        ft.x = x;
        ft.y = y + 16f;
        ft.text = "+" + value;
        ft.elapsed = 0f;
        ft.duration = 0.85f;

        ft.color.set(Color.WHITE);
        floatingTexts.add(ft);

        CollectRing ring = new CollectRing();
        ring.x = x;
        ring.y = y;
        ring.currentRadius = 15f;
        ring.targetRadius = 38f;
        ring.elapsed = 0f;
        ring.duration = 0.28f;
        ring.color.set(1.0f, 0.84f, 0.22f, 1f);
        collectRings.add(ring);
    }

    public void render(CoinManager coinManager) {
        render(coinManager, Gdx.graphics.getDeltaTime());
    }

    public void render(CoinManager coinManager, float deltaTime) {
        if (coinManager == null) {
            throw new IllegalArgumentException("CoinManager cannot be null");
        }

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (Coin coin : coinManager.getCoins()) {
            if (!coin.isCollected()) {
                drawCoin(coin);
            }
        }

        shapeRenderer.end();

        if (collectRings.size > 0) {
            Gdx.gl.glEnable(GL20.GL_BLEND);
            Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

            shapeRenderer.setProjectionMatrix(camera.combined);
            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            for (int i = collectRings.size - 1; i >= 0; i--) {
                CollectRing ring = collectRings.get(i);
                ring.elapsed += deltaTime;

                if (ring.elapsed >= ring.duration) {
                    collectRings.removeIndex(i);
                    continue;
                }

                float progress = ring.elapsed / ring.duration;
                float alpha = Math.max(0f, 1f - progress);
                float radius = ring.currentRadius + (ring.targetRadius - ring.currentRadius) * progress;

                shapeRenderer.setColor(ring.color.r, ring.color.g, ring.color.b, alpha);
                shapeRenderer.circle(ring.x, ring.y, radius, 28);
            }
            shapeRenderer.end();
            Gdx.gl.glDisable(GL20.GL_BLEND);
        }

        batch.setProjectionMatrix(camera.combined);
        batch.setColor(Color.WHITE);
        batch.begin();

        for (Coin coin : coinManager.getCoins()) {
            if (!coin.isCollected()) {
                drawCoinValue(coin);
            }
        }

        for (int i = floatingTexts.size - 1; i >= 0; i--) {
            FloatingText ft = floatingTexts.get(i);
            ft.elapsed += deltaTime;

            if (ft.elapsed >= ft.duration) {
                floatingTexts.removeIndex(i);
                continue;
            }

            float progress = ft.elapsed / ft.duration;
            float currentY = ft.y + progress * 55f;
            float alpha = Math.max(0f, 1f - progress);

            float oldScaleX = font.getData().scaleX;
            float oldScaleY = font.getData().scaleY;
            float fontFactor = 15f / Math.max(12f, font.getCapHeight());
            font.getData().setScale(0.92f * fontFactor);

            // Clean flat floating text without shadows matching reference image
            tempColor.set(ft.color.r, ft.color.g, ft.color.b, alpha);
            font.setColor(tempColor);
            layout.setText(font, ft.text);

            float textX = ft.x - layout.width / 2f;
            float textY = currentY + layout.height / 2f;
            font.draw(batch, layout, textX, textY);

            font.getData().setScale(oldScaleX, oldScaleY);
        }
        font.setColor(Color.WHITE);
        batch.end();
    }

    public void renderHUD(int totalCurrency) {
        hudMatrix.setToOrtho2D(0, 0, camera.viewportWidth, camera.viewportHeight);

        float coinX = 34f;
        float coinY = camera.viewportHeight - 27f;
        float oldScaleX = font.getData().scaleX;
        float oldScaleY = font.getData().scaleY;
        float fontFactor = 15f / Math.max(12f, font.getCapHeight());
        font.getData().setScale(0.88f * fontFactor);
        String hudText = "COINS: " + totalCurrency;
        layout.setText(font, hudText);
        float textX = coinX + 20f;
        float pillX = coinX - 17f;
        float pillY = coinY - 16f;
        float pillWidth = textX + layout.width + 12f - pillX;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(hudMatrix);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        drawPill(pillX, pillY, pillWidth, 32f);
        drawCoinBase(coinX, coinY, 13f);
        drawCoinRim(coinX, coinY, 13f);
        drawCoinFace(coinX, coinY, 13f, 1);
        drawCoinHighlights(coinX, coinY, 13f);
        shapeRenderer.end();
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        drawPillBorder(pillX, pillY, pillWidth, 32f);
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.setProjectionMatrix(hudMatrix);
        batch.setColor(Color.WHITE);
        batch.begin();
        font.getData().setScale(0.88f * fontFactor);
        layout.setText(font, hudText);
        float textY = coinY + layout.height * 0.5f;
        font.setColor(Color.WHITE);
        font.draw(batch, layout, textX, textY);
        font.setColor(Color.WHITE);

        font.getData().setScale(oldScaleX, oldScaleY);
        font.setColor(Color.WHITE);
        batch.end();
    }

    public void drawCoin(Coin coin) {
        float x = coin.getX();
        float y = coin.getY();
        float r = coin.getRadius();
        int value = coin.getValue();

        drawCoinBase(x, y, r);
        drawCoinRim(x, y, r);
        drawCoinFace(x, y, r, value);
        drawCoinHighlights(x, y, r);
    }

    public void drawCoinBase(float x, float y, float r) {
        shapeRenderer.setColor(0.24f, 0.13f, 0.03f, 1f);
        shapeRenderer.circle(x, y, r, COIN_CIRCLE_SEGMENTS);

        shapeRenderer.setColor(0.72f, 0.44f, 0.08f, 1f);
        shapeRenderer.circle(x, y, r * 0.94f, COIN_CIRCLE_SEGMENTS);
    }

    public void drawCoinRim(float x, float y, float r) {
        shapeRenderer.setColor(1.0f, 0.82f, 0.22f, 1f);
        shapeRenderer.circle(x - r * 0.03f, y + r * 0.03f, r * 0.90f, COIN_CIRCLE_SEGMENTS);

        shapeRenderer.setColor(0.88f, 0.54f, 0.06f, 1f);
        shapeRenderer.circle(x, y, r * 0.85f, COIN_CIRCLE_SEGMENTS);
    }

    public void drawCoinFace(float x, float y, float r) {
        drawCoinFace(x, y, r, 1);
    }

    public void drawCoinFace(float x, float y, float r, int value) {
        if (value >= 500) {
            shapeRenderer.setColor(0.35f, 0.88f, 1.0f, 1f);
            shapeRenderer.circle(x - r * 0.02f, y + r * 0.02f, r * 0.83f, COIN_CIRCLE_SEGMENTS);

            shapeRenderer.setColor(0.10f, 0.45f, 0.68f, 1f);
            shapeRenderer.circle(x, y, r * 0.70f, COIN_CIRCLE_SEGMENTS);

            shapeRenderer.setColor(0.55f, 0.95f, 1.0f, 1f);
            shapeRenderer.circle(x, y, r * 0.66f, COIN_CIRCLE_SEGMENTS);
        } else if (value >= 100) {
            shapeRenderer.setColor(0.98f, 0.68f, 0.12f, 1f);
            shapeRenderer.circle(x - r * 0.02f, y + r * 0.02f, r * 0.83f, COIN_CIRCLE_SEGMENTS);

            shapeRenderer.setColor(0.68f, 0.22f, 0.05f, 1f);
            shapeRenderer.circle(x, y, r * 0.70f, COIN_CIRCLE_SEGMENTS);

            shapeRenderer.setColor(0.96f, 0.72f, 0.16f, 1f);
            shapeRenderer.circle(x, y, r * 0.66f, COIN_CIRCLE_SEGMENTS);
        } else if (value >= 25) {
            shapeRenderer.setColor(0.98f, 0.70f, 0.14f, 1f);
            shapeRenderer.circle(x - r * 0.02f, y + r * 0.02f, r * 0.83f, COIN_CIRCLE_SEGMENTS);

            shapeRenderer.setColor(0.62f, 0.34f, 0.05f, 1f);
            shapeRenderer.circle(x, y, r * 0.70f, COIN_CIRCLE_SEGMENTS);

            shapeRenderer.setColor(0.95f, 0.67f, 0.14f, 1f);
            shapeRenderer.circle(x, y, r * 0.66f, COIN_CIRCLE_SEGMENTS);
        } else {
            shapeRenderer.setColor(0.98f, 0.68f, 0.12f, 1f);
            shapeRenderer.circle(x - r * 0.02f, y + r * 0.02f, r * 0.83f, COIN_CIRCLE_SEGMENTS);

            shapeRenderer.setColor(0.58f, 0.32f, 0.04f, 1f);
            shapeRenderer.circle(x, y, r * 0.70f, COIN_CIRCLE_SEGMENTS);

            shapeRenderer.setColor(0.94f, 0.64f, 0.12f, 1f);
            shapeRenderer.circle(x, y, r * 0.66f, COIN_CIRCLE_SEGMENTS);
        }
    }

    public void drawCoinHighlights(float x, float y, float r) {
        shapeRenderer.setColor(1.0f, 0.93f, 0.62f, 1f);
        shapeRenderer.ellipse(
                x - r * 0.40f,
                y + r * 0.25f,
                r * 0.44f,
                r * 0.12f);

        shapeRenderer.setColor(1.0f, 0.78f, 0.25f, 1f);
        shapeRenderer.ellipse(
                x + r * 0.02f,
                y - r * 0.38f,
                r * 0.32f,
                r * 0.08f);
    }

    public void drawCoinValue(Coin coin) {
        float x = coin.getX();
        float y = coin.getY();
        float r = coin.getRadius();
        int value = coin.getValue();
        String text = String.valueOf(value);

        float oldScaleX = font.getData().scaleX;
        float oldScaleY = font.getData().scaleY;

        float baseScale;
        if (text.length() >= 3) {
            baseScale = (r / 15f) * 0.60f * 0.80f;
        } else if (text.length() == 2) {
            baseScale = (r / 15f) * 0.60f;
        } else {
            baseScale = (r / 15f) * 0.72f;
        }

        // Set font color before building GlyphLayout so prior draw calls cannot tint the coin text
        font.setColor(Color.WHITE);
        float fontFactor = 15f / Math.max(12f, font.getCapHeight());
        font.getData().setScale(baseScale * fontFactor);
        layout.setText(font, text);

        float maxAllowedWidth = r * 1.05f;
        if (layout.width > maxAllowedWidth) {
            baseScale *= (maxAllowedWidth / layout.width);
            font.getData().setScale(baseScale * fontFactor);
            layout.setText(font, text);
        }

        float textX = x - layout.width / 2f;
        float textY = y + layout.height / 2f;

        // Normal flat white text without shadows matching reference image
        font.draw(batch, layout, textX, textY);

        font.getData().setScale(oldScaleX, oldScaleY);
        font.setColor(Color.WHITE);
    }

    private void drawPill(float x, float y, float width, float height) {
        shapeRenderer.setColor(0f, 0f, 0f, 0.45f);
        shapeRenderer.rect(x, y, width, height);
    }

    private void drawPillBorder(float x, float y, float width, float height) {
        shapeRenderer.setColor(0.65f, 0.72f, 0.82f, 0.35f);
        shapeRenderer.rect(x, y, width, height);
    }
}