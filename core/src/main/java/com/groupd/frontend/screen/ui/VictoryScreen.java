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
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.groupd.frontend.Main;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.core.AssetLoader;
import com.groupd.frontend.core.GameManager;
import com.groupd.frontend.core.SaveManager;
import com.groupd.frontend.network.ScoreBackendClient;
import com.groupd.frontend.screen.GameplayScreen;
import com.groupd.frontend.screen.MainMenuScreen;

/**
 * Victory Screen displayed after defeating Buto Ijo on Stage 4 (Final Stage).
 * Displays final score, accuracy, best score, and attempts async Spring Boot score sync.
 */
public class VictoryScreen extends ScreenAdapter {
    private final Main game;
    private final OrthographicCamera camera;
    private final FitViewport viewport;
    private final Vector3 mouseWorld;
    private final GlyphLayout layout;

    private final Rectangle playAgainBtn;
    private final Rectangle mainMenuBtn;

    private volatile String backendStatus;

    public VictoryScreen(Main game) {
        this.game = game;
        this.camera = new OrthographicCamera();
        this.viewport = new FitViewport(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT, camera);
        this.mouseWorld = new Vector3();
        this.layout = new GlyphLayout();

        float btnW = 340f;
        float btnH = 58f;
        float centerX = (GameConfig.WORLD_WIDTH - btnW) * 0.5f;
        this.playAgainBtn = new Rectangle(centerX, 200f, btnW, btnH);
        this.mainMenuBtn = new Rectangle(centerX, 122f, btnW, btnH);
        this.backendStatus = "Syncing score with Spring Boot backend...";

        submitScore();
    }

    private void submitScore() {
        GameManager gm = GameManager.getInstance();
        SaveManager.getInstance().updateBestScore(gm.getScore());
        game.getBackendClient().submitScoreAsync("exorcist_player", gm.getScore(), GameConfig.MAX_STAGE,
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
        camera.update();

        mouseWorld.set(Gdx.input.getX(), Gdx.input.getY(), 0f);
        viewport.unproject(mouseWorld);

        if (Gdx.input.isButtonJustPressed(Input.Buttons.LEFT)) {
            if (playAgainBtn.contains(mouseWorld.x, mouseWorld.y)) {
                SaveManager.getInstance().overwriteNewGame();
                GameManager.getInstance().resetSession(GameConfig.MIN_STAGE);
                game.setScreen(new GameplayScreen(game, GameConfig.MIN_STAGE));
                return;
            }
            if (mainMenuBtn.contains(mouseWorld.x, mouseWorld.y)) {
                game.setScreen(new MainMenuScreen(game));
                return;
            }
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.setScreen(new MainMenuScreen(game));
            return;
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

        batch.draw(assets.getSkyBackdrop(), 0f, GameConfig.HORIZON_Y, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT - GameConfig.HORIZON_Y);
        batch.draw(assets.getGroundBackdrop(), 0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.HORIZON_Y);

        batch.setColor(0.03f, 0.05f, 0.08f, 0.78f);
        batch.draw(pixel, 0f, 0f, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
        batch.setColor(Color.WHITE);

        String title = "NIGHT SURVIVED!";
        titleFont.setColor(0.98f, 0.85f, 0.35f, 1f);
        layout.setText(titleFont, title);
        titleFont.draw(batch, title, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 610f);

        String subtitle = "You vanquished BUTO IJO and cleansed all 4 Stages of KLIWAN!";
        headingFont.setColor(0.75f, 0.96f, 0.82f, 1f);
        layout.setText(headingFont, subtitle);
        headingFont.draw(batch, subtitle, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 520f);

        GameManager gm = GameManager.getInstance();
        String stats = String.format(
            "Final Score: %d   |   Ghosts Banished: %d   |   Accuracy: %.1f%%   |   Best: %d",
            gm.getScore(), gm.getTotalKills(), gm.getAccuracyPercent(), SaveManager.getInstance().getBestScore()
        );
        bodyFont.setColor(Color.WHITE);
        layout.setText(bodyFont, stats);
        bodyFont.draw(batch, stats, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 430f);

        smallFont.setColor(0.72f, 0.82f, 0.92f, 1f);
        layout.setText(smallFont, backendStatus);
        smallFont.draw(batch, backendStatus, (GameConfig.WORLD_WIDTH - layout.width) * 0.5f, 365f);

        drawButton(batch, pixel, headingFont, playAgainBtn, "PLAY AGAIN (STAGE 1)",
            playAgainBtn.contains(mouseWorld.x, mouseWorld.y), new Color(0.18f, 0.56f, 0.36f, 1f));
        drawButton(batch, pixel, headingFont, mainMenuBtn, "MAIN MENU",
            mainMenuBtn.contains(mouseWorld.x, mouseWorld.y), new Color(0.22f, 0.26f, 0.38f, 1f));

        batch.end();
    }

    private void drawButton(
            SpriteBatch batch,
            Texture pixel,
            BitmapFont font,
            Rectangle rect,
            String label,
            boolean hovered,
            Color baseColor) {
        batch.setColor(
            hovered ? Math.min(1f, baseColor.r + 0.14f) : baseColor.r,
            hovered ? Math.min(1f, baseColor.g + 0.14f) : baseColor.g,
            hovered ? Math.min(1f, baseColor.b + 0.14f) : baseColor.b,
            1f
        );
        batch.draw(pixel, rect.x, rect.y, rect.width, rect.height);
        batch.setColor(1f, 1f, 1f, hovered ? 0.95f : 0.45f);
        batch.draw(pixel, rect.x, rect.y, rect.width, 2f);
        batch.draw(pixel, rect.x, rect.y + rect.height - 2f, rect.width, 2f);
        batch.draw(pixel, rect.x, rect.y, 2f, rect.height);
        batch.draw(pixel, rect.x + rect.width - 2f, rect.y, 2f, rect.height);
        batch.setColor(Color.WHITE);

        font.setColor(Color.WHITE);
        layout.setText(font, label);
        font.draw(batch, label, rect.x + (rect.width - layout.width) * 0.5f,
            rect.y + (rect.height + layout.height) * 0.5f);
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }
}
