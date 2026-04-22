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
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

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
        // BR-2: students may submit WARs outside active weeks (no activeWeek guard here).
        // UC-27 step 3: student cannot select a future week.
        // Use section.activeWeek when set; otherwise estimate from the section's startDate.
        int currentWeek;
        if (section.getActiveWeek() != null) {
            currentWeek = section.getActiveWeek();
        } else {
            long days = ChronoUnit.DAYS.between(section.getStartDate(), LocalDate.now());
            currentWeek = Math.max(1, Math.min((int) (days / 7) + 1, section.getTotalWeeks()));
        }
        if (dto.weekNumber() > currentWeek) {
            throw new BusinessRuleException(
                "Cannot submit a WAR for a future week (current week: " + currentWeek + ")");
        }
        // Only block if the week record exists AND is explicitly closed.
        Optional<ActiveWeek> weekOpt = activeWeeks.findBySectionIdAndWeekNumber(
                section.getId(), dto.weekNumber());
        if (weekOpt.isPresent() && weekOpt.get().isClosed()) {
            throw new BusinessRuleException("Week " + dto.weekNumber() + " is closed");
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
