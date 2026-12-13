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
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.pihu.hillclimb.GameConfig;
import com.pihu.hillclimb.HillClimbGame;
import com.pihu.hillclimb.car.TuningSetup;
import com.pihu.hillclimb.car.VehicleCustomization;
import com.pihu.hillclimb.car.VehicleStorage;
import com.pihu.hillclimb.car.VehicleType;
import com.pihu.hillclimb.database.PlayerProgressData;
import com.pihu.hillclimb.physics.GamePhysics;
import com.pihu.hillclimb.rendering.CarRenderer;

/**
 * Interactive Garage screen for selecting a vehicle, customizing colors
 * (paint, trim, rims, helmet), picking a tuning setup, and launching a race.
 */
public class VehicleSelectScreen extends ScreenAdapter {

    private static final Color CARD_BG = new Color(0.10f, 0.14f, 0.20f, 0.90f);
    private static final Color SUB_CARD_BG = new Color(0.14f, 0.19f, 0.27f, 0.92f);
    private static final Color PREVIEW_SKY = new Color(0.24f, 0.44f, 0.64f, 1f);
    private static final Color PREVIEW_GRASS = new Color(0.29f, 0.56f, 0.20f, 1f);
    private static final Color PREVIEW_SOIL = new Color(0.45f, 0.30f, 0.19f, 1f);
    private static final String[] STAT_LABELS = { "SPEED", "TORQUE", "GRIP", "STUNT" };

    private final HillClimbGame game;
    private final PlayerProgressData.Progress playerProfile;
    private final SpriteBatch batch;
    private final BitmapFont font;
    private final ShapeRenderer shapeRenderer;
    private final GlyphLayout glyphLayout = new GlyphLayout();

    private final OrthographicCamera camera;
    private final OrthographicCamera previewCamera;
    private final Viewport viewport;
    private final Vector3 mousePos = new Vector3();
    private final CarRenderer previewCarRenderer;

    private final VehicleCustomization customization;
    private float animTime = 0f;

    // UI Hitboxes in 800x450 virtual coordinates
    private final Rectangle backBtn = new Rectangle(25f, 398f, 95f, 34f);
    private final Rectangle prevVehicleBtn = new Rectangle(35f, 232f, 32f, 36f);
    private final Rectangle nextVehicleBtn = new Rectangle(403f, 232f, 32f, 36f);
    private final Rectangle resetBtn = new Rectangle(462f, 22f, 96f, 46f);
    private final Rectangle raceBtn = new Rectangle(568f, 22f, 207f, 46f);

    private final Rectangle[] vehicleTabs = new Rectangle[VehicleType.values().length];
    private final Rectangle[] paintSwatches = new Rectangle[VehicleCustomization.PAINT_PALETTE.length];
    private final Rectangle[] trimSwatches = new Rectangle[VehicleCustomization.TRIM_PALETTE.length];
    private final Rectangle[] rimSwatches = new Rectangle[VehicleCustomization.RIM_PALETTE.length];
    private final Rectangle[] helmetSwatches = new Rectangle[VehicleCustomization.HELMET_PALETTE.length];
    private final Rectangle[] tuningBtns = new Rectangle[TuningSetup.values().length];

    public VehicleSelectScreen(HillClimbGame game, PlayerProgressData.Progress playerProfile) {
        this(game, playerProfile, null);
    }

