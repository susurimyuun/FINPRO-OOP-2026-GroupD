package com.groupd.frontend.core;

/**
 * Immutable Memento capturing active run statistics at stage entry so restarting
 * a failed stage cleanly rolls back score, kills, and shot counts.
 */
public final class StageSnapshot {
    private final int score;
    private final int shotsFired;
    private final int shotsHit;
    private final int totalKills;

    public StageSnapshot(int score, int shotsFired, int shotsHit, int totalKills) {
        this.score = score;
        this.shotsFired = shotsFired;
        this.shotsHit = shotsHit;
        this.totalKills = totalKills;
    }

    public int getScore() {
        return score;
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
}
