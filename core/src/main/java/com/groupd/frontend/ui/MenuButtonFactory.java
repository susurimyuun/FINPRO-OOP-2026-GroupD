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

    private MenuButtonFactory() {
    }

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

        TextureRegionDrawable base =
            new TextureRegionDrawable(
                new TextureRegion(texture)
            );

        TextButton.TextButtonStyle style =
            new TextButton.TextButtonStyle();

        style.font = font;
        style.fontColor = KliwonTheme.TEXT;

        if (artwork != null) {
            style.up = base;
            style.over = base.tint(
                new Color(1f, 0.80f, 0.80f, 1f)
            );
            style.down = base.tint(
                new Color(0.77f, 0.62f, 0.62f, 1f)
            );
        } else {
            style.up = base.tint(
                new Color(0.13f, 0.10f, 0.13f, 0.94f)
            );
            style.over = base.tint(
                new Color(0.34f, 0.10f, 0.14f, 0.97f)
            );
            style.down = base.tint(
                new Color(0.48f, 0.13f, 0.16f, 1f)
            );
        }

        TextButton button = new TextButton(text, style);

        button.setBounds(x, y, width, height);
        button.setOrigin(width / 2f, height / 2f);
        button.setTransform(true);

        button.addListener(new ClickListener() {

            @Override
            public void enter(
                InputEvent event,
                float mx,
                float my,
                int pointer,
                Actor fromActor
            ) {
                super.enter(
                    event, mx, my,
                    pointer, fromActor
                );

                MenuAnimations.hover(button, true);

                if (hoverHint != null) {
                    MenuAnimations.popup(hoverHint, true);
                }

                GameAssets.getInstance().playMenuSound(
                    "ui/sfx/menu_hover.wav"
                );
            }

            @Override
            public void exit(
                InputEvent event,
                float mx,
                float my,
                int pointer,
                Actor toActor
            ) {
                super.exit(
                    event, mx, my,
                    pointer, toActor
                );

                MenuAnimations.hover(button, false);

                if (hoverHint != null) {
                    MenuAnimations.popup(hoverHint, false);
                }
            }

            @Override
            public void clicked(
                InputEvent event,
                float mx,
                float my
            ) {
                GameAssets.getInstance().playMenuSound(
                    "ui/sfx/menu_click.wav"
                );

                onClick.run();
            }
        });

        return button;
    }
}
