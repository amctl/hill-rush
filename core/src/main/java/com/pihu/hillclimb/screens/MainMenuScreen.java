// Teman starting here: Added scenic translucent hill and car backdrop to start page with FitViewport scaling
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

        // 2. Exact button metrics in virtual resolution
        float btnWidth = 240f;
        float btnHeight = 50f;
        float btnX = (GameConfig.VIRTUAL_WIDTH - btnWidth) * 0.5f;
        float startBtnY = 165f;
        float exitBtnY = startBtnY - 65f;

        boolean startHovered = mouseX >= btnX && mouseX <= btnX + btnWidth
                && mouseY >= startBtnY && mouseY <= startBtnY + btnHeight;
        boolean exitHovered = mouseX >= btnX && mouseX <= btnX + btnWidth
                && mouseY >= exitBtnY && mouseY <= exitBtnY + btnHeight;

        // Draw buttons using ShapeRenderer
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Start button card
        shapeRenderer.setColor(startHovered ? GameConfig.COLOR_CARD_BORDER : GameConfig.COLOR_CARD_BG);
        shapeRenderer.rect(btnX, startBtnY, btnWidth, btnHeight);

        // Exit button card
        shapeRenderer.setColor(exitHovered ? GameConfig.COLOR_CARD_BORDER : GameConfig.COLOR_CARD_BG);
        shapeRenderer.rect(btnX, exitBtnY, btnWidth, btnHeight);
        shapeRenderer.end();

        // Button borders
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(startHovered ? GameConfig.COLOR_ACCENT : GameConfig.COLOR_CARD_BORDER);
        shapeRenderer.rect(btnX, startBtnY, btnWidth, btnHeight);

        shapeRenderer.setColor(exitHovered ? GameConfig.COLOR_ACCENT : GameConfig.COLOR_CARD_BORDER);
        shapeRenderer.rect(btnX, exitBtnY, btnWidth, btnHeight);
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        // 3. Render Text & Animations with SpriteBatch
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();

        // Animated floating title
        float titleBob = (float) Math.sin(animationTime * GameConfig.TITLE_BOB_FREQUENCY) * GameConfig.TITLE_BOB_AMPLITUDE;
        font.getData().setScale(2.8f);
        font.setColor(GameConfig.COLOR_ACCENT);
        glyphLayout.setText(font, GameConfig.GAME_TITLE);
        float titleX = (GameConfig.VIRTUAL_WIDTH - glyphLayout.width) * 0.5f;
        float titleY = 320f + titleBob;
        font.draw(batch, GameConfig.GAME_TITLE, titleX, titleY);

        // Subtitle
        font.getData().setScale(1.05f);
        font.setColor(GameConfig.COLOR_TEXT_MUTED);
        glyphLayout.setText(font, "AN INDIE HILL RACER");
        float subX = (GameConfig.VIRTUAL_WIDTH - glyphLayout.width) * 0.5f;
        font.draw(batch, "AN INDIE HILL RACER", subX, titleY - 44f);

        // Start Button Text (centered perfectly)
        font.getData().setScale(1.3f);
        font.setColor(startHovered ? GameConfig.COLOR_ACCENT_HOVER : GameConfig.COLOR_TEXT_PRIMARY);
        glyphLayout.setText(font, ">  START  <");
        font.draw(batch, ">  START  <",
                btnX + (btnWidth - glyphLayout.width) * 0.5f,
                startBtnY + (btnHeight + glyphLayout.height) * 0.5f);

        // Exit Button Text (centered perfectly)
        font.getData().setScale(1.15f);
        font.setColor(exitHovered ? GameConfig.COLOR_ACCENT_HOVER : GameConfig.COLOR_TEXT_MUTED);
        glyphLayout.setText(font, "EXIT");
        font.draw(batch, "EXIT",
                btnX + (btnWidth - glyphLayout.width) * 0.5f,
                exitBtnY + (btnHeight + glyphLayout.height) * 0.5f);

        // Footer version info
        font.getData().setScale(0.85f);
        font.setColor(GameConfig.COLOR_TEXT_MUTED);
        font.draw(batch, "v1.0.0", 25f, 25f);
        glyphLayout.setText(font, "Hill Rush");
        font.draw(batch, "Hill Rush", GameConfig.VIRTUAL_WIDTH - glyphLayout.width - 25f, 25f);

        font.getData().setScale(1.0f);
        font.setColor(Color.WHITE);
        batch.end();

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
