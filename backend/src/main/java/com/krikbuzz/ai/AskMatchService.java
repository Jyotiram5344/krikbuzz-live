package com.krikbuzz.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.krikbuzz.model.Ball;
import com.krikbuzz.repository.BallRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AskMatchService {

    private final LlmClient llmClient;
    private final BallRepository ballRepository;
    private final ObjectMapper objectMapper;

    public AskMatchService(LlmClient llmClient, BallRepository ballRepository, ObjectMapper objectMapper) {
        this.llmClient = llmClient;
        this.ballRepository = ballRepository;
        this.objectMapper = objectMapper;
    }

    public String answerQuestion(String matchId, Integer innings, String question) {
        if (question == null || question.isBlank()) {
            return LlmClient.REFUSAL_MESSAGE;
        }

        MatchFacts facts = computeMatchFacts(matchId, innings);
        String matchStatsJson;
        try {
            matchStatsJson = objectMapper.writeValueAsString(facts.toMap());
        } catch (Exception e) {
            return LlmClient.REFUSAL_MESSAGE;
        }

        String llmAnswer = llmClient.answerQuestion(question.trim(), matchStatsJson);
        if (llmAnswer != null && !llmAnswer.isBlank()) {
            return llmAnswer;
        }

        // Deterministic grounded fallback when LLM APIs are unavailable
        return answerDeterministically(question.trim().toLowerCase(), facts);
    }

    public String generateInningsSummary(String matchId, Integer innings) {
        MatchFacts facts = computeMatchFacts(matchId, innings);
        try {
            String json = objectMapper.writeValueAsString(facts.toMap());
            String summary = llmClient.generateInningsSummary(json);
            if (summary != null && !summary.isBlank()) {
                return summary;
            }
        } catch (Exception ignored) {
        }
        return String.format(
                "1. Innings %d ended at %d/%d in %s overs (RR %.2f).\n2. Top scorer: %s.\n3. Best bowler: %s.",
                innings, facts.totalRuns, facts.totalWickets, facts.overs, facts.runRate,
                facts.topBatters.isEmpty() ? "N/A" : facts.topBatters.get(0).get("name") + " (" + facts.topBatters.get(0).get("runs") + " runs)",
                facts.topBowlers.isEmpty() ? "N/A" : facts.topBowlers.get(0).get("name") + " (" + facts.topBowlers.get(0).get("wickets") + " wickets)"
        );
    }

    private MatchFacts computeMatchFacts(String matchId, Integer innings) {
        List<Ball> inningsBalls = ballRepository.findBallsInInnings(matchId, innings);

        Map<String, BatterStats> batterStats = new LinkedHashMap<>();
        Map<String, BowlerStats> bowlerStats = new LinkedHashMap<>();
        int totalRuns = 0;
        int extras = 0;
        int wickets = 0;
        int legalBalls = 0;
        int fours = 0;
        int sixes = 0;

        for (Ball ball : inningsBalls) {
            boolean isWide = "WIDE".equals(ball.getExtraType());
            boolean isLegal = Boolean.TRUE.equals(ball.getIsLegal());
            int runsOffBat = ball.getRunsOffBat() != null ? ball.getRunsOffBat() : 0;
            int ballExtras = ball.getExtras() != null ? ball.getExtras() : 0;

            // Cricket-accurate batter stats: wides don't count as balls faced or batter runs
            BatterStats bs = batterStats.computeIfAbsent(ball.getBatter(), BatterStats::new);
            if (!isWide) {
                bs.balls++;
            }
            bs.runs += runsOffBat;
            if (runsOffBat == 4) {
                bs.fours++;
                fours++;
            }
            if (runsOffBat == 6) {
                bs.sixes++;
                sixes++;
            }

            // Bowler stats
            BowlerStats bos = bowlerStats.computeIfAbsent(ball.getBowler(), BowlerStats::new);
            if (isLegal) {
                bos.balls++;
            }
            bos.runs += runsOffBat + ballExtras;
            if (Boolean.TRUE.equals(ball.getIsWicket())) {
                bos.wickets++;
            }

            // Totals
            totalRuns += runsOffBat + ballExtras;
            extras += ballExtras;
            if (Boolean.TRUE.equals(ball.getIsWicket())) {
                wickets++;
            }
            if (isLegal) {
                legalBalls++;
            }
        }

        List<Map<String, Object>> topBatters = batterStats.values().stream()
                .sorted(Comparator.comparingInt((BatterStats b) -> b.runs).reversed())
                .limit(10)
                .map(b -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("name", b.name);
                    m.put("runs", b.runs);
                    m.put("balls", b.balls);
                    m.put("strike_rate", b.balls == 0 ? 0.0 : round2(b.runs * 100.0 / b.balls));
                    m.put("fours", b.fours);
                    m.put("sixes", b.sixes);
                    return m;
                })
                .toList();

        List<Map<String, Object>> topBowlers = bowlerStats.values().stream()
                .sorted(Comparator.comparingInt((BowlerStats b) -> b.wickets).reversed()
                        .thenComparingInt(b -> b.runs))
                .limit(10)
                .map(b -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    m.put("name", b.name);
                    m.put("wickets", b.wickets);
                    m.put("runs_conceded", b.runs);
                    m.put("legal_balls", b.balls);
                    m.put("overs", (b.balls / 6) + "." + (b.balls % 6));
                    m.put("economy", b.balls == 0 ? 0.0 : round2(b.runs * 6.0 / b.balls));
                    return m;
                })
                .toList();

        MatchFacts facts = new MatchFacts();
        facts.matchId = matchId;
        facts.innings = innings;
        facts.totalRuns = totalRuns;
        facts.totalWickets = wickets;
        facts.extras = extras;
        facts.legalBalls = legalBalls;
        facts.overs = (legalBalls / 6) + "." + (legalBalls % 6);
        facts.runRate = legalBalls == 0 ? 0.0 : round2(totalRuns * 6.0 / legalBalls);
        facts.fours = fours;
        facts.sixes = sixes;
        facts.topBatters = topBatters;
        facts.topBowlers = topBowlers;
        return facts;
    }

    private String answerDeterministically(String q, MatchFacts facts) {
        if (facts.legalBalls == 0 && facts.totalRuns == 0) {
            return LlmClient.REFUSAL_MESSAGE;
        }
        if (q.contains("top scorer") || q.contains("highest scorer") || q.contains("most runs") || q.contains("leading scorer")) {
            if (facts.topBatters.isEmpty()) return LlmClient.REFUSAL_MESSAGE;
            Map<String, Object> top = facts.topBatters.get(0);
            return String.format("%s is the top scorer with %s runs off %s balls (SR %s).",
                    top.get("name"), top.get("runs"), top.get("balls"), top.get("strike_rate"));
        }
        if (q.contains("most wicket") || q.contains("top bowler") || q.contains("best bowler") || q.contains("leading wicket")) {
            if (facts.topBowlers.isEmpty()) return LlmClient.REFUSAL_MESSAGE;
            Map<String, Object> top = facts.topBowlers.get(0);
            return String.format("%s leads the bowling with %s wickets for %s runs in %s overs (economy %s).",
                    top.get("name"), top.get("wickets"), top.get("runs_conceded"), top.get("overs"), top.get("economy"));
        }
        if (q.contains("score") || q.contains("total runs") || q.contains("wickets") || q.contains("run rate") || q.contains("overs")) {
            return String.format("Innings %d: %d/%d in %s overs (run rate %.2f, extras %d).",
                    facts.innings, facts.totalRuns, facts.totalWickets, facts.overs, facts.runRate, facts.extras);
        }
        if (q.contains("six") || q.contains("four") || q.contains("boundar")) {
            return String.format("There have been %d fours and %d sixes in innings %d.",
                    facts.fours, facts.sixes, facts.innings);
        }
        return LlmClient.REFUSAL_MESSAGE;
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private static class MatchFacts {
        String matchId;
        int innings;
        int totalRuns;
        int totalWickets;
        int extras;
        int legalBalls;
        String overs;
        double runRate;
        int fours;
        int sixes;
        List<Map<String, Object>> topBatters = List.of();
        List<Map<String, Object>> topBowlers = List.of();

        Map<String, Object> toMap() {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("match_id", matchId);
            map.put("innings", innings);
            map.put("total_runs", totalRuns);
            map.put("total_wickets", totalWickets);
            map.put("extras", extras);
            map.put("legal_balls", legalBalls);
            map.put("overs", overs);
            map.put("run_rate", runRate);
            map.put("fours", fours);
            map.put("sixes", sixes);
            map.put("batters", topBatters);
            map.put("bowlers", topBowlers);
            return map;
        }
    }

    private static class BatterStats {
        final String name;
        int runs = 0;
        int balls = 0;
        int fours = 0;
        int sixes = 0;

        BatterStats(String name) {
            this.name = name;
        }
    }

    private static class BowlerStats {
        final String name;
        int runs = 0;
        int balls = 0;
        int wickets = 0;

        BowlerStats(String name) {
            this.name = name;
        }
    }
}
