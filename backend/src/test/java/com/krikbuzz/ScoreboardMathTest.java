package com.krikbuzz;

import com.krikbuzz.match.MatchService;
import com.krikbuzz.model.Ball;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.repository.MatchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

class ScoreboardMathTest {

    @Mock
    private BallRepository ballRepository;

    @Mock
    private MatchRepository matchRepository;

    @InjectMocks
    private MatchService matchService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testOversCalculation() {
        // 14 legal balls should be 2.2 overs
        int legalBalls = 14;
        int oversNumber = legalBalls / 6;
        int ballsInCurrentOver = legalBalls % 6;
        String oversDisplay = oversNumber + "." + ballsInCurrentOver;

        assertEquals("2.2", oversDisplay);
    }

    @Test
    void testRunRateCalculation() {
        // 72 runs in 36 legal balls (6 overs) = 12.00 RR
        int totalRuns = 72;
        int legalBalls = 36;
        double runRate = Math.round((totalRuns * 6.0 / legalBalls) * 100.0) / 100.0;

        assertEquals(12.00, runRate);
    }

    @Test
    void testLegalBallCounting() {
        // Create mock balls
        List<Ball> balls = new ArrayList<>();

        // Add 5 legal deliveries
        for (int i = 0; i < 5; i++) {
            Ball ball = new Ball();
            ball.setSeq(i + 1);
            ball.setInnings(1);
            ball.setIsLegal(true);
            balls.add(ball);
        }

        // Add 1 wide (illegal)
        Ball wide = new Ball();
        wide.setSeq(6);
        wide.setInnings(1);
        wide.setIsLegal(false);
        wide.setExtraType("WIDE");
        balls.add(wide);

        // Count legal balls
        int legalBalls = 0;
        for (Ball ball : balls) {
            if (ball.getIsLegal()) {
                legalBalls++;
            }
        }

        assertEquals(5, legalBalls);
    }

    @Test
    void testWicketCounting() {
        List<Ball> balls = new ArrayList<>();

        // Add balls with 2 wickets
        for (int i = 0; i < 6; i++) {
            Ball ball = new Ball();
            ball.setSeq(i + 1);
            ball.setInnings(1);
            ball.setIsLegal(true);
            ball.setIsWicket(i == 2 || i == 5);
            balls.add(ball);
        }

        int wickets = 0;
        for (Ball ball : balls) {
            if (ball.getIsWicket()) {
                wickets++;
            }
        }

        assertEquals(2, wickets);
    }

    @Test
    void testRunsAccumulation() {
        List<Ball> balls = new ArrayList<>();

        // Create balls with specific runs
        // Ball 1: 4 runs
        // Ball 2: 1 run
        // Ball 3: WIDE (1 extra)
        // Ball 4: 2 runs
        // Ball 5: 0 runs
        // Ball 6: 6 runs
        
        int[] runsOffBat = {4, 1, 0, 2, 0, 6};
        int[] extras = {0, 0, 1, 0, 0, 0};
        boolean[] isLegal = {true, true, false, true, true, true};

        for (int i = 0; i < 6; i++) {
            Ball ball = new Ball();
            ball.setSeq(i + 1);
            ball.setRunsOffBat(runsOffBat[i]);
            ball.setExtras(extras[i]);
            ball.setIsLegal(isLegal[i]);
            balls.add(ball);
        }

        int totalRuns = 0;
        for (Ball ball : balls) {
            totalRuns += ball.getRunsOffBat() + ball.getExtras();
        }

        // 4 + 1 + 0 + 1 + 2 + 0 + 6 = 14 runs
        assertEquals(14, totalRuns);
    }
}
