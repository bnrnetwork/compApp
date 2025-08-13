import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, BehaviorSubject } from 'rxjs';

export interface TextDifference {
  text: string;
  type: 'same' | 'added' | 'deleted' | 'modified';
  startIndex: number;
  endIndex: number;
  confidence?: number;
}

export interface ComparisonResult {
  sourceFilename: string;
  targetFilename: string;
  differences: TextDifference[];
  similarityScore: number;
  comparisonType: string;
  status: string;
  message?: string;
}

export interface ComparisonTypes {
  [key: string]: string;
}

export interface DocumentComparison {
  id: number;
  sourceFilename: string;
  targetFilename: string;
  comparisonResult: string;
  createdAt: string;
  comparisonType: string;
  similarityScore: number;
}

@Injectable({
  providedIn: 'root'
})
export class DocumentComparisonService {
  private apiUrl = 'http://localhost:8080/api/documents';
  private loadingSubject = new BehaviorSubject<boolean>(false);
  public loading$ = this.loadingSubject.asObservable();

  constructor(private http: HttpClient) { }

  compareDocuments(sourceFile: File, targetFile: File, comparisonType: string): Observable<ComparisonResult> {
    this.setLoading(true);
    
    const formData = new FormData();
    formData.append('sourceFile', sourceFile);
    formData.append('targetFile', targetFile);
    formData.append('comparisonType', comparisonType);

    return new Observable(observer => {
      this.http.post<ComparisonResult>(`${this.apiUrl}/compare`, formData).subscribe({
        next: (result) => {
          this.setLoading(false);
          observer.next(result);
          observer.complete();
        },
        error: (error) => {
          this.setLoading(false);
          observer.error(error);
        }
      });
    });
  }

  getComparisonTypes(): Observable<{ types: ComparisonTypes; default: string; recommended: string }> {
    return this.http.get<{ types: ComparisonTypes; default: string; recommended: string }>(`${this.apiUrl}/comparison-types`);
  }

  getComparisonHistory(): Observable<DocumentComparison[]> {
    return this.http.get<DocumentComparison[]>(`${this.apiUrl}/history`);
  }

  getComparisonById(id: number): Observable<DocumentComparison> {
    return this.http.get<DocumentComparison>(`${this.apiUrl}/history/${id}`);
  }

  testFileUpload(file: File): Observable<any> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post(`${this.apiUrl}/upload-test`, formData);
  }

  getSupportedFormats(): Observable<any> {
    return this.http.get(`${this.apiUrl}/supported-formats`);
  }

  checkHealth(): Observable<any> {
    return this.http.get(`${this.apiUrl}/health`);
  }

  private setLoading(loading: boolean): void {
    this.loadingSubject.next(loading);
  }

  // Utility methods
  getSimilarityClass(score: number): string {
    if (score >= 0.8) return 'similarity-high';
    if (score >= 0.5) return 'similarity-medium';
    return 'similarity-low';
  }

  getSimilarityLabel(score: number): string {
    if (score >= 0.9) return 'Excellent Match';
    if (score >= 0.8) return 'Good Match';
    if (score >= 0.6) return 'Fair Match';
    if (score >= 0.4) return 'Poor Match';
    return 'Very Different';
  }

  formatSimilarityScore(score: number): string {
    return `${Math.round(score * 100)}%`;
  }

  isValidWordDocument(file: File): boolean {
    const validExtensions = ['.doc', '.docx'];
    const fileName = file.name.toLowerCase();
    return validExtensions.some(ext => fileName.endsWith(ext));
  }

  getFileSize(bytes: number): string {
    if (bytes === 0) return '0 Bytes';
    const k = 1024;
    const sizes = ['Bytes', 'KB', 'MB', 'GB'];
    const i = Math.floor(Math.log(bytes) / Math.log(k));
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
  }
}
