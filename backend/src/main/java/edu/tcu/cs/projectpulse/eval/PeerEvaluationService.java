package edu.tcu.cs.projectpulse.eval;

import edu.tcu.cs.projectpulse.rubric.Criterion;
import edu.tcu.cs.projectpulse.rubric.Rubric;
import edu.tcu.cs.projectpulse.section.Section;
import edu.tcu.cs.projectpulse.system.exception.BusinessRuleException;
import edu.tcu.cs.projectpulse.system.exception.ObjectNotFoundException;
import edu.tcu.cs.projectpulse.team.Team;
import edu.tcu.cs.projectpulse.user.User;
import edu.tcu.cs.projectpulse.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
public class PeerEvaluationService {

    private final PeerEvaluationRepository repo;
    private final UserRepository users;

    public PeerEvaluationService(PeerEvaluationRepository repo, UserRepository users) {
        this.repo = repo;
        this.users = users;
    }

    public PeerEvaluation submit(User evaluator, PeerEvaluationDto dto) {
        Team team = evaluator.getTeam();
        if (team == null) {
            throw new BusinessRuleException("You must belong to a team before submitting an evaluation");
        }
        Section section = team.getSection();
        // BR-4: A student can only submit a peer evaluation for the previous week.
        if (section.getActiveWeek() == null) {
            throw new BusinessRuleException("No active week in your section");
        }
        int previousWeek = section.getActiveWeek() - 1;
        if (dto.weekNumber() != previousWeek) {
            throw new BusinessRuleException(
                "Peer evaluations can only be submitted for the previous week (week " + previousWeek + ")");
        }
        Rubric rubric = section.getRubric();
        if (rubric == null) {
            throw new BusinessRuleException("Section has no rubric configured");
        }

        User evaluatee = users.findById(dto.evaluateeId())
                .orElseThrow(() -> new ObjectNotFoundException("user", dto.evaluateeId()));
        if (evaluatee.getTeam() == null || !evaluatee.getTeam().getId().equals(team.getId())) {
            throw new BusinessRuleException("You may only evaluate members of your own team");
        }

        // BR: validate scores against rubric
        Map<Long, Criterion> byId = rubric.getCriteria().stream()
                .collect(Collectors.toMap(Criterion::getId, c -> c));
        if (dto.scores().size() != byId.size()) {
            throw new BusinessRuleException("Must provide a score for every rubric criterion");
        }

        PeerEvaluation eval = repo.findByEvaluatorIdAndEvaluateeIdAndWeekNumber(
                evaluator.getId(), evaluatee.getId(), dto.weekNumber()).orElseGet(PeerEvaluation::new);
        eval.setEvaluator(evaluator);
        eval.setEvaluatee(evaluatee);
        eval.setTeam(team);
        eval.setWeekNumber(dto.weekNumber());
        eval.setPublicComments(dto.publicComments());
        eval.setPrivateComments(dto.privateComments());
        eval.setSubmittedAt(Instant.now());
        eval.getScores().clear();

        for (PeerEvaluationDto.ScoreDto sd : dto.scores()) {
            Criterion c = byId.get(sd.criterionId());
            if (c == null) {
                throw new BusinessRuleException("Criterion " + sd.criterionId() + " is not in the section's rubric");
            }
            if (sd.score() < 0 || sd.score() > c.getMaxScore()) {
                throw new BusinessRuleException("Score for " + c.getName()
                        + " must be between 0 and " + c.getMaxScore());
            }
            // UC-28: Scores MUST be integers.
            if (sd.score() != Math.floor(sd.score())) {
                throw new BusinessRuleException("Score for " + c.getName() + " must be an integer");
            }
            PeerEvaluationScore score = new PeerEvaluationScore();
            score.setCriterion(c);
            score.setScore(sd.score());
            eval.addScore(score);
        }
        return repo.save(eval);
    }

    public List<PeerEvaluation> findByEvaluator(Long evaluatorId, int weekNumber) {
        return repo.findByEvaluatorIdAndWeekNumber(evaluatorId, weekNumber);
    }

    public List<PeerEvaluation> findReceived(Long evaluateeId) {
        return repo.findByEvaluateeId(evaluateeId);
    }

    public List<PeerEvaluation> findReceived(Long evaluateeId, Integer week) {
        return week == null
                ? repo.findByEvaluateeId(evaluateeId)
                : repo.findByEvaluateeIdAndWeekNumber(evaluateeId, week);
    }

    public List<PeerEvaluation> findForTeam(Long teamId, Integer week) {
        return week == null ? repo.findByTeamId(teamId) : repo.findByTeamIdAndWeekNumber(teamId, week);
    }

    public PeerEvaluation findById(Long id) {
        return repo.findById(id).orElseThrow(() -> new ObjectNotFoundException("evaluation", id));
    }
}
