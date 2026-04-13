package edu.tcu.cs.projectpulse.war;

import edu.tcu.cs.projectpulse.section.ActiveWeek;
import edu.tcu.cs.projectpulse.section.ActiveWeekRepository;
import edu.tcu.cs.projectpulse.section.Section;
import edu.tcu.cs.projectpulse.system.exception.BusinessRuleException;
import edu.tcu.cs.projectpulse.system.exception.ObjectNotFoundException;
import edu.tcu.cs.projectpulse.team.Team;
import edu.tcu.cs.projectpulse.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class WarService {

    private final WarRepository repo;
    private final ActiveWeekRepository activeWeeks;

    public WarService(WarRepository repo, ActiveWeekRepository activeWeeks) {
        this.repo = repo;
        this.activeWeeks = activeWeeks;
    }

    public WeeklyActivityReport submit(User author, WarDto dto) {
        Team team = author.getTeam();
        if (team == null) {
            throw new BusinessRuleException("You must belong to a team before submitting a WAR");
        }
        Section section = team.getSection();
        if (section.getActiveWeek() == null || !section.getActiveWeek().equals(dto.weekNumber())) {
            throw new BusinessRuleException("Week " + dto.weekNumber() + " is not currently active in your section");
        }
        ActiveWeek week = activeWeeks.findBySectionIdAndWeekNumber(section.getId(), dto.weekNumber())
                .orElseThrow(() -> new BusinessRuleException("Week is not open"));
        if (week.isClosed()) {
            throw new BusinessRuleException("Week is closed");
        }
        WeeklyActivityReport w = repo.findByAuthorIdAndWeekNumber(author.getId(), dto.weekNumber())
                .orElseGet(WeeklyActivityReport::new);
        w.setAuthor(author);
        w.setTeam(team);
        w.setWeekNumber(dto.weekNumber());
        w.setAccomplishments(dto.accomplishments());
        w.setPlans(dto.plans());
        w.setIssues(dto.issues());
        w.setHoursSpent(dto.hoursSpent());
        w.setSubmittedAt(Instant.now());
        return repo.save(w);
    }

    public WeeklyActivityReport findById(Long id) {
        return repo.findById(id).orElseThrow(() -> new ObjectNotFoundException("war", id));
    }

    public List<WeeklyActivityReport> findMine(Long authorId) {
        return repo.findByAuthorIdOrderByWeekNumberDesc(authorId);
    }

    public List<WeeklyActivityReport> findForTeam(Long teamId) {
        return repo.findByTeamIdOrderByWeekNumberDescSubmittedAtDesc(teamId);
    }

    public List<WeeklyActivityReport> findForTeamWeek(Long teamId, int week) {
        return repo.findByTeamIdAndWeekNumber(teamId, week);
    }
}
