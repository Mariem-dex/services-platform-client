import { errorTranslationKey } from '../core/error-translation';
import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { ApiService } from '../core/api.service';
import { Appointment } from '../core/models';

interface ReviewFormState {
  rating: number;
  comment: string;
  error: string;
  message: string;
  incidentId: string;
  appealReason: string;
  appealSubmitted: boolean;
}

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, TranslatePipe],
  template: `
    <section class="page-wrap">
      <header class="page-heading">
        <p class="eyebrow">{{ 'bookings.eyebrow' | translate }}</p>
        <h1>{{ 'bookings.title' | translate }}</h1>
        <p class="muted">{{ 'bookings.description' | translate }}</p>
      </header>
      <p class="error-message" role="alert" *ngIf="error">{{ error | translate }}</p>
      <div class="booking-list" *ngIf="appointments.length">
        <article class="booking-item" *ngFor="let appointment of appointments">
          <div class="booking-icon" aria-hidden="true">⌂</div>
          <div class="booking-info">
            <div class="booking-title-row">
              <h2>{{ appointment.serviceTitle }}</h2>
              <span class="status-badge" [ngClass]="'status-' + appointment.status.toLowerCase()">
                {{ ('status.' + appointment.status) | translate }}
              </span>
            </div>
            <p class="muted">{{ 'bookings.provider' | translate }}: {{ appointment.providerName }}</p>
            <p class="booking-date">{{ appointment.scheduledAt | date:'medium' }}</p>
            <div class="booking-actions">
              <button class="button button-outline" type="button" *ngIf="appointment.canCancel"
                (click)="cancel(appointment)">{{ 'bookings.cancel' | translate }}</button>
              <a class="button button-outline" [routerLink]="['/bookings', appointment.id]">{{ 'dashboard.view' | translate }}</a>
              <a class="button button-subtle" [routerLink]="['/services', appointment.serviceId]">{{ 'home.viewService' | translate }}</a>
            </div>
            <section class="review-box" *ngIf="appointment.status === 'COMPLETED' && !appointment.reviewSubmitted">
              <h3>{{ 'review.title' | translate }}</h3>
              <ng-container *ngIf="formFor(appointment.id) as form">
                <p class="success-message" role="status" *ngIf="form.message">{{ form.message }}</p>
                <p class="error-message" role="alert" *ngIf="form.error">{{ form.error | translate }}</p>
                <form *ngIf="!form.message" (ngSubmit)="submitReview(appointment)">
                  <div class="field">
                    <label [for]="'rating-' + appointment.id">{{ 'review.rating' | translate }}</label>
                    <select [id]="'rating-' + appointment.id" [name]="'rating-' + appointment.id" [(ngModel)]="form.rating">
                      <option [ngValue]="5">5 — Excellent</option>
                      <option [ngValue]="4">4 — Très bien</option>
                      <option [ngValue]="3">3 — Bien</option>
                      <option [ngValue]="2">2 — Moyen</option>
                      <option [ngValue]="1">1 — À améliorer</option>
                    </select>
                  </div>
                  <div class="field">
                    <label [for]="'comment-' + appointment.id">{{ 'review.comment' | translate }}</label>
                    <textarea [id]="'comment-' + appointment.id" [name]="'comment-' + appointment.id"
                      [(ngModel)]="form.comment" required maxlength="2000"></textarea>
                  </div>
                  <button class="button button-primary" type="submit" [disabled]="!form.comment.trim()">
                    {{ 'review.submit' | translate }}
                  </button>
                </form>
                <form class="appeal-form" *ngIf="form.incidentId && !form.appealSubmitted" (ngSubmit)="submitAppeal(appointment.id)">
                  <div class="field">
                    <label [for]="'appeal-' + appointment.id">{{ 'review.appeal' | translate }}</label>
                    <textarea [id]="'appeal-' + appointment.id" [name]="'appeal-' + appointment.id"
                      [(ngModel)]="form.appealReason" required maxlength="1000"></textarea>
                  </div>
                  <button class="button button-outline" type="submit" [disabled]="!form.appealReason.trim()">
                    {{ 'review.submitAppeal' | translate }}
                  </button>
                </form>
              </ng-container>
            </section>
          </div>
        </article>
      </div>
      <div class="empty-state" *ngIf="!loading && appointments.length === 0 && !error">
        <span aria-hidden="true">◷</span>
        <h2>{{ 'bookings.emptyTitle' | translate }}</h2>
        <p>{{ 'bookings.emptyDescription' | translate }}</p>
        <a class="button button-primary" routerLink="/">{{ 'bookings.browse' | translate }}</a>
      </div>
      <p class="muted" *ngIf="loading">{{ 'common.loading' | translate }}</p>
    </section>
  `,
  styleUrl: './appointments-page.component.scss'
})
export class AppointmentsPageComponent implements OnInit {
  private readonly api = inject(ApiService);
  appointments: Appointment[] = [];
  forms: Record<string, ReviewFormState> = {};
  loading = false;
  error = '';

  ngOnInit(): void {
    this.load();
  }

  formFor(id: string): ReviewFormState {
    if (!this.forms[id]) {
      this.forms[id] = {
        rating: 5,
        comment: '',
        error: '',
        message: '',
        incidentId: '',
        appealReason: '',
        appealSubmitted: false
      };
    }
    return this.forms[id];
  }

  cancel(appointment: Appointment): void {
    this.error = '';
    this.api.cancelAppointment(appointment.id).subscribe({
      next: updated => {
        this.appointments = this.appointments.map(item => item.id === updated.id ? updated : item);
      },
      error: error => this.error = errorTranslationKey(error, 'errors.bookingCancel')
    });
  }

  submitReview(appointment: Appointment): void {
    const form = this.formFor(appointment.id);
    form.error = '';
    this.api.createReview(appointment.id, form.rating, form.comment).subscribe({
      next: result => {
        form.message = result.message;
        form.incidentId = result.moderationIncidentId ?? '';
      },
      error: error => form.error = errorTranslationKey(error, 'errors.reviewSubmit')
    });
  }

  submitAppeal(appointmentId: string): void {
    const form = this.formFor(appointmentId);
    this.api.createModerationAppeal(form.incidentId, form.appealReason).subscribe({
      next: () => {
        form.message = 'Your appeal was submitted for human review.';
        form.appealSubmitted = true;
      },
      error: error => form.error = errorTranslationKey(error, 'errors.appealSubmit')
    });
  }

  private load(): void {
    this.loading = true;
    this.api.getAppointments().subscribe({
      next: items => {
        this.appointments = items;
        this.loading = false;
      },
      error: error => {
        this.error = errorTranslationKey(error, 'errors.requestsLoad');
        this.loading = false;
      }
    });
  }
}
