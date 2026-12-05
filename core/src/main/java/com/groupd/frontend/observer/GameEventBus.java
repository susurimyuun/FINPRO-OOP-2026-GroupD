package com.groupd.frontend.observer;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Central Event Bus acting as the Subject / Publisher in the Observer Pattern (Singleton).
 *
 * <p>Decouples event producers (e.g., buttons, enemies, combat logic) from consumers
 * (e.g., {@link com.groupd.frontend.core.ScoreManager}, HUD, screen navigation) so neither side
 * needs direct references to the other.
 */
public final class GameEventBus {

    // Eagerly initialized Singleton instance shared across all screens and managers
    private static final GameEventBus INSTANCE = new GameEventBus();

    // CopyOnWriteArrayList prevents ConcurrentModificationException if an observer subscribes
    // or unsubscribes (such as during a screen transition) while publish() is iterating
    private final List<GameObserver> observers = new CopyOnWriteArrayList<>();

    private GameEventBus() {
    }

    public static GameEventBus getInstance() {
        return INSTANCE;
    }

    /** Registers an observer to receive future events; duplicates are ignored. */
    public void subscribe(GameObserver observer) {
        Objects.requireNonNull(observer, "GameObserver must not be null");
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    /** Removes an observer (call in Screen.hide()/dispose() to prevent memory leaks). */
    public void unsubscribe(GameObserver observer) {
        observers.remove(observer);
    }

    /** Broadcasts an event synchronously to every currently subscribed observer in registration order. */
    public void publish(GameEvent event) {
        Objects.requireNonNull(event, "GameEvent must not be null");
        for (GameObserver observer : observers) {
            observer.onGameEvent(event);
        }
    }

    /** Removes all observers (typically called during application shutdown or unit test teardown). */
    public void clear() {
        observers.clear();
    }
}
