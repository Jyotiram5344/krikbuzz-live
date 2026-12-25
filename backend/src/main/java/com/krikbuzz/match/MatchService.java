package com.krikbuzz.match;

import com.krikbuzz.dto.ScoreboardDto;
import com.krikbuzz.model.Ball;
import com.krikbuzz.model.Match;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.repository.MatchRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MatchService {

    private final MatchRepository matchRepository;
    private final BallRepository ballRepository;

    public MatchService(MatchRepository matchRepository, BallRepository ballRepository) {
        this.matchRepository = matchRepository;
        this.ballRepository = ballRepository;
    }

    public List<Match> getAllMatches() {
        return matchRepository.findAllOrderByUpdatedAtDesc();
    }

    public Optional<Match> getMatch(String matchId) {
        return matchRepository.findById(matchId);
    }

    public List<Ball> getBallsSince(String matchId, Integer since) {
        return ballRepository.findBallsSince(matchId, since);
    }

    public ScoreboardDto getScoreboard(String matchId) {
        Match match = matchRepository.findById(matchId)
                .orElseThrow(() -> new IllegalArgumentException("Match not found: " + matchId));

        ScoreboardDto scoreboard = new ScoreboardDto(
                match.getId(),
                match.getTitle(),
                match.getTeamA(),
                match.getTeamB(),
                match.getStatus(),
                match.getCurrentInnings()
        );

        // Calculate innings 1 scoreboard
        calculateInningsScoreboard(matchId, 1, scoreboard.getInnings1());

        // Calculate innings 2 scoreboard if it exists
        if (match.getCurrentInnings() >= 2) {
            calculateInningsScoreboard(matchId, 2, scoreboard.getInnings2());
        }

        return scoreboard;
    }

    private void calculateInningsScoreboard(String matchId, Integer innings, ScoreboardDto.InningsScoreboard inningsScore) {
        // Get all balls for this innings
        List<Ball> balls = ballRepository.findLatestBallInInnings(matchId, innings);
        
        // We need a different approach - get all balls sorted
        Long ballCount = ballRepository.countBallsInInnings(matchId, innings);
        if (ballCount == 0) {
            return;
        }

        // For now, we'll query all balls (this should be optimized later with a custom query)
        List<Ball> allBalls = ballRepository.findBallsSince(matchId, -1);
        
        int totalRuns = 0;
        int wickets = 0;
        int legalBalls = 0;
        StringBuilder last6BallsStr = new StringBuilder();

        for (Ball ball : allBalls) {
            if (ball.getInnings().equals(innings)) {
                // Accumulate runs and wickets
                totalRuns += ball.getRunsOffBat() + ball.getExtras();
                if (ball.getIsWicket()) {
                    wickets++;
                }

                // Count legal balls for overs calculation
                if (ball.getIsLegal()) {
                    legalBalls++;
                }

                // Track batter and bowler for current batting pair
                String currentBatter = ball.getBatter();
                String currentBowler = ball.getBowler();

                // Build last 6 balls string (using symbols)
                String ballSymbol = getBallSymbol(ball);
                last6BallsStr.append(ballSymbol);
                if (last6BallsStr.length() > 6) {
                    last6BallsStr = new StringBuilder(last6BallsStr.substring(last6BallsStr.length() - 6));
                }
                
                inningsScore.setCurrentBatter(currentBatter);
                inningsScore.setCurrentBowler(currentBowler);
            }
        }

        // Calculate overs: (legalBalls / 6) + "." + (legalBalls % 6)
        int oversNumber = legalBalls / 6;
        int ballsInCurrentOver = legalBalls % 6;
        String oversDisplay = oversNumber + "." + ballsInCurrentOver;

        // Calculate run rate: (totalRuns * 6.0) / legalBalls, rounded to 2 decimals
        double runRate = legalBalls == 0 ? 0.0 : Math.round((totalRuns * 6.0 / legalBalls) * 100.0) / 100.0;

        inningsScore.setRuns(totalRuns);
        inningsScore.setWickets(wickets);
        inningsScore.setOvers(oversDisplay);
        inningsScore.setRunRate(runRate);
        inningsScore.setLast6Balls(last6BallsStr.toString());
    }

    private String getBallSymbol(Ball ball) {
        if (ball.getIsWicket()) {
            return "W";
        }
        int runsOffBat = ball.getRunsOffBat();
        if (runsOffBat == 4) {
            return "4";
        }
        if (runsOffBat == 6) {
            return "6";
        }
        if ("WIDE".equals(ball.getExtraType())) {
            return "Wd";
        }
        if ("NO_BALL".equals(ball.getExtraType())) {
            return "Nb";
        }
        return "·";
    }
}
