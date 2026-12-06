package com.groupd.frontend;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.groupd.frontend.core.AssetLoader;
import com.groupd.frontend.core.AudioManager;
import com.groupd.frontend.network.ScoreBackendClient;
import com.groupd.frontend.observer.GameEventBus;
import com.groupd.frontend.screen.MainMenuScreen;

/**
 * Main LibGDX Application entry point for KLIWON (Group D OOP Final Project).
 * Manages shared SpriteBatch, AssetLoader lifecycle, AudioManager, and smooth
 * fade-to-black Screen transitions.
 */
public class Main extends Game {
    private static final float FADE_SPEED = 3.5f;

    private SpriteBatch batch;
    private ScoreBackendClient backendClient;
    private AudioManager audioManager;

    private Screen pendingScreen;
    private float fadeAlpha;
    private boolean fadingOut;
    private boolean fadingIn;

    @Override
    public void create() {
        this.batch = new SpriteBatch();
        this.backendClient = new ScoreBackendClient();
        AssetLoader.getInstance().load();
        this.audioManager = new AudioManager();
        GameEventBus.getInstance().subscribe(this.audioManager);
        this.audioManager.playMusic(AudioManager.MusicTrack.MAIN_MENU);
        this.fadeAlpha = 0f;
        this.fadingOut = false;
        this.fadingIn = false;
        setScreen(new MainMenuScreen(this));
    }

    public boolean isTransitioning() {
        return fadingOut;
    }

    public void transitionTo(Screen nextScreen) {
        if (nextScreen == null) {
            return;
        }
        if (fadingOut && pendingScreen != null && pendingScreen != nextScreen) {
            pendingScreen.dispose();
        }
        this.pendingScreen = nextScreen;
        this.fadingOut = true;
        this.fadingIn = false;
    }

    @Override
    public void render() {
        super.render();

        float dt = Math.min(Gdx.graphics.getDeltaTime(), 0.05f);
        if (fadingOut) {
            fadeAlpha = Math.min(1f, fadeAlpha + dt * FADE_SPEED);
            if (fadeAlpha >= 1f && pendingScreen != null) {
                Screen target = pendingScreen;
                pendingScreen = null;
                fadingOut = false;
                fadingIn = true;
                setScreen(target);
            }
        } else if (fadingIn) {
            fadeAlpha = Math.max(0f, fadeAlpha - dt * FADE_SPEED);
            if (fadeAlpha <= 0f) {
                fadingIn = false;
            }
        }

        if (fadeAlpha > 0.005f) {
            Texture pixel = AssetLoader.getInstance().getWhitePixel();
            if (pixel != null) {
                Gdx.gl.glViewport(0, 0, Gdx.graphics.getBackBufferWidth(), Gdx.graphics.getBackBufferHeight());
                batch.setShader(null);
                batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
                batch.getProjectionMatrix().setToOrtho2D(0f, 0f, 1f, 1f);
                batch.begin();
                batch.setColor(0f, 0f, 0f, fadeAlpha);
                batch.draw(pixel, 0f, 0f, 1f, 1f);
                batch.setColor(Color.WHITE);
                batch.end();
            }
        }
    }

    @Override
    public void setScreen(Screen screen) {
        Screen previous = getScreen();
        super.setScreen(screen);
        if (previous != null && previous != screen) {
            previous.dispose();
        }
    }

    public SpriteBatch getBatch() { return batch; }
    public ScoreBackendClient getBackendClient() { return backendClient; }
    public AudioManager getAudioManager() { return audioManager; }

    @Override
    public void dispose() {
        super.dispose();
        if (pendingScreen != null) {
            pendingScreen.dispose();
            pendingScreen = null;
        }
        if (getScreen() != null) {
            getScreen().dispose();
        }
        if (audioManager != null) {
            audioManager.stopMusic();
        }
        GameEventBus.getInstance().clearObservers();
        AssetLoader.getInstance().dispose();
        if (batch != null) {
            batch.dispose();
        }
    }
}
