
package com.groupd.frontend.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.groupd.frontend.ui.KliwonGameplayHud;

public class GameplayArtPreviewScreen extends ScreenAdapter {

    private static final float WIDTH = 1280f;
    private static final float HEIGHT = 720f;

    private FitViewport viewport;
    private SpriteBatch batch;
    private Texture background;
    private Texture kuyang;
    private Texture kuntilanak;
    private Texture pocong;
    private Texture genderuwo;
    private KliwonGameplayHud hud;

    private final Vector3 pointer = new Vector3();

    private float hp = 75f;
    private final float maxHp = 100f;

    private int stage = 1;
    private int ghostsLeft = 7;
    private int score = 1250;
    private int ammo = 10;

    private final int maxAmmo = 15;

    private boolean paused;
    private boolean leaderboard;

    @Override
    public void show() {
        if (batch != null) return;

        viewport = new FitViewport(WIDTH, HEIGHT);
        viewport.update(
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight(),
            true
        );

        batch = new SpriteBatch();

        background = new Texture(
            Gdx.files.internal(
                "sprites/backdrops/gameplay_bg.png"
            )
        );

        background.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        hud = new KliwonGameplayHud();

        kuyang = optionalEnemy("kuyang.png");
        kuntilanak = optionalEnemy("kuntilanak.png");
        pocong = optionalEnemy("pocong.png");
        genderuwo = optionalEnemy("genderuwo.png");
    }

    private Texture optionalEnemy(String filename) {
        String path = "sprites/enemies/" + filename;

        if (!Gdx.files.internal(path).exists()) {
            return null;
        }

        Texture texture = new Texture(
            Gdx.files.internal(path)
        );

        texture.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        return texture;
    }

    @Override
    public void render(float delta) {

        if (Gdx.input.isKeyJustPressed(Input.Keys.H)) {
            hp = MathUtils.clamp(
                hp - 15f, 0f, maxHp
            );
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.J)) {
            hp = MathUtils.clamp(
                hp + 15f, 0f, maxHp
            );
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.TAB)) {
            leaderboard = !leaderboard;
            paused = false;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            paused = !paused;
            leaderboard = false;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.S)) {
            score += 100;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.G)) {
            ghostsLeft = Math.max(
                0, ghostsLeft - 1
            );
        }

        Gdx.gl.glClearColor(
            0.04f, 0.04f, 0.05f, 1f
        );

        Gdx.gl.glClear(
            com.badlogic.gdx.graphics.GL20.GL_COLOR_BUFFER_BIT
        );

        viewport.apply();

        batch.setProjectionMatrix(
            viewport.getCamera().combined
        );

        pointer.set(
            Gdx.input.getX(),
            Gdx.input.getY(),
            0f
        );

        viewport.unproject(pointer);

        batch.begin();
        batch.setColor(Color.WHITE);

        batch.draw(
            background,
            0f, 0f,
            WIDTH, HEIGHT
        );

        if (kuyang != null) {
            batch.draw(
                kuyang,
                220f, 350f,
                160f, 160f
            );
        }

        if (kuntilanak != null) {
            batch.draw(
                kuntilanak,
                920f, 305f,
                180f, 230f
            );
        }

        if (pocong != null) {
            batch.draw(
                pocong,
                520f, 215f,
                115f, 160f
            );
        }

        if (genderuwo != null) {
            batch.draw(
                genderuwo,
                705f, 225f,
                160f, 205f
            );
        }

        hud.drawHud(
            batch,
            stage,
            ghostsLeft,
            score,
            hp,
            maxHp,
            ammo,
            maxAmmo
        );

        // TODO (TEAMMATE - GUN): Replace the weapon panel placeholder with final gun art.
        // TODO (TEAMMATE - BULLETS): Replace the ammo placeholder with final bullet sprites.
        // TODO (TEAMMATE - CROSSHAIR): Replace the test crosshair with the gameplay crosshair.

        hud.drawPlaceholderCrosshair(
            batch,
            pointer.x,
            pointer.y
        );

        if (leaderboard) {
            hud.drawBoard(
                batch, true, "UNKNOWN"
            );
        } else if (paused) {
            hud.drawBoard(
                batch, false, "UNKNOWN"
            );
        }

        batch.end();
    }

    @Override
    public void resize(int width, int height) {
        if (viewport != null) {
            viewport.update(
                width, height, true
            );
        }
    }

    @Override
    public void dispose() {
        if (background != null) background.dispose();
        if (kuyang != null) kuyang.dispose();
        if (kuntilanak != null) kuntilanak.dispose();
        if (pocong != null) pocong.dispose();
        if (genderuwo != null) genderuwo.dispose();
        if (hud != null) hud.dispose();
        if (batch != null) batch.dispose();

        background = null;
        kuyang = null;
        kuntilanak = null;
        pocong = null;
        genderuwo = null;
        hud = null;
        batch = null;
    }
}
