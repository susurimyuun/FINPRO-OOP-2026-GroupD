package com.groupd.frontend.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.groupd.frontend.systems.GameAssets;

public final class HudSkinFactory {

    public enum Style {
        KLIWON,
        CLASSIC
    }

    private HudSkinFactory() {
    }

    public static HudSkin create(Style style) {
        if (style == Style.CLASSIC) {
            return new ClassicSkin();
        }
        return new KliwonSkin();
    }

    private static Texture optional(String path) {
        return GameAssets.getInstance()
            .getOptionalTexture(path);
    }

    private static void panel(
        SpriteBatch batch,
        Texture pixel,
        String path,
        float x,
        float y,
        float w,
        float h
    ) {
        Texture art = optional(path);
        batch.setColor(Color.WHITE);

        if (art != null) {
            batch.draw(art, x, y, w, h);
        } else {
            batch.setColor(KliwonTheme.PANEL);
            batch.draw(pixel, x, y, w, h);

            batch.setColor(KliwonTheme.BORDER);
            batch.draw(pixel, x, y, w, 2f);
            batch.draw(pixel, x, y + h - 2f, w, 2f);
        }

        batch.setColor(Color.WHITE);
    }

    private static final class KliwonSkin
        implements HudSkin {

        private float delayedHpRatio = 1f;
        private boolean hpInitialized = false;

        @Override
        public void drawTopPanel(
            SpriteBatch batch,
            Texture pixel
        ) {
            panel(
                batch, pixel,
                "ui/hud/top_panel.png",
                0f, 664f, 1280f, 56f
            );
        }

        @Override
        public void drawBottomPanel(
            SpriteBatch batch,
            Texture pixel
        ) {
            panel(
                batch, pixel,
                "ui/hud/bottom_panel.png",
                0f, 0f, 1280f, 48f
            );
        }

        @Override
        public void drawHealthBar(
            SpriteBatch batch,
            Texture pixel,
            Texture fallbackHeart,
            float hpRatio,
            float x,
            float y,
            float w,
            float h
        ) {
            float ratio = MathUtils.clamp(
                hpRatio, 0f, 1f
            );

            if (!hpInitialized) {
                delayedHpRatio = ratio;
                hpInitialized = true;
            }

            float dt = Math.min(
                Gdx.graphics.getDeltaTime(), 0.05f
            );

            delayedHpRatio = MathUtils.lerp(
                delayedHpRatio,
                ratio,
                Math.min(1f, dt * 4f)
            );

            batch.setColor(0.18f, 0.08f, 0.10f, 1f);
            batch.draw(pixel, x, y, w, h);

            float innerX = x + 2f;
            float innerY = y + 2f;
            float innerW = Math.max(0f, w - 4f);
            float innerH = Math.max(0f, h - 4f);

            batch.setColor(0.89f, 0.43f, 0.25f, 0.8f);
            batch.draw(
                pixel,
                innerX, innerY,
                innerW * delayedHpRatio, innerH
            );

            batch.setColor(KliwonTheme.hpColor(ratio));
            batch.draw(
                pixel,
                innerX, innerY,
                innerW * ratio, innerH
            );

            batch.setColor(Color.WHITE);

            Texture frame = optional(
                "ui/hud/hp_frame.png"
            );

            if (frame != null) {
                batch.draw(
                    frame,
                    x - 5f, y - 5f,
                    w + 10f, h + 10f
                );
            } else {
                batch.setColor(KliwonTheme.BORDER);
                batch.draw(pixel, x, y, w, 2f);
                batch.draw(pixel, x, y + h - 2f, w, 2f);
                batch.draw(pixel, x, y, 2f, h);
                batch.draw(pixel, x + w - 2f, y, 2f, h);
            }

            Texture heart = optional(
                "ui/hud/heart.png"
            );

            if (heart == null) {
                heart = fallbackHeart;
            }

            if (heart != null) {
                batch.setColor(Color.WHITE);
                batch.draw(
                    heart,
                    x - 36f, y - 3f,
                    28f, 28f
                );
            }

            batch.setColor(Color.WHITE);
        }

        @Override
        public void drawAmmoFrame(
            SpriteBatch batch,
            Texture pixel,
            float x,
            float y,
            float w,
            float h
        ) {
            panel(
                batch, pixel,
                "ui/hud/ammo_frame.png",
                x, y, w, h
            );
        }

        @Override
        public void drawGun(
            SpriteBatch batch,
            boolean specialWeapon,
            float x,
            float y,
            float w,
            float h
        ) {
            String path = specialWeapon
                ? "sprites/weapons/sacred_revolver.png"
                : "sprites/weapons/exorcist_pistol.png";

            Texture gun = optional(path);

            if (gun != null) {
                batch.setColor(Color.WHITE);
                batch.draw(gun, x, y, w, h);
            }
        }

        @Override
        public Texture getCrosshair(Texture fallback) {
            Texture custom = optional(
                "ui/hud/crosshair.png"
            );

            return custom != null ? custom : fallback;
        }
    }

    private static final class ClassicSkin
        implements HudSkin {

        @Override
        public void drawTopPanel(
            SpriteBatch batch,
            Texture pixel
        ) {
            batch.setColor(0.04f, 0.05f, 0.09f, 0.85f);
            batch.draw(pixel, 0f, 664f, 1280f, 56f);
            batch.setColor(Color.WHITE);
        }

        @Override
        public void drawBottomPanel(
            SpriteBatch batch,
            Texture pixel
        ) {
            batch.setColor(0.04f, 0.05f, 0.09f, 0.88f);
            batch.draw(pixel, 0f, 0f, 1280f, 48f);
            batch.setColor(Color.WHITE);
        }

        @Override
        public void drawHealthBar(
            SpriteBatch batch,
            Texture pixel,
            Texture fallbackHeart,
            float hpRatio,
            float x,
            float y,
            float w,
            float h
        ) {
            float ratio = MathUtils.clamp(
                hpRatio, 0f, 1f
            );

            batch.setColor(0.18f, 0.07f, 0.09f, 1f);
            batch.draw(pixel, x, y, w, h);

            batch.setColor(KliwonTheme.hpColor(ratio));
            batch.draw(
                pixel,
                x + 2f, y + 2f,
                (w - 4f) * ratio,
                h - 4f
            );

            batch.setColor(Color.WHITE);

            if (fallbackHeart != null) {
                batch.draw(
                    fallbackHeart,
                    x - 36f, y - 3f,
                    28f, 28f
                );
            }
        }

        @Override
        public void drawAmmoFrame(
            SpriteBatch batch,
            Texture pixel,
            float x,
            float y,
            float w,
            float h
        ) {

        }

        @Override
        public void drawGun(
            SpriteBatch batch,
            boolean specialWeapon,
            float x,
            float y,
            float w,
            float h
        ) {

        }

        @Override
        public Texture getCrosshair(Texture fallback) {
            return fallback;
        }
    }
}
