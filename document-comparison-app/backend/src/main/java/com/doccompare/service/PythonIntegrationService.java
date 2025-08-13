package com.doccompare.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
public class PythonIntegrationService {
    
    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    
    @Value("${python.service.url:http://localhost:5000}")
    private String pythonServiceUrl;
    
    @Value("${python.script.path:python-scripts}")
    private String pythonScriptPath;
    
    public PythonIntegrationService() {
        this.webClient = WebClient.builder().build();
        this.objectMapper = new ObjectMapper();
    }
    
    public Map<String, Object> compareDocumentsWithSentenceTransformers(String sourceText, String targetText, String comparisonType) {
        try {
            // First try to use Python Flask service if available
            return callPythonFlaskService(sourceText, targetText, comparisonType);
        } catch (Exception e) {
            // Fallback to direct Python script execution
            return executeDirectPythonScript(sourceText, targetText, comparisonType);
        }
    }
    
    private Map<String, Object> callPythonFlaskService(String sourceText, String targetText, String comparisonType) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("source_text", sourceText);
        requestBody.put("target_text", targetText);
        requestBody.put("comparison_type", comparisonType);
        
        try {
            Mono<String> response = webClient.post()
                    .uri(pythonServiceUrl + "/compare")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class);
            
            String responseBody = response.block();
            JsonNode jsonNode = objectMapper.readTree(responseBody);
            
            Map<String, Object> result = new HashMap<>();
            result.put("similarity_score", jsonNode.get("similarity_score").asDouble());
            result.put("differences", jsonNode.get("differences"));
            result.put("status", "success");
            
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Failed to call Python Flask service: " + e.getMessage(), e);
        }
    }
    
    private Map<String, Object> executeDirectPythonScript(String sourceText, String targetText, String comparisonType) {
        try {
            // Create temporary files for input
            String scriptPath = pythonScriptPath + "/document_comparison.py";
            
            ProcessBuilder processBuilder = new ProcessBuilder(
                "python", scriptPath, 
                "--source", sourceText,
                "--target", targetText,
                "--type", comparisonType
            );
            
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();
            
            // Read the output
            StringBuilder output = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    output.append(line).append("\n");
                }
            }
            
            // Wait for the process to complete
            boolean finished = process.waitFor(30, TimeUnit.SECONDS);
            if (!finished) {
                process.destroyForcibly();
                throw new RuntimeException("Python script execution timed out");
            }
            
            if (process.exitValue() != 0) {
                throw new RuntimeException("Python script failed with exit code: " + process.exitValue() + 
                                         "\nOutput: " + output.toString());
            }
            
            // Parse the JSON output
            JsonNode jsonNode = objectMapper.readTree(output.toString());
            Map<String, Object> result = new HashMap<>();
            result.put("similarity_score", jsonNode.get("similarity_score").asDouble());
            result.put("differences", jsonNode.get("differences"));
            result.put("status", "success");
            
            return result;
            
        } catch (IOException | InterruptedException e) {
            throw new RuntimeException("Failed to execute Python script: " + e.getMessage(), e);
        }
    }
    
    public boolean isPythonServiceAvailable() {
        try {
            Mono<String> response = webClient.get()
                    .uri(pythonServiceUrl + "/health")
                    .retrieve()
                    .bodyToMono(String.class);
            
            String responseBody = response.block();
            return responseBody != null && responseBody.contains("healthy");
        } catch (Exception e) {
            return false;
        }
    }
    
    public Map<String, Object> getSentenceSimilarities(List<String> sourceSentences, List<String> targetSentences) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("source_sentences", sourceSentences);
        requestBody.put("target_sentences", targetSentences);
        
        try {
            Mono<String> response = webClient.post()
                    .uri(pythonServiceUrl + "/sentence-similarity")
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(String.class);
            
            String responseBody = response.block();
            return objectMapper.readValue(responseBody, Map.class);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get sentence similarities: " + e.getMessage(), e);
        }
    }
}
