package com.groupd.frontend.core;

import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.JsonWriter;

import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Manual, reflection-free JSON serializer/parser for {@link ScoreEntry} built on LibGDX utilities.
 *
 * <p>Avoids Java reflection issues across Java 8/17+ and produces standard JSON matching the
 * Spring Boot {@code /api/scores} REST API contract.
 */
public final class ScoreJsonCodec {

    private ScoreJsonCodec() {
    }

    /**
     * Builds the JSON body for {@code POST /api/scores}: {@code {"playerName":"...","point":123}}.
     * Intentionally omits {@code scoreId} and {@code createdAt} so Spring Boot JPA auto-generates them.
     */
    public static String toCreateRequestJson(ScoreEntry entry) {
        try {
            StringWriter buffer = new StringWriter();
            JsonWriter writer = new JsonWriter(buffer);
            // OutputType.json enforces strict quoted keys required by Spring Boot's Jackson parser
            writer.setOutputType(JsonWriter.OutputType.json);
            writer.object()
                    .set("playerName", entry.getPlayerName())
                    .set("point", entry.getPoint())
                    .pop();
            writer.close();
            return buffer.toString();
        } catch (Exception e) {
            return "{\"playerName\":\"Player\",\"point\":" + entry.getPoint() + "}";
        }
    }

    /**
     * Serializes a list of {@link ScoreEntry} items into a JSON array for LibGDX {@code Preferences}.
     */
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

    /**
     * Parses a JSON array string (either from local Preferences or {@code GET /api/scores/leaderboard})
     * into a list of {@link ScoreEntry} objects. Returns an empty list on malformed input.
     */
    public static List<ScoreEntry> fromJsonArray(String json) {
        if (json == null || json.trim().isEmpty()) {
            return Collections.emptyList();
        }
        try {
            JsonValue root = new JsonReader().parse(json);
            if (root == null || !root.isArray()) {
                return Collections.emptyList();
            }
            List<ScoreEntry> results = new ArrayList<>();
            // LibGDX JsonValue stores array elements as a linked list via .child and .next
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

    /**
     * Parses a single JSON object (e.g., the 201 Created response from {@code POST /api/scores}).
     */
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

    // Maps JSON keys matching Spring Boot's Score entity getters into a frontend ScoreEntry
    private static ScoreEntry fromJsonValue(JsonValue value) {
        if (value == null || !value.isObject()) {
            return null;
        }
        String scoreId = value.getString("scoreId", "");
        String playerName = value.getString("playerName", "Player");
        int point = value.getInt("point", 0);
        String createdAt = value.getString("createdAt", "");
        return new ScoreEntry(scoreId, playerName, point, createdAt);
    }
}
