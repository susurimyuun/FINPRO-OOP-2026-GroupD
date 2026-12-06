package com.groupd.frontend.input;

import com.groupd.frontend.core.GameManager;
import com.groupd.frontend.entity.player.Player;

/**
 * Command bound to Left Mouse Click: fires the player's weapon at (worldX, worldY)
 * and delegates target hit resolution to the provided ShotResolver.
 */
public class ShootCommand implements InputCommand {

    public interface ShotResolver {
        void resolveShotAt(float worldX, float worldY, int damage);
    }

    private final Player player;
    private final ShotResolver resolver;
    private float worldX;
    private float worldY;

    public ShootCommand(Player player, ShotResolver resolver) {
        this(player, resolver, 0f, 0f);
    }

    public ShootCommand(Player player, ShotResolver resolver, float worldX, float worldY) {
        this.player = player;
        this.resolver = resolver;
        this.worldX = worldX;
        this.worldY = worldY;
    }

    public boolean executeAt(float x, float y) {
        this.worldX = x;
        this.worldY = y;
        return execute();
    }

    @Override
    public boolean execute() {
        if (player == null || player.isDead()) {
            return false;
        }
        boolean fired = player.getWeapon().shoot();
        if (fired) {
            GameManager.getInstance().recordShotFired();
            if (resolver != null) {
                resolver.resolveShotAt(worldX, worldY, player.getWeapon().getShotDamage());
            }
        }
        return fired;
    }
}
