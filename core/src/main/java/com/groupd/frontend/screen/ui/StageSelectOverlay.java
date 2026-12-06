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
 * Unlocked Stage Select modal letting players replay any stage up to their
 * highest reached stage (Stages 1-4).
 */
public class StageSelectOverlay {
    private static final Color DIM_BG = new Color(0.02f, 0.02f, 0.05f, 0.82f);
    private static final Color PANEL_BG = new Color(0.06f, 0.08f, 0.14f, 0.97f);
    private static final Color BORDER_GOLD = new Color(0.88f, 0.74f, 0.36f, 0.92f);
    private static final Color STAGE_UNLOCKED_COLOR = new Color(0.18f, 0.46f, 0.56f, 0.96f);
    private static final Color STAGE_BOSS_COLOR = new Color(0.22f, 0.52f, 0.32f, 0.96f);
    private static final Color STAGE_LOCKED_COLOR = new Color(0.18f, 0.20f, 0.25f, 0.76f);
    private static final Color CLOSE_BTN_COLOR = new Color(0.58f, 0.20f, 0.22f, 0.96f);

    private static final String[] STAGE_LABELS = {
        "STAGE 1: HAUNTED COURTYARD  (Normal Spirits)",
        "STAGE 2: NIGHT OF TERROR  (Normal + Elites)",
        "STAGE 3: ELITE SWARM  (3:1 Elite Onslaught)",
        "STAGE 4: BUTO IJO  (Final 3-Phase Boss)"
    };

    private final float panelW = 660f;
    private final float panelH = 470f;
    private final float panelX;
    private final float panelY;
    private final UiButton[] stageBtns;
    private final UiButton closeBtn;
    private final GlyphLayout layout;

    public StageSelectOverlay() {
        this.panelX = (GameConfig.WORLD_WIDTH - panelW) * 0.5f;
        this.panelY = (GameConfig.WORLD_HEIGHT - panelH) * 0.5f;
        this.layout = new GlyphLayout();
        this.stageBtns = new UiButton[GameConfig.MAX_STAGE];

        float btnW = 580f;
        float btnH = 58f;
        float btnX = panelX + (panelW - btnW) * 0.5f;
        for (int i = 0; i < GameConfig.MAX_STAGE; i++) {
            float by = panelY + panelH - 148f - i * 72f;
            Color c = (i == GameConfig.MAX_STAGE - 1) ? STAGE_BOSS_COLOR : STAGE_UNLOCKED_COLOR;
            stageBtns[i] = new UiButton(btnX, by, btnW, btnH, STAGE_LABELS[i], c);
        }
        this.closeBtn = new UiButton(panelX + (panelW - 220f) * 0.5f, panelY + 24f, 220f, 46f, "BACK [ESC]", CLOSE_BTN_COLOR);
    }

    public void updateHover(float worldX, float worldY) {
        for (UiButton btn : stageBtns) {
            btn.updateHover(worldX, worldY);
        }
        closeBtn.updateHover(worldX, worldY);
    }

    /**
     * Returns selected stage number (1..4) if an unlocked stage was clicked,
     * -1 if close was clicked, or 0 if nothing / locked stage was clicked.
     */
    public int handleClick(float worldX, float worldY) {
        if (closeBtn.contains(worldX, worldY)) {
            return -1;
        }
        int highest = SaveManager.getInstance().getHighestStageUnlocked();
        for (int i = 0; i < stageBtns.length; i++) {
            int stageNum = i + 1;
            if (stageBtns[i].contains(worldX, worldY) && stageNum <= highest) {
                return stageNum;
            }
        }
        return 0;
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
        BitmapFont heading = assets.getHeadingFont();
        BitmapFont body = assets.getBodyFont();
        BitmapFont small = assets.getSmallFont();

        int highest = SaveManager.getInstance().getHighestStageUnlocked();

        batch.setColor(DIM_BG);
        batch.draw(pixel, 0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);

        batch.setColor(PANEL_BG);
        batch.draw(pixel, panelX, panelY, panelW, panelH);
        batch.setColor(BORDER_GOLD);
        batch.draw(pixel, panelX, panelY, panelW, 3f);
        batch.draw(pixel, panelX, panelY + panelH - 3f, panelW, 3f);
        batch.draw(pixel, panelX, panelY, 3f, panelH);
        batch.draw(pixel, panelX + panelW - 3f, panelY, 3f, panelH);
        batch.setColor(Color.WHITE);

        String title = "SELECT STAGE";
        heading.setColor(0.98f, 0.86f, 0.44f, 1f);
        layout.setText(heading, title);
        heading.draw(batch, title, panelX + (panelW - layout.width) * 0.5f, panelY + panelH - 26f);
        heading.setColor(Color.WHITE);

        String sub = "Unlocked up to Stage " + highest + " / " + GameConfig.MAX_STAGE;
        small.setColor(0.76f, 0.84f, 0.92f, 1f);
        layout.setText(small, sub);
        small.draw(batch, sub, panelX + (panelW - layout.width) * 0.5f, panelY + panelH - 64f);
        small.setColor(Color.WHITE);

        for (int i = 0; i < stageBtns.length; i++) {
            int stageNum = i + 1;
            boolean unlocked = stageNum <= highest;
            UiButton btn = stageBtns[i];
            btn.setEnabled(unlocked);
            btn.setLabel(unlocked ? STAGE_LABELS[i] : ("LOCKED  -  " + STAGE_LABELS[i]));
            Color base = unlocked
                    ? (stageNum == GameConfig.MAX_STAGE ? STAGE_BOSS_COLOR : STAGE_UNLOCKED_COLOR)
                    : STAGE_LOCKED_COLOR;
            btn.setBaseColor(base);
            btn.render(batch, pixel, heading);
        }

        closeBtn.render(batch, pixel, heading);
    }
}
