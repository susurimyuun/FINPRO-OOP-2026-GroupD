package com.groupd.frontend.screen.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.core.AssetLoader;
import com.groupd.frontend.core.SaveManager;

import java.util.List;
import java.util.Locale;

/**
 * Local Top-5 Exorcist Leaderboard & editable Player Name modal accessible from MainMenuScreen.
 */
public class LeaderboardOverlay {
    private static final Color DIM_BG = new Color(0.02f, 0.02f, 0.05f, 0.82f);
    private static final Color PANEL_BG = new Color(0.06f, 0.08f, 0.14f, 0.97f);
    private static final Color ROW_BG = new Color(0.10f, 0.13f, 0.22f, 0.92f);
    private static final Color NAME_BOX_BG = new Color(0.12f, 0.18f, 0.28f, 0.96f);
    private static final Color BORDER_GOLD = new Color(0.88f, 0.74f, 0.36f, 0.92f);
    private static final Color TOP_RANK_COLOR = new Color(1.0f, 0.86f, 0.28f, 1f);
    private static final Color CLOSE_BTN_COLOR = new Color(0.58f, 0.20f, 0.22f, 0.96f);

    private final float panelW = 720f;
    private final float panelH = 490f;
    private final float panelX;
    private final float panelY;
    private final UiButton closeBtn;
    private final GlyphLayout layout;

    private StringBuilder nameBuffer;
    private float cursorBlink;

    public LeaderboardOverlay() {
        this.panelX = (GameConfig.WORLD_WIDTH - panelW) * 0.5f;
        this.panelY = (GameConfig.WORLD_HEIGHT - panelH) * 0.5f;
        this.closeBtn = new UiButton(panelX + (panelW - 220f) * 0.5f, panelY + 22f, 220f, 46f, "SAVE & CLOSE [ESC]", CLOSE_BTN_COLOR);
        this.layout = new GlyphLayout();
        this.nameBuffer = new StringBuilder();
        this.cursorBlink = 0f;
    }

    public void open() {
        nameBuffer.setLength(0);
        nameBuffer.append(SaveManager.getInstance().getPlayerName());
        cursorBlink = 0f;
    }

    public void commitName() {
        SaveManager.getInstance().setPlayerName(nameBuffer.toString());
    }

    public void handleCharTyped(char character) {
        if (character == '\b') {
            if (nameBuffer.length() > 0) {
                nameBuffer.deleteCharAt(nameBuffer.length() - 1);
            }
            return;
        }
        if (nameBuffer.length() < 14 && ((character >= 'A' && character <= 'Z')
                || (character >= 'a' && character <= 'z')
                || (character >= '0' && character <= '9')
                || character == '_' || character == '-' || character == ' ')) {
            nameBuffer.append(character);
        }
    }

    public void update(float dt, float worldX, float worldY) {
        cursorBlink += dt;
        closeBtn.updateHover(worldX, worldY);
    }

    public boolean isCloseClicked(float worldX, float worldY) {
        return closeBtn.contains(worldX, worldY);
    }

    public void render(SpriteBatch batch) {
        AssetLoader assets = AssetLoader.getInstance();
        Texture pixel = assets.getWhitePixel();
        BitmapFont heading = assets.getHeadingFont();
        BitmapFont body = assets.getBodyFont();
        BitmapFont small = assets.getSmallFont();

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

        String title = "TOP EXORCISTS  &  PLAYER NAME";
        heading.setColor(0.98f, 0.86f, 0.44f, 1f);
        layout.setText(heading, title);
        heading.draw(batch, title, panelX + (panelW - layout.width) * 0.5f, panelY + panelH - 24f);
        heading.setColor(Color.WHITE);

        // Editable name box
        float boxX = panelX + 34f;
        float boxW = panelW - 68f;
        float boxY = panelY + panelH - 116f;
        float boxH = 44f;
        batch.setColor(NAME_BOX_BG);
        batch.draw(pixel, boxX, boxY, boxW, boxH);
        batch.setColor(0.35f, 0.72f, 0.92f, 0.85f);
        batch.draw(pixel, boxX, boxY, boxW, 2f);
        batch.draw(pixel, boxX, boxY + boxH - 2f, boxW, 2f);
        batch.setColor(Color.WHITE);

        String caret = ((int) (cursorBlink * 2.5f)) % 2 == 0 ? "_" : "";
        body.setColor(0.76f, 0.90f, 1.0f, 1f);
        body.draw(batch, "EXORCIST NAME (Type to Edit):  " + nameBuffer.toString() + caret,
                boxX + 14f, boxY + 30f);

        // Table header
        float rowX = panelX + 34f;
        float rowW = panelW - 68f;
        float headerY = panelY + panelH - 134f;
        small.setColor(0.95f, 0.84f, 0.46f, 1f);
        small.draw(batch, "RANK", rowX + 12f, headerY);
        small.draw(batch, "NAME", rowX + 86f, headerY);
        small.draw(batch, "SCORE", rowX + 305f, headerY);
        small.draw(batch, "STAGE", rowX + 430f, headerY);
        small.draw(batch, "ACC", rowX + 512f, headerY);
        small.draw(batch, "COMBO", rowX + 584f, headerY);

        List<SaveManager.LeaderboardEntry> entries = SaveManager.getInstance().getLeaderboard();
        float startY = headerY - 46f;
        float rowH = 42f;

        if (entries.isEmpty()) {
            body.setColor(0.72f, 0.78f, 0.86f, 1f);
            String empty = "No recorded runs yet — complete or finish a run to enter the Hall of Exorcists!";
            layout.setText(body, empty);
            body.draw(batch, empty, panelX + (panelW - layout.width) * 0.5f, startY - 60f);
        } else {
            for (int i = 0; i < entries.size(); i++) {
                SaveManager.LeaderboardEntry e = entries.get(i);
                float ry = startY - i * (rowH + 6f);
                batch.setColor(ROW_BG);
                batch.draw(pixel, rowX, ry, rowW, rowH);
                batch.setColor(Color.WHITE);

                body.setColor(i == 0 ? TOP_RANK_COLOR : Color.WHITE);
                float ty = ry + 29f;
                body.draw(batch, "#" + (i + 1), rowX + 14f, ty);
                body.draw(batch, e.getPlayerName(), rowX + 86f, ty);
                body.draw(batch, String.valueOf(e.getScore()), rowX + 305f, ty);
                body.draw(batch, "S" + e.getStageReached(), rowX + 438f, ty);
                body.draw(batch, String.format(Locale.US, "%.0f%%", e.getAccuracy()), rowX + 512f, ty);
                body.draw(batch, e.getBestCombo() + "x", rowX + 592f, ty);
            }
        }

        closeBtn.render(batch, pixel, heading);
        body.setColor(Color.WHITE);
        small.setColor(Color.WHITE);
    }
}
