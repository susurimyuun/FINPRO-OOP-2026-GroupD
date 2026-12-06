package com.groupd.frontend.entity.enemy;

import com.badlogic.gdx.graphics.Texture;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.entity.enemy.movement.MovementStrategy;

/**
 * Flying Glasscannon Speed Enemy (Kuyang):
 * - Zone: Air only
 * - HP: 3 shots
 * - Hit Timer: 1.7 seconds
 * - Pattern: Purely Horizontal OR Purely Vertical
 * - Speed: 1.5x faster than Flying Normal Enemy
 */
public class FlyingGlassCannonEnemy extends AirEnemy {
    public FlyingGlassCannonEnemy(float startCenterX, float startCenterY, MovementStrategy strategy, Texture texture) {
        super(
                EnemyType.FLYING_GLASSCANNON,
                GameConfig.FLYING_GLASSCANNON_HP,
                GameConfig.FLYING_GLASSCANNON_HIT_TIMER,
                GameConfig.FLYING_GLASSCANNON_SPEED_MULT,
                GameConfig.FLYING_GLASSCANNON_DAMAGE,
                GameConfig.FLYING_GLASSCANNON_SCORE,
                GameConfig.FLYING_GLASSCANNON_WIDTH,
                GameConfig.FLYING_GLASSCANNON_HEIGHT,
                startCenterX,
                startCenterY,
                strategy,
                texture);
    }

    @Override
    public String getDisplayName() {
        return "Flying Speed Glasscannon (Kuyang)";
    }
}
