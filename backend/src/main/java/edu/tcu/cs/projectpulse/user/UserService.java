package edu.tcu.cs.projectpulse.user;

import edu.tcu.cs.projectpulse.section.Section;
import edu.tcu.cs.projectpulse.section.SectionRepository;
import edu.tcu.cs.projectpulse.system.exception.BusinessRuleException;
import edu.tcu.cs.projectpulse.system.exception.ObjectNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserService {
    private final UserRepository repo;
    private final SectionRepository sections;
    private final PasswordEncoder encoder;

    public UserService(UserRepository repo, SectionRepository sections, PasswordEncoder encoder) {
        this.repo = repo;
        this.sections = sections;
        this.encoder = encoder;
    }

    public List<User> findAll() { return repo.findAll(); }

    public List<User> findByRole(Role role) {
        return repo.findAll().stream().filter(u -> u.getRole() == role).toList();
    }

    public User findById(Long id) {
        return repo.findById(id).orElseThrow(() -> new ObjectNotFoundException("user", id));
    }

    public User findByEmail(String email) {
        return repo.findByEmail(email).orElseThrow(() -> new ObjectNotFoundException("user with email " + email));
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

    public User setActive(Long userId, boolean active) {
        User u = findById(userId);
        u.setActive(active);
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

    public void delete(Long id) {
        if (!repo.existsById(id)) throw new ObjectNotFoundException("user", id);
        repo.deleteById(id);
    }
}
