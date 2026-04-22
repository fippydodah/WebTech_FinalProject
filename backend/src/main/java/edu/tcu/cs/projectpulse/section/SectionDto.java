package edu.tcu.cs.projectpulse.section;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record SectionDto(
        Long id,
        @NotBlank String name,
        String description,
        Integer activeWeek,
        @Min(1) int totalWeeks,
        Long rubricId,
        String rubricName,
        @NotNull LocalDate startDate,
        @NotNull LocalDate endDate
) {
    public static SectionDto from(Section s) {
        return new SectionDto(
                s.getId(),
                s.getName(),
                s.getDescription(),
                s.getActiveWeek(),
                s.getTotalWeeks(),
                s.getRubric() == null ? null : s.getRubric().getId(),
                s.getRubric() == null ? null : s.getRubric().getName(),
                s.getStartDate(),
                s.getEndDate()
        );
    }
}
