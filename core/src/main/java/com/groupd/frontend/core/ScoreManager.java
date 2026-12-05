package com.groupd.frontend.core;

import com.groupd.frontend.config.GameConfig;
import com.groupd.frontend.observer.GameEvent;
import com.groupd.frontend.observer.GameEventBus;
import com.groupd.frontend.observer.GameEventType;
import com.groupd.frontend.observer.GameObserver;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Singleton Score Manager acting as a {@link GameObserver} on {@link GameEventBus}.
 *
 * <p>Backed directly by the Spring Boot Scoring Backend ({@code /api/scores}) via
 * {@link BackendScoreClient}:
 * <ul>
 *   <li>Listens to {@code ENEMY_KILLED}, {@code STAGE_CLEARED}, {@code PLAYER_DIED}, etc.</li>
 *   <li>Submits completed scores to PostgreSQL via {@code POST /api/scores}.</li>
 *   <li>Caches the latest highest score and leaderboard fetched from {@code GET /api/scores/highest}
 *       and {@code GET /api/scores/leaderboard}.</li>
 * </ul>
 */
public final class ScoreManager implements GameObserver {

    private static final ScoreManager INSTANCE = new ScoreManager();

    // REST client talking to Spring Boot's ScoreController (/api/scores)
    private BackendScoreClient backendClient = new BackendScoreClient();

    private String playerName = GameConfig.DEFAULT_PLAYER_NAME;
    private int currentScore = 0;
    // Tracks the highest point total already POSTed for the current run to prevent duplicate submissions
    private int lastSubmittedRunScore = 0;

    // In-memory cache populated from GET /api/scores/highest and GET /api/scores/leaderboard
    private ScoreEntry cachedHighestEntry = null;
    private final List<ScoreEntry> cachedLeaderboard = new ArrayList<>();

    private ScoreManager() {
    }

    public static ScoreManager getInstance() {
        return INSTANCE;
    }

    /** Injects a custom {@link BackendScoreClient} (e.g., for testing or a hosted backend URL). */
    public void setBackendClient(BackendScoreClient backendClient) {
        this.backendClient = Objects.requireNonNull(backendClient, "BackendScoreClient must not be null");
    }

    public String getPlayerName() {
        return playerName;
    }

    /** Sets the player name sent in {@code POST /api/scores} payloads. */
    public void setPlayerName(String playerName) {
        if (playerName != null && !playerName.trim().isEmpty()) {
            this.playerName = playerName.trim();
        }
    }

    public int getCurrentScore() {
        return currentScore;
    }

    /**
     * Returns the highest score known from the Spring Boot backend, or the active run's score
     * if the player has already beaten the database record mid-game.
     */
    public int getHighestScore() {
        int backendHigh = cachedHighestEntry != null ? cachedHighestEntry.getPoint() : 0;
        return Math.max(currentScore, backendHigh);
    }

    public Optional<ScoreEntry> getHighestScoreEntry() {
        return Optional.ofNullable(cachedHighestEntry);
    }

    /** Returns an unmodifiable snapshot of the latest leaderboard fetched from {@code GET /api/scores/leaderboard}. */
    public List<ScoreEntry> getCachedLeaderboard() {
        return Collections.unmodifiableList(new ArrayList<>(cachedLeaderboard));
    }

    /** Resets the active run score to 0 while keeping the backend high-score cache intact. */
    public void resetCurrentScore() {
        currentScore = 0;
        lastSubmittedRunScore = 0;
        GameEventBus.getInstance().publish(GameEvent.withInt(GameEventType.SCORE_CHANGED, currentScore));
    }

    /**
     * Adds points during gameplay and notifies HUD observers via {@code SCORE_CHANGED}
     * (and {@code HIGH_SCORE_UPDATED} if the backend high score was beaten).
     */
    public void addPoints(int points) {
        if (points <= 0) {
            return;
        }
        int previousHigh = getHighestScore();
        currentScore += points;

        GameEventBus bus = GameEventBus.getInstance();
        bus.publish(GameEvent.withInt(GameEventType.SCORE_CHANGED, currentScore));

        if (currentScore > previousHigh) {
            bus.publish(GameEvent.withInt(GameEventType.HIGH_SCORE_UPDATED, currentScore));
        }
    }

