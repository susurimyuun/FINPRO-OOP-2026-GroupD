package com.groupd.frontend.core;

import com.groupd.frontend.config.GameConfig;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Singleton managing auto-save stage persistence, highest unlocked stage for
 * Stage Select, persisted audio preferences, player name, and Top-5 local
 * arcade leaderboard.
 */
public class SaveManager {
    private static final String KEY_HAS_SAVE = "has_save";
    private static final String KEY_LAST_STAGE = "last_stage";
    private static final String KEY_HIGHEST_STAGE = "highest_stage";
    private static final String KEY_BEST_SCORE = "best_score";
    private static final String KEY_AUDIO_MUTED = "audio_muted";
    private static final String KEY_SFX_VOLUME = "sfx_volume";
    private static final String KEY_BGM_VOLUME = "bgm_volume";
    private static final String KEY_PLAYER_NAME = "player_name";
    private static final String KEY_LEADERBOARD = "leaderboard_v1";

    private static final int MAX_LEADERBOARD_ENTRIES = 5;

    public static final class LeaderboardEntry {
        private final String playerName;
        private final int score;
        private final int stageReached;
        private final float accuracy;
        private final int bestCombo;

        public LeaderboardEntry(String playerName, int score, int stageReached, float accuracy, int bestCombo) {
            this.playerName = playerName;
            this.score = score;
            this.stageReached = stageReached;
            this.accuracy = accuracy;
            this.bestCombo = bestCombo;
        }

        public String getPlayerName() {
            return playerName;
        }

        public int getScore() {
            return score;
        }

        public int getStageReached() {
            return stageReached;
        }

        public float getAccuracy() {
            return accuracy;
        }

        public int getBestCombo() {
            return bestCombo;
        }
    }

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
     * Auto-saves the given stage clamped between MIN_STAGE and MAX_STAGE
     * and advances highest unlocked stage for Stage Select.
     */
    public void saveStage(int stageNumber) {
        int clamped = clampStage(stageNumber);
        int storedHighest = storage.getInteger(KEY_HIGHEST_STAGE, GameConfig.MIN_STAGE);
        storage.putBoolean(KEY_HAS_SAVE, true);
        storage.putInteger(KEY_LAST_STAGE, clamped);
        if (clamped > storedHighest) {
            storage.putInteger(KEY_HIGHEST_STAGE, clamped);
        }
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
        return clampStage(saved);
    }

    public int getHighestStageUnlocked() {
        int highest = storage.getInteger(KEY_HIGHEST_STAGE, GameConfig.MIN_STAGE);
        int last = hasSaveData() ? loadLastStage() : GameConfig.MIN_STAGE;
        return clampStage(Math.max(highest, last));
    }

