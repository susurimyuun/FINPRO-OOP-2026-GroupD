package com.groupd.frontend.screen.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.core.AssetLoader;

/**
 * Pause overlay triggered by ESC during gameplay, rendered natively onto the
 * weathered horror {@code clipboard.png} with organic torn-paper buttons
 * (no overlapping heading text over the metal clip).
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

    private static final Color DIM_BG = new Color(0.055f, 0.052f, 0.048f, 0.80f);
    private static final Color BTN_RESUME_COLOR = KliwonTheme.BTN_AGED_BRASS;
    private static final Color BTN_RESTART_COLOR = KliwonTheme.BTN_RED_VELVET;
    private static final Color BTN_MUTE_COLOR = KliwonTheme.BTN_BUTTERCREAM;
    private static final Color BTN_VOL_COLOR = KliwonTheme.BTN_BUTTERCREAM;
    private static final Color BTN_MENU_COLOR = KliwonTheme.BTN_CHARCOAL_SOOT;

    // Clipboard sits centered with the metal clip unobstructed at top and all controls below it
    private final float clipW = 540f;
    private final float clipH = 590f;
    private final float clipX;
    private final float clipY;

    private final UiButton resumeBtn;
    private final UiButton restartBtn;
    private final UiButton muteBtn;
    private final UiButton sfxVolBtn;
    private final UiButton bgmVolBtn;
    private final UiButton menuBtn;

    public PauseOverlay() {
        this.clipX = (GameConfig.WORLD_WIDTH - clipW) * 0.5f;
        this.clipY = (GameConfig.WORLD_HEIGHT - clipH) * 0.5f + 8f;

        float btnW = 368f;
        float btnH = 48f;
        float btnX = clipX + (clipW - btnW) * 0.5f;
        float halfW = (btnW - 14f) * 0.5f;

        this.resumeBtn = new UiButton(btnX, clipY + 296f, btnW, btnH, "RESUME [ESC]", BTN_RESUME_COLOR);
        this.restartBtn = new UiButton(btnX, clipY + 236f, btnW, btnH, "RESTART STAGE", BTN_RESTART_COLOR);
        this.muteBtn = new UiButton(btnX, clipY + 176f, btnW, btnH, "AUDIO: ON [M]", BTN_MUTE_COLOR);
        this.sfxVolBtn = new UiButton(btnX, clipY + 116f, halfW, btnH, "SFX: 100%", BTN_VOL_COLOR);
        this.bgmVolBtn = new UiButton(btnX + halfW + 14f, clipY + 116f, halfW, btnH, "BGM: 42%", BTN_VOL_COLOR);
        this.menuBtn = new UiButton(btnX, clipY + 46f, btnW, btnH, "MAIN MENU", BTN_MENU_COLOR);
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

        Texture clipboard = AssetLoader.getInstance().getOverlayClipboard();
        if (clipboard != null) {
            batch.setColor(0f, 0f, 0f, 0.50f);
            batch.draw(clipboard, clipX + 10f, clipY - 12f, clipW, clipH);
            batch.setColor(0.95f, 0.92f, 0.88f, 1f);
            batch.draw(clipboard, clipX, clipY, clipW, clipH);
        } else {
            batch.setColor(KliwonTheme.PAPER);
            batch.draw(whitePixel, clipX + 30f, clipY + 12f, clipW - 60f, clipH - 130f);
        }
        batch.setColor(Color.WHITE);

        resumeBtn.render(batch, whitePixel, headingFont);
        restartBtn.render(batch, whitePixel, headingFont);
        muteBtn.render(batch, whitePixel, headingFont);
        sfxVolBtn.render(batch, whitePixel, bodyFont);
        bgmVolBtn.render(batch, whitePixel, bodyFont);
        menuBtn.render(batch, whitePixel, headingFont);
    }
}
