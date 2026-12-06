package com.groupd.frontend.entity.enemy.movement;

import com.badlogic.gdx.math.Rectangle;
import com.groupd.frontend.entity.enemy.Enemy;

/**
 * Purely vertical up-and-down movement strategy strictly clamped inside the Air zone.
 * Used as a varied movement option exclusively by Flying enemies so they bounce off
 * the Air-Ground boundary and never cross into the Ground zone.
 */
public class VerticalMovementStrategy implements MovementStrategy {
    private float direction; // +1f = up, -1f = down

    public VerticalMovementStrategy(boolean startMovingUp) {
        this.direction = startMovingUp ? 1f : -1f;
    }

    @Override
    public void move(Enemy enemy, float delta, Rectangle zoneBounds) {
        if (delta <= 0f) {
            return;
        }

        float halfH = enemy.getScaledHeight() * 0.5f;
        float minY = zoneBounds.y + halfH;
        float maxY = zoneBounds.y + zoneBounds.height - halfH;

        float nextY = enemy.getCenterY() + direction * enemy.getEffectiveSpeed() * delta;
        if (nextY <= minY) {
            nextY = minY;
            direction = 1f;
        } else if (nextY >= maxY) {
            nextY = maxY;
            direction = -1f;
        }

        enemy.setCenterY(nextY);
    }

    public float getDirection() {
        return direction;
    }

    @Override
    public String getPatternName() {
        return "VERTICAL";
    }
}
