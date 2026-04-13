package edu.tcu.cs.projectpulse.war;

import edu.tcu.cs.projectpulse.team.Team;
import edu.tcu.cs.projectpulse.user.User;
import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "weekly_activity_reports",
        uniqueConstraints = @UniqueConstraint(columnNames = {"author_id", "weekNumber"}))
public class WeeklyActivityReport {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "author_id")
    private User author;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "team_id")
    private Team team;

    @Column(nullable = false)
    private int weekNumber;

    @Column(length = 5000, nullable = false)
    private String accomplishments;

    @Column(length = 5000)
    private String plans;

    @Column(length = 5000)
    private String issues;

    private Double hoursSpent;

    @Column(nullable = false)
    private Instant submittedAt = Instant.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getAuthor() { return author; }
    public void setAuthor(User author) { this.author = author; }
    public Team getTeam() { return team; }
    public void setTeam(Team team) { this.team = team; }
    public int getWeekNumber() { return weekNumber; }
    public void setWeekNumber(int weekNumber) { this.weekNumber = weekNumber; }
    public String getAccomplishments() { return accomplishments; }
    public void setAccomplishments(String accomplishments) { this.accomplishments = accomplishments; }
    public String getPlans() { return plans; }
    public void setPlans(String plans) { this.plans = plans; }
    public String getIssues() { return issues; }
    public void setIssues(String issues) { this.issues = issues; }
    public Double getHoursSpent() { return hoursSpent; }
    public void setHoursSpent(Double hoursSpent) { this.hoursSpent = hoursSpent; }
    public Instant getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(Instant submittedAt) { this.submittedAt = submittedAt; }
}
