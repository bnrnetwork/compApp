package com.doccompare.service;

import com.doccompare.dto.ComparisonResultDTO;
import com.doccompare.model.DocumentComparison;
import com.doccompare.repository.DocumentComparisonRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;

@Service
public class DocumentComparisonService {
    
    @Autowired
    private WordDocumentProcessor wordDocumentProcessor;
    
    @Autowired
    private PythonIntegrationService pythonIntegrationService;
    
    @Autowired
    private DocumentComparisonRepository documentComparisonRepository;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public ComparisonResultDTO compareDocuments(MultipartFile sourceFile, MultipartFile targetFile, String comparisonType) {
        try {
            // Validate files
            if (!wordDocumentProcessor.isValidWordDocument(sourceFile) || 
                !wordDocumentProcessor.isValidWordDocument(targetFile)) {
                return createErrorResult("Invalid file format. Only .doc and .docx files are supported.");
            }
            
            // Extract text from documents
            String sourceText = wordDocumentProcessor.extractTextFromWordDocument(sourceFile);
            String targetText = wordDocumentProcessor.extractTextFromWordDocument(targetFile);
            
            if (sourceText.trim().isEmpty() || targetText.trim().isEmpty()) {
                return createErrorResult("One or both documents are empty or could not be processed.");
            }
            
            // Perform comparison based on type
            ComparisonResultDTO result = performComparison(sourceText, targetText, comparisonType);
            result.setSourceFilename(sourceFile.getOriginalFilename());
            result.setTargetFilename(targetFile.getOriginalFilename());
            result.setComparisonType(comparisonType);
            result.setStatus("success");
            
            // Save to database
            saveComparisonResult(result, sourceText, targetText);
            
            return result;
            
        } catch (Exception e) {
            return createErrorResult("Error processing documents: " + e.getMessage());
        }
    }
    
    private ComparisonResultDTO performComparison(String sourceText, String targetText, String comparisonType) {
        switch (comparisonType.toLowerCase()) {
            case "sentence":
                return performSentenceComparison(sourceText, targetText);
            case "paragraph":
                return performParagraphComparison(sourceText, targetText);
            case "word":
                return performWordComparison(sourceText, targetText);
            case "semantic":
                return performSemanticComparison(sourceText, targetText);
            default:
                return performBasicComparison(sourceText, targetText);
        }
    }
    
    private ComparisonResultDTO performSentenceComparison(String sourceText, String targetText) {
        List<String> sourceSentences = wordDocumentProcessor.extractSentences(sourceText);
        List<String> targetSentences = wordDocumentProcessor.extractSentences(targetText);
        
        try {
            Map<String, Object> pythonResult = pythonIntegrationService.compareDocumentsWithSentenceTransformers(
                sourceText, targetText, "sentence");
            
            ComparisonResultDTO result = new ComparisonResultDTO();
            result.setSimilarityScore((Double) pythonResult.get("similarity_score"));
            
            // Process differences from Python result
            JsonNode differences = (JsonNode) pythonResult.get("differences");
            List<ComparisonResultDTO.TextDifference> textDifferences = processPythonDifferences(differences);
            result.setDifferences(textDifferences);
            
            return result;
        } catch (Exception e) {
            // Fallback to basic comparison
            return performBasicComparison(sourceText, targetText);
        }
    }
    
    private ComparisonResultDTO performSemanticComparison(String sourceText, String targetText) {
        try {
            Map<String, Object> pythonResult = pythonIntegrationService.compareDocumentsWithSentenceTransformers(
                sourceText, targetText, "semantic");
            
            ComparisonResultDTO result = new ComparisonResultDTO();
            result.setSimilarityScore((Double) pythonResult.get("similarity_score"));
            
            JsonNode differences = (JsonNode) pythonResult.get("differences");
            List<ComparisonResultDTO.TextDifference> textDifferences = processPythonDifferences(differences);
            result.setDifferences(textDifferences);
            
            return result;
        } catch (Exception e) {
            return performBasicComparison(sourceText, targetText);
        }
    }
    
