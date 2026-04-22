package edu.tcu.cs.projectpulse.eval;

import edu.tcu.cs.projectpulse.system.Result;
import edu.tcu.cs.projectpulse.user.User;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/evaluations")
public class PeerEvaluationController {

    private final PeerEvaluationService service;

    public PeerEvaluationController(PeerEvaluationService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public Result submit(@AuthenticationPrincipal User u, @Valid @RequestBody PeerEvaluationDto dto) {
        return Result.ok("submitted", PeerEvaluationDto.from(service.submit(u, dto)));
    }

    @GetMapping("/me/{week}")
    @PreAuthorize("hasRole('STUDENT')")
    public Result myEvalsForWeek(@AuthenticationPrincipal User u, @PathVariable int week) {
        return Result.ok("found", service.findByEvaluator(u.getId(), week).stream()
                .map(PeerEvaluationDto::from).toList());
    }

    // UC-29 / BR-5: evaluator identity and private comments are stripped for the student.
    @GetMapping("/received/me")
    @PreAuthorize("hasRole('STUDENT')")
    public Result myReceived(@AuthenticationPrincipal User u,
                             @RequestParam(required = false) Integer week) {
        return Result.ok("found", service.findReceived(u.getId(), week).stream()
                .map(PeerEvaluationDto::fromAnonymized).toList());
    }

    @GetMapping("/received/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public Result received(@PathVariable Long userId,
                           @RequestParam(required = false) Integer week) {
        return Result.ok("found", service.findReceived(userId, week).stream()
                .map(PeerEvaluationDto::from).toList());
    }

    @GetMapping("/team/{teamId}")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public Result forTeam(@PathVariable Long teamId, @RequestParam(required = false) Integer week) {
        return Result.ok("found", service.findForTeam(teamId, week).stream()
                .map(PeerEvaluationDto::from).toList());
    }

    @GetMapping("/{id}")
    public Result get(@PathVariable Long id) {
        return Result.ok("found", PeerEvaluationDto.from(service.findById(id)));
    }
}
