// Teman starting here: Splash screen with FitViewport scaling, dark letterboxing, and F11 fullscreen toggle
package com.pihu.hillclimb.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.pihu.hillclimb.GameConfig;
import com.pihu.hillclimb.HillClimbGame;
import com.pihu.hillclimb.util.ScreenshotHelper;

public class SplashScreen extends ScreenAdapter {

    private final HillClimbGame game;
    private final SpriteBatch batch;
    private final BitmapFont font;
    private final GlyphLayout glyphLayout = new GlyphLayout();

    private final OrthographicCamera uiCamera;
    private final Viewport viewport;

    private float timer = 0f;
    private final float fadeInDuration = GameConfig.SPLASH_FADE_IN_TIME;
    private final float holdDuration = GameConfig.SPLASH_HOLD_TIME;
    private final float fadeOutDuration = GameConfig.SPLASH_FADE_OUT_TIME;
    private final float totalDuration = fadeInDuration + holdDuration + fadeOutDuration;
    private boolean capturedScreenshot = false;

    public SplashScreen(HillClimbGame game) {
        this.game = game;
        this.batch = game.getBatch();
        this.font = game.getFont();

        uiCamera = new OrthographicCamera();
        viewport = new FitViewport(GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT, uiCamera);
        viewport.apply();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void render(float delta) {
        timer += delta;

        if (Gdx.input.isKeyJustPressed(Input.Keys.F12)) {
            ScreenshotHelper.capture("/home/Teman/.gemini/antigravity-cli/brain/664796c4-47e0-40d0-acd0-61ac278ad8c3/splash_screen.png");
        }

        if (Boolean.getBoolean("captureScreenshots")) {
            if (timer >= 0.15f && !capturedScreenshot) {
                capturedScreenshot = true;
                ScreenshotHelper.capture("/home/Teman/.gemini/antigravity-cli/brain/664796c4-47e0-40d0-acd0-61ac278ad8c3/splash_screen.png");
                game.setMainMenuScreen();
                return;
            }
        } else if (!capturedScreenshot && timer >= 0.15f) {
            capturedScreenshot = true;
            ScreenshotHelper.capture("/home/Teman/.gemini/antigravity-cli/brain/664796c4-47e0-40d0-acd0-61ac278ad8c3/splash_screen.png");
        }

        // F11 fullscreen toggle
        if (Gdx.input.isKeyJustPressed(Input.Keys.F11)) {
            if (Gdx.graphics.isFullscreen()) {
                Gdx.graphics.setWindowedMode((int) GameConfig.VIRTUAL_WIDTH, (int) GameConfig.VIRTUAL_HEIGHT);
            } else {
                Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)
                || Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
                || Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            game.setMainMenuScreen();
            return;
        }

        if (timer >= totalDuration) {
            game.setMainMenuScreen();
            return;
        }

        float alpha;
        if (timer < fadeInDuration) {
            alpha = timer / fadeInDuration;
        } else if (timer < fadeInDuration + holdDuration) {
            alpha = 1.0f;
        } else {
            float fadeProgress = (timer - fadeInDuration - holdDuration) / fadeOutDuration;
            alpha = Math.max(0f, 1.0f - fadeProgress);
        }

        viewport.apply();

        // 1. Render scenic hills and vehicle background with translucent veil
        game.getScenicBackdropRenderer().render(viewport);

        // 2. Render Team Name and Subtitle
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();

        float fontFactor = 15f / Math.max(12f, font.getCapHeight());
        font.getData().setScale(2.4f * fontFactor);
        font.setColor(
                GameConfig.COLOR_TEXT_PRIMARY.r,
                GameConfig.COLOR_TEXT_PRIMARY.g,
                GameConfig.COLOR_TEXT_PRIMARY.b,
                alpha);
        glyphLayout.setText(font, GameConfig.TEAM_NAME);
        float teamX = (GameConfig.VIRTUAL_WIDTH - glyphLayout.width) * 0.5f;
        float teamY = GameConfig.VIRTUAL_HEIGHT * 0.56f;
        font.draw(batch, GameConfig.TEAM_NAME, teamX, teamY);

        font.getData().setScale(1.1f * fontFactor);
        font.setColor(
                GameConfig.COLOR_ACCENT.r,
                GameConfig.COLOR_ACCENT.g,
                GameConfig.COLOR_ACCENT.b,
                alpha * 0.9f);
        glyphLayout.setText(font, GameConfig.TEAM_SUBTITLE);
        float subX = (GameConfig.VIRTUAL_WIDTH - glyphLayout.width) * 0.5f;
        float subY = teamY - 40f;
        font.draw(batch, GameConfig.TEAM_SUBTITLE, subX, subY);

        font.getData().setScale(0.85f * fontFactor);
        font.setColor(
                GameConfig.COLOR_TEXT_MUTED.r,
                GameConfig.COLOR_TEXT_MUTED.g,
                GameConfig.COLOR_TEXT_MUTED.b,
                alpha * 0.5f);
        glyphLayout.setText(font, "Click or press SPACE to skip");
        float hintX = (GameConfig.VIRTUAL_WIDTH - glyphLayout.width) * 0.5f;
        font.draw(batch, "Click or press SPACE to skip", hintX, 35f);

        font.getData().setScale(1.0f);
        font.setColor(Color.WHITE);
        batch.end();
    }
}
