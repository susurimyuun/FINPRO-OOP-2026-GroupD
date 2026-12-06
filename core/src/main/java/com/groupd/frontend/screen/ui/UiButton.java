package com.groupd.frontend.screen.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

/**
 * Reusable zero-allocation UI button shared across MainMenuScreen, PauseOverlay,
 * GameOverOverlay, and VictoryScreen.
 */
public class UiButton {
    private static final Color DISABLED_TEXT = new Color(0.65f, 0.67f, 0.72f, 0.8f);

    private final Rectangle bounds;
    private final Color baseColor;
    private final GlyphLayout layout;
    private String label;
    private boolean enabled;
    private boolean hovered;

    public UiButton(float x, float y, float width, float height, String label, Color baseColor) {
        this.bounds = new Rectangle(x, y, width, height);
        this.baseColor = new Color(baseColor);
        this.layout = new GlyphLayout();
        this.label = label;
        this.enabled = true;
        this.hovered = false;
    }

    public void setLabel(String label) { this.label = label; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public void setBaseColor(Color color) { this.baseColor.set(color); }

    public boolean updateHover(float worldX, float worldY) {
        hovered = bounds.contains(worldX, worldY);
        return hovered;
    }

    public boolean contains(float worldX, float worldY) {
        return bounds.contains(worldX, worldY);
    }

    public void render(SpriteBatch batch, Texture whitePixel, BitmapFont font) {
        if (enabled && hovered) {
            batch.setColor(
                    Math.min(1f, baseColor.r + 0.14f),
                    Math.min(1f, baseColor.g + 0.14f),
                    Math.min(1f, baseColor.b + 0.14f),
                    1f);
        } else {
            batch.setColor(baseColor);
        }
        batch.draw(whitePixel, bounds.x, bounds.y, bounds.width, bounds.height);

        float borderAlpha = enabled ? (hovered ? 0.95f : 0.45f) : 0.22f;
        float thickness = (enabled && hovered) ? 3f : 2f;
        batch.setColor(1f, 1f, 1f, borderAlpha);
        batch.draw(whitePixel, bounds.x, bounds.y, bounds.width, thickness);
        batch.draw(whitePixel, bounds.x, bounds.y + bounds.height - thickness, bounds.width, thickness);
        batch.draw(whitePixel, bounds.x, bounds.y, thickness, bounds.height);
        batch.draw(whitePixel, bounds.x + bounds.width - thickness, bounds.y, thickness, bounds.height);
        batch.setColor(Color.WHITE);

        font.setColor(enabled ? Color.WHITE : DISABLED_TEXT);
        layout.setText(font, label);
        float originalScaleX = font.getData().scaleX;
        float originalScaleY = font.getData().scaleY;
        if (layout.width > bounds.width - 28f) {
            float factor = (bounds.width - 28f) / layout.width;
            font.getData().setScale(originalScaleX * factor, originalScaleY * factor);
            layout.setText(font, label);
        }
        font.draw(batch, label, bounds.x + (bounds.width - layout.width) * 0.5f,
                bounds.y + (bounds.height + layout.height) * 0.5f);
        font.getData().setScale(originalScaleX, originalScaleY);
        font.setColor(Color.WHITE);
    }
}
