#!/usr/bin/env python3
"""
Flask service for document comparison using Sentence Transformers
"""

from flask import Flask, request, jsonify
from flask_cors import CORS
import json
import logging
from document_comparison import DocumentComparator

app = Flask(__name__)
CORS(app)

# Configure logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

# Initialize the document comparator
comparator = DocumentComparator()

@app.route('/health', methods=['GET'])
def health_check():
    """Health check endpoint"""
    return jsonify({
        "status": "healthy",
        "service": "Document Comparison Python Service",
        "sentence_transformers_available": comparator.model is not None
    })

@app.route('/compare', methods=['POST'])
def compare_documents():
    """Main document comparison endpoint"""
    try:
        data = request.get_json()
        
        if not data:
            return jsonify({"error": "No JSON data provided"}), 400
        
        source_text = data.get('source_text', '')
        target_text = data.get('target_text', '')
        comparison_type = data.get('comparison_type', 'sentence')
        
        if not source_text or not target_text:
            return jsonify({"error": "Both source_text and target_text are required"}), 400
        
        logger.info(f"Comparing documents with type: {comparison_type}")
        
        result = comparator.compare_documents(source_text, target_text, comparison_type)
        
        return jsonify(result)
        
    except Exception as e:
        logger.error(f"Error in document comparison: {str(e)}")
        return jsonify({"error": f"Internal server error: {str(e)}"}), 500

@app.route('/sentence-similarity', methods=['POST'])
def sentence_similarity():
    """Calculate similarity between lists of sentences"""
    try:
        data = request.get_json()
        
        source_sentences = data.get('source_sentences', [])
        target_sentences = data.get('target_sentences', [])
        
        if not source_sentences or not target_sentences:
            return jsonify({"error": "Both source_sentences and target_sentences are required"}), 400
        
        similarities = []
        
        for i, source_sent in enumerate(source_sentences):
            sentence_similarities = []
            for j, target_sent in enumerate(target_sentences):
                similarity = comparator.calculate_sentence_similarity(source_sent, target_sent)
                sentence_similarities.append({
                    "target_index": j,
                    "similarity": similarity,
                    "target_sentence": target_sent
                })
            
            # Sort by similarity (highest first)
            sentence_similarities.sort(key=lambda x: x['similarity'], reverse=True)
            
            similarities.append({
                "source_index": i,
                "source_sentence": source_sent,
                "matches": sentence_similarities[:5]  # Top 5 matches
            })
        
        return jsonify({
            "similarities": similarities,
            "total_source_sentences": len(source_sentences),
            "total_target_sentences": len(target_sentences)
        })
        
    except Exception as e:
        logger.error(f"Error in sentence similarity calculation: {str(e)}")
        return jsonify({"error": f"Internal server error: {str(e)}"}), 500

@app.route('/model-info', methods=['GET'])
def model_info():
    """Get information about the loaded model"""
    return jsonify({
        "model_loaded": comparator.model is not None,
        "model_name": "all-MiniLM-L6-v2" if comparator.model else None,
        "sentence_transformers_available": comparator.model is not None,
        "supported_comparison_types": ["sentence", "paragraph", "semantic", "basic"]
    })

@app.route('/test', methods=['POST'])
def test_comparison():
    """Test endpoint with sample data"""
    sample_source = "This is a test document. It contains multiple sentences. Each sentence will be analyzed."
    sample_target = "This is a test document. It contains several sentences. Each sentence will be examined carefully."
    
    try:
        result = comparator.compare_documents(sample_source, sample_target, "sentence")
        return jsonify({
            "test_result": result,
            "sample_source": sample_source,
            "sample_target": sample_target
        })
    except Exception as e:
        return jsonify({"error": f"Test failed: {str(e)}"}), 500

if __name__ == '__main__':
    logger.info("Starting Document Comparison Flask Service...")
    logger.info(f"Sentence Transformers available: {comparator.model is not None}")
    
    app.run(host='0.0.0.0', port=5000, debug=True)
