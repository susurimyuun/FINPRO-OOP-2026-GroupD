package com.groupd.frontend.entity.enemy;

import com.badlogic.gdx.graphics.Texture;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.entity.enemy.movement.MovementStrategy;

/**
 * Abstract base class for Air-zone enemies.
 * Strictly binds all flying enemies to GameConfig.AIR_ZONE so they can never enter the Ground zone.
 */
public abstract class AirEnemy extends Enemy {
    protected AirEnemy(
            EnemyType type,
            int maxHp,
            float maxHitTimer,
            float speedMultiplier,
            int attackDamage,
            int scoreValue,
            float baseWidth,
            float baseHeight,
            float startCenterX,
            float startCenterY,
            MovementStrategy movementStrategy,
            Texture texture) {
        super(
            type,
            maxHp,
            maxHitTimer,
            GameConfig.BASE_AIR_SPEED,
            speedMultiplier,
            attackDamage,
            scoreValue,
            baseWidth,
            baseHeight,
            startCenterX,
            startCenterY,
            GameConfig.AIR_ZONE,
            movementStrategy,
            texture
        );
    }
}
