package com.groupd.frontend.config;

import com.badlogic.gdx.math.Rectangle;

/**
 * Central configuration constants for KLIWON.
 * Defines virtual resolution, Air/Ground zone boundaries, player/weapon stats,
 * enemy behavior constants, and stage parameters.
 */
public final class GameConfig {

    private GameConfig() {
        // Utility class
    }

    // Virtual screen resolution
    public static final float WORLD_WIDTH = 1280f;
    public static final float WORLD_HEIGHT = 720f;

    // Spatial Zone Separation (Air Zone vs. Ground Zone)
    // Horizon sits at y = 350 with a strict separation gap so zones never overlap.
    public static final float HORIZON_Y = 350f;
    public static final Rectangle GROUND_ZONE = new Rectangle(20f, 50f, 1240f, 290f); // y: 50 .. 340
    public static final Rectangle AIR_ZONE = new Rectangle(20f, 360f, 1240f, 300f); // y: 360 .. 660

    // Player & Weapon constants
    public static final int PLAYER_MAX_HP = 100;
    public static final int WEAPON_MAX_AMMO = 15;
    public static final int WEAPON_SHOT_DAMAGE = 1;
    public static final float WEAPON_RELOAD_COOLDOWN = 0.5f;

    // Dropped Power Weapon (Sacred Revolver) constants
    public static final float WEAPON_DROP_CHANCE = 0.10f;          // 10% drop chance on enemy kill
    public static final float WEAPON_DROP_LIFETIME = 6.5f;         // Seconds drop stays shootable before fading
    public static final float WEAPON_DROP_SIZE = 64f;              // Pickup hitbox & sprite size
    public static final int SPECIAL_WEAPON_MAX_AMMO = 8;           // 8 bullets
    public static final int SPECIAL_WEAPON_SHOT_DAMAGE = 2;        // 2 damage per shot
    public static final float SPECIAL_WEAPON_RELOAD_COOLDOWN = 0.5f;
    public static final float SPECIAL_WEAPON_DURATION = 5.0f;      // Active for 5 seconds then reverts

    // Tactical Shootable Pickups (Holy Talisman heal & Spirit Bell time-slow)
    public static final float TACTICAL_DROP_CHANCE = 0.08f;
    public static final float TACTICAL_DROP_LIFETIME = 7.0f;
    public static final float TACTICAL_DROP_SIZE = 58f;
    public static final int HOLY_TALISMAN_HEAL = 25;
    public static final float SPIRIT_BELL_DURATION = 4.5f;
    public static final float SPIRIT_BELL_TIME_SCALE = 0.45f;

    // Stage Clear Bonuses
    public static final int NO_DAMAGE_STAGE_BONUS = 300;
    public static final int HIGH_ACCURACY_STAGE_BONUS = 200;
    public static final float HIGH_ACCURACY_THRESHOLD = 70.0f;

    // Enemy Base Speeds (pixels per second)
    public static final float BASE_AIR_SPEED = 240f;
    public static final float BASE_GROUND_SPEED = 215f;

    // Enemy Base Sprite Sizes (pixels, consistent 1.0x size)
    public static final float FLYING_NORMAL_WIDTH = 72f;
    public static final float FLYING_NORMAL_HEIGHT = 78f;

    public static final float FLYING_GLASSCANNON_WIDTH = 66f;
    public static final float FLYING_GLASSCANNON_HEIGHT = 70f;

    public static final float GROUND_NORMAL_WIDTH = 68f;
    public static final float GROUND_NORMAL_HEIGHT = 82f;

    public static final float GROUND_TANK_WIDTH = 92f;
    public static final float GROUND_TANK_HEIGHT = 92f;

    // Enemy Archetype Specs
    // 1. Flying Normal Enemy
    public static final int FLYING_NORMAL_HP = 3;
    public static final float FLYING_NORMAL_HIT_TIMER = 2.5f;
    public static final float FLYING_NORMAL_SPEED_MULT = 1.0f;
    public static final int FLYING_NORMAL_DAMAGE = 15;
    public static final int FLYING_NORMAL_SCORE = 100;

    // 2. Flying Glasscannon Speed Enemy
    public static final int FLYING_GLASSCANNON_HP = 3;
    public static final float FLYING_GLASSCANNON_HIT_TIMER = 1.7f;
    public static final float FLYING_GLASSCANNON_SPEED_MULT = 1.5f;
    public static final int FLYING_GLASSCANNON_DAMAGE = 20;
    public static final int FLYING_GLASSCANNON_SCORE = 200;

    // 3. Ground Normal Enemy
    public static final int GROUND_NORMAL_HP = 4;
    public static final float GROUND_NORMAL_HIT_TIMER = 2.5f;
    public static final float GROUND_NORMAL_SPEED_MULT = 1.0f;
    public static final int GROUND_NORMAL_DAMAGE = 15;
    public static final int GROUND_NORMAL_SCORE = 120;

    // 4. Ground Tank Enemy
    public static final int GROUND_TANK_HP = 6;
    public static final float GROUND_TANK_HIT_TIMER = 4.2f;
    public static final float GROUND_TANK_SPEED_MULT = 0.3f;
    public static final int GROUND_TANK_DAMAGE = 30;
    public static final int GROUND_TANK_SCORE = 300;

    // 5. Final Boss: Buto Ijo (Stage 4)
    public static final int BOSS_PHASES = 3;
    public static final int BOSS_HP_PER_PHASE = 50;
    public static final int BOSS_TOTAL_HP = BOSS_PHASES * BOSS_HP_PER_PHASE; // 150 HP total
    public static final float BOSS_PHASE1_HIT_TIMER = 12.5f;
    public static final float BOSS_PHASE2_HIT_TIMER = 8.5f;
    public static final float BOSS_PHASE3_HIT_TIMER = 6.5f;
    public static final float BOSS_PHASE1_SPEED = 130f;
    public static final float BOSS_PHASE2_SPEED = 175f;
    public static final float BOSS_PHASE3_SPEED = 225f;
    public static final int BOSS_ATTACK_DAMAGE = 20; // Balanced: player survives 4 strikes (100 HP)
    public static final int BOSS_SCORE = 1500;
    public static final float BOSS_WIDTH = 136f;
    public static final float BOSS_HEIGHT = 154f;
    public static final int BOSS_DROP_HP_STEP = 25; // Spawns shootable 2x weapon drop every 25 dmg
    public static final float BOSS_STAGGER_WINDOW = 2.2f; // Interruptible charge window in Phases 2 & 3
    public static final int BOSS_STAGGER_HITS_REQUIRED = 5;
    public static final float BOSS_STAGGER_PUSHBACK = 3.0f;
    public static final int BOSS_STAGGER_BONUS_SCORE = 250;

    // Stage Configuration
    public static final int MIN_STAGE = 1;
    public static final int MAX_STAGE = 4;

    // Spring Boot Backend default URL (configurable via system property
    // -Dkliwon.backend.url=...)
    public static final String DEFAULT_BACKEND_URL = "http://localhost:8080";
}
