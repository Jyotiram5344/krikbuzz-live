package com.krikbuzz.repository;

import com.krikbuzz.model.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    @Query("SELECT c FROM ChatMessage c WHERE c.matchId = :matchId ORDER BY c.createdAt DESC LIMIT 50")
    List<ChatMessage> findRecentMessages(@Param("matchId") String matchId);
}
