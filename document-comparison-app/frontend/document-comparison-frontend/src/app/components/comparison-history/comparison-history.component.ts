import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MatCardModule } from '@angular/material/card';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { MatChipsModule } from '@angular/material/chips';
import { MatProgressSpinnerModule } from '@angular/material/progress-spinner';
import { MatSnackBar, MatSnackBarModule } from '@angular/material/snack-bar';

import { DocumentComparisonService, DocumentComparison } from '../../services/document-comparison.service';

@Component({
  selector: 'app-comparison-history',
  standalone: true,
  imports: [
    CommonModule,
    MatCardModule,
    MatButtonModule,
    MatIconModule,
    MatTableModule,
    MatChipsModule,
    MatProgressSpinnerModule,
    MatSnackBarModule
  ],
  template: `
    <div class="history-container">
      <h1>Comparison History</h1>
      <p class="subtitle">View and manage your previous document comparisons</p>

      <!-- Loading State -->
      <div *ngIf="isLoading" class="loading-container">
        <mat-spinner></mat-spinner>
        <p>Loading comparison history...</p>
      </div>

      <!-- Empty State -->
      <mat-card *ngIf="!isLoading && comparisons.length === 0" class="empty-state">
        <mat-card-content>
          <div class="empty-content">
            <mat-icon>history</mat-icon>
            <h2>No Comparisons Yet</h2>
            <p>You haven't performed any document comparisons yet.</p>
            <button mat-raised-button color="primary" routerLink="/compare">
              <mat-icon>compare</mat-icon>
              Start Comparing
            </button>
          </div>
        </mat-card-content>
      </mat-card>

      <!-- History List -->
      <div *ngIf="!isLoading && comparisons.length > 0" class="history-list">
        <mat-card *ngFor="let comparison of comparisons" class="comparison-card">
          <mat-card-header>
            <mat-card-title>
              <div class="comparison-title">
                <mat-icon>description</mat-icon>
                <span>{{comparison.sourceFilename}} vs {{comparison.targetFilename}}</span>
              </div>
            </mat-card-title>
            <mat-card-subtitle>
              <div class="comparison-meta">
                <span>{{formatDate(comparison.createdAt)}}</span>
                <mat-chip [ngClass]="getSimilarityChipClass(comparison.similarityScore)">
                  {{formatSimilarityScore(comparison.similarityScore)}}
                </mat-chip>
              </div>
            </mat-card-subtitle>
          </mat-card-header>
          
          <mat-card-content>
            <div class="comparison-details">
              <div class="detail-item">
                <mat-icon>settings</mat-icon>
                <span>Type: {{getComparisonTypeLabel(comparison.comparisonType)}}</span>
              </div>
              <div class="detail-item">
                <mat-icon>schedule</mat-icon>
                <span>{{getTimeAgo(comparison.createdAt)}}</span>
              </div>
            </div>
          </mat-card-content>
          
          <mat-card-actions>
            <button mat-button (click)="viewComparison(comparison)">
              <mat-icon>visibility</mat-icon>
              View Details
            </button>
            <button mat-button (click)="downloadComparison(comparison)">
              <mat-icon>download</mat-icon>
              Download
            </button>
            <button mat-button color="warn" (click)="deleteComparison(comparison)">
              <mat-icon>delete</mat-icon>
              Delete
            </button>
          </mat-card-actions>
        </mat-card>
      </div>

      <!-- Comparison Details Modal (Simple Implementation) -->
      <mat-card *ngIf="selectedComparison" class="details-modal">
        <mat-card-header>
          <mat-card-title>
            <div class="modal-title">
              <span>Comparison Details</span>
              <button mat-icon-button (click)="closeDetails()">
                <mat-icon>close</mat-icon>
              </button>
            </div>
          </mat-card-title>
        </mat-card-header>
        
        <mat-card-content>
          <div class="details-content">
            <div class="detail-section">
              <h3>Files</h3>
              <p><strong>Source:</strong> {{selectedComparison.sourceFilename}}</p>
              <p><strong>Target:</strong> {{selectedComparison.targetFilename}}</p>
            </div>
            
            <div class="detail-section">
              <h3>Results</h3>
              <p><strong>Similarity Score:</strong> 
                <span [ngClass]="getSimilarityClass(selectedComparison.similarityScore)">
                  {{formatSimilarityScore(selectedComparison.similarityScore)}}
                </span>
              </p>
              <p><strong>Comparison Type:</strong> {{getComparisonTypeLabel(selectedComparison.comparisonType)}}</p>
              <p><strong>Date:</strong> {{formatDate(selectedComparison.createdAt)}}</p>
            </div>
            
            <div class="detail-section" *ngIf="selectedComparisonResult">
              <h3>Differences Summary</h3>
              <div class="differences-summary">
                <div class="summary-item">
                  <span class="summary-label">Total Differences:</span>
                  <span class="summary-value">{{selectedComparisonResult.differences?.length || 0}}</span>
                </div>
                <div class="summary-item">
                  <span class="summary-label">Added Text:</span>
                  <span class="summary-value text-added">{{countDifferencesByType('added')}}</span>
                </div>
                <div class="summary-item">
                  <span class="summary-label">Deleted Text:</span>
                  <span class="summary-value text-deleted">{{countDifferencesByType('deleted')}}</span>
                </div>
                <div class="summary-item">
                  <span class="summary-label">Modified Text:</span>
                  <span class="summary-value text-modified">{{countDifferencesByType('modified')}}</span>
                </div>
              </div>
            </div>
          </div>
        </mat-card-content>
        
        <mat-card-actions>
          <button mat-button (click)="downloadComparison(selectedComparison)">
            <mat-icon>download</mat-icon>
            Download Full Results
          </button>
          <button mat-button (click)="closeDetails()">
            <mat-icon>close</mat-icon>
            Close
          </button>
        </mat-card-actions>
      </mat-card>
    </div>
  `,
  styles: [`
    .history-container {
      max-width: 1000px;
      margin: 0 auto;
      padding: 20px;
    }

    .subtitle {
      color: #666;
      margin-bottom: 30px;
    }

    .loading-container {
      display: flex;
      flex-direction: column;
      align-items: center;
      padding: 40px;
      gap: 20px;
    }

    .empty-state {
      margin-top: 40px;
    }

    .empty-content {
      text-align: center;
      padding: 40px;
    }

    .empty-content mat-icon {
      font-size: 64px;
      width: 64px;
      height: 64px;
      color: #ccc;
      margin-bottom: 20px;
    }

    .empty-content h2 {
      color: #666;
      margin-bottom: 10px;
    }

    .empty-content p {
      color: #999;
      margin-bottom: 30px;
    }

    .history-list {
      display: flex;
      flex-direction: column;
      gap: 16px;
    }

    .comparison-card {
      transition: box-shadow 0.3s ease;
    }

    .comparison-card:hover {
      box-shadow: 0 4px 8px rgba(0,0,0,0.12);
    }

    .comparison-title {
      display: flex;
      align-items: center;
      gap: 8px;
    }

    .comparison-meta {
      display: flex;
      align-items: center;
      justify-content: space-between;
      gap: 10px;
    }

    .comparison-details {
      display: flex;
      flex-wrap: wrap;
      gap: 20px;
      margin-top: 10px;
    }

    .detail-item {
      display: flex;
      align-items: center;
      gap: 8px;
      color: #666;
      font-size: 0.9em;
    }

    .details-modal {
      position: fixed;
      top: 50%;
      left: 50%;
      transform: translate(-50%, -50%);
      width: 90%;
      max-width: 600px;
      max-height: 80vh;
      overflow-y: auto;
      z-index: 1000;
      box-shadow: 0 8px 32px rgba(0,0,0,0.3);
    }

    .modal-title {
      display: flex;
      justify-content: space-between;
      align-items: center;
      width: 100%;
    }

    .details-content {
      display: flex;
      flex-direction: column;
      gap: 20px;
    }

    .detail-section h3 {
      margin: 0 0 10px 0;
      color: #333;
    }

    .detail-section p {
      margin: 5px 0;
    }

    .differences-summary {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
      gap: 10px;
    }

    .summary-item {
      display: flex;
      justify-content: space-between;
      padding: 8px 12px;
      background: #f5f5f5;
      border-radius: 4px;
    }

    .summary-label {
      font-weight: 500;
    }

    .summary-value {
      font-weight: bold;
    }

    /* Similarity score styling */
    .similarity-high {
      color: #28a745;
    }

    .similarity-medium {
      color: #fd7e14;
    }

    .similarity-low {
      color: #dc3545;
    }

    /* Chip styling */
    .mat-mdc-chip.similarity-high {
      background-color: #d4edda;
      color: #155724;
    }

    .mat-mdc-chip.similarity-medium {
      background-color: #fff3cd;
      color: #856404;
    }

    .mat-mdc-chip.similarity-low {
      background-color: #f8d7da;
      color: #721c24;
    }

    /* Text difference colors */
    .text-added {
      color: #28a745;
    }

    .text-deleted {
      color: #dc3545;
    }

    .text-modified {
      color: #fd7e14;
    }

    @media (max-width: 768px) {
      .history-container {
        padding: 10px;
      }

      .comparison-meta {
        flex-direction: column;
        align-items: flex-start;
        gap: 5px;
      }

      .comparison-details {
        flex-direction: column;
        gap: 10px;
      }

      .details-modal {
        width: 95%;
        max-height: 90vh;
      }

      .differences-summary {
        grid-template-columns: 1fr;
      }
    }
  `]
})
export class ComparisonHistoryComponent implements OnInit {
  comparisons: DocumentComparison[] = [];
  selectedComparison: DocumentComparison | null = null;
  selectedComparisonResult: any = null;
  isLoading = false;

