package com.groupd.frontend.observer;

/**
 * Observer interface (Observer Pattern).
 * Any class that wants to react to game events (e.g., ScoreManager, HUD, Audio, Screen Router)
 * implements this interface and registers itself via {@link GameEventBus#subscribe(GameObserver)}.
 */
public interface GameObserver {

    /**
     * Called automatically by {@link GameEventBus#publish(GameEvent)} whenever an event is broadcast.
     * Implementations typically switch on {@code event.getType()} and ignore unrelated events.
     *
     * @param event the immutable event notification
     */
    void onGameEvent(GameEvent event);
}
