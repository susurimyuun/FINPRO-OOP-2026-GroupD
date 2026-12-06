package com.groupd.frontend.observer;

/**
 * Observer Pattern interface implemented by systems reacting to gameplay events
 * (e.g., HUD updates, screen shake, score tracking, stage transitions).
 */
public interface GameObserver {
    void onGameEvent(GameEvent event, Object payload);
}
