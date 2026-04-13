package edu.tcu.cs.projectpulse.eval;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.Instant;
import java.util.List;

public record PeerEvaluationDto(
        Long id,
        Long evaluatorId,
        String evaluatorName,
        @NotNull Long evaluateeId,
        String evaluateeName,
        Long teamId,
        @NotNull Integer weekNumber,
        String comments,
        @NotEmpty @Valid List<ScoreDto> scores,
        Instant submittedAt
) {
    public record ScoreDto(
            @NotNull Long criterionId,
            String criterionName,
            @PositiveOrZero double score
    ) {}

    public static PeerEvaluationDto from(PeerEvaluation e) {
        return new PeerEvaluationDto(
                e.getId(),
                e.getEvaluator().getId(),
                e.getEvaluator().getFullName(),
                e.getEvaluatee().getId(),
                e.getEvaluatee().getFullName(),
                e.getTeam().getId(),
                e.getWeekNumber(),
                e.getComments(),
                e.getScores().stream()
                        .map(s -> new ScoreDto(s.getCriterion().getId(), s.getCriterion().getName(), s.getScore()))
                        .toList(),
                e.getSubmittedAt()
        );
    }
}
