package com.groupd.frontend.core;

import com.groupd.frontend.config.GameConfig;

/**
 * Singleton holding active run session state (current stage, score, shots fired/hit).
 */
public class GameManager {
    private static GameManager instance;

    private int currentStage;
    private int score;
    private int shotsFired;
    private int shotsHit;
    private int totalKills;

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
            SaveManager.getInstance().updateBestScore(this.score);
        }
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
