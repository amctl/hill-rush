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
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.pihu.hillclimb.GameConfig;
import com.pihu.hillclimb.HillClimbGame;
import com.pihu.hillclimb.car.VehicleCustomization;
import com.pihu.hillclimb.car.VehicleStorage;
import com.pihu.hillclimb.data.RunRecord;
import com.pihu.hillclimb.database.PlayerProgressData;
import com.pihu.hillclimb.stage.EarthStage;
import com.pihu.hillclimb.stage.MoonStage;
import com.pihu.hillclimb.stage.StageTheme;

import java.util.List;

public class StageSelectScreen extends ScreenAdapter {
    private static final float WIDTH = 800f;
    private static final float HEIGHT = 450f;

    private final HillClimbGame game;
    private final PlayerProgressData.Progress playerProfile;
    private final VehicleCustomization vehicleCustomization;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final GlyphLayout layout = new GlyphLayout();
    private final Vector3 touchPos = new Vector3();

    private final StageTheme[] stages = { new EarthStage(), new MoonStage() };
    private final Rectangle[] cardBounds = {
            new Rectangle(65f, 115f, 310f, 220f),
            new Rectangle(425f, 115f, 310f, 220f)
    };
    private final Rectangle backButton = new Rectangle(25f, 398f, 95f, 34f);
    private final Rectangle playButton = new Rectangle(290f, 30f, 220f, 54f);

    private int selectedIndex = 1;
    private float time = 0f;

    public StageSelectScreen(HillClimbGame game) {
        this(game, PlayerProgressData.createGuestProfile(), null);
    }

    public StageSelectScreen(
            HillClimbGame game,
            PlayerProgressData.Progress playerProfile,
            VehicleCustomization vehicleCustomization) {
        this.game = game;
        this.playerProfile = playerProfile != null
                ? playerProfile
                : PlayerProgressData.createGuestProfile();
        this.vehicleCustomization = vehicleCustomization != null
                ? vehicleCustomization.copy()
                : VehicleStorage.loadForProfile(this.playerProfile);
        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(WIDTH, HEIGHT, camera);
        this.camera.position.set(WIDTH * 0.5f, HEIGHT * 0.5f, 0f);
    }

    @Override
    public void render(float delta) {
        time += delta;
        handleInput();

        ScreenUtils.clear(0.03f, 0.04f, 0.11f, 1f);
        viewport.apply();
        camera.update();

        ShapeRenderer sr = game.getShapeRenderer();
        SpriteBatch batch = game.getBatch();
        BitmapFont font = game.getFont();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        sr.setProjectionMatrix(camera.combined);
        sr.begin(ShapeRenderer.ShapeType.Filled);
        drawStarfield(sr);
        for (int i = 0; i < stages.length; i++) {
            drawStageCard(sr, i, i == selectedIndex);
        }
        drawBackButton(sr);
        drawPlayButton(sr);
        sr.end();

        sr.begin(ShapeRenderer.ShapeType.Line);
        sr.setColor(GameConfig.COLOR_CARD_BORDER);
        sr.rect(backButton.x, backButton.y, backButton.width, backButton.height);
        sr.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        float oldScaleX = font.getData().scaleX;
        float oldScaleY = font.getData().scaleY;

        font.getData().setScale(2.0f);
        font.setColor(new Color(0.95f, 0.97f, 1f, 1f));
        drawCentered(batch, font, "HILL RUSH", WIDTH * 0.5f, 415f);

        font.getData().setScale(1.0f);
        font.setColor(new Color(0.65f, 0.78f, 0.96f, 1f));
        drawCentered(batch, font, "SELECT YOUR WORLD  |  TOTAL COINS: " + game.getRunService().getTotalCoins(),
                WIDTH * 0.5f, 372f);

        for (int i = 0; i < stages.length; i++) {
            drawCardText(batch, font, i);
        }

        font.getData().setScale(1.45f);
        font.setColor(Color.WHITE);
        drawCentered(batch, font, "DRIVE NOW", playButton.x + playButton.width * 0.5f,
                playButton.y + playButton.height * 0.5f);

        font.getData().setScale(1.1f);
        font.setColor(Color.WHITE);
        drawCentered(batch, font, "< BACK",
                backButton.x + backButton.width * 0.5f,
                backButton.y + backButton.height * 0.5f);

        font.getData().setScale(oldScaleX, oldScaleY);
        font.setColor(Color.WHITE);
        batch.end();
    }

