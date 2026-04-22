package edu.tcu.cs.projectpulse.invitation;

import edu.tcu.cs.projectpulse.system.Result;
import edu.tcu.cs.projectpulse.user.Role;
import edu.tcu.cs.projectpulse.user.UserDto;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/invitations")
public class InvitationController {

    private final InvitationService service;

    public InvitationController(InvitationService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result invite(@Valid @RequestBody InviteRequest req) {
        Invitation inv = service.create(req.email(), req.role(), req.sectionId(), req.bodyTemplate());
        return Result.ok("invitation sent", Map.of("token", inv.getToken(), "email", inv.getEmail()));
    }

    @GetMapping("/accept/{token}")
    public Result preview(@PathVariable String token) {
        Invitation inv = service.findByToken(token);
        return Result.ok("found", Map.of("email", inv.getEmail(), "role", inv.getRole()));
    }

    @PostMapping("/accept/{token}")
    public Result accept(@PathVariable String token, @Valid @RequestBody AcceptRequest req) {
        return Result.ok("registered", UserDto.from(
                service.accept(token, req.firstName(), req.middleInitial(), req.lastName(), req.password())));
    }

    public record InviteRequest(
            @Email @NotBlank String email,
            @NotNull Role role,
            Long sectionId,
            String bodyTemplate
    ) {}

    public record AcceptRequest(
            @NotBlank String firstName,
            String middleInitial,
            @NotBlank String lastName,
            @NotBlank @Size(min = 6) String password
    ) {}
}
