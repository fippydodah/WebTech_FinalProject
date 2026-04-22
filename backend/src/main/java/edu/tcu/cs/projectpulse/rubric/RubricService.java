package edu.tcu.cs.projectpulse.rubric;

import edu.tcu.cs.projectpulse.system.exception.BusinessRuleException;
import edu.tcu.cs.projectpulse.system.exception.ObjectNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class RubricService {
    private final RubricRepository repo;

    public RubricService(RubricRepository repo) {
        this.repo = repo;
    }

    public List<Rubric> findAll() { return repo.findAll(); }

    public Rubric findById(Long id) {
        return repo.findById(id).orElseThrow(() -> new ObjectNotFoundException("rubric", id));
    }

    public Rubric create(RubricDto dto) {
        if (repo.existsByName(dto.name())) {
            throw new BusinessRuleException("Rubric name already exists: " + dto.name());
        }
        Rubric r = new Rubric();
        r.setName(dto.name());
        int i = 0;
        for (RubricDto.CriterionDto c : dto.criteria()) {
            Criterion crit = new Criterion();
            crit.setName(c.name());
            crit.setDescription(c.description());
            crit.setMaxScore(c.maxScore());
            crit.setDisplayOrder(i++);
            r.addCriterion(crit);
        }
        return repo.save(r);
    }

    /**
     * UC-4 Ext 7a: Duplicates an existing rubric, then applies the supplied modifications
     * (name, criteria edits) to the copy. The original is never mutated.
     * The caller must supply a new unique name in {@code modifications}.
     */
    public Rubric duplicateRubric(Long originalId, RubricDto modifications) {
        Rubric original = findById(originalId);
        if (repo.existsByName(modifications.name())) {
            throw new BusinessRuleException("Rubric name already exists: " + modifications.name());
        }
        Rubric copy = new Rubric();
        copy.setName(modifications.name());

        // Use the modified criteria list when provided; fall back to the original's criteria.
        List<RubricDto.CriterionDto> criteriaSource = (modifications.criteria() != null && !modifications.criteria().isEmpty())
                ? modifications.criteria()
                : original.getCriteria().stream()
                        .map(c -> new RubricDto.CriterionDto(null, c.getName(), c.getDescription(), c.getMaxScore()))
                        .toList();

        int i = 0;
        for (RubricDto.CriterionDto c : criteriaSource) {
            Criterion crit = new Criterion();
            crit.setName(c.name());
            crit.setDescription(c.description());
            crit.setMaxScore(c.maxScore());
            crit.setDisplayOrder(i++);
            copy.addCriterion(crit);
        }
        return repo.save(copy);
    }
}