    public VehicleSelectScreen(
            HillClimbGame game,
            PlayerProgressData.Progress playerProfile,
            VehicleCustomization initialCustomization) {
        this.game = game;
        this.playerProfile = playerProfile != null ? playerProfile : PlayerProgressData.createGuestProfile();
        this.batch = game.getBatch();
        this.font = game.getFont();
        this.shapeRenderer = game.getShapeRenderer();

        this.customization = initialCustomization != null
                ? initialCustomization.copy()
                : VehicleStorage.loadForProfile(this.playerProfile);

        camera = new OrthographicCamera();
        viewport = new FitViewport(GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT, camera);
        viewport.apply();

        previewCamera = new OrthographicCamera(GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT);
        float previewZoom = 1f / 1.55f;
        previewCamera.zoom = previewZoom;
        // Map preview world (0, 0) to virtual screen (235, 240)
        previewCamera.position.set(
                (GameConfig.VIRTUAL_WIDTH * 0.5f - 235f) * previewZoom,
                (GameConfig.VIRTUAL_HEIGHT * 0.5f - 240f) * previewZoom,
                0f);
        previewCamera.update();
        previewCarRenderer = new CarRenderer(shapeRenderer, previewCamera);

        initHitboxes();
    }

    private void initHitboxes() {
        VehicleType[] types = VehicleType.values();
        float tabStartX = 25f;
        float tabGap = 8f;
        float tabW = (420f - tabGap * (types.length - 1)) / types.length;
        for (int i = 0; i < types.length; i++) {
            vehicleTabs[i] = new Rectangle(tabStartX + i * (tabW + tabGap), 344f, tabW, 34f);
        }

        buildSwatchRow(paintSwatches, 478f, 308f, 27f, 16f, 8f);
        buildSwatchRow(trimSwatches, 478f, 266f, 32f, 16f, 10f);
        buildSwatchRow(rimSwatches, 478f, 224f, 36f, 16f, 12f);
        buildSwatchRow(helmetSwatches, 478f, 182f, 32f, 16f, 10f);

        TuningSetup[] setups = TuningSetup.values();
        float tuneStartX = 478f;
        float tuneGapX = 8f;
        float tuneW = (281f - tuneGapX) / 2f;
        for (int i = 0; i < setups.length; i++) {
            int col = i % 2;
            int row = i / 2;
            tuningBtns[i] = new Rectangle(
                    tuneStartX + col * (tuneW + tuneGapX),
                    123f - row * 25f,
                    tuneW,
                    20f);
        }
    }

    private static void buildSwatchRow(Rectangle[] out, float startX, float y, float w, float h, float gap) {
        for (int i = 0; i < out.length; i++) {
            out[i] = new Rectangle(startX + i * (w + gap), y, w, h);
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void render(float delta) {
        animTime += delta;
        float originalScaleX = font.getData().scaleX;
        float originalScaleY = font.getData().scaleY;
        float fontFactor = 15f / Math.max(12f, font.getCapHeight());
        font.getData().setScale(0.84f * fontFactor);
        float maxStatLabelWidth = 0f;
        for (String label : STAT_LABELS) {
            glyphLayout.setText(font, label);
            maxStatLabelWidth = Math.max(maxStatLabelWidth, glyphLayout.width);
        }
        float barStartX = 39f + maxStatLabelWidth + 14f;
        float barWidth = Math.min(200f, 320f - barStartX);
        font.getData().setScale(originalScaleX, originalScaleY);
        font.setColor(Color.WHITE);

        if (Gdx.input.isKeyJustPressed(Input.Keys.F11)) {
            if (Gdx.graphics.isFullscreen()) {
                Gdx.graphics.setWindowedMode((int) GameConfig.VIRTUAL_WIDTH, (int) GameConfig.VIRTUAL_HEIGHT);
            } else {
                Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode());
            }
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            VehicleStorage.saveForProfile(playerProfile, customization);
            game.setProfileScreen();
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) || Gdx.input.isKeyJustPressed(Input.Keys.A)) {
            cycleVehicle(-1);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) || Gdx.input.isKeyJustPressed(Input.Keys.D)) {
            cycleVehicle(1);
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            launchRace();
            return;
        }

        viewport.apply();
        mousePos.set(Gdx.input.getX(), Gdx.input.getY(), 0f);
        viewport.unproject(mousePos);
        float mx = mousePos.x;
        float my = mousePos.y;

        // 1. Scenic background
        game.getScenicBackdropRenderer().render(viewport);

        // 2. Panels & Shapes
        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(viewport.getCamera().combined);

