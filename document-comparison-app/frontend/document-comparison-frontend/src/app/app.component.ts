import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet, RouterModule } from '@angular/router';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatListModule } from '@angular/material/list';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [
    CommonModule,
    RouterOutlet,
    RouterModule,
    MatToolbarModule,
    MatButtonModule,
    MatIconModule,
    MatSidenavModule,
    MatListModule
  ],
  template: `
    <mat-toolbar color="primary">
      <button mat-icon-button (click)="drawer.toggle()">
        <mat-icon>menu</mat-icon>
      </button>
      <span>Document Comparison Tool</span>
      <span class="spacer"></span>
      <button mat-button routerLink="/compare">
        <mat-icon>compare</mat-icon>
        Compare
      </button>
      <button mat-button routerLink="/history">
        <mat-icon>history</mat-icon>
        History
      </button>
    </mat-toolbar>

    <mat-sidenav-container class="sidenav-container">
      <mat-sidenav #drawer mode="over" class="sidenav">
        <mat-nav-list>
          <a mat-list-item routerLink="/compare" (click)="drawer.close()">
            <mat-icon matListItemIcon>compare</mat-icon>
            <span matListItemTitle>Document Comparison</span>
          </a>
          <a mat-list-item routerLink="/history" (click)="drawer.close()">
            <mat-icon matListItemIcon>history</mat-icon>
            <span matListItemTitle>Comparison History</span>
          </a>
        </mat-nav-list>
      </mat-sidenav>

      <mat-sidenav-content class="main-content">
        <router-outlet></router-outlet>
      </mat-sidenav-content>
    </mat-sidenav-container>
  `,
  styles: [`
    .spacer {
      flex: 1 1 auto;
    }

    .sidenav-container {
      height: calc(100vh - 64px);
    }

    .sidenav {
      width: 250px;
    }

    .main-content {
      padding: 20px;
      height: 100%;
      overflow: auto;
    }

    @media (max-width: 768px) {
      .main-content {
        padding: 10px;
      }
    }
  `]
})
export class AppComponent {
  title = 'Document Comparison Tool';
}
