package edu.tcu.cs.projectpulse.invitation;

import edu.tcu.cs.projectpulse.section.Section;
import edu.tcu.cs.projectpulse.section.SectionRepository;
import edu.tcu.cs.projectpulse.system.exception.BusinessRuleException;
import edu.tcu.cs.projectpulse.system.exception.ObjectNotFoundException;
import edu.tcu.cs.projectpulse.user.Role;
import edu.tcu.cs.projectpulse.user.User;
import edu.tcu.cs.projectpulse.user.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@Transactional
public class InvitationService {

    private final InvitationRepository repo;
    private final UserRepository users;
    private final SectionRepository sections;
    private final EmailService email;
    private final PasswordEncoder encoder;

    public InvitationService(InvitationRepository repo, UserRepository users, SectionRepository sections,
                             EmailService email, PasswordEncoder encoder) {
        this.repo = repo;
        this.users = users;
        this.sections = sections;
        this.email = email;
        this.encoder = encoder;
    }

    /**
     * Creates and sends an invitation. bodyTemplate may contain "[Registration link]" as a
     * placeholder which the EmailService will replace with the real unique token URL.
     */
    public Invitation create(String emailAddr, Role role, Long sectionId, String bodyTemplate) {
        if (users.existsByEmail(emailAddr)) {
            throw new BusinessRuleException("A user with that email already exists: " + emailAddr);
        }
        Invitation inv = new Invitation();
        inv.setEmail(emailAddr);
        inv.setRole(role);
        inv.setToken(UUID.randomUUID().toString());
        inv.setExpiresAt(Instant.now().plus(7, ChronoUnit.DAYS));
        if (sectionId != null) {
            Section s = sections.findById(sectionId)
                    .orElseThrow(() -> new ObjectNotFoundException("section", sectionId));
            inv.setSection(s);
        }
        Invitation saved = repo.save(inv);
        email.sendInvitation(emailAddr, saved.getToken(), bodyTemplate);
        return saved;
    }

    public Invitation findByToken(String token) {
        Invitation inv = repo.findByToken(token)
                .orElseThrow(() -> new ObjectNotFoundException("invitation token not found"));
        if (inv.isAccepted()) throw new BusinessRuleException("Invitation already accepted");
        if (inv.getExpiresAt().isBefore(Instant.now())) throw new BusinessRuleException("Invitation expired");
        return inv;
    }

    public User accept(String token, String firstName, String middleInitial, String lastName, String rawPassword) {
        Invitation inv = findByToken(token);
        User u = new User();
        u.setEmail(inv.getEmail());
        u.setRole(inv.getRole());
        u.setFirstName(firstName);
        u.setMiddleInitial(middleInitial);
        u.setLastName(lastName);
        u.setSection(inv.getSection());
        u.setPasswordHash(encoder.encode(rawPassword));
        u.setActive(true);
        User saved = users.save(u);
        inv.setAccepted(true);
        repo.save(inv);
        return users.findById(saved.getId()).orElseThrow();
    }
}