    private void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            returnToGarage();
            return;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.LEFT) || Gdx.input.isKeyJustPressed(Input.Keys.A)) {
            selectedIndex = 0;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.RIGHT) || Gdx.input.isKeyJustPressed(Input.Keys.D)) {
            selectedIndex = 1;
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER) || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            launchSelected();
            return;
        }

        if (Gdx.input.justTouched()) {
            touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0f);
            viewport.unproject(touchPos);

            if (backButton.contains(touchPos.x, touchPos.y)) {
                returnToGarage();
                return;
            }
            for (int i = 0; i < cardBounds.length; i++) {
                if (cardBounds[i].contains(touchPos.x, touchPos.y)) {
                    if (selectedIndex == i) {
                        launchSelected();
                        return;
                    }
                    selectedIndex = i;
                }
            }
            if (playButton.contains(touchPos.x, touchPos.y)) {
                launchSelected();
            }
        }
    }

    private void returnToGarage() {
        game.setVehicleSelectScreen(playerProfile, vehicleCustomization);
    }

    private void launchSelected() {
        game.setScreen(new GamePlayScreen(
                game, playerProfile, vehicleCustomization, stages[selectedIndex]));
    }

    private void drawStarfield(ShapeRenderer sr) {
        for (int i = 0; i < 65; i++) {
            float x = (i * 137) % WIDTH;
            float y = (i * 89) % HEIGHT;
            float alpha = 0.35f + 0.55f * MathUtils.sin(time * 2.2f + i);
            sr.setColor(0.82f, 0.90f, 1f, alpha);
            sr.circle(x, y, (i % 3 == 0) ? 2.0f : 1.2f, 8);
        }
    }

    private void drawStageCard(ShapeRenderer sr, int index, boolean selected) {
        Rectangle r = cardBounds[index];

        if (selected) {
            float pulse = 3f + MathUtils.sin(time * 5f) * 1.5f;
            sr.setColor(0.28f, 0.78f, 1f, 0.45f);
            sr.rect(r.x - pulse, r.y - pulse, r.width + pulse * 2f, r.height + pulse * 2f);
        }

        sr.setColor(0.10f, 0.12f, 0.22f, 0.95f);
        sr.rect(r.x, r.y, r.width, r.height);

        float previewY = r.y + 100f;
        float previewH = 110f;
        if (index == 0) {
            sr.setColor(0.36f, 0.68f, 0.92f, 1f);
            sr.rect(r.x + 10f, previewY, r.width - 20f, previewH);
            sr.setColor(0.32f, 0.62f, 0.25f, 1f);
            sr.rect(r.x + 10f, previewY, r.width - 20f, 34f);
            sr.setColor(1f, 0.90f, 0.42f, 1f);
            sr.circle(r.x + 255f, previewY + 80f, 16f, 20);
        } else {
            sr.setColor(0.04f, 0.05f, 0.14f, 1f);
            sr.rect(r.x + 10f, previewY, r.width - 20f, previewH);
            sr.setColor(0.45f, 0.47f, 0.54f, 1f);
            sr.rect(r.x + 10f, previewY, r.width - 20f, 32f);
            sr.setColor(0.16f, 0.50f, 0.88f, 1f);
            sr.circle(r.x + 245f, previewY + 75f, 22f, 24);
            sr.setColor(0.30f, 0.70f, 0.45f, 1f);
            sr.circle(r.x + 240f, previewY + 80f, 8f, 12);
        }
    }

    private void drawPlayButton(ShapeRenderer sr) {
        sr.setColor(0.16f, 0.58f, 0.94f, 1f);
        sr.rect(playButton.x, playButton.y, playButton.width, playButton.height);
        sr.setColor(0.35f, 0.76f, 1f, 1f);
        sr.rect(playButton.x + 4f, playButton.y + playButton.height - 8f, playButton.width - 8f, 4f);
    }

    private void drawBackButton(ShapeRenderer sr) {
        sr.setColor(0.10f, 0.14f, 0.20f, 0.90f);
        sr.rect(backButton.x, backButton.y, backButton.width, backButton.height);
    }

    private void drawCardText(SpriteBatch batch, BitmapFont font, int index) {
        Rectangle r = cardBounds[index];
        StageTheme stage = stages[index];
        float cx = r.x + r.width * 0.5f;

        font.getData().setScale(1.3f);
        font.setColor(index == selectedIndex ? new Color(0.45f, 0.88f, 1f, 1f) : Color.WHITE);
        drawCentered(batch, font, stage.getName(), cx, r.y + 82f);

        font.getData().setScale(0.70f);
        font.setColor(new Color(0.78f, 0.82f, 0.90f, 1f));
        font.draw(batch, stage.getDescription(),
                r.x + 14f, r.y + 76f, r.width - 28f, Align.left, true);

        int best = game.getRunService().getBestDistance(stage.getId());
        List<RunRecord> top = game.getRunService().getTopRuns(stage.getId(), 1);
        String bestLine = "BEST: " + best + " m";
        String topCoinsLine = "TOP COINS: " + (top.isEmpty() ? 0 : top.get(0).getCoins());
        font.setColor(new Color(1f, 0.86f, 0.30f, 1f));
        font.draw(batch, bestLine, r.x + 14f, r.y + 43f);
        font.draw(batch, topCoinsLine, r.x + 14f, r.y + 22f);
    }

    private void drawCentered(SpriteBatch batch, BitmapFont font, String text, float cx, float cy) {
        layout.setText(font, text);
        font.draw(batch, layout, cx - layout.width * 0.5f, cy + layout.height * 0.5f);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }
}