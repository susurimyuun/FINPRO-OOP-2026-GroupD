package com.groupd.frontend.entity.enemy;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.groupd.frontend.core.AssetLoader;
import com.groupd.frontend.core.VisualEffectsAssets;
import com.groupd.frontend.entity.enemy.movement.HorizontalMovementStrategy;
import com.groupd.frontend.entity.enemy.movement.MovementStrategy;
import com.groupd.frontend.entity.player.Player;
import com.groupd.frontend.observer.GameEvent;
import com.groupd.frontend.observer.GameEventBus;

/**
 * Abstract base class for all KLIWON enemies (Abstraction & Inheritance).
 * Manages HP, hitTimer countdown, consistent entity sizing, strict zone clamping,
 * grounded horror animations (eerie materialization, crisp hit recoil, restrained
 * levitation/stride, flipX, low-HP flicker, strike telegraph), GLSL white hit-flash
 * shader, and the "Hit Player" attack behavior when hitTimer reaches 0.
 */
public abstract class Enemy {
    private static final float HIT_FLASH_DURATION = 0.11f;
    private static final float RECOIL_DURATION = 0.12f;
    private static final float SPAWN_MATERIALIZE_DURATION = 0.34f;

    private final EnemyType type;
    private final int maxHp;
    private int currentHp;

    private float maxHitTimer;
    private float currentHitTimer;

    private float baseSpeed;
    private float speedMultiplier;
    private final int attackDamage;
    private final int scoreValue;

    private final float baseWidth;
    private final float baseHeight;

    private float centerX;
    private float centerY;

    private final Rectangle zoneBounds;
    private final Rectangle cachedHitbox;
    private final MovementStrategy movementStrategy;
    private final Texture texture;

    private float hitFlashTimer;
    private float pulseTime;
    private float spawnAge;
    private float squashTimer;
    private float animClock;

    protected Enemy(
            EnemyType type,
            int maxHp,
            float maxHitTimer,
            float baseSpeed,
            float speedMultiplier,
            int attackDamage,
            int scoreValue,
            float baseWidth,
            float baseHeight,
            float startCenterX,
            float startCenterY,
            Rectangle zoneBounds,
            MovementStrategy movementStrategy,
            Texture texture) {
        this.type = type;
        this.maxHp = maxHp;
        this.currentHp = maxHp;
        this.maxHitTimer = maxHitTimer;
        this.currentHitTimer = maxHitTimer;
        this.baseSpeed = baseSpeed;
        this.speedMultiplier = speedMultiplier;
        this.attackDamage = attackDamage;
        this.scoreValue = scoreValue;
        this.baseWidth = baseWidth;
        this.baseHeight = baseHeight;
        this.centerX = startCenterX;
        this.centerY = startCenterY;
        this.zoneBounds = new Rectangle(zoneBounds);
        this.cachedHitbox = new Rectangle();
        this.movementStrategy = movementStrategy;
        this.texture = texture;
        this.hitFlashTimer = 0f;
        this.pulseTime = 0f;
        this.spawnAge = 0f;
        this.squashTimer = 0f;
        this.animClock = MathUtils.random(0f, MathUtils.PI2);
        clampInsideZone();
    }

    public abstract String getDisplayName();

    public void update(float delta, Player player) {
        if (isDead() || delta <= 0f) {
            return;
        }

        pulseTime += delta;
        spawnAge += delta;
        animClock += delta;
        if (hitFlashTimer > 0f) {
            hitFlashTimer = Math.max(0f, hitFlashTimer - delta);
        }
        if (squashTimer > 0f) {
            squashTimer = Math.max(0f, squashTimer - delta);
        }

        // Countdown hitTimer -> triggers attackPlayer when reaching 0
        currentHitTimer = Math.max(0f, currentHitTimer - delta);

        // Apply movement strategy strictly within zone
        if (movementStrategy != null) {
            movementStrategy.move(this, delta, zoneBounds);
        }

        // Guarantee full sprite remains inside its assigned Air or Ground zone
        clampInsideZone();

        // Hit timer reached 0: execute "Hit Player" action
        if (currentHitTimer <= 0f) {
            attackPlayer(player);
            // Reset approach cycle so the player must still eliminate this enemy
            currentHitTimer = maxHitTimer;
            clampInsideZone();
        }
    }

    /**
     * Performs the "Hit Player" attack when hitTimer reaches 0.
     */
    public void attackPlayer(Player player) {
        if (player != null && !player.isDead()) {
            player.takeDamage(attackDamage);
        }
        GameEventBus.getInstance().publish(GameEvent.ENEMY_HIT_PLAYER, this);
    }

