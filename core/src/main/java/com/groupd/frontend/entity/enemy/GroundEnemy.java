package com.groupd.frontend.entity.enemy;

import com.badlogic.gdx.graphics.Texture;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.entity.enemy.movement.HorizontalMovementStrategy;

/**
 * Abstract base class for Ground-zone enemies.
 * Strictly binds all ground enemies to GameConfig.GROUND_ZONE and horizontal-only movement.
 */
public abstract class GroundEnemy extends Enemy {
    protected GroundEnemy(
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
            HorizontalMovementStrategy movementStrategy,
            Texture texture) {
        super(
            type,
            maxHp,
            maxHitTimer,
            GameConfig.BASE_GROUND_SPEED,
            speedMultiplier,
            attackDamage,
            scoreValue,
            baseWidth,
            baseHeight,
            startCenterX,
            startCenterY,
            GameConfig.GROUND_ZONE,
            movementStrategy,
            texture
        );
    }
}
