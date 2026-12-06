package com.groupd.frontend.core;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.math.MathUtils;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.entity.enemy.Enemy;
import com.groupd.frontend.observer.GameEvent;
import com.groupd.frontend.observer.GameObserver;

import java.util.Random;

/**
 * Observes domain events on GameEventBus to play spatialized, pitch-varied SFX
 * and manages looping Pelog-inspired night/boss BGM with persisted audio settings.
 */
public class AudioManager implements GameObserver {
    private static final float SHOOT_VOLUME = 0.72f;
    private static final float MONSTER_HIT_VOLUME = 0.82f;
    private static final float MONSTER_DEAD_VOLUME = 0.88f;
    private static final float PLAYER_HIT_VOLUME = 0.85f;
    private static final float PLAYER_DEAD_VOLUME = 0.92f;
    private static final float RELOAD_VOLUME = 0.68f;
    private static final float COUNTDOWN_VOLUME = 0.65f;
    private static final float PICKUP_VOLUME = 0.72f;
    private static final float BOSS_EVENT_VOLUME = 0.86f;
    private static final float UI_VOLUME = 0.45f;

    public enum MusicTrack {
        NONE,
        MAIN_MENU,
        NIGHT,
        BOSS,
        STAGE_CLEAR
    }

    private final Random random = new Random();
    private boolean muted;
    private float sfxVolume;
    private float bgmVolume;

    private float lastShotWorldX = GameConfig.WORLD_WIDTH * 0.5f;
    private boolean specialWeaponActive = false;
    private int comboStreak = 0;

    private MusicTrack desiredTrack = MusicTrack.NONE;
    private Music activeMusic = null;

    public AudioManager() {
        if (Gdx.app != null) {
            SaveManager save = SaveManager.getInstance();
            this.muted = save.isAudioMuted();
            this.sfxVolume = save.getSfxVolume();
            this.bgmVolume = save.getBgmVolume();
        } else {
            this.muted = false;
            this.sfxVolume = 1.0f;
            this.bgmVolume = 0.42f;
        }
    }

    public boolean isMuted() {
        return muted;
    }

    public void setMuted(boolean muted) {
        this.muted = muted;
        if (Gdx.app != null) {
            SaveManager.getInstance().setAudioMuted(muted);
        }
        applyMusicState();
    }

    public void toggleMute() {
        setMuted(!muted);
    }

    public float getSfxVolume() {
        return sfxVolume;
    }

    public void setSfxVolume(float volume) {
        this.sfxVolume = MathUtils.clamp(volume, 0f, 1f);
        if (Gdx.app != null) {
            SaveManager.getInstance().setSfxVolume(this.sfxVolume);
        }
    }

    public float getBgmVolume() {
        return bgmVolume;
    }

    public void setBgmVolume(float volume) {
        this.bgmVolume = MathUtils.clamp(volume, 0f, 1f);
        if (Gdx.app != null) {
            SaveManager.getInstance().setBgmVolume(this.bgmVolume);
        }
        applyMusicState();
    }

    public void cycleSfxVolume() {
        setSfxVolume(stepVolume(sfxVolume));
        playUiClick();
    }

    public void cycleBgmVolume() {
        setBgmVolume(stepVolume(bgmVolume));
        playUiClick();
    }

    private float stepVolume(float current) {
        if (current >= 0.90f) return 0.0f;
        if (current < 0.20f) return 0.25f;
        if (current < 0.45f) return 0.50f;
        if (current < 0.70f) return 0.75f;
        return 1.0f;
    }

    public void setShotContext(float worldX, boolean specialWeaponActive) {
        this.lastShotWorldX = worldX;
        this.specialWeaponActive = specialWeaponActive;
    }

    public void setComboStreak(int comboStreak) {
        this.comboStreak = Math.max(0, comboStreak);
    }

    public void playMusic(MusicTrack track) {
        if (track == null) {
            track = MusicTrack.NONE;
        }
        if (desiredTrack == track && activeMusic != null) {
            applyMusicState();
            return;
        }
        desiredTrack = track;
        if (activeMusic != null) {
            activeMusic.stop();
            activeMusic = null;
        }
        AssetLoader assets = AssetLoader.getInstance();
        if (track == MusicTrack.MAIN_MENU) {
            activeMusic = assets.getBgmMainMenuMusic();
        } else if (track == MusicTrack.NIGHT) {
            activeMusic = assets.getBgmNightMusic();
        } else if (track == MusicTrack.BOSS) {
            activeMusic = assets.getBgmBossMusic();
        } else if (track == MusicTrack.STAGE_CLEAR) {
            activeMusic = assets.getStageClearMusic();
        }
        applyMusicState();
    }

    public void stopMusic() {
        desiredTrack = MusicTrack.NONE;
        if (activeMusic != null) {
            activeMusic.stop();
            activeMusic = null;
        }
    }

    private void applyMusicState() {
        if (activeMusic == null) {
            return;
        }
        if (muted || bgmVolume <= 0.01f) {
            if (activeMusic.isPlaying()) {
                activeMusic.pause();
            }
        } else {
            activeMusic.setVolume(bgmVolume);
            activeMusic.setLooping(true);
            if (!activeMusic.isPlaying()) {
                activeMusic.play();
            }
        }
    }

    public void playUiClick() {
        playCenter(AssetLoader.getInstance().getUiClickSound(), UI_VOLUME, 1.0f);
    }

