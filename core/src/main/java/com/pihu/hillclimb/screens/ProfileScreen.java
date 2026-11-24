// Teman starting here: Profile screen with FitViewport scaling, dark letterboxing, and F11 fullscreen toggle
package com.pihu.hillclimb.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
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
import com.pihu.hillclimb.database.DatabaseManager;
import com.pihu.hillclimb.database.PlayerProgressData;
import com.pihu.hillclimb.util.ScreenshotHelper;
import java.util.ArrayList;
import java.util.List;

public class ProfileScreen extends ScreenAdapter {

    private final HillClimbGame game;
    private final SpriteBatch batch;
    private final BitmapFont font;
    private final ShapeRenderer shapeRenderer;
    private final GlyphLayout glyphLayout = new GlyphLayout();

    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final Vector3 mousePos = new Vector3();

    // Data state
    private boolean isDbConnected = false;
    private List<PlayerProgressData.Progress> profiles = new ArrayList<>();
    private String errorMessage = "";
    private float errorTimer = 0f;

    // Profile creation input
    private final StringBuilder inputUsername = new StringBuilder();
    private boolean inputActive = true;
    private float cursorTimer = 0f;
    private static final int MAX_USERNAME_LEN = 20;

    // Scrolling support for saved drivers
    private int scrollOffset = 0;
    private static final int MAX_VISIBLE_PROFILES = 3;
    private boolean autoScreenshotTaken = false;
    private float screenTime = 0f;

    // Translucent panel cards so background hills peek through gently
    private static final Color CARD_TRANSLUCENT_BG = new Color(0.10f, 0.14f, 0.20f, 0.88f);

