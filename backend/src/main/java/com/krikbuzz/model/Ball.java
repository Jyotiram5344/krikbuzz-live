package com.krikbuzz.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "balls", uniqueConstraints = @UniqueConstraint(columnNames = {"match_id", "seq"}))
public class Ball {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String matchId;

    @Column(nullable = false)
    private Integer seq;

    @Column(nullable = false)
    private Integer innings;

    @Column(nullable = false)
    private Integer overNumber;

    @Column(nullable = false)
    private Integer ballInOver;

    @Column(nullable = false)
    private String batter;

    @Column(nullable = false)
    private String bowler;

    @Column(nullable = false)
    private Integer runsOffBat;

    @Column(nullable = false)
    private Integer extras;

    private String extraType; // NULL, WIDE, NO_BALL, BYE, LEG_BYE

    @Column(nullable = false)
    private Boolean isLegal;

    @Column(nullable = false)
    private Boolean isWicket;

    private String dismissalType;

    @Column(columnDefinition = "TEXT")
    private String commentary;

    @Column(nullable = false)
    private Instant createdAt;

    public Ball() {
        this.createdAt = Instant.now();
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

    public Integer getSeq() {
        return seq;
    }

    public void setSeq(Integer seq) {
        this.seq = seq;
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

    public Integer getBallInOver() {
        return ballInOver;
    }

    public void setBallInOver(Integer ballInOver) {
        this.ballInOver = ballInOver;
    }

    public String getBatter() {
        return batter;
    }

    public void setBatter(String batter) {
        this.batter = batter;
    }

    public String getBowler() {
        return bowler;
    }

    public void setBowler(String bowler) {
        this.bowler = bowler;
    }

    public Integer getRunsOffBat() {
        return runsOffBat;
    }

    public void setRunsOffBat(Integer runsOffBat) {
        this.runsOffBat = runsOffBat;
    }

    public Integer getExtras() {
        return extras;
    }

    public void setExtras(Integer extras) {
        this.extras = extras;
    }

    public String getExtraType() {
        return extraType;
    }

    public void setExtraType(String extraType) {
        this.extraType = extraType;
    }

    public Boolean getIsLegal() {
        return isLegal;
    }

    public void setIsLegal(Boolean isLegal) {
        this.isLegal = isLegal;
    }

    public Boolean getIsWicket() {
        return isWicket;
    }

    public void setIsWicket(Boolean isWicket) {
        this.isWicket = isWicket;
    }

    public String getDismissalType() {
        return dismissalType;
    }

    public void setDismissalType(String dismissalType) {
        this.dismissalType = dismissalType;
    }

    public String getCommentary() {
        return commentary;
    }

    public void setCommentary(String commentary) {
        this.commentary = commentary;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
