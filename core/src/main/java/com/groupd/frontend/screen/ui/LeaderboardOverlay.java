package com.groupd.frontend.screen.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.core.AssetLoader;
import com.groupd.frontend.core.SaveManager;
import com.groupd.frontend.network.ScoreBackendClient;
import com.groupd.frontend.network.ScoreEntry;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Cloud-backed (with instant local fallback) Top-5 Exorcist Leaderboard & editable
 * Player Name dossier rendered natively on {@code paper_board.png}.
 */
public class LeaderboardOverlay {
    private static final Color DIM_BG = new Color(0.055f, 0.052f, 0.048f, 0.80f);
    private static final Color BOARD_TINT = new Color(0.93f, 0.89f, 0.83f, 1f);
    private static final Color TITLE_INK = KliwonTheme.CHARCOAL_SOOT;
    private static final Color ACCENT_VELVET = KliwonTheme.RED_VELVET;
    private static final Color LEDGER_INK = KliwonTheme.CHARCOAL_SOOT;
    private static final Color LEDGER_MUTED = KliwonTheme.AGED_BRASS;
    private static final Color ROW_STAIN_TOP = new Color(0.416f, 0.290f, 0.145f, 0.18f);
    private static final Color ROW_STAIN_ALT = new Color(0.102f, 0.098f, 0.090f, 0.07f);
    private static final Color INK_RULE = new Color(0.416f, 0.290f, 0.145f, 0.42f);
    private static final Color CLOSE_BTN_COLOR = KliwonTheme.BTN_CHARCOAL_SOOT;

    private final float boardW = 760f;
    private final float boardH = 548f;
    private final float boardX;
    private final float boardY;
    private final UiButton closeBtn;
    private final GlyphLayout layout;

    private final StringBuilder nameBuffer;
    private final List<ScoreEntry> cloudEntries;
    private boolean cloudLoaded;
    private String sourceStatus;
    private float cursorBlink;
    private int requestSeq;

    public LeaderboardOverlay() {
        this.boardX = (GameConfig.WORLD_WIDTH - boardW) * 0.5f;
        this.boardY = (GameConfig.WORLD_HEIGHT - boardH) * 0.5f;
        this.closeBtn = new UiButton(boardX + (boardW - 256f) * 0.5f, boardY + 34f, 256f, 48f,
                "SAVE & CLOSE [ESC]", CLOSE_BTN_COLOR);
        this.layout = new GlyphLayout();
        this.nameBuffer = new StringBuilder();
        this.cloudEntries = new ArrayList<ScoreEntry>();
        this.cloudLoaded = false;
        this.sourceStatus = "LOCAL RECORDS";
        this.cursorBlink = 0f;
        this.requestSeq = 0;
    }

    public void open() {
        open(null);
    }