        boolean backHovered = backBtn.contains(mx, my);
        boolean prevHovered = prevVehicleBtn.contains(mx, my);
        boolean nextHovered = nextVehicleBtn.contains(mx, my);
        boolean resetHovered = resetBtn.contains(mx, my);
        boolean raceHovered = raceBtn.contains(mx, my);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Header Back Button
        shapeRenderer.setColor(backHovered ? GameConfig.COLOR_CARD_BORDER : CARD_BG);
        shapeRenderer.rect(backBtn.x, backBtn.y, backBtn.width, backBtn.height);

        // Preview Stage Card (x=25, y=154, w=420, h=180)
        shapeRenderer.setColor(CARD_BG);
        shapeRenderer.rect(25f, 154f, 420f, 180f);

        // Preview sky & ground pedestal inside stage
        shapeRenderer.setColor(PREVIEW_SKY);
        shapeRenderer.rect(33f, 198f, 404f, 128f);
        shapeRenderer.setColor(PREVIEW_SOIL);
        shapeRenderer.rect(33f, 184f, 404f, 18f);
        shapeRenderer.setColor(PREVIEW_GRASS);
        shapeRenderer.rect(33f, 198f, 404f, 7f);

        // Prev / Next buttons inside preview stage
        shapeRenderer.setColor(prevHovered ? GameConfig.COLOR_CARD_BORDER : new Color(0.10f, 0.14f, 0.20f, 0.85f));
        shapeRenderer.rect(prevVehicleBtn.x, prevVehicleBtn.y, prevVehicleBtn.width, prevVehicleBtn.height);
        shapeRenderer.setColor(nextHovered ? GameConfig.COLOR_CARD_BORDER : new Color(0.10f, 0.14f, 0.20f, 0.85f));
        shapeRenderer.rect(nextVehicleBtn.x, nextVehicleBtn.y, nextVehicleBtn.width, nextVehicleBtn.height);

        // Vehicle Tabs
        VehicleType[] types = VehicleType.values();
        for (int i = 0; i < types.length; i++) {
            Rectangle tab = vehicleTabs[i];
            boolean selected = types[i] == customization.getVehicleType();
            boolean hovered = tab.contains(mx, my);
            if (selected) {
                shapeRenderer.setColor(0.24f, 0.18f, 0.06f, 0.96f);
            } else if (hovered) {
                shapeRenderer.setColor(GameConfig.COLOR_CARD_BORDER);
            } else {
                shapeRenderer.setColor(CARD_BG);
            }
            shapeRenderer.rect(tab.x, tab.y, tab.width, tab.height);
        }

        // Stats Card (x=25, y=22, w=420, h=122)
        shapeRenderer.setColor(CARD_BG);
        shapeRenderer.rect(25f, 22f, 420f, 122f);
        drawStatBarFilled(barStartX, 114f, barWidth, 10f, customization.getSpeedRating(), new Color(0.25f, 0.82f, 0.96f, 1f));
        drawStatBarFilled(barStartX, 90f, barWidth, 10f, customization.getTorqueRating(), GameConfig.COLOR_ACCENT);
        drawStatBarFilled(barStartX, 66f, barWidth, 10f, customization.getGripRating(), new Color(0.32f, 0.86f, 0.42f, 1f));
        drawStatBarFilled(barStartX, 42f, barWidth, 10f, customization.getStuntRating(), new Color(0.95f, 0.44f, 0.36f, 1f));

        // Right Panel: Customization Card (x=462, y=78, w=313, h=300)
        shapeRenderer.setColor(CARD_BG);
        shapeRenderer.rect(462f, 78f, 313f, 300f);

        drawSwatchesFilled(paintSwatches, VehicleCustomization.PAINT_PALETTE, customization.getPaintIndex());
        drawSwatchesFilled(trimSwatches, VehicleCustomization.TRIM_PALETTE, customization.getTrimIndex());
        drawSwatchesFilled(rimSwatches, VehicleCustomization.RIM_PALETTE, customization.getRimIndex());
        drawSwatchesFilled(helmetSwatches, VehicleCustomization.HELMET_PALETTE, customization.getHelmetIndex());