  constructor(
    private documentService: DocumentComparisonService,
    private snackBar: MatSnackBar
  ) {}

  ngOnInit() {
    this.loadComparisonHistory();
  }

  loadComparisonHistory() {
    this.isLoading = true;
    this.documentService.getComparisonHistory().subscribe({
      next: (comparisons) => {
        this.comparisons = comparisons;
        this.isLoading = false;
      },
      error: (error) => {
        console.error('Failed to load comparison history:', error);
        this.snackBar.open('Failed to load comparison history', 'Close', { duration: 3000 });
        this.isLoading = false;
      }
    });
  }

  viewComparison(comparison: DocumentComparison) {
    this.selectedComparison = comparison;
    try {
      this.selectedComparisonResult = JSON.parse(comparison.comparisonResult);
    } catch (error) {
      console.error('Failed to parse comparison result:', error);
      this.selectedComparisonResult = null;
    }
  }

  closeDetails() {
    this.selectedComparison = null;
    this.selectedComparisonResult = null;
  }

  downloadComparison(comparison: DocumentComparison) {
    try {
      const data = {
        id: comparison.id,
        sourceFilename: comparison.sourceFilename,
        targetFilename: comparison.targetFilename,
        comparisonType: comparison.comparisonType,
        similarityScore: comparison.similarityScore,
        createdAt: comparison.createdAt,
        result: JSON.parse(comparison.comparisonResult)
      };

      const blob = new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' });
      const url = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = `comparison-${comparison.id}-${Date.now()}.json`;
      link.click();
      window.URL.revokeObjectURL(url);

      this.snackBar.open('Comparison downloaded successfully', 'Close', { duration: 3000 });
    } catch (error) {
      console.error('Failed to download comparison:', error);
      this.snackBar.open('Failed to download comparison', 'Close', { duration: 3000 });
    }
  }

