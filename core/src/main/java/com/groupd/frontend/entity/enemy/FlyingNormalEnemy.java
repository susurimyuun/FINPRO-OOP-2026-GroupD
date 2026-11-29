package com.groupd.frontend.entity.enemy;

import com.badlogic.gdx.graphics.Texture;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.entity.enemy.movement.MovementStrategy;

/**
 * Flying Normal Enemy (Kuntilanak):
 * - Zone: Air only
 * - HP: 3 shots
 * - Hit Timer: 3.0 seconds
 * - Pattern: Purely Horizontal OR Purely Vertical
 * - Speed: Normal flying speed (1.0x BASE_AIR_SPEED)
 */
public class FlyingNormalEnemy extends AirEnemy {
    public FlyingNormalEnemy(float startCenterX, float startCenterY, MovementStrategy strategy, Texture texture) {
        super(
            EnemyType.FLYING_NORMAL,
            GameConfig.FLYING_NORMAL_HP,
            GameConfig.FLYING_NORMAL_HIT_TIMER,
            GameConfig.FLYING_NORMAL_SPEED_MULT,
            GameConfig.FLYING_NORMAL_DAMAGE,
            GameConfig.FLYING_NORMAL_SCORE,
            GameConfig.FLYING_NORMAL_WIDTH,
            GameConfig.FLYING_NORMAL_HEIGHT,
            startCenterX,
            startCenterY,
            strategy,
            texture
        );
    }

    @Override
    public String getDisplayName() {
        return "Flying Normal (Kuntilanak)";
    }
}
