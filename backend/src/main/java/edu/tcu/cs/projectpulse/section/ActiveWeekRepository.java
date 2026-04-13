package edu.tcu.cs.projectpulse.section;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ActiveWeekRepository extends JpaRepository<ActiveWeek, Long> {
    List<ActiveWeek> findBySectionIdOrderByWeekNumberAsc(Long sectionId);
    Optional<ActiveWeek> findBySectionIdAndWeekNumber(Long sectionId, int weekNumber);
}
