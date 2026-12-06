package com.groupd.frontend.entity.enemy;

/**
 * Enemy archetypes in KLIWON (4 Indonesian folklore spirit types).
 */
public enum EnemyType {
    FLYING_NORMAL(true, false),
    FLYING_GLASSCANNON(true, true),
    GROUND_NORMAL(false, false),
    GROUND_TANK(false, true);

    private final boolean flying;
    private final boolean elite;

    EnemyType(boolean flying, boolean elite) {
        this.flying = flying;
        this.elite = elite;
    }

    public boolean isFlying() {
        return flying;
    }

    public boolean isGround() {
        return !flying;
    }

    public boolean isElite() {
        return elite;
    }
}
