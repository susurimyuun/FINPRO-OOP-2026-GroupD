package com.groupd.frontend.observer;

/**
 * Defines all event types broadcast through {@link GameEventBus}.
 * Using an enum guarantees compile-time safety (prevents typos from raw event strings).
 */
public enum GameEventType {
    // --- Menu & Screen Flow Events (emitted by UI screens, observed by navigation/managers) ---
    START_NEW_GAME,
    CONTINUE_LAST_STAGE,
    RETURN_TO_MAIN_MENU,
    QUIT_GAME,

    // --- Stage, Scoring & Combat Events ---
    STAGE_CLEARED,      // Numeric payload: stage number just cleared (used for stage bonus)
    SCORE_CHANGED,      // Numeric payload: updated active run score (observed by HUD)
    HIGH_SCORE_UPDATED, // Numeric payload: new all-time highest score (observed by HUD / Main Menu)
    ENEMY_HIT_PLAYER,   // Emitted when an enemy's hit timer reaches 0
    ENEMY_KILLED,       // Numeric payload: point reward for the defeated enemy archetype
    AMMO_CHANGED,       // Numeric payload: remaining bullets in magazine
    PLAYER_DIED         // Emitted when player HP reaches 0 (triggers final score save & restart)
}
