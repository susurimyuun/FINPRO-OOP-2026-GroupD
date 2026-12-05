package com.groupd.frontend.ui;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public interface HudSkin {

    void drawTopPanel(
        SpriteBatch batch,
        Texture pixel
    );

    void drawBottomPanel(
        SpriteBatch batch,
        Texture pixel
    );

    void drawHealthBar(
        SpriteBatch batch,
        Texture pixel,
        Texture fallbackHeart,
        float hpRatio,
        float x,
        float y,
        float width,
        float height
    );

    void drawAmmoFrame(
        SpriteBatch batch,
        Texture pixel,
        float x,
        float y,
        float width,
        float height
    );

    void drawGun(
        SpriteBatch batch,
        boolean specialWeapon,
        float x,
        float y,
        float width,
        float height
    );

    Texture getCrosshair(Texture fallback);
}
