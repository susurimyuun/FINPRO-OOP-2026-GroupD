package com.groupd.frontend.screen;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.groupd.frontend.Main;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.core.AssetLoader;

/**
 * Animated ritual intro loading screen featuring a cursor-reactive tracking
 * eyeball, painted ritual progress bar, Cutive Mono typewriter status, and
 * smooth fade-to-black handoff into {@link MainMenuScreen}.
 */
public final class LoadingScreen extends ScreenAdapter {

    private static final float W = GameConfig.WORLD_WIDTH;
    private static final float H = GameConfig.WORLD_HEIGHT;
    private static final float DURATION = 3.25f;
    private static final float HOLD = 0.50f;
    private static final float FADE = 0.55f;
    private static final float EYE_CX = 640f;
    private static final float EYE_CY = 469f;
    private static final float EYE_W = 310f;
    private static final float EYE_H = 267f;
    private static final float BALL_SIZE = 102f;
    private static final float BAR_X = 339f;
    private static final float BAR_Y = 124f;
    private static final float BAR_W = 602f;
    private static final float BAR_H = 135f;
    private static final float FILL_X = 363f;
    private static final float FILL_Y = 144f;
    private static final float FILL_W = 554f;
    private static final float FILL_H = 91f;

    private final Main game;
    private final GlyphLayout glyphLayout = new GlyphLayout();
    private final FitViewport viewport = new FitViewport(W, H);
    private Texture background;
    private Texture eye;
    private Texture eyeball;
    private Texture barFrame;
    private Texture barFill;
    private float elapsed;
    private boolean transitioned;

    public LoadingScreen(Main game) {
        this.game = game;
    }

    @Override
    public void show() {
        background = loadMipmap("loading_bg.png");
        eye = loadMipmap("eye_frame.png");
        eyeball = loadMipmap("eyeball.png");
        barFrame = loadMipmap("loading_bar_frame.png");
        barFill = loadMipmap("loading_bar_fill.png");
        viewport.update(Gdx.graphics.getWidth(), Gdx.graphics.getHeight(), true);
        elapsed = 0f;
        transitioned = false;
    }

    private Texture loadMipmap(String file) {
        boolean useMipmaps = Gdx.app == null
                || Gdx.app.getType() != Application.ApplicationType.WebGL
                || (Gdx.graphics != null && Gdx.graphics.isGL30Available());
        Texture result = new Texture(Gdx.files.internal("ui/loading/" + file), useMipmaps);
        result.setFilter(
                useMipmaps ? Texture.TextureFilter.MipMapLinearLinear : Texture.TextureFilter.Linear,
                Texture.TextureFilter.Linear);
        return result;
    }

    @Override
    public void render(float delta) {
        if (transitioned) return;
        elapsed += Math.min(0.05f, delta);
        float ratio = MathUtils.clamp(elapsed / DURATION, 0f, 1f);
        float progress = Interpolation.sine.apply(ratio);
        float entrance = Interpolation.fade.apply(MathUtils.clamp(elapsed / 0.7f, 0f, 1f));

        Gdx.gl.glClearColor(0.02f, 0.02f, 0.025f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        viewport.apply();

        SpriteBatch batch = game.getBatch();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
        batch.setColor(Color.WHITE);
        batch.draw(background, 0f, 0f, W, H);

        float eyeScale = MathUtils.lerp(0.94f, 1f, Interpolation.sineOut.apply(entrance));
        float ew = EYE_W * eyeScale;
        float eh = EYE_H * eyeScale;
        float centerY = EYE_CY - (1f - entrance) * 15f;
        batch.setColor(1f, 1f, 1f, entrance);
        batch.draw(eye, EYE_CX - ew / 2f, centerY - eh / 2f, ew, eh);

        float mx = MathUtils.clamp((Gdx.input.getX() / (float) Math.max(1, Gdx.graphics.getWidth()) - 0.5f) * 2f, -1f, 1f);
        float my = MathUtils.clamp((Gdx.input.getY() / (float) Math.max(1, Gdx.graphics.getHeight()) - 0.5f) * 2f, -1f, 1f);
        float ox = MathUtils.sin(elapsed * 1.28f) * 11f + mx * 4f;
        float oy = MathUtils.cos(elapsed * 0.83f) * 5f - my * 2.5f;
        float size = BALL_SIZE * eyeScale;
        float breathing = 1f + MathUtils.sin(elapsed * 3.0f) * 0.025f;
        batch.draw(eyeball, EYE_CX - size * breathing / 2f + ox,
                centerY - size * breathing / 2f + oy,
                size * breathing, size * breathing);

        batch.setColor(1f, 1f, 1f, entrance);
        int width = Math.round(barFill.getWidth() * progress);
        if (width > 0) {
            batch.draw(barFill, FILL_X, FILL_Y, FILL_W * progress, FILL_H,
                    0, 0, width, barFill.getHeight(), false, false);
        }
        batch.draw(barFrame, BAR_X, BAR_Y, BAR_W, BAR_H);
        batch.setColor(Color.WHITE);

        BitmapFont typewriter = AssetLoader.getInstance().getTypewriterFont();
        BitmapFont small = AssetLoader.getInstance().getSmallFont();
        if (typewriter != null) {
            centered(batch, typewriter, "PREPARING THE RITUAL...", 308f,
                    0.92f, 0.83f, 0.75f, entrance);
            centered(batch, typewriter, Math.round(progress * 100f) + "%", 105f,
                    0.92f, 0.83f, 0.75f, entrance);
        }
        if (small != null) {
            centered(batch, small, "DO NOT ANSWER WHEN THEY CALL YOUR NAME", 65f,
                    0.67f, 0.51f, 0.47f, entrance);
        }

        float fadeStart = DURATION + HOLD;
        if (elapsed > fadeStart) {
            float fadeAlpha = Interpolation.fade.apply(MathUtils.clamp((elapsed - fadeStart) / FADE, 0f, 1f));
            Texture pixel = AssetLoader.getInstance().getWhitePixel();
            batch.setColor(0f, 0f, 0f, fadeAlpha);
            batch.draw(pixel, 0f, 0f, W, H);
        }
        batch.setColor(Color.WHITE);
        batch.end();

        if (elapsed >= fadeStart + FADE) {
            transitioned = true;
            game.setScreen(new MainMenuScreen(game));
        }
    }

    private void centered(SpriteBatch batch, BitmapFont font, String text,
                          float baseline, float r, float g, float b, float alpha) {
        font.setColor(r, g, b, alpha);
        glyphLayout.setText(font, text);
        font.draw(batch, text, (W - glyphLayout.width) * 0.5f, baseline);
        font.setColor(Color.WHITE);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        if (background != null) { background.dispose(); background = null; }
        if (eye != null) { eye.dispose(); eye = null; }
        if (eyeball != null) { eyeball.dispose(); eyeball = null; }
        if (barFrame != null) { barFrame.dispose(); barFrame = null; }
        if (barFill != null) { barFill.dispose(); barFill = null; }
    }
}
