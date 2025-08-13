import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSelectModule } from '@angular/material/select';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatProgressBarModule } from '@angular/material/progress-bar';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';
import { MatChipsModule } from '@angular/material/chips';
import { MatDividerModule } from '@angular/material/divider';
import { MatButtonToggleModule } from '@angular/material/button-toggle';

import { DocumentComparisonService, ComparisonResult, ComparisonTypes } from '../../services/document-comparison.service';

@Component({
  selector: 'app-document-comparison',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatSelectModule,
    MatFormFieldModule,
    MatProgressBarModule,
    MatSnackBarModule,
    MatChipsModule,
    MatDividerModule,
    MatButtonToggleModule
  ],
  templateUrl: './document-comparison.component.html',
  styleUrl: './document-comparison.component.css' 
})
export class DocumentComparisonComponent implements OnInit {
  sourceFile: File | null = null;
  targetFile: File | null = null;
  selectedComparisonType = 'semantic';
  comparisonTypes: ComparisonTypes = {};
  comparisonTypeKeys: string[] = [];
  comparisonResult: ComparisonResult | null = null;
  isLoading = false;
  errorMessage = '';
  isDragOverSource = false;
  isDragOverTarget = false;

  // Expose Math to template
  Math = Math;

  constructor(
    private documentService: DocumentComparisonService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit() {
    this.loadComparisonTypes();
    this.documentService.loading$.subscribe(loading => {
      this.isLoading = loading;
    });
  }

  loadComparisonTypes() {
    this.documentService.getComparisonTypes().subscribe({
      next: (response) => {
        this.comparisonTypes = response.types;
        this.comparisonTypeKeys = Object.keys(this.comparisonTypes);
        this.selectedComparisonType = response.recommended || 'semantic';
      },
      error: (error) => {
        console.error('Failed to load comparison types:', error);
        // Fallback types
        this.comparisonTypes = {
          'basic': 'Basic Line-by-Line Comparison',
          'word': 'Word-Level Comparison',
          'sentence': 'Sentence-Level Comparison with AI',
          'paragraph': 'Paragraph-Level Comparison',
          'semantic': 'Semantic Comparison with LLM'
        };
        this.comparisonTypeKeys = Object.keys(this.comparisonTypes);
      }
    });
  }

  onFileSelected(event: any, type: 'source' | 'target') {
    const file = event.target.files[0];
    if (file) {
      this.handleFileSelection(file, type);
    }
  }

  onDragOver(event: DragEvent) {
    event.preventDefault();
    event.stopPropagation();
  }

  onDragLeave(event: DragEvent) {
    event.preventDefault();
    event.stopPropagation();
    this.isDragOverSource = false;
    this.isDragOverTarget = false;
  }

  onDrop(event: DragEvent, type: 'source' | 'target') {
    event.preventDefault();
    event.stopPropagation();
    
    if (type === 'source') {
      this.isDragOverSource = false;
    } else {
      this.isDragOverTarget = false;
    }

    const files = event.dataTransfer?.files;
    if (files && files.length > 0) {
      this.handleFileSelection(files[0], type);
    }
  }

  private handleFileSelection(file: File, type: 'source' | 'target') {
    if (!this.documentService.isValidWordDocument(file)) {
      this.showError('Please select a valid Word document (.doc or .docx)');
      return;
    }

    if (file.size > 10 * 1024 * 1024) { // 10MB limit
      this.showError('File size must be less than 10MB');
      return;
    }

    if (type === 'source') {
      this.sourceFile = file;
    } else {
      this.targetFile = file;
    }

    this.clearError();
    this.snackBar.open(`${file.name} selected successfully`, 'Close', { duration: 3000 });
  }

  compareDocuments() {
    if (!this.sourceFile || !this.targetFile) {
      this.showError('Please select both source and target documents');
      return;
    }

    this.clearError();
    this.comparisonResult = null;

    this.documentService.compareDocuments(
      this.sourceFile,
      this.targetFile,
      this.selectedComparisonType
    ).subscribe({
      next: (result) => {
        if (result.status === 'error') {
          this.showError(result.message || 'Comparison failed');
        } else {
          this.comparisonResult = result;
          this.snackBar.open('Documents compared successfully!', 'Close', { duration: 3000 });
        }
      },
      error: (error) => {
        console.error('Comparison error:', error);
        this.showError('Failed to compare documents. Please try again.');
      }
    });
  }

  clearFiles() {
    this.sourceFile = null;
    this.targetFile = null;
    this.comparisonResult = null;
    this.clearError();
  }

  compareAgain() {
    this.comparisonResult = null;
    this.clearError();
  }

  downloadResults() {
    if (!this.comparisonResult) return;

    const data = {
      comparison: this.comparisonResult,
      timestamp: new Date().toISOString()
    };

    const blob = new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' });
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `comparison-result-${Date.now()}.json`;
    link.click();
    window.URL.revokeObjectURL(url);
  }

  private showError(message: string) {
    this.errorMessage = message;
    this.snackBar.open(message, 'Close', { duration: 5000 });
  }

  clearError() {
    this.errorMessage = '';
  }

  getFileSize(bytes: number): string {
    return this.documentService.getFileSize(bytes);
  }

  getSimilarityClass(score: number): string {
    return this.documentService.getSimilarityClass(score);
  }

  getSimilarityLabel(score: number): string {
    return this.documentService.getSimilarityLabel(score);
  }

  formatSimilarityScore(score: number): string {
    return this.documentService.formatSimilarityScore(score);
  }
}
