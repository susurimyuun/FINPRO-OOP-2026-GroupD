
package com.groupd.frontend.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.groupd.frontend.Main;

public class LoadingScreen extends ScreenAdapter {

    private static final float WIDTH = 1280f;
    private static final float HEIGHT = 720f;
    private static final String ASSETS = "ui/loading/";

    private static final float EYE_CENTER_X = 640f;
    private static final float EYE_CENTER_Y = 471f;
    private static final float EYE_WIDTH = 305f;
    private static final float EYE_HEIGHT = 265f;
    private static final float BALL_SIZE = 100f;

    private static final float BAR_X = 340f;
    private static final float BAR_Y = 130f;
    private static final float BAR_WIDTH = 600f;
    private static final float BAR_HEIGHT = 138f;

    private static final float FILL_X = 366f;
    private static final float FILL_Y = 150f;
    private static final float FILL_WIDTH = 548f;
    private static final float FILL_HEIGHT = 98f;

    private static final float TITLE_Y = 304f;
    private static final float PERCENT_Y = 105f;
    private static final float SUBTITLE_Y = 58f;

    private static final float RITUAL_SECONDS = 3.2f;
    private static final float FULL_HOLD_SECONDS = 0.45f;
    private static final float FADE_SECONDS = 0.55f;

    private final Main game;

    private FitViewport viewport;
    private SpriteBatch batch;

    private Texture background;
    private Texture eyeFrame;
    private Texture eyeball;
    private Texture barFrame;
    private Texture barFill;
    private Texture blackPixel;

    private BitmapFont titleFont;
    private BitmapFont percentFont;
    private BitmapFont smallFont;

    private final GlyphLayout textLayout = new GlyphLayout();

    private float elapsed;
    private int previousPercent = -1;
    private String percentText = "0%";
    private boolean transitioned;

    public LoadingScreen(Main game) {
        this.game = game;
    }

    @Override
    public void show() {
        if (batch != null) return;

        viewport = new FitViewport(WIDTH, HEIGHT);
        viewport.update(
            Gdx.graphics.getWidth(),
            Gdx.graphics.getHeight(),
            true
        );

        batch = new SpriteBatch();

        background = load("loading_bg.png");
        eyeFrame = load("eye_frame.png");
        eyeball = load("eyeball.png");
        barFrame = load("loading_bar_frame.png");
        barFill = load("loading_bar_fill.png");

        Pixmap pixel = new Pixmap(
            1, 1, Pixmap.Format.RGBA8888
        );

        pixel.setColor(Color.WHITE);
        pixel.fill();

        blackPixel = new Texture(pixel);
        pixel.dispose();

        FreeTypeFontGenerator generator =
            new FreeTypeFontGenerator(
                Gdx.files.internal("fonts/poster.ttf")
            );

        titleFont = createFont(generator, 32);
        percentFont = createFont(generator, 28);
        smallFont = createFont(generator, 18);

        generator.dispose();

        elapsed = 0f;
        transitioned = false;
    }

    private Texture load(String filename) {
        Texture texture = new Texture(
            Gdx.files.internal(ASSETS + filename)
        );

        texture.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        return texture;
    }

    private BitmapFont createFont(
        FreeTypeFontGenerator generator,
        int size
    ) {
        FreeTypeFontGenerator.FreeTypeFontParameter parameter =
            new FreeTypeFontGenerator.FreeTypeFontParameter();

        parameter.size = size;
        parameter.minFilter = Texture.TextureFilter.Linear;
        parameter.magFilter = Texture.TextureFilter.Linear;

        return generator.generateFont(parameter);
    }

    @Override
    public void render(float delta) {
        if (batch == null || transitioned) return;

        float dt = Math.min(delta, 0.05f);
        elapsed += dt;

        float progress = Interpolation.sine.apply(
            MathUtils.clamp(
                elapsed / RITUAL_SECONDS,
                0f, 1f
            )
        );

        int percent = Math.round(progress * 100f);

        if (percent != previousPercent) {
            previousPercent = percent;
            percentText = percent + "%";
        }

        Gdx.gl.glClearColor(
            0.02f, 0.02f, 0.025f, 1f
        );

        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        viewport.apply();

        batch.setProjectionMatrix(
            viewport.getCamera().combined
        );

        batch.begin();
        batch.setColor(Color.WHITE);

        batch.draw(
            background,
            0f, 0f,
            WIDTH, HEIGHT
        );

        drawEye();
        drawTitle();
        drawMeter(progress);

        float fadeStart =
            RITUAL_SECONDS + FULL_HOLD_SECONDS;

        if (elapsed > fadeStart) {
            float alpha = Interpolation.fade.apply(
                MathUtils.clamp(
                    (elapsed - fadeStart) / FADE_SECONDS,
                    0f, 1f
                )
            );

            batch.setColor(0f, 0f, 0f, alpha);

            batch.draw(
                blackPixel,
                0f, 0f,
                WIDTH, HEIGHT
            );
        }

        batch.setColor(Color.WHITE);
        batch.end();

        if (elapsed >= fadeStart + FADE_SECONDS) {
            transitioned = true;
            game.setScreen(new MainMenuScreen(game));
            dispose();
        }
    }

