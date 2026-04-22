package edu.tcu.cs.projectpulse.section;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ActiveWeekRepository extends JpaRepository<ActiveWeek, Long> {
    List<ActiveWeek> findBySectionIdOrderByWeekNumberAsc(Long sectionId);
    Optional<ActiveWeek> findBySectionIdAndWeekNumber(Long sectionId, int weekNumber);
    boolean existsBySectionId(Long sectionId);

    /**
     * Bulk-delete all weeks for a section in a single SQL statement, avoiding
     * the N+1 select-then-delete that Spring Data's derived deleteBy produces.
     */
    @Modifying
    @Query("DELETE FROM ActiveWeek w WHERE w.section.id = :sectionId")
    void deleteAllBySectionId(@Param("sectionId") Long sectionId);
}
