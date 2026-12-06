package com.groupd.frontend.factory;

import com.groupd.frontend.entity.enemy.EnemyType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Factory generating the 3 stage definitions and enemy spawn queues:
 * - Stage 1: Only Normal Ground and Normal Flying enemies.
 * - Stage 2: Majority Normal enemies (~75%) + small portion of Glasscannon and Tank (~25%).
 * - Stage 3 (Final Stage): Exact 3:1 ratio of (Glasscannon + Tank) to (Normal Flying + Normal Ground).
 */
public class StageWaveGenerator {

    public static class StageDefinition {
        private final int stageNumber;
        private final String title;
        private final String subtitle;
        private final List<EnemyType> enemyQueue;
        private final int maxConcurrentEnemies;
        private final float spawnIntervalSeconds;

        public StageDefinition(
                int stageNumber,
                String title,
                String subtitle,
                List<EnemyType> enemyQueue,
                int maxConcurrentEnemies,
                float spawnIntervalSeconds) {
            this.stageNumber = stageNumber;
            this.title = title;
            this.subtitle = subtitle;
            this.enemyQueue = Collections.unmodifiableList(new ArrayList<EnemyType>(enemyQueue));
            this.maxConcurrentEnemies = maxConcurrentEnemies;
            this.spawnIntervalSeconds = spawnIntervalSeconds;
        }

        public int getStageNumber() { return stageNumber; }
        public String getTitle() { return title; }
        public String getSubtitle() { return subtitle; }
        public List<EnemyType> getEnemyQueue() { return enemyQueue; }
        public int getMaxConcurrentEnemies() { return maxConcurrentEnemies; }
        public float getSpawnIntervalSeconds() { return spawnIntervalSeconds; }
        public int getTotalEnemies() { return enemyQueue.size(); }
    }

    private final Random random;

    public StageWaveGenerator() {
        this(new Random());
    }

    public StageWaveGenerator(Random random) {
        this.random = random;
    }

    public StageDefinition createStage(int stageNumber) {
        List<EnemyType> queue = new ArrayList<EnemyType>();

        if (stageNumber <= 1) {
            // Stage 1: ONLY Flying Normal and Ground Normal (14 + 14 = 28)
            addEnemies(queue, EnemyType.FLYING_NORMAL, 14);
            addEnemies(queue, EnemyType.GROUND_NORMAL, 14);
            Collections.shuffle(queue, random);
            return new StageDefinition(
                1,
                "STAGE 1: HAUNTED COURTYARD",
                "Normal Flying & Ground Spirits Only",
                queue,
                3,
                1.9f
            );
        } else if (stageNumber == 2) {
            // Stage 2: Majority Normal (24 = 75%) + Few Glasscannon & Tank (8 = 25%)
            addEnemies(queue, EnemyType.FLYING_NORMAL, 12);
            addEnemies(queue, EnemyType.GROUND_NORMAL, 12);
            addEnemies(queue, EnemyType.FLYING_GLASSCANNON, 4);
            addEnemies(queue, EnemyType.GROUND_TANK, 4);
            Collections.shuffle(queue, random);
            return new StageDefinition(
                2,
                "STAGE 2: NIGHT OF TERROR",
                "Mostly Normal Spirits + Glasscannon & Tank Ambush",
                queue,
                4,
                1.65f
            );
        } else {
            // Stage 3 (Final Stage): Exact 3:1 ratio of Elite (Glasscannon + Tank) to Normal
            // Elite = 15 Glasscannon + 15 Tank = 30 | Normal = 5 FlyingNormal + 5 GroundNormal = 10 -> 30:10 = 3:1
            addEnemies(queue, EnemyType.FLYING_GLASSCANNON, 15);
            addEnemies(queue, EnemyType.GROUND_TANK, 15);
            addEnemies(queue, EnemyType.FLYING_NORMAL, 5);
            addEnemies(queue, EnemyType.GROUND_NORMAL, 5);
            Collections.shuffle(queue, random);
            return new StageDefinition(
                3,
                "STAGE 3: ELITE SWARM",
                "Final Stage - 3:1 Glasscannon & Tank vs Normal Spirits",
                queue,
                4,
                1.45f
            );
        }
    }

    private void addEnemies(List<EnemyType> list, EnemyType type, int count) {
        for (int i = 0; i < count; i++) {
            list.add(type);
        }
    }
}
