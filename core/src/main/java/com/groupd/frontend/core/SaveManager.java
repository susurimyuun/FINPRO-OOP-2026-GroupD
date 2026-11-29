package com.groupd.frontend.core;

import com.groupd.frontend.config.GameConfig;

/**
 * Singleton managing auto-save stage persistence, continue loading,
 * and save overwriting on "Start New Game".
 */
public class SaveManager {
    private static final String KEY_HAS_SAVE = "has_save";
    private static final String KEY_LAST_STAGE = "last_stage";
    private static final String KEY_BEST_SCORE = "best_score";

    private static SaveManager instance;
    private SaveStorage storage;

    private SaveManager(SaveStorage storage) {
        this.storage = storage;
    }

    public static synchronized SaveManager getInstance() {
        if (instance == null) {
            instance = new SaveManager(new PreferencesSaveStorage());
        }
        return instance;
    }

    /**
     * Replaces underlying storage (used for deterministic unit testing).
     */
    public void setStorage(SaveStorage storage) {
        if (storage != null) {
            this.storage = storage;
        }
    }

    public boolean hasSaveData() {
        return storage.getBoolean(KEY_HAS_SAVE, false);
    }

    /**
     * Auto-saves the given stage clamped between MIN_STAGE and MAX_STAGE.
     */
    public void saveStage(int stageNumber) {
        int clamped = Math.max(GameConfig.MIN_STAGE, Math.min(GameConfig.MAX_STAGE, stageNumber));
        storage.putBoolean(KEY_HAS_SAVE, true);
        storage.putInteger(KEY_LAST_STAGE, clamped);
        storage.flush();
    }

    /**
     * Loads the last auto-saved stage. Defaults to Stage 1 if no save exists.
     */
    public int loadLastStage() {
        if (!hasSaveData()) {
            return GameConfig.MIN_STAGE;
        }
        int saved = storage.getInteger(KEY_LAST_STAGE, GameConfig.MIN_STAGE);
        return Math.max(GameConfig.MIN_STAGE, Math.min(GameConfig.MAX_STAGE, saved));
    }

    /**
     * Called when selecting "Start New Game": overwrites any existing save back to Stage 1.
     */
    public void overwriteNewGame() {
        storage.putBoolean(KEY_HAS_SAVE, true);
        storage.putInteger(KEY_LAST_STAGE, GameConfig.MIN_STAGE);
        storage.flush();
    }

    public void updateBestScore(int score) {
        int currentBest = getBestScore();
        if (score > currentBest) {
            storage.putInteger(KEY_BEST_SCORE, score);
            storage.flush();
        }
    }

    public int getBestScore() {
        return storage.getInteger(KEY_BEST_SCORE, 0);
    }
}
