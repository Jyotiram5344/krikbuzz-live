package com.krikbuzz.repository;

import com.krikbuzz.model.Ball;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BallRepository extends JpaRepository<Ball, Long> {
    
    @Query("SELECT b FROM Ball b WHERE b.matchId = :matchId AND b.seq > :seq ORDER BY b.seq ASC")
    List<Ball> findBallsSince(@Param("matchId") String matchId, @Param("seq") Integer seq);

    @Query("SELECT b FROM Ball b WHERE b.matchId = :matchId AND b.innings = :innings AND b.overNumber = :overNumber ORDER BY b.ballInOver ASC")
    List<Ball> findBallsInOver(@Param("matchId") String matchId, @Param("innings") Integer innings, @Param("overNumber") Integer overNumber);

    @Query("SELECT b FROM Ball b WHERE b.matchId = :matchId AND b.innings = :innings ORDER BY b.overNumber DESC, b.ballInOver DESC LIMIT 1")
    List<Ball> findLatestBallInInnings(@Param("matchId") String matchId, @Param("innings") Integer innings);

    @Query("SELECT COUNT(b) FROM Ball b WHERE b.matchId = :matchId AND b.innings = :innings")
    Long countBallsInInnings(@Param("matchId") String matchId, @Param("innings") Integer innings);

    @Query("SELECT COUNT(b) FROM Ball b WHERE b.matchId = :matchId AND b.innings = :innings AND b.isLegal = true")
    Long countLegalBallsInInnings(@Param("matchId") String matchId, @Param("innings") Integer innings);

    @Query("SELECT COUNT(b) FROM Ball b WHERE b.matchId = :matchId AND b.innings = :innings AND b.isWicket = true")
    Long countWicketsInInnings(@Param("matchId") String matchId, @Param("innings") Integer innings);

    @Query("SELECT b FROM Ball b WHERE b.matchId = :matchId AND b.innings = :innings ORDER BY b.seq ASC")
    List<Ball> findBallsInInnings(@Param("matchId") String matchId, @Param("innings") Integer innings);
}
