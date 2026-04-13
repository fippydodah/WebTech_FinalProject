package edu.tcu.cs.projectpulse.user;

import edu.tcu.cs.projectpulse.system.Result;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public Result list(@RequestParam(required = false) Role role,
                       @RequestParam(required = false) String name,
                       @RequestParam(required = false) String email,
                       @RequestParam(required = false) Long sectionId,
                       @RequestParam(required = false) Long teamId) {
        return Result.ok("found", service.search(role, name, email, sectionId, teamId)
                .stream().map(UserDto::from).toList());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public Result get(@PathVariable Long id) {
        return Result.ok("found", UserDto.from(service.findById(id)));
    }

    @GetMapping("/me")
    public Result me(@AuthenticationPrincipal User u) {
        return Result.ok("found", UserDto.from(u));
    }

    @PatchMapping("/{id}/section/{sectionId}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result assignSection(@PathVariable Long id, @PathVariable Long sectionId) {
        return Result.ok("assigned", UserDto.from(service.assignToSection(id, sectionId)));
    }

    @PatchMapping("/{id}/active")
    @PreAuthorize("hasRole('ADMIN')")
    public Result setActive(@PathVariable Long id, @RequestParam boolean value) {
        return Result.ok("updated", UserDto.from(service.setActive(id, value)));
    }

    @PatchMapping("/me/profile")
    public Result updateProfile(@AuthenticationPrincipal User u, @RequestBody UpdateProfileRequest req) {
        return Result.ok("updated", UserDto.from(
                service.updateProfile(u.getId(), req.firstName(), req.middleInitial(), req.lastName())));
    }

    @PostMapping("/me/password")
    public Result changePassword(@AuthenticationPrincipal User u, @RequestBody ChangePasswordRequest req) {
        service.changePassword(u.getId(), req.currentPassword(), req.newPassword());
        return Result.ok("password changed");
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result delete(@PathVariable Long id) {
        service.delete(id);
        return Result.ok("deleted");
    }

    public record UpdateProfileRequest(String firstName, String middleInitial, String lastName) {}
    public record ChangePasswordRequest(@NotBlank String currentPassword, @NotBlank String newPassword) {}
}