    private void drawEye() {
        float enter = Interpolation.sineOut.apply(
            MathUtils.clamp(
                (elapsed - 0.12f) / 0.55f,
                0f, 1f
            )
        );

        float alpha = Interpolation.fade.apply(
            MathUtils.clamp(
                (elapsed - 0.12f) / 0.55f,
                0f, 1f
            )
        );

        float scale = MathUtils.lerp(
            0.94f, 1f, enter
        );

        float rise = -18f * (1f - enter);

        float blinkPhase = elapsed % 2.25f;
        float blink = 0f;

        if (blinkPhase > 1.62f &&
            blinkPhase < 1.94f) {

            blink = 1f -
                Math.abs(blinkPhase - 1.78f) / 0.16f;

            blink = MathUtils.clamp(
                blink, 0f, 1f
            );
        }

        float blinkScale = 1f - blink * 0.88f;

        float eyeW = EYE_WIDTH * scale;
        float eyeH = EYE_HEIGHT * scale * blinkScale;

        float eyeY =
            EYE_CENTER_Y - eyeH / 2f + rise;

        batch.setColor(1f, 1f, 1f, alpha);

        batch.draw(
            eyeFrame,
            EYE_CENTER_X - eyeW / 2f,
            eyeY,
            eyeW, eyeH
        );

        float lookX =
            MathUtils.sin(elapsed * 1.15f) * 12f
                + MathUtils.sin(elapsed * 0.37f) * 4f;

        float lookY =
            MathUtils.cos(elapsed * 0.83f) * 5f;

        float mouseX =
            (Gdx.input.getX() /
                (float) Math.max(
                    1, Gdx.graphics.getWidth()
                ) - 0.5f) * 2f;

        float mouseY =
            (Gdx.input.getY() /
                (float) Math.max(
                    1, Gdx.graphics.getHeight()
                ) - 0.5f) * 2f;

        lookX += mouseX * 4f;
        lookY -= mouseY * 2f;

        float ballW = BALL_SIZE * scale;
        float ballH = BALL_SIZE * scale * blinkScale;

        float ballX =
            EYE_CENTER_X - ballW / 2f + lookX;

        float ballY =
            EYE_CENTER_Y - ballH / 2f
                + lookY + rise;

        float glow = 0.11f +
            0.05f *
                (MathUtils.sin(elapsed * 3.4f) + 1f);

        batch.setColor(
            1f, 0.18f, 0.2f,
            alpha * glow
        );

        batch.draw(
            eyeball,
            ballX - 8f, ballY - 8f,
            ballW + 16f, ballH + 16f
        );

        batch.setColor(1f, 1f, 1f, alpha);

        batch.draw(
            eyeball,
            ballX, ballY,
            ballW, ballH
        );

        batch.setColor(Color.WHITE);
    }

    private void drawTitle() {
        float alpha = Interpolation.fade.apply(
            MathUtils.clamp(
                (elapsed - 0.48f) / 0.55f,
                0f, 1f
            )
        );

        centered(
            titleFont,
            "PREPARING THE RITUAL...",
            TITLE_Y,
            0.87f, 0.81f, 0.74f, alpha
        );

        centered(
            smallFont,
            "DO NOT ANSWER WHEN THEY CALL YOUR NAME",
            SUBTITLE_Y,
            0.58f, 0.42f, 0.42f,
            alpha * 0.85f
        );
    }

    private void drawMeter(float progress) {
        float alpha = Interpolation.fade.apply(
            MathUtils.clamp(
                (elapsed - 0.65f) / 0.5f,
                0f, 1f
            )
        );

        int sourceWidth = Math.round(
            barFill.getWidth() * progress
        );

        batch.setColor(1f, 1f, 1f, alpha);

        if (sourceWidth > 0) {
            batch.draw(
                barFill,
                FILL_X, FILL_Y,
                FILL_WIDTH * progress,
                FILL_HEIGHT,
                0, 0,
                sourceWidth,
                barFill.getHeight(),
                false, false
            );
        }

        batch.draw(
            barFrame,
            BAR_X, BAR_Y,
            BAR_WIDTH, BAR_HEIGHT
        );

        batch.setColor(Color.WHITE);

        centered(
            percentFont,
            percentText,
            PERCENT_Y,
            0.95f, 0.84f, 0.77f,
            alpha
        );
    }

    private void centered(
        BitmapFont font,
        String text,
        float y,
        float red,
        float green,
        float blue,
        float alpha
    ) {
        font.setColor(red, green, blue, alpha);
        textLayout.setText(font, text);

        font.draw(
            batch,
            textLayout,
            (WIDTH - textLayout.width) * 0.5f,
            y
        );
    }

    @Override
    public void resize(int width, int height) {
        if (viewport != null) {
            viewport.update(width, height, true);
        }
    }

    @Override
    public void dispose() {
        if (background != null) {
            background.dispose();
            background = null;
        }

        if (eyeFrame != null) {
            eyeFrame.dispose();
            eyeFrame = null;
        }

        if (eyeball != null) {
            eyeball.dispose();
            eyeball = null;
        }

        if (barFrame != null) {
            barFrame.dispose();
            barFrame = null;
        }

        if (barFill != null) {
            barFill.dispose();
            barFill = null;
        }

        if (blackPixel != null) {
            blackPixel.dispose();
            blackPixel = null;
        }

        if (titleFont != null) {
            titleFont.dispose();
            titleFont = null;
        }

        if (percentFont != null) {
            percentFont.dispose();
            percentFont = null;
        }

        if (smallFont != null) {
            smallFont.dispose();
            smallFont = null;
        }

        if (batch != null) {
            batch.dispose();
            batch = null;
        }
    }
}