    /**
     * Sends an explicit score directly to the Spring Boot backend via {@code POST /api/scores}
     * and updates the local high-score cache when the server confirms creation (HTTP 201).
     */
    public ScoreEntry submitScore(String name, int points) {
        ScoreEntry entry = ScoreEntry.createNew(name, points);
        updateHighestCacheIfGreater(entry);

        backendClient.submitScoreAsync(entry, createdRemote -> {
            updateHighestCacheIfGreater(createdRemote);
            // Refresh top 10 leaderboard so the newly saved DB record appears immediately
            refreshLeaderboard(10);
        });
        return entry;
    }

    /**
     * Submits the active run's score to {@code POST /api/scores} if new points were earned
     * since the last submission.
     */
    public Optional<ScoreEntry> submitCurrentRunScore() {
        if (currentScore <= 0 || currentScore <= lastSubmittedRunScore) {
            return Optional.empty();
        }
        lastSubmittedRunScore = currentScore;
        return Optional.of(submitScore(playerName, currentScore));
    }

    /** Fetches the #1 highest score from {@code GET /api/scores/highest} and notifies UI observers. */
    public void refreshHighestScore() {
        backendClient.fetchHighestScoreAsync(this::updateHighestCacheIfGreater);
    }

    /** Fetches the top {@code limit} scores from {@code GET /api/scores/leaderboard?limit=N}. */
    public void refreshLeaderboard(int limit) {
        backendClient.fetchLeaderboardAsync(limit, remoteScores -> {
            cachedLeaderboard.clear();
            cachedLeaderboard.addAll(remoteScores);
            if (!remoteScores.isEmpty()) {
                updateHighestCacheIfGreater(remoteScores.get(0));
            } else if (cachedHighestEntry != null) {
                // Database leaderboard was cleared to 0 players
                cachedHighestEntry = null;
                GameEventBus.getInstance().publish(
                        GameEvent.withInt(GameEventType.HIGH_SCORE_UPDATED, getHighestScore())
                );
            }
        });
    }

    private void updateHighestCacheIfGreater(ScoreEntry candidate) {
        if (candidate == null) {
            return;
        }
        int previousHigh = cachedHighestEntry != null ? cachedHighestEntry.getPoint() : 0;
        if (cachedHighestEntry == null || candidate.getPoint() >= previousHigh) {
            cachedHighestEntry = candidate;
            if (candidate.getPoint() > previousHigh) {
                GameEventBus.getInstance().publish(
                        GameEvent.withInt(GameEventType.HIGH_SCORE_UPDATED, candidate.getPoint())
                );
            }
        }
    }

    /**
     * Observer callback reacting automatically to decoupled gameplay & navigation events.
     */
    @Override
    public void onGameEvent(GameEvent event) {
        switch (event.getType()) {
            case START_NEW_GAME:
            case CONTINUE_LAST_STAGE:
                resetCurrentScore();
                break;

            case ENEMY_KILLED:
                int killPoints = event.getNumericValue() > 0
                        ? event.getNumericValue()
                        : GameConfig.POINTS_FLYING_NORMAL;
                addPoints(killPoints);
                break;

            case STAGE_CLEARED:
                // Stage number is passed in event.getNumericValue() (e.g., GameEvent.withInt(STAGE_CLEARED, 1))
                int clearedStage = event.getNumericValue() > 0 ? event.getNumericValue() : 1;
                addPoints(GameConfig.POINTS_STAGE_CLEAR_BASE * clearedStage);
                submitCurrentRunScore();
                break;

            case PLAYER_DIED:
            case RETURN_TO_MAIN_MENU:
            case QUIT_GAME:
                // Persist any earned points to Spring Boot PostgreSQL before leaving gameplay
                submitCurrentRunScore();
                break;

            default:
                break;
        }
    }
}
