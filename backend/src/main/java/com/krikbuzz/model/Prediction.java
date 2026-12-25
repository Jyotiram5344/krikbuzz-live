package com.krikbuzz.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "predictions", uniqueConstraints = @UniqueConstraint(columnNames = {"match_id", "user_id", "innings", "over_number"}))
public class Prediction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String matchId;

    @Column(nullable = false)
    private UUID userId;

    @Column(nullable = false)
    private Integer innings;

    @Column(nullable = false)
    private Integer overNumber;

    @Column(nullable = false)
    private String bucket; // 0-5, 6-10, 11+

    private Integer pointsAwarded;

    @Column(nullable = false)
    private Instant createdAt;

    public Prediction() {
        this.createdAt = Instant.now();
    }

    public Prediction(String matchId, UUID userId, Integer innings, Integer overNumber, String bucket) {
        this();
        this.matchId = matchId;
        this.userId = userId;
        this.innings = innings;
        this.overNumber = overNumber;
        this.bucket = bucket;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getMatchId() {
        return matchId;
    }

    public void setMatchId(String matchId) {
        this.matchId = matchId;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public Integer getInnings() {
        return innings;
    }

    public void setInnings(Integer innings) {
        this.innings = innings;
    }

    public Integer getOverNumber() {
        return overNumber;
    }

    public void setOverNumber(Integer overNumber) {
        this.overNumber = overNumber;
    }

    public String getBucket() {
        return bucket;
    }

    public void setBucket(String bucket) {
        this.bucket = bucket;
    }

    public Integer getPointsAwarded() {
        return pointsAwarded;
    }

    public void setPointsAwarded(Integer pointsAwarded) {
        this.pointsAwarded = pointsAwarded;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
