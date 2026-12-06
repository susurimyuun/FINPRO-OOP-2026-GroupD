
package com.groupd.frontend.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

import com.groupd.frontend.systems.GameAssets;
import com.groupd.frontend.ui.MenuAnimations;
import com.groupd.frontend.ui.MenuButtonFactory;
import com.groupd.frontend.ui.MenuTransitions;

import java.util.function.Consumer;

public class MainMenuScreen extends ScreenAdapter {

    private static final float SCREEN_W = 960f;
    private static final float SCREEN_H = 540f;
    private static final String ART = "ui/menu/";

    private static final float LOGO_X = 282f;
    private static final float LOGO_Y = 404f;
    private static final float LOGO_W = 400f;
    private static final float LOGO_H = 127f;

    private static final float FILE_X = 328f;
    private static final float FILE_Y = 14f;
    private static final float FILE_W = 300f;
    private static final float FILE_H = 392f;

    private static final float PLAY_X = 60f;
    private static final float PLAY_Y = 147f;
    private static final float EXIT_X = 60f;
    private static final float EXIT_Y = 67f;
    private static final float BUTTON_W = 180f;
    private static final float BUTTON_H = 89f;

    private static final float PORTRAIT_X = 50f;
    private static final float PORTRAIT_Y = 106f;
    private static final float PORTRAIT_W = 230f;
    private static final float PORTRAIT_H = 295f;

    private static final float GHOST_X = 760f;
    private static final float GHOST_Y = 210f;
    private static final float GHOST_W = 155f;
    private static final float GHOST_H = 230f;
    private static final float GHOST_ROTATION = 5f;

    private static final float MYSTERY_X = 700f;
    private static final float MYSTERY_Y = 40f;
    private static final float MYSTERY_W = 190f;
    private static final float MYSTERY_H = 135f;
    private static final float MYSTERY_ROTATION = -7f;

    private static final float PORTRAIT_PARALLAX = 3f;
    private static final float PHOTO_PARALLAX = 6f;

    private static final String FONT_PATH = "fonts/poster.ttf";
    private static final int FONT_SIZE = 22;

    private Stage stage;
    private BitmapFont font;
    private TextField nameInput;

    private Group leftGroup;
    private Group rightGroup;

    private float leftX = 0f;
    private float rightX = 0f;

    private boolean transitioning = false;
    private boolean playReady = false;
    private boolean exitReady = false;

    private String pendingPlayerName;

    private final Consumer<String> onPlay;

    public MainMenuScreen() {
        this(name -> Gdx.app.log(
            "KLIWON",
            "PLAY clicked: " + name
        ));
    }

    public MainMenuScreen(Game game) {
        this();
    }

    public MainMenuScreen(Game game, Consumer<String> onPlay) {
        this(onPlay);
    }

    public MainMenuScreen(Consumer<String> onPlay) {
        this.onPlay = onPlay;
    }

    @Override
    public void show() {

        if (stage != null) {
            Gdx.input.setInputProcessor(stage);
            return;
        }

        GameAssets assets = GameAssets.getInstance();
        assets.queueMainMenu();
        assets.finishLoading();

        stage = new Stage(new FitViewport(SCREEN_W, SCREEN_H));

        stage.getViewport().update(
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight(),
            true
        );

        FreeTypeFontGenerator generator =
            new FreeTypeFontGenerator(
                Gdx.files.internal(FONT_PATH)
            );

        FreeTypeFontGenerator.FreeTypeFontParameter params =
            new FreeTypeFontGenerator.FreeTypeFontParameter();

        params.size = FONT_SIZE;
        params.minFilter = Texture.TextureFilter.Linear;
        params.magFilter = Texture.TextureFilter.Linear;

        font = generator.generateFont(params);
        generator.dispose();

        Image background = makeImage(
            "bg.png", 0f, 0f, SCREEN_W, SCREEN_H
        );

        if (background != null) {
            stage.addActor(background);
        }

        leftGroup = new Group();
        rightGroup = new Group();

        leftGroup.setTouchable(Touchable.disabled);
        rightGroup.setTouchable(Touchable.disabled);

        stage.addActor(leftGroup);
        stage.addActor(rightGroup);

        Image portrait = makeImage(
            "portrait.png",
            PORTRAIT_X, PORTRAIT_Y,
            PORTRAIT_W, PORTRAIT_H
        );

        if (portrait != null) {
            leftGroup.addActor(portrait);
            MenuAnimations.popIn(portrait, 0.20f, 13f);
            MenuAnimations.gentleSway(portrait, 0.8f, 2.8f);
        }

        Image ghost = makeImage(
            "ghost.png",
            GHOST_X, GHOST_Y,
            GHOST_W, GHOST_H
        );

        if (ghost != null) {
            ghost.setRotation(GHOST_ROTATION);
            rightGroup.addActor(ghost);
            MenuAnimations.popIn(ghost, 0.42f, 14f);
            MenuAnimations.gentleFloat(ghost, 2.5f, 2.6f);
        }

        Image mystery = makeImage(
            "mystery.png",
            MYSTERY_X, MYSTERY_Y,
            MYSTERY_W, MYSTERY_H
        );

        if (mystery != null) {
            mystery.setRotation(MYSTERY_ROTATION);
            rightGroup.addActor(mystery);
            MenuAnimations.popIn(mystery, 0.55f, 14f);
            MenuAnimations.gentleFloat(mystery, 1.8f, 3.2f);
        }

        Group confidentialFile = createFile();
        stage.addActor(confidentialFile);

        MenuAnimations.popIn(confidentialFile, 0.28f, 16f);

        Image logo = makeImage(
            "logo.png",
            LOGO_X, LOGO_Y,
            LOGO_W, LOGO_H
        );

        if (logo != null) {
            stage.addActor(logo);
            MenuAnimations.popIn(logo, 0.05f, 22f);
        }

        Gdx.input.setInputProcessor(stage);
    }

