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
import java.util.stream.Collectors;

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

    /**
     * UC-32: WAR summary for a team.
     * Optional week filter; when provided, flags members who did not submit a WAR that week.
     * Sorted by last name ascending per UC-32 spec.
     */
    public List<Map<String, Object>> teamWarSummary(Long teamId, Integer week) {
        Team t = teams.findById(teamId).orElseThrow();
        List<WeeklyActivityReport> warList = (week == null)
                ? wars.findByTeamIdOrderByWeekNumberDescSubmittedAtDesc(teamId)
                : wars.findByTeamIdAndWeekNumber(teamId, week);

        Map<Long, List<WeeklyActivityReport>> byAuthor = new HashMap<>();
        for (WeeklyActivityReport w : warList) {
            byAuthor.computeIfAbsent(w.getAuthor().getId(), k -> new ArrayList<>()).add(w);
        }

        // UC-32: members who did not submit a WAR for the requested week
        Set<Long> submittedAuthorIds = byAuthor.keySet();

        // Sort members by last name ascending (UC-32 sorting requirement)
        List<User> sortedMembers = t.getMembers().stream()
                .sorted(Comparator.comparing(u -> u.getLastName() == null ? "" : u.getLastName()))
                .toList();

        List<Map<String, Object>> rows = new ArrayList<>();
        for (User m : sortedMembers) {
            List<WeeklyActivityReport> list = byAuthor.getOrDefault(m.getId(), List.of());
            double totalHours = list.stream()
                    .mapToDouble(w -> w.getHoursSpent() == null ? 0 : w.getHoursSpent()).sum();
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("userId", m.getId());
            row.put("name", m.getFullName());
            row.put("warsSubmitted", list.size());
            row.put("totalHours", totalHours);
            // UC-32: flag students who did NOT turn in their WAR for that week
            row.put("didNotSubmitWar", week != null && !submittedAuthorIds.contains(m.getId()));
            rows.add(row);
        }
        return rows;
    }

    /** UC-31 (team-level): peer eval summary for a team. */
    public List<Map<String, Object>> teamPeerEvalSummary(Long teamId, Integer week) {
        Team t = teams.findById(teamId).orElseThrow();
        List<PeerEvaluation> all = (week == null
                ? evals.findByTeamId(teamId)
                : evals.findByTeamIdAndWeekNumber(teamId, week));
        return buildEvalSummaryRows(t.getMembers(), all, null);
    }

    /**
     * UC-34: per-student WAR detail for instructor.
     * Optional startWeek/endWeek range filter; results sorted chronologically per UC-34 spec.
     */
    public List<Map<String, Object>> userWarDetail(Long userId, Integer startWeek, Integer endWeek) {
        return wars.findByAuthorIdOrderByWeekNumberDesc(userId).stream()
                .filter(w -> (startWeek == null || w.getWeekNumber() >= startWeek)
                          && (endWeek == null   || w.getWeekNumber() <= endWeek))
                .sorted(Comparator.comparingInt(WeeklyActivityReport::getWeekNumber)) // UC-34: chronological
                .map(w -> {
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

    /**
     * UC-33: per-student peer eval report aggregated by week.
     * Optional startWeek/endWeek range; sorted chronologically per UC-33 spec.
     * Grade algorithm matches UC-31: average of per-evaluator totals.
     */
    public List<Map<String, Object>> userEvalReport(Long userId, Integer startWeek, Integer endWeek) {
        List<PeerEvaluation> received = evals.findByEvaluateeId(userId).stream()
                .filter(e -> (startWeek == null || e.getWeekNumber() >= startWeek)
                          && (endWeek == null   || e.getWeekNumber() <= endWeek))
                .sorted(Comparator.comparingInt(PeerEvaluation::getWeekNumber)) // UC-33: chronological
                .toList();

        // Group by week, preserving insertion order (already sorted)
        Map<Integer, List<PeerEvaluation>> byWeek = new LinkedHashMap<>();
        for (PeerEvaluation e : received) {
            byWeek.computeIfAbsent(e.getWeekNumber(), k -> new ArrayList<>()).add(e);
        }

        List<Map<String, Object>> rows = new ArrayList<>();
        for (Map.Entry<Integer, List<PeerEvaluation>> entry : byWeek.entrySet()) {
            List<PeerEvaluation> weekEvals = entry.getValue();

            double maxScore = computeMaxScore(weekEvals);
            double grade = computeGrade(weekEvals);

            // UC-33 columns: Week, Grade, Commented by, Public comments, Private comments
            List<Map<String, Object>> comments = weekEvals.stream().map(e -> {
                Map<String, Object> c = new LinkedHashMap<>();
                c.put("commentedBy", e.getEvaluator().getFullName());
                c.put("publicComments", e.getPublicComments());
                c.put("privateComments", e.getPrivateComments());
                return c;
            }).toList();

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("weekNumber", entry.getKey());
            row.put("grade", formatGrade(grade, maxScore));
            row.put("gradeNumeric", grade);
            row.put("maxScore", maxScore);
            row.put("comments", comments);
            rows.add(row);
        }
        return rows;
    }

    /** UC-31 (section-level): peer eval summary across all teams in a section. */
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

    /**
     * Builds per-student rows for a peer eval summary report (UC-31).
     *
     * Grade algorithm (UC-31):
     *   For each evaluator's submission, sum all criterion scores → total per evaluator.
     *   Grade = average of those per-evaluator totals.
     *   Example: Tim gives 58, Lily gives 50 → grade = (58+50)/2 = 54.
     *
     * Columns returned: name, teamName (if section report), evaluationsReceived, grade ("54/60"),
     *   gradeNumeric, maxScore, didNotSubmitEval, comments [{commentedBy, publicComments, privateComments}].
     *
     * Sorted by last name ascending (UC-31 sort requirement).
     */
    private List<Map<String, Object>> buildEvalSummaryRows(
            Set<User> members, List<PeerEvaluation> evalList, String teamName) {

        // Index evaluations by evaluatee
        Map<Long, List<PeerEvaluation>> byEvaluatee = new HashMap<>();
        for (PeerEvaluation e : evalList) {
            byEvaluatee.computeIfAbsent(e.getEvaluatee().getId(), k -> new ArrayList<>()).add(e);
        }

        // UC-31: track who submitted as evaluator so we can flag those who did not
        Set<Long> submittedEvaluatorIds = evalList.stream()
                .map(e -> e.getEvaluator().getId())
                .collect(Collectors.toSet());

        // Sort members by last name ascending (UC-31 sort requirement)
        List<User> sortedMembers = members.stream()
                .sorted(Comparator.comparing(u -> u.getLastName() == null ? "" : u.getLastName()))
                .toList();

        List<Map<String, Object>> rows = new ArrayList<>();
        for (User m : sortedMembers) {
            List<PeerEvaluation> received = byEvaluatee.getOrDefault(m.getId(), List.of());

            double maxScore = computeMaxScore(received);
            double grade = computeGrade(received);

            // UC-31 columns: Commented by, Public comments, Private comments
            List<Map<String, Object>> comments = received.stream().map(e -> {
                Map<String, Object> c = new LinkedHashMap<>();
                c.put("commentedBy", e.getEvaluator().getFullName());
                c.put("publicComments", e.getPublicComments());
                c.put("privateComments", e.getPrivateComments());
                return c;
            }).toList();

            Map<String, Object> row = new LinkedHashMap<>();
            row.put("userId", m.getId());
            row.put("name", m.getFullName());
            if (teamName != null) row.put("teamName", teamName);
            row.put("evaluationsReceived", received.size());
            row.put("grade", formatGrade(grade, maxScore));
            row.put("gradeNumeric", grade);
            row.put("maxScore", maxScore);
            // UC-31/32: flag students who did NOT turn in their peer eval (as evaluators) for that week
            row.put("didNotSubmitEval", !submittedEvaluatorIds.contains(m.getId()));
            row.put("comments", comments);
            rows.add(row);
        }
        return rows;
    }

    /**
     * UC-31 grade algorithm: average of per-evaluator criterion score totals.
     */
    private double computeGrade(List<PeerEvaluation> received) {
        if (received.isEmpty()) return 0;
        double sumOfTotals = received.stream()
                .mapToDouble(e -> e.getScores().stream().mapToDouble(PeerEvaluationScore::getScore).sum())
                .sum();
        return sumOfTotals / received.size();
    }

    /** Max possible score per rubric (sum of maxScore across all criteria). */
    private double computeMaxScore(List<PeerEvaluation> received) {
        if (received.isEmpty()) return 0;
        return received.stream()
                .mapToDouble(e -> e.getScores().stream()
                        .mapToDouble(s -> s.getCriterion().getMaxScore()).sum())
                .average()
                .orElse(0);
    }

    /** Formats a grade as "54/60" (whole numbers) or "54.0/60.0" (decimals). */
    private static String formatGrade(double grade, double maxScore) {
        if (maxScore == 0) return "N/A";
        String g = (grade == Math.floor(grade)) ? String.valueOf((int) grade)
                                                 : String.format("%.1f", grade);
        String m = (maxScore == Math.floor(maxScore)) ? String.valueOf((int) maxScore)
                                                      : String.format("%.1f", maxScore);
        return g + "/" + m;
    }
}
