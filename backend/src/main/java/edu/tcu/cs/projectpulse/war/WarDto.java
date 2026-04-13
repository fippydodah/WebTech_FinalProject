package edu.tcu.cs.projectpulse.war;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.Instant;

public record WarDto(
        Long id,
        Long authorId,
        String authorName,
        Long teamId,
        String teamName,
        @NotNull Integer weekNumber,
        @NotBlank String accomplishments,
        String plans,
        String issues,
        @PositiveOrZero Double hoursSpent,
        Instant submittedAt
) {
    public static WarDto from(WeeklyActivityReport w) {
        return new WarDto(
                w.getId(),
                w.getAuthor().getId(),
                w.getAuthor().getFullName(),
                w.getTeam().getId(),
                w.getTeam().getName(),
                w.getWeekNumber(),
                w.getAccomplishments(),
                w.getPlans(),
                w.getIssues(),
                w.getHoursSpent(),
                w.getSubmittedAt()
        );
    }
}
