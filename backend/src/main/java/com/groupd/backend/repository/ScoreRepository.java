package com.groupd.backend.repository;

import com.groupd.backend.model.Score;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Spring Data JPA Repository interacting with the {@code kliwon_scores} table in PostgreSQL.
 * Spring automatically generates SQL implementations for every method signature below.
 */
@Repository
public interface ScoreRepository extends JpaRepository<Score, UUID> {

    // Finds all scores strictly greater than minValue (SELECT * FROM kliwon_scores WHERE points > ?)
    List<Score> findByPointGreaterThan(Integer minValue);

    // Finds all scores sorted from newest to oldest timestamp
    List<Score> findAllByOrderByCreatedAtDesc();

    // Finds the single #1 highest score (tie-broken by newest timestamp)
    Optional<Score> findTopByOrderByPointDescCreatedAtDesc();

    // JPQL leaderboard query returning top N highest scores using PageRequest.of(0, limit)
    @Query("SELECT s FROM Score s ORDER BY s.point DESC, s.createdAt DESC")
    List<Score> findTopScores(Pageable pageable);
}
