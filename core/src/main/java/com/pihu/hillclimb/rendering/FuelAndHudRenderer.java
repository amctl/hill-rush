// Centered game over cards (DRIVER DOWN and OUT OF FUEL), fuel jerrycans, and top-right BEST distance HUD
package com.pihu.hillclimb.rendering;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.pihu.hillclimb.GameConfig;
import com.pihu.hillclimb.collectibles.FuelCan;
import com.pihu.hillclimb.collectibles.FuelManager;

public class FuelAndHudRenderer {

    public enum GameOverReason {
        NONE,
        DRIVER_DOWN,
        OUT_OF_FUEL
    }

    public enum GameOverAction {
        NONE,
        RESTART,
        GARAGE,
        PROFILES
    }

    private final ShapeRenderer shapeRenderer;
    private final OrthographicCamera camera;
    private final SpriteBatch batch;
    private final BitmapFont font;
    private final GlyphLayout layout = new GlyphLayout();
    private final Matrix4 hudMatrix = new Matrix4();
    private final OrthographicCamera hudCamera = new OrthographicCamera();
    private final Vector3 touchPoint = new Vector3();

    // Game Over modal card bounds in 800x450 virtual HUD space
    private final Rectangle restartBtn = new Rectangle(200f, 162f, 126f, 36f);
    private final Rectangle garageBtn = new Rectangle(337f, 162f, 126f, 36f);
    private final Rectangle profilesBtn = new Rectangle(474f, 162f, 126f, 36f);

    private float animTime = 0f;

    public FuelAndHudRenderer(
            ShapeRenderer shapeRenderer,
            OrthographicCamera camera,
            SpriteBatch batch,
            BitmapFont font) {
        this.shapeRenderer = shapeRenderer;
        this.camera = camera;
        this.batch = batch;
        this.font = font;
        this.hudCamera.setToOrtho(false, GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT);
    }

    public void renderFuelCans(FuelManager fuelManager) {
        animTime += Gdx.graphics.getDeltaTime();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);

