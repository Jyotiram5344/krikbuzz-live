
package com.krikbuzz.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "matches")
public class Match {

    @Id
    private String id;

    @Column(nullable = false)
    private String title;

    @Column(name = "team_a", nullable = false, length = 80)
private String teamA;

@Column(name = "team_b", nullable = false, length = 80)
private String teamB;

    @Column(nullable = false)
    private String status = "SCHEDULED";
@Column(name = "current_innings", nullable = false)
private Integer currentInnings = 1;

@Column(name = "next_seq", nullable = false)
private Integer nextSeq = 1;

@Column(name = "overs_limit", nullable = false)
private Integer oversLimit = 20;

@Column(name = "created_at", nullable = false, updatable = false)
private Instant createdAt;

@Column(name = "updated_at", nullable = false)
private Instant updatedAt;

    public Match() {
    }

    public Match(String id, String title, String teamA, String teamB) {
        this.id = id;
        this.title = title;
        this.teamA = teamA;
        this.teamB = teamB;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    // Getters and Setters

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getTeamA() {
        return teamA;
    }

    public void setTeamA(String teamA) {
        this.teamA = teamA;
    }

    public String getTeamB() {
        return teamB;
    }

    public void setTeamB(String teamB) {
        this.teamB = teamB;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getCurrentInnings() {
        return currentInnings;
    }

    public void setCurrentInnings(Integer currentInnings) {
        this.currentInnings = currentInnings;
    }

    public Integer getNextSeq() {
        return nextSeq;
    }

    public void setNextSeq(Integer nextSeq) {
        this.nextSeq = nextSeq;
    }

    public Integer getOversLimit() {
        return oversLimit;
    }

    public void setOversLimit(Integer oversLimit) {
        this.oversLimit = oversLimit;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
