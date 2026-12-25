package com.krikbuzz.ai;

import com.krikbuzz.model.Ball;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.ws.MatchWebSocketHandler;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class CommentaryService {

    private final LlmClient llmClient;
    private final BallRepository ballRepository;
    private final ObjectProvider<MatchWebSocketHandler> webSocketHandlerProvider;

    public CommentaryService(LlmClient llmClient,
                             BallRepository ballRepository,
                             ObjectProvider<MatchWebSocketHandler> webSocketHandlerProvider) {
        this.llmClient = llmClient;
        this.ballRepository = ballRepository;
        this.webSocketHandlerProvider = webSocketHandlerProvider;
    }

    @Async("asyncExecutor")
    public void generateCommentary(Ball ball) {
        try {
            String ballDesc = buildGroundedDescription(ball);
            String commentary = llmClient.generateCommentary(ballDesc, "");
            ball.setCommentary(commentary);
            ballRepository.save(ball);

            MatchWebSocketHandler handler = webSocketHandlerProvider.getIfAvailable();
            if (handler != null) {
                Map<String, Object> msg = new HashMap<>();
                msg.put("type", "commentary");
                msg.put("matchId", ball.getMatchId());
                msg.put("seq", ball.getSeq());
                msg.put("commentary", commentary);
                handler.broadcastMessage(ball.getMatchId(), msg);
            }
        } catch (Exception e) {
            System.err.println("Error generating commentary: " + e.getMessage());
        }
    }

    private String buildGroundedDescription(Ball ball) {
        String overLabel = ball.getOverNumber() + "." + ball.getBallInOver();
        String bowler = ball.getBowler();
        String batter = ball.getBatter();
        int variant = Math.abs(ball.getSeq() != null ? ball.getSeq() : 0) % 3;

        if ("WIDE".equals(ball.getExtraType())) {
            return switch (variant) {
                case 0 -> overLabel + ": " + bowler + " drifts one down leg to " + batter + " — wide called, 1 extra.";
                case 1 -> overLabel + ": Stray line from " + bowler + " to " + batter + ", signaled wide for 1 extra run.";
                default -> overLabel + ": Too wide outside off from " + bowler + "; " + batter + " leaves it for 1 extra.";
            };
        }
        if ("NO_BALL".equals(ball.getExtraType())) {
            return overLabel + ": Overstepped! No ball from " + bowler + " to " + batter + " — 1 extra run.";
        }
        if (Boolean.TRUE.equals(ball.getIsWicket())) {
            String how = ball.getDismissalType() != null ? ball.getDismissalType() : "out";
            return switch (variant) {
                case 0 -> overLabel + ": WICKET! " + bowler + " removes " + batter + " (" + how + ")!";
                case 1 -> overLabel + ": Breakthrough! " + batter + " is dismissed " + how + " off " + bowler + ".";
                default -> overLabel + ": Huge moment! " + bowler + " strikes — " + batter + " departs " + how + ".";
            };
        }

        int runs = ball.getRunsOffBat() != null ? ball.getRunsOffBat() : 0;
        return switch (runs) {
            case 0 -> switch (variant) {
                case 0 -> overLabel + ": Tight delivery from " + bowler + ", " + batter + " defends — dot ball.";
                case 1 -> overLabel + ": Good length by " + bowler + " to " + batter + ", no run.";
                default -> overLabel + ": " + batter + " plays straight back to " + bowler + " for a dot ball.";
            };
            case 4 -> switch (variant) {
                case 0 -> overLabel + ": FOUR! " + batter + " drives " + bowler + " cleanly to the boundary!";
                case 1 -> overLabel + ": Cracking shot! " + batter + " punishes " + bowler + " for 4 runs.";
                default -> overLabel + ": FOUR! Pure timing from " + batter + " off " + bowler + ".";
            };
            case 6 -> switch (variant) {
                case 0 -> overLabel + ": SIX! " + batter + " launches " + bowler + " way over the rope!";
                case 1 -> overLabel + ": Massive hit! " + batter + " clears the boundary off " + bowler + " for 6.";
                default -> overLabel + ": SIX! Clean strike from " + batter + " against " + bowler + "!";
            };
            default -> {
                String unit = runs == 1 ? "run" : "runs";
                yield switch (variant) {
                    case 0 -> overLabel + ": " + batter + " works " + bowler + " into the gap for " + runs + " " + unit + ".";
                    case 1 -> overLabel + ": Quick running by " + batter + " off " + bowler + " — " + runs + " " + unit + ".";
                    default -> overLabel + ": " + bowler + " to " + batter + ", neatly placed for " + runs + " " + unit + ".";
                };
            }
        };
    }
}