        TuningSetup[] setups = TuningSetup.values();
        for (int i = 0; i < setups.length; i++) {
            Rectangle r = tuningBtns[i];
            boolean selected = setups[i] == customization.getTuningSetup();
            boolean hovered = r.contains(mx, my);
            if (selected) {
                shapeRenderer.setColor(0.24f, 0.18f, 0.06f, 0.96f);
            } else if (hovered) {
                shapeRenderer.setColor(GameConfig.COLOR_CARD_BORDER);
            } else {
                shapeRenderer.setColor(SUB_CARD_BG);
            }
            shapeRenderer.rect(r.x, r.y, r.width, r.height);
        }

        // Bottom Action Buttons
        shapeRenderer.setColor(resetHovered ? GameConfig.COLOR_CARD_BORDER : CARD_BG);
        shapeRenderer.rect(resetBtn.x, resetBtn.y, resetBtn.width, resetBtn.height);

        shapeRenderer.setColor(raceHovered ? new Color(0.36f, 0.25f, 0.07f, 0.98f) : new Color(0.24f, 0.18f, 0.06f, 0.96f));
        shapeRenderer.rect(raceBtn.x, raceBtn.y, raceBtn.width, raceBtn.height);

        shapeRenderer.end();

        // Borders & Outlines
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(backHovered ? GameConfig.COLOR_ACCENT : GameConfig.COLOR_CARD_BORDER);
        shapeRenderer.rect(backBtn.x, backBtn.y, backBtn.width, backBtn.height);

        shapeRenderer.setColor(GameConfig.COLOR_CARD_BORDER);
        shapeRenderer.rect(25f, 154f, 420f, 180f);
        shapeRenderer.rect(25f, 22f, 420f, 122f);
        shapeRenderer.rect(462f, 78f, 313f, 300f);

        shapeRenderer.setColor(prevHovered ? GameConfig.COLOR_ACCENT : GameConfig.COLOR_CARD_BORDER);
        shapeRenderer.rect(prevVehicleBtn.x, prevVehicleBtn.y, prevVehicleBtn.width, prevVehicleBtn.height);
        shapeRenderer.setColor(nextHovered ? GameConfig.COLOR_ACCENT : GameConfig.COLOR_CARD_BORDER);
        shapeRenderer.rect(nextVehicleBtn.x, nextVehicleBtn.y, nextVehicleBtn.width, nextVehicleBtn.height);

        for (int i = 0; i < types.length; i++) {
            Rectangle tab = vehicleTabs[i];
            boolean selected = types[i] == customization.getVehicleType();
            boolean hovered = tab.contains(mx, my);
            shapeRenderer.setColor(selected ? GameConfig.COLOR_ACCENT : (hovered ? Color.WHITE : GameConfig.COLOR_CARD_BORDER));
            shapeRenderer.rect(tab.x, tab.y, tab.width, tab.height);
        }

        drawSwatchesOutline(paintSwatches, customization.getPaintIndex(), mx, my);
        drawSwatchesOutline(trimSwatches, customization.getTrimIndex(), mx, my);
        drawSwatchesOutline(rimSwatches, customization.getRimIndex(), mx, my);
        drawSwatchesOutline(helmetSwatches, customization.getHelmetIndex(), mx, my);

        for (int i = 0; i < setups.length; i++) {
            Rectangle r = tuningBtns[i];
            boolean selected = setups[i] == customization.getTuningSetup();
            boolean hovered = r.contains(mx, my);
            shapeRenderer.setColor(selected ? GameConfig.COLOR_ACCENT : (hovered ? Color.WHITE : GameConfig.COLOR_CARD_BORDER));
            shapeRenderer.rect(r.x, r.y, r.width, r.height);
        }

