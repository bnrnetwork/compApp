#!/usr/bin/env python3
"""
Document Comparison using Sentence Transformers and LLM
"""

import json
import sys
import argparse
from typing import List, Dict, Any
import difflib
import re

try:
    from sentence_transformers import SentenceTransformer
    import numpy as np
    from sklearn.metrics.pairwise import cosine_similarity
    SENTENCE_TRANSFORMERS_AVAILABLE = True
except ImportError:
    SENTENCE_TRANSFORMERS_AVAILABLE = False

try:
    import openai
    OPENAI_AVAILABLE = True
except ImportError:
    OPENAI_AVAILABLE = False

class DocumentComparator:
    def __init__(self):
        self.model = None
        if SENTENCE_TRANSFORMERS_AVAILABLE:
            try:
                # Use a lightweight model for better performance
                self.model = SentenceTransformer('all-MiniLM-L6-v2')
            except Exception as e:
                print(f"Warning: Could not load sentence transformer model: {e}", file=sys.stderr)
    
    def split_into_sentences(self, text: str) -> List[str]:
        """Split text into sentences using regex"""
        sentences = re.split(r'[.!?]+', text)
        return [s.strip() for s in sentences if s.strip()]
    
    def split_into_paragraphs(self, text: str) -> List[str]:
        """Split text into paragraphs"""
        paragraphs = text.split('\n\n')
        return [p.strip() for p in paragraphs if p.strip()]
    
    def calculate_sentence_similarity(self, sent1: str, sent2: str) -> float:
        """Calculate similarity between two sentences"""
        if not self.model:
            return self.calculate_basic_similarity(sent1, sent2)
        
        try:
            embeddings = self.model.encode([sent1, sent2])
            similarity = cosine_similarity([embeddings[0]], [embeddings[1]])[0][0]
            return float(similarity)
        except Exception:
            return self.calculate_basic_similarity(sent1, sent2)
    
    def calculate_basic_similarity(self, text1: str, text2: str) -> float:
        """Basic similarity using difflib"""
        return difflib.SequenceMatcher(None, text1.lower(), text2.lower()).ratio()
    
    def compare_documents(self, source_text: str, target_text: str, comparison_type: str = "sentence") -> Dict[str, Any]:
        """Main comparison function"""
        if comparison_type == "sentence":
            return self.compare_sentences(source_text, target_text)
        elif comparison_type == "paragraph":
            return self.compare_paragraphs(source_text, target_text)
        elif comparison_type == "semantic":
            return self.semantic_comparison(source_text, target_text)
        else:
            return self.basic_comparison(source_text, target_text)
    
    def compare_sentences(self, source_text: str, target_text: str) -> Dict[str, Any]:
        """Compare documents at sentence level"""
        source_sentences = self.split_into_sentences(source_text)
        target_sentences = self.split_into_sentences(target_text)
        
        differences = []
        total_similarity = 0.0
        compared_sentences = 0
        
        # Use difflib to find matching sentences
        matcher = difflib.SequenceMatcher(None, source_sentences, target_sentences)
        
        for tag, i1, i2, j1, j2 in matcher.get_opcodes():
            if tag == 'equal':
                # Sentences are the same
                for i in range(j1, j2):
                    if i < len(target_sentences):
                        differences.append({
                            "text": target_sentences[i],
                            "type": "same",
                            "start_index": 0,
                            "end_index": len(target_sentences[i]),
                            "confidence": 1.0
                        })
                        total_similarity += 1.0
                        compared_sentences += 1
            
            elif tag == 'replace':
                # Sentences are different
                for i in range(max(i2-i1, j2-j1)):
                    source_sent = source_sentences[i1+i] if i1+i < i2 and i1+i < len(source_sentences) else ""
                    target_sent = target_sentences[j1+i] if j1+i < j2 and j1+i < len(target_sentences) else ""
                    
                    if target_sent:
                        similarity = self.calculate_sentence_similarity(source_sent, target_sent) if source_sent else 0.0
                        diff_type = "same" if similarity > 0.8 else "modified"
                        
                        differences.append({
                            "text": target_sent,
                            "type": diff_type,
                            "start_index": 0,
                            "end_index": len(target_sent),
                            "confidence": similarity
                        })
                        total_similarity += similarity
                        compared_sentences += 1
            
            elif tag == 'insert':
                # New sentences in target
                for i in range(j1, j2):
                    if i < len(target_sentences):
                        differences.append({
                            "text": target_sentences[i],
                            "type": "added",
                            "start_index": 0,
                            "end_index": len(target_sentences[i]),
                            "confidence": 0.0
                        })
            
            elif tag == 'delete':
                # Sentences deleted from source
                for i in range(i1, i2):
                    if i < len(source_sentences):
                        differences.append({
                            "text": source_sentences[i],
                            "type": "deleted",
                            "start_index": 0,
                            "end_index": len(source_sentences[i]),
                            "confidence": 0.0
                        })
        
        overall_similarity = total_similarity / max(compared_sentences, 1) if compared_sentences > 0 else 0.0
        
        return {
            "similarity_score": overall_similarity,
            "differences": differences,
            "comparison_type": "sentence",
            "total_sentences_compared": compared_sentences
        }
    
    def compare_paragraphs(self, source_text: str, target_text: str) -> Dict[str, Any]:
        """Compare documents at paragraph level"""
        source_paragraphs = self.split_into_paragraphs(source_text)
        target_paragraphs = self.split_into_paragraphs(target_text)
        
        differences = []
        total_similarity = 0.0
        compared_paragraphs = 0
        
        matcher = difflib.SequenceMatcher(None, source_paragraphs, target_paragraphs)
        
        for tag, i1, i2, j1, j2 in matcher.get_opcodes():
            if tag == 'equal':
                for i in range(j1, j2):
                    if i < len(target_paragraphs):
                        differences.append({
                            "text": target_paragraphs[i],
                            "type": "same",
                            "start_index": 0,
                            "end_index": len(target_paragraphs[i]),
                            "confidence": 1.0
                        })
                        total_similarity += 1.0
                        compared_paragraphs += 1
            
            elif tag == 'replace':
                for i in range(max(i2-i1, j2-j1)):
                    source_para = source_paragraphs[i1+i] if i1+i < i2 and i1+i < len(source_paragraphs) else ""
                    target_para = target_paragraphs[j1+i] if j1+i < j2 and j1+i < len(target_paragraphs) else ""
                    
                    if target_para:
                        similarity = self.calculate_sentence_similarity(source_para, target_para) if source_para else 0.0
                        diff_type = "same" if similarity > 0.8 else "modified"
                        
                        differences.append({
                            "text": target_para,
                            "type": diff_type,
                            "start_index": 0,
                            "end_index": len(target_para),
                            "confidence": similarity
                        })
                        total_similarity += similarity
                        compared_paragraphs += 1
            
            elif tag == 'insert':
                for i in range(j1, j2):
                    if i < len(target_paragraphs):
                        differences.append({
                            "text": target_paragraphs[i],
                            "type": "added",
                            "start_index": 0,
                            "end_index": len(target_paragraphs[i]),
                            "confidence": 0.0
                        })
            
            elif tag == 'delete':
                for i in range(i1, i2):
                    if i < len(source_paragraphs):
                        differences.append({
                            "text": source_paragraphs[i],
                            "type": "deleted",
                            "start_index": 0,
                            "end_index": len(source_paragraphs[i]),
                            "confidence": 0.0
                        })
        
        overall_similarity = total_similarity / max(compared_paragraphs, 1) if compared_paragraphs > 0 else 0.0
        
        return {
            "similarity_score": overall_similarity,
            "differences": differences,
            "comparison_type": "paragraph",
            "total_paragraphs_compared": compared_paragraphs
        }
    
    def semantic_comparison(self, source_text: str, target_text: str) -> Dict[str, Any]:
        """Semantic comparison using sentence transformers"""
        if not self.model:
            return self.basic_comparison(source_text, target_text)
        
        try:
            # Get embeddings for entire documents
            embeddings = self.model.encode([source_text, target_text])
            overall_similarity = cosine_similarity([embeddings[0]], [embeddings[1]])[0][0]
            
            # Also do sentence-level comparison for detailed differences
            sentence_result = self.compare_sentences(source_text, target_text)
            
            return {
                "similarity_score": float(overall_similarity),
                "differences": sentence_result["differences"],
                "comparison_type": "semantic",
                "document_similarity": float(overall_similarity),
                "sentence_details": sentence_result
            }
        except Exception as e:
            print(f"Error in semantic comparison: {e}", file=sys.stderr)
            return self.basic_comparison(source_text, target_text)
    
    def basic_comparison(self, source_text: str, target_text: str) -> Dict[str, Any]:
        """Basic text comparison"""
        similarity = self.calculate_basic_similarity(source_text, target_text)
        
        # Simple line-by-line comparison
        source_lines = source_text.split('\n')
        target_lines = target_text.split('\n')
        
        differences = []
        matcher = difflib.SequenceMatcher(None, source_lines, target_lines)
        
        for tag, i1, i2, j1, j2 in matcher.get_opcodes():
            if tag == 'equal':
                for i in range(j1, j2):
                    if i < len(target_lines) and target_lines[i].strip():
                        differences.append({
                            "text": target_lines[i],
                            "type": "same",
                            "start_index": 0,
                            "end_index": len(target_lines[i]),
                            "confidence": 1.0
                        })
            elif tag == 'insert':
                for i in range(j1, j2):
                    if i < len(target_lines) and target_lines[i].strip():
                        differences.append({
                            "text": target_lines[i],
                            "type": "added",
                            "start_index": 0,
                            "end_index": len(target_lines[i]),
                            "confidence": 0.0
                        })
            elif tag == 'delete':
                for i in range(i1, i2):
                    if i < len(source_lines) and source_lines[i].strip():
                        differences.append({
                            "text": source_lines[i],
                            "type": "deleted",
                            "start_index": 0,
                            "end_index": len(source_lines[i]),
                            "confidence": 0.0
                        })
            elif tag == 'replace':
                for i in range(max(i2-i1, j2-j1)):
                    if j1+i < len(target_lines) and target_lines[j1+i].strip():
                        differences.append({
                            "text": target_lines[j1+i],
                            "type": "modified",
                            "start_index": 0,
                            "end_index": len(target_lines[j1+i]),
                            "confidence": 0.5
                        })
        
        return {
            "similarity_score": similarity,
            "differences": differences,
            "comparison_type": "basic"
        }

def main():
    parser = argparse.ArgumentParser(description='Compare documents using Sentence Transformers')
    parser.add_argument('--source', required=True, help='Source document text')
    parser.add_argument('--target', required=True, help='Target document text')
    parser.add_argument('--type', default='sentence', choices=['sentence', 'paragraph', 'semantic', 'basic'],
                       help='Comparison type')
    
    args = parser.parse_args()
    
    comparator = DocumentComparator()
    result = comparator.compare_documents(args.source, args.target, args.type)
    
    print(json.dumps(result, indent=2))

if __name__ == "__main__":
    main()
