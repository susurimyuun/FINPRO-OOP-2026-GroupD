package com.groupd.frontend.entity.player.state;

import com.groupd.frontend.entity.player.Weapon;

/**
 * State Pattern interface defining weapon behavior across Ready and Reloading states.
 */
public interface WeaponState {
    boolean onShoot(Weapon weapon);
    boolean onManualReload(Weapon weapon);
    void update(Weapon weapon, float delta);
    boolean isReloading();
    String getStateName();
}