        shapeRenderer.setColor(resetHovered ? GameConfig.COLOR_ACCENT : GameConfig.COLOR_CARD_BORDER);
        shapeRenderer.rect(resetBtn.x, resetBtn.y, resetBtn.width, resetBtn.height);

        shapeRenderer.setColor(raceHovered ? GameConfig.COLOR_ACCENT_HOVER : GameConfig.COLOR_ACCENT);
        shapeRenderer.rect(raceBtn.x, raceBtn.y, raceBtn.width, raceBtn.height);
        shapeRenderer.end();

        // 3. Render Live Vehicle Preview on top of the preview pedestal
        VehicleType type = customization.getVehicleType();
        float groundWorldY = -24f; // sits nicely on the grass line inside the preview card
        float wheelCenterWorldY = groundWorldY + type.wheelVisualRadiusPx;
        float bouncePx = MathUtils.sin(animTime * 3.2f) * 1.4f;
        float chassisWorldY = wheelCenterWorldY
                + type.chassisHeightAboveAxleMeters * GamePhysics.PIXELS_PER_METER
                + bouncePx;
        float previewAngleDeg = MathUtils.sin(animTime * 1.6f) * 1.5f;
        float wheelSpinDeg = -animTime * 75f;
        previewCarRenderer.renderPreview(
                customization,
                0f,
                chassisWorldY,
                previewAngleDeg,
                wheelSpinDeg,
                -bouncePx);

        Gdx.gl.glDisable(GL20.GL_BLEND);

        // 4. Typography
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();

        // Header
        font.getData().setScale(1.1f * fontFactor);
        font.setColor(backHovered ? GameConfig.COLOR_ACCENT : GameConfig.COLOR_TEXT_PRIMARY);
        drawCentered("< BACK", backBtn);

        font.getData().setScale(1.45f * fontFactor);
        font.setColor(GameConfig.COLOR_TEXT_PRIMARY);
        glyphLayout.setText(font, "VEHICLE GARAGE");
        font.draw(batch, "VEHICLE GARAGE", (GameConfig.VIRTUAL_WIDTH - glyphLayout.width) * 0.5f, 424f);

        font.getData().setScale(0.86f * fontFactor);
        font.setColor(GameConfig.COLOR_ACCENT);
        String driverInfo = playerProfile.username() + "  |  " + playerProfile.totalCoins() + " Coins";
        glyphLayout.setText(font, driverInfo);
        font.draw(batch, driverInfo, GameConfig.VIRTUAL_WIDTH - glyphLayout.width - 25f, 422f);

        // Vehicle Tabs
        float tabScale = 0.92f * fontFactor;
        font.getData().setScale(tabScale);
        float widestTabLabel = 0f;
        for (VehicleType vehicleType : types) {
            glyphLayout.setText(font, vehicleType.displayName);
            widestTabLabel = Math.max(widestTabLabel, glyphLayout.width);
        }
        float maxTabTextWidth = vehicleTabs[0].width - 24f;
        if (widestTabLabel > maxTabTextWidth) {
            tabScale *= maxTabTextWidth / widestTabLabel;
        }
        font.getData().setScale(tabScale);
        for (int i = 0; i < types.length; i++) {
            boolean selected = types[i] == type;
            font.setColor(selected ? GameConfig.COLOR_ACCENT : GameConfig.COLOR_TEXT_PRIMARY);
            drawCentered(types[i].displayName, vehicleTabs[i]);
        }

        // Prev / Next arrows
        font.getData().setScale(1.2f * fontFactor);
        font.setColor(prevHovered ? GameConfig.COLOR_ACCENT : Color.WHITE);
        drawCentered("<", prevVehicleBtn);
        font.setColor(nextHovered ? GameConfig.COLOR_ACCENT : Color.WHITE);
        drawCentered(">", nextVehicleBtn);

        // Tagline inside preview footer
        font.getData().setScale(0.82f * fontFactor);
        font.setColor(GameConfig.COLOR_TEXT_PRIMARY);
        font.draw(batch, type.tagline, 37f, 182f, 396f, Align.left, true);

