import { Routes } from '@angular/router';

export const routes: Routes = [
  {
    path: '',
    redirectTo: '/compare',
    pathMatch: 'full'
  },
  {
    path: 'compare',
    loadComponent: () => import('./components/document-comparison/document-comparison.component').then(m => m.DocumentComparisonComponent)
  },
  {
    path: 'history',
    loadComponent: () => import('./components/comparison-history/comparison-history.component').then(m => m.ComparisonHistoryComponent)
  },
  {
    path: '**',
    redirectTo: '/compare'
  }
];
