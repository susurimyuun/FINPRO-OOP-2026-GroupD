package com.groupd.frontend.screen.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.core.AssetLoader;
import com.groupd.frontend.core.SaveManager;

/**
 * Confidential Case File / Stage Select modal rendered natively on the torn
 * parchment {@code paper_board.png} with organic torn-paper buttons and
 * typewriter subtitles matching KLIWON's analog-horror dossier aesthetic.
 */
public class StageSelectOverlay {
    public static final int ACTION_NONE = 0;
    public static final int ACTION_CLOSE = -1;
    public static final int ACTION_NEW_GAME = -2;
    public static final int ACTION_CONTINUE = -3;

    private static final Color DIM_BG = new Color(0.055f, 0.052f, 0.048f, 0.80f);
    private static final Color BOARD_TINT = new Color(0.93f, 0.89f, 0.83f, 1f);
    private static final Color TITLE_INK = KliwonTheme.CHARCOAL_SOOT;
    private static final Color SUB_INK = KliwonTheme.AGED_BRASS;
    private static final Color INK_RULE = new Color(0.416f, 0.290f, 0.145f, 0.42f);

    private static final Color NEW_GAME_COLOR = KliwonTheme.BTN_AGED_BRASS;
    private static final Color CONTINUE_ENABLED_COLOR = KliwonTheme.BTN_CHARCOAL_SOOT;
    private static final Color STAGE_UNLOCKED_COLOR = KliwonTheme.BTN_BUTTERCREAM;
    private static final Color STAGE_FINAL_COLOR = KliwonTheme.BTN_RED_VELVET;
    private static final Color LOCKED_COLOR = KliwonTheme.BTN_LOCKED;
    private static final Color CLOSE_BTN_COLOR = KliwonTheme.BTN_CHARCOAL_SOOT;

    private static final String[] STAGE_LABELS = {
        "STAGE 1: HAUNTED COURTYARD  (Normal Spirits)",
        "STAGE 2: NIGHT OF TERROR  (Normal + Elites)",
        "STAGE 3: ELITE SWARM  (Final 3:1 Onslaught)"
    };

    private final float boardW = 750f;
    private final float boardH = 492f;
    private final float boardX;
    private final float boardY;
    private final UiButton newGameBtn;
    private final UiButton continueBtn;
    private final UiButton[] stageBtns;
    private final UiButton closeBtn;
    private final GlyphLayout layout;

    public StageSelectOverlay() {
        this.boardX = (GameConfig.WORLD_WIDTH - boardW) * 0.5f;
        this.boardY = (GameConfig.WORLD_HEIGHT - boardH) * 0.5f;
        this.layout = new GlyphLayout();
        this.stageBtns = new UiButton[GameConfig.MAX_STAGE];

        float rowW = 608f;
        float rowX = boardX + (boardW - rowW) * 0.5f;

        float quickGap = 14f;
        float quickW = (rowW - quickGap) * 0.5f;
        float quickY = boardY + 318f;
        this.newGameBtn = new UiButton(rowX, quickY, quickW, 54f, "NEW GAME (STAGE 1)", NEW_GAME_COLOR);
        this.continueBtn = new UiButton(rowX + quickW + quickGap, quickY, quickW, 54f, "CONTINUE", CONTINUE_ENABLED_COLOR);

        float stageH = 54f;
        float stageStep = 62f;
        float firstStageY = boardY + 236f;
        for (int i = 0; i < GameConfig.MAX_STAGE; i++) {
            float by = firstStageY - i * stageStep;
            Color c = (i == GameConfig.MAX_STAGE - 1) ? STAGE_FINAL_COLOR : STAGE_UNLOCKED_COLOR;
            stageBtns[i] = new UiButton(rowX, by, rowW, stageH, STAGE_LABELS[i], c);
        }
        this.closeBtn = new UiButton(boardX + (boardW - 236f) * 0.5f, boardY + 36f, 236f, 48f, "BACK [ESC]", CLOSE_BTN_COLOR);
    }

    public void updateHover(float worldX, float worldY) {
        newGameBtn.updateHover(worldX, worldY);
        continueBtn.updateHover(worldX, worldY);
        for (UiButton btn : stageBtns) {
            btn.updateHover(worldX, worldY);
        }
        closeBtn.updateHover(worldX, worldY);
    }

    public int handleClick(float worldX, float worldY) {
        if (closeBtn.contains(worldX, worldY)) {
            return ACTION_CLOSE;
        }
        if (newGameBtn.contains(worldX, worldY)) {
            return ACTION_NEW_GAME;
        }
        SaveManager saveManager = SaveManager.getInstance();
        if (continueBtn.contains(worldX, worldY) && saveManager.hasSaveData()) {
            return ACTION_CONTINUE;
        }
        int highest = saveManager.getHighestStageUnlocked();
        for (int i = 0; i < stageBtns.length; i++) {
            int stageNum = i + 1;
            if (stageBtns[i].contains(worldX, worldY) && stageNum <= highest) {
                return stageNum;
            }
        }
        return ACTION_NONE;
    }

