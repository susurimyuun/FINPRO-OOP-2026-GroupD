package com.groupd.frontend.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.groupd.frontend.screens.ui.KliwonHudRenderer;
import com.groupd.frontend.systems.GameAssets;

public class HudPreviewScreen extends ScreenAdapter {

    private final FitViewport viewport =
        new FitViewport(1280f, 720f);

    private final Vector2 mouse = new Vector2();

    private SpriteBatch batch;
    private BitmapFont debugFont;
    private KliwonHudRenderer hud;

    // Simulated gameplay data
    private int hp = 75;
    private int ammo = 10;
    private int maxAmmo = 15;
    private boolean special = false;

    private KliwonHudRenderer.Part selected =
        KliwonHudRenderer.Part.HEALTH;

    @Override
    public void show() {

        // Load optional HUD artwork
        GameAssets assets = GameAssets.getInstance();
        assets.queueUiAssets();
        assets.finishLoading();

        batch = new SpriteBatch();
        debugFont = new BitmapFont();
        debugFont.getData().setScale(1.15f);

        hud = new KliwonHudRenderer();

        viewport.update(
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight(),
            true
        );
    }

    private void handleInput(float delta) {

        // Select which HUD element to move
        if (Gdx.input.isKeyJustPressed(
            Input.Keys.NUM_1)) {
            selected = KliwonHudRenderer.Part.HEALTH;
        }

        if (Gdx.input.isKeyJustPressed(
            Input.Keys.NUM_2)) {
            selected = KliwonHudRenderer.Part.AMMO;
        }

        if (Gdx.input.isKeyJustPressed(
            Input.Keys.NUM_3)) {
            selected = KliwonHudRenderer.Part.GUN;
        }

        float speed = 120f;

        if (Gdx.input.isKeyPressed(
            Input.Keys.SHIFT_LEFT)) {
            speed = 320f;
        }

        float dx = 0f;
        float dy = 0f;

        if (Gdx.input.isKeyPressed(
            Input.Keys.LEFT)) {
            dx -= speed * delta;
        }

        if (Gdx.input.isKeyPressed(
            Input.Keys.RIGHT)) {
            dx += speed * delta;
        }

        if (Gdx.input.isKeyPressed(
            Input.Keys.UP)) {
            dy += speed * delta;
        }

        if (Gdx.input.isKeyPressed(
            Input.Keys.DOWN)) {
            dy -= speed * delta;
        }

        hud.move(selected, dx, dy);

        // Simulate taking damage
        if (Gdx.input.isKeyJustPressed(
            Input.Keys.H)) {
            hp = Math.max(0, hp - 10);
        }

        // Simulate healing
        if (Gdx.input.isKeyJustPressed(
            Input.Keys.J)) {
            hp = Math.min(100, hp + 10);
        }

        // Use ammunition
        if (Gdx.input.isKeyJustPressed(
            Input.Keys.A)) {
            ammo = Math.max(0, ammo - 1);
        }

        // Add ammunition
        if (Gdx.input.isKeyJustPressed(
            Input.Keys.D)) {
            ammo = Math.min(maxAmmo, ammo + 1);
        }

        // Reload
        if (Gdx.input.isKeyJustPressed(
            Input.Keys.R)) {
            ammo = maxAmmo;
        }

        // Switch weapons
        if (Gdx.input.isKeyJustPressed(
            Input.Keys.T)) {
            special = !special;
            maxAmmo = special ? 8 : 15;
            ammo = maxAmmo;
        }

        // Compare visual styles
        if (Gdx.input.isKeyJustPressed(
            Input.Keys.C)) {
            hud.toggleSkin();
        }

        // Print the current position in IntelliJ
        if (Gdx.input.isKeyJustPressed(
            Input.Keys.ENTER)) {
            Gdx.app.log(
                "HUD POSITION",
                hud.getPosition(selected)
            );
        }

        if (Gdx.input.isKeyJustPressed(
            Input.Keys.ESCAPE)) {
            Gdx.app.exit();
        }
    }

    @Override
    public void render(float delta) {
        float dt = Math.min(delta, 0.05f);

        handleInput(dt);

        ScreenUtils.clear(
            0.05f, 0.05f, 0.08f, 1f
        );

        viewport.apply();

        batch.setProjectionMatrix(
            viewport.getCamera().combined
        );

        Texture pixel = GameAssets.getInstance()
            .getWhitePixel();

        // Convert mouse position to world coordinates
        mouse.set(
            Gdx.input.getX(),
            Gdx.input.getY()
        );
        viewport.unproject(mouse);

        batch.begin();

        // Temporary gameplay background
        batch.setColor(0.08f, 0.10f, 0.15f, 1f);
        batch.draw(pixel, 0f, 350f, 1280f, 370f);

        batch.setColor(0.13f, 0.12f, 0.13f, 1f);
        batch.draw(pixel, 0f, 0f, 1280f, 350f);

        batch.setColor(Color.WHITE);

        hud.render(
            batch,
            hp,
            100,
            ammo,
            maxAmmo,
            special,
            1250,
            mouse.x,
            mouse.y
        );

        // Preview-only instructions
        debugFont.setColor(Color.LIGHT_GRAY);

        debugFont.draw(
            batch,
            "HUD LAYOUT PREVIEW",
            450f, 615f
        );

        debugFont.draw(
            batch,
            "[1] HP   [2] AMMO   [3] GUN"
                + "   |   ARROWS: MOVE",
            290f, 580f
        );

        debugFont.draw(
            batch,
            "[H] DAMAGE   [J] HEAL"
                + "   [A/D] AMMO   [R] RELOAD",
            275f, 550f
        );

        debugFont.draw(
            batch,
            "[T] SWITCH GUN   [C] CHANGE SKIN"
                + "   [ENTER] LOG POSITION",
            265f, 520f
        );

        debugFont.draw(
            batch,
            "SELECTED: " + hud.getPosition(selected),
            400f, 480f
        );

        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        if (hud != null) hud.dispose();
        if (debugFont != null) debugFont.dispose();
        if (batch != null) batch.dispose();
    }
}
