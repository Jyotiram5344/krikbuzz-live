package com.krikbuzz.prediction;

import com.krikbuzz.model.Ball;
import com.krikbuzz.model.Prediction;
import com.krikbuzz.repository.BallRepository;
import com.krikbuzz.repository.PredictionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
public class PredictionService {

    private static final Set<String> VALID_BUCKETS = Set.of("0-5", "6-10", "11+");

    private final PredictionRepository predictionRepository;
    private final BallRepository ballRepository;

    public PredictionService(PredictionRepository predictionRepository, BallRepository ballRepository) {
        this.predictionRepository = predictionRepository;
        this.ballRepository = ballRepository;
    }

    public static boolean isValidBucket(String bucket) {
        return bucket != null && VALID_BUCKETS.contains(bucket);
    }

    public Prediction createPrediction(String matchId, UUID userId, Integer innings, Integer overNumber, String bucket)
            throws ConflictException {
        if (!isValidBucket(bucket)) {
            throw new IllegalArgumentException("Bucket must be one of: 0-5, 6-10, 11+");
        }

        // Lock when the over has already started (or already finished)
        List<Ball> ballsInOver = ballRepository.findBallsInOver(matchId, innings, overNumber);
        if (!ballsInOver.isEmpty()) {
            throw new ConflictException("Over already started - predictions locked");
        }

        Long legalBalls = ballRepository.countLegalBallsInInnings(matchId, innings);
        int currentOver = (int) ((legalBalls != null ? legalBalls : 0L) / 6);
        if (overNumber < currentOver) {
            throw new ConflictException("Over already completed - predictions locked");
        }

        // Prevent double predictions for the same over by the same user
        Optional<Prediction> existing = predictionRepository.findPrediction(matchId, userId, innings, overNumber);
        if (existing.isPresent()) {
            throw new ConflictException("Prediction already exists for this over");
        }

        Prediction prediction = new Prediction(matchId, userId, innings, overNumber, bucket);
        return predictionRepository.save(prediction);
    }

    public int scoreOverPredictions(String matchId, Integer innings, Integer overNumber) {
        List<Ball> ballsInOver = ballRepository.findBallsInOver(matchId, innings, overNumber);
        if (ballsInOver.isEmpty()) {
            return 0;
        }

        int totalRuns = 0;
        for (Ball ball : ballsInOver) {
            totalRuns += ball.getRunsOffBat() + ball.getExtras();
        }

        int actualBucketIndex = getRunsBucketIndex(totalRuns);
        List<Prediction> predictions = predictionRepository.findPredictionsForOver(matchId, innings, overNumber);

        int scored = 0;
        for (Prediction prediction : predictions) {
            if (prediction.getPointsAwarded() != null) {
                continue;
            }
            int predictionBucketIndex = getBucketIndex(prediction.getBucket());
            int points = calculatePoints(predictionBucketIndex, actualBucketIndex);
            prediction.setPointsAwarded(points);
            predictionRepository.save(prediction);
            scored++;
        }
        return scored;
    }

    public List<PredictionRepository.LeaderboardEntry> getLeaderboard(String matchId) {
        return predictionRepository.findLeaderboard(matchId);
    }

    public static int calculatePoints(int predictionBucketIndex, int actualBucketIndex) {
        if (predictionBucketIndex < 0 || actualBucketIndex < 0) {
            return 0;
        }
        int diff = Math.abs(predictionBucketIndex - actualBucketIndex);
        if (diff == 0) {
            return 10;
        } else if (diff == 1) {
            return 3;
        }
        return 0;
    }

    public static int getRunsBucketIndex(int runs) {
        if (runs <= 5) {
            return 0; // 0-5
        } else if (runs <= 10) {
            return 1; // 6-10
        } else {
            return 2; // 11+
        }
    }

    public static int getBucketIndex(String bucket) {
        if (bucket == null) {
            return -1;
        }
        return switch (bucket) {
            case "0-5" -> 0;
            case "6-10" -> 1;
            case "11+" -> 2;
            default -> -1;
        };
    }

    public static class ConflictException extends Exception {
        public ConflictException(String message) {
            super(message);
        }
    }
}
