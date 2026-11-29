import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { ApiService } from '../core/api.service';
import { ServiceCard } from '../core/models';
import { ServiceMapComponent } from '../components/service-map.component';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, TranslatePipe, ServiceMapComponent],
  template: `
    <section class="hero">
      <div class="hero-copy">
        <p class="eyebrow">{{ 'home.eyebrow' | translate }}</p>
        <h1>{{ 'home.title' | translate }}</h1>
        <p class="hero-description">{{ 'home.description' | translate }}</p>
        <div class="trust-line"><span class="trust-dot"></span>{{ 'home.trusted' | translate }}</div>
      </div>
      <div class="hero-art" aria-hidden="true">
        <div class="hero-orbit orbit-one"></div>
        <div class="hero-orbit orbit-two"></div>
        <div class="hero-card">
          <span class="hero-card-icon">⌂</span>
          <span class="hero-card-title">Services, près de vous</span>
          <span class="hero-card-subtitle">Tunis · Aujourd'hui</span>
          <span class="hero-stars">★★★★★</span>
        </div>
        <span class="floating-icon icon-home">⌂</span>
        <span class="floating-icon icon-pin">⌖</span>
      </div>
    </section>

    <section class="search-section content-wrap" aria-labelledby="search-title">
      <div class="section-heading">
        <div>
          <p class="eyebrow">{{ 'home.searchEyebrow' | translate }}</p>
          <h2 id="search-title">{{ 'home.searchTitle' | translate }}</h2>
        </div>
        <p class="muted">{{ 'home.resultsHint' | translate }}</p>
      </div>

      <form class="filter-panel" (ngSubmit)="search()">
        <div class="field">
          <label for="category">{{ 'search.category' | translate }}</label>
          <select id="category" name="category" [(ngModel)]="filters.category">
            <option value="">{{ 'search.allCategories' | translate }}</option>
            <option *ngFor="let category of categories" [value]="category">{{ category }}</option>
          </select>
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
        <div class="field sort-field">
          <label for="sort">{{ 'search.sort' | translate }}</label>
          <select id="sort" name="sort" [(ngModel)]="filters.sort">
            <option value="relevance">{{ 'search.relevance' | translate }}</option>
            <option value="rating">{{ 'search.topRated' | translate }}</option>
            <option value="proximity">{{ 'search.nearest' | translate }}</option>
          </select>
        </div>
        <button class="button button-primary search-button" type="submit">{{ 'search.submit' | translate }}</button>
      </form>
      <div class="location-control">
        <button class="button button-outline" type="button" (click)="useLocation()" [disabled]="locating">
          {{ 'search.useLocation' | translate }}
        </button>
        <span class="muted" *ngIf="locationEnabled">{{ 'search.locationEnabled' | translate }}</span>
        <span class="error-message" role="status" *ngIf="locationError">{{ locationError }}</span>
      </div>

      <div class="results-heading">
        <h3>{{ 'home.matches' | translate:{ count: services.length } }}</h3>
        <button class="text-button" type="button" (click)="clearFilters()">{{ 'search.clear' | translate }}</button>
      </div>
      <p class="error-message" role="alert" *ngIf="error">{{ error }}</p>

      <div class="results-layout">
        <div class="service-grid" aria-live="polite">
          <p class="loading-state" *ngIf="loading">{{ 'common.loading' | translate }}</p>
          <article class="service-card" *ngFor="let service of services">
            <div class="card-image" [class]="categoryClass(service.category)">
              <span class="category-icon" aria-hidden="true">{{ categoryIcon(service.category) }}</span>
              <span class="availability-pill" [class.off]="!service.available">
                {{ (service.available ? 'search.available' : 'search.unavailable') | translate }}
              </span>
            </div>
            <div class="card-body">
              <div class="card-category">{{ service.category }}</div>
              <h4><a [routerLink]="['/services', service.id]">{{ service.title }}</a></h4>
              <p class="card-description">{{ service.description }}</p>
              <div class="provider-row">
                <span class="provider-avatar">{{ service.providerName.charAt(0) }}</span>
                <span><strong>{{ service.providerName }}</strong><small>{{ service.zone }}</small></span>
                <span class="rating">★ {{ service.averageRating | number:'1.1-1' }}</span>
              </div>
              <div class="card-bottom">
                <span class="price">{{ service.price | number:'1.0-2' }} <small>DT</small></span>
                <a class="button button-subtle" [routerLink]="['/services', service.id]">{{ 'home.viewService' | translate }} <span aria-hidden="true">→</span></a>
              </div>
            </div>
          </article>
          <div class="empty-state" *ngIf="!loading && services.length === 0 && !error">
            <span aria-hidden="true">⌕</span>
            <h4>{{ 'home.emptyTitle' | translate }}</h4>
            <p>{{ 'home.emptyDescription' | translate }}</p>
          </div>
        </div>
        <aside class="map-panel" aria-label="Service provider map">
          <div class="map-heading">
            <div><h3>{{ 'home.mapTitle' | translate }}</h3><p>{{ 'home.mapHint' | translate }}</p></div>
            <span class="map-pin" aria-hidden="true">⌖</span>
          </div>
          <app-service-map [services]="services" />
          <p class="map-fallback">{{ 'home.mapFallback' | translate }}</p>
        </aside>
      </div>
    </section>
  `,
  styleUrl: './service-search-page.component.scss'
})
export class ServiceSearchPageComponent implements OnInit {
  private readonly api = inject(ApiService);
  services: ServiceCard[] = [];
  categories: string[] = [];
  loading = false;
  error = '';
  locationError = '';
  locationEnabled = false;
  locating = false;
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
    this.search();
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
      error: error => {
        this.loading = false;
        this.error = error?.error?.message ?? 'Could not load services. Please try again.';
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
      this.locationError = 'Location is unavailable in this browser. Enter your zone instead.';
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
        this.locationError = 'Location permission was not granted. Enter your zone instead.';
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
      error: error => this.error = error?.error?.message ?? 'Could not load service categories.'
    });
  }
}
