package com.groupd.frontend.screen.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.groupd.frontend.config.GameConfig;

/**
 * Factory creating gameplay {@link HudSkin} strategies:
 * - {@link Style#KLIWON}: analog-horror crimson/charcoal panels with animated
 *   delayed-drain damage trail on the player's health bar.
 * - {@link Style#CLASSIC}: dark slate panels with direct HP fill.
 */
public final class HudSkinFactory {
    public enum Style {
        KLIWON,
        CLASSIC
    }

    private HudSkinFactory() {
        // Factory utility
    }

    public static HudSkin create(Style style) {
        if (style == Style.CLASSIC) {
            return new ClassicSkin();
        }
        return new KliwonSkin();
    }

    private static final class KliwonSkin implements HudSkin {
        private float delayedHpRatio = 1f;
        private boolean hpInitialized = false;

        @Override
        public void update(float delta, float currentHpRatio) {
            float ratio = MathUtils.clamp(currentHpRatio, 0f, 1f);
            if (!hpInitialized) {
                delayedHpRatio = ratio;
                hpInitialized = true;
                return;
            }
            if (ratio >= delayedHpRatio) {
                delayedHpRatio = ratio;
            } else {
                delayedHpRatio = MathUtils.lerp(delayedHpRatio, ratio, Math.min(1f, delta * 4.2f));
            }
        }

        @Override
        public void reset() {
            delayedHpRatio = 1f;
            hpInitialized = false;
        }

        @Override
        public void drawTopPanel(SpriteBatch batch, Texture pixel) {
            // Open floating HUD: torn paper labels & painted HP float directly over the haunted backdrop
        }

        @Override
        public void drawBottomPanel(SpriteBatch batch, Texture pixel) {
            // Open floating HUD: stitched parchment weapon & ammo panels float directly in the bottom corners
        }

        @Override
        public void drawHealthBar(
                SpriteBatch batch,
                Texture pixel,
                Texture heartTex,
                float hpRatio,
                float x,
                float y,
                float width,
                float height) {
            float ratio = MathUtils.clamp(hpRatio, 0f, 1f);
            if (!hpInitialized) {
                delayedHpRatio = ratio;
                hpInitialized = true;
            }

            if (heartTex != null) {
                batch.setColor(Color.WHITE);
                batch.draw(heartTex, x - 36f, y - 3f, 28f, 28f);
            }

            batch.setColor(KliwonTheme.HP_BG);
            batch.draw(pixel, x, y, width, height);

            float innerX = x + 2f;
            float innerY = y + 2f;
            float innerW = Math.max(0f, width - 4f);
            float innerH = Math.max(0f, height - 4f);

            // Delayed-drain amber trail behind actual HP for crisp hit feedback
            if (delayedHpRatio > ratio + 0.002f) {
                batch.setColor(KliwonTheme.HP_DELAYED_DRAIN);
                batch.draw(pixel, innerX, innerY, innerW * delayedHpRatio, innerH);
            }

            batch.setColor(KliwonTheme.hpColor(ratio));
            batch.draw(pixel, innerX, innerY, innerW * ratio, innerH);

            batch.setColor(KliwonTheme.BORDER);
            batch.draw(pixel, x, y, width, 1.5f);
            batch.draw(pixel, x, y + height - 1.5f, width, 1.5f);
            batch.draw(pixel, x, y, 1.5f, height);
            batch.draw(pixel, x + width - 1.5f, y, 1.5f, height);
            batch.setColor(Color.WHITE);
        }
    }

    private static final class ClassicSkin implements HudSkin {
        private static final Color CLASSIC_TOP_BG = new Color(0.04f, 0.05f, 0.09f, 0.85f);
        private static final Color CLASSIC_BOT_BG = new Color(0.04f, 0.05f, 0.09f, 0.88f);
        private static final Color CLASSIC_RULE = new Color(0.32f, 0.36f, 0.48f, 0.70f);

        @Override
        public void update(float delta, float currentHpRatio) {
            // Direct fill without trail
        }

        @Override
        public void reset() {
            // Stateless
        }

        @Override
        public void drawTopPanel(SpriteBatch batch, Texture pixel) {
            batch.setColor(CLASSIC_TOP_BG);
            batch.draw(pixel, 0f, 664f, GameConfig.WORLD_WIDTH, 56f);
            batch.setColor(CLASSIC_RULE);
            batch.draw(pixel, 0f, 663f, GameConfig.WORLD_WIDTH, 2f);
            batch.setColor(Color.WHITE);
        }

        @Override
        public void drawBottomPanel(SpriteBatch batch, Texture pixel) {
            batch.setColor(CLASSIC_BOT_BG);
            batch.draw(pixel, 0f, 0f, GameConfig.WORLD_WIDTH, 48f);
            batch.setColor(CLASSIC_RULE);
            batch.draw(pixel, 0f, 47f, GameConfig.WORLD_WIDTH, 2f);
            batch.setColor(Color.WHITE);
        }

        @Override
        public void drawHealthBar(
                SpriteBatch batch,
                Texture pixel,
                Texture heartTex,
                float hpRatio,
                float x,
                float y,
                float width,
                float height) {
            float ratio = MathUtils.clamp(hpRatio, 0f, 1f);
            if (heartTex != null) {
                batch.setColor(Color.WHITE);
                batch.draw(heartTex, x - 36f, y - 3f, 28f, 28f);
            }
            batch.setColor(KliwonTheme.HP_BG);
            batch.draw(pixel, x, y, width, height);
            batch.setColor(KliwonTheme.hpColor(ratio));
            batch.draw(pixel, x + 2f, y + 2f, (width - 4f) * ratio, height - 4f);
            batch.setColor(Color.WHITE);
        }
    }
}
