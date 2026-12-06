package com.groupd.frontend.screen.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.groupd.frontend.config.GameConfig;

/**
 * Pause overlay triggered by ESC during gameplay with Resume, Restart Stage,
 * Mute toggle, SFX/BGM volume cycling, and Main Menu actions.
 */
public class PauseOverlay {
    public enum Action {
        NONE,
        RESUME,
        RESTART_STAGE,
        TOGGLE_MUTE,
        CYCLE_SFX_VOL,
        CYCLE_BGM_VOL,
        MAIN_MENU
    }

    private static final Color DIM_BG = new Color(0.02f, 0.02f, 0.06f, 0.76f);
    private static final Color PANEL_BG = new Color(0.07f, 0.08f, 0.14f, 0.96f);
    private static final Color PANEL_BORDER = new Color(0.85f, 0.72f, 0.38f, 0.92f);
    private static final Color TITLE_COLOR = new Color(1.0f, 0.88f, 0.48f, 1.0f);
    private static final Color BTN_RESUME_COLOR = new Color(0.18f, 0.52f, 0.36f, 0.95f);
    private static final Color BTN_RESTART_COLOR = new Color(0.68f, 0.22f, 0.20f, 0.95f);
    private static final Color BTN_MUTE_COLOR = new Color(0.18f, 0.38f, 0.54f, 0.95f);
    private static final Color BTN_VOL_COLOR = new Color(0.16f, 0.26f, 0.40f, 0.95f);
    private static final Color BTN_MENU_COLOR = new Color(0.24f, 0.24f, 0.32f, 0.95f);

    private final float panelX;
    private final float panelY;
    private final float panelW = 440f;
    private final float panelH = 468f;
    private final UiButton resumeBtn;
    private final UiButton restartBtn;
    private final UiButton muteBtn;
    private final UiButton sfxVolBtn;
    private final UiButton bgmVolBtn;
    private final UiButton menuBtn;
    private final GlyphLayout layout;

    public PauseOverlay() {
        this.panelX = (GameConfig.WORLD_WIDTH - panelW) * 0.5f;
        this.panelY = (GameConfig.WORLD_HEIGHT - panelH) * 0.5f;
        this.layout = new GlyphLayout();

        float btnW = 340f;
        float btnH = 48f;
        float btnX = panelX + (panelW - btnW) * 0.5f;
        float halfW = (btnW - 12f) * 0.5f;

        this.resumeBtn = new UiButton(btnX, panelY + 306f, btnW, btnH, "RESUME [ESC]", BTN_RESUME_COLOR);
        this.restartBtn = new UiButton(btnX, panelY + 244f, btnW, btnH, "RESTART STAGE", BTN_RESTART_COLOR);
        this.muteBtn = new UiButton(btnX, panelY + 182f, btnW, btnH, "AUDIO: ON [M]", BTN_MUTE_COLOR);
        this.sfxVolBtn = new UiButton(btnX, panelY + 120f, halfW, btnH, "SFX: 100%", BTN_VOL_COLOR);
        this.bgmVolBtn = new UiButton(btnX + halfW + 12f, panelY + 120f, halfW, btnH, "BGM: 42%", BTN_VOL_COLOR);
        this.menuBtn = new UiButton(btnX, panelY + 46f, btnW, btnH, "MAIN MENU", BTN_MENU_COLOR);
    }

    public void updateHover(float worldX, float worldY) {
        resumeBtn.updateHover(worldX, worldY);
        restartBtn.updateHover(worldX, worldY);
        muteBtn.updateHover(worldX, worldY);
        sfxVolBtn.updateHover(worldX, worldY);
        bgmVolBtn.updateHover(worldX, worldY);
        menuBtn.updateHover(worldX, worldY);
    }

    public Action handleClick(float worldX, float worldY) {
        if (resumeBtn.contains(worldX, worldY)) return Action.RESUME;
        if (restartBtn.contains(worldX, worldY)) return Action.RESTART_STAGE;
        if (muteBtn.contains(worldX, worldY)) return Action.TOGGLE_MUTE;
        if (sfxVolBtn.contains(worldX, worldY)) return Action.CYCLE_SFX_VOL;
        if (bgmVolBtn.contains(worldX, worldY)) return Action.CYCLE_BGM_VOL;
        if (menuBtn.contains(worldX, worldY)) return Action.MAIN_MENU;
        return Action.NONE;
    }

    public void render(
            SpriteBatch batch,
            Texture whitePixel,
            BitmapFont titleFont,
            BitmapFont headingFont,
            BitmapFont bodyFont,
            boolean muted,
            float sfxVolume,
            float bgmVolume) {
        muteBtn.setLabel(muted ? "AUDIO: MUTED [M]" : "AUDIO: ON [M]");
        sfxVolBtn.setLabel("SFX: " + Math.round(sfxVolume * 100f) + "%");
        bgmVolBtn.setLabel("BGM: " + Math.round(bgmVolume * 100f) + "%");

        batch.setColor(DIM_BG);
        batch.draw(whitePixel, 0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);

        batch.setColor(PANEL_BG);
        batch.draw(whitePixel, panelX, panelY, panelW, panelH);

        batch.setColor(PANEL_BORDER);
        batch.draw(whitePixel, panelX, panelY, panelW, 3f);
        batch.draw(whitePixel, panelX, panelY + panelH - 3f, panelW, 3f);
        batch.draw(whitePixel, panelX, panelY, 3f, panelH);
        batch.draw(whitePixel, panelX + panelW - 3f, panelY, 3f, panelH);
        batch.setColor(Color.WHITE);

        String heading = "PAUSED";
        layout.setText(titleFont, heading);
        titleFont.setColor(TITLE_COLOR);
        titleFont.draw(batch, heading, panelX + (panelW - layout.width) * 0.5f, panelY + panelH - 32f);
        titleFont.setColor(Color.WHITE);

        resumeBtn.render(batch, whitePixel, headingFont);
        restartBtn.render(batch, whitePixel, headingFont);
        muteBtn.render(batch, whitePixel, headingFont);
        sfxVolBtn.render(batch, whitePixel, bodyFont);
        bgmVolBtn.render(batch, whitePixel, bodyFont);
        menuBtn.render(batch, whitePixel, headingFont);
    }
}
