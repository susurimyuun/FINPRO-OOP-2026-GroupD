package com.groupd.frontend.network;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Immutable DTO representing a single persisted KLIWON score record.
 * Field names ({@code scoreId}, {@code playerName}, {@code point}, {@code createdAt})
 * match the Spring Boot {@code Score} entity ({@code kliwon_scores} table) 1-to-1.
 */
public final class ScoreEntry {
    public static final String DEFAULT_PLAYER_NAME = "Exorcist";

    private final String scoreId;
    private final String playerName;
    private final int point;
    private final String createdAt;

    public ScoreEntry(String scoreId, String playerName, int point, String createdAt) {
        this.scoreId = (scoreId == null || scoreId.trim().isEmpty())
                ? UUID.randomUUID().toString()
                : scoreId.trim();
        this.playerName = (playerName == null || playerName.trim().isEmpty())
                ? DEFAULT_PLAYER_NAME
                : playerName.trim();
        this.point = Math.max(0, point);
        this.createdAt = (createdAt == null || createdAt.trim().isEmpty())
                ? LocalDateTime.now().toString()
                : createdAt.trim();
    }

    public static ScoreEntry createNew(String playerName, int point) {
        return new ScoreEntry(
                UUID.randomUUID().toString(),
                playerName,
                point,
                LocalDateTime.now().toString());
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

    /** Formats ISO-8601 {@code createdAt} cleanly as {@code YYYY-MM-DD} for parchment ledger display. */
    public String getShortDate() {
        if (createdAt == null || createdAt.length() < 10) {
            return "-";
        }
        return createdAt.substring(0, 10);
    }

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
