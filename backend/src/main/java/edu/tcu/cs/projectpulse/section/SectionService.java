package edu.tcu.cs.projectpulse.section;

import edu.tcu.cs.projectpulse.rubric.Rubric;
import edu.tcu.cs.projectpulse.rubric.RubricRepository;
import edu.tcu.cs.projectpulse.system.exception.BusinessRuleException;
import edu.tcu.cs.projectpulse.system.exception.ObjectNotFoundException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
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

    public List<Section> findAll() {
        return repo.findAll(Sort.by(Sort.Direction.DESC, "name"));
    }

    public Section findById(Long id) {
        return repo.findById(id).orElseThrow(() -> new ObjectNotFoundException("section", id));
    }

    public List<Section> search(String name) {
        if (name == null || name.isBlank()) return findAll();
        String lower = name.toLowerCase();
        return repo.findAll(Sort.by(Sort.Direction.DESC, "name")).stream()
                .filter(s -> s.getName().toLowerCase().contains(lower))
                .toList();
    }

    public Section create(SectionDto dto) {
        if (repo.existsByName(dto.name())) {
            throw new BusinessRuleException("Section name already exists: " + dto.name());
        }
        if (!dto.endDate().isAfter(dto.startDate())) {
            throw new BusinessRuleException("End date must be after start date.");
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
        repo.findByName(dto.name()).ifPresent(existing -> {
            if (!existing.getId().equals(id)) {
                throw new BusinessRuleException("Section name already exists: " + dto.name());
            }
        });
        if (!dto.endDate().isAfter(dto.startDate())) {
            throw new BusinessRuleException("End date must be after start date.");
        }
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

    /**
     * UC-6: Generates one {@link ActiveWeek} record per calendar week between the section's
     * startDate and endDate, applying BR-2 defaults:
     * <ul>
     *   <li>Fall  (startDate month ≥ 8): weeks 5–15 active, all others inactive.</li>
     *   <li>Spring (startDate month ≤ 7): weeks 1–15 active, all others inactive.</li>
     * </ul>
     * Any previously generated weeks are wiped and replaced atomically within this transaction.
     */
    public List<ActiveWeek> generateWeeksForSection(Long sectionId) {
        Section s = findById(sectionId);
        LocalDate start = s.getStartDate();
        LocalDate end   = s.getEndDate();

        boolean isFall = start.getMonthValue() >= 8;

        // Wipe existing weeks for a clean regeneration.
        weeks.deleteAllBySectionId(sectionId);

        List<ActiveWeek> generated = new ArrayList<>();
        LocalDate weekStart = start;
        int weekNum = 1;

        while (!weekStart.isAfter(end)) {
            LocalDate weekEnd = weekStart.plusDays(6);
            if (weekEnd.isAfter(end)) weekEnd = end;   // clamp final partial week

            boolean active = isFall
                    ? (weekNum >= 5 && weekNum <= 15)   // BR-2 Fall
                    : (weekNum >= 1 && weekNum <= 15);  // BR-2 Spring

            ActiveWeek w = new ActiveWeek();
            w.setSection(s);
            w.setWeekNumber(weekNum);
            w.setOpenDate(weekStart);
            w.setCloseDate(weekEnd);
            w.setActive(active);
            w.setClosed(false);
            generated.add(w);

            weekStart = weekStart.plusWeeks(1);
            weekNum++;
        }

        weeks.saveAll(generated);
        s.setTotalWeeks(generated.size());
        repo.save(s);
        return weeks.findBySectionIdOrderByWeekNumberAsc(sectionId);
    }

    /**
     * UC-6 bulk save: receives the admin's toggled active/inactive selections and persists them.
     * Only the {@code active} flag is writable this way; open/close dates and closed status
     * are managed by the existing per-week endpoints.
     * Unknown week numbers (not pre-generated) are silently ignored.
     */
    public List<ActiveWeek> saveActiveWeeks(Long sectionId, List<ActiveWeekDto> updates) {
        if (!repo.existsById(sectionId)) throw new ObjectNotFoundException("section", sectionId);
        for (ActiveWeekDto dto : updates) {
            weeks.findBySectionIdAndWeekNumber(sectionId, dto.weekNumber()).ifPresent(w -> {
                w.setActive(dto.active());
                weeks.save(w);
            });
        }
        return weeks.findBySectionIdOrderByWeekNumberAsc(sectionId);
    }

    private Rubric loadRubric(Long id) {
        return rubrics.findById(id).orElseThrow(() -> new ObjectNotFoundException("rubric", id));
    }
}
