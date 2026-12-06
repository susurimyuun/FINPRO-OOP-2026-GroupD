package com.groupd.frontend.entity.player;

import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.observer.GameEvent;
import com.groupd.frontend.observer.GameEventBus;

/**
 * Represents the stationary exorcist player with health, original weapon,
 * and support for temporary dropped power weapons (5s active timer).
 */
public class Player {
    private final int maxHp;
    private int currentHp;
    private final Weapon defaultWeapon;
    private Weapon activeWeapon;
    private float specialWeaponTimer;
    private float specialWeaponDuration;

    public Player() {
        this(GameConfig.PLAYER_MAX_HP, new Weapon());
    }

    public Player(int maxHp, Weapon defaultWeapon) {
        this.maxHp = maxHp;
        this.defaultWeapon = defaultWeapon;
        this.activeWeapon = defaultWeapon;
        this.currentHp = maxHp;
        this.specialWeaponTimer = 0f;
        this.specialWeaponDuration = 0f;
    }

    public void reset() {
        this.currentHp = maxHp;
        this.defaultWeapon.reset();
        this.activeWeapon = defaultWeapon;
        this.specialWeaponTimer = 0f;
        this.specialWeaponDuration = 0f;
    }

    /**
     * Equips a temporary dropped special weapon for durationSeconds (5.0s).
     * Picking up another drop while active refreshes the duration and refills ammo.
     */
    public void equipTemporaryWeapon(Weapon specialWeapon, float durationSeconds) {
        if (specialWeapon == null || durationSeconds <= 0f) {
            return;
        }
        specialWeapon.reset();
        this.activeWeapon = specialWeapon;
        this.specialWeaponDuration = durationSeconds;
        this.specialWeaponTimer = durationSeconds;
        GameEventBus.getInstance().publish(GameEvent.WEAPON_PICKUP_COLLECTED, specialWeapon);
        GameEventBus.getInstance().publish(GameEvent.AMMO_CHANGED, specialWeapon.getCurrentAmmo());
    }

    public void update(float delta) {
        if (delta <= 0f) {
            return;
        }
        activeWeapon.update(delta);

        if (isSpecialWeaponActive()) {
            specialWeaponTimer = Math.max(0f, specialWeaponTimer - delta);
            if (specialWeaponTimer <= 0f) {
                revertToDefaultWeapon();
            }
        }
    }

    private void revertToDefaultWeapon() {
        // If the original weapon was mid-reload or empty when swapped, restore it cleanly
        if (defaultWeapon.isReloading() || defaultWeapon.getCurrentAmmo() == 0) {
            defaultWeapon.reset();
        }
        this.activeWeapon = defaultWeapon;
        this.specialWeaponTimer = 0f;
        this.specialWeaponDuration = 0f;
        GameEventBus.getInstance().publish(GameEvent.WEAPON_EXPIRED, defaultWeapon);
        GameEventBus.getInstance().publish(GameEvent.AMMO_CHANGED, defaultWeapon.getCurrentAmmo());
    }

    public void takeDamage(int amount) {
        if (amount <= 0 || isDead()) {
            return;
        }
        currentHp = Math.max(0, currentHp - amount);
        GameEventBus.getInstance().publish(GameEvent.PLAYER_DAMAGED, amount);
        if (currentHp <= 0) {
            GameEventBus.getInstance().publish(GameEvent.PLAYER_DIED, this);
        }
    }

    /**
     * Restores up to {@code amount} HP without exceeding maxHp.
     * @return actual HP healed.
     */
    public int heal(int amount) {
        if (amount <= 0 || isDead()) {
            return 0;
        }
        int before = currentHp;
        currentHp = Math.min(maxHp, currentHp + amount);
        return currentHp - before;
    }

    public boolean isDead() {
        return currentHp <= 0;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getCurrentHp() {
        return currentHp;
    }

    public float getHpRatio() {
        return maxHp <= 0 ? 0f : (float) currentHp / (float) maxHp;
    }

    public Weapon getWeapon() {
        return activeWeapon;
    }

    public Weapon getDefaultWeapon() {
        return defaultWeapon;
    }

    public boolean isSpecialWeaponActive() {
        return activeWeapon != defaultWeapon && specialWeaponTimer > 0f;
    }

    public float getSpecialWeaponTimeRemaining() {
        return specialWeaponTimer;
    }

    public float getSpecialWeaponTimeProgress() {
        if (!isSpecialWeaponActive() || specialWeaponDuration <= 0f) {
            return 0f;
        }
        return Math.max(0f, Math.min(1f, specialWeaponTimer / specialWeaponDuration));
    }
}