    private ComparisonResultDTO performParagraphComparison(String sourceText, String targetText) {
        List<String> sourceParagraphs = wordDocumentProcessor.extractParagraphs(sourceText);
        List<String> targetParagraphs = wordDocumentProcessor.extractParagraphs(targetText);
        
        List<ComparisonResultDTO.TextDifference> differences = new ArrayList<>();
        double totalSimilarity = 0.0;
        int comparedParagraphs = 0;
        
        // Compare paragraphs
        for (int i = 0; i < Math.max(sourceParagraphs.size(), targetParagraphs.size()); i++) {
            String sourcePara = i < sourceParagraphs.size() ? sourceParagraphs.get(i) : "";
            String targetPara = i < targetParagraphs.size() ? targetParagraphs.get(i) : "";
            
            if (!sourcePara.isEmpty() && !targetPara.isEmpty()) {
                double similarity = calculateBasicSimilarity(sourcePara, targetPara);
                totalSimilarity += similarity;
                comparedParagraphs++;
                
                if (similarity > 0.8) {
                    differences.add(new ComparisonResultDTO.TextDifference(targetPara, "same", 0, targetPara.length()));
                } else {
                    differences.add(new ComparisonResultDTO.TextDifference(targetPara, "modified", 0, targetPara.length()));
                }
            } else if (!targetPara.isEmpty()) {
                differences.add(new ComparisonResultDTO.TextDifference(targetPara, "added", 0, targetPara.length()));
            } else if (!sourcePara.isEmpty()) {
                differences.add(new ComparisonResultDTO.TextDifference(sourcePara, "deleted", 0, sourcePara.length()));
            }
        }
        
        ComparisonResultDTO result = new ComparisonResultDTO();
        result.setDifferences(differences);
        result.setSimilarityScore(comparedParagraphs > 0 ? totalSimilarity / comparedParagraphs : 0.0);
        
        return result;
    }
    
    private ComparisonResultDTO performWordComparison(String sourceText, String targetText) {
        String[] sourceWords = sourceText.toLowerCase().split("\\s+");
        String[] targetWords = targetText.toLowerCase().split("\\s+");
        
        Set<String> sourceWordSet = new HashSet<>(Arrays.asList(sourceWords));
        Set<String> targetWordSet = new HashSet<>(Arrays.asList(targetWords));
        
        List<ComparisonResultDTO.TextDifference> differences = new ArrayList<>();
        
        // Find common words
        Set<String> commonWords = new HashSet<>(sourceWordSet);
        commonWords.retainAll(targetWordSet);
        
        // Find added words
        Set<String> addedWords = new HashSet<>(targetWordSet);
        addedWords.removeAll(sourceWordSet);
        
        // Find deleted words
        Set<String> deletedWords = new HashSet<>(sourceWordSet);
        deletedWords.removeAll(targetWordSet);
        
        // Create differences
        for (String word : commonWords) {
            differences.add(new ComparisonResultDTO.TextDifference(word, "same", 0, word.length()));
        }
        for (String word : addedWords) {
            differences.add(new ComparisonResultDTO.TextDifference(word, "added", 0, word.length()));
        }
        for (String word : deletedWords) {
            differences.add(new ComparisonResultDTO.TextDifference(word, "deleted", 0, word.length()));
        }
        
        double similarity = (double) commonWords.size() / Math.max(sourceWordSet.size(), targetWordSet.size());
        
        ComparisonResultDTO result = new ComparisonResultDTO();
        result.setDifferences(differences);
        result.setSimilarityScore(similarity);
        
        return result;
    }
    
