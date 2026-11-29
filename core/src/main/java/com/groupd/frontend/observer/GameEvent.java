package com.groupd.frontend.observer;

/**
 * Domain events broadcast across gameplay, HUD, audio, and stage controllers.
 */
public enum GameEvent {
    PLAYER_SHOT,
    SHOT_HIT,
    SHOT_MISSED,
    AMMO_CHANGED,
    RELOAD_STARTED,
    RELOAD_COMPLETED,
    RELOAD_BLOCKED_FULL,
    WEAPON_DROPPED,
    WEAPON_PICKUP_COLLECTED,
    WEAPON_EXPIRED,
    ENEMY_SPAWNED,
    ENEMY_KILLED,
    ENEMY_HIT_PLAYER,
    BOSS_PHASE_CHANGED,
    PLAYER_DAMAGED,
    PLAYER_DIED,
    STAGE_STARTED,
    STAGE_CLEARED,
    GAME_WON
}
