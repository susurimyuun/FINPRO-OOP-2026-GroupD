package com.groupd.frontend.factory;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.math.Rectangle;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.core.AssetLoader;
import com.groupd.frontend.entity.enemy.ButoIjoBoss;
import com.groupd.frontend.entity.enemy.Enemy;
import com.groupd.frontend.entity.enemy.EnemyType;
import com.groupd.frontend.entity.enemy.FlyingGlassCannonEnemy;
import com.groupd.frontend.entity.enemy.FlyingNormalEnemy;
import com.groupd.frontend.entity.enemy.GroundNormalEnemy;
import com.groupd.frontend.entity.enemy.GroundTankEnemy;
import com.groupd.frontend.entity.enemy.movement.BossEnrageMovementStrategy;
import com.groupd.frontend.entity.enemy.movement.HoppingHorizontalStrategy;
import com.groupd.frontend.entity.enemy.movement.HorizontalMovementStrategy;
import com.groupd.frontend.entity.enemy.movement.MovementStrategy;
import com.groupd.frontend.entity.enemy.movement.SineWaveHorizontalStrategy;
import com.groupd.frontend.entity.enemy.movement.VerticalMovementStrategy;

import java.util.Random;

/**
 * Factory Pattern class responsible for spawning enemies inside their proper
 * Air or Ground zone with the correct MovementStrategy and texture.
 */
public class EnemyFactory {
    private final Random random;

    public EnemyFactory() {
        this(new Random());
    }

    public EnemyFactory(Random random) {
        this.random = random;
    }

    public Enemy createEnemy(EnemyType type) {
        AssetLoader assets = AssetLoader.getInstance();
        return createEnemy(type, assets);
    }

    /**
     * Overload allowing null AssetLoader for headless unit testing.
     */
    public Enemy createEnemy(EnemyType type, AssetLoader assets) {
        boolean positiveDir = random.nextBoolean();

        switch (type) {
            case FLYING_NORMAL: {
                float x = randomInZoneX(GameConfig.AIR_ZONE, GameConfig.FLYING_NORMAL_WIDTH);
                float y = randomInZoneY(GameConfig.AIR_ZONE, GameConfig.FLYING_NORMAL_HEIGHT);
                MovementStrategy strategy = randomFlyingStrategy(positiveDir, true);
                Texture tex = assets != null ? assets.getFlyingNormalTex() : null;
                return new FlyingNormalEnemy(x, y, strategy, tex);
            }
            case FLYING_GLASSCANNON: {
                float x = randomInZoneX(GameConfig.AIR_ZONE, GameConfig.FLYING_GLASSCANNON_WIDTH);
                float y = randomInZoneY(GameConfig.AIR_ZONE, GameConfig.FLYING_GLASSCANNON_HEIGHT);
                MovementStrategy strategy = randomFlyingStrategy(positiveDir, false);
                Texture tex = assets != null ? assets.getFlyingGlassCannonTex() : null;
                return new FlyingGlassCannonEnemy(x, y, strategy, tex);
            }
            case GROUND_NORMAL: {
                float x = randomInZoneX(GameConfig.GROUND_ZONE, GameConfig.GROUND_NORMAL_WIDTH);
                float y = randomInZoneY(GameConfig.GROUND_ZONE, GameConfig.GROUND_NORMAL_HEIGHT);
                HorizontalMovementStrategy strategy = new HoppingHorizontalStrategy(positiveDir);
                Texture tex = assets != null ? assets.getGroundNormalTex() : null;
                return new GroundNormalEnemy(x, y, strategy, tex);
            }
            case GROUND_TANK: {
                float x = randomInZoneX(GameConfig.GROUND_ZONE, GameConfig.GROUND_TANK_WIDTH);
                float y = randomInZoneY(GameConfig.GROUND_ZONE, GameConfig.GROUND_TANK_HEIGHT);
                HorizontalMovementStrategy strategy = new HorizontalMovementStrategy(positiveDir);
                Texture tex = assets != null ? assets.getGroundTankTex() : null;
                return new GroundTankEnemy(x, y, strategy, tex);
            }
            case BOSS_BUTO_IJO: {
                float x = GameConfig.GROUND_ZONE.x + GameConfig.GROUND_ZONE.width * 0.5f;
                float y = GameConfig.GROUND_ZONE.y + GameConfig.GROUND_ZONE.height * 0.5f;
                HorizontalMovementStrategy strategy = new BossEnrageMovementStrategy(positiveDir);
                Texture tex = assets != null ? assets.getButoIjoTex() : null;
                return new ButoIjoBoss(x, y, strategy, tex);
            }
            default:
                throw new IllegalArgumentException("Unsupported EnemyType: " + type);
        }
    }

    /**
     * Flying enemies randomly move either horizontally (swooping for Kuntilanak)
     * OR strictly vertically within AIR_ZONE.
     */
    private MovementStrategy randomFlyingStrategy(boolean positiveDir, boolean allowSwoop) {
        if (random.nextBoolean()) {
            return allowSwoop
                    ? new SineWaveHorizontalStrategy(positiveDir)
                    : new HorizontalMovementStrategy(positiveDir);
        }
        return new VerticalMovementStrategy(positiveDir);
    }

    private float randomInZoneX(Rectangle zone, float baseWidth) {
        float margin = baseWidth * 0.5f;
        float minX = zone.x + margin;
        float maxX = zone.x + zone.width - margin;
        return minX + random.nextFloat() * Math.max(1f, maxX - minX);
    }

    private float randomInZoneY(Rectangle zone, float baseHeight) {
        float margin = baseHeight * 0.5f;
        float minY = zone.y + margin;
        float maxY = zone.y + zone.height - margin;
        return minY + random.nextFloat() * Math.max(1f, maxY - minY);
    }
}
