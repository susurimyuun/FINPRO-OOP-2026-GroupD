package com.groupd.frontend.entity.player.state;

import com.groupd.frontend.entity.player.Weapon;
import com.groupd.frontend.observer.GameEvent;
import com.groupd.frontend.observer.GameEventBus;

/**
 * Weapon state when ready to fire.
 * - Fires 1 bullet on left click; automatically initiates 0.5s reload when ammo
 * hits 0.
 * - Manual reload ('R') is allowed only when ammo < maxAmmo (at least 1 bullet
 * spent).
 */
public class ReadyState implements WeaponState {

    @Override
    public boolean onShoot(Weapon weapon) {
        if (weapon.getCurrentAmmo() <= 0) {
            weapon.enterReloadState();
            return false;
        }

        weapon.consumeBullet();
        GameEventBus.getInstance().publish(GameEvent.PLAYER_SHOT, weapon.getCurrentAmmo());
        GameEventBus.getInstance().publish(GameEvent.AMMO_CHANGED, weapon.getCurrentAmmo());

        // Auto-reload immediately when the magazine becomes empty
        if (weapon.getCurrentAmmo() == 0) {
            weapon.enterReloadState();
        }
        return true;
    }

    @Override
    public boolean onManualReload(Weapon weapon) {
        // Cannot reload if magazine is already full (15/15)
        if (weapon.getCurrentAmmo() >= weapon.getMaxAmmo()) {
            GameEventBus.getInstance().publish(GameEvent.RELOAD_BLOCKED_FULL, weapon.getCurrentAmmo());
            return false;
        }
        weapon.enterReloadState();
        return true;
    }

    @Override
    public void update(Weapon weapon, float delta) {
        // No cooldown ticking while ready
    }

    @Override
    public boolean isReloading() {
        return false;
    }

    @Override
    public String getStateName() {
        return "READY";
    }
}
