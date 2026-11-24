// Teman starting here: Restyled main menu title, buttons, and added F11 fullscreen toggle
package com.pihu.hillclimb.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.pihu.hillclimb.GameConfig;
import com.pihu.hillclimb.HillClimbGame;
import com.pihu.hillclimb.util.ScreenshotHelper;

public class MainMenuScreen extends ScreenAdapter {

    private final HillClimbGame game;
    private final SpriteBatch batch;
    private final BitmapFont font;
    private final ShapeRenderer shapeRenderer;
    private final GlyphLayout glyphLayout = new GlyphLayout();

    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final Vector3 mousePos = new Vector3();

    private float animationTime = 0f;
    private boolean autoScreenshotTaken = false;

    // Stylized Title Colors
    private static final Color TITLE_SHADOW = new Color(0.04f, 0.05f, 0.08f, 0.95f);
    private static final Color TITLE_GLOW = new Color(0.85f, 0.45f, 0.08f, 1.0f);
    private static final Color TITLE_FACE = new Color(1.0f, 0.85f, 0.22f, 1.0f);

    public MainMenuScreen(HillClimbGame game) {
        this.game = game;
        this.batch = game.getBatch();
        this.font = game.getFont();
        this.shapeRenderer = game.getShapeRenderer();

        camera = new OrthographicCamera();
        viewport = new FitViewport(GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT, camera);
        viewport.apply();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void render(float delta) {
        animationTime += delta;

        if (Gdx.input.isKeyJustPressed(Input.Keys.F12)) {
            ScreenshotHelper.capture("/home/Teman/.gemini/antigravity-cli/brain/664796c4-47e0-40d0-acd0-61ac278ad8c3/main_menu.png");
        }

        if (Boolean.getBoolean("captureScreenshots")) {
            if (animationTime >= 0.15f && !autoScreenshotTaken) {
                autoScreenshotTaken = true;
                ScreenshotHelper.capture("/home/Teman/.gemini/antigravity-cli/brain/664796c4-47e0-40d0-acd0-61ac278ad8c3/main_menu.png");
                game.setProfileScreen();
                return;
            }
        } else if (!autoScreenshotTaken && animationTime > 0.4f) {
            autoScreenshotTaken = true;
            ScreenshotHelper.capture("/home/Teman/.gemini/antigravity-cli/brain/664796c4-47e0-40d0-acd0-61ac278ad8c3/main_menu.png");
        }

        viewport.apply();

        // Convert screen mouse coordinates into 800x450 virtual space
        mousePos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        viewport.unproject(mousePos);
        float mouseX = mousePos.x;
        float mouseY = mousePos.y;

        // 1. Render scenic translucent hills and vehicle backdrop
        game.getScenicBackdropRenderer().render(viewport);

        // 2. Button metrics in virtual resolution
        float btnWidth = 240f;
        float btnHeight = 48f;
        float btnX = (GameConfig.VIRTUAL_WIDTH - btnWidth) * 0.5f;
        float startBtnY = 160f;
        float exitBtnY = startBtnY - 62f;

        boolean startHovered = mouseX >= btnX && mouseX <= btnX + btnWidth
                && mouseY >= startBtnY && mouseY <= startBtnY + btnHeight;
        boolean exitHovered = mouseX >= btnX && mouseX <= btnX + btnWidth
                && mouseY >= exitBtnY && mouseY <= exitBtnY + btnHeight;

        // Draw buttons using ShapeRenderer
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);

        // Button drop shadows for arcade depth
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.04f, 0.05f, 0.08f, 0.5f);
        shapeRenderer.rect(btnX + 3f, startBtnY - 3f, btnWidth, btnHeight);
        shapeRenderer.rect(btnX + 3f, exitBtnY - 3f, btnWidth, btnHeight);

        // Button cards
        shapeRenderer.setColor(startHovered ? new Color(0.20f, 0.25f, 0.35f, 0.95f) : new Color(0.12f, 0.16f, 0.22f, 0.90f));
        shapeRenderer.rect(btnX, startBtnY, btnWidth, btnHeight);

        shapeRenderer.setColor(exitHovered ? new Color(0.18f, 0.22f, 0.30f, 0.95f) : new Color(0.12f, 0.16f, 0.22f, 0.90f));
        shapeRenderer.rect(btnX, exitBtnY, btnWidth, btnHeight);
        shapeRenderer.end();

        // Button borders
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(startHovered ? GameConfig.COLOR_ACCENT_HOVER : GameConfig.COLOR_CARD_BORDER);
        shapeRenderer.rect(btnX, startBtnY, btnWidth, btnHeight);

        shapeRenderer.setColor(exitHovered ? GameConfig.COLOR_ACCENT : GameConfig.COLOR_CARD_BORDER);
        shapeRenderer.rect(btnX, exitBtnY, btnWidth, btnHeight);
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        // 3. Render Text & Animations with SpriteBatch
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();

        // Crisp, solid title animation matching game font style
        float fontFactor = 15f / Math.max(12f, font.getCapHeight());
        float titleBob = (float) Math.sin(animationTime * GameConfig.TITLE_BOB_FREQUENCY) * GameConfig.TITLE_BOB_AMPLITUDE;
        float titleScale = 3.2f * fontFactor;
        font.getData().setScale(titleScale);
        glyphLayout.setText(font, GameConfig.GAME_TITLE);
        float titleX = (GameConfig.VIRTUAL_WIDTH - glyphLayout.width) * 0.5f;
        float titleY = 325f + titleBob;

        // Clean flat title without shadows matching reference typography
        font.setColor(TITLE_FACE);
        font.draw(batch, GameConfig.GAME_TITLE, titleX, titleY);

        // Start Button Text (centered)
        font.getData().setScale(1.2f * fontFactor);
        font.setColor(startHovered ? Color.WHITE : GameConfig.COLOR_TEXT_PRIMARY);
        glyphLayout.setText(font, "START RACE");
        font.draw(batch, "START RACE",
                btnX + (btnWidth - glyphLayout.width) * 0.5f,
                startBtnY + (btnHeight + glyphLayout.height) * 0.5f);

        // Exit Button Text (centered)
        font.getData().setScale(1.1f * fontFactor);
        font.setColor(exitHovered ? Color.WHITE : GameConfig.COLOR_TEXT_MUTED);
        glyphLayout.setText(font, "EXIT");
        font.draw(batch, "EXIT",
                btnX + (btnWidth - glyphLayout.width) * 0.5f,
                exitBtnY + (btnHeight + glyphLayout.height) * 0.5f);

        // Footer version info
        font.getData().setScale(0.85f * fontFactor);
        font.setColor(GameConfig.COLOR_TEXT_MUTED);
        font.draw(batch, "v1.0.0", 25f, 25f);
        glyphLayout.setText(font, "Hill Rush");
        font.draw(batch, "Hill Rush", GameConfig.VIRTUAL_WIDTH - glyphLayout.width - 25f, 25f);

        font.getData().setScale(1.0f);
        font.setColor(Color.WHITE);
        batch.end();

        // F11 fullscreen toggle
        if (Gdx.input.isKeyJustPressed(Input.Keys.F11)) {
            if (Gdx.graphics.isFullscreen()) {
                Gdx.graphics.setWindowedMode((int) GameConfig.VIRTUAL_WIDTH, (int) GameConfig.VIRTUAL_HEIGHT);
            } else {
                Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
            }
        }

        // 4. Input Handling
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            if (startHovered) {
                game.setProfileScreen();
            } else if (exitHovered) {
                Gdx.app.exit();
            }
        }
    }
}

