package com.groupd.frontend.network;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;

import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Reflection-free JSON serializer/parser for {@link ScoreEntry} built on LibGDX utilities.
 * Produces strict RFC-8259 JSON matching the Spring Boot {@code /api/scores} REST contract
 * ({@code {"playerName":"...","point":1200}}).
 */
public final class ScoreJsonCodec {

    private ScoreJsonCodec() {
    }

    /**
     * Builds the JSON body for {@code POST /api/scores}: {@code {"playerName":"...","point":123}}.
     * Omits {@code scoreId} and {@code createdAt} so Spring Boot JPA auto-generates them.
     */
    public static String toCreateRequestJson(ScoreEntry entry) {
        String name = (entry != null) ? entry.getPlayerName() : ScoreEntry.DEFAULT_PLAYER_NAME;
        int point = (entry != null) ? entry.getPoint() : 0;
        return toCreateRequestJson(name, point);
    }

    public static String toCreateRequestJson(String playerName, int point) {
        String safeName = (playerName == null || playerName.trim().isEmpty())
                ? ScoreEntry.DEFAULT_PLAYER_NAME
                : playerName.trim();
        int safePoint = Math.max(0, point);
        try {
            StringWriter buffer = new StringWriter();
            JsonWriter writer = new JsonWriter(buffer);
            writer.setOutputType(JsonWriter.OutputType.json);
            writer.object()
                    .set("playerName", safeName)
                    .set("point", safePoint)
                    .pop();
            writer.close();
            return buffer.toString();
        } catch (Exception e) {
            return "{\"playerName\":\"" + ScoreBackendClient.escapeJsonString(safeName)
                    + "\",\"point\":" + safePoint + "}";
        }
    }

    /** Serializes a list of {@link ScoreEntry} items into a JSON array. */
    public static String toJsonArray(List<ScoreEntry> entries) {
        if (entries == null || entries.isEmpty()) {
            return "[]";
        }
        try {
            StringWriter buffer = new StringWriter();
            JsonWriter writer = new JsonWriter(buffer);
            writer.setOutputType(JsonWriter.OutputType.json);
            writer.array();
            for (ScoreEntry entry : entries) {
                writer.object()
                        .set("scoreId", entry.getScoreId())
                        .set("playerName", entry.getPlayerName())
                        .set("point", entry.getPoint())
                        .set("createdAt", entry.getCreatedAt())
                        .pop();
            }
            writer.pop();
            writer.close();
            return buffer.toString();
        } catch (Exception e) {
            return "[]";
        }
    }

    /** Parses a JSON array from {@code GET /api/scores/leaderboard} or {@code /api/scores/recent}. */
    public static List<ScoreEntry> fromJsonArray(String json) {
        if (json == null || json.trim().isEmpty()) {
            return Collections.emptyList();
        }
        try {
            JsonValue root = new JsonReader().parse(json);
            if (root == null || !root.isArray()) {
                return Collections.emptyList();
            }
            List<ScoreEntry> results = new ArrayList<ScoreEntry>();
            for (JsonValue item = root.child; item != null; item = item.next) {
                ScoreEntry parsed = fromJsonValue(item);
                if (parsed != null) {
                    results.add(parsed);
                }
            }
            return results;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    /** Parses a single JSON score object from {@code POST /api/scores} or {@code GET /api/scores/highest}. */
    public static ScoreEntry fromJsonObject(String json) {
        if (json == null || json.trim().isEmpty()) {
            return null;
        }
        try {
            JsonValue root = new JsonReader().parse(json);
            return fromJsonValue(root);
        } catch (Exception e) {
            return null;
        }
    }

    private static ScoreEntry fromJsonValue(JsonValue value) {
        if (value == null || !value.isObject()) {
            return null;
        }
        String scoreId = value.getString("scoreId", "");
        String playerName = value.getString("playerName", ScoreEntry.DEFAULT_PLAYER_NAME);
        int point = value.getInt("point", 0);
        String createdAt = value.getString("createdAt", "");
        return new ScoreEntry(scoreId, playerName, point, createdAt);
    }
}
