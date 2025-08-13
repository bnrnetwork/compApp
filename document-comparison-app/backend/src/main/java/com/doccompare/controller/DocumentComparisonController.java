package com.doccompare.controller;

import com.doccompare.dto.ComparisonResultDTO;
import com.doccompare.model.DocumentComparison;
import com.doccompare.service.DocumentComparisonService;
import com.doccompare.service.PythonIntegrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/documents")
@CrossOrigin(origins = "http://localhost:4200")
public class DocumentComparisonController {
    
    @Autowired
    private DocumentComparisonService documentComparisonService;
    
    @Autowired
    private PythonIntegrationService pythonIntegrationService;
    
    @PostMapping("/compare")
    public ResponseEntity<ComparisonResultDTO> compareDocuments(
            @RequestParam("sourceFile") MultipartFile sourceFile,
            @RequestParam("targetFile") MultipartFile targetFile,
            @RequestParam(value = "comparisonType", defaultValue = "basic") String comparisonType) {
        
        try {
            // Validate input
            if (sourceFile.isEmpty() || targetFile.isEmpty()) {
                ComparisonResultDTO errorResult = new ComparisonResultDTO();
                errorResult.setStatus("error");
                errorResult.setMessage("Both source and target files are required");
                return ResponseEntity.badRequest().body(errorResult);
            }
            
            ComparisonResultDTO result = documentComparisonService.compareDocuments(
                sourceFile, targetFile, comparisonType);
            
            if ("error".equals(result.getStatus())) {
                return ResponseEntity.badRequest().body(result);
            }
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            ComparisonResultDTO errorResult = new ComparisonResultDTO();
            errorResult.setStatus("error");
            errorResult.setMessage("Internal server error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResult);
        }
    }
    
    @GetMapping("/comparison-types")
    public ResponseEntity<Map<String, Object>> getComparisonTypes() {
        Map<String, Object> response = new HashMap<>();
        Map<String, String> types = new HashMap<>();
        
        types.put("basic", "Basic Line-by-Line Comparison");
        types.put("word", "Word-Level Comparison");
        types.put("sentence", "Sentence-Level Comparison with AI");
        types.put("paragraph", "Paragraph-Level Comparison");
        types.put("semantic", "Semantic Comparison with LLM");
        
        response.put("types", types);
        response.put("default", "basic");
        response.put("recommended", "semantic");
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/history")
    public ResponseEntity<List<DocumentComparison>> getComparisonHistory() {
        try {
            List<DocumentComparison> history = documentComparisonService.getComparisonHistory();
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/history/{id}")
    public ResponseEntity<DocumentComparison> getComparisonById(@PathVariable Long id) {
        try {
            DocumentComparison comparison = documentComparisonService.getComparisonById(id);
            if (comparison != null) {
                return ResponseEntity.ok(comparison);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "healthy");
        health.put("service", "Document Comparison API");
        health.put("timestamp", System.currentTimeMillis());
        
        // Check Python service availability
        boolean pythonServiceAvailable = pythonIntegrationService.isPythonServiceAvailable();
        health.put("python_service", pythonServiceAvailable ? "available" : "unavailable");
        
        Map<String, String> features = new HashMap<>();
        features.put("basic_comparison", "available");
        features.put("word_comparison", "available");
        features.put("paragraph_comparison", "available");
        features.put("sentence_comparison", pythonServiceAvailable ? "available" : "limited");
        features.put("semantic_comparison", pythonServiceAvailable ? "available" : "limited");
        
        health.put("features", features);
        
        return ResponseEntity.ok(health);
    }
    
    @PostMapping("/upload-test")
    public ResponseEntity<Map<String, Object>> testFileUpload(
            @RequestParam("file") MultipartFile file) {
        
        Map<String, Object> response = new HashMap<>();
        
        if (file.isEmpty()) {
            response.put("status", "error");
            response.put("message", "No file uploaded");
            return ResponseEntity.badRequest().body(response);
        }
        
        response.put("status", "success");
        response.put("filename", file.getOriginalFilename());
        response.put("size", file.getSize());
        response.put("contentType", file.getContentType());
        
        // Check if it's a valid Word document
        String filename = file.getOriginalFilename();
        boolean isValidWordDoc = filename != null && 
            (filename.toLowerCase().endsWith(".doc") || filename.toLowerCase().endsWith(".docx"));
        
        response.put("isValidWordDocument", isValidWordDoc);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/supported-formats")
    public ResponseEntity<Map<String, Object>> getSupportedFormats() {
        Map<String, Object> response = new HashMap<>();
        
        String[] supportedFormats = {".doc", ".docx"};
        response.put("formats", supportedFormats);
        response.put("maxFileSize", "10MB");
        response.put("description", "Microsoft Word documents only");
        
        return ResponseEntity.ok(response);
    }
}
