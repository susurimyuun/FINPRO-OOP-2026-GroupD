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
import com.groupd.frontend.screen.GameplayScreen;
import com.groupd.frontend.screen.MainMenuScreen;

import java.util.List;
import java.util.Locale;

/**
 * Victory Screen displayed after defeating Buto Ijo on Stage 4 (Final Stage).
 * Displays snapshotted final stats (including Best Combo), local Top-5 Hall of Exorcists,
 * and asynchronous Spring Boot score sync status.
 */
public class VictoryScreen extends ScreenAdapter {
    private static final Color PLAY_AGAIN_COLOR = new Color(0.18f, 0.56f, 0.36f, 1f);
    private static final Color MAIN_MENU_COLOR = new Color(0.22f, 0.26f, 0.38f, 1f);
    private static final Color BOARD_BG = new Color(0.06f, 0.09f, 0.16f, 0.88f);
    private static final Color ROW_HIGHLIGHT_TEXT = new Color(1f, 0.88f, 0.34f, 1f);
    private static final Color ROW_NORMAL_TEXT = new Color(0.88f, 0.92f, 0.98f, 1f);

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

    private volatile String backendStatus;

    public VictoryScreen(Main game) {
        this.game = game;
        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT, camera);
        this.mouseWorld = new Vector3();
        this.layout = new GlyphLayout();

        float btnW = 310f;
        float btnH = 54f;
        float gap = 22f;
        float startX = (GameConfig.WORLD_WIDTH - (btnW * 2f + gap)) * 0.5f;
        this.playAgainBtn = new UiButton(startX, 54f, btnW, btnH, "PLAY AGAIN (STAGE 1)", PLAY_AGAIN_COLOR);
        this.mainMenuBtn = new UiButton(startX + btnW + gap, 54f, btnW, btnH, "MAIN MENU", MAIN_MENU_COLOR);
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
        game.getBackendClient().submitScoreAsync(playerName, finalScore, GameConfig.MAX_STAGE,
                new ScoreBackendClient.Callback() {
                    @Override
                    public void onSuccess(String responseBody) {
                        backendStatus = "Score synced to Spring Boot backend!";
                    }

                    @Override
                    public void onFailure(String reason) {
                        backendStatus = "Saved locally (Backend offline: " + reason + ")";
                    }
                });
    }

    @Override
    public void render(float delta) {
        ScreenUtils.clear(0.04f, 0.06f, 0.10f, 1f);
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
        BitmapFont titleFont = assets.getTitleFont();
        BitmapFont headingFont = assets.getHeadingFont();
        BitmapFont bodyFont = assets.getBodyFont();
        BitmapFont smallFont = assets.getSmallFont();

        batch.setProjectionMatrix(camera.combined);
        batch.begin();

        batch.draw(assets.getSkyBackdrop(), 0f, GameConfig.HORIZON_Y, GameConfig.WORLD_WIDTH,
                GameConfig.WORLD_HEIGHT - GameConfig.HORIZON_Y);
        batch.draw(assets.getGroundBackdrop(), 0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.HORIZON_Y);

        batch.setColor(0.03f, 0.05f, 0.08f, 0.80f);
        batch.draw(pixel, 0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        batch.setColor(Color.WHITE);

        String title = "NIGHT SURVIVED!";
        titleFont.setColor(0.98f, 0.85f, 0.35f, 1f);
        layout.setText(titleFont, title);
        titleFont.draw(batch, title, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 656f);
        titleFont.setColor(Color.WHITE);

        String subtitle = "You vanquished BUTO IJO and cleansed all 4 Stages of KLIWON!";
        headingFont.setColor(0.75f, 0.96f, 0.82f, 1f);
        layout.setText(headingFont, subtitle);
        headingFont.draw(batch, subtitle, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 578f);
        headingFont.setColor(Color.WHITE);

        String stats = String.format(
                Locale.US,
                "Score: %d   |   Ghosts: %d   |   Accuracy: %.1f%%   |   Best Combo: %dx   |   All-Time Best: %d",
                finalScore, finalKills, finalAccuracy, finalBestCombo, bestScore);
        bodyFont.setColor(Color.WHITE);
        layout.setText(bodyFont, stats);
        bodyFont.draw(batch, stats, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 514f);

        smallFont.setColor(0.72f, 0.82f, 0.92f, 1f);
        layout.setText(smallFont, backendStatus);
        smallFont.draw(batch, backendStatus, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 466f);

        // Compact Top-5 Hall of Exorcists panel
        float boardW = 680f;
        float boardH = 290f;
        float boardX = (GameConfig.WORLD_WIDTH - boardW) * 0.5f;
        float boardY = 140f;
        batch.setColor(BOARD_BG);
        batch.draw(pixel, boardX, boardY, boardW, boardH);
        batch.setColor(0.88f, 0.74f, 0.36f, 0.80f);
        batch.draw(pixel, boardX, boardY, boardW, 2f);
        batch.draw(pixel, boardX, boardY + boardH - 2f, boardW, 2f);
        batch.draw(pixel, boardX, boardY, 2f, boardH);
        batch.draw(pixel, boardX + boardW - 2f, boardY, 2f, boardH);
        batch.setColor(Color.WHITE);

        String boardTitle = "HALL OF EXORCISTS (TOP 5 LOCAL)";
        bodyFont.setColor(0.98f, 0.86f, 0.42f, 1f);
        layout.setText(bodyFont, boardTitle);
        bodyFont.draw(batch, boardTitle, boardX + (boardW - layout.width) * 0.5f, boardY + boardH - 18f);

        float rowTop = boardY + boardH - 64f;
        boolean highlightedThisRun = false;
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
                batch.setColor(0.24f, 0.22f, 0.10f, 0.90f);
                batch.draw(pixel, boardX + 16f, ry - 26f, boardW - 32f, 34f);
                batch.setColor(Color.WHITE);
            }
            smallFont.setColor(isCurrentRun ? ROW_HIGHLIGHT_TEXT : ROW_NORMAL_TEXT);
            smallFont.draw(batch, "#" + (i + 1), boardX + 30f, ry);
            smallFont.draw(batch, e.getPlayerName(), boardX + 90f, ry);
            smallFont.draw(batch, e.getScore() + " PTS", boardX + 295f, ry);
            smallFont.draw(batch, String.format(Locale.US, "%.0f%% ACC", e.getAccuracy()), boardX + 445f, ry);
            smallFont.draw(batch, e.getBestCombo() + "x COMBO", boardX + 555f, ry);
        }

        bodyFont.setColor(Color.WHITE);
        smallFont.setColor(Color.WHITE);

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

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }
}
