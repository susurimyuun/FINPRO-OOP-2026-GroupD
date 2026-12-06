
package com.groupd.frontend;

import com.badlogic.gdx.Game;
import com.groupd.frontend.screens.MainMenuScreen;
import com.groupd.frontend.systems.GameAssets;

public class Main extends Game {

    @Override
    public void create() {
        setScreen(new MainMenuScreen());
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
