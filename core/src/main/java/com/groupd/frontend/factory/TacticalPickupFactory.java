package com.groupd.frontend.factory;

import com.badlogic.gdx.graphics.Texture;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.core.AssetLoader;
import com.groupd.frontend.entity.item.TacticalPickup;
import com.groupd.frontend.entity.player.Player;

import java.util.Random;

/**
 * Factory spawning shootable tactical folklore relics (Holy Talisman heal & Spirit Bell time-slow).
 */
public class TacticalPickupFactory {
    private final Random random;

    public TacticalPickupFactory() {
        this(new Random());
    }

    public TacticalPickupFactory(Random random) {
        this.random = random;
    }

    public TacticalPickup rollAndCreateDrop(float x, float y, Player player, int stageNumber, AssetLoader assets) {
        if (random.nextFloat() >= GameConfig.TACTICAL_DROP_CHANCE) {
            return null;
        }
        boolean injured = player != null && player.getHpRatio() < 0.80f;
        TacticalPickup.Kind kind;
        if (injured && random.nextFloat() < 0.65f) {
            kind = TacticalPickup.Kind.HOLY_TALISMAN;
        } else if (stageNumber >= 2 && random.nextBoolean()) {
            kind = TacticalPickup.Kind.SPIRIT_BELL;
        } else {
            kind = injured ? TacticalPickup.Kind.HOLY_TALISMAN : TacticalPickup.Kind.SPIRIT_BELL;
        }
        return createPickupAt(kind, x, y, assets);
    }

    public TacticalPickup createPickupAt(TacticalPickup.Kind kind, float x, float y, AssetLoader assets) {
        Texture tex = null;
        if (assets != null) {
            tex = kind == TacticalPickup.Kind.HOLY_TALISMAN
                    ? assets.getHolyTalismanTex()
                    : assets.getSpiritBellTex();
        }
        return new TacticalPickup(kind, x, y, GameConfig.TACTICAL_DROP_LIFETIME, tex);
    }
}
