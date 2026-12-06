package com.groupd.frontend.screen.ui;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/**
 * Strategy interface for swappable gameplay HUD chrome skins (e.g., KLIWON
 * horror dossier styling with delayed-drain HP trail vs. Classic minimal HUD).
 */
public interface HudSkin {
    void update(float delta, float currentHpRatio);

    void reset();

    void drawTopPanel(SpriteBatch batch, Texture pixel);

    void drawBottomPanel(SpriteBatch batch, Texture pixel);

    void drawHealthBar(
            SpriteBatch batch,
            Texture pixel,
            Texture heartTex,
            float hpRatio,
            float x,
            float y,
            float width,
            float height);
}
