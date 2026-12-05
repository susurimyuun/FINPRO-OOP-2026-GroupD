package com.groupd.frontend.observer;

import java.util.Objects;

/**
 * Immutable event object passed from a publisher to all subscribed {@link GameObserver}s.
 * Immutability ensures one observer cannot accidentally mutate event data read by other observers.
 */
public final class GameEvent {

    // Identifies what happened (never null)
    private final GameEventType type;

    // Lightweight primitive payload (e.g., points earned, stage number, remaining ammo)
    private final int numericValue;

    // Optional object payload for richer event data if needed in later phases
    private final Object payload;

    // Private constructor enforces creation through the descriptive static factory methods below
    private GameEvent(GameEventType type, int numericValue, Object payload) {
        this.type = Objects.requireNonNull(type, "GameEventType must not be null");
        this.numericValue = numericValue;
        this.payload = payload;
    }

    /** Creates a simple signal event with no extra data (e.g., START_NEW_GAME, PLAYER_DIED). */
    public static GameEvent of(GameEventType type) {
        return new GameEvent(type, 0, null);
    }

    /** Creates an event carrying an integer value (e.g., ENEMY_KILLED with +100 points). */
    public static GameEvent withInt(GameEventType type, int numericValue) {
        return new GameEvent(type, numericValue, null);
    }

    /** Creates an event carrying an arbitrary object payload. */
    public static GameEvent withPayload(GameEventType type, Object payload) {
        return new GameEvent(type, 0, payload);
    }

    public GameEventType getType() {
        return type;
    }

    public int getNumericValue() {
        return numericValue;
    }

    public Object getPayload() {
        return payload;
    }

    @Override
    public String toString() {
        return "GameEvent{type=" + type + ", numericValue=" + numericValue + "}";
    }
}
