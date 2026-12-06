package com.groupd.frontend.core;

/**
 * Abstraction over persistent key-value save storage.
 * Allows LibGDX Preferences in production and in-memory storage during unit tests.
 */
public interface SaveStorage {
    boolean contains(String key);
    int getInteger(String key, int defaultValue);
    boolean getBoolean(String key, boolean defaultValue);
    void putInteger(String key, int value);
    void putBoolean(String key, boolean value);
    void flush();

    default String getString(String key, String defaultValue) {
        return defaultValue;
    }

    default void putString(String key, String value) {
    }

    default float getFloat(String key, float defaultValue) {
        return defaultValue;
    }

    default void putFloat(String key, float value) {
    }
}
