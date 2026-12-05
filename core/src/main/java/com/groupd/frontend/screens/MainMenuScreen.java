
package com.groupd.frontend.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.groupd.frontend.ui.MenuAnimations;
import com.groupd.frontend.ui.MenuButtonFactory;

public class MainMenuScreen extends ScreenAdapter {

    private Stage stage;
    private BitmapFont font;

    @Override
    public void show() {
        stage = new Stage(new FitViewport(960, 540));
        font = new BitmapFont();
        font.getData().setScale(2f);

        addArtworkLayers();

        Label.LabelStyle titleStyle =
            new Label.LabelStyle(font, Color.WHITE);

        Label title = new Label("HORROR GAME", titleStyle);
        title.setPosition(350, 365);
        stage.addActor(title);

        TextButton playButton =
            MenuButtonFactory.createButton(
                "PLAY", font, 360, 225,
                () -> Gdx.app.log(
                    "MainMenu",
                    "PLAY clicked - gameplay later"
                )
            );

        TextButton exitButton =
            MenuButtonFactory.createButton(
                "EXIT", font, 360, 130,
                () -> Gdx.app.exit()
            );

        stage.addActor(playButton);
        stage.addActor(exitButton);

        MenuAnimations.popIn(playButton, 0.3f);
        MenuAnimations.popIn(exitButton, 0.5f);

        Gdx.input.setInputProcessor(stage);
    }

    private void addArtworkLayers() {
        // TODO: Add static background
        // TODO: Add moving middle layer
        // TODO: Add moving foreground layer
        // TODO: Add game logo artwork

        // Add artwork to the Stage before the buttons.
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.04f, 0.04f, 0.06f, 1f);

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    @Override
    public void hide() {
        if (Gdx.input.getInputProcessor() == stage) {
            Gdx.input.setInputProcessor(null);
        }
    }

    @Override
    public void dispose() {
        if (stage != null) stage.dispose();
        if (font != null) font.dispose();
    }
}
