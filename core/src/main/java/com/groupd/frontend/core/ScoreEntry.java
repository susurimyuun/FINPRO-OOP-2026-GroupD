package com.groupd.frontend.core;

import com.groupd.frontend.config.GameConfig;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Immutable DTO/Model representing a single recorded score.
 * Field names ({@code scoreId}, {@code playerName}, {@code point}, {@code createdAt}) match
 * the Spring Boot backend's {@code Score} entity 1-to-1 for seamless JSON serialization.
 */
public final class ScoreEntry {

    private final String scoreId;
    private final String playerName;
    private final int point;
    // Stored as ISO-8601 String instead of LocalDateTime to stay reflection-safe and lexicographically sortable
    private final String createdAt;

    public ScoreEntry(String scoreId, String playerName, int point, String createdAt) {
        // Generate a UUID locally if none was provided (backend generates its own UUID on POST)
        this.scoreId = (scoreId == null || scoreId.trim().isEmpty())
                ? UUID.randomUUID().toString()
                : scoreId;
        // Fallback to default player name if blank
        this.playerName = (playerName == null || playerName.trim().isEmpty())
                ? GameConfig.DEFAULT_PLAYER_NAME
                : playerName.trim();
        // Clamp negative scores to 0 so invalid data cannot corrupt leaderboards
        this.point = Math.max(0, point);
        // Default timestamp to current local ISO time if omitted
        this.createdAt = (createdAt == null || createdAt.trim().isEmpty())
                ? LocalDateTime.now().toString()
                : createdAt;
    }

    /** Convenience factory for creating a brand-new local score record at the current timestamp. */
    public static ScoreEntry createNew(String playerName, int point) {
        return new ScoreEntry(
                UUID.randomUUID().toString(),
                playerName,
                point,
                LocalDateTime.now().toString()
        );
    }

    public String getScoreId() {
        return scoreId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getPoint() {
        return point;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    // Equality is based on unique scoreId so syncing remote leaderboard records deduplicates cleanly
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ScoreEntry)) {
            return false;
        }
        ScoreEntry that = (ScoreEntry) o;
        return Objects.equals(scoreId, that.scoreId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(scoreId);
    }

    @Override
    public String toString() {
        return "ScoreEntry{playerName='" + playerName + "', point=" + point + ", createdAt='" + createdAt + "'}";
    }
}