  deleteComparison(comparison: DocumentComparison) {
    // Note: This would require a delete endpoint in the backend
    this.snackBar.open('Delete functionality not implemented yet', 'Close', { duration: 3000 });
  }

  formatDate(dateString: string): string {
    const date = new Date(dateString);
    return date.toLocaleDateString() + ' ' + date.toLocaleTimeString();
  }

  getTimeAgo(dateString: string): string {
    const date = new Date(dateString);
    const now = new Date();
    const diffMs = now.getTime() - date.getTime();
    const diffMins = Math.floor(diffMs / 60000);
    const diffHours = Math.floor(diffMins / 60);
    const diffDays = Math.floor(diffHours / 24);

    if (diffMins < 1) return 'Just now';
    if (diffMins < 60) return `${diffMins} minutes ago`;
    if (diffHours < 24) return `${diffHours} hours ago`;
    if (diffDays < 7) return `${diffDays} days ago`;
    return this.formatDate(dateString);
  }

  formatSimilarityScore(score: number): string {
    return this.documentService.formatSimilarityScore(score);
  }

  getSimilarityClass(score: number): string {
    return this.documentService.getSimilarityClass(score);
  }

  getSimilarityChipClass(score: number): string {
    return this.getSimilarityClass(score);
  }

  getComparisonTypeLabel(type: string): string {
    const typeLabels: { [key: string]: string } = {
      'basic': 'Basic Comparison',
      'word': 'Word-Level',
      'sentence': 'Sentence-Level (AI)',
      'paragraph': 'Paragraph-Level',
      'semantic': 'Semantic (LLM)'
    };
    return typeLabels[type] || type;
  }

  countDifferencesByType(type: string): number {
    if (!this.selectedComparisonResult?.differences) return 0;
    return this.selectedComparisonResult.differences.filter((diff: any) => diff.type === type).length;
  }
}
