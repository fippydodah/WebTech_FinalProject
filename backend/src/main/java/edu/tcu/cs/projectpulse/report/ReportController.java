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

    @GetMapping("/teams/{teamId}/wars")
    public Result wars(@PathVariable Long teamId) {
        return Result.ok("found", service.teamWarSummary(teamId));
    }

    @GetMapping("/teams/{teamId}/evaluations")
    public Result evaluations(@PathVariable Long teamId, @RequestParam(required = false) Integer week) {
        return Result.ok("found", service.teamPeerEvalSummary(teamId, week));
    }
}
