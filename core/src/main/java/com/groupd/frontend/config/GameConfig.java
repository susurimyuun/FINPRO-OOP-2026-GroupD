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

    // Dropped Power Weapon (Special Gun) constants
    public static final float WEAPON_DROP_CHANCE = 0.10f;          // 10% drop chance on enemy kill
    public static final float WEAPON_DROP_LIFETIME = 6.5f;         // Seconds drop stays shootable before fading
    public static final float WEAPON_DROP_SIZE = 76f;              // Pickup hitbox & max sprite dimension
    public static final int SPECIAL_WEAPON_MAX_AMMO = 8;           // 8 bullets
    public static final int SPECIAL_WEAPON_SHOT_DAMAGE = 2;        // 2 damage per shot
    public static final float SPECIAL_WEAPON_RELOAD_COOLDOWN = 0.5f;
    public static final float SPECIAL_WEAPON_DURATION = 5.0f;      // Active for 5 seconds then reverts

    // Tactical Shootable Pickups (Medkit heal & Adderall time-slow)
    public static final float TACTICAL_DROP_CHANCE = 0.08f;
    public static final float TACTICAL_DROP_LIFETIME = 7.0f;
    public static final float TACTICAL_DROP_SIZE = 78f;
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

    // Enemy Base Sprite Sizes (pixels, consistent 1.0x size matching trimmed artwork aspect ratios)
    public static final float FLYING_NORMAL_WIDTH = 98f;
    public static final float FLYING_NORMAL_HEIGHT = 178f;

    public static final float FLYING_GLASSCANNON_WIDTH = 86f;
    public static final float FLYING_GLASSCANNON_HEIGHT = 150f;

    public static final float GROUND_NORMAL_WIDTH = 52f;
    public static final float GROUND_NORMAL_HEIGHT = 172f;

    public static final float GROUND_TANK_WIDTH = 128f;
    public static final float GROUND_TANK_HEIGHT = 196f;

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

    // Stage Configuration (3-stage campaign: Haunted Courtyard -> Night of Terror -> Elite Swarm)
    public static final int MIN_STAGE = 1;
    public static final int MAX_STAGE = 3;

    // Hosted Spring Boot Scoring Backend REST API (Railway + Neon PostgreSQL)
    // Configurable via system property -Dkliwon.backend.url=http://localhost:8080
    public static final String DEFAULT_BACKEND_URL = "https://finpro-oop-2026-groupd-production-683e6d5a.up.railway.app";
    public static final String BACKEND_SCORES_ENDPOINT = DEFAULT_BACKEND_URL + "/api/scores";
}
