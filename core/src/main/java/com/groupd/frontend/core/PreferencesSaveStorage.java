package com.groupd.frontend.core;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;

/**
 * LibGDX Preferences-backed implementation of SaveStorage.
 */
public class PreferencesSaveStorage implements SaveStorage {
    private static final String PREFS_NAME = "kliwan_groupd_save_v1";
    private Preferences preferences;

    private Preferences prefs() {
        if (preferences == null) {
            preferences = Gdx.app.getPreferences(PREFS_NAME);
        }
        return preferences;
    }

    @Override
    public boolean contains(String key) {
        return prefs().contains(key);
    }

    @Override
    public int getInteger(String key, int defaultValue) {
        return prefs().getInteger(key, defaultValue);
    }

    @Override
    public boolean getBoolean(String key, boolean defaultValue) {
        return prefs().getBoolean(key, defaultValue);
    }

    @Override
    public void putInteger(String key, int value) {
        prefs().putInteger(key, value);
    }

    @Override
    public void putBoolean(String key, boolean value) {
        prefs().putBoolean(key, value);
    }

    @Override
    public void flush() {
        prefs().flush();
    }
}
