package edu.tcu.cs.projectpulse.rubric;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record RubricDto(
        Long id,
        @NotBlank String name,
        @NotEmpty @Valid List<CriterionDto> criteria
) {
    public record CriterionDto(
            Long id,
            @NotBlank String name,
            String description,
            @Positive double maxScore
    ) {}

    public static RubricDto from(Rubric r) {
        return new RubricDto(
                r.getId(),
                r.getName(),
                r.getCriteria().stream()
                        .map(c -> new CriterionDto(c.getId(), c.getName(), c.getDescription(), c.getMaxScore()))
                        .toList()
        );
    }
}
