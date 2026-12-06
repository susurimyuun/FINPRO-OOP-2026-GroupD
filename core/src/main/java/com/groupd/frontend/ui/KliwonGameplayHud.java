package com.groupd.frontend.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Disposable;

public class KliwonGameplayHud implements Disposable {

    private static final float SCREEN_W = 1280f;
    private static final float SCREEN_H = 720f;

    private static final float AMMO_TEXT_X = 1135f;
    private static final float AMMO_TEXT_Y = 90f;
    private static final float AMMO_HINT_Y = 63f;

    private final Texture labelPaper;
    private final Texture stitchedPanel;
    private final Texture heart;
    private final Texture hpFrame;
    private final Texture hpFill;
    private final Texture paperBoard;
    private final Texture clipboard;
    private final Texture pixel;

    private final BitmapFont headingFont;
    private final BitmapFont bodyFont;
    private final BitmapFont smallFont;
    private final GlyphLayout layout = new GlyphLayout();

    public KliwonGameplayHud() {
        labelPaper = load("ui/hud/label_paper.png");
        stitchedPanel = load("ui/hud/stitched_panel.png");
        heart = load("ui/hud/heart.png");
        hpFrame = load("ui/hud/hp_frame.png");
        hpFill = load("ui/hud/hp_fill.png");
        paperBoard = load("ui/overlays/paper_board.png");
        clipboard = load("ui/overlays/clipboard.png");

        Pixmap pixmap = new Pixmap(
            1, 1, Pixmap.Format.RGBA8888
        );

        pixmap.setColor(Color.WHITE);
        pixmap.fill();

        pixel = new Texture(pixmap);
        pixmap.dispose();

        if (Gdx.files.internal("fonts/poster.ttf").exists()) {
            FreeTypeFontGenerator generator =
                new FreeTypeFontGenerator(
                    Gdx.files.internal("fonts/poster.ttf")
                );

            headingFont = makeFont(generator, 29);
            bodyFont = makeFont(generator, 23);
            smallFont = makeFont(generator, 18);

            generator.dispose();
        } else {
            headingFont = new BitmapFont();
            headingFont.getData().setScale(1.55f);

            bodyFont = new BitmapFont();
            bodyFont.getData().setScale(1.20f);

            smallFont = new BitmapFont();
        }
    }

    private Texture load(String path) {
        Texture texture = new Texture(
            Gdx.files.internal(path)
        );

        texture.setFilter(
            Texture.TextureFilter.Linear,
            Texture.TextureFilter.Linear
        );

        return texture;
    }

    private BitmapFont makeFont(
        FreeTypeFontGenerator generator,
        int size
    ) {
        FreeTypeFontGenerator.FreeTypeFontParameter params =
            new FreeTypeFontGenerator.FreeTypeFontParameter();

        params.size = size;
        params.minFilter = Texture.TextureFilter.Linear;
        params.magFilter = Texture.TextureFilter.Linear;

        return generator.generateFont(params);
    }

    public void drawHud(
        SpriteBatch batch,
        int stage,
        int ghostsLeft,
        int score,
        float hp,
        float maxHp,
        int ammo,
        int maxAmmo
    ) {
        batch.setColor(Color.WHITE);

        drawLabel(
            batch,
            "STAGE " + String.format("%02d", stage),
            28f, 649f, 220f
        );

        drawLabel(
            batch,
            "GHOSTS LEFT: " + String.format("%02d", ghostsLeft),
            255f, 649f, 279f
        );

        drawLabel(
            batch,
            "SCORE: " + String.format("%06d", score),
            544f, 649f, 235f
        );

        float ratio = MathUtils.clamp(
            maxHp <= 0f ? 0f : hp / maxHp,
            0f, 1f
        );

        batch.setColor(
            0.16f, 0.05f, 0.06f, 0.92f
        );

        batch.draw(
            pixel,
            1040f, 665f,
            201f, 27f
        );

        batch.setColor(Color.WHITE);

        int visible = Math.round(
            hpFill.getWidth() * ratio
        );

        if (visible > 0) {
            batch.draw(
                hpFill,
                1040f, 663f,
                201f * ratio, 31f,
                0, 0,
                visible, hpFill.getHeight(),
                false, false
            );
        }

        batch.draw(
            hpFrame,
            1016f, 648f,
            246f, 65f
        );

        batch.draw(
            heart,
            963f, 640f,
            71f, 77f
        );

        drawText(
            batch,
            smallFont,
            Math.round(hp) + "/" + Math.round(maxHp),
            1140f,
            646f,
            new Color(0.95f, 0.85f, 0.75f, 1f),
            true
        );

        batch.draw(
            stitchedPanel,
            18f, 10f,
            252f, 113f
        );

        batch.draw(
            stitchedPanel,
            1009f, 10f,
            253f, 113f
        );

        drawText(
            batch,
            bodyFont,
            "WEAPON",
            143f, 82f,
            new Color(0.25f, 0.15f, 0.12f, 1f),
            true
        );

        drawText(
            batch,
            smallFont,
            "TEAM PLACEHOLDER",
            143f, 55f,
            new Color(0.40f, 0.25f, 0.21f, 1f),
            true
        );

        drawText(
            batch,
            bodyFont,
            "AMMO " + ammo + "/" + maxAmmo,
            AMMO_TEXT_X,
            AMMO_TEXT_Y,
            new Color(0.25f, 0.15f, 0.12f, 1f),
            true
        );

        drawText(
            batch,
            smallFont,
            "TEAM PLACEHOLDER",
            AMMO_TEXT_X,
            AMMO_HINT_Y,
            new Color(0.40f, 0.25f, 0.21f, 1f),
            true
        );
    }

