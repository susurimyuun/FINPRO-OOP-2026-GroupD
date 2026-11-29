package com.groupd.frontend.entity.enemy;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.entity.enemy.movement.HorizontalMovementStrategy;
import com.groupd.frontend.observer.GameEvent;
import com.groupd.frontend.observer.GameEventBus;

/**
 * Final Boss (Stage 4): Buto Ijo — Indonesian Folklore Emerald Giant.
 * - 3 Phases, each with 50 HP (150 total HP):
 *     Phase 1: 50 HP, attacks player every 15.0 seconds
 *     Phase 2: 50 HP, attacks player every 10.0 seconds
 *     Phase 3: 50 HP, attacks player every  8.0 seconds
 * - Balanced so players never get stuck:
 *     - Fair attack damage (20 HP per hit -> player survives 4 hits)
 *     - Phase transitions stagger Buto Ijo and reset the hit timer to the new phase timer
 *     - Triggers shootable Sacred Revolver (2x DMG) drops at every 25 HP milestone
 */
public class ButoIjoBoss extends GroundEnemy {
    private int currentPhase;
    private int nextDropThreshold;
    private boolean pendingWeaponDrop;

    public ButoIjoBoss(float startCenterX, float startCenterY, HorizontalMovementStrategy strategy, Texture texture) {
        super(
            EnemyType.BOSS_BUTO_IJO,
            GameConfig.BOSS_TOTAL_HP,
            GameConfig.BOSS_PHASE1_HIT_TIMER,
            GameConfig.BOSS_PHASE1_SPEED / GameConfig.BASE_GROUND_SPEED,
            GameConfig.BOSS_ATTACK_DAMAGE,
            GameConfig.BOSS_SCORE,
            GameConfig.BOSS_WIDTH,
            GameConfig.BOSS_HEIGHT,
            startCenterX,
            startCenterY,
            strategy,
            texture
        );
        this.currentPhase = 1;
        this.nextDropThreshold = GameConfig.BOSS_TOTAL_HP - GameConfig.BOSS_DROP_HP_STEP; // 125
        this.pendingWeaponDrop = false;
    }

    @Override
    public String getDisplayName() {
        return "BUTO IJO (Phase " + currentPhase + "/" + GameConfig.BOSS_PHASES + ")";
    }

    @Override
    protected float getMinScale() {
        return GameConfig.BOSS_MIN_SCALE;
    }

    @Override
    protected float getMaxScale() {
        return GameConfig.BOSS_MAX_SCALE;
    }

    @Override
    protected void onDamaged(int damage, int previousHp, int newHp) {
        if (newHp <= 0) {
            return;
        }

        // Trigger balanced power-weapon drop every 25 HP lost (125, 100, 75, 50, 25)
        while (nextDropThreshold > 0 && newHp <= nextDropThreshold) {
            pendingWeaponDrop = true;
            nextDropThreshold -= GameConfig.BOSS_DROP_HP_STEP;
        }

        int targetPhase = computePhaseForHp(newHp);
        if (targetPhase > currentPhase) {
            currentPhase = targetPhase;
            applyPhaseBehavior(currentPhase);
            GameEventBus.getInstance().publish(GameEvent.BOSS_PHASE_CHANGED, this);
        }
    }

    private int computePhaseForHp(int hp) {
        int hpPerPhase = GameConfig.BOSS_HP_PER_PHASE;
        if (hp > hpPerPhase * 2) {
            return 1;
        } else if (hp > hpPerPhase) {
            return 2;
        } else {
            return 3;
        }
    }

    private void applyPhaseBehavior(int phase) {
        if (phase == 2) {
            setMaxHitTimer(GameConfig.BOSS_PHASE2_HIT_TIMER);
            setSpeedMultiplier(GameConfig.BOSS_PHASE2_SPEED / GameConfig.BASE_GROUND_SPEED);
        } else if (phase >= 3) {
            setMaxHitTimer(GameConfig.BOSS_PHASE3_HIT_TIMER);
            setSpeedMultiplier(GameConfig.BOSS_PHASE3_SPEED / GameConfig.BASE_GROUND_SPEED);
        } else {
            setMaxHitTimer(GameConfig.BOSS_PHASE1_HIT_TIMER);
            setSpeedMultiplier(GameConfig.BOSS_PHASE1_SPEED / GameConfig.BASE_GROUND_SPEED);
        }
        // Fair stagger on phase transition: resets attack countdown to the new phase's full timer
        resetHitTimer();
        clampInsideZone();
    }

    /**
     * Polled by GameplayScreen when the boss crosses a 25-HP threshold to spawn
     * a shootable Sacred Revolver (2x DMG) pickup so the boss fight stays engaging and balanced.
     */
    public boolean pollPendingWeaponDrop() {
        if (pendingWeaponDrop) {
            pendingWeaponDrop = false;
            return true;
        }
        return false;
    }

    public int getCurrentPhase() {
        return currentPhase;
    }

    public int getTotalPhases() {
        return GameConfig.BOSS_PHASES;
    }

    public int getPhaseMaxHp() {
        return GameConfig.BOSS_HP_PER_PHASE;
    }

    /**
     * Returns remaining HP inside the active phase [0..50].
     */
    public int getCurrentPhaseHp() {
        int hp = getCurrentHp();
        if (hp <= 0) {
            return 0;
        }
        int hpPerPhase = GameConfig.BOSS_HP_PER_PHASE;
        if (currentPhase == 1) {
            return Math.max(0, Math.min(hpPerPhase, hp - hpPerPhase * 2));
        } else if (currentPhase == 2) {
            return Math.max(0, Math.min(hpPerPhase, hp - hpPerPhase));
        } else {
            return Math.max(0, Math.min(hpPerPhase, hp));
        }
    }

    @Override
    public void render(SpriteBatch batch, Texture warningRingTex) {
        if (isDead()) {
            return;
        }

        // Phase enrage aura behind Buto Ijo (Phase 2 = fiery orange, Phase 3 = blazing crimson)
        if (warningRingTex != null && currentPhase >= 2) {
            float w = getScaledWidth();
            float h = getScaledHeight();
            float pulse = 0.65f + 0.35f * (float) Math.sin(getPulseTime() * (currentPhase == 3 ? 14f : 8f));
            float auraSize = Math.max(w, h) * (currentPhase == 3 ? 1.24f : 1.14f);
            if (currentPhase == 2) {
                batch.setColor(1.0f, 0.55f, 0.12f, 0.45f * pulse);
            } else {
                batch.setColor(1.0f, 0.12f, 0.15f, 0.65f * pulse);
            }
            batch.draw(warningRingTex, getCenterX() - auraSize * 0.5f, getCenterY() - auraSize * 0.5f, auraSize, auraSize);
            batch.setColor(Color.WHITE);
        }

        super.render(batch, warningRingTex);
    }
}
