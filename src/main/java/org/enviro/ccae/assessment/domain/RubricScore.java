package org.enviro.ccae.assessment.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "rubric_scores", schema = "ccae")
public class RubricScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "rubric_item_id", nullable = false)
    private Long rubricItemId;

    @Column(name = "score_awarded", nullable = false, precision = 5, scale = 2)
    private BigDecimal scoreAwarded;

    @Column(columnDefinition = "TEXT")
    private String notes;

    public RubricScore() {}

    public RubricScore(Long rubricItemId, BigDecimal scoreAwarded, String notes) {
        this.rubricItemId = rubricItemId;
        this.scoreAwarded = scoreAwarded;
        this.notes = notes;
    }

    public Long getId() { return id; }
    public Long getRubricItemId() { return rubricItemId; }
    public BigDecimal getScoreAwarded() { return scoreAwarded; }
    public String getNotes() { return notes; }
}