    public boolean isLockedStageClicked(float worldX, float worldY) {
        int highest = SaveManager.getInstance().getHighestStageUnlocked();
        for (int i = 0; i < stageBtns.length; i++) {
            int stageNum = i + 1;
            if (stageBtns[i].contains(worldX, worldY) && stageNum > highest) {
                return true;
            }
        }
        return false;
    }

    public void render(SpriteBatch batch) {
        AssetLoader assets = AssetLoader.getInstance();
        Texture pixel = assets.getWhitePixel();
        Texture paperBoard = assets.getOverlayPaperBoard();
        BitmapFont heading = assets.getHeadingFont();
        BitmapFont typewriter = assets.getTypewriterFont();
        BitmapFont subFont = (typewriter != null) ? typewriter : assets.getSmallFont();

        SaveManager saveManager = SaveManager.getInstance();
        boolean hasSave = saveManager.hasSaveData();
        int savedStage = saveManager.loadLastStage();
        int highest = saveManager.getHighestStageUnlocked();

        batch.setColor(DIM_BG);
        batch.draw(pixel, 0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);

        if (paperBoard != null) {
            batch.setColor(0f, 0f, 0f, 0.52f);
            batch.draw(paperBoard, boardX + 10f, boardY - 12f, boardW, boardH);
            batch.setColor(BOARD_TINT);
            batch.draw(paperBoard, boardX, boardY, boardW, boardH);
        } else {
            batch.setColor(KliwonTheme.PAPER);
            batch.draw(pixel, boardX, boardY, boardW, boardH);
        }

        // Faint typewriter dashed divider rule between quick actions and case list
        batch.setColor(INK_RULE);
        float ruleY = boardY + 302f;
        for (float rx = boardX + 76f; rx < boardX + boardW - 76f; rx += 10f) {
            batch.draw(pixel, rx, ruleY, 5f, 1.5f);
        }
        batch.setColor(Color.WHITE);

        String title = "CONFIDENTIAL CASE FILES";
        heading.setColor(TITLE_INK);
        layout.setText(heading, title);
        heading.draw(batch, title, boardX + (boardW - layout.width) * 0.5f, boardY + boardH - 38f);
        heading.setColor(Color.WHITE);

        String sub = "EXORCIST: " + saveManager.getPlayerName()
                + "   |   UNLOCKED: " + highest + " / " + GameConfig.MAX_STAGE;
        float origSX = subFont.getData().scaleX;
        float origSY = subFont.getData().scaleY;
        float subRel = 0.84f;
        subFont.getData().setScale(origSX * subRel, origSY * subRel);
        layout.setText(subFont, sub);
        float maxSubW = boardW - 132f;
        if (layout.width > maxSubW && layout.width > 0f) {
            float fit = maxSubW / layout.width;
            subFont.getData().setScale(origSX * subRel * fit, origSY * subRel * fit);
            layout.setText(subFont, sub);
        }
        subFont.setColor(SUB_INK);
        subFont.draw(batch, sub, boardX + (boardW - layout.width) * 0.5f, boardY + boardH - 80f);
        subFont.getData().setScale(origSX, origSY);
        subFont.setColor(Color.WHITE);

        newGameBtn.render(batch, pixel, heading);

        continueBtn.setEnabled(hasSave);
        continueBtn.setLabel(hasSave ? ("CONTINUE (STAGE " + savedStage + ")") : "NO AUTO-SAVE YET");
        continueBtn.setBaseColor(hasSave ? CONTINUE_ENABLED_COLOR : LOCKED_COLOR);
        continueBtn.render(batch, pixel, heading);

        for (int i = 0; i < stageBtns.length; i++) {
            int stageNum = i + 1;
            boolean unlocked = stageNum <= highest;
            UiButton btn = stageBtns[i];
            btn.setEnabled(unlocked);
            btn.setLabel(unlocked ? STAGE_LABELS[i] : ("LOCKED  -  " + STAGE_LABELS[i]));
            Color base = unlocked
                    ? (stageNum == GameConfig.MAX_STAGE ? STAGE_FINAL_COLOR : STAGE_UNLOCKED_COLOR)
                    : LOCKED_COLOR;
            btn.setBaseColor(base);
            btn.render(batch, pixel, heading);
        }

        closeBtn.render(batch, pixel, heading);
    }
}
