package com.groupd.frontend.ui;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;

public final class MenuTransitions {

    private MenuTransitions() {
    }

    public static void fadeToBlack(
        Stage stage,
        Texture pixel,
        float seconds,
        Runnable onComplete
    ) {
        Image overlay = new Image(
            new TextureRegionDrawable(
                new TextureRegion(pixel)
            )
        );

        overlay.setBounds(
            0f, 0f,
            stage.getViewport().getWorldWidth(),
            stage.getViewport().getWorldHeight()
        );

        overlay.setColor(0f, 0f, 0f, 0f);

        // Prevent repeated button clicks during transition
        overlay.setTouchable(Touchable.enabled);

        overlay.addAction(Actions.sequence(
            Actions.fadeIn(
                Math.max(0.01f, seconds)
            ),
            Actions.run(onComplete)
        ));

        stage.addActor(overlay);
    }
}
