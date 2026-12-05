package com.groupd.frontend.core;

import com.badlogic.gdx.audio.Sound;
import com.groupd.frontend.entity.enemy.Enemy;
import com.groupd.frontend.observer.GameEvent;
import com.groupd.frontend.observer.GameObserver;

import java.util.Random;

/**
 * Observes domain events on GameEventBus and plays matching sound effects
 * loaded by AssetLoader.
 */
public class AudioManager implements GameObserver {
    private static final float SHOOT_VOLUME = 0.75f;
    private static final float MONSTER_HIT_VOLUME = 0.85f;
    private static final float MONSTER_DEAD_VOLUME = 0.90f;
    private static final float PLAYER_HIT_VOLUME = 0.85f;
    private static final float PLAYER_DEAD_VOLUME = 0.95f;

    private final Random random = new Random();

    @Override
    public void onGameEvent(GameEvent event, Object payload) {
        AssetLoader assets = AssetLoader.getInstance();
        if (event == GameEvent.PLAYER_SHOT) {
            playSound(assets.getShootSound(), SHOOT_VOLUME);
        } else if (event == GameEvent.SHOT_HIT) {
            // Skip monster_hit on killing blow so monster_dead plays cleanly
            if (payload instanceof Enemy && ((Enemy) payload).isDead()) {
                return;
            }
            playSound(assets.getMonsterHitSound(), MONSTER_HIT_VOLUME);
        } else if (event == GameEvent.ENEMY_KILLED) {
            playSound(assets.getMonsterDeadSound(), MONSTER_DEAD_VOLUME);
        } else if (event == GameEvent.PLAYER_DAMAGED) {
            Sound playerHit = random.nextBoolean() ? assets.getPlayerHit1Sound() : assets.getPlayerHit2Sound();
            playSound(playerHit, PLAYER_HIT_VOLUME);
        } else if (event == GameEvent.PLAYER_DIED) {
            playSound(assets.getPlayerDeadSound(), PLAYER_DEAD_VOLUME);
        }
    }

    private void playSound(Sound sound, float volume) {
        if (sound != null) {
            sound.play(volume);
        }
    }
}
