package edu.tcu.cs.projectpulse.eval;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PeerEvaluationRepository extends JpaRepository<PeerEvaluation, Long> {
    Optional<PeerEvaluation> findByEvaluatorIdAndEvaluateeIdAndWeekNumber(Long evaluatorId, Long evaluateeId, int weekNumber);
    List<PeerEvaluation> findByEvaluatorIdAndWeekNumber(Long evaluatorId, int weekNumber);
    List<PeerEvaluation> findByEvaluateeId(Long evaluateeId);
    List<PeerEvaluation> findByTeamIdAndWeekNumber(Long teamId, int weekNumber);
    List<PeerEvaluation> findByTeamId(Long teamId);
}
