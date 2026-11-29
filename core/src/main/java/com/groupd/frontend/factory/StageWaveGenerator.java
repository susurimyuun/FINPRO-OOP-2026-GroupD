package com.groupd.frontend.factory;

import com.groupd.frontend.entity.enemy.EnemyType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Factory generating the 4 stage definitions and enemy spawn queues:
 * - Stage 1: Only Normal Ground and Normal Flying enemies.
 * - Stage 2: Majority Normal enemies (~75%) + small portion of Glasscannon and Tank (~25%).
 * - Stage 3: Exact 3:1 ratio of (Glasscannon + Tank) to (Normal Flying + Normal Ground).
 * - Stage 4 (Final Boss Stage): Single enemy — Buto Ijo (3 phases x 50 HP; 15s / 10s / 8s strikes).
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
            // Stage 1: ONLY Flying Normal and Ground Normal (6 + 6 = 12)
            addEnemies(queue, EnemyType.FLYING_NORMAL, 6);
            addEnemies(queue, EnemyType.GROUND_NORMAL, 6);
            Collections.shuffle(queue, random);
            return new StageDefinition(
                1,
                "STAGE 1: HAUNTED COURTYARD",
                "Normal Flying & Ground Spirits Only",
                queue,
                3,
                1.5f
            );
        } else if (stageNumber == 2) {
            // Stage 2: Majority Normal (12 = 75%) + Few Glasscannon & Tank (4 = 25%)
            addEnemies(queue, EnemyType.FLYING_NORMAL, 6);
            addEnemies(queue, EnemyType.GROUND_NORMAL, 6);
            addEnemies(queue, EnemyType.FLYING_GLASSCANNON, 2);
            addEnemies(queue, EnemyType.GROUND_TANK, 2);
            Collections.shuffle(queue, random);
            return new StageDefinition(
                2,
                "STAGE 2: NIGHT OF TERROR",
                "Mostly Normal Spirits + Glasscannon & Tank Ambush",
                queue,
                4,
                1.35f
            );
        } else if (stageNumber == 3) {
            // Stage 3: Exact 3:1 ratio of Elite (Glasscannon + Tank) to Normal
            // Elite = 9 Glasscannon + 9 Tank = 18 | Normal = 3 FlyingNormal + 3 GroundNormal = 6 -> 18:6 = 3:1
            addEnemies(queue, EnemyType.FLYING_GLASSCANNON, 9);
            addEnemies(queue, EnemyType.GROUND_TANK, 9);
            addEnemies(queue, EnemyType.FLYING_NORMAL, 3);
            addEnemies(queue, EnemyType.GROUND_NORMAL, 3);
            Collections.shuffle(queue, random);
            return new StageDefinition(
                3,
                "STAGE 3: ELITE SWARM",
                "3:1 Glasscannon & Tank vs Normal Spirits",
                queue,
                4,
                1.15f
            );
        } else {
            // Stage 4 (New Final Stage): Single Final Boss — Buto Ijo (3 Phases x 50 HP)
            addEnemies(queue, EnemyType.BOSS_BUTO_IJO, 1);
            return new StageDefinition(
                4,
                "STAGE 4: BUTO IJO",
                "Final Boss — 3 Phases x 50 HP (15s -> 10s -> 8s Attacks)",
                queue,
                1,
                1.0f
            );
        }
    }

    private void addEnemies(List<EnemyType> list, EnemyType type, int count) {
        for (int i = 0; i < count; i++) {
            list.add(type);
        }
    }
}
