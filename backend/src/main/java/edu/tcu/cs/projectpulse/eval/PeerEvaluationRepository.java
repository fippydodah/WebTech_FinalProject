package edu.tcu.cs.projectpulse.eval;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PeerEvaluationRepository extends JpaRepository<PeerEvaluation, Long> {
    Optional<PeerEvaluation> findByEvaluatorIdAndEvaluateeIdAndWeekNumber(Long evaluatorId, Long evaluateeId, int weekNumber);
    List<PeerEvaluation> findByEvaluatorIdAndWeekNumber(Long evaluatorId, int weekNumber);
    List<PeerEvaluation> findByEvaluateeId(Long evaluateeId);
    List<PeerEvaluation> findByEvaluateeIdAndWeekNumber(Long evaluateeId, int weekNumber);
    List<PeerEvaluation> findByTeamIdAndWeekNumber(Long teamId, int weekNumber);
    List<PeerEvaluation> findByTeamId(Long teamId);
    List<PeerEvaluation> findByTeamSectionId(Long sectionId);
    List<PeerEvaluation> findByTeamSectionIdAndWeekNumber(Long sectionId, int weekNumber);
    void deleteByTeamId(Long teamId);
    void deleteByEvaluatorId(Long evaluatorId);
    void deleteByEvaluateeId(Long evaluateeId);
}
