package com.groupd.frontend.entity.item;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.entity.player.Player;
import com.groupd.frontend.entity.player.Weapon;

/**
 * A glowing shootable weapon pickup dropped randomly (10% chance) by defeated enemies.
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
        return baseCenterY + MathUtils.sin(age * 2.6f) * 3.0f;
    }

    public Rectangle getBounds() {
        float y = getRenderCenterY();
        cachedBounds.set(centerX - size * 0.5f, y - size * 0.5f, size, size);
        return cachedBounds;
    }

    public boolean containsPoint(float worldX, float worldY) {
        return isActive() && getBounds().contains(worldX, worldY);
    }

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

        if (lifetimeRemaining <= 1.5f) {
            if (((int) (age * 12f)) % 2 == 0) {
                return;
            }
        }

        float y = getRenderCenterY();
        float pulse = 1.0f + 0.025f * MathUtils.sin(age * 3.8f);

        if (goldRingTex != null) {
            float ringSize = size * 1.44f * pulse;
            batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
            batch.setColor(1f, 0.85f, 0.25f, 0.82f);
            batch.draw(goldRingTex, centerX - ringSize * 0.5f, y - ringSize * 0.5f, ringSize, ringSize);
            batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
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

    public boolean isActive() { return !collected && lifetimeRemaining > 0f; }
    public boolean isCollected() { return collected; }
    public boolean isExpired() { return lifetimeRemaining <= 0f; }
    public float getCenterX() { return centerX; }
    public float getBaseCenterY() { return baseCenterY; }
    public float getLifetimeRemaining() { return lifetimeRemaining; }
    public Weapon getWeaponToGrant() { return weaponToGrant; }
    public float getActiveDurationSeconds() { return activeDurationSeconds; }
}
