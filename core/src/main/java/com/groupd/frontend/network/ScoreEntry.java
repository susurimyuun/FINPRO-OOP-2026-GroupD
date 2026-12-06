package com.groupd.frontend.network;

import java.util.Objects;
import java.util.Random;

/**
 * Immutable DTO representing a single persisted KLIWON score record.
 * Field names ({@code scoreId}, {@code playerName}, {@code point}, {@code createdAt})
 * match the Spring Boot {@code Score} entity ({@code kliwon_scores} table) 1-to-1.
 * Uses pure-Java ID/timestamp helpers (no {@code java.time} or {@code SecureRandom})
 * for full Desktop + TeaVM WebGL compatibility.
 */
public final class ScoreEntry {
    public static final String DEFAULT_PLAYER_NAME = "Exorcist";
    private static final char[] HEX = "0123456789abcdef".toCharArray();
    private static final Random ID_RNG = new Random();

    private final String scoreId;
    private final String playerName;
    private final int point;
    private final String createdAt;

    public ScoreEntry(String scoreId, String playerName, int point, String createdAt) {
        this.scoreId = (scoreId == null || scoreId.trim().isEmpty())
                ? generateClientUuid()
                : scoreId.trim();
        this.playerName = (playerName == null || playerName.trim().isEmpty())
                ? DEFAULT_PLAYER_NAME
                : playerName.trim();
        this.point = Math.max(0, point);
        this.createdAt = (createdAt == null || createdAt.trim().isEmpty())
                ? formatUtcIsoNow()
                : createdAt.trim();
    }

    public static ScoreEntry createNew(String playerName, int point) {
        return new ScoreEntry(
                generateClientUuid(),
                playerName,
                point,
                formatUtcIsoNow());
    }

    private static String generateClientUuid() {
        byte[] bytes = new byte[16];
        ID_RNG.nextBytes(bytes);
        bytes[6] = (byte) ((bytes[6] & 0x0f) | 0x40);
        bytes[8] = (byte) ((bytes[8] & 0x3f) | 0x80);
        StringBuilder sb = new StringBuilder(36);
        for (int i = 0; i < 16; i++) {
            if (i == 4 || i == 6 || i == 8 || i == 10) {
                sb.append('-');
            }
            int v = bytes[i] & 0xff;
            sb.append(HEX[v >>> 4]).append(HEX[v & 0x0f]);
        }
        return sb.toString();
    }

    /** Formats {@link System#currentTimeMillis()} as ISO-8601 UTC ({@code YYYY-MM-DDTHH:MM:SS}). */
    private static String formatUtcIsoNow() {
        long totalSec = System.currentTimeMillis() / 1000L;
        long secOfDay = totalSec % 86400L;
        long z = (totalSec / 86400L) + 719468L;
        if (secOfDay < 0L) {
            secOfDay += 86400L;
            z -= 1L;
        }
        long era = (z >= 0L ? z : z - 146096L) / 146097L;
        long doe = z - era * 146097L;
        long yoe = (doe - doe / 1460L + doe / 36524L - doe / 146096L) / 365L;
        long year = yoe + era * 400L;
        long doy = doe - (365L * yoe + yoe / 4L - yoe / 100L);
        long mp = (5L * doy + 2L) / 153L;
        int day = (int) (doy - (153L * mp + 2L) / 5L + 1L);
        int month = (int) (mp + (mp < 10L ? 3L : -9L));
        if (month <= 2) {
            year += 1L;
        }
        int hour = (int) (secOfDay / 3600L);
        int minute = (int) ((secOfDay % 3600L) / 60L);
        int second = (int) (secOfDay % 60L);

        StringBuilder sb = new StringBuilder(19);
        appendPadded(sb, (int) year, 4);
        sb.append('-');
        appendPadded(sb, month, 2);
        sb.append('-');
        appendPadded(sb, day, 2);
        sb.append('T');
        appendPadded(sb, hour, 2);
        sb.append(':');
        appendPadded(sb, minute, 2);
        sb.append(':');
        appendPadded(sb, second, 2);
        return sb.toString();
    }

    private static void appendPadded(StringBuilder sb, int value, int digits) {
        String s = Integer.toString(Math.max(0, value));
        for (int i = s.length(); i < digits; i++) {
            sb.append('0');
        }
        sb.append(s);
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
