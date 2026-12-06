package com.groupd.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * JPA Entity mapped to the dedicated {@code kliwon_scores} table in PostgreSQL
 * (isolated from earlier practicum tables so KLIWON has its own clean leaderboard).
 * JSON field names ({@code scoreId}, {@code playerName}, {@code point}, {@code createdAt})
 * match both Postman requests and the LibGDX frontend {@code ScoreJsonCodec}.
 */
@Entity
@Table(name = "kliwon_scores")
public class Score {

    // Primary key automatically generated as a UUID by Hibernate when saving a new score
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "score_id")
    private UUID scoreId;

    // Player display name (required in POST /api/scores JSON body)
    @Column(name = "player_name", nullable = false)
    private String playerName;

    // Score points achieved (required, must be >= 0)
    @Column(name = "points", nullable = false)
    private Integer point;

    // Automatically stamped by Hibernate on insert and never overwritten on updates
    @CreationTimestamp
    @Column(name = "date_achieved", updatable = false)
    private LocalDateTime createdAt;

    // Default no-arg constructor required by JPA / Jackson JSON deserialization
    public Score() {
    }

    public Score(String playerName, Integer point) {
        this.playerName = playerName;
        this.point = point;
    }

    public UUID getScoreId() {
        return scoreId;
    }

    public void setScoreId(UUID scoreId) {
        this.scoreId = scoreId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public Integer getPoint() {
        return point;
    }

    public void setPoint(Integer point) {
        this.point = point;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
