package com.groupd.frontend.screen.vfx;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Pool;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.core.AssetLoader;
import com.groupd.frontend.core.VisualEffectsAssets;

/**
 * Object-pooled VFX manager using LibGDX Pool<T> and unordered Array<T> (O(1) removal)
 * for impact sparks, all-black GLSL pixel-dissolve enemy disintegrations with drifting soot flecks,
 * floating combat text popups, stage-themed ambient spirit wisps, and storm lightning.
 */
public class VfxManager {
    private static final Color[] STAGE_WISP_COLORS = {
        new Color(0.68f, 0.90f, 1.00f, 1f), // Stage 1: Moonlit wisps
        new Color(0.78f, 0.54f, 1.00f, 1f), // Stage 2: Eerie violet orbs
        new Color(1.00f, 0.44f, 0.24f, 1f), // Stage 3: Blood-moon embers
        new Color(0.30f, 1.00f, 0.58f, 1f)  // Stage 4: Emerald boss storm sparks
    };

    private static final Color ASH_DARK_COLOR = new Color(0f, 0f, 0f, 0.90f);

    private static class Spark implements Pool.Poolable {
        float x, y, vx, vy, gravity, life, maxLife, size;
        boolean additive;
        final Color color = new Color();

        @Override
        public void reset() {
            x = y = vx = vy = gravity = life = maxLife = size = 0f;
            additive = true;
            color.set(Color.WHITE);
        }
    }

    private static class Disintegration implements Pool.Poolable {
        Texture texture;
        float x, y, width, height, age, duration, seed, ashAccum;
        boolean flipX, isBoss;

        @Override
        public void reset() {
            texture = null;
            x = y = width = height = age = duration = seed = ashAccum = 0f;
            flipX = false;
            isBoss = false;
        }
    }

    private static class FloatingText implements Pool.Poolable {
        String text = "";
        float x, y, startY, age, duration;
        final Color color = new Color();

        @Override
        public void reset() {
            text = "";
            x = y = startY = age = duration = 0f;
            color.set(Color.WHITE);
        }
    }

    private static class AmbientWisp implements Pool.Poolable {
        float x, y, vy, driftPhase, driftSpeed, driftAmp, age, duration, size;
        final Color color = new Color();

        @Override
        public void reset() {
            x = y = vy = driftPhase = driftSpeed = driftAmp = age = duration = size = 0f;
            color.set(Color.WHITE);
        }
    }

    private final Pool<Spark> sparkPool = new Pool<Spark>(96, 320) {
        @Override
        protected Spark newObject() { return new Spark(); }
    };

    private final Pool<Disintegration> disintegrationPool = new Pool<Disintegration>(16, 48) {
        @Override
        protected Disintegration newObject() { return new Disintegration(); }
    };

    private final Pool<FloatingText> textPool = new Pool<FloatingText>(16, 48) {
        @Override
        protected FloatingText newObject() { return new FloatingText(); }
    };

    private final Pool<AmbientWisp> wispPool = new Pool<AmbientWisp>(24, 48) {
        @Override
        protected AmbientWisp newObject() { return new AmbientWisp(); }
    };

    private final Array<Spark> activeSparks = new Array<Spark>(false, 192);
    private final Array<Disintegration> activeDisintegrations = new Array<Disintegration>(false, 24);
    private final Array<FloatingText> activeTexts = new Array<FloatingText>(false, 24);
    private final Array<AmbientWisp> activeWisps = new Array<AmbientWisp>(false, 32);
    private final GlyphLayout layout = new GlyphLayout();

    private float wispSpawnAccum = 0f;
    private float lightningAlpha = 0f;
    private float nextStormFlashTimer = 6.5f;

    public void spawnSparkBurst(float x, float y, int count, Color baseColor, float speedMin, float speedMax) {
        for (int i = 0; i < count; i++) {
            Spark s = sparkPool.obtain();
            float angle = MathUtils.random(0f, MathUtils.PI2);
            float speed = MathUtils.random(speedMin, speedMax);
            s.x = x;
            s.y = y;
            s.vx = MathUtils.cos(angle) * speed;
            s.vy = MathUtils.sin(angle) * speed;
            s.gravity = -240f;
            s.maxLife = MathUtils.random(0.16f, 0.36f);
            s.life = s.maxLife;
            s.size = MathUtils.random(2.5f, 5.2f);
            s.additive = true;
            s.color.set(baseColor);
            activeSparks.add(s);
        }
    }

