package com.krikbuzz.repository;

import com.krikbuzz.model.Match;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MatchRepository extends JpaRepository<Match, String> {
    @Query("SELECT m FROM Match m ORDER BY m.updatedAt DESC")
    List<Match> findAllOrderByUpdatedAtDesc();
}