    private ComparisonResultDTO performBasicComparison(String sourceText, String targetText) {
        List<ComparisonResultDTO.TextDifference> differences = new ArrayList<>();
        
        // Simple line-by-line comparison
        String[] sourceLines = sourceText.split("\n");
        String[] targetLines = targetText.split("\n");
        
        int maxLines = Math.max(sourceLines.length, targetLines.length);
        double totalSimilarity = 0.0;
        
        for (int i = 0; i < maxLines; i++) {
            String sourceLine = i < sourceLines.length ? sourceLines[i].trim() : "";
            String targetLine = i < targetLines.length ? targetLines[i].trim() : "";
            
            if (sourceLine.equals(targetLine)) {
                if (!targetLine.isEmpty()) {
                    differences.add(new ComparisonResultDTO.TextDifference(targetLine, "same", 0, targetLine.length()));
                    totalSimilarity += 1.0;
                }
            } else if (!targetLine.isEmpty() && !sourceLine.isEmpty()) {
                differences.add(new ComparisonResultDTO.TextDifference(targetLine, "modified", 0, targetLine.length()));
                totalSimilarity += calculateBasicSimilarity(sourceLine, targetLine);
            } else if (!targetLine.isEmpty()) {
                differences.add(new ComparisonResultDTO.TextDifference(targetLine, "added", 0, targetLine.length()));
            } else if (!sourceLine.isEmpty()) {
                differences.add(new ComparisonResultDTO.TextDifference(sourceLine, "deleted", 0, sourceLine.length()));
            }
        }
        
        ComparisonResultDTO result = new ComparisonResultDTO();
        result.setDifferences(differences);
        result.setSimilarityScore(maxLines > 0 ? totalSimilarity / maxLines : 0.0);
        
        return result;
    }
    
    private List<ComparisonResultDTO.TextDifference> processPythonDifferences(JsonNode differences) {
        List<ComparisonResultDTO.TextDifference> textDifferences = new ArrayList<>();
        
        if (differences != null && differences.isArray()) {
            for (JsonNode diff : differences) {
                ComparisonResultDTO.TextDifference textDiff = new ComparisonResultDTO.TextDifference();
                textDiff.setText(diff.get("text").asText());
                textDiff.setType(diff.get("type").asText());
                textDiff.setStartIndex(diff.get("start_index").asInt());
                textDiff.setEndIndex(diff.get("end_index").asInt());
                if (diff.has("confidence")) {
                    textDiff.setConfidence(diff.get("confidence").asDouble());
                }
                textDifferences.add(textDiff);
            }
        }
        
        return textDifferences;
    }
    
    private double calculateBasicSimilarity(String text1, String text2) {
        if (text1.equals(text2)) return 1.0;
        if (text1.isEmpty() || text2.isEmpty()) return 0.0;
        
        // Simple Jaccard similarity
        Set<String> words1 = new HashSet<>(Arrays.asList(text1.toLowerCase().split("\\s+")));
        Set<String> words2 = new HashSet<>(Arrays.asList(text2.toLowerCase().split("\\s+")));
        
        Set<String> intersection = new HashSet<>(words1);
        intersection.retainAll(words2);
        
        Set<String> union = new HashSet<>(words1);
        union.addAll(words2);
        
        return union.isEmpty() ? 0.0 : (double) intersection.size() / union.size();
    }
    
    private ComparisonResultDTO createErrorResult(String message) {
        ComparisonResultDTO result = new ComparisonResultDTO();
        result.setStatus("error");
        result.setMessage(message);
        result.setDifferences(new ArrayList<>());
        result.setSimilarityScore(0.0);
        return result;
    }
    
    private void saveComparisonResult(ComparisonResultDTO result, String sourceText, String targetText) {
        try {
            DocumentComparison comparison = new DocumentComparison();
            comparison.setSourceFilename(result.getSourceFilename());
            comparison.setTargetFilename(result.getTargetFilename());
            comparison.setComparisonType(result.getComparisonType());
            comparison.setSimilarityScore(result.getSimilarityScore());
            comparison.setComparisonResult(objectMapper.writeValueAsString(result));
            
            documentComparisonRepository.save(comparison);
        } catch (Exception e) {
            // Log error but don't fail the comparison
            System.err.println("Failed to save comparison result: " + e.getMessage());
        }
    }
    
    public List<DocumentComparison> getComparisonHistory() {
        return documentComparisonRepository.findAllOrderByCreatedAtDesc();
    }
    
    public DocumentComparison getComparisonById(Long id) {
        return documentComparisonRepository.findById(id).orElse(null);
    }
}
