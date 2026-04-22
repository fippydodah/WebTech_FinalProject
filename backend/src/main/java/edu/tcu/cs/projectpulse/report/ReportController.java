package edu.tcu.cs.projectpulse.report;

import edu.tcu.cs.projectpulse.system.Result;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reports")
@PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
public class ReportController {

    private final ReportService service;

    public ReportController(ReportService service) {
        this.service = service;
    }

    /**
     * UC-32: WAR summary for a team.
     * Optional ?week=N filter; when provided, didNotSubmitWar is populated.
     */
    @GetMapping("/teams/{teamId}/wars")
    public Result wars(@PathVariable Long teamId,
                       @RequestParam(required = false) Integer week) {
        return Result.ok("found", service.teamWarSummary(teamId, week));
    }

    /** UC-31 (team-level): peer eval summary for a team. */
    @GetMapping("/teams/{teamId}/evaluations")
    public Result evaluations(@PathVariable Long teamId,
                              @RequestParam(required = false) Integer week) {
        return Result.ok("found", service.teamPeerEvalSummary(teamId, week));
    }

    /**
     * UC-34: WAR detail for a single student.
     * Optional ?startWeek=N&endWeek=N range filter; results are chronological.
     */
    @GetMapping("/users/{userId}/wars")
    public Result userWars(@PathVariable Long userId,
                           @RequestParam(required = false) Integer startWeek,
                           @RequestParam(required = false) Integer endWeek) {
        return Result.ok("found", service.userWarDetail(userId, startWeek, endWeek));
    }

    /**
     * UC-33: peer eval report for a single student aggregated by week.
     * Optional ?startWeek=N&endWeek=N range filter; results are chronological.
     * Grade uses the UC-31 algorithm (average of per-evaluator totals).
     */
    @GetMapping("/users/{userId}/evaluations")
    public Result userEvaluations(@PathVariable Long userId,
                                  @RequestParam(required = false) Integer startWeek,
                                  @RequestParam(required = false) Integer endWeek) {
        return Result.ok("found", service.userEvalReport(userId, startWeek, endWeek));
    }

    /** UC-31 (section-level): peer eval summary across all teams in a section. */
    @GetMapping("/sections/{sectionId}/evaluations")
    public Result sectionEvaluations(@PathVariable Long sectionId,
                                     @RequestParam(required = false) Integer week) {
        return Result.ok("found", service.sectionPeerEvalSummary(sectionId, week));
    }
}
