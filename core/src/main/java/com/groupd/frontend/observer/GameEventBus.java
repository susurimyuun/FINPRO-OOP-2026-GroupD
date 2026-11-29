package com.groupd.frontend.observer;

import java.util.ArrayList;
import java.util.List;

/**
 * Singleton Observer Subject (Event Bus) decoupling gameplay entities from UI and screens.
 */
public class GameEventBus {
    private static GameEventBus instance;
    private final List<GameObserver> observers;

    private GameEventBus() {
        this.observers = new ArrayList<GameObserver>();
    }

    public static synchronized GameEventBus getInstance() {
        if (instance == null) {
            instance = new GameEventBus();
        }
        return instance;
    }

    public void subscribe(GameObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void unsubscribe(GameObserver observer) {
        observers.remove(observer);
    }

    public void clearObservers() {
        observers.clear();
    }

    public void publish(GameEvent event) {
        publish(event, null);
    }

    public void publish(GameEvent event, Object payload) {
        // Iterate over a snapshot to avoid ConcurrentModificationException when listeners change screens
        List<GameObserver> snapshot = new ArrayList<GameObserver>(observers);
        for (GameObserver observer : snapshot) {
            observer.onGameEvent(event, payload);
        }
    }
}
