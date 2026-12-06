package com.groupd.frontend.screen.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.groupd.frontend.Main;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.core.AssetLoader;
import com.groupd.frontend.core.AudioManager;
import com.groupd.frontend.core.GameManager;
import com.groupd.frontend.core.SaveManager;
import com.groupd.frontend.network.ScoreBackendClient;
import com.groupd.frontend.network.ScoreEntry;
import com.groupd.frontend.screen.GameplayScreen;
import com.groupd.frontend.screen.MainMenuScreen;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Victory Screen displayed after surviving Stage 3: Elite Swarm (Final Stage).
 * Displays snapshotted final stats (including Best Combo), local Top-5 Hall of Exorcists
 * ledger on {@code paper_board.png}, and asynchronous Spring Boot score sync status.
 */
public class VictoryScreen extends ScreenAdapter {
    private static final Color PLAY_AGAIN_COLOR = KliwonTheme.BTN_AGED_BRASS;
    private static final Color MAIN_MENU_COLOR = KliwonTheme.BTN_CHARCOAL_SOOT;
    private static final Color BOARD_TINT = new Color(0.93f, 0.89f, 0.83f, 1f);
    private static final Color TITLE_INK = KliwonTheme.CHARCOAL_SOOT;
    private static final Color ACCENT_VELVET = KliwonTheme.RED_VELVET;
    private static final Color LEDGER_INK = KliwonTheme.CHARCOAL_SOOT;
    private static final Color ROW_HIGHLIGHT_STAIN = new Color(0.416f, 0.290f, 0.145f, 0.18f);
    private static final Color INK_RULE = new Color(0.416f, 0.290f, 0.145f, 0.40f);

    private final Main game;
    private final OrthographicCamera camera;
    private final FitViewport viewport;
    private final Vector3 mouseWorld;
    private final GlyphLayout layout;

    private final UiButton playAgainBtn;
    private final UiButton mainMenuBtn;

    private final String playerName;
    private final int finalScore;
    private final int finalKills;
    private final float finalAccuracy;
    private final int finalBestCombo;
    private final int bestScore;
    private final List<SaveManager.LeaderboardEntry> leaderboardSnapshot;
    private final List<ScoreEntry> cloudLeaderboard;
    private boolean usingCloudLeaderboard;

    private volatile String backendStatus;

    public VictoryScreen(Main game) {
        this.game = game;
        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT, camera);
        this.mouseWorld = new Vector3();
        this.layout = new GlyphLayout();

        float btnW = 324f;
        float btnH = 56f;
        float gap = 22f;
        float startX = (GameConfig.WORLD_WIDTH - (btnW * 2f + gap)) * 0.5f;
        this.playAgainBtn = new UiButton(startX, 46f, btnW, btnH, "PLAY AGAIN (STAGE 1)", PLAY_AGAIN_COLOR);
        this.mainMenuBtn = new UiButton(startX + btnW + gap, 46f, btnW, btnH, "MAIN MENU", MAIN_MENU_COLOR);
        this.backendStatus = "Syncing score with Spring Boot backend...";

        GameManager gm = GameManager.getInstance();
        SaveManager sm = SaveManager.getInstance();
        gm.commitBestScore();
        this.playerName = sm.getPlayerName();
        this.finalScore = gm.getScore();
        this.finalKills = gm.getTotalKills();
        this.finalAccuracy = gm.getAccuracyPercent();
        this.finalBestCombo = gm.getBestCombo();
        this.leaderboardSnapshot = sm.recordLeaderboardScore(
                playerName, finalScore, GameConfig.MAX_STAGE, finalAccuracy, finalBestCombo);
        this.cloudLeaderboard = new ArrayList<ScoreEntry>();
        this.usingCloudLeaderboard = false;
        this.bestScore = sm.getBestScore();

