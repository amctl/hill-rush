// Teman starting here: Converted HillClimbGame to extend com.badlogic.gdx.Game with screen transition handlers, shared scenic backdrop, and crisp pixel-sharp typography matching reference image
package com.pihu.hillclimb;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.pihu.hillclimb.database.PlayerProgressData;
import com.pihu.hillclimb.rendering.ScenicBackdropRenderer;
import com.pihu.hillclimb.screens.GamePlayScreen;
import com.pihu.hillclimb.screens.MainMenuScreen;
import com.pihu.hillclimb.screens.ProfileScreen;
import com.pihu.hillclimb.screens.SplashScreen;

public class HillClimbGame extends Game {

    private SpriteBatch batch;
    private BitmapFont font;
    private ShapeRenderer shapeRenderer;
    private ScenicBackdropRenderer scenicBackdropRenderer;
    private final PlayerProgressData playerProgressData = new PlayerProgressData();

    @Override
    public void create() {
        batch = new SpriteBatch();
        font = new BitmapFont();
        // Nearest neighbor filtering for crisp, sharp retro-arcade typography matching reference image
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Nearest, Texture.TextureFilter.Nearest);

        shapeRenderer = new ShapeRenderer();
        scenicBackdropRenderer = new ScenicBackdropRenderer(shapeRenderer);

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

    public void startGameplay(PlayerProgressData.Progress profile) {
        setScreen(new GamePlayScreen(this, profile));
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

    @Override
    public void dispose() {
        super.dispose();
        if (scenicBackdropRenderer != null) scenicBackdropRenderer.dispose();
        if (batch != null) batch.dispose();
        if (font != null) font.dispose();
        if (shapeRenderer != null) shapeRenderer.dispose();
    }
}