        // Stats Panel Labels
        font.getData().setScale(0.95f * fontFactor);
        font.setColor(GameConfig.COLOR_ACCENT);
        font.draw(batch, "PERFORMANCE SPECS", 39f, 138f);

        font.getData().setScale(0.84f * fontFactor);
        font.setColor(GameConfig.COLOR_TEXT_PRIMARY);
        font.draw(batch, "SPEED", 39f, 123f);
        font.draw(batch, "TORQUE", 39f, 99f);
        font.draw(batch, "GRIP", 39f, 75f);
        font.draw(batch, "STUNT", 39f, 51f);

        // Right-side summary specs inside stats card
        font.getData().setScale(0.78f * fontFactor);
        font.setColor(GameConfig.COLOR_TEXT_MUTED);
        String driveMode = type.frontTorque >= 15f ? "DRIVE: 4WD" : "DRIVE: RWD+";
        font.draw(batch, driveMode, 336f, 122f);
        font.draw(batch, String.format("FUEL: %.0f%%", type.fuelDrainMultiplier * 100f), 336f, 98f);
        font.draw(batch, String.format("TIRE: %.0fcm", type.wheelRadiusMeters * 100f), 336f, 74f);
        font.draw(batch, "TUNE: " + customization.getTuningSetup().displayName,
                336f, 50f, Math.max(0f, resetBtn.x - 16f - 336f), Align.left, true);

        // Right Panel: Customization Labels
        font.getData().setScale(0.92f * fontFactor);
        font.setColor(GameConfig.COLOR_ACCENT);
        float cursorY = 370f;
        font.draw(batch, "CUSTOMIZE LOOK & TUNE", 478f, cursorY);

        font.getData().setScale(0.76f * fontFactor);
        font.setColor(GameConfig.COLOR_TEXT_MUTED);
        cursorY -= 26f;
        font.draw(batch, "PAINT: " + VehicleCustomization.PAINT_NAMES[customization.getPaintIndex()], 478f, cursorY);
        cursorY -= 42f;
        font.draw(batch, "ACCENT / TRIM", 478f, cursorY);
        cursorY -= 42f;
        font.draw(batch, "WHEEL RIMS", 478f, cursorY);
        cursorY -= 42f;
        font.draw(batch, "DRIVER HELMET", 478f, cursorY);
        cursorY -= 50f;
        font.draw(batch, "HANDLING TUNE", 478f, cursorY);

        font.getData().setScale(0.74f * fontFactor);
        for (int i = 0; i < setups.length; i++) {
            boolean selected = setups[i] == customization.getTuningSetup();
            font.setColor(selected ? GameConfig.COLOR_ACCENT : GameConfig.COLOR_TEXT_PRIMARY);
            drawCentered(setups[i].displayName, tuningBtns[i]);
        }

        font.getData().setScale(0.74f * fontFactor);
        font.setColor(GameConfig.COLOR_TEXT_PRIMARY);
        font.getData().setScale(0.65f * fontFactor);
        font.draw(batch, customization.getTuningSetup().description, 478f, 84f);

        // Action buttons text
        font.getData().setScale(0.95f * fontFactor);
        font.setColor(resetHovered ? GameConfig.COLOR_ACCENT : GameConfig.COLOR_TEXT_MUTED);
        drawCentered("RESET", resetBtn);

        font.getData().setScale(1.22f * fontFactor);
        font.setColor(raceHovered ? Color.WHITE : GameConfig.COLOR_ACCENT);
        drawCentered("START RACE >>", raceBtn);

        font.getData().setScale(originalScaleX, originalScaleY);
        font.setColor(Color.WHITE);
        batch.end();

