package com.groupd.frontend.ui;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;

public final class MenuAnimations {

    private MenuAnimations() {
    }

    // Fade + upward movement + scaling
    public static void popIn(
        Actor actor,
        float delay,
        float rise
    ) {
        float targetX = actor.getX();
        float targetY = actor.getY();

        actor.setPosition(targetX, targetY - rise);
        actor.setScale(0.94f);
        actor.getColor().a = 0f;

        actor.addAction(Actions.sequence(
            Actions.delay(delay),
            Actions.parallel(
                Actions.fadeIn(0.65f),
                Actions.moveTo(
                    targetX, targetY,
                    0.65f,
                    Interpolation.sineOut
                ),
                Actions.scaleTo(
                    1f, 1f,
                    0.65f,
                    Interpolation.swingOut
                )
            )
        ));
    }

    // Prevent clicks during entrance animation
    public static void popInButton(
        Actor actor,
        float delay
    ) {
        actor.setTouchable(Touchable.disabled);

        popIn(actor, delay, 25f);

        actor.addAction(Actions.sequence(
            Actions.delay(delay + 0.70f),
            Actions.run(() ->
                actor.setTouchable(Touchable.enabled))
        ));
    }

    public static void hover(
        Actor actor,
        boolean hovering
    ) {
        // Use on buttons after their entrance has finished
        actor.clearActions();

        actor.addAction(Actions.scaleTo(
            hovering ? 1.07f : 1f,
            hovering ? 1.07f : 1f,
            0.16f,
            Interpolation.sineOut
        ));
    }

    public static void popup(
        Actor actor,
        boolean visible
    ) {
        actor.clearActions();

        actor.addAction(Actions.alpha(
            visible ? 1f : 0f,
            0.23f
        ));
    }

    // Gentle sway for photos, paper, charms
    public static void gentleSway(Actor actor) {
        actor.addAction(Actions.sequence(
            Actions.delay(1.1f),
            Actions.forever(Actions.sequence(
                Actions.rotateBy(
                    1.2f, 2.8f,
                    Interpolation.sine
                ),
                Actions.rotateBy(
                    -2.4f, 5.6f,
                    Interpolation.sine
                ),
                Actions.rotateBy(
                    1.2f, 2.8f,
                    Interpolation.sine
                )
            ))
        ));
    }

    // Slowly float up and down
    public static void gentleFloat(
        Actor actor,
        float distance,
        float duration
    ) {
        actor.addAction(Actions.forever(
            Actions.sequence(
                Actions.moveBy(
                    0f, distance, duration,
                    Interpolation.sine
                ),
                Actions.moveBy(
                    0f, -distance, duration,
                    Interpolation.sine
                )
            )
        ));
    }
}
