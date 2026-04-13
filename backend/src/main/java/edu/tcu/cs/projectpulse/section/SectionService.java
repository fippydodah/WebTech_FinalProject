package edu.tcu.cs.projectpulse.section;

import edu.tcu.cs.projectpulse.rubric.Rubric;
import edu.tcu.cs.projectpulse.rubric.RubricRepository;
import edu.tcu.cs.projectpulse.system.exception.BusinessRuleException;
import edu.tcu.cs.projectpulse.system.exception.ObjectNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class SectionService {
    private final SectionRepository repo;
    private final ActiveWeekRepository weeks;
    private final RubricRepository rubrics;

    public SectionService(SectionRepository repo, ActiveWeekRepository weeks, RubricRepository rubrics) {
        this.repo = repo;
        this.weeks = weeks;
        this.rubrics = rubrics;
    }

    public List<Section> findAll() { return repo.findAll(); }

    public Section findById(Long id) {
        return repo.findById(id).orElseThrow(() -> new ObjectNotFoundException("section", id));
    }

    public List<Section> search(String name) {
        if (name == null || name.isBlank()) return findAll();
        String lower = name.toLowerCase();
        return repo.findAll().stream()
                .filter(s -> s.getName().toLowerCase().contains(lower))
                .toList();
    }

    public Section create(SectionDto dto) {
        if (repo.existsByName(dto.name())) {
            throw new BusinessRuleException("Section name already exists: " + dto.name());
        }
        Section s = new Section();
        s.setName(dto.name());
        s.setDescription(dto.description());
        s.setTotalWeeks(dto.totalWeeks() == 0 ? 14 : dto.totalWeeks());
        s.setStartDate(dto.startDate());
        s.setEndDate(dto.endDate());
        if (dto.rubricId() != null) s.setRubric(loadRubric(dto.rubricId()));
        return repo.save(s);
    }

    public Section update(Long id, SectionDto dto) {
        Section s = findById(id);
        s.setName(dto.name());
        s.setDescription(dto.description());
        if (dto.totalWeeks() > 0) s.setTotalWeeks(dto.totalWeeks());
        s.setStartDate(dto.startDate());
        s.setEndDate(dto.endDate());
        if (dto.rubricId() != null) s.setRubric(loadRubric(dto.rubricId()));
        return repo.save(s);
    }

    public void delete(Long id) {
        if (!repo.existsById(id)) throw new ObjectNotFoundException("section", id);
        repo.deleteById(id);
    }

    public Section setActiveWeek(Long sectionId, int weekNumber, LocalDate openDate, LocalDate closeDate) {
        Section s = findById(sectionId);
        if (weekNumber < 1 || weekNumber > s.getTotalWeeks()) {
            throw new BusinessRuleException("Week " + weekNumber + " out of range for section");
        }
        ActiveWeek w = weeks.findBySectionIdAndWeekNumber(sectionId, weekNumber).orElseGet(ActiveWeek::new);
        w.setSection(s);
        w.setWeekNumber(weekNumber);
        w.setOpenDate(openDate);
        w.setCloseDate(closeDate);
        w.setClosed(false);
        weeks.save(w);
        s.setActiveWeek(weekNumber);
        return repo.save(s);
    }

    public Section closeWeek(Long sectionId, int weekNumber) {
        Section s = findById(sectionId);
        ActiveWeek w = weeks.findBySectionIdAndWeekNumber(sectionId, weekNumber)
                .orElseThrow(() -> new ObjectNotFoundException("active week " + weekNumber));
        w.setClosed(true);
        weeks.save(w);
        if (s.getActiveWeek() != null && s.getActiveWeek() == weekNumber) {
            s.setActiveWeek(null);
        }
        return repo.save(s);
    }

    public List<ActiveWeek> listWeeks(Long sectionId) {
        return weeks.findBySectionIdOrderByWeekNumberAsc(sectionId);
    }

    private Rubric loadRubric(Long id) {
        return rubrics.findById(id).orElseThrow(() -> new ObjectNotFoundException("rubric", id));
    }
}
