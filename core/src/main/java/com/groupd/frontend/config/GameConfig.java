package com.groupd.frontend.config;

/**
 * Centralized game configuration constants for KLIWAN.
 * Defines virtual resolution, Air/Ground zone boundaries, and persistence keys.
 */
public final class GameConfig {

    public static final String GAME_TITLE = "KLIWON";

    // Virtual viewport dimensions (16:9 aspect ratio)
    public static final float VIRTUAL_WIDTH = 1280f;
    public static final float VIRTUAL_HEIGHT = 720f;

    // Air (Sky) Zone: y from 360 to 680 (height = 320px)
    public static final float AIR_ZONE_MIN_Y = 360f;
    public static final float AIR_ZONE_MAX_Y = 680f;
    public static final float AIR_ZONE_HEIGHT = AIR_ZONE_MAX_Y - AIR_ZONE_MIN_Y;

    // Ground Zone: y from 60 to 340 (height = 280px)
    public static final float GROUND_ZONE_MIN_Y = 60f;
    public static final float GROUND_ZONE_MAX_Y = 340f;
    public static final float GROUND_ZONE_HEIGHT = GROUND_ZONE_MAX_Y - GROUND_ZONE_MIN_Y;

    // Stage limits
    public static final int FIRST_STAGE = 1;
    public static final int FINAL_STAGE = 3;

    // Hardware cursor dimension (must be a power-of-two for LWJGL3/GLFW Cursor)
    public static final int CROSSHAIR_CURSOR_SIZE = 64;

    // Save preferences keys
    public static final String PREFS_NAME = "kliwan_save_preferences";
    public static final String PREF_KEY_LAST_STAGE = "lastStage";
    public static final String PREF_KEY_HAS_SAVE = "hasSave";

    // Score & High-Score preferences keys (persisted alongside stage saves)
    public static final String PREF_KEY_HIGH_SCORE = "highScore";
    public static final String PREF_KEY_HIGH_SCORE_PLAYER = "highScorePlayer";
    public static final String PREF_KEY_SCORE_HISTORY = "scoreHistoryJson";
    public static final int MAX_SAVED_SCORES = 50;
    public static final String DEFAULT_PLAYER_NAME = "Player";

    // Scoring values aligned with enemy archetypes & stage progression
    public static final int POINTS_FLYING_NORMAL = 100;
    public static final int POINTS_GROUND_NORMAL = 150;
    public static final int POINTS_FLYING_GLASSCANNON = 200;
    public static final int POINTS_GROUND_TANK = 350;
    public static final int POINTS_STAGE_CLEAR_BASE = 500;

    // Hosted Spring Boot Backend REST API endpoint (Railway + Neon PostgreSQL)
    public static final String BACKEND_BASE_URL = "https://finpro-oop-2026-groupd-production-683e6d5a.up.railway.app";
    public static final String BACKEND_SCORES_ENDPOINT = BACKEND_BASE_URL + "/api/scores";

    private GameConfig() {
        // Prevent instantiation
    }
}
