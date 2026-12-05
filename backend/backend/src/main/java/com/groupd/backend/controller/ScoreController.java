package com.groupd.backend.controller;

import com.groupd.backend.model.Score;
import com.groupd.backend.service.ScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * REST API Controller exposing {@code /api/scores} endpoints for Postman testing
 * and the LibGDX frontend {@code BackendScoreClient}.
 */
@RestController
@RequestMapping("/api/scores")
@CrossOrigin(origins = "*")
public class ScoreController {

    @Autowired
    private ScoreService scoreService;

    // POST /api/scores  |  Body: {"playerName": "Player", "point": 1200}
    @PostMapping
    public ResponseEntity<?> createScore(@RequestBody Score score) {
        try {
            Score createdScore = scoreService.createScore(score);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdScore);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Collections.singletonMap("error", e.getMessage()));
        }
    }

    // GET /api/scores  |  Returns all saved scores
    @GetMapping
    public ResponseEntity<List<Score>> getAllScores() {
        return ResponseEntity.ok(scoreService.getAllScores());
    }

    // GET /api/scores/highest  |  Returns the single #1 highest score record
    @GetMapping("/highest")
    public ResponseEntity<?> getHighestScore() {
        Optional<Score> highest = scoreService.getHighestScore();
        if (highest.isPresent()) {
            return ResponseEntity.ok(highest.get());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Collections.singletonMap("message", "No scores recorded yet"));
    }

    // GET /api/scores/leaderboard?limit=10  |  Returns top N highest scores ordered by point DESC
    @GetMapping("/leaderboard")
    public ResponseEntity<List<Score>> getLeaderboardByPoint(
            @RequestParam(defaultValue = "10") Integer limit
    ) {
        return ResponseEntity.ok(scoreService.getLeaderboard(limit));
    }

    // GET /api/scores/above/{minValue}  |  Returns scores with point > minValue
    @GetMapping("/above/{minValue}")
    public ResponseEntity<List<Score>> getScoresAboveValue(@PathVariable Integer minValue) {
        return ResponseEntity.ok(scoreService.getScoresAboveValue(minValue));
    }

    // GET /api/scores/recent  |  Returns scores ordered newest first
    @GetMapping("/recent")
    public ResponseEntity<List<Score>> getRecentScores() {
        return ResponseEntity.ok(scoreService.getRecentScores());
    }

    // GET /api/scores/{scoreId}  |  Looks up a single score by UUID
    @GetMapping("/{scoreId}")
    public ResponseEntity<?> getScoreById(@PathVariable UUID scoreId) {
        Optional<Score> foundScore = scoreService.getScoreById(scoreId);
        if (foundScore.isPresent()) {
            return ResponseEntity.ok(foundScore.get());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Collections.singletonMap("error", "Score not found"));
    }

    // DELETE /api/scores/{scoreId}  |  Deletes a score record by UUID
    @DeleteMapping("/{scoreId}")
    public ResponseEntity<?> deleteScore(@PathVariable UUID scoreId) {
        try {
            scoreService.deleteScore(scoreId);
            return ResponseEntity.ok(Collections.singletonMap("message", "Score deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Collections.singletonMap("error", e.getMessage()));
        }
    }

    // DELETE /api/scores  |  Clears all KLIWON scores back to 0 players
    @DeleteMapping
    public ResponseEntity<?> deleteAllScores() {
        scoreService.deleteAllScores();
        return ResponseEntity.ok(Collections.singletonMap("message", "All KLIWON scores cleared"));
    }
}
