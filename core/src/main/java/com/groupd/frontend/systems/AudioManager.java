
package com.groupd.frontend.systems;

import com.groupd.frontend.objects.monsters.MonsterType;

public class AudioManager {

    private static AudioManager instance;

    private float volume = 0.7f;
    private boolean muted = false;

    private AudioManager() {
    }

    public static AudioManager getInstance() {
        if (instance == null) {
            instance = new AudioManager();
        }
        return instance;
    }

    public long playMonsterSound(MonsterType type) {
        MonsterAssets assets = MonsterAssets.getInstance();

        if (muted || !assets.isMonsterLoaded(type)) {
            return -1L;
        }

        return assets.getSound(type).play(volume);
    }

    public void stopMonsterSound(MonsterType type) {
        MonsterAssets assets = MonsterAssets.getInstance();

        if (assets.isMonsterLoaded(type)) {
            assets.getSound(type).stop();
        }
    }

    public void setVolume(float volume) {
        this.volume = Math.max(0f, Math.min(volume, 1f));
    }

    public float getVolume() {
        return volume;
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
    }

    public boolean isMuted() {
        return muted;
    }
}

