package org.enviro.ccae.assignment.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "rubric_items", schema = "ccae")
public class RubricItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    private String criterion;

    @Column(name = "max_score", nullable = false)
    private Integer maxScore;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal weight = BigDecimal.valueOf(1.00);

    public RubricItem() {}

    public RubricItem(String category, String criterion, Integer maxScore, BigDecimal weight) {
        this.category = category;
        this.criterion = criterion;
        this.maxScore = maxScore;
        this.weight = weight;
    }

    public Long getId() { return id; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getCriterion() { return criterion; }
    public void setCriterion(String criterion) { this.criterion = criterion; }
    public Integer getMaxScore() { return maxScore; }
    public void setMaxScore(Integer maxScore) { this.maxScore = maxScore; }
    public BigDecimal getWeight() { return weight; }
    public void setWeight(BigDecimal weight) { this.weight = weight; }
}
