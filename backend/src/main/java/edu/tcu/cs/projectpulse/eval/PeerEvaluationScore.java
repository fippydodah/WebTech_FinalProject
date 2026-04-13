package edu.tcu.cs.projectpulse.eval;

import edu.tcu.cs.projectpulse.rubric.Criterion;
import jakarta.persistence.*;

@Entity
@Table(name = "peer_evaluation_scores")
public class PeerEvaluationScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "evaluation_id")
    private PeerEvaluation evaluation;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "criterion_id")
    private Criterion criterion;

    @Column(nullable = false)
    private double score;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public PeerEvaluation getEvaluation() { return evaluation; }
    public void setEvaluation(PeerEvaluation evaluation) { this.evaluation = evaluation; }
    public Criterion getCriterion() { return criterion; }
    public void setCriterion(Criterion criterion) { this.criterion = criterion; }
    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }
}
