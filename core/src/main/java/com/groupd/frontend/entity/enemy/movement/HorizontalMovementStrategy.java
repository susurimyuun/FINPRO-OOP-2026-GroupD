package com.groupd.frontend.entity.enemy.movement;

import com.badlogic.gdx.math.Rectangle;
import com.groupd.frontend.entity.enemy.Enemy;

/**
 * Purely horizontal left-and-right movement strategy within the assigned zone bounds.
 * Used by both Ground enemies (exclusively) and Flying enemies (varied pattern).
 */
public class HorizontalMovementStrategy implements MovementStrategy {
    private float direction; // +1f = right, -1f = left

    public HorizontalMovementStrategy(boolean startMovingRight) {
        this.direction = startMovingRight ? 1f : -1f;
    }

    @Override
    public void move(Enemy enemy, float delta, Rectangle zoneBounds) {
        if (delta <= 0f) {
            return;
        }

        float halfW = enemy.getScaledWidth() * 0.5f;
        float minX = zoneBounds.x + halfW;
        float maxX = zoneBounds.x + zoneBounds.width - halfW;

        float nextX = enemy.getCenterX() + direction * enemy.getEffectiveSpeed() * delta;
        if (nextX <= minX) {
            nextX = minX;
            direction = 1f;
        } else if (nextX >= maxX) {
            nextX = maxX;
            direction = -1f;
        }

        enemy.setCenterX(nextX);
    }

    public float getDirection() {
        return direction;
    }

    protected void reverseDirection() {
        this.direction = -this.direction;
    }

    @Override
    public String getPatternName() {
        return "HORIZONTAL";
    }
}
