package com.groupd.frontend.core;

import com.groupd.frontend.observer.GameEvent;
import com.groupd.frontend.observer.GameObserver;

/**
 * Event-driven hit streak tracker subscribed to GameEventBus.
 * Rewards consecutive hits with score multipliers without coupling Enemy or Weapon to scoring.
 */
public class ComboTracker implements GameObserver {
    private int streak;
    private int bestStreak;

    public ComboTracker() {
        this.streak = 0;
        this.bestStreak = 0;
    }

    public void reset() {
        this.streak = 0;
    }

    public void resetAll() {
        this.streak = 0;
        this.bestStreak = 0;
    }

    public int getStreak() {
        return streak;
    }

    public int getBestStreak() {
        return bestStreak;
    }

    public float getMultiplier() {
        if (streak >= 20) {
            return 3.0f;
        }
        if (streak >= 10) {
            return 2.0f;
        }
        if (streak >= 5) {
            return 1.5f;
        }
        return 1.0f;
    }

    public int applyMultiplier(int basePoints) {
        return Math.round(basePoints * getMultiplier());
    }

    @Override
    public void onGameEvent(GameEvent event, Object payload) {
        if (event == GameEvent.SHOT_HIT) {
            streak++;
            if (streak > bestStreak) {
                bestStreak = streak;
            }
        } else if (event == GameEvent.SHOT_MISSED
                || event == GameEvent.PLAYER_DAMAGED
                || event == GameEvent.PLAYER_DIED) {
            streak = 0;
        }
    }
}
