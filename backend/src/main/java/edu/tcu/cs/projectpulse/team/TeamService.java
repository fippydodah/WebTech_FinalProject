package edu.tcu.cs.projectpulse.team;

import edu.tcu.cs.projectpulse.eval.PeerEvaluationRepository;
import edu.tcu.cs.projectpulse.invitation.EmailService;
import edu.tcu.cs.projectpulse.section.Section;
import edu.tcu.cs.projectpulse.section.SectionRepository;
import edu.tcu.cs.projectpulse.system.exception.BusinessRuleException;
import edu.tcu.cs.projectpulse.system.exception.ObjectNotFoundException;
import edu.tcu.cs.projectpulse.user.Role;
import edu.tcu.cs.projectpulse.user.User;
import edu.tcu.cs.projectpulse.user.UserRepository;
import edu.tcu.cs.projectpulse.war.WarRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TeamService {

    private final TeamRepository repo;
    private final SectionRepository sections;
    private final UserRepository users;
    private final WarRepository wars;
    private final PeerEvaluationRepository evals;
    private final EmailService email;

    public TeamService(TeamRepository repo, SectionRepository sections, UserRepository users,
                       WarRepository wars, PeerEvaluationRepository evals, EmailService email) {
        this.repo = repo;
        this.sections = sections;
        this.users = users;
        this.wars = wars;
        this.evals = evals;
        this.email = email;
    }

    public List<Team> findAll() { return repo.findAll(); }

    public List<Team> findBySection(Long sectionId) { return repo.findBySectionId(sectionId); }

    public Team findById(Long id) {
        return repo.findById(id).orElseThrow(() -> new ObjectNotFoundException("team", id));
    }

    public Team create(TeamDto dto) {
        Section s = sections.findById(dto.sectionId())
                .orElseThrow(() -> new ObjectNotFoundException("section", dto.sectionId()));
        Team t = new Team();
        t.setName(dto.name());
        t.setDescription(dto.description());
        t.setWebsiteUrl(dto.websiteUrl());
        t.setSection(s);
        return repo.save(t);
    }

    public Team update(Long id, TeamDto dto) {
        Team t = findById(id);
        t.setName(dto.name());
        t.setDescription(dto.description());
        t.setWebsiteUrl(dto.websiteUrl());
        return repo.save(t);
    }

    public void delete(Long id) {
        Team t = findById(id);
        // Collect contact info before deletion for notifications
        List<String> memberEmails = t.getMembers().stream().map(User::getEmail).toList();
        List<String> instructorEmails = t.getInstructors().stream().map(User::getEmail).toList();
        String teamName = t.getName();

        // Cascade delete: peer evaluations and WARs tied to this team
        evals.deleteByTeamId(id);
        wars.deleteByTeamId(id);

        // Unlink members
        for (User m : t.getMembers()) m.setTeam(null);
        users.saveAll(t.getMembers());

        // Clear many-to-many instructor join
        for (User inst : t.getInstructors()) inst.getSupervisedTeams().remove(t);
        t.getInstructors().clear();

        repo.delete(t);

        // Notify after deletion
        memberEmails.forEach(e -> email.sendTeamDeletion(e, teamName));
        instructorEmails.forEach(e -> email.sendTeamDeletion(e, teamName));
    }

    public Team addMember(Long teamId, Long userId) {
        Team t = findById(teamId);
        User u = users.findById(userId)
                .orElseThrow(() -> new ObjectNotFoundException("user", userId));
        if (u.getRole() != Role.STUDENT) {
            throw new BusinessRuleException("Only students can be team members");
        }
        if (u.getSection() == null || !u.getSection().getId().equals(t.getSection().getId())) {
            throw new BusinessRuleException("Student must belong to the same section as the team");
        }
        if (u.getTeam() != null && !u.getTeam().getId().equals(teamId)) {
            throw new BusinessRuleException("Student already belongs to another team");
        }
        u.setTeam(t);
        users.save(u);
        t.getMembers().add(u);
        email.sendTeamAssignment(u.getEmail(), t.getName(), t.getSection().getName());
        return t;
    }

    public Team removeMember(Long teamId, Long userId) {
        Team t = findById(teamId);
        User u = users.findById(userId)
                .orElseThrow(() -> new ObjectNotFoundException("user", userId));
        if (u.getTeam() == null || !u.getTeam().getId().equals(teamId)) {
            throw new BusinessRuleException("User is not a member of this team");
        }
        u.setTeam(null);
        users.save(u);
        t.getMembers().remove(u);
        email.sendTeamRemoval(u.getEmail(), t.getName());
        return t;
    }

    public Team addInstructor(Long teamId, Long userId) {
        Team t = findById(teamId);
        User u = users.findById(userId)
                .orElseThrow(() -> new ObjectNotFoundException("user", userId));
        if (u.getRole() != Role.INSTRUCTOR) {
            throw new BusinessRuleException("Only instructors can supervise teams");
        }
        t.getInstructors().add(u);
        u.getSupervisedTeams().add(t);
        email.sendTeamAssignment(u.getEmail(), t.getName(), t.getSection().getName());
        return repo.save(t);
    }

    public Team removeInstructor(Long teamId, Long userId) {
        Team t = findById(teamId);
        User u = users.findById(userId)
                .orElseThrow(() -> new ObjectNotFoundException("user", userId));
        // BR-1: a team must retain at least one instructor
        if (t.getInstructors().size() <= 1) {
            throw new BusinessRuleException("A team must have at least one instructor (BR-1)");
        }
        t.getInstructors().remove(u);
        u.getSupervisedTeams().remove(t);
        email.sendTeamRemoval(u.getEmail(), t.getName()); // UC-20: notify instructor of removal
        return repo.save(t);
    }
}