    /**
     * Spawns a lightweight all-black GLSL pixel-dissolve disintegration at the defeated
     * enemy's position, shedding drifting pure-black soot flecks as it crumbles away.
     */
    public void spawnDisintegration(
            Texture texture, float centerX, float centerY, float width, float height, boolean flipX, boolean isBoss) {
        if (texture == null) {
            return;
        }
        Disintegration d = disintegrationPool.obtain();
        d.texture = texture;
        d.x = centerX - width * 0.5f;
        d.y = centerY - height * 0.5f;
        d.width = width;
        d.height = height;
        d.flipX = flipX;
        d.isBoss = isBoss;
        d.age = 0f;
        d.duration = isBoss ? 0.85f : 0.46f;
        d.seed = MathUtils.random(1f, 997f);
        d.ashAccum = 0f;
        activeDisintegrations.add(d);

        int initialSpecks = isBoss ? 32 : 14;
        for (int i = 0; i < initialSpecks; i++) {
            spawnAshSpeck(d);
        }
    }

    public void spawnDeathGhost(Texture texture, float centerX, float centerY, float width, float height, boolean flipX) {
        spawnDisintegration(texture, centerX, centerY, width, height, flipX, false);
    }

    private void spawnAshSpeck(Disintegration d) {
        Spark s = sparkPool.obtain();
        s.x = d.x + MathUtils.random(d.width * 0.14f, d.width * 0.86f);
        s.y = d.y + MathUtils.random(d.height * 0.10f, d.height * 0.90f);
        s.vx = MathUtils.random(-32f, 32f);
        s.vy = MathUtils.random(18f, 64f);
        s.gravity = 24f;
        s.maxLife = MathUtils.random(0.38f, d.isBoss ? 0.95f : 0.65f);
        s.life = s.maxLife;
        s.size = MathUtils.random(2.4f, d.isBoss ? 4.8f : 3.6f);
        s.additive = false;
        s.color.set(ASH_DARK_COLOR);
        activeSparks.add(s);
    }

    public void spawnFloatingText(String text, float x, float y, Color color) {
        FloatingText ft = textPool.obtain();
        ft.text = text;
        ft.x = x;
        ft.y = y;
        ft.startY = y;
        ft.age = 0f;
        ft.duration = 0.76f;
        ft.color.set(color);
        activeTexts.add(ft);
    }

    public void triggerLightningFlash(float intensity) {
        lightningAlpha = Math.max(lightningAlpha, MathUtils.clamp(intensity, 0f, 0.65f));
    }

    public void update(float delta) {
        update(delta, 1);
    }

    public void update(float delta, int stageNumber) {
        if (lightningAlpha > 0f) {
            lightningAlpha = Math.max(0f, lightningAlpha - delta * 2.4f);
        }

        if (stageNumber >= 3) {
            nextStormFlashTimer -= delta;
            if (nextStormFlashTimer <= 0f) {
                triggerLightningFlash(stageNumber == 4 ? 0.30f : 0.22f);
                nextStormFlashTimer = MathUtils.random(stageNumber == 4 ? 4.5f : 7.0f, stageNumber == 4 ? 9.0f : 13.0f);
            }
        }

        int targetWisps = stageNumber >= 3 ? 24 : 16;
        wispSpawnAccum += delta;
        if (activeWisps.size < targetWisps && wispSpawnAccum >= 0.18f) {
            wispSpawnAccum = 0f;
            spawnAmbientWisp(stageNumber);
        }

        for (int i = activeWisps.size - 1; i >= 0; i--) {
            AmbientWisp w = activeWisps.get(i);
            w.age += delta;
            if (w.age >= w.duration || w.y > GameConfig.WORLD_HEIGHT + 20f) {
                activeWisps.removeIndex(i);
                wispPool.free(w);
                continue;
            }
            w.y += w.vy * delta;
            w.x += MathUtils.sin(w.age * w.driftSpeed + w.driftPhase) * w.driftAmp * delta;
        }

        for (int i = activeSparks.size - 1; i >= 0; i--) {
            Spark s = activeSparks.get(i);
            s.life -= delta;
            if (s.life <= 0f) {
                activeSparks.removeIndex(i);
                sparkPool.free(s);
                continue;
            }
            s.x += s.vx * delta;
            s.y += s.vy * delta;
            s.vy += s.gravity * delta;
            if (s.gravity > 0f) {
                // Soft drag on floating ash specks
                s.vx *= Math.max(0.85f, 1f - delta * 1.4f);
            }
        }

        for (int i = activeDisintegrations.size - 1; i >= 0; i--) {
            Disintegration d = activeDisintegrations.get(i);
            d.age += delta;
            if (d.age >= d.duration) {
                activeDisintegrations.removeIndex(i);
                disintegrationPool.free(d);
                continue;
            }
            d.ashAccum += delta;
            float interval = d.isBoss ? 0.025f : 0.045f;
            while (d.ashAccum >= interval) {
                d.ashAccum -= interval;
                spawnAshSpeck(d);
            }
        }

        for (int i = activeTexts.size - 1; i >= 0; i--) {
            FloatingText ft = activeTexts.get(i);
            ft.age += delta;
            if (ft.age >= ft.duration) {
                activeTexts.removeIndex(i);
                textPool.free(ft);
                continue;
            }
            float t = ft.age / ft.duration;
            ft.y = ft.startY + Interpolation.pow2Out.apply(t) * 34f;
        }
    }

