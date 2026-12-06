package com.groupd.frontend.entity.enemy;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.entity.enemy.movement.BossEnrageMovementStrategy;
import com.groupd.frontend.entity.enemy.movement.HorizontalMovementStrategy;
import com.groupd.frontend.entity.player.Player;
import com.groupd.frontend.observer.GameEvent;
import com.groupd.frontend.observer.GameEventBus;

/**
 * Final Boss (Stage 4): Buto Ijo — Indonesian Folklore Emerald Giant.
 * Features 3 escalating phases (50 HP each), dash/feint movement escalation,
 * periodic Sacred Revolver drops, and an interruptible charge stagger mechanic
 * in Phases 2 & 3.
 */
public class ButoIjoBoss extends GroundEnemy {
    private int currentPhase;
    private int nextDropThreshold;
    private boolean pendingWeaponDrop;
    private int chargeInterruptHits;
    private float staggerFlashTimer;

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
                texture);
        this.currentPhase = 1;
        this.nextDropThreshold = GameConfig.BOSS_TOTAL_HP - GameConfig.BOSS_DROP_HP_STEP;
        this.pendingWeaponDrop = false;
        this.chargeInterruptHits = 0;
        this.staggerFlashTimer = 0f;
    }

    @Override
    public String getDisplayName() {
        return "BUTO IJO (Phase " + currentPhase + "/" + GameConfig.BOSS_PHASES + ")";
    }

    @Override
    public void update(float delta, Player player) {
        if (staggerFlashTimer > 0f && delta > 0f) {
            staggerFlashTimer = Math.max(0f, staggerFlashTimer - delta);
        }
        super.update(delta, player);
    }

    @Override
    public void attackPlayer(Player player) {
        this.chargeInterruptHits = 0;
        super.attackPlayer(player);
    }

    @Override
    protected void onDamaged(int damage, int previousHp, int newHp) {
        if (newHp <= 0) {
            return;
        }

        while (nextDropThreshold > 0 && newHp <= nextDropThreshold) {
            pendingWeaponDrop = true;
            nextDropThreshold -= GameConfig.BOSS_DROP_HP_STEP;
        }

        int targetPhase = computePhaseForHp(newHp);
        if (targetPhase > currentPhase) {
            currentPhase = targetPhase;
            applyPhaseBehavior(currentPhase);
            GameEventBus.getInstance().publish(GameEvent.BOSS_PHASE_CHANGED, this);
            return;
        }

        // Phase 2 & 3 interruptible charge: landing rapid shots in the final 2.2s staggers Buto Ijo
        if (isChargingStrike()) {
            chargeInterruptHits++;
            if (chargeInterruptHits >= GameConfig.BOSS_STAGGER_HITS_REQUIRED) {
                chargeInterruptHits = 0;
                staggerFlashTimer = 0.60f;
                addHitTimerBonus(GameConfig.BOSS_STAGGER_PUSHBACK);
                GameEventBus.getInstance().publish(GameEvent.BOSS_STAGGERED, this);
            }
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
        this.chargeInterruptHits = 0;
        if (getMovementStrategy() instanceof BossEnrageMovementStrategy) {
            ((BossEnrageMovementStrategy) getMovementStrategy()).setPhase(phase);
        }
        resetHitTimer();
        clampInsideZone();
    }

    public boolean isChargingStrike() {
        return currentPhase >= 2 && !isDead() && getCurrentHitTimer() <= GameConfig.BOSS_STAGGER_WINDOW;
    }

    public int getChargeInterruptHits() { return chargeInterruptHits; }
    public int getChargeInterruptRequired() { return GameConfig.BOSS_STAGGER_HITS_REQUIRED; }

    public boolean pollPendingWeaponDrop() {
        if (pendingWeaponDrop) {
            pendingWeaponDrop = false;
            return true;
        }
        return false;
    }

    public int getCurrentPhase() { return currentPhase; }
    public int getTotalPhases() { return GameConfig.BOSS_PHASES; }
    public int getPhaseMaxHp() { return GameConfig.BOSS_HP_PER_PHASE; }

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

        if (warningRingTex != null && (currentPhase >= 2 || staggerFlashTimer > 0f)) {
            float w = getScaledWidth();
            float h = getScaledHeight();
            float pulse = 0.65f + 0.35f * MathUtils.sin(getPulseTime() * (currentPhase == 3 ? 16f : 9f));
            float auraSize = Math.max(w, h) * (isChargingStrike() ? 1.40f : (currentPhase == 3 ? 1.28f : 1.18f));
            batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
            if (staggerFlashTimer > 0f) {
                batch.setColor(0.35f, 0.96f, 1.0f, 0.85f * (staggerFlashTimer / 0.60f));
            } else if (isChargingStrike()) {
                batch.setColor(1.0f, 0.82f, 0.16f, 0.78f * pulse);
            } else if (currentPhase == 2) {
                batch.setColor(1.0f, 0.55f, 0.12f, 0.52f * pulse);
            } else {
                batch.setColor(1.0f, 0.14f, 0.16f, 0.72f * pulse);
            }
            batch.draw(warningRingTex, getCenterX() - auraSize * 0.5f, getCenterY() - auraSize * 0.5f, auraSize,
                    auraSize);
            batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            batch.setColor(Color.WHITE);
        }

        super.render(batch, warningRingTex);
    }
}
