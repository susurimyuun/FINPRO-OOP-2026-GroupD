package com.groupd.frontend.observer;

import com.badlogic.gdx.utils.SnapshotArray;

/**
 * Singleton Observer Subject (Event Bus) decoupling gameplay entities from UI and screens.
 * Backed by LibGDX SnapshotArray for zero-allocation dispatch that remains safe when
 * listeners subscribe or unsubscribe mid-event.
 */
public class GameEventBus {
    private static GameEventBus instance;
    private final SnapshotArray<GameObserver> observers;

    private GameEventBus() {
        this.observers = new SnapshotArray<GameObserver>(GameObserver.class);
    }

    public static synchronized GameEventBus getInstance() {
        if (instance == null) {
            instance = new GameEventBus();
        }
        return instance;
    }

    public void subscribe(GameObserver observer) {
        if (observer != null && !observers.contains(observer, true)) {
            observers.add(observer);
        }
    }

    public void unsubscribe(GameObserver observer) {
        if (observer != null) {
            observers.removeValue(observer, true);
        }
    }

    public void clearObservers() {
        observers.clear();
    }

    public void publish(GameEvent event) {
        publish(event, null);
    }

    public void publish(GameEvent event, Object payload) {
        if (event == null) {
            return;
        }
        GameObserver[] snapshot = observers.begin();
        try {
            for (int i = 0, n = observers.size; i < n; i++) {
                snapshot[i].onGameEvent(event, payload);
            }
        } finally {
            observers.end();
        }
    }
}
