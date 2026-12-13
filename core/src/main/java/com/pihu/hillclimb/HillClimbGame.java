//Converted HillClimbGame to extend com.badlogic.gdx.Game with screen transition handlers, shared scenic backdrop, and smooth high-resolution custom font (game_font.fnt)
package com.pihu.hillclimb;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.pihu.hillclimb.car.VehicleCustomization;
import com.pihu.hillclimb.car.VehicleStorage;
import com.pihu.hillclimb.data.CsvRunStore;
import com.pihu.hillclimb.data.JdbcRunStore;
import com.pihu.hillclimb.data.RunService;
import com.pihu.hillclimb.database.PlayerProgressData;
import com.pihu.hillclimb.rendering.ScenicBackdropRenderer;
import com.pihu.hillclimb.screens.GamePlayScreen;
import com.pihu.hillclimb.screens.MainMenuScreen;
import com.pihu.hillclimb.screens.ProfileScreen;
import com.pihu.hillclimb.screens.SplashScreen;
import com.pihu.hillclimb.screens.StageSelectScreen;
import com.pihu.hillclimb.screens.VehicleSelectScreen;

public class HillClimbGame extends Game {

    private SpriteBatch batch;
    private BitmapFont font;
    private ShapeRenderer shapeRenderer;
    private ScenicBackdropRenderer scenicBackdropRenderer;
    private RunService runService;
    private final PlayerProgressData playerProgressData = new PlayerProgressData();

    @Override
    public void create() {
        batch = new SpriteBatch();
        try {
            font = new BitmapFont(Gdx.files.internal("fonts/game_font.fnt"));
        } catch (Exception e) {
            Gdx.app.error("HillClimbGame", "Failed to load fonts/game_font.fnt, falling back to default font", e);
            font = new BitmapFont();
        }
        // Smooth bilinear filtering for crisp, non-pixelated vector-smooth typography
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        font.setUseIntegerPositions(false);

        shapeRenderer = new ShapeRenderer();
        scenicBackdropRenderer = new ScenicBackdropRenderer(shapeRenderer);
        runService = new RunService(
                new CsvRunStore(Gdx.files.local("data/runs.csv").file().getAbsolutePath()),
                new JdbcRunStore());

        // Start with the indie team name splash screen
        setSplashScreen();
    }

    public void setSplashScreen() {
        setScreen(new SplashScreen(this));
    }

    public void setMainMenuScreen() {
        setScreen(new MainMenuScreen(this));
    }

    public void setProfileScreen() {
        setScreen(new ProfileScreen(this));
    }

    public void setVehicleSelectScreen(PlayerProgressData.Progress profile) {
        setScreen(new VehicleSelectScreen(this, profile));
    }

    public void setVehicleSelectScreen(
            PlayerProgressData.Progress profile,
            VehicleCustomization customization) {
        setScreen(new VehicleSelectScreen(this, profile, customization));
    }

    public void startGameplay(PlayerProgressData.Progress profile) {
        startGameplay(profile, VehicleStorage.loadForProfile(profile));
    }

    public void startGameplay(PlayerProgressData.Progress profile, VehicleCustomization customization) {
        setScreen(new StageSelectScreen(this, profile, customization));
    }

    public SpriteBatch getBatch() {
        return batch;
    }

    public BitmapFont getFont() {
        return font;
    }

    public ShapeRenderer getShapeRenderer() {
        return shapeRenderer;
    }

    public ScenicBackdropRenderer getScenicBackdropRenderer() {
        return scenicBackdropRenderer;
    }

    public PlayerProgressData getPlayerProgressData() {
        return playerProgressData;
    }

    public RunService getRunService() {
        return runService;
    }

    @Override
    public void dispose() {
        super.dispose();
        if (runService != null) runService.shutdown();
        if (scenicBackdropRenderer != null) scenicBackdropRenderer.dispose();
        if (batch != null) batch.dispose();
        if (font != null) font.dispose();
        if (shapeRenderer != null) shapeRenderer.dispose();
    }
}
