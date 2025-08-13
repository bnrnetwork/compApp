package com.doccompare.dto;

import java.util.List;

public class ComparisonResultDTO {
    
    private String sourceFilename;
    private String targetFilename;
    private List<TextDifference> differences;
    private Double similarityScore;
    private String comparisonType;
    private String status;
    private String message;
    
    public ComparisonResultDTO() {}
    
    public ComparisonResultDTO(String sourceFilename, String targetFilename, 
                              List<TextDifference> differences, Double similarityScore) {
        this.sourceFilename = sourceFilename;
        this.targetFilename = targetFilename;
        this.differences = differences;
        this.similarityScore = similarityScore;
    }
    
    // Getters and Setters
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
    
    public List<TextDifference> getDifferences() {
        return differences;
    }
    
    public void setDifferences(List<TextDifference> differences) {
        this.differences = differences;
    }
    
    public Double getSimilarityScore() {
        return similarityScore;
    }
    
    public void setSimilarityScore(Double similarityScore) {
        this.similarityScore = similarityScore;
    }
    
    public String getComparisonType() {
        return comparisonType;
    }
    
    public void setComparisonType(String comparisonType) {
        this.comparisonType = comparisonType;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public static class TextDifference {
        private String text;
        private String type; // "same", "added", "deleted"
        private int startIndex;
        private int endIndex;
        private double confidence;
        
        public TextDifference() {}
        
        public TextDifference(String text, String type, int startIndex, int endIndex) {
            this.text = text;
            this.type = type;
            this.startIndex = startIndex;
            this.endIndex = endIndex;
        }
        
        // Getters and Setters
        public String getText() {
            return text;
        }
        
        public void setText(String text) {
            this.text = text;
        }
        
        public String getType() {
            return type;
        }
        
        public void setType(String type) {
            this.type = type;
        }
        
        public int getStartIndex() {
            return startIndex;
        }
        
        public void setStartIndex(int startIndex) {
            this.startIndex = startIndex;
        }
        
        public int getEndIndex() {
            return endIndex;
        }
        
        public void setEndIndex(int endIndex) {
            this.endIndex = endIndex;
        }
        
        public double getConfidence() {
            return confidence;
        }
        
        public void setConfidence(double confidence) {
            this.confidence = confidence;
        }
    }
}
