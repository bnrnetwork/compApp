#!/usr/bin/env python3
"""
Test cases for Document Comparison functionality
"""

import unittest
import json
import sys
import os
from unittest.mock import patch, MagicMock
import tempfile

# Add the current directory to the path so we can import document_comparison
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from document_comparison import DocumentComparator


class TestDocumentComparator(unittest.TestCase):
    """Test cases for DocumentComparator class"""

    def setUp(self):
        """Set up test fixtures before each test method."""
        self.comparator = DocumentComparator()
        self.sample_text1 = "This is a test document. It has multiple sentences."
        self.sample_text2 = "This is a test document. It has multiple sentences and more content."
        self.empty_text = ""
        self.single_sentence = "This is a single sentence."

    def test_initialization(self):
        """Test DocumentComparator initialization."""
        self.assertIsNotNone(self.comparator)
        # Test that model is initialized if sentence transformers are available
        # Note: This depends on whether the dependencies are installed
        from document_comparison import SENTENCE_TRANSFORMERS_AVAILABLE
        if SENTENCE_TRANSFORMERS_AVAILABLE:
            self.assertIsNotNone(self.comparator.model)
        else:
            self.assertIsNone(self.comparator.model)

    def test_split_into_sentences(self):
        """Test sentence splitting functionality."""
        text = "This is sentence one. This is sentence two! Is this sentence three?"
        sentences = self.comparator.split_into_sentences(text)
        self.assertEqual(len(sentences), 3)
        self.assertEqual(sentences[0], "This is sentence one")
        self.assertEqual(sentences[1], "This is sentence two")
        self.assertEqual(sentences[2], "Is this sentence three")

    def test_split_into_sentences_empty(self):
        """Test sentence splitting with empty text."""
        sentences = self.comparator.split_into_sentences(self.empty_text)
        self.assertEqual(len(sentences), 0)

    def test_split_into_paragraphs(self):
        """Test paragraph splitting functionality."""
        text = "Paragraph one.\n\nParagraph two.\n\nParagraph three."
        paragraphs = self.comparator.split_into_paragraphs(text)
        self.assertEqual(len(paragraphs), 3)
        self.assertEqual(paragraphs[0], "Paragraph one.")
        self.assertEqual(paragraphs[1], "Paragraph two.")
        self.assertEqual(paragraphs[2], "Paragraph three.")

    def test_split_into_paragraphs_empty(self):
        """Test paragraph splitting with empty text."""
        paragraphs = self.comparator.split_into_paragraphs(self.empty_text)
        self.assertEqual(len(paragraphs), 0)

    def test_calculate_basic_similarity(self):
        """Test basic similarity calculation."""
        text1 = "This is a test"
        text2 = "This is a test"
        similarity = self.comparator.calculate_basic_similarity(text1, text2)
        self.assertEqual(similarity, 1.0)

        text3 = "This is a test"
        text4 = "This is different"
        similarity = self.comparator.calculate_basic_similarity(text3, text4)
        self.assertLess(similarity, 1.0)
        self.assertGreater(similarity, 0.0)

    def test_calculate_basic_similarity_case_insensitive(self):
        """Test that basic similarity is case insensitive."""
        text1 = "This Is A Test"
        text2 = "this is a test"
        similarity = self.comparator.calculate_basic_similarity(text1, text2)
        self.assertEqual(similarity, 1.0)

    def test_compare_documents_basic(self):
        """Test basic document comparison."""
        result = self.comparator.compare_documents(self.sample_text1, self.sample_text2, "basic")
        
        self.assertIn("similarity_score", result)
        self.assertIn("differences", result)
        self.assertIn("comparison_type", result)
        self.assertEqual(result["comparison_type"], "basic")
        self.assertIsInstance(result["similarity_score"], float)
        self.assertIsInstance(result["differences"], list)

    def test_compare_documents_sentence(self):
        """Test sentence-level document comparison."""
        result = self.comparator.compare_documents(self.sample_text1, self.sample_text2, "sentence")
        
        self.assertIn("similarity_score", result)
        self.assertIn("differences", result)
        self.assertIn("comparison_type", result)
        self.assertIn("total_sentences_compared", result)
        self.assertEqual(result["comparison_type"], "sentence")
        self.assertIsInstance(result["similarity_score"], float)
        self.assertIsInstance(result["differences"], list)

    def test_compare_documents_paragraph(self):
        """Test paragraph-level document comparison."""
        text1 = "Paragraph 1.\n\nParagraph 2."
        text2 = "Paragraph 1.\n\nParagraph 2 modified.\n\nParagraph 3."
        
        result = self.comparator.compare_documents(text1, text2, "paragraph")
        
        self.assertIn("similarity_score", result)
        self.assertIn("differences", result)
        self.assertIn("comparison_type", result)
        self.assertIn("total_paragraphs_compared", result)
        self.assertEqual(result["comparison_type"], "paragraph")

    def test_compare_documents_semantic(self):
        """Test semantic document comparison."""
        result = self.comparator.compare_documents(self.sample_text1, self.sample_text2, "semantic")
        
        self.assertIn("similarity_score", result)
        self.assertIn("differences", result)
        self.assertIn("comparison_type", result)
        self.assertEqual(result["comparison_type"], "semantic")
        
        # If sentence transformers are available, check for additional fields
        from document_comparison import SENTENCE_TRANSFORMERS_AVAILABLE
        if SENTENCE_TRANSFORMERS_AVAILABLE:
            self.assertIn("document_similarity", result)
            self.assertIn("sentence_details", result)

    def test_compare_documents_invalid_type(self):
        """Test comparison with invalid type defaults to basic."""
        result = self.comparator.compare_documents(self.sample_text1, self.sample_text2, "invalid")
        
        self.assertEqual(result["comparison_type"], "basic")

    def test_compare_empty_documents(self):
        """Test comparison with empty documents."""
        result = self.comparator.compare_documents(self.empty_text, self.empty_text, "basic")
        self.assertEqual(result["similarity_score"], 1.0)
        self.assertEqual(len(result["differences"]), 0)

    def test_compare_identical_documents(self):
        """Test comparison of identical documents."""
        result = self.comparator.compare_documents(self.sample_text1, self.sample_text1, "basic")
        self.assertEqual(result["similarity_score"], 1.0)
        
        # All differences should be marked as "same"
        for diff in result["differences"]:
            if diff["text"].strip():
                self.assertEqual(diff["type"], "same")
                self.assertEqual(diff["confidence"], 1.0)

    def test_compare_completely_different_documents(self):
        """Test comparison of completely different documents."""
        text1 = "This is about cats and dogs."
        text2 = "The weather is sunny today."
        
        result = self.comparator.compare_documents(text1, text2, "basic")
        self.assertLess(result["similarity_score"], 1.0)

    def test_sentence_similarity_with_model(self):
        """Test sentence similarity calculation with sentence transformer model."""
        sent1 = "The cat is on the mat"
        sent2 = "A cat is sitting on the mat"
        
        # Test with model if available
        from document_comparison import SENTENCE_TRANSFORMERS_AVAILABLE
        if SENTENCE_TRANSFORMERS_AVAILABLE and self.comparator.model:
            similarity = self.comparator.calculate_sentence_similarity(sent1, sent2)
            self.assertIsInstance(similarity, float)
            self.assertGreaterEqual(similarity, 0.0)
            self.assertLessEqual(similarity, 1.0)
        else:
            # Test fallback to basic similarity
            similarity = self.comparator.calculate_sentence_similarity(sent1, sent2)
            self.assertIsInstance(similarity, float)

    def test_differences_structure(self):
        """Test that differences have correct structure."""
        result = self.comparator.compare_documents(self.sample_text1, self.sample_text2, "basic")
        
        for diff in result["differences"]:
            self.assertIn("text", diff)
            self.assertIn("type", diff)
            self.assertIn("start_index", diff)
            self.assertIn("end_index", diff)
            self.assertIn("confidence", diff)
            self.assertIn(diff["type"], ["same", "added", "deleted", "modified"])

    def test_json_serialization(self):
        """Test that results can be serialized to JSON."""
        result = self.comparator.compare_documents(self.sample_text1, self.sample_text2, "basic")
        
        # Should not raise an exception
        json_str = json.dumps(result)
        self.assertIsInstance(json_str, str)
        
        # Should be able to parse back
        parsed = json.loads(json_str)
        self.assertEqual(parsed["comparison_type"], "basic")

    def test_large_document_comparison(self):
        """Test comparison with larger documents."""
        large_text1 = "This is a test. " * 100
        large_text2 = "This is a test. " * 90 + "This is different. " * 10
        
        result = self.comparator.compare_documents(large_text1, large_text2, "basic")
        self.assertIn("similarity_score", result)
        self.assertIn("differences", result)
        self.assertGreater(len(result["differences"]), 0)

    def test_special_characters_handling(self):
        """Test handling of special characters."""
        text1 = "Test with special chars: @#$%^&*()"
        text2 = "Test with special chars: @#$%^&*()"
        
        result = self.comparator.compare_documents(text1, text2, "basic")
        self.assertEqual(result["similarity_score"], 1.0)

    def test_unicode_handling(self):
        """Test handling of unicode characters."""
        text1 = "Hello 世界 🌍"
        text2 = "Hello 世界 🌍"
        
        result = self.comparator.compare_documents(text1, text2, "basic")
        self.assertEqual(result["similarity_score"], 1.0)


