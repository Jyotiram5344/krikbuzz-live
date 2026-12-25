package com.krikbuzz;

import com.krikbuzz.prediction.PredictionService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PredictionScoringTest {

    @Test
    void testBucketIndexCalculation() {
        assertEquals(0, PredictionService.getRunsBucketIndex(0));
        assertEquals(0, PredictionService.getRunsBucketIndex(5));
        assertEquals(1, PredictionService.getRunsBucketIndex(6));
        assertEquals(1, PredictionService.getRunsBucketIndex(10));
        assertEquals(2, PredictionService.getRunsBucketIndex(11));
        assertEquals(2, PredictionService.getRunsBucketIndex(20));
    }

    @Test
    void testBucketValidation() {
        assertTrue(PredictionService.isValidBucket("0-5"));
        assertTrue(PredictionService.isValidBucket("6-10"));
        assertTrue(PredictionService.isValidBucket("11+"));
        assertFalse(PredictionService.isValidBucket("0-4"));
        assertFalse(PredictionService.isValidBucket(""));
        assertFalse(PredictionService.isValidBucket(null));
    }

    @Test
    void testExactPredictionScoring() {
        assertEquals(10, PredictionService.calculatePoints(
                PredictionService.getBucketIndex("0-5"),
                PredictionService.getRunsBucketIndex(3)));
    }

    @Test
    void testOffByOneBucketScoring() {
        assertEquals(3, PredictionService.calculatePoints(
                PredictionService.getBucketIndex("0-5"),
                PredictionService.getRunsBucketIndex(7)));
    }

    @Test
    void testCompleteMissScoring() {
        assertEquals(0, PredictionService.calculatePoints(
                PredictionService.getBucketIndex("0-5"),
                PredictionService.getRunsBucketIndex(15)));
    }

    @Test
    void testAllBucketCombinations() {
        int[][] expectedPoints = {
            {10, 3, 0},
            {3, 10, 3},
            {0, 3, 10}
        };

        for (int pred = 0; pred < 3; pred++) {
            for (int actual = 0; actual < 3; actual++) {
                assertEquals(expectedPoints[pred][actual],
                        PredictionService.calculatePoints(pred, actual),
                        String.format("Prediction %d, Actual %d failed", pred, actual));
            }
        }
    }
}
