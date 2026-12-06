package com.groupd.frontend.entity.enemy.movement;

import com.badlogic.gdx.math.Rectangle;
import com.groupd.frontend.entity.enemy.Enemy;

/**
 * Strategy Pattern interface encapsulating enemy movement trajectories
 * strictly constrained within their designated Air or Ground zone.
 */
public interface MovementStrategy {
    void move(Enemy enemy, float delta, Rectangle zoneBounds);
    String getPatternName();
}
