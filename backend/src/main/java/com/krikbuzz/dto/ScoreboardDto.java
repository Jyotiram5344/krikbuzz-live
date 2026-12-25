package com.krikbuzz.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ScoreboardDto {
    private String matchId;
    private String title;
    private String teamA;
    private String teamB;
    private String status;
    private Integer currentInnings;
    
    @JsonProperty("innings_1")
    private InningsScoreboard innings1;
    
    @JsonProperty("innings_2")
    private InningsScoreboard innings2;

    public ScoreboardDto() {}

    public ScoreboardDto(String matchId, String title, String teamA, String teamB, String status, Integer currentInnings) {
        this.matchId = matchId;
        this.title = title;
        this.teamA = teamA;
        this.teamB = teamB;
        this.status = status;
        this.currentInnings = currentInnings;
        this.innings1 = new InningsScoreboard();
        this.innings2 = new InningsScoreboard();
    }

    // Getters and Setters
    public String getMatchId() {
        return matchId;
    }

    public void setMatchId(String matchId) {
        this.matchId = matchId;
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

    public InningsScoreboard getInnings1() {
        return innings1;
    }

    public void setInnings1(InningsScoreboard innings1) {
        this.innings1 = innings1;
    }

    public InningsScoreboard getInnings2() {
        return innings2;
    }

    public void setInnings2(InningsScoreboard innings2) {
        this.innings2 = innings2;
    }

    public static class InningsScoreboard {
        private Integer runs;
        private Integer wickets;
        private String overs;
        @JsonProperty("run_rate")
        private Double runRate;
        @JsonProperty("current_batter")
        private String currentBatter;
        @JsonProperty("current_bowler")
        private String currentBowler;
        @JsonProperty("last_6_balls")
        private String last6Balls;

        public InningsScoreboard() {
            this.runs = 0;
            this.wickets = 0;
            this.overs = "0.0";
            this.runRate = 0.0;
            this.currentBatter = "TBD";
            this.currentBowler = "TBD";
            this.last6Balls = "";
        }

        // Getters and Setters
        public Integer getRuns() {
            return runs;
        }

        public void setRuns(Integer runs) {
            this.runs = runs;
        }

        public Integer getWickets() {
            return wickets;
        }

        public void setWickets(Integer wickets) {
            this.wickets = wickets;
        }

        public String getOvers() {
            return overs;
        }

        public void setOvers(String overs) {
            this.overs = overs;
        }

        public Double getRunRate() {
            return runRate;
        }

        public void setRunRate(Double runRate) {
            this.runRate = runRate;
        }

        public String getCurrentBatter() {
            return currentBatter;
        }

        public void setCurrentBatter(String currentBatter) {
            this.currentBatter = currentBatter;
        }

        public String getCurrentBowler() {
            return currentBowler;
        }

        public void setCurrentBowler(String currentBowler) {
            this.currentBowler = currentBowler;
        }

        public String getLast6Balls() {
            return last6Balls;
        }

        public void setLast6Balls(String last6Balls) {
            this.last6Balls = last6Balls;
        }
    }
}