        // 5. Handle Clicks
        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            handleClick(mx, my);
        }
    }

    private void handleClick(float mx, float my) {
        if (backBtn.contains(mx, my)) {
            VehicleStorage.saveForProfile(playerProfile, customization);
            game.setProfileScreen();
            return;
        }
        if (prevVehicleBtn.contains(mx, my)) {
            cycleVehicle(-1);
            return;
        }
        if (nextVehicleBtn.contains(mx, my)) {
            cycleVehicle(1);
            return;
        }

        VehicleType[] types = VehicleType.values();
        for (int i = 0; i < types.length; i++) {
            if (vehicleTabs[i].contains(mx, my)) {
                if (customization.getVehicleType() != types[i]) {
                    customization.setVehicleType(types[i]);
                }
                return;
            }
        }

        for (int i = 0; i < paintSwatches.length; i++) {
            if (paintSwatches[i].contains(mx, my)) {
                customization.setPaintIndex(i);
                return;
            }
        }
        for (int i = 0; i < trimSwatches.length; i++) {
            if (trimSwatches[i].contains(mx, my)) {
                customization.setTrimIndex(i);
                return;
            }
        }
        for (int i = 0; i < rimSwatches.length; i++) {
            if (rimSwatches[i].contains(mx, my)) {
                customization.setRimIndex(i);
                return;
            }
        }
        for (int i = 0; i < helmetSwatches.length; i++) {
            if (helmetSwatches[i].contains(mx, my)) {
                customization.setHelmetIndex(i);
                return;
            }
        }

        TuningSetup[] setups = TuningSetup.values();
        for (int i = 0; i < setups.length; i++) {
            if (tuningBtns[i].contains(mx, my)) {
                customization.setTuningSetup(setups[i]);
                return;
            }
        }

        if (resetBtn.contains(mx, my)) {
            customization.applyDefaultsFor(customization.getVehicleType());
            return;
        }
        if (raceBtn.contains(mx, my)) {
            launchRace();
        }
    }

    private void cycleVehicle(int delta) {
        VehicleType[] types = VehicleType.values();
        int idx = customization.getVehicleType().ordinal();
        int nextIdx = (idx + delta + types.length) % types.length;
        customization.setVehicleType(types[nextIdx]);
    }

    private void launchRace() {
        VehicleStorage.saveForProfile(playerProfile, customization);
        game.startGameplay(playerProfile, customization);
    }

    private void drawStatBarFilled(float x, float y, float w, float h, float ratio, Color fill) {
        shapeRenderer.setColor(0.16f, 0.21f, 0.28f, 1f);
        shapeRenderer.rect(x, y, w, h);
        shapeRenderer.setColor(fill);
        shapeRenderer.rect(x, y, w * MathUtils.clamp(ratio, 0f, 1f), h);
    }

    private void drawSwatchesFilled(Rectangle[] rects, Color[] palette, int selectedIdx) {
        for (int i = 0; i < rects.length; i++) {
            Rectangle r = rects[i];
            shapeRenderer.setColor(palette[i]);
            shapeRenderer.rect(r.x, r.y, r.width, r.height);
        }
    }

    private void drawSwatchesOutline(Rectangle[] rects, int selectedIdx, float mx, float my) {
        for (int i = 0; i < rects.length; i++) {
            Rectangle r = rects[i];
            boolean selected = (i == selectedIdx);
            boolean hovered = r.contains(mx, my);
            if (selected) {
                shapeRenderer.setColor(Color.WHITE);
                shapeRenderer.rect(r.x - 2f, r.y - 2f, r.width + 4f, r.height + 4f);
            } else {
                shapeRenderer.setColor(hovered ? GameConfig.COLOR_ACCENT : GameConfig.COLOR_CARD_BORDER);
                shapeRenderer.rect(r.x, r.y, r.width, r.height);
            }
        }
    }

    private void drawCentered(String text, Rectangle rect) {
        glyphLayout.setText(font, text);
        font.draw(batch, text,
                rect.x + (rect.width - glyphLayout.width) * 0.5f,
                rect.y + (rect.height + glyphLayout.height) * 0.5f);
    }
}
