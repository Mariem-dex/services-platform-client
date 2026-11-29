import { errorTranslationKey } from '../core/error-translation';
import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { ApiService } from '../core/api.service';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, TranslatePipe],
  template: `
    <section class="page-wrap">
      <header class="page-heading">
        <p class="eyebrow">{{ 'search.eyebrow' | translate }}</p>
        <h1>{{ 'search.title' | translate }}</h1>
        <p class="muted">{{ 'search.description' | translate }}</p>
      </header>
      <form class="search-form-card" (ngSubmit)="submit()">
        <div class="field">
          <label for="searchCategory">{{ 'search.category' | translate }}</label>
          <select id="searchCategory" name="category" [(ngModel)]="category">
            <option value="">{{ 'search.allCategories' | translate }}</option>
            <option *ngFor="let item of categories" [value]="item">{{ item }}</option>
          </select>
          <small class="error-message" *ngIf="categoriesError">{{ categoriesError | translate }}</small>
        </div>
        <div class="field">
          <label for="searchZone">{{ 'search.zone' | translate }}</label>
          <input id="searchZone" name="zone" [(ngModel)]="zone" maxlength="160"
            [placeholder]="'search.zoneHint' | translate">
        </div>
        <div class="field">
          <label for="searchDate">{{ 'search.availableOn' | translate }}</label>
          <input id="searchDate" name="availableOn" type="date" [(ngModel)]="availableOn">
        </div>
        <div class="field">
          <label for="searchRating">{{ 'search.rating' | translate }}</label>
          <select id="searchRating" name="minRating" [(ngModel)]="minRating">
            <option value="0">{{ 'search.anyRating' | translate }}</option>
            <option value="4">4+ ★</option>
            <option value="4.5">4.5+ ★</option>
          </select>
        </div>
        <div class="field">
          <label for="searchSort">{{ 'search.sort' | translate }}</label>
          <select id="searchSort" name="sort" [(ngModel)]="sort">
            <option value="relevance">{{ 'search.relevance' | translate }}</option>
            <option value="rating">{{ 'search.topRated' | translate }}</option>
            <option value="proximity">{{ 'search.nearest' | translate }}</option>
          </select>
        </div>
        <p class="error-message form-error" role="alert" *ngIf="error">{{ error | translate }}</p>
        <button class="button button-primary" type="submit" [disabled]="loading">
          {{ 'search.submit' | translate }}
        </button>
      </form>
      <p class="loading-state" role="status" *ngIf="loading">{{ 'common.loading' | translate }}</p>
      <a class="map-link" routerLink="/map">{{ 'search.openMap' | translate }}</a>
    </section>
  `,
  styles: [`
    .search-form-card {
      background: var(--surface);
      border: 1px solid var(--border);
      border-radius: var(--radius-md);
      box-shadow: var(--shadow);
      display: grid;
      gap: 1.1rem;
      grid-template-columns: repeat(2, minmax(0, 1fr));
      padding: clamp(1rem, 3vw, 1.5rem);
    }
    .search-form-card button { align-self: end; }
    .form-error { grid-column: 1 / -1; }
    .loading-state { color: var(--muted); }
    .map-link { display: inline-block; margin-top: 1.25rem; }
    @media (max-width: 600px) {
      .search-form-card { grid-template-columns: 1fr; }
      .form-error { grid-column: auto; }
    }
  `]
})
export class ServiceSearchFormPageComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly router = inject(Router);
  categories: string[] = [];
  categoriesError = '';
  category = '';
  zone = '';
  availableOn = '';
  minRating = '0';
  sort: 'relevance' | 'rating' | 'proximity' = 'relevance';
  loading = false;
  error = '';

  ngOnInit(): void {
    this.loading = true;
    this.api.getCategories().subscribe({
      next: items => {
        this.categories = items;
        this.loading = false;
      },
      error: error => {
        this.categoriesError = errorTranslationKey(error, 'errors.categoriesLoad');
        this.loading = false;
      }
    });
  }

  submit(): void {
    this.error = '';
    void this.router.navigate(['/search/results'], {
      queryParams: {
        category: this.category || null,
        zone: this.zone.trim() || null,
        availableOn: this.availableOn || null,
        minRating: this.minRating === '0' ? null : this.minRating,
        sort: this.sort
      }
    });
  }
}
