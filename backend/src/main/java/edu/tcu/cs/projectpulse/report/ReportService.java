package edu.tcu.cs.projectpulse.report;

import edu.tcu.cs.projectpulse.eval.PeerEvaluation;
import edu.tcu.cs.projectpulse.eval.PeerEvaluationRepository;
import edu.tcu.cs.projectpulse.eval.PeerEvaluationScore;
import edu.tcu.cs.projectpulse.team.Team;
import edu.tcu.cs.projectpulse.team.TeamRepository;
import edu.tcu.cs.projectpulse.user.User;
import edu.tcu.cs.projectpulse.war.WarRepository;
import edu.tcu.cs.projectpulse.war.WeeklyActivityReport;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private final WarRepository wars;
    private final PeerEvaluationRepository evals;
    private final TeamRepository teams;

    public ReportService(WarRepository wars, PeerEvaluationRepository evals, TeamRepository teams) {
        this.wars = wars;
        this.evals = evals;
        this.teams = teams;
    }

    public List<Map<String, Object>> teamWarSummary(Long teamId) {
        Team t = teams.findById(teamId).orElseThrow();
        Map<Long, List<WeeklyActivityReport>> byAuthor = new HashMap<>();
        for (WeeklyActivityReport w : wars.findByTeamIdOrderByWeekNumberDescSubmittedAtDesc(teamId)) {
            byAuthor.computeIfAbsent(w.getAuthor().getId(), k -> new ArrayList<>()).add(w);
        }
        List<Map<String, Object>> rows = new ArrayList<>();
        for (User m : t.getMembers()) {
            List<WeeklyActivityReport> list = byAuthor.getOrDefault(m.getId(), List.of());
            double totalHours = list.stream()
                    .mapToDouble(w -> w.getHoursSpent() == null ? 0 : w.getHoursSpent()).sum();
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("userId", m.getId());
            row.put("name", m.getFullName());
            row.put("warsSubmitted", list.size());
            row.put("totalHours", totalHours);
            rows.add(row);
        }
        return rows;
    }

    public List<Map<String, Object>> teamPeerEvalSummary(Long teamId, Integer week) {
        Team t = teams.findById(teamId).orElseThrow();
        List<PeerEvaluation> all = (week == null
                ? evals.findByTeamId(teamId)
                : evals.findByTeamIdAndWeekNumber(teamId, week));
        return buildEvalSummaryRows(t.getMembers(), all, null);
    }

    /** UC-34: per-student WAR detail for instructor/admin */
    public List<Map<String, Object>> userWarDetail(Long userId) {
        return wars.findByAuthorIdOrderByWeekNumberDesc(userId).stream().map(w -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", w.getId());
            row.put("weekNumber", w.getWeekNumber());
            row.put("accomplishments", w.getAccomplishments());
            row.put("plans", w.getPlans());
            row.put("issues", w.getIssues());
            row.put("hoursSpent", w.getHoursSpent());
            row.put("submittedAt", w.getSubmittedAt());
            return row;
        }).toList();
    }

    /** UC-31: section-wide peer eval summary */
    public List<Map<String, Object>> sectionPeerEvalSummary(Long sectionId, Integer week) {
        List<Team> sectionTeams = teams.findBySectionId(sectionId);
        List<Map<String, Object>> rows = new ArrayList<>();
        for (Team t : sectionTeams) {
            List<PeerEvaluation> all = (week == null
                    ? evals.findByTeamId(t.getId())
                    : evals.findByTeamIdAndWeekNumber(t.getId(), week));
            rows.addAll(buildEvalSummaryRows(t.getMembers(), all, t.getName()));
        }
        return rows;
    }

    private List<Map<String, Object>> buildEvalSummaryRows(
            Set<User> members, List<PeerEvaluation> evalList, String teamName) {
        Map<Long, List<PeerEvaluation>> byEvaluatee = new HashMap<>();
        for (PeerEvaluation e : evalList) {
            byEvaluatee.computeIfAbsent(e.getEvaluatee().getId(), k -> new ArrayList<>()).add(e);
        }
        List<Map<String, Object>> rows = new ArrayList<>();
        for (User m : members) {
            List<PeerEvaluation> received = byEvaluatee.getOrDefault(m.getId(), List.of());
            double total = 0;
            int count = 0;
            for (PeerEvaluation e : received) {
                for (PeerEvaluationScore s : e.getScores()) {
                    total += s.getScore();
                    count++;
                }
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("userId", m.getId());
            row.put("name", m.getFullName());
            if (teamName != null) row.put("teamName", teamName);
            row.put("evaluationsReceived", received.size());
            row.put("averageScore", count == 0 ? 0 : (total / count));
            rows.add(row);
        }
        return rows;
    }
}
