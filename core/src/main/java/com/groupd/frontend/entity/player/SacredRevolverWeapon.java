package com.groupd.frontend.entity.player;

import com.groupd.frontend.config.GameConfig;

/**
 * Dropped special power weapon (Sacred Revolver):
 * - 8-bullet magazine
 * - 2 damage per shot (double the original weapon's damage)
 * - Active for 5 seconds upon shooting the dropped pickup, then reverts to original weapon
 */
public class SacredRevolverWeapon extends Weapon {
    public SacredRevolverWeapon() {
        super(
            "Sacred Revolver",
            true,
            GameConfig.SPECIAL_WEAPON_MAX_AMMO,
            GameConfig.SPECIAL_WEAPON_SHOT_DAMAGE,
            GameConfig.SPECIAL_WEAPON_RELOAD_COOLDOWN
        );
    }
}
