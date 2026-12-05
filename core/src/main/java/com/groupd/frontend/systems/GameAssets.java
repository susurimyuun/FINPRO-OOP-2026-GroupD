
package com.groupd.frontend.systems;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;

public final class GameAssets {

    private static GameAssets instance;

    private final AssetManager manager;
    private final Texture whitePixel;
    private boolean queued = false;

    private GameAssets() {
        manager = new AssetManager();


        Pixmap pixmap = new Pixmap(
            1, 1, Pixmap.Format.RGBA8888
        );
        pixmap.setColor(1f, 1f, 1f, 1f);
        pixmap.fill();

        whitePixel = new Texture(pixmap);
        pixmap.dispose();
    }


    public static synchronized GameAssets getInstance() {
        if (instance == null) {
            instance = new GameAssets();
        }
        return instance;
    }


    public void queueUiAssets() {
        if (queued) return;

        String[] textures = {
            // Main menu
            "ui/menu/bg_far.png",
            "ui/menu/bg_mid.png",
            "ui/menu/bg_front.png",
            "ui/menu/background_test.jpg",
            "ui/menu/kliwon_logo.png",
            "ui/menu/exorcist_poster.png",
            "ui/menu/poster_shadow.png",
            "ui/menu/play_button.png",
            "ui/menu/exit_button.png",

            // HUD
            "ui/hud/top_panel.png",
            "ui/hud/bottom_panel.png",
            "ui/hud/hp_frame.png",
            "ui/hud/ammo_frame.png",
            "ui/hud/heart.png",
            "ui/hud/crosshair.png",

            // Gunz
            "sprites/weapons/exorcist_pistol.png",
            "sprites/weapons/sacred_revolver.png"
        };

        for (String path : textures) {
            queueTexture(path);
        }

        queueSound("ui/sfx/menu_hover.wav");
        queueSound("ui/sfx/menu_click.wav");

        queued = true;
    }

    // Compatibility with our previous LoadingScreen
    public void queueMenuAssets() {
        queueUiAssets();
    }

    private void queueTexture(String path) {
        if (Gdx.files.internal(path).exists()) {
            manager.load(path, Texture.class);
        } else {
            Gdx.app.log(
                "GameAssets",
                "Optional texture missing: " + path
            );
        }
    }

    private void queueSound(String path) {
        if (Gdx.files.internal(path).exists()) {
            manager.load(path, Sound.class);
        }
    }


    public boolean update() {
        return manager.update();
    }

    public float getProgress() {
        return manager.getProgress();
    }


    public void finishLoading() {
        manager.finishLoading();
    }


    public Texture getOptionalTexture(String path) {
        if (manager.isLoaded(path, Texture.class)) {
            return manager.get(path, Texture.class);
        }
        return null;
    }

    public Texture getTexture(String path) {
        return manager.get(path, Texture.class);
    }

    public Texture getFirstAvailable(String... paths) {
        for (String path : paths) {
            Texture texture = getOptionalTexture(path);
            if (texture != null) {
                return texture;
            }
        }
        return null;
    }

    public Sound getOptionalSound(String path) {
        if (manager.isLoaded(path, Sound.class)) {
            return manager.get(path, Sound.class);
        }
        return null;
    }

    public void playMenuSound(String path) {
        Sound sound = getOptionalSound(path);
        if (sound != null) {
            sound.play(0.35f);
        }
    }

    public Texture getWhitePixel() {
        return whitePixel;
    }

    public void dispose() {
        manager.dispose();
        whitePixel.dispose();
        instance = null;
    }
}
