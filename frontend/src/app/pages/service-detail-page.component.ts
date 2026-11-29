import { errorTranslationKey } from '../core/error-translation';
import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { ApiService } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { Review, ServiceCard } from '../core/models';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, TranslatePipe],
  template: `
    <section class="detail-page" *ngIf="service as item">
      <a routerLink="/" class="back-link">← {{ 'detail.back' | translate }}</a>
      <div class="detail-grid">
        <div class="detail-main">
          <div class="detail-art"><span aria-hidden="true">✦</span><span class="detail-category">{{ item.category }}</span></div>
          <div class="detail-title-row">
            <div><p class="eyebrow">{{ item.category }}</p><h1>{{ item.title }}</h1></div>
            <span class="rating">★ {{ item.averageRating | number:'1.1-1' }}</span>
          </div>
          <p class="detail-description">{{ item.description }}</p>
          <div class="detail-facts">
            <div><span class="fact-icon">⌖</span><span><small>{{ 'detail.zone' | translate }}</small><strong>{{ item.zone }}</strong></span></div>
            <div><span class="fact-icon">◷</span><span><small>{{ 'detail.availability' | translate }}</small><strong>{{ (item.available ? 'search.available' : 'search.unavailable') | translate }}</strong></span></div>
          </div>
          <a class="provider-card" [routerLink]="['/providers', item.providerId]">
            <span class="provider-avatar large">{{ item.providerName.charAt(0) }}</span>
            <div><small>{{ 'detail.provider' | translate }}</small><h2>{{ item.providerName }}</h2><p>{{ item.providerDomain }} · {{ item.zone }}</p></div>
          </a>
          <section class="provider-reviews">
            <h2>{{ 'detail.reviewsTitle' | translate }}</h2>
            <p class="error-message" role="alert" *ngIf="reviewError">{{ reviewError | translate }}</p>
            <article class="provider-review" *ngFor="let review of reviews">
              <div class="review-heading">
                <strong>{{ review.rating }} / 5 ★</strong>
                <time [attr.datetime]="review.createdAt">{{ review.createdAt | date:'mediumDate' }}</time>
              </div>
              <p>{{ review.comment }}</p>
            </article>
            <p class="muted" *ngIf="reviewsLoaded && reviews.length === 0">{{ 'detail.noReviews' | translate }}</p>
          </section>
          <section class="report-card" *ngIf="auth.currentUser()?.role === 'CLIENT'">
            <h2>{{ 'detail.reportTitle' | translate }}</h2>
            <a class="button button-outline" [routerLink]="['/report', 'PROVIDER', item.providerId]">{{ 'report.title' | translate }}</a>
            <form (ngSubmit)="reportProvider(item.providerId)">
              <div class="field">
                <label for="reportDetails">{{ 'detail.reportDetails' | translate }}</label>
                <textarea id="reportDetails" name="reportDetails" [(ngModel)]="reportDetails"
                  required maxlength="1000"></textarea>
              </div>
              <p class="error-message" role="alert" *ngIf="reportError">{{ reportError | translate }}</p>
              <p class="success-message" role="status" *ngIf="reportMessage">{{ reportMessage }}</p>
              <button class="button button-outline" type="submit"
                [disabled]="reporting || !reportDetails.trim()">{{ 'detail.reportSubmit' | translate }}</button>
            </form>
          </section>
        </div>
        <aside class="booking-card">
          <p class="eyebrow">{{ 'detail.booking' | translate }}</p>
          <div class="detail-price">{{ item.price | number:'1.0-2' }} <small>DT</small></div>
          <p class="muted">{{ 'detail.paymentNote' | translate }}</p>
          <p class="error-message" role="alert" *ngIf="error">{{ error | translate }}</p>
          <a class="button button-primary booking-button" [routerLink]="['/bookings/new', item.id]"
            *ngIf="auth.isAuthenticated() && item.available">{{ 'detail.requestBooking' | translate }}</a>
          <a class="button button-outline booking-button" routerLink="/login" *ngIf="!auth.isAuthenticated()">{{ 'detail.signInToBook' | translate }}</a>
          <p class="booking-note">{{ 'detail.approvalNote' | translate }}</p>
        </aside>
      </div>
    </section>
    <section class="detail-page" *ngIf="!service && !error"><p>{{ 'common.loading' | translate }}</p></section>
    <section class="detail-page" *ngIf="error && !service"><p class="error-message">{{ error | translate }}</p></section>
  `,
  styleUrl: './service-detail-page.component.scss'
})
export class ServiceDetailPageComponent implements OnInit {
  readonly auth = inject(AuthService);
  private readonly route = inject(ActivatedRoute);
  private readonly api = inject(ApiService);
  service: ServiceCard | null = null;
  error = '';
  reportDetails = '';
  reportError = '';
  reportMessage = '';
  reporting = false;
  reviews: Review[] = [];
  reviewsLoaded = false;
  reviewError = '';

  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      const id = params.get('serviceId');
      if (!id) return;
      this.api.getService(id).subscribe({
        next: service => {
          this.service = service;
          this.api.getProviderReviews(service.providerId).subscribe({
            next: reviews => {
              this.reviews = reviews;
              this.reviewsLoaded = true;
            },
            error: error => {
              this.reviewError = errorTranslationKey(error, 'errors.clientReviewsLoad');
              this.reviewsLoaded = true;
            }
          });
        },
        error: error => this.error = errorTranslationKey(error, 'errors.serviceLoad')
      });
    });
  }

  reportProvider(providerId: string): void {
    this.reporting = true;
    this.reportError = '';
    this.reportMessage = '';
    this.api.reportModerationTarget('PROVIDER', providerId, this.reportDetails).subscribe({
      next: result => {
        this.reportMessage = result.message;
        this.reportDetails = '';
        this.reporting = false;
      },
      error: error => {
        this.reportError = errorTranslationKey(error, 'errors.serviceReport');
        this.reporting = false;
      }
    });
  }

}
