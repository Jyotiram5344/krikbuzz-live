package com.krikbuzz.prediction;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.krikbuzz.model.Prediction;
import com.krikbuzz.repository.PredictionRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/matches/{matchId}/predictions")
public class PredictionController {

    private final PredictionService predictionService;

    public PredictionController(PredictionService predictionService) {
        this.predictionService = predictionService;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<?> createPrediction(
            @PathVariable String matchId,
            @RequestBody CreatePredictionRequest request) {
        try {
            UUID userId = UUID.fromString((String) SecurityContextHolder
                    .getContext().getAuthentication().getPrincipal());

            Integer over = request.getOverNumber();
            Integer innings = request.getInnings() != null ? request.getInnings() : 1;

            if (over == null || over < 0) {
                return ResponseEntity.badRequest().body(new ErrorResponse("Valid over number is required"));
            }
            if (!PredictionService.isValidBucket(request.getBucket())) {
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Bucket must be one of: 0-5, 6-10, 11+"));
            }

            Prediction prediction = predictionService.createPrediction(
                    matchId,
                    userId,
                    innings,
                    over,
                    request.getBucket()
            );

            return ResponseEntity.status(HttpStatus.CREATED).body(prediction);
        } catch (PredictionService.ConflictException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body(new ErrorResponse(e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse(e.getMessage()));
        }
    }

    @GetMapping("/leaderboard")
    public ResponseEntity<List<PredictionRepository.LeaderboardEntry>> getLeaderboard(@PathVariable String matchId) {
        List<PredictionRepository.LeaderboardEntry> leaderboard = predictionService.getLeaderboard(matchId);
        return ResponseEntity.ok(leaderboard);
    }

    public static class CreatePredictionRequest {
        private Integer innings;
        @JsonAlias("over")
        private Integer overNumber;
        private String bucket;

        public Integer getInnings() {
            return innings;
        }

        public void setInnings(Integer innings) {
            this.innings = innings;
        }

        public Integer getOverNumber() {
            return overNumber;
        }

        public void setOverNumber(Integer overNumber) {
            this.overNumber = overNumber;
        }

        public String getBucket() {
            return bucket;
        }

        public void setBucket(String bucket) {
            this.bucket = bucket;
        }
    }

    public static class ErrorResponse {
        private String message;

        public ErrorResponse(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }
    }
}
