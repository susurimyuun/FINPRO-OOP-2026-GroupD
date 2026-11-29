package com.groupd.frontend.entity.enemy;

import com.badlogic.gdx.graphics.Texture;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.entity.enemy.movement.HorizontalMovementStrategy;

/**
 * Ground Tank Enemy (Genderuwo):
 * - Zone: Ground only
 * - HP: 6 shots
 * - Hit Timer: 5.0 seconds
 * - Pattern: Strictly Horizontal (Left & Right only)
 * - Speed: Slow speed (0.3x of Ground Normal Enemy)
 */
public class GroundTankEnemy extends GroundEnemy {
    public GroundTankEnemy(float startCenterX, float startCenterY, HorizontalMovementStrategy strategy, Texture texture) {
        super(
            EnemyType.GROUND_TANK,
            GameConfig.GROUND_TANK_HP,
            GameConfig.GROUND_TANK_HIT_TIMER,
            GameConfig.GROUND_TANK_SPEED_MULT,
            GameConfig.GROUND_TANK_DAMAGE,
            GameConfig.GROUND_TANK_SCORE,
            GameConfig.GROUND_TANK_WIDTH,
            GameConfig.GROUND_TANK_HEIGHT,
            startCenterX,
            startCenterY,
            strategy,
            texture
        );
    }

    @Override
    public String getDisplayName() {
        return "Ground Tank (Genderuwo)";
    }
}
