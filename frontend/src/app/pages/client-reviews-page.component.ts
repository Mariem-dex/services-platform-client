import { errorTranslationKey } from '../core/error-translation';
import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { ApiService } from '../core/api.service';
import { Review } from '../core/models';

@Component({
  standalone: true,
  imports: [CommonModule, RouterLink, TranslatePipe],
  template: `
    <section class="page-wrap">
      <header class="page-heading"><p class="eyebrow">{{ 'reviews.eyebrow' | translate }}</p><h1>{{ 'reviews.title' | translate }}</h1></header>
      <p class="muted" *ngIf="loading">{{ 'common.loading' | translate }}</p>
      <p class="error-message" role="alert" *ngIf="error">{{ error | translate }}</p>
      <p class="empty-state" *ngIf="!loading && !error && reviews.length === 0">{{ 'reviews.empty' | translate }}</p>
      <article class="profile-card review-card" *ngFor="let review of reviews">
        <strong>{{ review.rating }} / 5 ★</strong>
        <p>{{ review.comment }}</p>
        <small>{{ review.createdAt | date:'medium' }}</small>
        <a [routerLink]="['/bookings', review.appointmentId]">{{ 'reviews.booking' | translate }}</a>
      </article>
    </section>
  `
})
export class ClientReviewsPageComponent implements OnInit {
  private readonly api = inject(ApiService);
  reviews: Review[] = [];
  loading = true;
  error = '';

  ngOnInit(): void {
    this.api.getMyReviews().subscribe({
      next: reviews => {
        this.reviews = reviews;
        this.loading = false;
      },
      error: error => {
        this.error = errorTranslationKey(error, 'errors.reviewsLoad');
        this.loading = false;
      }
    });
  }
}
