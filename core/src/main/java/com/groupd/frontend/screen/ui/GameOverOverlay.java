package com.groupd.frontend.screen.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.core.AssetLoader;

/**
 * Overlay shown when Player HP reaches 0, rendered natively on the weathered
 * torn-parchment {@code paper_board.png} with organic torn-paper buttons.
 */
public class GameOverOverlay {
    private static final Color DIM_BG = new Color(0.055f, 0.050f, 0.046f, 0.82f);
    private static final Color BOARD_TINT = new Color(0.92f, 0.87f, 0.81f, 1f);
    private static final Color TITLE_BLOOD_INK = KliwonTheme.RED_VELVET;
    private static final Color SUB_INK = KliwonTheme.CHARCOAL_SOOT;
    private static final Color HINT_INK = KliwonTheme.AGED_BRASS;
    private static final Color RESTART_COLOR = KliwonTheme.BTN_RED_VELVET;
    private static final Color MENU_COLOR = KliwonTheme.BTN_CHARCOAL_SOOT;

    private final float boardW = 640f;
    private final float boardH = 446f;
    private final float boardX;
    private final float boardY;
    private final UiButton restartButton;
    private final UiButton menuButton;
    private final GlyphLayout layout;

    public GameOverOverlay() {
        this.boardX = (GameConfig.WORLD_WIDTH - boardW) * 0.5f;
        this.boardY = (GameConfig.WORLD_HEIGHT - boardH) * 0.5f;
        float btnW = 356f;
        float btnH = 58f;
        float centerX = (GameConfig.WORLD_WIDTH - btnW) * 0.5f;
        this.restartButton = new UiButton(centerX, boardY + 148f, btnW, btnH, "RESTART STAGE", RESTART_COLOR);
        this.menuButton = new UiButton(centerX, boardY + 78f, btnW, btnH, "MAIN MENU", MENU_COLOR);
        this.layout = new GlyphLayout();
    }

    public boolean isRestartClicked(float worldX, float worldY) {
        return restartButton.contains(worldX, worldY);
    }

    public boolean isMenuClicked(float worldX, float worldY) {
        return menuButton.contains(worldX, worldY);
    }

    public void render(SpriteBatch batch, int stageNumber, float mouseX, float mouseY) {
        AssetLoader assets = AssetLoader.getInstance();
        Texture pixel = assets.getWhitePixel();
        Texture paperBoard = assets.getOverlayPaperBoard();
        BitmapFont titleFont = assets.getTitleFont();
        BitmapFont headingFont = assets.getHeadingFont();
        BitmapFont typewriter = assets.getTypewriterFont();
        BitmapFont mono = (typewriter != null) ? typewriter : assets.getBodyFont();

        batch.setColor(DIM_BG);
        batch.draw(pixel, 0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);

        if (paperBoard != null) {
            batch.setColor(0f, 0f, 0f, 0.54f);
            batch.draw(paperBoard, boardX + 10f, boardY - 12f, boardW, boardH);
            batch.setColor(BOARD_TINT);
            batch.draw(paperBoard, boardX, boardY, boardW, boardH);
        } else {
            batch.setColor(KliwonTheme.PAPER);
            batch.draw(pixel, boardX, boardY, boardW, boardH);
        }
        batch.setColor(Color.WHITE);

        String title = "GAME OVER";
        titleFont.setColor(TITLE_BLOOD_INK);
        layout.setText(titleFont, title);
        titleFont.draw(batch, title, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, boardY + boardH - 52f);
        titleFont.setColor(Color.WHITE);

        float origSX = mono.getData().scaleX;
        float origSY = mono.getData().scaleY;
        float maxInnerW = boardW - 116f;

        float subRel = 0.88f;
        mono.getData().setScale(origSX * subRel, origSY * subRel);
        String subtitle = "YOU FELL ON STAGE " + stageNumber + ". RETRY THIS NIGHT?";
        layout.setText(mono, subtitle);
        if (layout.width > maxInnerW && layout.width > 0f) {
            float fit = maxInnerW / layout.width;
            mono.getData().setScale(origSX * subRel * fit, origSY * subRel * fit);
            layout.setText(mono, subtitle);
        }
        mono.setColor(SUB_INK);
        mono.draw(batch, subtitle, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, boardY + boardH - 150f);

        restartButton.setLabel("RESTART STAGE " + stageNumber);
        restartButton.updateHover(mouseX, mouseY);
        restartButton.render(batch, pixel, headingFont);

        menuButton.updateHover(mouseX, mouseY);
        menuButton.render(batch, pixel, headingFont);

        float hintRel = 0.72f;
        mono.getData().setScale(origSX * hintRel, origSY * hintRel);
        mono.setColor(HINT_INK);
        String hint = "PRESS [ENTER] OR [SPACE] TO RESTART IMMEDIATELY";
        layout.setText(mono, hint);
        if (layout.width > maxInnerW && layout.width > 0f) {
            float fit = maxInnerW / layout.width;
            mono.getData().setScale(origSX * hintRel * fit, origSY * hintRel * fit);
            layout.setText(mono, hint);
        }
        mono.draw(batch, hint, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, boardY + 46f);
        mono.getData().setScale(origSX, origSY);
        mono.setColor(Color.WHITE);
    }
}
