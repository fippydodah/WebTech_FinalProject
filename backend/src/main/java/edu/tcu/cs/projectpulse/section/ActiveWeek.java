package edu.tcu.cs.projectpulse.section;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "active_weeks", uniqueConstraints = @UniqueConstraint(columnNames = {"section_id", "weekNumber"}))
public class ActiveWeek {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "section_id")
    private Section section;

    @Column(nullable = false)
    private int weekNumber;

    @Column(nullable = false)
    private LocalDate openDate;

    @Column(nullable = false)
    private LocalDate closeDate;

    @Column(nullable = false)
    private boolean closed = false;

    /**
     * Whether students are required to submit WARs and peer evaluations during this week.
     * Set during bulk generation (generateWeeksForSection) according to BR-2 defaults,
     * and can be toggled by the Admin via saveActiveWeeks.
     */
    @Column(nullable = false)
    private boolean active = true;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Section getSection() { return section; }
    public void setSection(Section section) { this.section = section; }
    public int getWeekNumber() { return weekNumber; }
    public void setWeekNumber(int weekNumber) { this.weekNumber = weekNumber; }
    public LocalDate getOpenDate() { return openDate; }
    public void setOpenDate(LocalDate openDate) { this.openDate = openDate; }
    public LocalDate getCloseDate() { return closeDate; }
    public void setCloseDate(LocalDate closeDate) { this.closeDate = closeDate; }
    public boolean isClosed() { return closed; }
    public void setClosed(boolean closed) { this.closed = closed; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