class TestDocumentComparisonIntegration(unittest.TestCase):
    """Integration tests for document comparison functionality."""

    def setUp(self):
        """Set up test fixtures."""
        self.comparator = DocumentComparator()

    def test_end_to_end_comparison_workflow(self):
        """Test complete document comparison workflow."""
        source_doc = """
        This is the source document.
        It contains multiple paragraphs.
        
        This is the second paragraph.
        It has some content.
        """
        
        target_doc = """
        This is the source document.
        It contains multiple paragraphs.
        
        This is the second paragraph.
        It has some modified content here.
        """
        
        # Perform comparison
        result = self.comparator.compare_documents(source_doc, target_doc, "sentence")
        
        # Verify structure
        self.assertIn("similarity_score", result)
        self.assertIn("differences", result)
        self.assertIn("comparison_type", result)
        
        # Verify we have differences
        self.assertGreater(len(result["differences"]), 0)
        
        # Check for modified content
        modified_diffs = [d for d in result["differences"] if d["type"] == "modified"]
        self.assertGreater(len(modified_diffs), 0)

    def test_file_based_comparison(self):
        """Test comparison using temporary files."""
        with tempfile.NamedTemporaryFile(mode='w', suffix='.txt', delete=False) as f1:
            f1.write("This is file one content.\nIt has two lines.")
            file1_path = f1.name
        
        with tempfile.NamedTemporaryFile(mode='w', suffix='.txt', delete=False) as f2:
            f2.write("This is file two content.\nIt has three lines.\nAdditional content.")
            file2_path = f2.name
        
        try:
            # Read files and compare
            with open(file1_path, 'r') as f1, open(file2_path, 'r') as f2:
                content1 = f1.read()
                content2 = f2.read()
            
            result = self.comparator.compare_documents(content1, content2, "basic")
            
            self.assertIn("similarity_score", result)
            self.assertIn("differences", result)
            self.assertGreater(len(result["differences"]), 0)
            
        finally:
            # Clean up
            os.unlink(file1_path)
            os.unlink(file2_path)


if __name__ == '__main__':
    # Run the tests
    unittest.main(verbosity=2)
