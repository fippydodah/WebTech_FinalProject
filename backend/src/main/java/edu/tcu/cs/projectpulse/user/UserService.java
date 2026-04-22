package edu.tcu.cs.projectpulse.user;

import edu.tcu.cs.projectpulse.eval.PeerEvaluationRepository;
import edu.tcu.cs.projectpulse.invitation.EmailService;
import edu.tcu.cs.projectpulse.section.Section;
import edu.tcu.cs.projectpulse.section.SectionRepository;
import edu.tcu.cs.projectpulse.system.exception.BusinessRuleException;
import edu.tcu.cs.projectpulse.system.exception.ObjectNotFoundException;
import edu.tcu.cs.projectpulse.team.Team;
import edu.tcu.cs.projectpulse.war.WarRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional
public class UserService {
    private final UserRepository repo;
    private final SectionRepository sections;
    private final PasswordEncoder encoder;
    private final WarRepository wars;
    private final PeerEvaluationRepository evals;
    private final EmailService email;

    public UserService(UserRepository repo, SectionRepository sections, PasswordEncoder encoder,
                       WarRepository wars, PeerEvaluationRepository evals, EmailService email) {
        this.repo = repo;
        this.sections = sections;
        this.encoder = encoder;
        this.wars = wars;
        this.evals = evals;
        this.email = email;
    }

    public List<User> findAll() { return repo.findAll(); }

    public List<User> findByRole(Role role) {
        return repo.findAll().stream().filter(u -> u.getRole() == role).toList();
    }

    /**
     * Searches users with optional filters. Sorts by section name descending (academic year proxy),
     * then by last name ascending — satisfying UC-15 and UC-21 sort requirements.
     */
    public List<User> search(Role role, String name, String email, Long sectionId, Long teamId,
                              String teamName, Boolean active) {
        String lowerName     = (name     != null && !name.isBlank())     ? name.toLowerCase()     : null;
        String lowerEmail    = (email    != null && !email.isBlank())    ? email.toLowerCase()    : null;
        String lowerTeamName = (teamName != null && !teamName.isBlank()) ? teamName.toLowerCase() : null;

        return repo.findAll().stream()
                .filter(u -> role     == null || u.getRole() == role)
                .filter(u -> active   == null || u.isActive() == active)
                .filter(u -> lowerName == null
                        || (u.getFirstName() != null && u.getFirstName().toLowerCase().contains(lowerName))
                        || (u.getLastName()  != null && u.getLastName().toLowerCase().contains(lowerName)))
                .filter(u -> lowerEmail == null
                        || (u.getEmail() != null && u.getEmail().toLowerCase().contains(lowerEmail)))
                .filter(u -> sectionId == null
                        || (u.getSection() != null && u.getSection().getId().equals(sectionId)))
                .filter(u -> teamId == null
                        || (u.getTeam() != null && u.getTeam().getId().equals(teamId))
                        || u.getSupervisedTeams().stream().anyMatch(t -> t.getId().equals(teamId)))
                .filter(u -> lowerTeamName == null
                        || (u.getTeam() != null && u.getTeam().getName().toLowerCase().contains(lowerTeamName))
                        || u.getSupervisedTeams().stream()
                              .anyMatch(t -> t.getName().toLowerCase().contains(lowerTeamName)))
                // UC-15: section name desc, then last name asc
                // UC-21: academic year (section name) desc, then last name asc
                .sorted(Comparator
                        .comparing((User u) -> u.getSection() != null ? u.getSection().getName() : "",
                                Comparator.reverseOrder())
                        .thenComparing(u -> u.getLastName() != null ? u.getLastName() : ""))
                .toList();
    }

    public User findById(Long id) {
        return repo.findById(id).orElseThrow(() -> new ObjectNotFoundException("user", id));
    }

    public User findByEmail(String emailAddr) {
        return repo.findByEmail(emailAddr)
                .orElseThrow(() -> new ObjectNotFoundException("user with email " + emailAddr));
    }

    public User save(User u) { return repo.save(u); }

    public User updateProfile(Long id, String firstName, String middleInitial, String lastName) {
        User u = findById(id);
        u.setFirstName(firstName);
        u.setMiddleInitial(middleInitial);
        u.setLastName(lastName);
        return repo.save(u);
    }

    public User assignToSection(Long userId, Long sectionId) {
        User u = findById(userId);
        Section s = sections.findById(sectionId)
                .orElseThrow(() -> new ObjectNotFoundException("section", sectionId));
        u.setSection(s);
        return repo.save(u);
    }

    /** UC-24: reactivates an instructor and sends a notification email. */
    public User setActive(Long userId, boolean active) {
        User u = findById(userId);
        u.setActive(active);
        if (active) {
            u.setDeactivationReason(null);
            email.sendReactivation(u.getEmail());
        }
        return repo.save(u);
    }

    /** UC-23: deactivates an instructor, recording the reason. Data is NOT deleted. */
    public User deactivate(Long userId, String reason) {
        User u = findById(userId);
        u.setActive(false);
        u.setDeactivationReason(reason);
        return repo.save(u);
    }

    public User changePassword(Long userId, String currentRaw, String newRaw) {
        User u = findById(userId);
        if (!encoder.matches(currentRaw, u.getPasswordHash())) {
            throw new BusinessRuleException("Current password is incorrect");
        }
        u.setPasswordHash(encoder.encode(newRaw));
        return repo.save(u);
    }

    public User createWithPassword(String email, String rawPassword, Role role,
                                   String firstName, String middleInitial, String lastName) {
        if (repo.existsByEmail(email)) {
            throw new BusinessRuleException("Email already in use: " + email);
        }
        User u = new User();
        u.setEmail(email);
        u.setPasswordHash(encoder.encode(rawPassword));
        u.setRole(role);
        u.setFirstName(firstName);
        u.setMiddleInitial(middleInitial);
        u.setLastName(lastName);
        u.setActive(true);
        return repo.save(u);
    }

    /** UC-17: physical delete — permanently removes user, their WARs, and peer evaluations. */
    public void delete(Long id) {
        User u = repo.findById(id).orElseThrow(() -> new ObjectNotFoundException("user", id));
        if (u.getTeam() != null) {
            u.getTeam().getMembers().remove(u);
            u.setTeam(null);
        }
        for (Team t : u.getSupervisedTeams()) {
            t.getInstructors().remove(u);
        }
        u.getSupervisedTeams().clear();
        repo.save(u);
        wars.deleteByAuthorId(id);
        evals.deleteByEvaluatorId(id);
        evals.deleteByEvaluateeId(id);
        repo.deleteById(id);
    }
}
