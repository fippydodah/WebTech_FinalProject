package edu.tcu.cs.projectpulse.war;

import edu.tcu.cs.projectpulse.system.Result;
import edu.tcu.cs.projectpulse.user.User;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/wars")
public class WarController {

    private final WarService service;

    public WarController(WarService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public Result submit(@AuthenticationPrincipal User u, @Valid @RequestBody WarDto dto) {
        return Result.ok("submitted", WarDto.from(service.submit(u, dto)));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('STUDENT')")
    public Result mine(@AuthenticationPrincipal User u) {
        return Result.ok("found", service.findMine(u.getId()).stream().map(WarDto::from).toList());
    }

    @GetMapping("/team/{teamId}")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR','STUDENT')")
    public Result forTeam(@PathVariable Long teamId,
                          @RequestParam(required = false) Integer week) {
        var wars = (week == null
                ? service.findForTeam(teamId)
                : service.findForTeamWeek(teamId, week));
        return Result.ok("found", wars.stream().map(WarDto::from).toList());
    }

    @GetMapping("/{id}")
    public Result get(@PathVariable Long id) {
        return Result.ok("found", WarDto.from(service.findById(id)));
    }
}
