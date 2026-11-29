package com.groupd.frontend.entity.enemy;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.entity.enemy.movement.MovementStrategy;
import com.groupd.frontend.entity.player.Player;
import com.groupd.frontend.observer.GameEvent;
import com.groupd.frontend.observer.GameEventBus;

/**
 * Abstract base class for all KLIWAN enemies (Abstraction & Inheritance).
 * Manages HP, hitTimer countdown, pseudo-3D approach scaling, strict zone clamping,
 * hit detection, and the "Hit Player" attack behavior when hitTimer reaches 0.
 */
public abstract class Enemy {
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
        clampInsideZone();
    }

    public abstract String getDisplayName();

    public void update(float delta, Player player) {
        if (isDead() || delta <= 0f) {
            return;
        }

        pulseTime += delta;
        if (hitFlashTimer > 0f) {
            hitFlashTimer = Math.max(0f, hitFlashTimer - delta);
        }

        // Countdown hitTimer -> causes approach scale to grow toward player
        currentHitTimer = Math.max(0f, currentHitTimer - delta);

        // Apply movement strategy strictly within zone
        if (movementStrategy != null) {
            movementStrategy.move(this, delta, zoneBounds);
        }

        // Guarantee full scaled sprite remains inside its assigned Air or Ground zone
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
        hitFlashTimer = 0.14f;
        onDamaged(damage, previousHp, currentHp);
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

    protected float getMinScale() {
        return GameConfig.ENEMY_MIN_SCALE;
    }

    protected float getMaxScale() {
        return GameConfig.ENEMY_MAX_SCALE;
    }

    protected void setMaxHitTimer(float maxHitTimer) {
        this.maxHitTimer = maxHitTimer;
    }

    protected void resetHitTimer() {
        this.currentHitTimer = this.maxHitTimer;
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

    /**
     * Progress of the enemy approaching the player in [0.0, 1.0].
     * 0.0 when freshly spawned (hitTimer == maxHitTimer), 1.0 right before hitting player.
     */
    public float getApproachProgress() {
        if (maxHitTimer <= 0f) {
            return 1f;
        }
        float ratio = currentHitTimer / maxHitTimer;
        return Math.max(0f, Math.min(1f, 1f - ratio));
    }

    /**
     * Visual & hitbox scale smoothly growing larger as hitTimer approaches 0.
     */
    public float getApproachScale() {
        float minScale = getMinScale();
        float maxScale = getMaxScale();
        return minScale + (maxScale - minScale) * getApproachProgress();
    }

    public float getScaledWidth() {
        return baseWidth * getApproachScale();
    }

    public float getScaledHeight() {
        return baseHeight * getApproachScale();
    }

    /**
     * Clamps the enemy's center position so its entire scaled bounding box stays strictly
     * inside zoneBounds (never crossing between Air Zone and Ground Zone).
     */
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

    /**
     * Renders the enemy sprite scaled by hitTimer progress.
     * Note: Enemy health bars are intentionally hidden to maintain suspense/tension.
     */
    public void render(SpriteBatch batch, Texture warningRingTex) {
        if (isDead() || texture == null) {
            return;
        }

        float w = getScaledWidth();
        float h = getScaledHeight();
        float drawX = centerX - w * 0.5f;
        float drawY = centerY - h * 0.5f;

        // Subtle danger halo when hit timer is under 35% remaining
        float progress = getApproachProgress();
        if (warningRingTex != null && progress >= 0.65f) {
            float urgency = (progress - 0.65f) / 0.35f;
            float pulse = 0.55f + 0.45f * (float) Math.sin(pulseTime * 18f);
            float ringSize = Math.max(w, h) * (1.08f + 0.14f * urgency);
            batch.setColor(1f, 0.2f, 0.15f, (0.35f + 0.55f * urgency) * pulse);
            batch.draw(warningRingTex, centerX - ringSize * 0.5f, centerY - ringSize * 0.5f, ringSize, ringSize);
        }

        if (hitFlashTimer > 0f) {
            batch.setColor(1f, 0.55f, 0.55f, 1f);
        } else {
            batch.setColor(Color.WHITE);
        }
        batch.draw(texture, drawX, drawY, w, h);
        batch.setColor(Color.WHITE);
    }

    public boolean isDead() {
        return currentHp <= 0;
    }

    public EnemyType getType() {
        return type;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getCurrentHp() {
        return currentHp;
    }

    public float getMaxHitTimer() {
        return maxHitTimer;
    }

    public float getCurrentHitTimer() {
        return currentHitTimer;
    }

    public float getBaseSpeed() {
        return baseSpeed;
    }

    public float getSpeedMultiplier() {
        return speedMultiplier;
    }

    public float getEffectiveSpeed() {
        return baseSpeed * speedMultiplier;
    }

    public int getAttackDamage() {
        return attackDamage;
    }

    public int getScoreValue() {
        return scoreValue;
    }

    public float getCenterX() {
        return centerX;
    }

    public void setCenterX(float centerX) {
        this.centerX = centerX;
    }

    public float getCenterY() {
        return centerY;
    }

    public void setCenterY(float centerY) {
        this.centerY = centerY;
    }

    public Rectangle getZoneBounds() {
        return new Rectangle(zoneBounds);
    }

    public MovementStrategy getMovementStrategy() {
        return movementStrategy;
    }
}
