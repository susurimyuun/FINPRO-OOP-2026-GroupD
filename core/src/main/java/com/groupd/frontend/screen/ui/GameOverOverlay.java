package com.groupd.frontend.screen.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.core.AssetLoader;

/**
 * Overlay shown when Player HP reaches 0.
 * Allows restarting the current stage immediately or returning to the Main Menu.
 */
public class GameOverOverlay {
    private final Rectangle restartButton;
    private final Rectangle menuButton;
    private final GlyphLayout layout;

    public GameOverOverlay() {
        float btnW = 320f;
        float btnH = 58f;
        float centerX = (GameConfig.WORLD_WIDTH - btnW) * 0.5f;
        this.restartButton = new Rectangle(centerX, 270f, btnW, btnH);
        this.menuButton = new Rectangle(centerX, 192f, btnW, btnH);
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

        // Dark crimson backdrop
        batch.setColor(0.08f, 0.01f, 0.02f, 0.82f);
        batch.draw(pixel, 0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);

        // Card container
        float panelW = 580f;
        float panelH = 380f;
        float panelX = (GameConfig.WORLD_WIDTH - panelW) * 0.5f;
        float panelY = 155f;
        batch.setColor(0.11f, 0.06f, 0.08f, 0.96f);
        batch.draw(pixel, panelX, panelY, panelW, panelH);
        batch.setColor(0.85f, 0.20f, 0.22f, 0.9f);
        drawBorder(batch, pixel, panelX, panelY, panelW, panelH, 3f);
        batch.setColor(Color.WHITE);

        // Title
        String title = "GAME OVER";
        titleFont.setColor(0.98f, 0.24f, 0.24f, 1f);
        layout.setText(titleFont, title);
        titleFont.draw(batch, title, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 495f);

        String subtitle = "You were defeated on Stage " + stageNumber + ". Restart Stage " + stageNumber + "?";
        bodyFont.setColor(0.92f, 0.88f, 0.88f, 1f);
        layout.setText(bodyFont, subtitle);
        bodyFont.draw(batch, subtitle, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 405f);

        drawButton(batch, pixel, headingFont, restartButton, "RESTART STAGE " + stageNumber,
            restartButton.contains(mouseX, mouseY), new Color(0.75f, 0.18f, 0.20f, 1f));

        drawButton(batch, pixel, headingFont, menuButton, "MAIN MENU",
            menuButton.contains(mouseX, mouseY), new Color(0.22f, 0.24f, 0.32f, 1f));

        bodyFont.setColor(0.72f, 0.72f, 0.76f, 1f);
        String hint = "Tip: Press [ENTER] or [SPACE] to restart immediately";
        layout.setText(bodyFont, hint);
        bodyFont.draw(batch, hint, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 180f);
        bodyFont.setColor(Color.WHITE);
    }

    private void drawButton(
            SpriteBatch batch,
            Texture pixel,
            BitmapFont font,
            Rectangle rect,
            String label,
            boolean hovered,
            Color baseColor) {
        if (hovered) {
            batch.setColor(
                Math.min(1f, baseColor.r + 0.14f),
                Math.min(1f, baseColor.g + 0.14f),
                Math.min(1f, baseColor.b + 0.14f),
                1f
            );
        } else {
            batch.setColor(baseColor);
        }
        batch.draw(pixel, rect.x, rect.y, rect.width, rect.height);
        batch.setColor(1f, 1f, 1f, hovered ? 0.9f : 0.45f);
        drawBorder(batch, pixel, rect.x, rect.y, rect.width, rect.height, 2f);
        batch.setColor(Color.WHITE);

        font.setColor(Color.WHITE);
        layout.setText(font, label);
        font.draw(batch, label, rect.x + (rect.width - layout.width) * 0.5f,
            rect.y + (rect.height + layout.height) * 0.5f);
    }

    private void drawBorder(SpriteBatch batch, Texture pixel, float x, float y, float w, float h, float t) {
        batch.draw(pixel, x, y, w, t);
        batch.draw(pixel, x, y + h - t, w, t);
        batch.draw(pixel, x, y, t, h);
        batch.draw(pixel, x + w - t, y, t, h);
    }
}
