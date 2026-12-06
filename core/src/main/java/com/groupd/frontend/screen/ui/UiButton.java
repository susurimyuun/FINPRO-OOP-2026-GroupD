package com.groupd.frontend.screen.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.groupd.frontend.core.AssetLoader;

/**
 * Reusable zero-allocation UI button rendered as an organic torn-paper strip
 * ({@code ui/hud/label_paper.png}) with soft drop shadow and hover lift, with
 * clean fallback to {@code whitePixel} if the paper asset is unavailable.
 */
public class UiButton {
    private static final Color ENABLED_LIGHT_TEXT = new Color(0.92f, 0.87f, 0.80f, 1f);
    private static final Color ENABLED_DARK_TEXT = new Color(0.102f, 0.098f, 0.090f, 1f);
    private static final Color DISABLED_TEXT = new Color(0.42f, 0.36f, 0.30f, 0.78f);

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
        Texture paperTex = AssetLoader.getInstance().getHudLabelPaper();
        boolean activeHover = enabled && hovered;
        float liftY = activeHover ? 2f : 0f;

        if (paperTex != null) {
            float shadowOffX = activeHover ? 5f : 3f;
            float shadowOffY = activeHover ? -6f : -4f;
            float shadowAlpha = enabled ? (activeHover ? 0.44f : 0.32f) : 0.16f;
            batch.setColor(0f, 0f, 0f, shadowAlpha);
            batch.draw(paperTex, bounds.x + shadowOffX, bounds.y + shadowOffY, bounds.width, bounds.height);

            if (activeHover) {
                batch.setColor(
                        Math.min(1f, baseColor.r + 0.08f),
                        Math.min(1f, baseColor.g + 0.07f),
                        Math.min(1f, baseColor.b + 0.06f),
                        Math.min(1f, baseColor.a));
            } else if (!enabled) {
                batch.setColor(baseColor.r, baseColor.g, baseColor.b, baseColor.a * 0.62f);
            } else {
                batch.setColor(baseColor);
            }
            batch.draw(paperTex, bounds.x, bounds.y + liftY, bounds.width, bounds.height);
            batch.setColor(Color.WHITE);
        } else {
            if (activeHover) {
                batch.setColor(
                        Math.min(1f, baseColor.r + 0.12f),
                        Math.min(1f, baseColor.g + 0.12f),
                        Math.min(1f, baseColor.b + 0.12f),
                        1f);
            } else {
                batch.setColor(baseColor);
            }
            batch.draw(whitePixel, bounds.x, bounds.y + liftY, bounds.width, bounds.height);
            batch.setColor(Color.WHITE);
        }

        float luma = 0.299f * baseColor.r + 0.587f * baseColor.g + 0.114f * baseColor.b;
        Color textCol = !enabled ? DISABLED_TEXT : (luma > 0.62f ? ENABLED_DARK_TEXT : ENABLED_LIGHT_TEXT);
        font.setColor(textCol);

        layout.setText(font, label);
        float originalScaleX = font.getData().scaleX;
        float originalScaleY = font.getData().scaleY;
        float maxW = Math.max(40f, bounds.width - 64f);
        if (layout.width > maxW && layout.width > 0f) {
            float factor = maxW / layout.width;
            font.getData().setScale(originalScaleX * factor, originalScaleY * factor);
            layout.setText(font, label);
        }
        font.draw(batch, label, bounds.x + (bounds.width - layout.width) * 0.5f,
                bounds.y + liftY + (bounds.height + layout.height) * 0.5f);
        font.getData().setScale(originalScaleX, originalScaleY);
        font.setColor(Color.WHITE);
    }
}
