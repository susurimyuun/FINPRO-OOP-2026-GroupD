package com.groupd.frontend;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.core.BackendScoreClient;
import com.groupd.frontend.core.ScoreEntry;
import com.groupd.frontend.core.ScoreManager;
import com.groupd.frontend.observer.GameEvent;
import com.groupd.frontend.observer.GameEventBus;
import com.groupd.frontend.observer.GameEventType;
import com.groupd.frontend.observer.GameObserver;

import java.util.LinkedList;
import java.util.List;

/**
 * Interactive testbench entry point for verifying the Observer Pattern ({@link GameEventBus})
 * and Spring Boot Scoring Backend ({@link ScoreManager} + {@link BackendScoreClient}) side-by-side
 * with Postman while the Main Menu UI is developed separately.
 */
public class Main extends ApplicationAdapter implements GameObserver {

    private FitViewport viewport;
    private SpriteBatch batch;
    private BitmapFont titleFont;
    private BitmapFont bodyFont;

    private final BackendScoreClient healthClient = new BackendScoreClient();
    private final LinkedList<String> recentEvents = new LinkedList<>();
    private String backendStatus = "CHECKING " + GameConfig.BACKEND_BASE_URL + "/api/health ...";

    @Override
    public void create() {
        viewport = new FitViewport(GameConfig.VIRTUAL_WIDTH, GameConfig.VIRTUAL_HEIGHT);
        batch = new SpriteBatch();
        ScoreManager.getInstance().setPlayerName("Susuri");

        titleFont = new BitmapFont();
        titleFont.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        titleFont.getData().setScale(2.0f);

        bodyFont = new BitmapFont();
        bodyFont.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        bodyFont.getData().setScale(1.35f);

        // Subscribe ScoreManager first (updates score state), then Main (logs events on screen)
        GameEventBus bus = GameEventBus.getInstance();
        bus.subscribe(ScoreManager.getInstance());
        bus.subscribe(this);

        refreshFromBackend();
    }

    private void refreshFromBackend() {
        backendStatus = "CHECKING " + GameConfig.BACKEND_BASE_URL + "/api/health ...";
        healthClient.checkHealthAsync(online -> {
            if (online) {
                backendStatus = "ONLINE (Connected to Railway + Neon Cloud)";
                ScoreManager.getInstance().refreshHighestScore();
                ScoreManager.getInstance().refreshLeaderboard(5);
            } else {
                backendStatus = "OFFLINE (Unable to reach " + GameConfig.BACKEND_BASE_URL + ")";
            }
        });
    }

    @Override
    public void onGameEvent(GameEvent event) {
        String entry = "-> " + event.getType().name()
                + (event.getNumericValue() != 0 ? " (value=" + event.getNumericValue() + ")" : "");
        recentEvents.addFirst(entry);
        while (recentEvents.size() > 6) {
            recentEvents.removeLast();
        }
    }

    @Override
    public void render() {
        handleTestInputs();

        ScreenUtils.clear(0.07f, 0.10f, 0.16f, 1f);
        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);

        ScoreManager scoreManager = ScoreManager.getInstance();

        batch.begin();

        // Title
        titleFont.setColor(0.99f, 0.84f, 0.32f, 1f);
        titleFont.draw(batch, "KLIWON - OBSERVER & BACKEND SCORING TESTBENCH", 50f, 675f);

        // Backend connection status
        boolean isOnline = backendStatus.startsWith("ONLINE");
        bodyFont.setColor(isOnline ? new Color(0.38f, 0.95f, 0.55f, 1f) : new Color(0.98f, 0.52f, 0.45f, 1f));
        bodyFont.draw(batch, "Backend Status: " + backendStatus, 50f, 628f);

        // Live Score & Highest Score panel
        bodyFont.setColor(Color.WHITE);
        bodyFont.draw(batch,
                "Player: " + scoreManager.getPlayerName()
                        + "   |   Current Run Score: " + scoreManager.getCurrentScore() + " PTS"
                        + "   |   Highest Score: " + scoreManager.getHighestScore() + " PTS",
                50f, 582f);

