package com.groupd.frontend.screen.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.core.AssetLoader;

/**
 * Overlay shown when Player HP reaches 0.
 */
public class GameOverOverlay {
    private static final Color RESTART_COLOR = new Color(0.75f, 0.18f, 0.20f, 1f);
    private static final Color MENU_COLOR = new Color(0.22f, 0.24f, 0.32f, 1f);

    private final UiButton restartButton;
    private final UiButton menuButton;
    private final GlyphLayout layout;

    public GameOverOverlay() {
        float btnW = 340f;
        float btnH = 58f;
        float centerX = (GameConfig.WORLD_WIDTH - btnW) * 0.5f;
        this.restartButton = new UiButton(centerX, 270f, btnW, btnH, "RESTART STAGE", RESTART_COLOR);
        this.menuButton = new UiButton(centerX, 192f, btnW, btnH, "MAIN MENU", MENU_COLOR);
        this.layout = new GlyphLayout();
    }

    public boolean isRestartClicked(float worldX, float worldY) {
        return restartButton.contains(worldX, worldY);
    }

    public boolean isMenuClicked(float worldX, float worldY) {
        return menuButton.contains(worldX, worldY);
    }

    public void render(SpriteBatch batch, int stageNumber, float mouseX, float mouseY) {
        AssetLoader assets = AssetLoader.getInstance();
        Texture pixel = assets.getWhitePixel();
        BitmapFont titleFont = assets.getTitleFont();
        BitmapFont headingFont = assets.getHeadingFont();
        BitmapFont bodyFont = assets.getBodyFont();
        BitmapFont smallFont = assets.getSmallFont();

        batch.setColor(0.08f, 0.01f, 0.02f, 0.82f);
        batch.draw(pixel, 0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);

        float panelW = 580f;
        float panelH = 380f;
        float panelX = (GameConfig.WORLD_WIDTH - panelW) * 0.5f;
        float panelY = 155f;
        batch.setColor(0.11f, 0.06f, 0.08f, 0.96f);
        batch.draw(pixel, panelX, panelY, panelW, panelH);
        batch.setColor(0.85f, 0.20f, 0.22f, 0.9f);
        batch.draw(pixel, panelX, panelY, panelW, 3f);
        batch.draw(pixel, panelX, panelY + panelH - 3f, panelW, 3f);
        batch.draw(pixel, panelX, panelY, 3f, panelH);
        batch.draw(pixel, panelX + panelW - 3f, panelY, 3f, panelH);
        batch.setColor(Color.WHITE);

        String title = "GAME OVER";
        titleFont.setColor(0.98f, 0.24f, 0.24f, 1f);
        layout.setText(titleFont, title);
        titleFont.draw(batch, title, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 495f);
        titleFont.setColor(Color.WHITE);

        String subtitle = "You were defeated on Stage " + stageNumber + ". Restart Stage " + stageNumber + "?";
        bodyFont.setColor(0.92f, 0.88f, 0.88f, 1f);
        layout.setText(bodyFont, subtitle);
        bodyFont.draw(batch, subtitle, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 405f);
        bodyFont.setColor(Color.WHITE);

        restartButton.setLabel("RESTART STAGE " + stageNumber);
        restartButton.updateHover(mouseX, mouseY);
        restartButton.render(batch, pixel, headingFont);

        menuButton.updateHover(mouseX, mouseY);
        menuButton.render(batch, pixel, headingFont);

        smallFont.setColor(0.74f, 0.76f, 0.82f, 1f);
        String hint = "Tip: Press [ENTER] or [SPACE] to restart immediately";
        layout.setText(smallFont, hint);
        smallFont.draw(batch, hint, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 178f);
        smallFont.setColor(Color.WHITE);
    }
}
