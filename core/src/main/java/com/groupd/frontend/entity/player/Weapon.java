package com.groupd.frontend.entity.player;

import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.entity.player.state.ReadyState;
import com.groupd.frontend.entity.player.state.ReloadingState;
import com.groupd.frontend.entity.player.state.WeaponState;
import com.groupd.frontend.observer.GameEvent;
import com.groupd.frontend.observer.GameEventBus;

/**
 * Encapsulates the player's weapon with a 15-bullet magazine and 0.5s reload
 * cooldown.
 * Uses the State Pattern (ReadyState / ReloadingState) for clean behavior
 * transitions.
 */
public class Weapon {
    private final String weaponName;
    private final boolean specialWeapon;
    private final int maxAmmo;
    private final int shotDamage;
    private final float reloadCooldown;

    private int currentAmmo;
    private float reloadTimeRemaining;
    private WeaponState currentState;

    private final ReadyState readyState;
    private final ReloadingState reloadingState;

    public Weapon() {
        this("Exorcist Pistol", false, GameConfig.WEAPON_MAX_AMMO, GameConfig.WEAPON_SHOT_DAMAGE,
                GameConfig.WEAPON_RELOAD_COOLDOWN);
    }

    public Weapon(int maxAmmo, int shotDamage, float reloadCooldown) {
        this("Exorcist Pistol", false, maxAmmo, shotDamage, reloadCooldown);
    }

    public Weapon(String weaponName, boolean specialWeapon, int maxAmmo, int shotDamage, float reloadCooldown) {
        this.weaponName = weaponName;
        this.specialWeapon = specialWeapon;
        this.maxAmmo = maxAmmo;
        this.shotDamage = shotDamage;
        this.reloadCooldown = reloadCooldown;
        this.readyState = new ReadyState();
        this.reloadingState = new ReloadingState();
        reset();
    }

    public void reset() {
        this.currentAmmo = maxAmmo;
        this.reloadTimeRemaining = 0f;
        this.currentState = readyState;
    }

    public boolean shoot() {
        return currentState.onShoot(this);
    }

    public boolean triggerManualReload() {
        return currentState.onManualReload(this);
    }

    public void update(float delta) {
        currentState.update(this, delta);
    }

    public void consumeBullet() {
        if (currentAmmo > 0) {
            currentAmmo--;
        }
    }

    public void enterReloadState() {
        this.reloadTimeRemaining = reloadCooldown;
        this.currentState = reloadingState;
        GameEventBus.getInstance().publish(GameEvent.RELOAD_STARTED, reloadCooldown);
    }

    public void tickReloadTimer(float delta) {
        this.reloadTimeRemaining = Math.max(0f, this.reloadTimeRemaining - delta);
    }

    public void completeReload() {
        this.currentAmmo = maxAmmo;
        this.reloadTimeRemaining = 0f;
        this.currentState = readyState;
        GameEventBus.getInstance().publish(GameEvent.RELOAD_COMPLETED, currentAmmo);
        GameEventBus.getInstance().publish(GameEvent.AMMO_CHANGED, currentAmmo);
    }

    public String getWeaponName() {
        return weaponName;
    }

    public boolean isSpecialWeapon() {
        return specialWeapon;
    }

    public int getCurrentAmmo() {
        return currentAmmo;
    }

    public int getMaxAmmo() {
        return maxAmmo;
    }

    public int getShotDamage() {
        return shotDamage;
    }

    public float getReloadCooldown() {
        return reloadCooldown;
    }

    public float getReloadTimeRemaining() {
        return reloadTimeRemaining;
    }

    /**
     * Returns reload completion progress in [0.0, 1.0].
     */
    public float getReloadProgress() {
        if (!isReloading() || reloadCooldown <= 0f) {
            return 1f;
        }
        return Math.max(0f, Math.min(1f, 1f - (reloadTimeRemaining / reloadCooldown)));
    }

    public boolean isReloading() {
        return currentState.isReloading();
    }

    public String getStateName() {
        return currentState.getStateName();
    }
}
