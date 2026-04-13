package edu.tcu.cs.projectpulse.auth;

import edu.tcu.cs.projectpulse.security.JwtService;
import edu.tcu.cs.projectpulse.system.Result;
import edu.tcu.cs.projectpulse.system.exception.BusinessRuleException;
import edu.tcu.cs.projectpulse.user.User;
import edu.tcu.cs.projectpulse.user.UserDto;
import edu.tcu.cs.projectpulse.user.UserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthController(UserRepository users, PasswordEncoder encoder, JwtService jwt) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    @PostMapping("/login")
    public Result login(@Valid @RequestBody LoginRequest req) {
        User u = users.findByEmail(req.email()).orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
        if (!u.isActive()) throw new BusinessRuleException("Account is inactive");
        if (!encoder.matches(req.password(), u.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }
        String token = jwt.generate(u.getEmail(), Map.of("role", u.getRole().name(), "uid", u.getId()));
        return Result.ok("login success", Map.of("token", token, "user", UserDto.from(u)));
    }

    public record LoginRequest(@Email @NotBlank String email, @NotBlank String password) {}
}