    @Override
    public void onGameEvent(GameEvent event, Object payload) {
        AssetLoader assets = AssetLoader.getInstance();

        if (event == GameEvent.WEAPON_PICKUP_COLLECTED) {
            specialWeaponActive = true;
            playCenter(assets.getPickupEquipSound(), PICKUP_VOLUME, 1.0f);
            return;
        }
        if (event == GameEvent.WEAPON_EXPIRED) {
            specialWeaponActive = false;
            playCenter(assets.getReloadSound(), RELOAD_VOLUME * 0.85f, 0.85f);
            return;
        }
        if (event == GameEvent.TACTICAL_PICKUP_COLLECTED) {
            playCenter(assets.getPickupEquipSound(), PICKUP_VOLUME, 1.15f);
            return;
        }
        if (event == GameEvent.WEAPON_DROPPED || event == GameEvent.TACTICAL_PICKUP_DROPPED) {
            playCenter(assets.getPickupDropSound(), PICKUP_VOLUME * 0.85f, 1.0f);
            return;
        }
        if (event == GameEvent.SHOT_MISSED
                || event == GameEvent.PLAYER_DAMAGED
                || event == GameEvent.PLAYER_DIED) {
            comboStreak = 0;
        }

        if (event == GameEvent.PLAYER_SHOT) {
            float basePitch = specialWeaponActive ? 0.78f : 1.0f;
            playSpatial(assets.getShootSound(), SHOOT_VOLUME, lastShotWorldX, basePitch);
        } else if (event == GameEvent.SHOT_HIT) {
            if (!(payload instanceof Enemy)) {
                return;
            }
            Enemy enemy = (Enemy) payload;
            if (enemy.isDead()) {
                return;
            }
            float comboPitch = 1.0f + Math.min(comboStreak, 10) * 0.03f;
            playSpatial(assets.getMonsterHitSound(), MONSTER_HIT_VOLUME, enemy.getCenterX(), comboPitch);
        } else if (event == GameEvent.ENEMY_KILLED) {
            float enemyX = payload instanceof Enemy ? ((Enemy) payload).getCenterX() : lastShotWorldX;
            playSpatial(assets.getMonsterDeadSound(), MONSTER_DEAD_VOLUME, enemyX, 0.95f);
        } else if (event == GameEvent.PLAYER_DAMAGED) {
            Sound playerHit = random.nextBoolean() ? assets.getPlayerHit1Sound() : assets.getPlayerHit2Sound();
            playSpatial(playerHit, PLAYER_HIT_VOLUME, GameConfig.WORLD_WIDTH * 0.5f, 0.98f);
        } else if (event == GameEvent.PLAYER_DIED) {
            playSpatial(assets.getPlayerDeadSound(), PLAYER_DEAD_VOLUME, GameConfig.WORLD_WIDTH * 0.5f, 0.94f);
        } else if (event == GameEvent.RELOAD_STARTED) {
            playCenter(assets.getReloadSound(), RELOAD_VOLUME, 1.0f);
        } else if (event == GameEvent.SHOT_BLOCKED_RELOADING || event == GameEvent.RELOAD_BLOCKED_FULL) {
            playCenter(assets.getEmptyClickSound(), RELOAD_VOLUME * 0.8f, 1.0f);
        } else if (event == GameEvent.COUNTDOWN_TICK) {
            int count = payload instanceof Integer ? ((Integer) payload).intValue() : 3;
            float pitch = count == 1 ? 1.18f : (count == 2 ? 1.06f : 0.96f);
            playCenter(assets.getCountdownTickSound(), COUNTDOWN_VOLUME, pitch);
        } else if (event == GameEvent.STAGE_STARTED) {
            playCenter(assets.getCountdownGoSound(), COUNTDOWN_VOLUME * 1.1f, 1.0f);
        } else if (event == GameEvent.BOSS_PHASE_CHANGED) {
            playCenter(assets.getBossRoarSound(), BOSS_EVENT_VOLUME, 1.0f);
        } else if (event == GameEvent.BOSS_STAGGERED) {
            playCenter(assets.getBossStaggerSound(), BOSS_EVENT_VOLUME, 1.0f);
        } else if (event == GameEvent.STAGE_CLEARED || event == GameEvent.GAME_WON) {
            playMusic(MusicTrack.STAGE_CLEAR);
        } else if (event == GameEvent.UI_CLICK) {
            playUiClick();
        }
    }

    public void playCenter(Sound sound, float volume, float basePitch) {
        if (sound == null || muted || sfxVolume <= 0.01f) {
            return;
        }
        float effectiveVol = MathUtils.clamp(volume * sfxVolume, 0f, 1f);
        float pitch = MathUtils.clamp(basePitch, 0.5f, 2.0f);
        sound.play(effectiveVol, pitch, 0f);
    }

    public void playSpatial(Sound sound, float volume, float worldX, float basePitch) {
        if (sound == null || muted || sfxVolume <= 0.01f) {
            return;
        }
        float effectiveVol = MathUtils.clamp(volume * sfxVolume, 0f, 1f);
        float pan = MathUtils.clamp((worldX / GameConfig.WORLD_WIDTH) * 2f - 1f, -0.85f, 0.85f);
        float jitter = (random.nextFloat() * 2f - 1f) * 0.07f;
        float pitch = MathUtils.clamp(basePitch + jitter, 0.5f, 2.0f);
        sound.play(effectiveVol, pitch, pan);
    }
}