    /**
     * Called when selecting "Start New Game": overwrites current run save back to
     * Stage 1
     * while preserving best score, leaderboard, unlocked stages, and audio
     * preferences.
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

    public boolean isAudioMuted() {
        return storage.getBoolean(KEY_AUDIO_MUTED, false);
    }

    public void setAudioMuted(boolean muted) {
        storage.putBoolean(KEY_AUDIO_MUTED, muted);
        storage.flush();
    }

    public float getSfxVolume() {
        return clampUnit(storage.getFloat(KEY_SFX_VOLUME, 1.0f));
    }

    public void setSfxVolume(float volume) {
        storage.putFloat(KEY_SFX_VOLUME, clampUnit(volume));
        storage.flush();
    }

    public float getBgmVolume() {
        return clampUnit(storage.getFloat(KEY_BGM_VOLUME, 0.42f));
    }

    public void setBgmVolume(float volume) {
        storage.putFloat(KEY_BGM_VOLUME, clampUnit(volume));
        storage.flush();
    }

    public String getPlayerName() {
        String raw = storage.getString(KEY_PLAYER_NAME, "Exorcist");
        String cleaned = sanitizeName(raw);
        return cleaned.isEmpty() ? "Exorcist" : cleaned;
    }

    public void setPlayerName(String name) {
        String cleaned = sanitizeName(name);
        if (cleaned.isEmpty()) {
            cleaned = "Exorcist";
        }
        storage.putString(KEY_PLAYER_NAME, cleaned);
        storage.flush();
    }

    public List<LeaderboardEntry> recordLeaderboardScore(
            String playerName, int score, int stageReached, float accuracy, int bestCombo) {
        if (score <= 0) {
            return getLeaderboard();
        }
        updateBestScore(score);
        List<LeaderboardEntry> entries = new ArrayList<LeaderboardEntry>(getLeaderboard());
        String cleanName = sanitizeName(playerName);
        if (cleanName.isEmpty()) {
            cleanName = "Exorcist";
        }
        entries.add(new LeaderboardEntry(
                cleanName,
                score,
                clampStage(stageReached),
                Math.max(0f, Math.min(100f, accuracy)),
                Math.max(0, bestCombo)));

        Collections.sort(entries, new Comparator<LeaderboardEntry>() {
            @Override
            public int compare(LeaderboardEntry a, LeaderboardEntry b) {
                int cmp = Integer.compare(b.getScore(), a.getScore());
                if (cmp != 0) {
                    return cmp;
                }
                return Integer.compare(b.getBestCombo(), a.getBestCombo());
            }
        });

        while (entries.size() > MAX_LEADERBOARD_ENTRIES) {
            entries.remove(entries.size() - 1);
        }

        storage.putString(KEY_LEADERBOARD, serializeLeaderboard(entries));
        storage.flush();
        return Collections.unmodifiableList(entries);
    }

    public List<LeaderboardEntry> getLeaderboard() {
        String raw = storage.getString(KEY_LEADERBOARD, "");
        if (raw == null || raw.trim().isEmpty()) {
            return Collections.emptyList();
        }
        List<LeaderboardEntry> result = new ArrayList<LeaderboardEntry>();
        String[] rows = raw.split(";");
        for (String row : rows) {
            if (row == null || row.trim().isEmpty()) {
                continue;
            }
            String[] parts = row.split("\\|");
            if (parts.length < 5) {
                continue;
            }
            try {
                String name = sanitizeName(parts[0]);
                if (name.isEmpty()) {
                    name = "Exorcist";
                }
                int score = Integer.parseInt(parts[1]);
                int stage = clampStage(Integer.parseInt(parts[2]));
                float acc = Float.parseFloat(parts[3]);
                int combo = Integer.parseInt(parts[4]);
                result.add(new LeaderboardEntry(name, score, stage, acc, combo));
            } catch (NumberFormatException ignored) {
                // Skip malformed entry gracefully
            }
        }
        return Collections.unmodifiableList(result);
    }

    private String serializeLeaderboard(List<LeaderboardEntry> entries) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < entries.size(); i++) {
            if (i > 0) {
                sb.append(';');
            }
            LeaderboardEntry e = entries.get(i);
            sb.append(sanitizeName(e.getPlayerName())).append('|')
                    .append(e.getScore()).append('|')
                    .append(e.getStageReached()).append('|')
                    .append(String.format(Locale.US, "%.1f", e.getAccuracy())).append('|')
                    .append(e.getBestCombo());
        }
        return sb.toString();
    }

    public static String sanitizeName(String raw) {
        if (raw == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < raw.length() && sb.length() < 14; i++) {
            char c = raw.charAt(i);
            if ((c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z')
                    || (c >= '0' && c <= '9') || c == '_' || c == '-' || c == ' ') {
                sb.append(c);
            }
        }
        return sb.toString().trim();
    }

    private int clampStage(int stage) {
        return Math.max(GameConfig.MIN_STAGE, Math.min(GameConfig.MAX_STAGE, stage));
    }

    private float clampUnit(float v) {
        return Math.max(0f, Math.min(1f, v));
    }
}
