package com.groupd.frontend;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.groupd.frontend.screens.GameplayArtPreviewScreen;
import com.groupd.frontend.screens.LoadingScreen;
import com.groupd.frontend.screens.MainMenuScreen;
import com.groupd.frontend.systems.GameAssets;

public class Main extends Game {

    @Override
    public void create() {
        setScreen(new LoadingScreen(this));
    }

    @Override
    public void render() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.F9)) {
            Screen previous = getScreen();

            if (previous instanceof GameplayArtPreviewScreen) {
                setScreen(new MainMenuScreen());
            } else {
                setScreen(new GameplayArtPreviewScreen());
            }

            if (previous != null) {
                previous.dispose();
            }
        }

        super.render();
    }

    @Override
    public void dispose() {
        if (getScreen() != null) {
            getScreen().dispose();
        }

        GameAssets.getInstance().dispose();
        super.dispose();
    }
}
