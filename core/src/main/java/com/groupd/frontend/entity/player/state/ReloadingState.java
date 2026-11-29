package com.groupd.frontend.entity.player.state;

import com.groupd.frontend.entity.player.Weapon;

/**
 * Weapon state during the 0.5-second reload cooldown.
 * Blocks firing and duplicate reload requests until cooldown finishes,
 * then replenishes ammo back to full capacity (15).
 */
public class ReloadingState implements WeaponState {

    @Override
    public boolean onShoot(Weapon weapon) {
        return false;
    }

    @Override
    public boolean onManualReload(Weapon weapon) {
        return false;
    }

    @Override
    public void update(Weapon weapon, float delta) {
        if (delta <= 0f) {
            return;
        }
        weapon.tickReloadTimer(delta);
        if (weapon.getReloadTimeRemaining() <= 0f) {
            weapon.completeReload();
        }
    }

    @Override
    public boolean isReloading() {
        return true;
    }

    @Override
    public String getStateName() {
        return "RELOADING";
    }
}
