package com.doccompare.service;

import org.apache.commons.io.FilenameUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.io.FileUtils;
import org.apache.poi.hwpf.HWPFDocument;
import org.apache.poi.hwpf.extractor.WordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Service
public class WordDocumentProcessor {
    
    public String extractTextFromWordDocument(MultipartFile file) throws IOException {
        String filename = file.getOriginalFilename();
        if (filename == null) {
            throw new IllegalArgumentException("File name cannot be null");
        }
        
        String extension = FilenameUtils.getExtension(filename).toLowerCase();
        
        try (InputStream inputStream = file.getInputStream()) {
            switch (extension) {
                case "docx":
                    return extractTextFromDocx(inputStream);
                case "doc":
                    return extractTextFromDoc(inputStream);
                default:
                    throw new IllegalArgumentException(
                        String.format("Unsupported file format '%s'. Only .doc and .docx files are supported.", extension));
            }
        }
    }
    
    private String extractTextFromDocx(InputStream inputStream) throws IOException {
        try (XWPFDocument document = new XWPFDocument(inputStream)) {
            StringBuilder text = new StringBuilder();
            List<XWPFParagraph> paragraphs = document.getParagraphs();
            
            for (XWPFParagraph paragraph : paragraphs) {
                String paragraphText = paragraph.getText();
                if (paragraphText != null && !paragraphText.trim().isEmpty()) {
                    text.append(paragraphText).append("\n");
                }
            }
            
            return text.toString().trim();
        }
    }
    
    private String extractTextFromDoc(InputStream inputStream) throws IOException {
        try (HWPFDocument document = new HWPFDocument(inputStream);
             WordExtractor extractor = new WordExtractor(document)) {
            return extractor.getText().trim();
        }
    }
    
    public List<String> extractSentences(String text) {
        List<String> sentences = new ArrayList<>();
        if (text == null || text.trim().isEmpty()) {
            return sentences;
        }
        
        // Simple sentence splitting - can be enhanced with NLP libraries
        String[] splitSentences = text.split("[.!?]+");
        for (String sentence : splitSentences) {
            String trimmed = sentence.trim();
            if (!trimmed.isEmpty()) {
                sentences.add(trimmed);
            }
        }
        
        return sentences;
    }
    
    public List<String> extractParagraphs(String text) {
        List<String> paragraphs = new ArrayList<>();
        if (text == null || text.trim().isEmpty()) {
            return paragraphs;
        }
        
        String[] splitParagraphs = text.split("\n+");
        for (String paragraph : splitParagraphs) {
            String trimmed = paragraph.trim();
            if (!trimmed.isEmpty()) {
                paragraphs.add(trimmed);
            }
        }
        
        return paragraphs;
    }
    
    public boolean isValidWordDocument(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return false;
        }
        
        String filename = file.getOriginalFilename();
        if (filename == null) {
            return false;
        }
        
        String extension = FilenameUtils.getExtension(filename).toLowerCase();
        return "doc".equals(extension) || "docx".equals(extension);
    }
}