        shapeRenderer.setProjectionMatrix(camera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (FuelCan can : fuelManager.getFuelCans()) {
            if (!can.isCollected()) {
                float hoverY = MathUtils.sin(animTime * 3.5f + can.getX() * 0.02f) * 4f;
                drawJerryCan(can.getX(), can.getY() + 6f + hoverY, 28f, 34f);
            }
        }

        shapeRenderer.end();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        float oldScaleX = font.getData().scaleX;
        float oldScaleY = font.getData().scaleY;
        float fontFactorCan = 15f / Math.max(12f, font.getCapHeight());
        font.getData().setScale(0.58f * fontFactorCan);
        font.setColor(Color.WHITE);

        for (FuelCan can : fuelManager.getFuelCans()) {
            if (!can.isCollected()) {
                float hoverY = MathUtils.sin(animTime * 3.5f + can.getX() * 0.02f) * 4f;
                layout.setText(font, "FUEL");
                font.draw(batch, layout,
                        can.getX() - layout.width * 0.5f,
                        can.getY() + 4f + hoverY + layout.height * 0.5f);
            }
        }

        font.getData().setScale(oldScaleX, oldScaleY);
        batch.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);
    }

    private void drawJerryCan(float cx, float cy, float w, float h) {
        float left = cx - w * 0.5f;
        float bottom = cy - h * 0.5f;

        float pulse = 24f + MathUtils.sin(animTime * 5f) * 3f;
        shapeRenderer.setColor(1.0f, 0.85f, 0.20f, 0.22f);
        shapeRenderer.circle(cx, cy + 2f, pulse, 24);

        shapeRenderer.setColor(0.18f, 0.03f, 0.03f, 1f);
        shapeRenderer.rect(left - 2.5f, bottom - 2.5f, w + 5f, h + 5f);

        shapeRenderer.setColor(0.90f, 0.14f, 0.14f, 1f);
        shapeRenderer.rect(left, bottom, w, h);

        shapeRenderer.setColor(1.0f, 0.36f, 0.32f, 1f);
        shapeRenderer.rect(left + 2f, bottom + 2f, 4f, h - 4f);

        shapeRenderer.setColor(0.75f, 0.10f, 0.10f, 1f);
        shapeRenderer.rect(left + 3f, bottom + h, w * 0.48f, 6f);
        shapeRenderer.setColor(0.22f, 0.05f, 0.05f, 1f);
        shapeRenderer.rect(left + 6f, bottom + h + 1f, w * 0.26f, 3f);

        shapeRenderer.setColor(0.65f, 0.68f, 0.72f, 1f);
        shapeRenderer.rect(left + w * 0.64f, bottom + h, 5f, 4f);
        shapeRenderer.setColor(1.0f, 0.86f, 0.15f, 1f);
        shapeRenderer.rect(left + w * 0.60f, bottom + h + 4f, 8f, 4f);

        shapeRenderer.setColor(0.55f, 0.06f, 0.06f, 1f);
        shapeRenderer.rect(left + 3f, cy - 8f, w - 6f, 12f);
    }

    public void renderHUD(FuelManager fuelManager, int distanceMeters, int bestDistanceMeters) {
        renderHUD(fuelManager, distanceMeters, bestDistanceMeters, false);
    }

    public void renderHUD(FuelManager fuelManager, int distanceMeters, int bestDistanceMeters, boolean driverCrashed) {
        hudMatrix.setToOrtho2D(0, 0, camera.viewportWidth, camera.viewportHeight);
        float fuelPct = fuelManager.getFuelPercentage();
        float oldScaleX = font.getData().scaleX;
        float oldScaleY = font.getData().scaleY;
        float fontFactor = 15f / Math.max(12f, font.getCapHeight());
        font.getData().setScale(0.88f * fontFactor);

        String bestText = "BEST: " + bestDistanceMeters + " m";
        layout.setText(font, bestText);
        float bestTextWidth = layout.width;
        String distanceText = distanceMeters + " m";
        layout.setText(font, distanceText);
        float distanceTextWidth = layout.width;
        font.getData().setScale(oldScaleX, oldScaleY);
        font.setColor(Color.WHITE);

        float pillHeight = 30f;
        float topCenterY = camera.viewportHeight - 22f;
        float bestPillWidth = bestTextWidth + 22f;
        float bestPillX = camera.viewportWidth - bestPillWidth - 14f;
        float bestPillY = topCenterY - pillHeight * 0.5f;
        float distancePillWidth = distanceTextWidth + 28f;
        float distancePillX = (camera.viewportWidth - distancePillWidth) * 0.5f;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(hudMatrix);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        drawPill(bestPillX, bestPillY, bestPillWidth, pillHeight);
        drawPill(distancePillX, bestPillY, distancePillWidth, pillHeight);
        shapeRenderer.end();
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        drawPillBorder(bestPillX, bestPillY, bestPillWidth, pillHeight);
        drawPillBorder(distancePillX, bestPillY, distancePillWidth, pillHeight);
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.setProjectionMatrix(hudMatrix);
        batch.setColor(Color.WHITE);
        batch.begin();

        font.getData().setScale(0.88f * fontFactor);
        font.setColor(Color.WHITE);
        drawHudText(bestText, bestPillX + 11f, topCenterY);
        drawHudText(distanceText,
                distancePillX + 14f, topCenterY);

        if (!driverCrashed && !fuelManager.isOutOfFuel()
                && fuelPct <= 0.25f && MathUtils.sin(animTime * 10f) > 0f) {
            font.getData().setScale(0.95f * fontFactor);
            font.setColor(1.0f, 0.28f, 0.22f, 1f);
            String lowText = "LOW FUEL!";
            layout.setText(font, lowText);
            float lowTextX = (camera.viewportWidth - layout.width) * 0.5f;
            font.setColor(Color.WHITE);
            font.setColor(1.0f, 0.28f, 0.22f, 1f);
            font.draw(batch, layout, lowTextX, 118f);
            font.setColor(Color.WHITE);
        }

        font.getData().setScale(oldScaleX, oldScaleY);
        font.setColor(Color.WHITE);
        batch.end();
    }

    private void drawPill(float x, float y, float width, float height) {
        shapeRenderer.setColor(0f, 0f, 0f, 0.45f);
        shapeRenderer.rect(x, y, width, height);
    }

    private void drawPillBorder(float x, float y, float width, float height) {
        shapeRenderer.setColor(0.65f, 0.72f, 0.82f, 0.35f);
        shapeRenderer.rect(x, y, width, height);
    }

    private void drawHudText(String text, float x, float centerY) {
        layout.setText(font, text);
        float y = centerY + layout.height * 0.5f;
        font.setColor(Color.WHITE);
        font.draw(batch, layout, x, y);
        font.setColor(Color.WHITE);
    }

    /**
     * Renders the Driver Down / Out of Fuel summary card and handles mouse clicks on its buttons.
     */
    public GameOverAction renderGameOverOverlay(
            Viewport viewport,
            GameOverReason reason,
            float elapsedSeconds,
            int runDistanceMeters,
            int bestDistanceMeters,
            int coinsEarnedThisRun,
            boolean isNewBest) {
        if (reason == GameOverReason.NONE) {
            return GameOverAction.NONE;
        }

        hudCamera.update();
        hudMatrix.set(hudCamera.combined);

        float mx = -1f;
        float my = -1f;
        if (viewport != null && viewport.getScreenWidth() > 0 && viewport.getScreenHeight() > 0) {
            touchPoint.set(Gdx.input.getX(), Gdx.input.getY(), 0f);
            hudCamera.unproject(
                    touchPoint,
                    viewport.getScreenX(),
                    viewport.getScreenY(),
                    viewport.getScreenWidth(),
                    viewport.getScreenHeight());
            mx = touchPoint.x;
            my = touchPoint.y;
        }

        boolean restartHovered = restartBtn.contains(mx, my);
        boolean garageHovered = garageBtn.contains(mx, my);
        boolean profilesHovered = profilesBtn.contains(mx, my);

        float cardX = 185f;
        float cardY = 148f;
        float cardW = 430f;
        float cardH = 192f;
        Color accentBorder = (reason == GameOverReason.DRIVER_DOWN)
                ? GameConfig.COLOR_DANGER
                : GameConfig.COLOR_ACCENT;

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.setProjectionMatrix(hudMatrix);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Subtle screen dim + brief red crash flash on Driver Down
        if (reason == GameOverReason.DRIVER_DOWN && elapsedSeconds < 0.35f) {
            float flashAlpha = (1f - elapsedSeconds / 0.35f) * 0.28f;
            shapeRenderer.setColor(0.90f, 0.14f, 0.12f, flashAlpha);
            shapeRenderer.rect(0f, 0f, GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT);
        }
        shapeRenderer.setColor(0.05f, 0.07f, 0.10f, 0.38f);
        shapeRenderer.rect(0f, 0f, GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT);

        // Card drop shadow and dark slate body
        shapeRenderer.setColor(0.03f, 0.04f, 0.06f, 0.72f);
        shapeRenderer.rect(cardX + 4f, cardY - 4f, cardW, cardH);

        shapeRenderer.setColor(0.09f, 0.12f, 0.17f, 0.94f);
        shapeRenderer.rect(cardX, cardY, cardW, cardH);

        // Top colored header strip
        shapeRenderer.setColor(accentBorder.r, accentBorder.g, accentBorder.b, 0.20f);
        shapeRenderer.rect(cardX, cardY + cardH - 52f, cardW, 52f);

        // Stats sub-box
        shapeRenderer.setColor(0.14f, 0.18f, 0.25f, 0.90f);
        shapeRenderer.rect(cardX + 16f, cardY + 62f, cardW - 32f, 54f);

        // Buttons
        shapeRenderer.setColor(restartHovered ? new Color(0.38f, 0.26f, 0.07f, 0.98f) : new Color(0.24f, 0.18f, 0.06f, 0.95f));
        shapeRenderer.rect(restartBtn.x, restartBtn.y, restartBtn.width, restartBtn.height);

        shapeRenderer.setColor(garageHovered ? GameConfig.COLOR_CARD_BORDER : new Color(0.14f, 0.19f, 0.27f, 0.95f));
        shapeRenderer.rect(garageBtn.x, garageBtn.y, garageBtn.width, garageBtn.height);

        shapeRenderer.setColor(profilesHovered ? GameConfig.COLOR_CARD_BORDER : new Color(0.14f, 0.19f, 0.27f, 0.95f));
        shapeRenderer.rect(profilesBtn.x, profilesBtn.y, profilesBtn.width, profilesBtn.height);

        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(accentBorder);
        shapeRenderer.rect(cardX, cardY, cardW, cardH);

        shapeRenderer.setColor(restartHovered ? GameConfig.COLOR_ACCENT_HOVER : GameConfig.COLOR_ACCENT);
        shapeRenderer.rect(restartBtn.x, restartBtn.y, restartBtn.width, restartBtn.height);

        shapeRenderer.setColor(garageHovered ? GameConfig.COLOR_ACCENT : GameConfig.COLOR_CARD_BORDER);
        shapeRenderer.rect(garageBtn.x, garageBtn.y, garageBtn.width, garageBtn.height);

        shapeRenderer.setColor(profilesHovered ? GameConfig.COLOR_ACCENT : GameConfig.COLOR_CARD_BORDER);
        shapeRenderer.rect(profilesBtn.x, profilesBtn.y, profilesBtn.width, profilesBtn.height);
        shapeRenderer.end();

        Gdx.gl.glDisable(GL20.GL_BLEND);

        // Card Typography
        batch.setProjectionMatrix(hudMatrix);
        batch.begin();
        float oldScaleX = font.getData().scaleX;
        float oldScaleY = font.getData().scaleY;
        float fontFactor = 15f / Math.max(12f, font.getCapHeight());

        String title = (reason == GameOverReason.DRIVER_DOWN) ? "DRIVER DOWN!" : "OUT OF FUEL!";
        String subtitle = (reason == GameOverReason.DRIVER_DOWN)
                ? "Watch your head on steep landings!"
                : "Grab red fuel cans along the trail!";

        font.getData().setScale(1.45f * fontFactor);
        font.setColor(accentBorder);
        layout.setText(font, title);
        font.draw(batch, title, cardX + (cardW - layout.width) * 0.5f, cardY + cardH - 12f);

        font.getData().setScale(0.82f * fontFactor);
        font.setColor(GameConfig.COLOR_TEXT_PRIMARY);
        layout.setText(font, subtitle);
        font.draw(batch, subtitle, cardX + (cardW - layout.width) * 0.5f, cardY + cardH - 38f);

        // 3 Stat Columns
        float statsYTitle = cardY + 105f;
        float statsYValue = cardY + 84f;
        drawStatColumn(cardX + 82f, statsYTitle, statsYValue, fontFactor,
                "DISTANCE", runDistanceMeters + " m", Color.WHITE);
        drawStatColumn(cardX + cardW * 0.5f, statsYTitle, statsYValue, fontFactor,
                isNewBest ? "NEW BEST!" : "BEST", bestDistanceMeters + " m",
                isNewBest ? GameConfig.COLOR_ACCENT_HOVER : GameConfig.COLOR_ACCENT);
        drawStatColumn(cardX + cardW - 82f, statsYTitle, statsYValue, fontFactor,
                "COINS", "+" + coinsEarnedThisRun, new Color(1f, 0.85f, 0.25f, 1f));

        // Button labels
        font.getData().setScale(0.86f * fontFactor);
        font.setColor(restartHovered ? Color.WHITE : GameConfig.COLOR_ACCENT);
        drawCenteredInRect("RESTART [R]", restartBtn);

        font.setColor(garageHovered ? GameConfig.COLOR_ACCENT : GameConfig.COLOR_TEXT_PRIMARY);
        drawCenteredInRect("GARAGE [G]", garageBtn);

        font.setColor(profilesHovered ? GameConfig.COLOR_ACCENT : GameConfig.COLOR_TEXT_MUTED);
        drawCenteredInRect("MENU [ESC]", profilesBtn);

        font.getData().setScale(oldScaleX, oldScaleY);
        font.setColor(Color.WHITE);
        batch.end();

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            if (restartHovered) {
                return GameOverAction.RESTART;
            }
            if (garageHovered) {
                return GameOverAction.GARAGE;
            }
            if (profilesHovered) {
                return GameOverAction.PROFILES;
            }
        }
        return GameOverAction.NONE;
    }

    private void drawStatColumn(
            float cx,
            float labelY,
            float valueY,
            float fontFactor,
            String label,
            String value,
            Color valueColor) {
        font.getData().setScale(0.72f * fontFactor);
        font.setColor(GameConfig.COLOR_TEXT_MUTED);
        layout.setText(font, label);
        font.draw(batch, label, cx - layout.width * 0.5f, labelY);

        font.getData().setScale(1.02f * fontFactor);
        font.setColor(valueColor);
        layout.setText(font, value);
        font.draw(batch, value, cx - layout.width * 0.5f, valueY);
    }

    private void drawCenteredInRect(String text, Rectangle rect) {
        layout.setText(font, text);
        font.draw(batch, text,
                rect.x + (rect.width - layout.width) * 0.5f,
                rect.y + (rect.height + layout.height) * 0.5f);
    }
}
