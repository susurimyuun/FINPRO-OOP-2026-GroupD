package com.groupd.frontend.factory;

import com.badlogic.gdx.graphics.Texture;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.core.AssetLoader;
import com.groupd.frontend.entity.item.WeaponDrop;
import com.groupd.frontend.entity.player.SacredRevolverWeapon;

import java.util.Random;

/**
 * Factory handling the 10% random enemy drop roll for the Sacred Revolver power weapon.
 */
public class WeaponDropFactory {
    private final Random random;

    public WeaponDropFactory() {
        this(new Random());
    }

    public WeaponDropFactory(Random random) {
        this.random = random;
    }

    /**
     * Rolls the 10% drop probability. Returns a new WeaponDrop on success, or null otherwise.
     */
    public WeaponDrop rollAndCreateDrop(float x, float y) {
        return rollAndCreateDrop(x, y, AssetLoader.getInstance());
    }

    /**
     * Overload accepting nullable AssetLoader for headless unit tests.
     */
    public WeaponDrop rollAndCreateDrop(float x, float y, AssetLoader assets) {
        if (random.nextFloat() < GameConfig.WEAPON_DROP_CHANCE) {
            return createDropAt(x, y, assets);
        }
        return null;
    }

    /**
     * Deterministically creates a Sacred Revolver WeaponDrop at (x, y).
     */
    public WeaponDrop createDropAt(float x, float y, AssetLoader assets) {
        Texture tex = assets != null ? assets.getWeaponDropTex() : null;
        return new WeaponDrop(
            x,
            y,
            new SacredRevolverWeapon(),
            GameConfig.SPECIAL_WEAPON_DURATION,
            GameConfig.WEAPON_DROP_LIFETIME,
            tex
        );
    }
}
