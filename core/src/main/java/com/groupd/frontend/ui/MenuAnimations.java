
package com.groupd.frontend.ui;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;

public final class MenuAnimations {

    private MenuAnimations() {}


    public static void popIn(
        Actor actor,
        float delay,
        float rise
    ) {

        float finalX = actor.getX();
        float finalY = actor.getY();

        actor.setPosition(
            finalX,
            finalY - rise
        );

        actor.setScale(0.94f);
        actor.getColor().a = 0f;

        actor.addAction(
            Actions.sequence(
                Actions.delay(delay),

                Actions.parallel(
                    Actions.fadeIn(
                        0.55f,
                        Interpolation.fade
                    ),

                    Actions.moveTo(
                        finalX,
                        finalY,
                        0.55f,
                        Interpolation.sineOut
                    ),

                    Actions.scaleTo(
                        1f,
                        1f,
                        0.55f,
                        Interpolation.swingOut
                    )
                )
            )
        );
    }

    // Old two-argument version still works
    public static void popIn(
        Actor actor,
        float delay
    ) {
        popIn(actor, delay, 20f);
    }


    public static void popInButton(
        Actor actor,
        float delay,
        float rise
    ) {

        actor.setTouchable(Touchable.disabled);

        popIn(actor, delay, rise);

        actor.addAction(
            Actions.sequence(
                Actions.delay(delay + 0.58f),

                Actions.run(
                    () -> actor.setTouchable(
                        Touchable.enabled
                    )
                )
            )
        );
    }

    public static void popInButton(
        Actor actor,
        float delay
    ) {
        popInButton(actor, delay, 14f);
    }

    public static void hover(
        Actor actor,
        boolean entered
    ) {

        float scale = entered ? 1.07f : 1f;

        actor.addAction(
            Actions.scaleTo(
                scale,
                scale,
                0.14f,
                Interpolation.sineOut
            )
        );
    }

    public static void popup(
        Actor actor,
        boolean visible
    ) {

        actor.addAction(
            Actions.alpha(
                visible ? 1f : 0f,
                0.18f
            )
        );
    }


    public static void gentleSway(
        Actor actor,
        float degrees,
        float seconds
    ) {

        actor.addAction(
            Actions.sequence(
                Actions.delay(1.1f),

                Actions.forever(
                    Actions.sequence(
                        Actions.rotateTo(
                            -degrees,
                            seconds,
                            Interpolation.sine
                        ),

                        Actions.rotateTo(
                            degrees,
                            seconds,
                            Interpolation.sine
                        )
                    )
                )
            )
        );
    }


    public static void gentleFloat(
        Actor actor,
        float distance,
        float seconds
    ) {

        actor.addAction(
            Actions.sequence(
                Actions.delay(1.2f),

                Actions.forever(
                    Actions.sequence(
                        Actions.moveBy(
                            0f,
                            distance,
                            seconds,
                            Interpolation.sine
                        ),

                        Actions.moveBy(
                            0f,
                            -distance,
                            seconds,
                            Interpolation.sine
                        )
                    )
                )
            )
        );
    }
}
