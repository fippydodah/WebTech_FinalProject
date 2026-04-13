package edu.tcu.cs.projectpulse.section;

import edu.tcu.cs.projectpulse.system.Result;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/sections")
public class SectionController {

    private final SectionService service;

    public SectionController(SectionService service) {
        this.service = service;
    }

    @GetMapping
    public Result list(@RequestParam(required = false) String name) {
        var list = (name == null || name.isBlank()) ? service.findAll() : service.search(name);
        return Result.ok("found", list.stream().map(SectionDto::from).toList());
    }

    @GetMapping("/{id}")
    public Result get(@PathVariable Long id) {
        return Result.ok("found", SectionDto.from(service.findById(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result create(@Valid @RequestBody SectionDto dto) {
        return Result.ok("created", SectionDto.from(service.create(dto)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result update(@PathVariable Long id, @Valid @RequestBody SectionDto dto) {
        return Result.ok("updated", SectionDto.from(service.update(id, dto)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result delete(@PathVariable Long id) {
        service.delete(id);
        return Result.ok("deleted");
    }

    @PostMapping("/{id}/active-week")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public Result setActiveWeek(@PathVariable Long id, @Valid @RequestBody ActiveWeekRequest req) {
        return Result.ok("activated", SectionDto.from(
                service.setActiveWeek(id, req.weekNumber(), req.openDate(), req.closeDate())));
    }

    @PostMapping("/{id}/close-week/{weekNumber}")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public Result closeWeek(@PathVariable Long id, @PathVariable int weekNumber) {
        return Result.ok("closed", SectionDto.from(service.closeWeek(id, weekNumber)));
    }

    @GetMapping("/{id}/weeks")
    public Result weeks(@PathVariable Long id) {
        return Result.ok("found", service.listWeeks(id).stream()
                .map(w -> Map.of(
                        "id", w.getId(),
                        "weekNumber", w.getWeekNumber(),
                        "openDate", w.getOpenDate(),
                        "closeDate", w.getCloseDate(),
                        "closed", w.isClosed()))
                .toList());
    }

    public record ActiveWeekRequest(
            @NotNull Integer weekNumber,
            @NotNull LocalDate openDate,
            @NotNull LocalDate closeDate
    ) {}
}
