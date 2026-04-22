package edu.tcu.cs.projectpulse.team;

import edu.tcu.cs.projectpulse.system.Result;
import edu.tcu.cs.projectpulse.user.Role;
import edu.tcu.cs.projectpulse.user.User;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/teams")
public class TeamController {

    private final TeamService service;

    public TeamController(TeamService service) {
        this.service = service;
    }

    @GetMapping
    public Result list(@RequestParam(required = false) Long sectionId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) auth.getPrincipal();

        if (currentUser.getRole() == Role.STUDENT) {
            if (currentUser.getTeam() == null) return Result.ok("found", List.of());
            return Result.ok("found", List.of(TeamDto.from(currentUser.getTeam())));
        }

        var teams = (sectionId == null ? service.findAll() : service.findBySection(sectionId));
        return Result.ok("found", teams.stream().map(TeamDto::from).toList());
    }

    @GetMapping("/{id}")
    public Result get(@PathVariable Long id) {
        return Result.ok("found", TeamDto.from(service.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public Result create(@Valid @RequestBody TeamDto dto) {
        return Result.ok("created", TeamDto.from(service.create(dto)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public Result update(@PathVariable Long id, @Valid @RequestBody TeamDto dto) {
        return Result.ok("updated", TeamDto.from(service.update(id, dto)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public Result delete(@PathVariable Long id) {
        service.delete(id);
        return Result.ok("deleted");
    }

    @PostMapping("/{id}/members/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public Result addMember(@PathVariable Long id, @PathVariable Long userId) {
        return Result.ok("member added", TeamDto.from(service.addMember(id, userId)));
    }

    @DeleteMapping("/{id}/members/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public Result removeMember(@PathVariable Long id, @PathVariable Long userId) {
        return Result.ok("member removed", TeamDto.from(service.removeMember(id, userId)));
    }

    @PostMapping("/{id}/instructors/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result addInstructor(@PathVariable Long id, @PathVariable Long userId) {
        return Result.ok("instructor added", TeamDto.from(service.addInstructor(id, userId)));
    }

    @DeleteMapping("/{id}/instructors/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result removeInstructor(@PathVariable Long id, @PathVariable Long userId) {
        return Result.ok("instructor removed", TeamDto.from(service.removeInstructor(id, userId)));
    }
}
