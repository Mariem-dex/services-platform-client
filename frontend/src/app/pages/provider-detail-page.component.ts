import { errorTranslationKey } from '../core/error-translation';
import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { forkJoin } from 'rxjs';
import { ApiService } from '../core/api.service';
import { ProviderSummary, Review, ServiceCard } from '../core/models';

@Component({
  standalone: true,
  imports: [CommonModule, RouterLink, TranslatePipe],
  template: `
    <section class="page-wrap">
      <p class="muted" *ngIf="loading">{{ 'common.loading' | translate }}</p>
      <p class="error-message" role="alert" *ngIf="error">{{ error | translate }}</p>
      <ng-container *ngIf="provider && !loading">
        <header class="page-heading">
          <p class="eyebrow">{{ provider.domain }}</p>
          <h1>{{ provider.name }}</h1>
          <p class="muted">{{ provider.zone }}</p>
        </header>
        <section class="profile-card">
          <h2>{{ 'provider.services' | translate }}</h2>
          <p class="muted" *ngIf="services.length === 0">{{ 'provider.noServices' | translate }}</p>
          <article class="provider-service" *ngFor="let service of services">
            <div><h3>{{ service.title }}</h3><p>{{ service.description }}</p><small>{{ service.category }} · {{ service.zone }}</small></div>
            <a class="button button-subtle" [routerLink]="['/services', service.id]">{{ service.price }} DT</a>
          </article>
        </section>
        <section class="profile-card">
          <h2>{{ 'detail.reviewsTitle' | translate }}</h2>
          <p class="muted" *ngIf="reviews.length === 0">{{ 'detail.noReviews' | translate }}</p>
          <article class="provider-review" *ngFor="let review of reviews">
            <strong>{{ review.rating }} / 5 ★</strong>
            <p>{{ review.comment }}</p>
            <time>{{ review.createdAt | date:'mediumDate' }}</time>
          </article>
        </section>
      </ng-container>
    </section>
  `,
  styles: [`
    .provider-service { align-items:center; border-top:1px solid var(--border); display:flex; gap:1rem; justify-content:space-between; padding:1rem 0; }
    .provider-service h3 { margin:.2rem 0; }
    .provider-review { border-top:1px solid var(--border); padding:1rem 0; }
  `]
})
export class ProviderDetailPageComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly route = inject(ActivatedRoute);
  provider: ProviderSummary | null = null;
  services: ServiceCard[] = [];
  reviews: Review[] = [];
  loading = true;
  error = '';

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('providerId');
    if (!id) {
      this.error = 'errors.providerIdMissing';
      this.loading = false;
      return;
    }
    forkJoin({
      provider: this.api.getProvider(id),
      services: this.api.searchServices({ providerId: id }),
      reviews: this.api.getProviderReviews(id)
    }).subscribe({
      next: result => {
        this.provider = result.provider;
        this.services = result.services;
        this.reviews = result.reviews;
        this.loading = false;
      },
      error: error => {
        this.error = errorTranslationKey(error, 'errors.providerLoad');
        this.loading = false;
      }
    });
  }
}
