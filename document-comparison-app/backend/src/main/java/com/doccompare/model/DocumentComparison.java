package com.doccompare.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "document_comparisons")
public class DocumentComparison {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "source_filename")
    private String sourceFilename;
    
    @Column(name = "target_filename")
    private String targetFilename;
    
    @Column(name = "comparison_result", columnDefinition = "TEXT")
    private String comparisonResult;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "comparison_type")
    private String comparisonType;
    
    @Column(name = "similarity_score")
    private Double similarityScore;
    
    public DocumentComparison() {
        this.createdAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getSourceFilename() {
        return sourceFilename;
    }
    
    public void setSourceFilename(String sourceFilename) {
        this.sourceFilename = sourceFilename;
    }
    
    public String getTargetFilename() {
        return targetFilename;
    }
    
    public void setTargetFilename(String targetFilename) {
        this.targetFilename = targetFilename;
    }
    
    public String getComparisonResult() {
        return comparisonResult;
    }
    
    public void setComparisonResult(String comparisonResult) {
        this.comparisonResult = comparisonResult;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public String getComparisonType() {
        return comparisonType;
    }
    
    public void setComparisonType(String comparisonType) {
        this.comparisonType = comparisonType;
    }
    
    public Double getSimilarityScore() {
        return similarityScore;
    }
    
    public void setSimilarityScore(Double similarityScore) {
        this.similarityScore = similarityScore;
    }
}