    private void spawnAmbientWisp(int stageNumber) {
        AmbientWisp w = wispPool.obtain();
        int idx = MathUtils.clamp(stageNumber - 1, 0, STAGE_WISP_COLORS.length - 1);
        w.x = MathUtils.random(20f, GameConfig.WORLD_WIDTH - 20f);
        w.y = MathUtils.random(50f, GameConfig.WORLD_HEIGHT - 120f);
        w.vy = MathUtils.random(12f, stageNumber >= 3 ? 34f : 22f);
        w.driftPhase = MathUtils.random(0f, MathUtils.PI2);
        w.driftSpeed = MathUtils.random(1.0f, 2.2f);
        w.driftAmp = MathUtils.random(8f, 22f);
        w.age = 0f;
        w.duration = MathUtils.random(3.6f, 6.8f);
        w.size = MathUtils.random(2.5f, 5.2f);
        w.color.set(STAGE_WISP_COLORS[idx]);
        activeWisps.add(w);
    }

    public void renderAmbientWisps(SpriteBatch batch, Texture whitePixel) {
        if (activeWisps.size == 0 || whitePixel == null) {
            return;
        }
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
        for (int i = 0; i < activeWisps.size; i++) {
            AmbientWisp w = activeWisps.get(i);
            float t = MathUtils.clamp(w.age / w.duration, 0f, 1f);
            float fade = t < 0.25f ? (t / 0.25f) : (t > 0.70f ? (1f - t) / 0.30f : 1f);
            float alpha = fade * 0.42f;
            float outer = w.size * 2.0f;
            batch.setColor(w.color.r, w.color.g, w.color.b, alpha * 0.34f);
            batch.draw(whitePixel, w.x - outer * 0.5f, w.y - outer * 0.5f, outer, outer);
            batch.setColor(w.color.r, w.color.g, w.color.b, alpha);
            batch.draw(whitePixel, w.x - w.size * 0.5f, w.y - w.size * 0.5f, w.size, w.size);
        }
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        batch.setColor(Color.WHITE);
    }

    public void renderLightningOverlay(SpriteBatch batch, Texture whitePixel, int stageNumber) {
        if (lightningAlpha <= 0.005f || whitePixel == null) {
            return;
        }
        if (stageNumber == 4) {
            batch.setColor(0.62f, 1.0f, 0.78f, lightningAlpha);
        } else {
            batch.setColor(0.88f, 0.90f, 1.0f, lightningAlpha);
        }
        batch.draw(whitePixel, -16f, -16f, GameConfig.WORLD_WIDTH + 32f, GameConfig.WORLD_HEIGHT + 32f);
        batch.setColor(Color.WHITE);
    }

