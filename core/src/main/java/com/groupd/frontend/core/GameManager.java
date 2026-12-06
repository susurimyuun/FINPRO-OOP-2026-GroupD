package com.groupd.frontend.core;

import com.groupd.frontend.config.GameConfig;

/**
 * Singleton holding active run session state (current stage, score, shots
 * fired/hit)
 * and Memento snapshots for clean stage restarts.
 */
public class GameManager {
    private static GameManager instance;

    private int currentStage;
    private int score;
    private int shotsFired;
    private int shotsHit;
    private int totalKills;
    private int bestCombo;
    private StageSnapshot stageEntrySnapshot;

    private GameManager() {
        resetSession(GameConfig.MIN_STAGE);
    }

    public static synchronized GameManager getInstance() {
        if (instance == null) {
            instance = new GameManager();
        }
        return instance;
    }

    public void resetSession(int startStage) {
        this.currentStage = Math.max(GameConfig.MIN_STAGE, Math.min(GameConfig.MAX_STAGE, startStage));
        this.score = 0;
        this.shotsFired = 0;
        this.shotsHit = 0;
        this.totalKills = 0;
        this.bestCombo = 0;
        this.stageEntrySnapshot = null;
    }

    /**
     * Captures a Memento of the current run statistics when entering a stage.
     */
    public void captureStageSnapshot() {
        this.stageEntrySnapshot = new StageSnapshot(score, shotsFired, shotsHit, totalKills);
    }

    /**
     * Restores the Memento captured at stage entry so restarting a failed stage
     * cannot be exploited to farm infinite score or kills.
     */
    public void restoreStageSnapshot() {
        if (stageEntrySnapshot == null) {
            return;
        }
        this.score = stageEntrySnapshot.getScore();
        this.shotsFired = stageEntrySnapshot.getShotsFired();
        this.shotsHit = stageEntrySnapshot.getShotsHit();
        this.totalKills = stageEntrySnapshot.getTotalKills();
    }

    public StageSnapshot getStageEntrySnapshot() {
        return stageEntrySnapshot;
    }

    public int getCurrentStage() {
        return currentStage;
    }

    public void setCurrentStage(int stage) {
        this.currentStage = Math.max(GameConfig.MIN_STAGE, Math.min(GameConfig.MAX_STAGE, stage));
    }

    public int getScore() {
        return score;
    }

    public void addScore(int points) {
        if (points > 0) {
            this.score += points;
        }
    }

    /**
     * Persists the current score if it beats the stored high score.
     * Invoked at stage/run boundaries to avoid synchronous disk flushes mid-combat.
     */
    public void commitBestScore() {
        SaveManager.getInstance().updateBestScore(this.score);
    }

    public void recordShotFired() {
        this.shotsFired++;
    }

    public void recordShotHit() {
        this.shotsHit++;
    }

    public void recordKill() {
        this.totalKills++;
    }

    public void recordBestCombo(int streak) {
        if (streak > this.bestCombo) {
            this.bestCombo = streak;
        }
    }

    public int getBestCombo() {
        return bestCombo;
    }

    public int getShotsFired() {
        return shotsFired;
    }

    public int getShotsHit() {
        return shotsHit;
    }

    public int getTotalKills() {
        return totalKills;
    }

    public float getAccuracyPercent() {
        if (shotsFired == 0) {
            return 0f;
        }
        return (shotsHit * 100f) / shotsFired;
    }
}
