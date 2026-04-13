package edu.tcu.cs.projectpulse.war;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WarRepository extends JpaRepository<WeeklyActivityReport, Long> {
    Optional<WeeklyActivityReport> findByAuthorIdAndWeekNumber(Long authorId, int weekNumber);
    List<WeeklyActivityReport> findByTeamIdAndWeekNumber(Long teamId, int weekNumber);
    List<WeeklyActivityReport> findByAuthorIdOrderByWeekNumberDesc(Long authorId);
    List<WeeklyActivityReport> findByTeamIdOrderByWeekNumberDescSubmittedAtDesc(Long teamId);
    void deleteByTeamId(Long teamId);
    void deleteByAuthorId(Long authorId);
}
