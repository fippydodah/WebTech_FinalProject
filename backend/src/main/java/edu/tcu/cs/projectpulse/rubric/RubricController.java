package edu.tcu.cs.projectpulse.rubric;

import edu.tcu.cs.projectpulse.system.Result;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/rubrics")
public class RubricController {
    private final RubricService service;

    public RubricController(RubricService service) {
        this.service = service;
    }

    @GetMapping
    public Result list() {
        return Result.ok("found", service.findAll().stream().map(RubricDto::from).toList());
    }

    @GetMapping("/{id}")
    public Result get(@PathVariable Long id) {
        return Result.ok("found", RubricDto.from(service.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result create(@Valid @RequestBody RubricDto dto) {
        return Result.ok("created", RubricDto.from(service.create(dto)));
    }

    @PostMapping("/{id}/duplicate")
    @PreAuthorize("hasRole('ADMIN')")
    public Result duplicate(@PathVariable Long id, @Valid @RequestBody RubricDto modifications) {
        return Result.ok("created", RubricDto.from(service.duplicateRubric(id, modifications)));
    }
}
