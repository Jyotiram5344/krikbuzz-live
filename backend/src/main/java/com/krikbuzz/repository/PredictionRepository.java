package com.krikbuzz.repository;

import com.krikbuzz.model.Prediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface PredictionRepository extends JpaRepository<Prediction, Long> {

    @Query("SELECT p FROM Prediction p WHERE p.matchId = :matchId AND p.userId = :userId AND p.innings = :innings AND p.overNumber = :overNumber")
    Optional<Prediction> findPrediction(@Param("matchId") String matchId, @Param("userId") UUID userId, 
                                        @Param("innings") Integer innings, @Param("overNumber") Integer overNumber);

    @Query("SELECT p FROM Prediction p WHERE p.matchId = :matchId AND p.innings = :innings AND p.overNumber = :overNumber")
    List<Prediction> findPredictionsForOver(@Param("matchId") String matchId, @Param("innings") Integer innings, 
                                           @Param("overNumber") Integer overNumber);

    @Query(value = "SELECT CAST(p.user_id AS TEXT) AS user_id, u.name AS name, SUM(COALESCE(p.points_awarded, 0)) AS total_points " +
            "FROM predictions p LEFT JOIN users u ON p.user_id = u.id " +
            "WHERE p.match_id = :matchId GROUP BY p.user_id, u.name ORDER BY total_points DESC",
            nativeQuery = true)
    List<LeaderboardEntry> findLeaderboard(@Param("matchId") String matchId);

    interface LeaderboardEntry {
        String getUser_id();
        String getName();
        Long getTotal_points();
    }
}