    private void drawLabel(
        SpriteBatch batch,
        String text,
        float x,
        float y,
        float w
    ) {
        batch.setColor(Color.WHITE);

        batch.draw(
            labelPaper,
            x, y,
            w, 66f
        );

        drawText(
            batch,
            bodyFont,
            text,
            x + w * 0.5f,
            y + 39f,
            new Color(0.23f, 0.12f, 0.10f, 1f),
            true
        );
    }

    public void drawBoard(
        SpriteBatch batch,
        boolean leaderboard,
        String playerName
    ) {
        batch.setColor(
            0f, 0f, 0f, 0.74f
        );

        batch.draw(
            pixel,
            0f, 0f,
            SCREEN_W, SCREEN_H
        );

        batch.setColor(Color.WHITE);

        if (leaderboard) {
            batch.draw(
                paperBoard,
                365f, 85f,
                550f, 540f
            );

            drawText(
                batch, headingFont,
                "CASE RECORDS",
                640f, 559f,
                Color.DARK_GRAY, true
            );

            drawText(
                batch, bodyFont,
                "TOP SCORES",
                640f, 499f,
                Color.DARK_GRAY, true
            );

            drawText(
                batch, bodyFont,
                "1. UNKNOWN ........ 001250",
                640f, 417f,
                Color.DARK_GRAY, true
            );

            drawText(
                batch, bodyFont,
                "2. UNKNOWN ........ 000800",
                640f, 367f,
                Color.DARK_GRAY, true
            );

            drawText(
                batch, smallFont,
                "SAMPLE VALUES - BACKEND NOT CONNECTED",
                640f, 248f,
                Color.DARK_GRAY, true
            );

            drawText(
                batch, smallFont,
                "TAB TO CLOSE",
                640f, 212f,
                Color.DARK_GRAY, true
            );

        } else {
            batch.draw(
                clipboard,
                375f, 42f,
                530f, 615f
            );

            drawText(
                batch, headingFont,
                "CASE SUSPENDED",
                640f, 490f,
                Color.DARK_GRAY, true
            );

            drawText(
                batch, bodyFont,
                "EXORCIST: " + playerName,
                640f, 425f,
                Color.DARK_GRAY, true
            );

            drawText(
                batch, smallFont,
                "ESC TO CONTINUE",
                640f, 356f,
                Color.DARK_GRAY, true
            );
        }
    }

    public void drawPlaceholderCrosshair(
        SpriteBatch batch,
        float x,
        float y
    ) {
        batch.setColor(
            0.76f, 0.19f, 0.23f, 0.95f
        );

        batch.draw(
            pixel,
            x - 22f, y - 1f,
            15f, 2f
        );

        batch.draw(
            pixel,
            x + 7f, y - 1f,
            15f, 2f
        );

        batch.draw(
            pixel,
            x - 1f, y - 22f,
            2f, 15f
        );

        batch.draw(
            pixel,
            x - 1f, y + 7f,
            2f, 15f
        );

        batch.setColor(Color.WHITE);
    }

    public void drawText(
        SpriteBatch batch,
        BitmapFont font,
        String text,
        float x,
        float y,
        Color color,
        boolean centered
    ) {
        font.setColor(color);

        if (centered) {
            layout.setText(font, text);
            x -= layout.width * 0.5f;
        }

        font.draw(
            batch, text, x, y
        );
    }

    @Override
    public void dispose() {
        labelPaper.dispose();
        stitchedPanel.dispose();
        heart.dispose();
        hpFrame.dispose();
        hpFill.dispose();
        paperBoard.dispose();
        clipboard.dispose();
        pixel.dispose();

        headingFont.dispose();
        bodyFont.dispose();
        smallFont.dispose();
    }
}
