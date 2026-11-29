package com.groupd.frontend.entity.item;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.entity.player.Player;
import com.groupd.frontend.entity.player.Weapon;

/**
 * A glowing shootable weapon pickup dropped randomly (10% chance) by defeated enemies.
 * The player MUST shoot this pickup with Left Click to equip its temporary power weapon
 * for 5 seconds (8 bullets, 2 damage per shot).
 */
public class WeaponDrop {
    private final float centerX;
    private final float baseCenterY;
    private final float size;
    private final Weapon weaponToGrant;
    private final float activeDurationSeconds;
    private final Texture texture;
    private final Rectangle cachedBounds;
    private final GlyphLayout layout;

    private float lifetimeRemaining;
    private float age;
    private boolean collected;

    public WeaponDrop(
            float spawnX,
            float spawnY,
            Weapon weaponToGrant,
            float activeDurationSeconds,
            float dropLifetimeSeconds,
            Texture texture) {
        this.size = GameConfig.WEAPON_DROP_SIZE;
        // Clamp spawn coordinates comfortably inside playable viewport away from HUD bars
        this.centerX = Math.max(60f, Math.min(GameConfig.WORLD_WIDTH - 60f, spawnX));
        this.baseCenterY = Math.max(92f, Math.min(615f, spawnY));
        this.weaponToGrant = weaponToGrant;
        this.activeDurationSeconds = activeDurationSeconds;
        this.lifetimeRemaining = dropLifetimeSeconds;
        this.texture = texture;
        this.cachedBounds = new Rectangle();
        this.layout = new GlyphLayout();
        this.age = 0f;
        this.collected = false;
    }

    public void update(float delta) {
        if (collected || isExpired() || delta <= 0f) {
            return;
        }
        age += delta;
        lifetimeRemaining = Math.max(0f, lifetimeRemaining - delta);
    }

    public float getRenderCenterY() {
        return baseCenterY + (float) Math.sin(age * 5.0f) * 6f;
    }

    public Rectangle getBounds() {
        float y = getRenderCenterY();
        cachedBounds.set(centerX - size * 0.5f, y - size * 0.5f, size, size);
        return cachedBounds;
    }

    public boolean containsPoint(float worldX, float worldY) {
        return isActive() && getBounds().contains(worldX, worldY);
    }

    /**
     * Triggered when the player shoots this weapon drop.
     * Equips the dropped special weapon for its limited active duration (5s).
     */
    public boolean collectBy(Player player) {
        if (!isActive() || player == null || player.isDead()) {
            return false;
        }
        collected = true;
        player.equipTemporaryWeapon(weaponToGrant, activeDurationSeconds);
        return true;
    }

    public void render(SpriteBatch batch, Texture goldRingTex, BitmapFont smallFont) {
        if (!isActive() || texture == null) {
            return;
        }

        // Blink warning during the final 1.5s before disappearing
        if (lifetimeRemaining <= 1.5f) {
            if (((int) (age * 12f)) % 2 == 0) {
                return;
            }
        }

        float y = getRenderCenterY();
        float pulse = 1.0f + 0.08f * (float) Math.sin(age * 7f);

        if (goldRingTex != null) {
            float ringSize = size * 1.38f * pulse;
            batch.setColor(1f, 0.85f, 0.25f, 0.78f);
            batch.draw(goldRingTex, centerX - ringSize * 0.5f, y - ringSize * 0.5f, ringSize, ringSize);
        }

        float drawSize = size * pulse;
        batch.setColor(Color.WHITE);
        batch.draw(texture, centerX - drawSize * 0.5f, y - drawSize * 0.5f, drawSize, drawSize);

        if (smallFont != null) {
            String label = "SHOOT! 2x DMG";
            smallFont.setColor(1f, 0.92f, 0.35f, 1f);
            layout.setText(smallFont, label);
            smallFont.draw(batch, label, centerX - layout.width * 0.5f, y + drawSize * 0.5f + 22f);
            smallFont.setColor(Color.WHITE);
        }
    }

    public boolean isActive() {
        return !collected && lifetimeRemaining > 0f;
    }

    public boolean isCollected() {
        return collected;
    }

    public boolean isExpired() {
        return lifetimeRemaining <= 0f;
    }

    public float getCenterX() {
        return centerX;
    }

    public float getBaseCenterY() {
        return baseCenterY;
    }

    public float getLifetimeRemaining() {
        return lifetimeRemaining;
    }

    public Weapon getWeaponToGrant() {
        return weaponToGrant;
    }

    public float getActiveDurationSeconds() {
        return activeDurationSeconds;
    }
}
