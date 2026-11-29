import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { ApiService } from '../core/api.service';
import { ServiceCard } from '../core/models';
import { ServiceMapComponent } from '../components/service-map.component';

type ResultsView = 'grid' | 'list' | 'map';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, TranslatePipe, ServiceMapComponent],
  template: `
    <section class="search-section content-wrap" aria-labelledby="search-title">
      <header class="search-heading">
        <div>
          <p class="eyebrow">{{ 'search.eyebrow' | translate }}</p>
          <h1 id="search-title">{{ 'search.resultsTitle' | translate }}</h1>
          <p class="muted">{{ 'search.description' | translate }}</p>
        </div>
        <button class="button button-outline filter-toggle" type="button" (click)="filtersOpen = !filtersOpen"
          [attr.aria-expanded]="filtersOpen" aria-controls="service-filters">
          {{ (filtersOpen ? 'search.hideFilters' : 'search.showFilters') | translate }}
        </button>
      </header>

      <div class="catalog-layout">
        <aside id="service-filters" class="filters-card" [class.filters-open]="filtersOpen">
          <form (ngSubmit)="search()">
            <h2>{{ 'search.filtersTitle' | translate }}</h2>
            <div class="field">
              <label for="category">{{ 'search.category' | translate }}</label>
              <select id="category" name="category" [(ngModel)]="filters.category">
                <option value="">{{ 'search.allCategories' | translate }}</option>
                <option *ngFor="let category of categories" [value]="category">{{ category }}</option>
              </select>
              <small class="error-message" *ngIf="categoriesError">{{ categoriesError | translate }}</small>
            </div>
            <div class="field">
              <label for="zone">{{ 'search.zone' | translate }}</label>
              <input id="zone" name="zone" [(ngModel)]="filters.zone" [placeholder]="'search.zoneHint' | translate">
            </div>
            <div class="field">
              <label for="availableOn">{{ 'search.availableOn' | translate }}</label>
              <input id="availableOn" name="availableOn" type="date" [(ngModel)]="filters.availableOn">
            </div>
            <div class="field">
              <label for="availability">{{ 'search.availability' | translate }}</label>
              <select id="availability" name="availability" [(ngModel)]="filters.availability">
                <option value="any">{{ 'search.anyAvailability' | translate }}</option>
                <option value="available">{{ 'search.available' | translate }}</option>
                <option value="unavailable">{{ 'search.unavailable' | translate }}</option>
              </select>
            </div>
            <div class="field">
              <label for="rating">{{ 'search.rating' | translate }}</label>
              <select id="rating" name="rating" [(ngModel)]="filters.minRating">
                <option value="0">{{ 'search.anyRating' | translate }}</option>
                <option value="4">4+ ★</option>
                <option value="4.5">4.5+ ★</option>
              </select>
            </div>
            <div class="field">
              <label for="sort">{{ 'search.sort' | translate }}</label>
              <select id="sort" name="sort" [(ngModel)]="filters.sort">
                <option value="relevance">{{ 'search.relevance' | translate }}</option>
                <option value="rating">{{ 'search.topRated' | translate }}</option>
                <option value="proximity">{{ 'search.nearest' | translate }}</option>
              </select>
            </div>
            <button class="button button-primary search-button" type="submit">{{ 'search.submit' | translate }}</button>
            <button class="button button-subtle location-button" type="button" (click)="useLocation()" [disabled]="locating">
              {{ 'search.useLocation' | translate }}
            </button>
            <span class="muted location-status" *ngIf="locationEnabled">{{ 'search.locationEnabled' | translate }}</span>
            <span class="error-message location-status" role="status" *ngIf="locationError">{{ locationError | translate }}</span>
          </form>
        </aside>

        <section class="catalog-results" aria-live="polite">
          <div class="results-toolbar">
            <div>
              <h2>{{ 'home.matches' | translate:{ count: services.length } }}</h2>
              <p class="muted" *ngIf="!loading && services.length">{{ 'home.resultsHint' | translate }}</p>
            </div>
            <div class="results-actions">
              <div class="view-switch" role="group" [attr.aria-label]="'search.viewModes' | translate">
                <button type="button" (click)="viewMode = 'grid'" [class.active]="viewMode === 'grid'"
                  [attr.aria-pressed]="viewMode === 'grid'">{{ 'search.gridView' | translate }}</button>
                <button type="button" (click)="viewMode = 'list'" [class.active]="viewMode === 'list'"
                  [attr.aria-pressed]="viewMode === 'list'">{{ 'search.listView' | translate }}</button>
                <button type="button" (click)="viewMode = 'map'" [class.active]="viewMode === 'map'"
                  [attr.aria-pressed]="viewMode === 'map'">{{ 'search.mapView' | translate }}</button>
              </div>
              <button class="text-button" type="button" (click)="clearFilters()">{{ 'search.clear' | translate }}</button>
            </div>
          </div>
          <p class="error-message" role="alert" *ngIf="error">{{ error | translate }}</p>
          <p class="loading-state" role="status" *ngIf="loading">{{ 'common.loading' | translate }}</p>

          <div class="service-grid" *ngIf="!loading && viewMode !== 'map'" [class.list-view]="viewMode === 'list'">
            <article class="service-card" *ngFor="let service of services">
              <div class="card-image" [class]="categoryClass(service.category)">
                <span class="category-icon" aria-hidden="true">{{ categoryIcon(service.category) }}</span>
                <span class="availability-pill" [class.off]="!service.available">
                  {{ (service.available ? 'search.available' : 'search.unavailable') | translate }}
                </span>
              </div>
              <div class="card-body">
                <div class="card-category">{{ service.category }}</div>
                <h3><a [routerLink]="['/services', service.id]">{{ service.title }}</a></h3>
                <p class="card-description">{{ service.description }}</p>
                <div class="provider-row">
                  <span class="provider-avatar" aria-hidden="true">{{ service.providerName.charAt(0) }}</span>
                  <span class="provider-info">
                    <strong>{{ service.providerName }}</strong>
                    <small>{{ service.zone }}</small>
                  </span>
                  <span class="rating" [attr.aria-label]="'search.ratingValue' | translate:{ rating: service.averageRating }">
                    <span aria-hidden="true">★</span> {{ service.averageRating | number:'1.1-1' }}
                  </span>
                </div>
                <div class="card-bottom">
                  <span class="price">{{ service.price | number:'1.0-2' }} <small>DT</small></span>
                  <a class="button button-subtle" [routerLink]="['/providers', service.providerId]">{{ 'home.viewProvider' | translate }}</a>
                </div>
              </div>
            </article>
          </div>

          <div class="map-panel" *ngIf="!loading && viewMode === 'map'">
            <app-service-map [services]="services" />
            <p class="map-fallback">{{ 'home.mapFallback' | translate }}</p>
          </div>

          <div class="empty-state" *ngIf="!loading && services.length === 0 && !error">
            <span aria-hidden="true">⌕</span>
            <h3>{{ 'home.emptyTitle' | translate }}</h3>
            <p>{{ 'home.emptyDescription' | translate }}</p>
          </div>
        </section>
      </div>
    </section>
  `,
  styleUrl: './service-search-page.component.scss'
})
export class ServiceSearchPageComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly route = inject(ActivatedRoute);
  services: ServiceCard[] = [];
  categories: string[] = [];
  loading = false;
  error = '';
  categoriesError = '';
  locationError = '';
  locationEnabled = false;
  locating = false;
  filtersOpen = true;
  viewMode: ResultsView = 'grid';
  latitude: number | null = null;
  longitude: number | null = null;

  filters = {
    category: '',
    zone: '',
    availability: 'any',
    availableOn: '',
    minRating: '0',
    sort: 'relevance' as 'relevance' | 'rating' | 'proximity'
  };

  ngOnInit(): void {
    this.loadCategories();
    this.route.queryParamMap.subscribe(params => {
      this.filters.category = params.get('category') ?? '';
      this.filters.zone = params.get('zone') ?? '';
      this.filters.availableOn = params.get('availableOn') ?? '';
      this.filters.minRating = params.get('minRating') ?? '0';
      const sort = params.get('sort');
      if (sort === 'rating' || sort === 'proximity' || sort === 'relevance') this.filters.sort = sort;
      this.search();
    });
  }

  search(): void {
    this.loading = true;
    this.error = '';
    this.api.searchServices({
      category: this.filters.category,
      zone: this.filters.zone,
      available: this.filters.availability === 'any' ? null : this.filters.availability === 'available',
      minRating: Number(this.filters.minRating) || null,
      sort: this.filters.sort,
      availableOn: this.filters.availableOn || null,
      latitude: this.latitude,
      longitude: this.longitude
    }).subscribe({
      next: services => {
        this.services = services;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.error = 'errors.servicesLoad';
      }
    });
  }

  clearFilters(): void {
    this.filters = { category: '', zone: '', availability: 'any', availableOn: '', minRating: '0', sort: 'relevance' };
    this.latitude = null;
    this.longitude = null;
    this.locationEnabled = false;
    this.locationError = '';
    this.search();
  }

  useLocation(): void {
    this.locationError = '';
    if (!navigator.geolocation) {
      this.locationError = 'errors.locationUnavailable';
      return;
    }
    this.locating = true;
    navigator.geolocation.getCurrentPosition(
      position => {
        this.latitude = position.coords.latitude;
        this.longitude = position.coords.longitude;
        this.locationEnabled = true;
        this.locating = false;
        this.filters.sort = 'proximity';
        this.search();
      },
      () => {
        this.locationError = 'errors.locationDenied';
        this.locating = false;
      },
      { enableHighAccuracy: false, timeout: 10000, maximumAge: 300000 }
    );
  }

  categoryClass(category: string): string {
    return category.toLocaleLowerCase().includes('plomb') ? 'plumbing' : 'general';
  }

  categoryIcon(category: string): string {
    return category.toLocaleLowerCase().includes('plomb') ? '⌁' : '✦';
  }

  private loadCategories(): void {
    this.api.getCategories().subscribe({
      next: categories => this.categories = categories,
      error: () => this.categoriesError = 'errors.categoriesLoad'
    });
  }
}
