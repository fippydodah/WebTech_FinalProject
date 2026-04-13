package edu.tcu.cs.projectpulse.team;

import edu.tcu.cs.projectpulse.section.Section;
import edu.tcu.cs.projectpulse.section.SectionRepository;
import edu.tcu.cs.projectpulse.system.exception.BusinessRuleException;
import edu.tcu.cs.projectpulse.system.exception.ObjectNotFoundException;
import edu.tcu.cs.projectpulse.user.Role;
import edu.tcu.cs.projectpulse.user.User;
import edu.tcu.cs.projectpulse.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TeamService {

    private final TeamRepository repo;
    private final SectionRepository sections;
    private final UserRepository users;

    public TeamService(TeamRepository repo, SectionRepository sections, UserRepository users) {
        this.repo = repo;
        this.sections = sections;
        this.users = users;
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
        t.setSection(s);
        return repo.save(t);
    }

    public Team update(Long id, TeamDto dto) {
        Team t = findById(id);
        t.setName(dto.name());
        t.setDescription(dto.description());
        return repo.save(t);
    }

    public void delete(Long id) {
        Team t = findById(id);
        // unlink members so we don't violate FK
        for (User m : t.getMembers()) m.setTeam(null);
        repo.delete(t);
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
        return repo.save(t);
    }

    public Team removeInstructor(Long teamId, Long userId) {
        Team t = findById(teamId);
        User u = users.findById(userId)
                .orElseThrow(() -> new ObjectNotFoundException("user", userId));
        t.getInstructors().remove(u);
        u.getSupervisedTeams().remove(t);
        return repo.save(t);
    }
}
