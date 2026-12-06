package com.groupd.frontend.systems;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;

import java.util.HashSet;
import java.util.Set;

public final class GameAssets {

    private static GameAssets instance;

    private final AssetManager manager = new AssetManager();
    private final Set<String> queued = new HashSet<>();

    private final Texture whitePixel;

    private GameAssets() {
        Pixmap pixmap = new Pixmap(
            1, 1, Pixmap.Format.RGBA8888
        );

        pixmap.setColor(1, 1, 1, 1);
        pixmap.fill();

        whitePixel = new Texture(pixmap);
        pixmap.dispose();
    }

    // SINGLETON PATTERN
    public static synchronized GameAssets getInstance() {
        if (instance == null) {
            instance = new GameAssets();
        }
        return instance;
    }

    // =========================================
    // NEW KLIWON MAIN MENU ASSETS
    // =========================================

    public void queueMainMenu() {

        queueTexture("ui/menu/bg.png");
        queueTexture("ui/menu/logo.png");
        queueTexture("ui/menu/file.png");

        queueTexture("ui/menu/play.png");
        queueTexture("ui/menu/exit.png");

        queueTexture("ui/menu/portrait.png");
        queueTexture("ui/menu/ghost.png");
        queueTexture("ui/menu/mystery.png");

        queueSound("ui/sfx/menu_hover.wav");
        queueSound("ui/sfx/menu_click.wav");
    }

    // Compatibility with the older loading screen
    public void queueMenuAssets() {

        queueMainMenu();

        queueTexture("ui/menu/bg_far.png");
        queueTexture("ui/menu/bg_mid.png");
        queueTexture("ui/menu/bg_front.png");

        queueTexture("ui/menu/kliwon_logo.png");
        queueTexture("ui/menu/play_button.png");
        queueTexture("ui/menu/exit_button.png");
        queueTexture("ui/menu/exorcist_poster.png");

        queueTexture("ui/menu/background_test.jpg");
    }

    // Compatibility with the HUD preview
    public void queueUiAssets() {

        queueMenuAssets();

        String[] hudFiles = {
            "heart.png",
            "hp_frame.png",
            "hp_fill.png",
            "crosshair.png",
            "top_panel.png",
            "bottom_panel.png",
            "ammo_frame.png"
        };

        for (String name : hudFiles) {
            queueTexture("ui/hud/" + name);
        }

        queueTexture(
            "sprites/weapons/exorcist_pistol.png"
        );

        queueTexture(
            "sprites/weapons/sacred_revolver.png"
        );
    }

    // =========================================
    // ASSET LOADING HELPERS
    // =========================================

    private void queueTexture(String path) {

        if (queued.contains(path)) return;

        if (!Gdx.files.internal(path).exists()) return;

        manager.load(path, Texture.class);
        queued.add(path);
    }

    private void queueSound(String path) {

        if (queued.contains(path)) return;

        if (!Gdx.files.internal(path).exists()) return;

        manager.load(path, Sound.class);
        queued.add(path);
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

    // Shared textures — Flyweight-style reuse
    public Texture getOptionalTexture(String path) {

        if (manager.isLoaded(path, Texture.class)) {
            return manager.get(path, Texture.class);
        }

        return null;
    }

    public Sound getOptionalSound(String path) {

        if (manager.isLoaded(path, Sound.class)) {
            return manager.get(path, Sound.class);
        }

        return null;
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

    public Texture getWhitePixel() {
        return whitePixel;
    }

    public void playMenuSound(String path) {

        Sound sound = getOptionalSound(path);

        if (sound != null) {
            sound.play(0.35f);
        }
    }

    public void dispose() {

        manager.dispose();
        whitePixel.dispose();

        instance = null;
    }
}