        submitScore();
    }

    @Override
    public void show() {
        AudioManager am = game.getAudioManager();
        if (am != null) {
            am.playMusic(AudioManager.MusicTrack.STAGE_CLEAR);
        }
    }

    private void submitScore() {
        final ScoreBackendClient client = game.getBackendClient();
        if (client == null) {
            backendStatus = "Saved locally (Offline mode)";
            return;
        }
        client.submitScoreAsync(playerName, finalScore, GameConfig.MAX_STAGE,
                new ScoreBackendClient.Callback() {
                    @Override
                    public void onSuccess(String responseBody) {
                        backendStatus = "Score synced to KLIWON Cloud Leaderboard!";
                        client.fetchLeaderboardAsync(5, new ScoreBackendClient.LeaderboardCallback() {
                            @Override
                            public void onSuccess(List<ScoreEntry> entries) {
                                if (entries != null && !entries.isEmpty()) {
                                    cloudLeaderboard.clear();
                                    cloudLeaderboard.addAll(entries);
                                    usingCloudLeaderboard = true;
                                }
                            }

                            @Override
                            public void onFailure(String reason) {
                                // Keep local ledger displayed on fallback
                            }
                        });
                    }

                    @Override
                    public void onFailure(String reason) {
                        backendStatus = "Saved locally (Cloud offline: " + reason + ")";
                    }
                });
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.03f, 0.025f, 0.025f, 1f);
        viewport.apply();
        camera.update();

        mouseWorld.set(Gdx.input.getX(), Gdx.input.getY(), 0f);
        viewport.unproject(mouseWorld);

        if (!game.isTransitioning()) {
            if (Gdx.input.isKeyJustPressed(Input.Keys.M)) {
                AudioManager am = game.getAudioManager();
                if (am != null) {
                    am.toggleMute();
                }
            }
            if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
                if (playAgainBtn.contains(mouseWorld.x, mouseWorld.y)) {
                    playClick();
                    SaveManager.getInstance().overwriteNewGame();
                    GameManager.getInstance().resetSession(GameConfig.MIN_STAGE);
                    game.transitionTo(new GameplayScreen(game, GameConfig.MIN_STAGE));
                } else if (mainMenuBtn.contains(mouseWorld.x, mouseWorld.y)) {
                    playClick();
                    game.transitionTo(new MainMenuScreen(game));
                }
            } else if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
                playClick();
                game.transitionTo(new MainMenuScreen(game));
            }
        }

        SpriteBatch batch = game.getBatch();
        AssetLoader assets = AssetLoader.getInstance();
        Texture pixel = assets.getWhitePixel();
        Texture paperBoard = assets.getOverlayPaperBoard();
        BitmapFont titleFont = assets.getTitleFont();
        BitmapFont headingFont = assets.getHeadingFont();
        BitmapFont bodyFont = assets.getBodyFont();
        BitmapFont smallFont = assets.getSmallFont();
        BitmapFont typewriter = assets.getTypewriterFont();
        BitmapFont mono = (typewriter != null) ? typewriter : smallFont;

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        Texture backdrop = assets.getGameplayPhotoBackdrop();
        if (backdrop == null) {
            backdrop = assets.getMenuBgTex();
        }
        if (backdrop != null) {
            batch.setColor(0.55f, 0.56f, 0.60f, 1f);
            batch.draw(backdrop, 0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        } else {
            batch.draw(assets.getSkyBackdrop(), 0f, GameConfig.HORIZON_Y, GameConfig.WORLD_WIDTH,
                    GameConfig.WORLD_HEIGHT - GameConfig.HORIZON_Y);
            batch.draw(assets.getGroundBackdrop(), 0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.HORIZON_Y);
        }

        batch.setColor(0.02f, 0.015f, 0.015f, 0.68f);
        batch.draw(pixel, 0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        batch.setColor(Color.WHITE);

        String title = "NIGHT SURVIVED!";
        titleFont.setColor(KliwonTheme.TEXT);
        layout.setText(titleFont, title);
        titleFont.draw(batch, title, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 662f);
        titleFont.setColor(Color.WHITE);

        String subtitle = "You survived the Elite Swarm and cleansed all 3 Stages of KLIWON!";
        float subSX = headingFont.getData().scaleX;
        float subSY = headingFont.getData().scaleY;
        layout.setText(headingFont, subtitle);
        if (layout.width > 1120f && layout.width > 0f) {
            float fit = 1120f / layout.width;
            headingFont.getData().setScale(subSX * fit, subSY * fit);
            layout.setText(headingFont, subtitle);
        }
        headingFont.setColor(KliwonTheme.REAL_BUTTERCREAM);
        headingFont.draw(batch, subtitle, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 586f);
        headingFont.getData().setScale(subSX, subSY);
        headingFont.setColor(Color.WHITE);

        String stats = String.format(
                Locale.US,
                "Score: %d  |  Ghosts: %d  |  Accuracy: %.1f%%  |  Best Combo: %dx  |  Best: %d",
                finalScore, finalKills, finalAccuracy, finalBestCombo, bestScore);
        float statSX = bodyFont.getData().scaleX;
        float statSY = bodyFont.getData().scaleY;
        layout.setText(bodyFont, stats);
        if (layout.width > 1160f && layout.width > 0f) {
            float fit = 1160f / layout.width;
            bodyFont.getData().setScale(statSX * fit, statSY * fit);
            layout.setText(bodyFont, stats);
        }
        bodyFont.setColor(KliwonTheme.BLEACHED_BONE);
        bodyFont.draw(batch, stats, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 524f);
        bodyFont.getData().setScale(statSX, statSY);

        float stSX = smallFont.getData().scaleX;
        float stSY = smallFont.getData().scaleY;
        layout.setText(smallFont, backendStatus);
        if (layout.width > 1160f && layout.width > 0f) {
            float fit = 1160f / layout.width;
            smallFont.getData().setScale(stSX * fit, stSY * fit);
            layout.setText(smallFont, backendStatus);
        }
        smallFont.setColor(KliwonTheme.BLEACHED_BONE.r, KliwonTheme.BLEACHED_BONE.g, KliwonTheme.BLEACHED_BONE.b, 0.86f);
        smallFont.draw(batch, backendStatus, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 478f);
        smallFont.getData().setScale(stSX, stSY);
        bodyFont.setColor(Color.WHITE);
        smallFont.setColor(Color.WHITE);

        // Top-5 Hall of Exorcists ledger rendered organically on paper_board.png
        float boardW = 736f;
        float boardH = 324f;
        float boardX = (GameConfig.WORLD_WIDTH - boardW) * 0.5f;
        float boardY = 122f;
        if (paperBoard != null) {
            batch.setColor(0f, 0f, 0f, 0.50f);
            batch.draw(paperBoard, boardX + 8f, boardY - 10f, boardW, boardH);
            batch.setColor(BOARD_TINT);
            batch.draw(paperBoard, boardX, boardY, boardW, boardH);
        } else {
            batch.setColor(KliwonTheme.PAPER);
            batch.draw(pixel, boardX, boardY, boardW, boardH);
        }
        batch.setColor(Color.WHITE);

        float innerX = boardX + 60f;
        float innerW = boardW - 120f;

        String boardTitle = usingCloudLeaderboard
                ? "HALL OF EXORCISTS (TOP 5 CLOUD)"
                : "HALL OF EXORCISTS (TOP 5 LOCAL)";
        float btSX = headingFont.getData().scaleX;
        float btSY = headingFont.getData().scaleY;
        layout.setText(headingFont, boardTitle);
        if (layout.width > innerW && layout.width > 0f) {
            float fit = innerW / layout.width;
            headingFont.getData().setScale(btSX * fit, btSY * fit);
            layout.setText(headingFont, boardTitle);
        }
        headingFont.setColor(TITLE_INK);
        headingFont.draw(batch, boardTitle, boardX + (boardW - layout.width) * 0.5f, boardY + boardH - 22f);
        headingFont.getData().setScale(btSX, btSY);
        headingFont.setColor(Color.WHITE);

        batch.setColor(INK_RULE);
        batch.draw(pixel, innerX, boardY + boardH - 64f, innerW, 1.5f);
        batch.setColor(Color.WHITE);

        float origSX = mono.getData().scaleX;
        float origSY = mono.getData().scaleY;
        mono.getData().setScale(origSX * 0.76f, origSY * 0.76f);

        float rowTop = boardY + boardH - 80f;
        boolean highlightedThisRun = false;
        if (usingCloudLeaderboard) {
            int maxRows = Math.min(5, cloudLeaderboard.size());
            for (int i = 0; i < maxRows; i++) {
                ScoreEntry e = cloudLeaderboard.get(i);
                boolean isCurrentRun = !highlightedThisRun
                        && e.getPoint() == finalScore
                        && e.getPlayerName().equalsIgnoreCase(playerName);
                if (isCurrentRun) {
                    highlightedThisRun = true;
                }
                float ry = rowTop - i * 42f;
                if (isCurrentRun) {
                    batch.setColor(ROW_HIGHLIGHT_STAIN);
                    batch.draw(pixel, innerX, ry - 26f, innerW, 34f);
                }
                batch.setColor(INK_RULE);
                batch.draw(pixel, innerX, ry - 26f, innerW, 1f);
                batch.setColor(Color.WHITE);

                mono.setColor(isCurrentRun ? ACCENT_VELVET : LEDGER_INK);
                mono.draw(batch, "#" + (i + 1), innerX + 8f, ry);
                mono.draw(batch, truncate(e.getPlayerName(), 16), innerX + 66f, ry);
                mono.draw(batch, e.getPoint() + " PTS", innerX + 310f, ry);
                mono.draw(batch, e.getShortDate(), innerX + 482f, ry);
            }
        } else {
            for (int i = 0; i < leaderboardSnapshot.size(); i++) {
                SaveManager.LeaderboardEntry e = leaderboardSnapshot.get(i);
                boolean isCurrentRun = !highlightedThisRun
                        && e.getScore() == finalScore
                        && e.getPlayerName().equals(playerName)
                        && e.getBestCombo() == finalBestCombo;
                if (isCurrentRun) {
                    highlightedThisRun = true;
                }
                float ry = rowTop - i * 42f;
                if (isCurrentRun) {
                    batch.setColor(ROW_HIGHLIGHT_STAIN);
                    batch.draw(pixel, innerX, ry - 26f, innerW, 34f);
                }
                batch.setColor(INK_RULE);
                batch.draw(pixel, innerX, ry - 26f, innerW, 1f);
                batch.setColor(Color.WHITE);

                mono.setColor(isCurrentRun ? ACCENT_VELVET : LEDGER_INK);
                mono.draw(batch, "#" + (i + 1), innerX + 8f, ry);
                mono.draw(batch, truncate(e.getPlayerName(), 14), innerX + 58f, ry);
                mono.draw(batch, e.getScore() + " PTS", innerX + 252f, ry);
                mono.draw(batch, String.format(Locale.US, "%.0f%% ACC", e.getAccuracy()), innerX + 398f, ry);
                mono.draw(batch, "MAX " + e.getBestCombo() + "x", innerX + 516f, ry);
            }
        }

        mono.getData().setScale(origSX, origSY);
        mono.setColor(Color.WHITE);

        playAgainBtn.updateHover(mouseWorld.x, mouseWorld.y);
        playAgainBtn.render(batch, pixel, headingFont);

        mainMenuBtn.updateHover(mouseWorld.x, mouseWorld.y);
        mainMenuBtn.render(batch, pixel, headingFont);

        batch.end();
    }

    private void playClick() {
        AudioManager am = game.getAudioManager();
        if (am != null) {
            am.playUiClick();
        }
    }

    private static String truncate(String value, int maxLen) {
        if (value == null) {
            return "";
        }
        return value.length() <= maxLen ? value : value.substring(0, maxLen);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }
}
