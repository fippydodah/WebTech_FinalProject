package edu.tcu.cs.projectpulse.eval;

import edu.tcu.cs.projectpulse.team.Team;
import edu.tcu.cs.projectpulse.user.User;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "peer_evaluations",
        uniqueConstraints = @UniqueConstraint(columnNames = {"evaluator_id", "evaluatee_id", "weekNumber"}))
public class PeerEvaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "evaluator_id")
    private User evaluator;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "evaluatee_id")
    private User evaluatee;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "team_id")
    private Team team;

    @Column(nullable = false)
    private int weekNumber;

    @Column(length = 5000)
    private String publicComments;

    /** Visible to instructor only (BR-5 / UC-28). */
    @Column(length = 5000)
    private String privateComments;

    @Column(nullable = false)
    private Instant submittedAt = Instant.now();

    @OneToMany(mappedBy = "evaluation", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private Set<PeerEvaluationScore> scores = new HashSet<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public User getEvaluator() { return evaluator; }
    public void setEvaluator(User evaluator) { this.evaluator = evaluator; }
    public User getEvaluatee() { return evaluatee; }
    public void setEvaluatee(User evaluatee) { this.evaluatee = evaluatee; }
    public Team getTeam() { return team; }
    public void setTeam(Team team) { this.team = team; }
    public int getWeekNumber() { return weekNumber; }
    public void setWeekNumber(int weekNumber) { this.weekNumber = weekNumber; }
    public String getPublicComments() { return publicComments; }
    public void setPublicComments(String publicComments) { this.publicComments = publicComments; }
    public String getPrivateComments() { return privateComments; }
    public void setPrivateComments(String privateComments) { this.privateComments = privateComments; }
    public Instant getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(Instant submittedAt) { this.submittedAt = submittedAt; }
    public Set<PeerEvaluationScore> getScores() { return scores; }
    public void setScores(Set<PeerEvaluationScore> scores) { this.scores = scores; }

    public void addScore(PeerEvaluationScore s) {
        s.setEvaluation(this);
        scores.add(s);
    }
}
