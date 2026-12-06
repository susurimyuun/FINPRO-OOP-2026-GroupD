package com.groupd.frontend.entity.enemy.movement;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.groupd.frontend.entity.enemy.Enemy;

/**
 * Culturally authentic hopping horizontal strategy for Pocong (GroundNormalEnemy).
 * Travels horizontally across GROUND_ZONE while hopping in crisp parabolic arcs
 * strictly clamped within the Ground zone.
 */
public class HoppingHorizontalStrategy extends HorizontalMovementStrategy {
    private static final float HOP_HEIGHT = 14f;
    private static final float HOP_SPEED = 3.6f;

    private float hopClock;
    private float anchorY;
    private boolean initializedAnchor;

    public HoppingHorizontalStrategy(boolean startMovingRight) {
        super(startMovingRight);
        this.hopClock = MathUtils.random(0f, MathUtils.PI);
        this.initializedAnchor = false;
    }

    @Override
    public void move(Enemy enemy, float delta, Rectangle zoneBounds) {
        if (delta <= 0f) {
            return;
        }
        if (!initializedAnchor) {
            float halfH = enemy.getScaledHeight() * 0.5f;
            float minY = zoneBounds.y + halfH;
            float maxY = Math.max(minY, zoneBounds.y + zoneBounds.height - halfH - HOP_HEIGHT);
            anchorY = MathUtils.clamp(enemy.getCenterY(), minY, maxY);
            initializedAnchor = true;
        }

        super.move(enemy, delta, zoneBounds);

        hopClock += delta * HOP_SPEED;
        float hopWave = Math.max(0f, MathUtils.sin(hopClock));
        float hopOffset = hopWave * hopWave * HOP_HEIGHT;
        float halfH = enemy.getScaledHeight() * 0.5f;
        float minY = zoneBounds.y + halfH;
        float maxY = zoneBounds.y + zoneBounds.height - halfH;
        enemy.setCenterY(MathUtils.clamp(anchorY + hopOffset, minY, maxY));
    }
}
