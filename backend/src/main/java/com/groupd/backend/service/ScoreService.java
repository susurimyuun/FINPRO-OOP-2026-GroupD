package com.groupd.backend.service;

import com.groupd.backend.model.Score;
import com.groupd.backend.repository.ScoreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Business logic / Service layer for KLIWON's scoring system.
 * Validates incoming score payloads before delegating database operations to {@link ScoreRepository}.
 */
@Service
public class ScoreService {

    @Autowired
    private ScoreRepository scoreRepository;

    /**
     * Validates and persists a new {@link Score} record to PostgreSQL.
     */
    public Score createScore(Score score) {
        if (score == null) {
            throw new IllegalArgumentException("Score payload must not be null");
        }
        if (score.getPlayerName() == null || score.getPlayerName().trim().isEmpty()) {
            throw new IllegalArgumentException("playerName must not be blank");
        }
        if (score.getPoint() == null || score.getPoint() < 0) {
            throw new IllegalArgumentException("point must be a non-negative integer");
        }
        score.setPlayerName(score.getPlayerName().trim());
        return scoreRepository.save(score);
    }

    /** Looks up a single score by its UUID. */
    public Optional<Score> getScoreById(UUID scoreId) {
        return scoreRepository.findById(scoreId);
    }

    /** Returns every score stored in the database. */
    public List<Score> getAllScores() {
        return scoreRepository.findAll();
    }

    /** Returns all scores ordered from most recent to oldest. */
    public List<Score> getRecentScores() {
        return scoreRepository.findAllByOrderByCreatedAtDesc();
    }

    /** Returns all scores strictly greater than {@code minValue}. */
    public List<Score> getScoresAboveValue(Integer minValue) {
        int safeMin = (minValue != null) ? minValue : 0;
        return scoreRepository.findByPointGreaterThan(safeMin);
    }

    /** Returns the top {@code limit} highest scores for the leaderboard. */
    public List<Score> getLeaderboard(Integer limit) {
        int safeLimit = (limit == null || limit < 1) ? 10 : Math.min(limit, 100);
        return scoreRepository.findTopScores(PageRequest.of(0, safeLimit));
    }

    /** Returns the single highest score recorded in the database, if any exists. */
    public Optional<Score> getHighestScore() {
        return scoreRepository.findTopByOrderByPointDescCreatedAtDesc();
    }

    /** Deletes a score by UUID or throws a RuntimeException if no matching record exists. */
    public void deleteScore(UUID scoreId) {
        Score existingScore = scoreRepository.findById(scoreId)
                .orElseThrow(() -> new RuntimeException("Score with ID " + scoreId + " was not found"));
        scoreRepository.delete(existingScore);
    }

    /** Clears all KLIWON score entries (handy in Postman for resetting test leaderboards to 0 players). */
    public void deleteAllScores() {
        scoreRepository.deleteAllInBatch();
    }
}