        // Keyboard test controls
        bodyFont.setColor(0.75f, 0.88f, 1.0f, 1f);
        bodyFont.draw(batch, "CONTROLS (Test Observer Events & Spring Boot Sync):", 50f, 525f);
        bodyFont.setColor(0.88f, 0.92f, 0.96f, 1f);
        bodyFont.draw(batch, "[SPACE]  Publish ENEMY_KILLED (+100 PTS)", 70f, 492f);
        bodyFont.draw(batch, "[B]      Publish ENEMY_KILLED (+300 PTS - Elite/Tank)", 70f, 462f);
        bodyFont.draw(batch, "[ENTER]  Publish STAGE_CLEARED (+500 PTS & POST /api/scores to PostgreSQL)", 70f, 432f);
        bodyFont.draw(batch, "[N]      Publish START_NEW_GAME (Resets current score, keeps DB high score)", 70f, 402f);
        bodyFont.draw(batch, "[R]      Refresh /api/health & GET /api/scores/leaderboard (syncs Postman changes!)", 70f, 372f);

        // Left column: Observer Event Feed
        bodyFont.setColor(0.99f, 0.84f, 0.32f, 1f);
        bodyFont.draw(batch, "LIVE OBSERVER EVENT BUS LOG:", 50f, 305f);
        bodyFont.setColor(0.80f, 0.92f, 0.84f, 1f);
        float eventY = 272f;
        if (recentEvents.isEmpty()) {
            bodyFont.draw(batch, "(Press SPACE, B, ENTER, or N to publish events)", 70f, eventY);
        } else {
            for (String logLine : recentEvents) {
                bodyFont.draw(batch, logLine, 70f, eventY);
                eventY -= 28f;
            }
        }

        // Right column: Top 5 PostgreSQL Leaderboard
        bodyFont.setColor(0.99f, 0.84f, 0.32f, 1f);
        bodyFont.draw(batch, "TOP 5 LEADERBOARD (Spring Boot PostgreSQL):", 650f, 305f);
        bodyFont.setColor(Color.WHITE);
        List<ScoreEntry> topScores = scoreManager.getCachedLeaderboard();
        float lbY = 272f;
        if (topScores.isEmpty()) {
            bodyFont.setColor(0.72f, 0.78f, 0.86f, 1f);
            bodyFont.draw(batch, "(OFFLINE Detected! Your score will be registered after your ONLINE)", 650f, lbY);
        } else {
            int rank = 1;
            for (ScoreEntry entry : topScores) {
                bodyFont.draw(batch,
                        "#" + rank + "  " + entry.getPlayerName() + "  -  " + entry.getPoint() + " PTS",
                        650f, lbY);
                lbY -= 28f;
                rank++;
                if (rank > 5) {
                    break;
                }
            }
        }

        batch.end();
    }

    private void handleTestInputs() {
        GameEventBus bus = GameEventBus.getInstance();

        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            bus.publish(GameEvent.withInt(GameEventType.ENEMY_KILLED, GameConfig.POINTS_FLYING_NORMAL));
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.B)) {
            bus.publish(GameEvent.withInt(GameEventType.ENEMY_KILLED, 300));
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            bus.publish(GameEvent.withInt(GameEventType.STAGE_CLEARED, 1));
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.N)) {
            bus.publish(GameEvent.of(GameEventType.START_NEW_GAME));
        }
        if (Gdx.input.isKeyJustPressed(Input.Keys.R)) {
            refreshFromBackend();
        }
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    @Override
    public void dispose() {
        ScoreManager.getInstance().submitCurrentRunScore();
        GameEventBus.getInstance().clear();
        if (titleFont != null) {
            titleFont.dispose();
        }
        if (bodyFont != null) {
            bodyFont.dispose();
        }
        if (batch != null) {
            batch.dispose();
        }
    }
}