    public ProfileScreen(HillClimbGame game) {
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
    public void show() {
        refreshProfiles();
        setupInputProcessor();
    }

    private void refreshProfiles() {
        isDbConnected = DatabaseManager.isDatabaseConnected();
        errorMessage = "";
        if (isDbConnected) {
            try {
                profiles = game.getPlayerProgressData().getAllProfiles();
            } catch (Exception e) {
                isDbConnected = false;
                profiles = new ArrayList<>();
            }
        } else {
            profiles = new ArrayList<>();
        }
    }

    private void setupInputProcessor() {
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override
            public boolean keyTyped(char character) {
                if (!inputActive) return false;

                if (character == '\b' || character == 127) {
                    if (inputUsername.length() > 0) {
                        inputUsername.deleteCharAt(inputUsername.length() - 1);
                        errorMessage = "";
                    }
                    return true;
                }

                if (character == '\r' || character == '\n') {
                    attemptCreateProfile();
                    return true;
                }

                if (inputUsername.length() < MAX_USERNAME_LEN &&
                        (Character.isLetterOrDigit(character) || character == '_' || character == '-' || character == ' ')) {
                    inputUsername.append(character);
                    errorMessage = "";
                    return true;
                }
                return false;
            }

            @Override
            public boolean scrolled(float amountX, float amountY) {
                if (isDbConnected && profiles.size() > MAX_VISIBLE_PROFILES) {
                    scrollOffset += (int) amountY;
                    int maxScroll = Math.max(0, profiles.size() - MAX_VISIBLE_PROFILES);
                    scrollOffset = Math.max(0, Math.min(scrollOffset, maxScroll));
                    return true;
                }
                return false;
            }
        });
    }

    private void attemptCreateProfile() {
        String name = inputUsername.toString().trim();
        if (name.isEmpty()) {
            showError("Please enter a player name!");
            return;
        }

        if (!isDbConnected) {
            showError("Cannot create profile: Database offline!");
            return;
        }

        try {
            if (game.getPlayerProgressData().usernameExists(name)) {
                showError("Player name '" + name + "' already exists!");
                return;
            }

            PlayerProgressData.Progress newProfile = game.getPlayerProgressData().createProfile(name);
            inputUsername.setLength(0);
            game.startGameplay(newProfile);
        } catch (Exception e) {
            showError("Error: " + e.getMessage());
        }
    }

    private void showError(String msg) {
        this.errorMessage = msg;
        this.errorTimer = 4.0f;
    }

    @Override
    public void render(float delta) {
        cursorTimer += delta;
        screenTime += delta;
        if (errorTimer > 0) {
            errorTimer -= delta;
            if (errorTimer <= 0) errorMessage = "";
        }

        // F11 fullscreen toggle
        if (Gdx.input.isKeyJustPressed(Input.Keys.F11)) {
            if (Gdx.graphics.isFullscreen()) {
                Gdx.graphics.setWindowedMode((int) GameConfig.VIRTUAL_WIDTH, (int) GameConfig.VIRTUAL_HEIGHT);
            } else {
                Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.F12)) {
            ScreenshotHelper.capture("/home/Teman/.gemini/antigravity-cli/brain/664796c4-47e0-40d0-acd0-61ac278ad8c3/profile_screen.png");
        }

        if (Boolean.getBoolean("captureScreenshots")) {
            if (screenTime >= 0.15f && !autoScreenshotTaken) {
                autoScreenshotTaken = true;
                ScreenshotHelper.capture("/home/Teman/.gemini/antigravity-cli/brain/664796c4-47e0-40d0-acd0-61ac278ad8c3/profile_screen.png");
                game.startGameplay(PlayerProgressData.createGuestProfile());
                return;
            }
        } else if (!autoScreenshotTaken && screenTime > 0.4f) {
            autoScreenshotTaken = true;
            ScreenshotHelper.capture("/home/Teman/.gemini/antigravity-cli/brain/664796c4-47e0-40d0-acd0-61ac278ad8c3/profile_screen.png");
        }

        viewport.apply();

        mousePos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
        viewport.unproject(mousePos);
        float mouseX = mousePos.x;
        float mouseY = mousePos.y;

        // 1. Render scenic translucent hills and vehicle backdrop
        game.getScenicBackdropRenderer().render(viewport);

        // Header Metrics
        float backBtnX = 25f;
        float backBtnY = 398f;
        float backBtnW = 95f;
        float backBtnH = 34f;
        boolean backHovered = mouseX >= backBtnX && mouseX <= backBtnX + backBtnW
                && mouseY >= backBtnY && mouseY <= backBtnY + backBtnH;

        // Split-Screen Layout Coordinates
        float marginX = 25f;
        float marginY = 20f;
        float panelHeight = 362f;
        float leftColW = 345f;
        float rightColW = 380f;
        float leftColX = marginX;
        float rightColX = GameConfig.VIRTUAL_WIDTH - marginX - rightColW;

        // ==========================================
        // 1. Draw Panel Backgrounds & Borders
        // ==========================================
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Back button
        shapeRenderer.setColor(backHovered ? GameConfig.COLOR_CARD_BORDER : CARD_TRANSLUCENT_BG);
        shapeRenderer.rect(backBtnX, backBtnY, backBtnW, backBtnH);

        // Left Panel (New Driver / Guest)
        shapeRenderer.setColor(CARD_TRANSLUCENT_BG);
        shapeRenderer.rect(leftColX, marginY, leftColW, panelHeight);

        // Right Panel (Saved Drivers)
        shapeRenderer.setColor(CARD_TRANSLUCENT_BG);
        shapeRenderer.rect(rightColX, marginY, rightColW, panelHeight);
        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(backHovered ? GameConfig.COLOR_ACCENT : GameConfig.COLOR_CARD_BORDER);
        shapeRenderer.rect(backBtnX, backBtnY, backBtnW, backBtnH);

        shapeRenderer.setColor(GameConfig.COLOR_CARD_BORDER);
        shapeRenderer.rect(leftColX, marginY, leftColW, panelHeight);
        shapeRenderer.rect(rightColX, marginY, rightColW, panelHeight);
        shapeRenderer.end();

        // ==========================================
        // 2. Left Panel Elements: Input, Create, Guest
        // ==========================================
        float inputW = 300f;
        float inputH = 40f;
        float inputX = leftColX + 22f;
        float inputY = 270f;

        float createBtnW = inputW;
        float createBtnH = 42f;
        float createBtnX = inputX;
        float createBtnY = 216f;

        float guestBtnW = inputW;
        float guestBtnH = 46f;
        float guestBtnX = inputX;
        float guestBtnY = 82f;

        boolean inputHovered = mouseX >= inputX && mouseX <= inputX + inputW
                && mouseY >= inputY && mouseY <= inputY + inputH;
        boolean createHovered = isDbConnected && mouseX >= createBtnX && mouseX <= createBtnX + createBtnW
                && mouseY >= createBtnY && mouseY <= createBtnY + createBtnH;
        boolean guestHovered = mouseX >= guestBtnX && mouseX <= guestBtnX + guestBtnW
                && mouseY >= guestBtnY && mouseY <= guestBtnY + guestBtnH;

        // Draw input box & buttons
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(inputActive ? new Color(0.09f, 0.12f, 0.17f, 0.95f) : CARD_TRANSLUCENT_BG);
        shapeRenderer.rect(inputX, inputY, inputW, inputH);

        shapeRenderer.setColor(createHovered ? GameConfig.COLOR_CARD_BORDER : new Color(0.15f, 0.20f, 0.28f, 0.9f));
        shapeRenderer.rect(createBtnX, createBtnY, createBtnW, createBtnH);

        shapeRenderer.setColor(guestHovered ? new Color(0.35f, 0.25f, 0.08f, 0.95f) : new Color(0.24f, 0.18f, 0.06f, 0.9f));
        shapeRenderer.rect(guestBtnX, guestBtnY, guestBtnW, guestBtnH);
        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(inputActive ? GameConfig.COLOR_ACCENT : GameConfig.COLOR_CARD_BORDER);
        shapeRenderer.rect(inputX, inputY, inputW, inputH);

        shapeRenderer.setColor(createHovered ? GameConfig.COLOR_ACCENT : GameConfig.COLOR_CARD_BORDER);
        shapeRenderer.rect(createBtnX, createBtnY, createBtnW, createBtnH);

        shapeRenderer.setColor(guestHovered ? GameConfig.COLOR_ACCENT_HOVER : GameConfig.COLOR_ACCENT);
        shapeRenderer.rect(guestBtnX, guestBtnY, guestBtnW, guestBtnH);
        shapeRenderer.end();

        // ==========================================
        // 3. Right Panel Elements: Saved Profiles
        // ==========================================
        float cardMargin = 16f;
        float cardW = rightColW - (cardMargin * 2);
        float cardH = 65f;
        float cardSpacing = 12f;
        float listStartY = 270f;

        PlayerProgressData.Progress clickedProfile = null;

        if (isDbConnected && !profiles.isEmpty()) {
            for (int i = 0; i < Math.min(MAX_VISIBLE_PROFILES, profiles.size() - scrollOffset); i++) {
                int profileIndex = i + scrollOffset;
                PlayerProgressData.Progress p = profiles.get(profileIndex);
                float cardX = rightColX + cardMargin;
                float cardY = listStartY - (i * (cardH + cardSpacing));

                boolean cardHovered = mouseX >= cardX && mouseX <= cardX + cardW
                        && mouseY >= cardY && mouseY <= cardY + cardH;

                shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
                shapeRenderer.setColor(cardHovered ? GameConfig.COLOR_CARD_BORDER : new Color(0.15f, 0.20f, 0.28f, 0.9f));
                shapeRenderer.rect(cardX, cardY, cardW, cardH);
                shapeRenderer.end();

                shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
                shapeRenderer.setColor(cardHovered ? GameConfig.COLOR_ACCENT : GameConfig.COLOR_CARD_BORDER);
                shapeRenderer.rect(cardX, cardY, cardW, cardH);
                shapeRenderer.end();

                if (cardHovered && Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
                    clickedProfile = p;
                }
            }
        }

        // 4. Grey-out overlay for Right Panel if DB is Offline
        if (!isDbConnected) {
            shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
            shapeRenderer.setColor(GameConfig.COLOR_DISABLED_OVERLAY);
            shapeRenderer.rect(rightColX, marginY, rightColW, panelHeight);
            shapeRenderer.end();

            shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
            shapeRenderer.setColor(new Color(0.35f, 0.20f, 0.20f, 0.8f));
            shapeRenderer.rect(rightColX + 20f, marginY + 45f, rightColW - 40f, panelHeight - 110f);
            shapeRenderer.end();
        }
        Gdx.gl.glDisable(GL20.GL_BLEND);

        // ==========================================
        // 5. Text & Typography
        // ==========================================
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();

        float fontFactor = 15f / Math.max(12f, font.getCapHeight());

        // Header: Back button text
        font.getData().setScale(1.1f * fontFactor);
        font.setColor(backHovered ? GameConfig.COLOR_ACCENT : GameConfig.COLOR_TEXT_PRIMARY);
        glyphLayout.setText(font, "< BACK");
        font.draw(batch, "< BACK",
                backBtnX + (backBtnW - glyphLayout.width) * 0.5f,
                backBtnY + (backBtnH + glyphLayout.height) * 0.5f);

        // Header: Screen Title
        font.getData().setScale(1.5f * fontFactor);
        font.setColor(GameConfig.COLOR_TEXT_PRIMARY);
        glyphLayout.setText(font, "SELECT DRIVER");
        font.draw(batch, "SELECT DRIVER", (GameConfig.VIRTUAL_WIDTH - glyphLayout.width) * 0.5f, 424f);

        // DB Status Indicator top-right
        font.getData().setScale(0.9f * fontFactor);
        if (isDbConnected) {
            font.setColor(new Color(0.3f, 0.85f, 0.4f, 1f));
            glyphLayout.setText(font, "MySQL Connected");
            font.draw(batch, "MySQL Connected", GameConfig.VIRTUAL_WIDTH - glyphLayout.width - 25f, 420f);
        } else {
            font.setColor(GameConfig.COLOR_DANGER);
            glyphLayout.setText(font, "! Database Not Found");
            font.draw(batch, "! Database Not Found", GameConfig.VIRTUAL_WIDTH - glyphLayout.width - 25f, 420f);
        }

        // Left Panel Header
        font.getData().setScale(1.25f * fontFactor);
        font.setColor(GameConfig.COLOR_ACCENT);
        font.draw(batch, "NEW DRIVER", leftColX + 22f, marginY + panelHeight - 22f);

        font.getData().setScale(0.88f * fontFactor);
        font.setColor(GameConfig.COLOR_TEXT_MUTED);
        font.draw(batch, "Create a profile to save records:", leftColX + 22f, marginY + panelHeight - 48f);

        // Input text / placeholder
        font.getData().setScale(1.05f * fontFactor);
        if (inputUsername.length() == 0) {
            font.setColor(GameConfig.COLOR_TEXT_MUTED);
            font.draw(batch, "Enter driver name...", inputX + 12f, inputY + 26f);
        } else {
            font.setColor(GameConfig.COLOR_TEXT_PRIMARY);
            String cursor = (inputActive && (cursorTimer % 1.0f < 0.5f)) ? "|" : "";
            font.draw(batch, inputUsername.toString() + cursor, inputX + 12f, inputY + 26f);
        }

        // Create Button Text
        font.getData().setScale(1.15f * fontFactor);
        font.setColor(isDbConnected ? (createHovered ? GameConfig.COLOR_ACCENT_HOVER : GameConfig.COLOR_TEXT_PRIMARY) : GameConfig.COLOR_TEXT_MUTED);
        String createText = isDbConnected ? "+ CREATE & PLAY" : "Database Offline";
        glyphLayout.setText(font, createText);
        font.draw(batch, createText,
                createBtnX + (createBtnW - glyphLayout.width) * 0.5f,
                createBtnY + (createBtnH + glyphLayout.height) * 0.5f);

        // Error message if any
        if (!errorMessage.isEmpty()) {
            font.getData().setScale(0.85f * fontFactor);
            font.setColor(GameConfig.COLOR_DANGER);
            font.draw(batch, errorMessage, inputX, createBtnY - 14f);
        }

        // Divider
        font.getData().setScale(0.9f * fontFactor);
        font.setColor(GameConfig.COLOR_TEXT_MUTED);
        glyphLayout.setText(font, "-- OR --");
        font.draw(batch, "-- OR --", leftColX + (leftColW - glyphLayout.width) * 0.5f, 155f);

        // Guest Button Text
        font.getData().setScale(1.2f * fontFactor);
        font.setColor(GameConfig.COLOR_ACCENT);
        glyphLayout.setText(font, ">> PLAY AS GUEST <<");
        font.draw(batch, ">> PLAY AS GUEST <<",
                guestBtnX + (guestBtnW - glyphLayout.width) * 0.5f,
                guestBtnY + (guestBtnH + glyphLayout.height) * 0.5f);

        font.getData().setScale(0.82f * fontFactor);
        font.setColor(GameConfig.COLOR_TEXT_MUTED);
        glyphLayout.setText(font, "Instant session without saving");
        font.draw(batch, "Instant session without saving",
                guestBtnX + (guestBtnW - glyphLayout.width) * 0.5f,
                guestBtnY - 12f);

        // Right Panel Header
        font.getData().setScale(1.25f * fontFactor);
        font.setColor(isDbConnected ? GameConfig.COLOR_ACCENT : GameConfig.COLOR_TEXT_MUTED);
        font.draw(batch, "SAVED DRIVERS", rightColX + cardMargin, marginY + panelHeight - 22f);

        if (isDbConnected) {
            if (profiles.isEmpty()) {
                font.getData().setScale(0.95f * fontFactor);
                font.setColor(GameConfig.COLOR_TEXT_MUTED);
                font.draw(batch, "No profiles found in database.", rightColX + cardMargin, 280f);
                font.draw(batch, "Create a new driver on the left to start!", rightColX + cardMargin, 255f);
            } else {
                for (int i = 0; i < Math.min(MAX_VISIBLE_PROFILES, profiles.size() - scrollOffset); i++) {
                    int profileIndex = i + scrollOffset;
                    PlayerProgressData.Progress p = profiles.get(profileIndex);
                    float cardX = rightColX + cardMargin;
                    float cardY = listStartY - (i * (cardH + cardSpacing));

                    font.getData().setScale(1.15f * fontFactor);
                    font.setColor(GameConfig.COLOR_TEXT_PRIMARY);
                    font.draw(batch, "#" + (profileIndex + 1) + "  " + p.username(), cardX + 16f, cardY + 48f);

                    font.getData().setScale(0.92f * fontFactor);
                    font.setColor(GameConfig.COLOR_ACCENT);
                    font.draw(batch, "Best: " + p.bestDistanceMeters() + " m", cardX + 16f, cardY + 22f);

                    font.setColor(GameConfig.COLOR_TEXT_MUTED);
                    font.draw(batch, "Coins: " + p.totalCoins(), cardX + 180f, cardY + 22f);
                }

                if (profiles.size() > MAX_VISIBLE_PROFILES) {
                    font.getData().setScale(0.82f * fontFactor);
                    font.setColor(GameConfig.COLOR_TEXT_MUTED);
                    font.draw(batch, "Scroll for more (" + profiles.size() + " total)",
                            rightColX + cardMargin, marginY + 25f);
                }
            }
        } else {
            // Centered offline warning card inside Right Panel
            font.getData().setScale(1.15f * fontFactor);
            font.setColor(GameConfig.COLOR_DANGER);
            String dbTitle = "[!] DATABASE NOT FOUND";
            glyphLayout.setText(font, dbTitle);
            font.draw(batch, dbTitle,
                    rightColX + (rightColW - glyphLayout.width) * 0.5f,
                    245f);

            font.getData().setScale(0.92f * fontFactor);
            font.setColor(GameConfig.COLOR_TEXT_PRIMARY);
            String line1 = "Could not connect to MySQL server.";
            glyphLayout.setText(font, line1);
            font.draw(batch, line1,
                    rightColX + (rightColW - glyphLayout.width) * 0.5f,
                    205f);

            font.setColor(GameConfig.COLOR_TEXT_MUTED);
            String line2 = "Saved profiles are temporarily unavailable.";
            glyphLayout.setText(font, line2);
            font.draw(batch, line2,
                    rightColX + (rightColW - glyphLayout.width) * 0.5f,
                    180f);

            font.getData().setScale(0.95f * fontFactor);
            font.setColor(GameConfig.COLOR_ACCENT);
            String line3 = ">> Select 'Play as Guest' on the left <<";
            glyphLayout.setText(font, line3);
            font.draw(batch, line3,
                    rightColX + (rightColW - glyphLayout.width) * 0.5f,
                    125f);
        }

        font.getData().setScale(1.0f);
        font.setColor(Color.WHITE);
        batch.end();

        // ==========================================
        // 6. Action Triggers
        // ==========================================
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            if (backHovered) {
                game.setMainMenuScreen();
            } else if (inputHovered) {
                inputActive = true;
            } else if (createHovered) {
                attemptCreateProfile();
            } else if (guestHovered) {
                game.startGameplay(PlayerProgressData.createGuestProfile());
            } else if (clickedProfile != null) {
                game.startGameplay(clickedProfile);
            }
        }
    }
}
