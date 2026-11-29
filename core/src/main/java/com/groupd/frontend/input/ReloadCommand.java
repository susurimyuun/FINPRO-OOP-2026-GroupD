package com.groupd.frontend.input;

import com.groupd.frontend.entity.player.Player;

/**
 * Command bound to the 'R' key: triggers manual 0.5s reload if ammo is below max. */
public class ReloadCommand implements InputCommand {
    private final Player player;

    public ReloadCommand(Player player) {
        this.player = player;
    }

    @Override
    public boolean execute() {
        if (player == null || player.isDead()) {
            return false;
        }
        return player.getWeapon().triggerManualReload();
    }
}
