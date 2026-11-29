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
}
