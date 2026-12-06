package com.groupd.frontend.entity.enemy.movement;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.groupd.frontend.entity.enemy.Enemy;

/**
 * Swooping horizontal movement strategy for flying spirits (Kuntilanak).
 * Glides left-to-right with a smooth vertical sine wave strictly clamped within AIR_ZONE.
 */
public class SineWaveHorizontalStrategy extends HorizontalMovementStrategy {
    private static final float SWOOP_AMPLITUDE = 38f;
    private static final float SWOOP_FREQUENCY = 2.6f;

    private float waveClock;
    private float anchorY;
    private boolean initializedAnchor;

    public SineWaveHorizontalStrategy(boolean startMovingRight) {
        super(startMovingRight);
        this.waveClock = MathUtils.random(0f, MathUtils.PI2);
        this.initializedAnchor = false;
    }

    @Override
    public void move(Enemy enemy, float delta, Rectangle zoneBounds) {
        if (delta <= 0f) {
            return;
        }
        if (!initializedAnchor) {
            float halfH = enemy.getScaledHeight() * 0.5f;
            float minY = zoneBounds.y + halfH + SWOOP_AMPLITUDE;
            float maxY = zoneBounds.y + zoneBounds.height - halfH - SWOOP_AMPLITUDE;
            if (minY <= maxY) {
                anchorY = MathUtils.clamp(enemy.getCenterY(), minY, maxY);
            } else {
                anchorY = zoneBounds.y + zoneBounds.height * 0.5f;
            }
            initializedAnchor = true;
        }

        super.move(enemy, delta, zoneBounds);

        waveClock += delta * SWOOP_FREQUENCY;
        float halfH = enemy.getScaledHeight() * 0.5f;
        float minY = zoneBounds.y + halfH;
        float maxY = zoneBounds.y + zoneBounds.height - halfH;
        float targetY = anchorY + MathUtils.sin(waveClock) * SWOOP_AMPLITUDE;
        enemy.setCenterY(MathUtils.clamp(targetY, minY, maxY));
    }
}
