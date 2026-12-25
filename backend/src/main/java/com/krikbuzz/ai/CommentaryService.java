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
            StringBuilder ballDesc = new StringBuilder();
            ballDesc.append("Over ").append(ball.getOverNumber()).append(".").append(ball.getBallInOver())
                    .append(": ").append(ball.getBowler()).append(" to ").append(ball.getBatter()).append(" — ");

            if ("WIDE".equals(ball.getExtraType())) {
                ballDesc.append("Wide ball, 1 extra run.");
            } else if ("NO_BALL".equals(ball.getExtraType())) {
                ballDesc.append("No ball, 1 extra run.");
            } else if (Boolean.TRUE.equals(ball.getIsWicket())) {
                ballDesc.append("WICKET! ").append(ball.getBatter()).append(" is out");
                if (ball.getDismissalType() != null) {
                    ballDesc.append(" (").append(ball.getDismissalType()).append(")");
                }
                ballDesc.append(".");
            } else {
                int runs = ball.getRunsOffBat() != null ? ball.getRunsOffBat() : 0;
                if (runs == 0) {
                    ballDesc.append("Dot ball.");
                } else if (runs == 4) {
                    ballDesc.append("FOUR runs!");
                } else if (runs == 6) {
                    ballDesc.append("SIX runs!");
                } else {
                    ballDesc.append(runs).append(runs == 1 ? " run." : " runs.");
                }
            }

            String commentary = llmClient.generateCommentary(ballDesc.toString(), "");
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
}