    private Group createFile() {

        Group group = new Group();

        group.setBounds(
            FILE_X, FILE_Y,
            FILE_W, FILE_H
        );

        group.setTransform(true);
        group.setOrigin(FILE_W / 2f, FILE_H / 2f);

        Image paper = makeImage(
            "file.png",
            0f, 0f,
            FILE_W, FILE_H
        );

        if (paper != null) {
            group.addActor(paper);
        }

        Color ink = new Color(
            0.28f, 0.16f, 0.15f, 1f
        );

        Label.LabelStyle labelStyle =
            new Label.LabelStyle(font, ink);

        Label nameLabel = new Label("NAME:", labelStyle);
        nameLabel.setPosition(42f, 248f);
        nameLabel.setTouchable(Touchable.disabled);

        group.addActor(nameLabel);

        TextField.TextFieldStyle fieldStyle =
            new TextField.TextFieldStyle();

        fieldStyle.font = font;
        fieldStyle.fontColor = ink;

        fieldStyle.messageFontColor =
            new Color(0.50f, 0.43f, 0.40f, 1f);

        fieldStyle.cursor =
            new TextureRegionDrawable(
                new TextureRegion(
                    GameAssets.getInstance().getWhitePixel()
                )
            ).tint(ink);

        nameInput = new TextField("", fieldStyle);
        nameInput.setMessageText("YOUR NAME");
        nameInput.setMaxLength(20);

        nameInput.setBounds(
            125f, 243f,
            135f, 30f
        );

        group.addActor(nameInput);

        Texture playTexture =
            GameAssets.getInstance().getOptionalTexture(
                ART + "play.png"
            );

        TextButton playButton =
            MenuButtonFactory.createButton(
                "",
                font,
                playTexture,
                PLAY_X,
                PLAY_Y,
                BUTTON_W,
                BUTTON_H,
                null,
                this::requestPlay
            );

        group.addActor(playButton);
        MenuAnimations.popInButton(playButton, 0.60f, 14f);

        Texture exitTexture =
            GameAssets.getInstance().getOptionalTexture(
                ART + "exit.png"
            );

        TextButton exitButton =
            MenuButtonFactory.createButton(
                "",
                font,
                exitTexture,
                EXIT_X,
                EXIT_Y,
                BUTTON_W,
                BUTTON_H,
                null,
                this::requestExit
            );

        group.addActor(exitButton);
        MenuAnimations.popInButton(exitButton, 0.73f, 14f);

        return group;
    }

    private void requestPlay() {

        if (transitioning) return;

        transitioning = true;
        pendingPlayerName = nameInput.getText().trim();

        if (pendingPlayerName.isEmpty()) {
            pendingPlayerName = "UNKNOWN";
        }

        MenuTransitions.fadeToBlack(
            stage,
            GameAssets.getInstance().getWhitePixel(),
            0.40f,
            () -> playReady = true
        );
    }

    private void requestExit() {

        if (transitioning) return;

        transitioning = true;

        MenuTransitions.fadeToBlack(
            stage,
            GameAssets.getInstance().getWhitePixel(),
            0.40f,
            () -> exitReady = true
        );
    }

    private Image makeImage(
        String filename,
        float x,
        float y,
        float width,
        float height
    ) {

        Texture texture =
            GameAssets.getInstance().getOptionalTexture(
                ART + filename
            );

        if (texture == null) {
            Gdx.app.error(
                "KLIWON",
                "Missing image: " + ART + filename
            );
            return null;
        }

        Image image = new Image(
            new TextureRegionDrawable(
                new TextureRegion(texture)
            )
        );

        image.setBounds(x, y, width, height);
        image.setOrigin(width / 2f, height / 2f);
        image.setTouchable(Touchable.disabled);

        return image;
    }

    @Override
    public void render(float delta) {

        float dt = Math.min(delta, 0.05f);

        ScreenUtils.clear(
            0.05f, 0.05f, 0.06f, 1f
        );

        if (stage == null) return;

        float mouse =
            (Gdx.input.getX()
                / (float) Math.max(
                1, Gdx.graphics.getWidth()
            ) - 0.5f) * 2f;

        float smoothing = Math.min(1f, dt * 3f);

        leftX = MathUtils.lerp(
            leftX,
            -mouse * PORTRAIT_PARALLAX,
            smoothing
        );

        rightX = MathUtils.lerp(
            rightX,
            mouse * PHOTO_PARALLAX,
            smoothing
        );

        leftGroup.setX(leftX);
        rightGroup.setX(rightX);

        stage.act(dt);
        stage.draw();

        if (playReady) {
            playReady = false;
            onPlay.accept(pendingPlayerName);
        } else if (exitReady) {
            exitReady = false;
            Gdx.app.exit();
        }
    }

    @Override
    public void resize(int width, int height) {
        if (stage != null) {
            stage.getViewport().update(width, height, true);
        }
    }

    @Override
    public void hide() {
        if (stage != null &&
            Gdx.input.getInputProcessor() == stage) {
            Gdx.input.setInputProcessor(null);
        }
    }

    @Override
    public void dispose() {
        if (stage != null) {
            stage.dispose();
            stage = null;
        }

        if (font != null) {
            font.dispose();
            font = null;
        }
    }
}

