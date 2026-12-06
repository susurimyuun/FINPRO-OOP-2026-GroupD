package com.groupd.frontend.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;

import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;

import com.groupd.frontend.systems.GameAssets;

public final class MenuButtonFactory {

    private MenuButtonFactory() {}


    public static TextButton createButton(
        String text,
        BitmapFont font,
        Texture artwork,
        float x,
        float y,
        float width,
        float height,
        Actor hoverHint,
        Runnable onClick
    ) {

        Texture texture = artwork != null
            ? artwork
            : GameAssets.getInstance().getWhitePixel();

        TextureRegionDrawable drawable =
            new TextureRegionDrawable(
                new TextureRegion(texture)
            );

        TextButton.TextButtonStyle style =
            new TextButton.TextButtonStyle();

        style.font = font;
        style.fontColor = Color.WHITE;

        if (artwork != null) {

            style.up = drawable;
        } else {

            style.up = drawable.tint(
                new Color(
                    0.28f, 0.15f, 0.16f, 1f
                )
            );
        }

        style.over = style.up;
        style.down = style.up;

        TextButton button = new TextButton(
            text,
            style
        );

        button.setBounds(
            x, y, width, height
        );

        button.setTransform(true);

        button.setOrigin(
            width / 2f,
            height / 2f
        );

        button.addListener(
            new ClickListener() {

                @Override
                public void enter(
                    InputEvent event,
                    float px,
                    float py,
                    int pointer,
                    Actor fromActor
                ) {

                    super.enter(
                        event, px, py,
                        pointer, fromActor
                    );

                    MenuAnimations.hover(
                        button, true
                    );

                    GameAssets.getInstance()
                        .playMenuSound(
                            "ui/sfx/menu_hover.wav"
                        );

                    if (hoverHint != null) {
                        MenuAnimations.popup(
                            hoverHint, true
                        );
                    }
                }

                @Override
                public void exit(
                    InputEvent event,
                    float px,
                    float py,
                    int pointer,
                    Actor toActor
                ) {

                    super.exit(
                        event, px, py,
                        pointer, toActor
                    );

                    MenuAnimations.hover(
                        button, false
                    );

                    if (hoverHint != null) {
                        MenuAnimations.popup(
                            hoverHint, false
                        );
                    }
                }

                @Override
                public void clicked(
                    InputEvent event,
                    float px,
                    float py
                ) {

                    GameAssets.getInstance()
                        .playMenuSound(
                            "ui/sfx/menu_click.wav"
                        );

                    if (onClick != null) {
                        onClick.run();
                    }
                }
            }
        );

        return button;
    }

    public static TextButton createButton(
        String text,
        BitmapFont font,
        Texture whitePixel,
        Texture artwork,
        float x,
        float y,
        float width,
        float height,
        Actor hoverHint,
        Runnable onClick
    ) {

        return createButton(
            text,
            font,
            artwork,
            x, y,
            width, height,
            hoverHint,
            onClick
        );
    }

    public static TextButton createButton(
        String text,
        BitmapFont font,
        float x,
        float y,
        Runnable onClick
    ) {

        return createButton(
            text,
            font,
            null,
            x, y,
            240f, 65f,
            null,
            onClick
        );
    }
}
