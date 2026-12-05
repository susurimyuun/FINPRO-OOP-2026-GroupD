package com.groupd.frontend.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.groupd.frontend.Main;

public class LoadingScreen extends ScreenAdapter {

    private final Main game;
    private SpriteBatch batch;
    private BitmapFont font;
    private float timer = 0f;

    public LoadingScreen(Main game) {
        this.game = game;
    }

    @Override
    public void show() {
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(2f);
    }

    @Override
    public void render(float delta) {
        timer += delta;

        ScreenUtils.clear(0.02f, 0.02f, 0.03f, 1f);

        float alpha = 0.6f
            + 0.4f * (float) Math.sin(timer * 3f);

        font.setColor(1f, 1f, 1f, alpha);

        batch.begin();
        font.draw(batch, "... LOADING ...", 360, 260);
        batch.end();

        if (timer >= 2f) {
            game.setScreen(new MainMenuScreen());
            dispose();
        }

        // TODO: Replace timer transition with actual
        // GameAssets loading completion check.
        // TODO: Add horror loading artwork.
    }

    @Override
    public void dispose() {
        if (batch != null) batch.dispose();
        if (font != null) font.dispose();
    }
}
