import { errorTranslationKey } from '../core/error-translation';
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
    <section class="page-wrap">
      <header class="page-heading">
        <p class="eyebrow">{{ 'map.eyebrow' | translate }}</p>
        <h1>{{ 'map.title' | translate }}</h1>
      </header>
      <form class="map-filter" (ngSubmit)="load()">
        <div class="field">
          <label for="mapZone">{{ 'search.zone' | translate }}</label>
          <input id="mapZone" name="zone" [(ngModel)]="zone" [placeholder]="'search.zoneHint' | translate">
        </div>
        <button class="button button-outline" type="button" (click)="useLocation()" [disabled]="locating">
          {{ 'search.useLocation' | translate }}
        </button>
        <button class="button button-primary" type="submit">{{ 'search.submit' | translate }}</button>
      </form>
      <p class="muted" role="status" *ngIf="locationMessage">{{ locationMessage | translate }}</p>
      <p class="error-message" role="alert" *ngIf="error">{{ error | translate }}</p>
      <p class="muted" *ngIf="loading">{{ 'common.loading' | translate }}</p>
      <div class="map-container" *ngIf="!loading && !error">
        <app-service-map [services]="services" />
      </div>
      <p class="empty-state" *ngIf="!loading && !error && services.length === 0">{{ 'map.empty' | translate }}</p>
      <ul class="map-results">
        <li *ngFor="let service of services">
          <a [routerLink]="['/services', service.id]">{{ service.title }}</a> — {{ service.zone }}
          <span *ngIf="service.latitude === null || service.longitude === null">({{ 'map.zoneOnly' | translate }})</span>
        </li>
      </ul>
    </section>
  `,
  styles: [`
    .map-filter { align-items:end; display:flex; flex-wrap:wrap; gap:.75rem; margin-block:1rem; }
    .map-filter .field { flex:1 1 16rem; }
    .map-container { height:min(65vh,42rem); min-height:20rem; }
    .map-results { display:grid; gap:.5rem; padding-inline-start:1.25rem; }
  `]
})
export class ServiceMapPageComponent implements OnInit {
  private readonly api = inject(ApiService);
  services: ServiceCard[] = [];
  zone = '';
  loading = false;
  locating = false;
  error = '';
  locationMessage = '';
  latitude: number | null = null;
  longitude: number | null = null;

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.error = '';
    this.api.searchServices({
      zone: this.zone,
      sort: 'proximity',
      latitude: this.latitude,
      longitude: this.longitude
    }).subscribe({
      next: services => {
        this.services = services;
        this.loading = false;
      },
      error: error => {
        this.error = errorTranslationKey(error, 'errors.servicesLoad');
        this.loading = false;
      }
    });
  }

  useLocation(): void {
    this.locationMessage = '';
    if (!navigator.geolocation) {
      this.locationMessage = 'map.locationUnsupported';
      return;
    }
    this.locating = true;
    navigator.geolocation.getCurrentPosition(position => {
      this.latitude = position.coords.latitude;
      this.longitude = position.coords.longitude;
      this.locationMessage = 'map.locationUsed';
      this.locating = false;
      this.load();
    }, () => {
      this.locationMessage = 'map.locationDenied';
      this.locating = false;
    }, { timeout: 10000, maximumAge: 300000 });
  }
}
