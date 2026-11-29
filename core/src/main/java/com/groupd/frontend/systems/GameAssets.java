package com.groupd.frontend.systems;

import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.graphics.Texture;

public class GameAssets {

    private static GameAssets instance;
    private final AssetManager manager;
    private boolean menuQueued = false;

    private GameAssets() {
        manager = new AssetManager();
    }

    public static GameAssets getInstance() {
        if (instance == null) {
            instance = new GameAssets();
        }
        return instance;
    }

    public void queueMenuAssets() {
        if (menuQueued) return;

        //menu assets

        menuQueued = true;
    }

    public boolean update() {
        return manager.update();
    }

    public float getProgress() {
        return manager.getProgress();
    }

    public Texture getTexture(String path) {
        return manager.get(path, Texture.class);
    }

    public void dispose() {
        manager.dispose();
    }
}