    /**
     * Applies shot damage to this enemy.
     * @return true if this shot killed the enemy.
     */
    public boolean takeShot(int damage) {
        if (isDead() || damage <= 0) {
            return false;
        }
        int previousHp = currentHp;
        currentHp = Math.max(0, currentHp - damage);
        hitFlashTimer = HIT_FLASH_DURATION;
        squashTimer = RECOIL_DURATION;
        onDamaged(damage, previousHp, currentHp);
        GameEventBus.getInstance().publish(GameEvent.SHOT_HIT, this);
        if (isDead()) {
            GameEventBus.getInstance().publish(GameEvent.ENEMY_KILLED, this);
            return true;
        }
        return false;
    }

    /**
     * Polymorphic hook invoked whenever this enemy takes damage (used by multi-phase bosses).
     */
    protected void onDamaged(int damage, int previousHp, int newHp) {
        // Default enemies have single-phase behavior
    }

    protected void setMaxHitTimer(float maxHitTimer) {
        this.maxHitTimer = maxHitTimer;
    }

    protected void resetHitTimer() {
        this.currentHitTimer = this.maxHitTimer;
    }

    protected void addHitTimerBonus(float extraSeconds) {
        if (extraSeconds > 0f) {
            this.currentHitTimer = Math.min(this.maxHitTimer, this.currentHitTimer + extraSeconds);
        }
    }

    protected void setBaseSpeed(float baseSpeed) {
        this.baseSpeed = baseSpeed;
    }

    protected void setSpeedMultiplier(float speedMultiplier) {
        this.speedMultiplier = speedMultiplier;
    }

    protected float getPulseTime() {
        return pulseTime;
    }

    public float getApproachProgress() {
        if (maxHitTimer <= 0f) {
            return 1f;
        }
        float ratio = currentHitTimer / maxHitTimer;
        return Math.max(0f, Math.min(1f, 1f - ratio));
    }

    public float getApproachScale() {
        return 1.0f;
    }

    public float getScaledWidth() {
        return baseWidth;
    }

    public float getScaledHeight() {
        return baseHeight;
    }

    public void clampInsideZone() {
        float halfW = getScaledWidth() * 0.5f;
        float halfH = getScaledHeight() * 0.5f;

        float minX = zoneBounds.x + halfW;
        float maxX = zoneBounds.x + zoneBounds.width - halfW;
        float minY = zoneBounds.y + halfH;
        float maxY = zoneBounds.y + zoneBounds.height - halfH;

        if (minX <= maxX) {
            centerX = Math.max(minX, Math.min(maxX, centerX));
        } else {
            centerX = zoneBounds.x + zoneBounds.width * 0.5f;
        }

        if (minY <= maxY) {
            centerY = Math.max(minY, Math.min(maxY, centerY));
        } else {
            centerY = zoneBounds.y + zoneBounds.height * 0.5f;
        }
    }

    public Rectangle getBounds() {
        float w = getScaledWidth();
        float h = getScaledHeight();
        cachedHitbox.set(centerX - w * 0.5f, centerY - h * 0.5f, w, h);
        return cachedHitbox;
    }

    public boolean containsPoint(float worldX, float worldY) {
        return !isDead() && getBounds().contains(worldX, worldY);
    }

    public boolean isFacingLeft() {
        if (movementStrategy instanceof HorizontalMovementStrategy) {
            return ((HorizontalMovementStrategy) movementStrategy).getDirection() < 0f;
        }
        return false;
    }

    public boolean isAirUnit() {
        return this instanceof AirEnemy;
    }

    public Texture getTexture() {
        return texture;
    }

