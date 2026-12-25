package com.krikbuzz.match;

import com.krikbuzz.dto.ScoreboardDto;
import com.krikbuzz.model.Ball;
import com.krikbuzz.model.Match;
import com.krikbuzz.prediction.PredictionService;
import com.krikbuzz.repository.PredictionRepository;
import com.krikbuzz.simulator.BallSimulatorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchService matchService;
    private final PredictionService predictionService;
    private final BallSimulatorService ballSimulatorService;

    public MatchController(MatchService matchService,
                           PredictionService predictionService,
                           BallSimulatorService ballSimulatorService) {
        this.matchService = matchService;
        this.predictionService = predictionService;
        this.ballSimulatorService = ballSimulatorService;
    }

    @GetMapping
    public ResponseEntity<List<Match>> getAllMatches() {
        List<Match> matches = matchService.getAllMatches();
        return ResponseEntity.ok(matches);
    }

    @GetMapping("/{matchId}")
    public ResponseEntity<Match> getMatch(@PathVariable String matchId) {
        return matchService.getMatch(matchId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/{matchId}/scoreboard")
    public ResponseEntity<ScoreboardDto> getScoreboard(@PathVariable String matchId) {
        try {
            ballSimulatorService.markViewerActive(matchId);
            ScoreboardDto scoreboard = matchService.getScoreboard(matchId);
            return ResponseEntity.ok(scoreboard);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{matchId}/balls")
    public ResponseEntity<Map<String, List<Ball>>> getBalls(
            @PathVariable String matchId,
            @RequestParam(defaultValue = "0") Integer since) {
        ballSimulatorService.markViewerActive(matchId);
        List<Ball> balls = matchService.getBallsSince(matchId, since);
        return ResponseEntity.ok(Collections.singletonMap("balls", balls));
    }

    @GetMapping("/{matchId}/leaderboard")
    public ResponseEntity<List<PredictionRepository.LeaderboardEntry>> getLeaderboard(
            @PathVariable String matchId) {
        return ResponseEntity.ok(predictionService.getLeaderboard(matchId));
    }

    @PostMapping("/{matchId}/simulate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> simulateBall(@PathVariable String matchId) {
        Ball ball = ballSimulatorService.simulateBallForMatch(matchId);
        if (ball == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Collections.singletonMap("message", "Match not found or not live: " + matchId));
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(ball);
    }
}
