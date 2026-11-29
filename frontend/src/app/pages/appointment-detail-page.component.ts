import { errorTranslationKey } from '../core/error-translation';
import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { ApiService } from '../core/api.service';
import { Appointment } from '../core/models';

@Component({
  standalone: true,
  imports: [CommonModule, RouterLink, TranslatePipe],
  template: `
    <section class="page-wrap">
      <p class="muted" *ngIf="loading">{{ 'common.loading' | translate }}</p>
      <p class="error-message" role="alert" *ngIf="error">{{ error | translate }}</p>
      <article class="profile-card" *ngIf="appointment">
        <p class="eyebrow">{{ 'bookings.title' | translate }}</p>
        <h1>{{ appointment.serviceTitle }}</h1>
        <p>{{ 'bookings.provider' | translate }}: {{ appointment.providerName }}</p>
        <p>{{ appointment.scheduledAt | date:'full' }}</p>
        <p class="status-badge">{{ ('status.' + appointment.status) | translate }}</p>
        <div class="form-actions">
          <button class="button button-outline" *ngIf="appointment.canCancel" (click)="cancel()" [disabled]="busy">
            {{ 'bookings.cancel' | translate }}
          </button>
          <a class="button button-primary" *ngIf="appointment.status === 'COMPLETED' && !appointment.reviewSubmitted"
            [routerLink]="['/reviews/new', appointment.id]">{{ 'review.submit' | translate }}</a>
          <a class="button button-outline" routerLink="/bookings">{{ 'bookings.title' | translate }}</a>
        </div>
      </article>
    </section>
  `
})
export class AppointmentDetailPageComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly route = inject(ActivatedRoute);
  appointment: Appointment | null = null;
  loading = true;
  busy = false;
  error = '';

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('appointmentId');
    if (!id) {
      this.error = 'errors.bookingIdMissing';
      this.loading = false;
      return;
    }
    this.load(id);
  }

  cancel(): void {
    if (!this.appointment) return;
    this.busy = true;
    this.api.cancelAppointment(this.appointment.id).subscribe({
      next: appointment => {
        this.appointment = appointment;
        this.busy = false;
      },
      error: error => {
        this.error = errorTranslationKey(error, 'errors.bookingCancel');
        this.busy = false;
      }
    });
  }

  private load(id: string): void {
    this.api.getAppointment(id).subscribe({
      next: appointment => {
        this.appointment = appointment;
        this.loading = false;
      },
      error: error => {
        this.error = errorTranslationKey(error, 'errors.bookingLoad');
        this.loading = false;
      }
    });
  }
}
