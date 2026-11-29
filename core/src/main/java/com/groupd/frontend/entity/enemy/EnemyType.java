package com.groupd.frontend.entity.enemy;

/**
 * Enemy archetypes in KLIWAN (4 regular enemy types + Final Boss Buto Ijo).
 */
public enum EnemyType {
    FLYING_NORMAL(true, false, false),
    FLYING_GLASSCANNON(true, true, false),
    GROUND_NORMAL(false, false, false),
    GROUND_TANK(false, true, false),
    BOSS_BUTO_IJO(false, true, true);

    private final boolean flying;
    private final boolean elite;
    private final boolean boss;

    EnemyType(boolean flying, boolean elite, boolean boss) {
        this.flying = flying;
        this.elite = elite;
        this.boss = boss;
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

    public boolean isBoss() {
        return boss;
    }
}
