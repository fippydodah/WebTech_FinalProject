package edu.tcu.cs.projectpulse.section;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record SectionDto(
        Long id,
        @NotBlank String name,
        String description,
        Integer activeWeek,
        @Min(1) int totalWeeks,
        Long rubricId,
        String rubricName
) {
    public static SectionDto from(Section s) {
        return new SectionDto(
                s.getId(),
                s.getName(),
                s.getDescription(),
                s.getActiveWeek(),
                s.getTotalWeeks(),
                s.getRubric() == null ? null : s.getRubric().getId(),
                s.getRubric() == null ? null : s.getRubric().getName()
        );
    }
}
