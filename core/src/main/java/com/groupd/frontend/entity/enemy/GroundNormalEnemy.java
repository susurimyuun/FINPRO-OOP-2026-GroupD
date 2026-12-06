package com.groupd.frontend.entity.enemy;

import com.badlogic.gdx.graphics.Texture;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.entity.enemy.movement.HorizontalMovementStrategy;

/**
 * Ground Normal Enemy (Pocong):
 * - Zone: Ground only
 * - HP: 4 shots
 * - Hit Timer: 2.5 seconds
 * - Pattern: Strictly Horizontal (Left & Right only)
 * - Speed: Normal ground speed (1.0x BASE_GROUND_SPEED)
 */
public class GroundNormalEnemy extends GroundEnemy {
    public GroundNormalEnemy(float startCenterX, float startCenterY, HorizontalMovementStrategy strategy, Texture texture) {
        super(
            EnemyType.GROUND_NORMAL,
            GameConfig.GROUND_NORMAL_HP,
            GameConfig.GROUND_NORMAL_HIT_TIMER,
            GameConfig.GROUND_NORMAL_SPEED_MULT,
            GameConfig.GROUND_NORMAL_DAMAGE,
            GameConfig.GROUND_NORMAL_SCORE,
            GameConfig.GROUND_NORMAL_WIDTH,
            GameConfig.GROUND_NORMAL_HEIGHT,
            startCenterX,
            startCenterY,
            strategy,
            texture
        );
    }

    @Override
    public String getDisplayName() {
        return "Ground Normal (Pocong)";
    }
}
