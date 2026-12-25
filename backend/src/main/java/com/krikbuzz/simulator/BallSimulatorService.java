package com.krikbuzz.simulator;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.krikbuzz.ai.CommentaryService;
import com.krikbuzz.model.Ball;
import com.krikbuzz.model.Match;
import com.krikbuzz.prediction.PredictionService;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.repository.MatchRepository;
import com.krikbuzz.repository.PredictionRepository;
import com.krikbuzz.ws.MatchWebSocketHandler;
import com.krikbuzz.ws.SessionRegistry;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class BallSimulatorService {

    private static final long ACTIVE_VIEWER_WINDOW_MS = 20_000L;

    private final BallRepository ballRepository;
    private final MatchRepository matchRepository;
    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;
    private final PredictionService predictionService;
    private final CommentaryService commentaryService;
    private final ObjectProvider<MatchWebSocketHandler> webSocketHandlerProvider;
    private final SessionRegistry sessionRegistry;
    private final Random random = new Random();
    private final Object simLock = new Object();
    private final ConcurrentHashMap<String, Long> lastViewerActivity = new ConcurrentHashMap<>();

    @Value("${app.redis.enabled:false}")
    private boolean redisEnabled;

    @Value("${app.simulator.always-on:false}")
    private boolean alwaysOn;

    public BallSimulatorService(BallRepository ballRepository,
                                MatchRepository matchRepository,
                                RedisTemplate<String, String> redisTemplate,
                                ObjectMapper objectMapper,
                                PredictionService predictionService,
                                CommentaryService commentaryService,
                                ObjectProvider<MatchWebSocketHandler> webSocketHandlerProvider,
                                SessionRegistry sessionRegistry) {
        this.ballRepository = ballRepository;
        this.matchRepository = matchRepository;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.predictionService = predictionService;
        this.commentaryService = commentaryService;
        this.webSocketHandlerProvider = webSocketHandlerProvider;
        this.sessionRegistry = sessionRegistry;
    }

    public void markViewerActive(String matchId) {
        if (matchId != null && !matchId.isBlank()) {
            lastViewerActivity.put(matchId, System.currentTimeMillis());
        }
    }

    private boolean hasActiveViewer(String matchId) {
        if (alwaysOn) {
            return true;
        }
        if (sessionRegistry.getLiveSessionCount(matchId) > 0) {
            return true;
        }
        Long lastSeen = lastViewerActivity.get(matchId);
        return lastSeen != null && (System.currentTimeMillis() - lastSeen) <= ACTIVE_VIEWER_WINDOW_MS;
    }

    @Scheduled(fixedRate = 3000) // Every 3 seconds while a viewer is active
    public void simulateBall() {
        if (!hasActiveViewer("demo")) {
            return;
        }
        try {
            simulateBallForMatch("demo");
        } catch (Exception e) {
            System.err.println("Error simulating ball: " + e.getMessage());
        }
    }

    public Ball simulateBallForMatch(String matchId) {
        synchronized (simLock) {
            Match match = matchRepository.findById(matchId).orElse(null);
            if (match == null || !"LIVE".equals(match.getStatus())) {
                return null;
            }

            int innings = match.getCurrentInnings() != null ? match.getCurrentInnings() : 1;
            long legalBallsSoFar = safeLong(ballRepository.countLegalBallsInInnings(matchId, innings));
            long wicketsSoFar = safeLong(ballRepository.countWicketsInInnings(matchId, innings));
            int oversLimit = match.getOversLimit() != null ? match.getOversLimit() : 20;

            // Advance/loop demo match gracefully when an innings completes (keeping seq strictly increasing)
            if (legalBallsSoFar >= oversLimit * 6L || wicketsSoFar >= 10) {
                if (innings == 1) {
                    innings = 2;
                    match.setCurrentInnings(2);
                    matchRepository.save(match);
                    legalBallsSoFar = safeLong(ballRepository.countLegalBallsInInnings(matchId, 2));
                }
                // If innings 2 also completed in demo mode, keep looping deliveries with strictly increasing seq
            }

            Integer seq = match.getNextSeq() != null ? match.getNextSeq() : 1;
            match.setNextSeq(seq + 1);
            matchRepository.save(match);

            Ball ball = generateRealisticBall(matchId, innings, seq, legalBallsSoFar);
            ball = ballRepository.save(ball);

            // Publish via Redis Pub/Sub when enabled (multi-instance scaling G1), else direct local WS broadcast
            boolean publishedToRedis = false;
            if (redisEnabled) {
                try {
                    String ballJson = objectMapper.writeValueAsString(ball);
                    redisTemplate.convertAndSend("match:" + matchId, ballJson);
                    publishedToRedis = true;
                } catch (Exception redisEx) {
                    System.err.println("Redis publish skipped: " + redisEx.getMessage());
                }
            }

            if (!publishedToRedis) {
                MatchWebSocketHandler handler = webSocketHandlerProvider.getIfAvailable();
                if (handler != null) {
                    try {
                        handler.broadcastBall(matchId, ball);
                    } catch (Exception wsEx) {
                        System.err.println("Local WS broadcast failed: " + wsEx.getMessage());
                    }
                }
            }

            // Generate 1-line AI commentary asynchronously (never blocks live feed)
            commentaryService.generateCommentary(ball);

            // Score predictions when the over completes (6th legal ball)
            if (Boolean.TRUE.equals(ball.getIsLegal()) && ball.getBallInOver() == 6) {
                try {
                    int scored = predictionService.scoreOverPredictions(matchId, ball.getInnings(), ball.getOverNumber());
                    if (scored > 0) {
                        MatchWebSocketHandler handler = webSocketHandlerProvider.getIfAvailable();
                        if (handler != null) {
                            List<PredictionRepository.LeaderboardEntry> leaderboard = predictionService.getLeaderboard(matchId);
                            Map<String, Object> lbMsg = new HashMap<>();
                            lbMsg.put("type", "leaderboard");
                            lbMsg.put("matchId", matchId);
                            lbMsg.put("entries", leaderboard);
                            handler.broadcastMessage(matchId, lbMsg);
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Error scoring over predictions: " + e.getMessage());
                }
            }

            return ball;
        }
    }

    private Ball generateRealisticBall(String matchId, Integer innings, Integer seq, long legalBallsSoFar) {
        Ball ball = new Ball();
        ball.setMatchId(matchId);
        ball.setSeq(seq);
        ball.setInnings(innings);

        // Realistic batters and bowlers
        String[] batters = {"Rohit", "Virat", "Suryakumar", "Hardik", "Rishabh", "Dinesh"};
        String[] bowlers = {"Bumrah", "Siraj", "Kuldeep", "Ashwin", "Khaleel", "Arshdeep"};

        ball.setBatter(batters[random.nextInt(batters.length)]);
        ball.setBowler(bowlers[random.nextInt(bowlers.length)]);

        // Determine if legal, runs, extras, wicket
        int extraChance = random.nextInt(100);
        boolean isWide = extraChance < 5; // 5% chance
        boolean isNoBall = extraChance >= 5 && extraChance < 10; // 5% chance
        boolean isWicket = random.nextInt(100) < 5; // 5% chance

        boolean isLegal = !isWide && !isNoBall;
        ball.setIsLegal(isLegal);

        // Legal-ball-only over and ball numbering
        int overNumber = (int) (legalBallsSoFar / 6);
        int ballInOver = (int) (legalBallsSoFar % 6) + (isLegal ? 1 : 0);
        ball.setOverNumber(overNumber);
        ball.setBallInOver(ballInOver);

        if (isWide) {
            ball.setExtraType("WIDE");
            ball.setExtras(1);
            ball.setRunsOffBat(0);
            ball.setIsWicket(false);
        } else if (isNoBall) {
            ball.setExtraType("NO_BALL");
            ball.setExtras(1);
            ball.setRunsOffBat(0);
            ball.setIsWicket(false);
        } else {
            int runsChance = random.nextInt(100);
            int runs;
            if (runsChance < 40) {
                runs = 0;
            } else if (runsChance < 65) {
                runs = 1;
            } else if (runsChance < 75) {
                runs = 2;
            } else if (runsChance < 85) {
                runs = 3;
            } else if (runsChance < 93) {
                runs = 4;
            } else {
                runs = 6;
            }

            ball.setRunsOffBat(runs);
            ball.setExtras(0);
            ball.setExtraType(null);
            ball.setIsWicket(isWicket);

            if (isWicket) {
                String[] dismissals = {"bowled", "lbw", "caught", "stumped"};
                ball.setDismissalType(dismissals[random.nextInt(dismissals.length)]);
            }
        }

        return ball;
    }

    private long safeLong(Long value) {
        return value != null ? value : 0L;
    }
}
