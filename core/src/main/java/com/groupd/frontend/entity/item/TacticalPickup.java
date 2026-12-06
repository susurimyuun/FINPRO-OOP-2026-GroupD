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

/**
 * Shootable tactical survival pickup dropped during combat:
 * - HOLY_TALISMAN (Medkit): Restores +25 HP immediately when shot.
 * - SPIRIT_BELL (Adderall): Slows all enemy movement and strike timers for 4.5 seconds.
 */
public class TacticalPickup {

    public enum Kind {
        HOLY_TALISMAN("SHOOT! MEDKIT +25 HP", new Color(0.32f, 0.96f, 0.56f, 1f)),
        SPIRIT_BELL("SHOOT! ADDERALL SLOW", new Color(0.36f, 0.88f, 1.0f, 1f));

        private final String label;
        private final Color tint;

        Kind(String label, Color tint) {
            this.label = label;
            this.tint = tint;
        }

        public String getLabel() { return label; }
        public Color getTint() { return tint; }
    }

    private final Kind kind;
    private final float centerX;
    private final float baseCenterY;
    private final float size;
    private final Texture texture;
    private final Rectangle cachedBounds;
    private final GlyphLayout layout;

    private float lifetimeRemaining;
    private float age;
    private boolean collected;

    public TacticalPickup(Kind kind, float spawnX, float spawnY, float lifetimeSeconds, Texture texture) {
        this.kind = kind;
        this.size = GameConfig.TACTICAL_DROP_SIZE;
        this.centerX = Math.max(70f, Math.min(GameConfig.WORLD_WIDTH - 70f, spawnX));
        this.baseCenterY = Math.max(124f, Math.min(565f, spawnY));
        this.lifetimeRemaining = lifetimeSeconds;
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

    public boolean collect() {
        if (!isActive()) {
            return false;
        }
        collected = true;
        return true;
    }

    public void render(SpriteBatch batch, Texture glowRingTex, BitmapFont smallFont) {
        if (!isActive() || texture == null) {
            return;
        }
        if (lifetimeRemaining <= 1.5f && ((int) (age * 12f)) % 2 == 0) {
            return;
        }

        float y = getRenderCenterY();
        float pulse = 1.0f + 0.025f * MathUtils.sin(age * 3.8f);
        Color tint = kind.getTint();

        if (glowRingTex != null) {
            float ringSize = size * 1.50f * pulse;
            batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
            batch.setColor(tint.r, tint.g, tint.b, 0.84f);
            batch.draw(glowRingTex, centerX - ringSize * 0.5f, y - ringSize * 0.5f, ringSize, ringSize);
            batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        }

        float texW = texture.getWidth();
        float texH = texture.getHeight();
        float drawW = size * pulse;
        float drawH = size * pulse;
        if (texW > 0f && texH > 0f) {
            float maxDim = Math.max(texW, texH);
            drawW = (texW / maxDim) * size * pulse;
            drawH = (texH / maxDim) * size * pulse;
        }
        batch.setColor(0f, 0f, 0f, 0.45f);
        batch.draw(texture, centerX - drawW * 0.5f + 3f, y - drawH * 0.5f - 3f, drawW, drawH);
        batch.setColor(Color.WHITE);
        batch.draw(texture, centerX - drawW * 0.5f, y - drawH * 0.5f, drawW, drawH);

        if (smallFont != null) {
            String label = kind.getLabel();
            layout.setText(smallFont, label);
            float labelX = MathUtils.clamp(centerX - layout.width * 0.5f, 16f,
                    GameConfig.WORLD_WIDTH - layout.width - 16f);
            float labelY = y + Math.max(drawH, size * 1.50f * pulse) * 0.5f + 20f;
            smallFont.setColor(0.04f, 0.035f, 0.035f, 0.88f);
            smallFont.draw(batch, label, labelX + 1.5f, labelY - 1.5f);
            smallFont.setColor(tint);
            smallFont.draw(batch, label, labelX, labelY);
            smallFont.setColor(Color.WHITE);
        }
    }

    public Kind getKind() { return kind; }
    public boolean isActive() { return !collected && lifetimeRemaining > 0f; }
    public boolean isCollected() { return collected; }
    public boolean isExpired() { return lifetimeRemaining <= 0f; }
    public float getCenterX() { return centerX; }
    public float getBaseCenterY() { return baseCenterY; }
    public float getLifetimeRemaining() { return lifetimeRemaining; }
}
