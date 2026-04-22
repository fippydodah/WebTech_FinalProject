package edu.tcu.cs.projectpulse.section;

import java.time.LocalDate;

public record ActiveWeekDto(
        Long id,
        int weekNumber,
        LocalDate openDate,
        LocalDate closeDate,
        boolean active,
        boolean closed
) {
    public static ActiveWeekDto from(ActiveWeek w) {
        return new ActiveWeekDto(
                w.getId(),
                w.getWeekNumber(),
                w.getOpenDate(),
                w.getCloseDate(),
                w.isActive(),
                w.isClosed()
        );
    }
}