    public void open(ScoreBackendClient backendClient) {
        nameBuffer.setLength(0);
        nameBuffer.append(SaveManager.getInstance().getPlayerName());
        cursorBlink = 0f;
        cloudLoaded = false;
        cloudEntries.clear();
        final int seq = ++requestSeq;
        if (backendClient != null) {
            sourceStatus = "SYNCING CLOUD LEADERBOARD...";
            backendClient.fetchLeaderboardAsync(5, new ScoreBackendClient.LeaderboardCallback() {
                @Override
                public void onSuccess(List<ScoreEntry> entries) {
                    if (seq != requestSeq) {
                        return;
                    }
                    cloudEntries.clear();
                    if (entries != null) {
                        cloudEntries.addAll(entries);
                    }
                    cloudLoaded = !cloudEntries.isEmpty();
                    sourceStatus = cloudLoaded ? "CLOUD LEADERBOARD (ONLINE)" : "CLOUD EMPTY - LOCAL RECORDS";
                    if (cloudLoaded) {
                        SaveManager.getInstance().updateBestScore(cloudEntries.get(0).getPoint());
                    }
                }

                @Override
                public void onFailure(String reason) {
                    if (seq != requestSeq) {
                        return;
                    }
                    cloudLoaded = false;
                    sourceStatus = "LOCAL RECORDS (OFFLINE)";
                }
            });
        } else {
            sourceStatus = "LOCAL RECORDS";
        }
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
        Texture paperBoard = assets.getOverlayPaperBoard();
        BitmapFont heading = assets.getHeadingFont();
        BitmapFont typewriter = assets.getTypewriterFont();
        BitmapFont mono = (typewriter != null) ? typewriter : assets.getBodyFont();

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
        batch.setColor(Color.WHITE);

        String title = "HALL OF EXORCISTS  &  RECORDS";
        float hOrigSX = heading.getData().scaleX;
        float hOrigSY = heading.getData().scaleY;
        layout.setText(heading, title);
        float maxTitleW = boardW - 116f;
        if (layout.width > maxTitleW && layout.width > 0f) {
            float fit = maxTitleW / layout.width;
            heading.getData().setScale(hOrigSX * fit, hOrigSY * fit);
            layout.setText(heading, title);
        }
        heading.setColor(TITLE_INK);
        heading.draw(batch, title, boardX + (boardW - layout.width) * 0.5f, boardY + boardH - 38f);
        heading.getData().setScale(hOrigSX, hOrigSY);
        heading.setColor(Color.WHITE);

        float innerX = boardX + 66f;
        float innerW = boardW - 132f;

        // Dossier-style editable NAME line directly on the parchment
        float nameLineY = boardY + boardH - 122f;
        batch.setColor(ROW_STAIN_ALT);
        batch.draw(pixel, innerX, nameLineY - 8f, innerW, 38f);
        batch.setColor(ACCENT_VELVET.r, ACCENT_VELVET.g, ACCENT_VELVET.b, 0.65f);
        batch.draw(pixel, innerX, nameLineY - 8f, innerW, 1.5f);
        batch.setColor(Color.WHITE);

        float origSX = mono.getData().scaleX;
        float origSY = mono.getData().scaleY;
        float nameRel = 0.86f;
        mono.getData().setScale(origSX * nameRel, origSY * nameRel);
        String nameText = "EXORCIST NAME [TYPE]: " + nameBuffer.toString();
        layout.setText(mono, nameText);
        float maxNameW = innerW - 30f;
        if (layout.width > maxNameW && layout.width > 0f) {
            float fit = maxNameW / layout.width;
            mono.getData().setScale(origSX * nameRel * fit, origSY * nameRel * fit);
            layout.setText(mono, nameText);
        }
        mono.setColor(LEDGER_INK);
        mono.draw(batch, nameText, innerX + 12f, nameLineY + 19f);
        if (((int) (cursorBlink * 2.5f)) % 2 == 0) {
            batch.setColor(ACCENT_VELVET);
            batch.draw(pixel, innerX + 12f + layout.width + 3f, nameLineY + 2f, 2f, 18f);
            batch.setColor(Color.WHITE);
        }

        // Table column headers
        float headerY = boardY + boardH - 156f;
        mono.getData().setScale(origSX * 0.76f, origSY * 0.76f);
        mono.setColor(LEDGER_MUTED);
        if (cloudLoaded) {
            mono.draw(batch, "RANK", innerX + 10f, headerY);
            mono.draw(batch, "EXORCIST", innerX + 82f, headerY);
            mono.draw(batch, "SCORE", innerX + 340f, headerY);
            mono.draw(batch, "RECORDED", innerX + 478f, headerY);
        } else {
            mono.draw(batch, "RANK", innerX + 10f, headerY);
            mono.draw(batch, "NAME", innerX + 72f, headerY);
            mono.draw(batch, "SCORE", innerX + 282f, headerY);
            mono.draw(batch, "STAGE", innerX + 402f, headerY);
            mono.draw(batch, "ACC", innerX + 482f, headerY);
            mono.draw(batch, "COMBO", innerX + 552f, headerY);
        }

        batch.setColor(INK_RULE);
        batch.draw(pixel, innerX, headerY - 22f, innerW, 1.5f);
        batch.setColor(Color.WHITE);

        float startY = headerY - 62f;
        float rowH = 42f;

        if (cloudLoaded) {
            mono.getData().setScale(origSX * 0.82f, origSY * 0.82f);
            int maxRows = Math.min(5, cloudEntries.size());
            for (int i = 0; i < maxRows; i++) {
                ScoreEntry e = cloudEntries.get(i);
                float ry = startY - i * (rowH + 6f);
                if (i == 0) {
                    batch.setColor(ROW_STAIN_TOP);
                    batch.draw(pixel, innerX, ry, innerW, rowH);
                } else if (i % 2 == 1) {
                    batch.setColor(ROW_STAIN_ALT);
                    batch.draw(pixel, innerX, ry, innerW, rowH);
                }
                batch.setColor(INK_RULE);
                batch.draw(pixel, innerX, ry, innerW, 1f);
                batch.setColor(Color.WHITE);

                mono.setColor(i == 0 ? ACCENT_VELVET : LEDGER_INK);
                float ty = ry + 28f;
                mono.draw(batch, "#" + (i + 1), innerX + 12f, ty);
                mono.draw(batch, truncate(e.getPlayerName(), 16), innerX + 82f, ty);
                mono.draw(batch, String.valueOf(e.getPoint()), innerX + 340f, ty);
                mono.draw(batch, e.getShortDate(), innerX + 478f, ty);
            }
        } else {
            List<SaveManager.LeaderboardEntry> entries = SaveManager.getInstance().getLeaderboard();
            if (entries.isEmpty()) {
                float emptyRel = 0.78f;
                mono.getData().setScale(origSX * emptyRel, origSY * emptyRel);
                mono.setColor(LEDGER_MUTED);
                String empty = "NO CASES RECORDED YET - COMPLETE A RUN TO SIGN.";
                layout.setText(mono, empty);
                if (layout.width > innerW - 16f && layout.width > 0f) {
                    float fit = (innerW - 16f) / layout.width;
                    mono.getData().setScale(origSX * emptyRel * fit, origSY * emptyRel * fit);
                    layout.setText(mono, empty);
                }
                mono.draw(batch, empty, boardX + (boardW - layout.width) * 0.5f, startY - 46f);
            } else {
                mono.getData().setScale(origSX * 0.82f, origSY * 0.82f);
                for (int i = 0; i < entries.size(); i++) {
                    SaveManager.LeaderboardEntry e = entries.get(i);
                    float ry = startY - i * (rowH + 6f);
                    if (i == 0) {
                        batch.setColor(ROW_STAIN_TOP);
                        batch.draw(pixel, innerX, ry, innerW, rowH);
                    } else if (i % 2 == 1) {
                        batch.setColor(ROW_STAIN_ALT);
                        batch.draw(pixel, innerX, ry, innerW, rowH);
                    }
                    batch.setColor(INK_RULE);
                    batch.draw(pixel, innerX, ry, innerW, 1f);
                    batch.setColor(Color.WHITE);

                    mono.setColor(i == 0 ? ACCENT_VELVET : LEDGER_INK);
                    float ty = ry + 28f;
                    mono.draw(batch, "#" + (i + 1), innerX + 12f, ty);
                    mono.draw(batch, truncate(e.getPlayerName(), 14), innerX + 72f, ty);
                    mono.draw(batch, String.valueOf(e.getScore()), innerX + 282f, ty);
                    mono.draw(batch, "S" + e.getStageReached(), innerX + 412f, ty);
                    mono.draw(batch, String.format(Locale.US, "%.0f%%", e.getAccuracy()), innerX + 482f, ty);
                    mono.draw(batch, e.getBestCombo() + "x", innerX + 556f, ty);
                }
            }
        }

        // Subtle cloud/local status line directly above Close button
        mono.getData().setScale(origSX * 0.64f, origSY * 0.64f);
        mono.setColor(LEDGER_MUTED);
        layout.setText(mono, sourceStatus);
        mono.draw(batch, sourceStatus, boardX + (boardW - layout.width) * 0.5f, boardY + 100f);

        mono.getData().setScale(origSX, origSY);
        mono.setColor(Color.WHITE);
        closeBtn.render(batch, pixel, heading);
    }

    private static String truncate(String value, int maxLen) {
        if (value == null) {
            return "";
        }
        return value.length() <= maxLen ? value : value.substring(0, maxLen);
    }
}
