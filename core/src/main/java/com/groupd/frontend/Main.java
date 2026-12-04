package com.groupd.frontend;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.groupd.frontend.core.AssetLoader;
import com.groupd.frontend.core.AudioManager;
import com.groupd.frontend.network.ScoreBackendClient;
import com.groupd.frontend.observer.GameEventBus;
import com.groupd.frontend.screen.MainMenuScreen;

/**
 * Main LibGDX Application entry point for KLIWAN (Group D OOP Final Project).
 * Manages shared SpriteBatch, AssetLoader lifecycle, and Screen transitions.
 */
public class Main extends Game {
    private SpriteBatch batch;
    private ScoreBackendClient backendClient;
    private AudioManager audioManager;

    @Override
    public void create() {
        this.batch = new SpriteBatch();
        this.backendClient = new ScoreBackendClient();
        AssetLoader.getInstance().load();
        this.audioManager = new AudioManager();
        GameEventBus.getInstance().subscribe(this.audioManager);
        setScreen(new MainMenuScreen(this));
    }

    @Override
    public void setScreen(Screen screen) {
        Screen previous = getScreen();
        super.setScreen(screen);
        if (previous != null && previous != screen) {
            previous.dispose();
        }
    }

    public SpriteBatch getBatch() {
        return batch;
    }

    public ScoreBackendClient getBackendClient() {
        return backendClient;
    }

    @Override
    public void dispose() {
        super.dispose();
        if (getScreen() != null) {
            getScreen().dispose();
        }
        GameEventBus.getInstance().clearObservers();
        AssetLoader.getInstance().dispose();
        if (batch != null) {
            batch.dispose();
        }
    }
}