    public void renderGhosts(SpriteBatch batch) {
        if (activeDisintegrations.size == 0) {
            return;
        }
        VisualEffectsAssets vfxAssets = AssetLoader.getInstance().getVfxAssets();
        ShaderProgram dissolveShader = vfxAssets != null ? vfxAssets.getDisintegrateShader() : null;

        if (dissolveShader != null) {
            batch.setShader(dissolveShader);
            batch.setColor(Color.WHITE);
            for (int i = 0; i < activeDisintegrations.size; i++) {
                Disintegration d = activeDisintegrations.get(i);
                float t = MathUtils.clamp(d.age / d.duration, 0f, 1f);
                float progress = Interpolation.pow2In.apply(t);
                float driftY = t * 6f;

                dissolveShader.setUniformf("u_progress", progress);
                dissolveShader.setUniformf("u_seed", d.seed);
                batch.draw(
                        d.texture,
                        d.x, d.y + driftY,
                        d.width * 0.5f, d.height * 0.5f,
                        d.width, d.height,
                        1f, 1f,
                        0f,
                        0, 0, d.texture.getWidth(), d.texture.getHeight(),
                        d.flipX, false);
                batch.flush();
            }
            batch.setShader(null);
        } else {
            for (int i = 0; i < activeDisintegrations.size; i++) {
                Disintegration d = activeDisintegrations.get(i);
                float t = MathUtils.clamp(d.age / d.duration, 0f, 1f);
                float alpha = 1f - Interpolation.pow2In.apply(t);
                float driftY = t * 6f;

                batch.setColor(0f, 0f, 0f, alpha);
                batch.draw(
                        d.texture,
                        d.x, d.y + driftY,
                        d.width * 0.5f, d.height * 0.5f,
                        d.width, d.height,
                        1f, 1f,
                        0f,
                        0, 0, d.texture.getWidth(), d.texture.getHeight(),
                        d.flipX, false);
            }
            batch.setColor(Color.WHITE);
        }
    }

    public void renderAdditiveSparks(SpriteBatch batch, Texture whitePixel) {
        if (activeSparks.size == 0 || whitePixel == null) {
            return;
        }
        // Pass 1: Non-additive dark ash flecks
        for (int i = 0; i < activeSparks.size; i++) {
            Spark s = activeSparks.get(i);
            if (s.additive) {
                continue;
            }
            float ratio = MathUtils.clamp(s.life / s.maxLife, 0f, 1f);
            float sz = s.size * (0.5f + 0.5f * ratio);
            batch.setColor(s.color.r, s.color.g, s.color.b, ratio * s.color.a);
            batch.draw(whitePixel, s.x - sz * 0.5f, s.y - sz * 0.5f, sz, sz);
        }

        // Pass 2: Additive ember & impact sparks
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE);
        for (int i = 0; i < activeSparks.size; i++) {
            Spark s = activeSparks.get(i);
            if (!s.additive) {
                continue;
            }
            float ratio = MathUtils.clamp(s.life / s.maxLife, 0f, 1f);
            float sz = s.size * (0.45f + 0.55f * ratio);
            batch.setColor(s.color.r, s.color.g, s.color.b, ratio * s.color.a);
            batch.draw(whitePixel, s.x - sz * 0.5f, s.y - sz * 0.5f, sz, sz);
        }
        batch.setBlendFunction(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        batch.setColor(Color.WHITE);
    }

    public void renderFloatingTexts(SpriteBatch batch, BitmapFont font) {
        if (activeTexts.size == 0 || font == null) {
            return;
        }
        for (int i = 0; i < activeTexts.size; i++) {
            FloatingText ft = activeTexts.get(i);
            float t = MathUtils.clamp(ft.age / ft.duration, 0f, 1f);
            float alpha = t < 0.65f ? 1f : 1f - ((t - 0.65f) / 0.35f);
            layout.setText(font, ft.text);
            font.setColor(ft.color.r, ft.color.g, ft.color.b, alpha);
            font.draw(batch, ft.text, ft.x - layout.width * 0.5f, ft.y);
        }
        font.setColor(Color.WHITE);
    }

    public void clear() {
        sparkPool.freeAll(activeSparks);
        activeSparks.clear();
        disintegrationPool.freeAll(activeDisintegrations);
        activeDisintegrations.clear();
        textPool.freeAll(activeTexts);
        activeTexts.clear();
        wispPool.freeAll(activeWisps);
        activeWisps.clear();
        lightningAlpha = 0f;
    }

    public int getActiveSparkCount() { return activeSparks.size; }
    public int getFreeSparkCount() { return sparkPool.getFree(); }
    public int getActiveWispCount() { return activeWisps.size; }
}