    public void render(SpriteBatch batch, Texture warningRingTex) {
        if (isDead() || texture == null) {
            return;
        }

        float w = getScaledWidth();
        float h = getScaledHeight();
        float drawX = centerX - w * 0.5f;
        float drawY = centerY - h * 0.5f;

        // Additive danger halo when hit timer is under 35% remaining
        float progress = getApproachProgress();
        float lungeScale = 1f;
        float tenseJitterX = 0f;
        if (progress >= 0.65f) {
            float urgency = (progress - 0.65f) / 0.35f;
            float pulse = 0.55f + 0.45f * MathUtils.sin(pulseTime * (12f + 8f * urgency));
            if (warningRingTex != null) {
                float ringSize = Math.max(w, h) * (1.06f + 0.14f * urgency);
                batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
                batch.setColor(0.95f, 0.16f - 0.08f * urgency, 0.12f, (0.34f + 0.54f * urgency) * pulse);
                batch.draw(warningRingTex, centerX - ringSize * 0.5f, centerY - ringSize * 0.5f, ringSize, ringSize);
                batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
            }
            // Restrained ominous strike lean & tense micro-tremor in final 0.40s
            if (currentHitTimer <= 0.40f) {
                float lungeT = 1f - MathUtils.clamp(currentHitTimer / 0.40f, 0f, 1f);
                lungeScale = 1f + 0.06f * Interpolation.pow2In.apply(lungeT);
                tenseJitterX = MathUtils.sin(pulseTime * 58f) * 1.6f * lungeT;
            }
        }

        // Eerie dark materialization (fade in with subtle scale settle — no cartoonish bounce)
        float spawnT = MathUtils.clamp(spawnAge / SPAWN_MATERIALIZE_DURATION, 0f, 1f);
        float spawnEase = Interpolation.pow2Out.apply(spawnT);
        float spawnScale = MathUtils.lerp(0.94f, 1.0f, spawnEase);

        // Crisp physical recoil shudder on hit (no rubbery cartoon squash-and-stretch)
        float recoilX = 0f;
        if (squashTimer > 0f) {
            float decay = squashTimer / RECOIL_DURATION;
            recoilX = MathUtils.sin(squashTimer * 78f) * 3.8f * decay;
        }

        // Grounded, eerie locomotion drift (subtle levitation for air, heavy stride for ground)
        boolean lowHp = !type.isBoss() && currentHp == 1 && maxHp > 1;
        boolean airUnit = isAirUnit();
        float bobY = airUnit
                ? MathUtils.sin(animClock * 2.0f) * 3.0f
                : Math.abs(MathUtils.sin(animClock * 3.6f)) * 1.4f;
        float tiltDeg = airUnit
                ? MathUtils.cos(animClock * 2.0f) * 1.4f
                : MathUtils.sin(animClock * 3.6f) * 0.9f;

        // GLSL white hit-flash shader (graceful tint fallback if shader unavailable)
        VisualEffectsAssets vfxAssets = AssetLoader.getInstance().getVfxAssets();
        ShaderProgram flashShader = vfxAssets != null ? vfxAssets.getHitFlashShader() : null;
        float flashAmount = MathUtils.clamp(hitFlashTimer / HIT_FLASH_DURATION, 0f, 1f);
        boolean useShader = flashAmount > 0.01f && flashShader != null;

        float lowHpAlpha = lowHp ? (0.80f + 0.20f * MathUtils.sin(pulseTime * 15f)) : 1.0f;
        if (useShader) {
            batch.setShader(flashShader);
            flashShader.setUniformf("u_flash", flashAmount);
            batch.setColor(1f, 1f, 1f, spawnEase);
        } else if (flashAmount > 0.01f) {
            batch.setColor(1f, 0.55f, 0.55f, spawnEase);
        } else if (lowHp) {
            batch.setColor(0.95f, 0.84f, 0.84f, spawnEase * lowHpAlpha);
        } else {
            batch.setColor(1f, 1f, 1f, spawnEase);
        }

        batch.draw(
                texture,
                drawX + recoilX + tenseJitterX, drawY + bobY,
                w * 0.5f, h * 0.5f,
                w, h,
                spawnScale * lungeScale, spawnScale * lungeScale,
                tiltDeg,
                0, 0, texture.getWidth(), texture.getHeight(),
                isFacingLeft(), false);

        if (useShader) {
            batch.setShader(null);
        }

        // Compact strike-imminent danger bar under regular enemies in their final 35%
        if (!type.isBoss() && progress >= 0.65f) {
            Texture pixel = AssetLoader.getInstance().getWhitePixel();
            if (pixel != null) {
                float barW = Math.max(44f, w * 0.68f);
                float barH = 5f;
                float barX = centerX - barW * 0.5f;
                float barY = drawY - 10f;
                float remRatio = MathUtils.clamp(currentHitTimer / Math.max(0.01f, maxHitTimer * 0.35f), 0f, 1f);
                batch.setColor(0.06f, 0.04f, 0.08f, 0.82f);
                batch.draw(pixel, barX - 1f, barY - 1f, barW + 2f, barH + 2f);
                batch.setColor(1.0f, 0.25f + 0.55f * remRatio, 0.16f, 0.95f);
                batch.draw(pixel, barX, barY, barW * (1f - remRatio), barH);
            }
        }
        batch.setColor(Color.WHITE);
    }

    public boolean isDead() { return currentHp <= 0; }
    public EnemyType getType() { return type; }
    public int getMaxHp() { return maxHp; }
    public int getCurrentHp() { return currentHp; }
    public float getMaxHitTimer() { return maxHitTimer; }
    public float getCurrentHitTimer() { return currentHitTimer; }
    public float getBaseSpeed() { return baseSpeed; }
    public float getSpeedMultiplier() { return speedMultiplier; }
    public float getEffectiveSpeed() { return baseSpeed * speedMultiplier; }
    public int getAttackDamage() { return attackDamage; }
    public int getScoreValue() { return scoreValue; }
    public float getCenterX() { return centerX; }
    public void setCenterX(float centerX) { this.centerX = centerX; }
    public float getCenterY() { return centerY; }
    public void setCenterY(float centerY) { this.centerY = centerY; }
    public Rectangle getZoneBounds() { return new Rectangle(zoneBounds); }
    public Rectangle getZoneBounds(Rectangle out) { return out.set(zoneBounds); }
    public MovementStrategy getMovementStrategy() { return movementStrategy; }
}
