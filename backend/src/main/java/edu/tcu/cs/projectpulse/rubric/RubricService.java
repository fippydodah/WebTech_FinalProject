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
}
