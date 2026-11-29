import { errorTranslationKey } from '../core/error-translation';
import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { ApiService } from '../core/api.service';
import { ServiceCard } from '../core/models';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, TranslatePipe],
  template: `
    <section class="page-wrap">
      <header class="page-heading">
        <p class="eyebrow">{{ 'bookingCreate.eyebrow' | translate }}</p>
        <h1>{{ 'bookingCreate.title' | translate }}</h1>
      </header>
      <p class="muted" *ngIf="loading">{{ 'common.loading' | translate }}</p>
      <p class="error-message" role="alert" *ngIf="error">{{ error | translate }}</p>
      <form class="profile-card" *ngIf="service" (ngSubmit)="submit()">
        <h2>{{ service.title }}</h2>
        <p>{{ service.providerName }} · {{ service.zone }} · {{ service.price }} DT</p>
        <div class="field">
          <label for="scheduledAt">{{ 'detail.chooseDate' | translate }}</label>
          <input id="scheduledAt" name="scheduledAt" type="datetime-local" [(ngModel)]="scheduledAt"
            [min]="minDate" required #dateField="ngModel">
          <small class="error-message" *ngIf="dateField.invalid && dateField.touched">
            {{ 'bookingCreate.dateRequired' | translate }}
          </small>
        </div>
        <p class="muted">{{ 'detail.paymentNote' | translate }}</p>
        <button class="button button-primary" type="submit" [disabled]="busy || !scheduledAt">
          {{ 'detail.requestBooking' | translate }}
        </button>
        <a class="button button-outline" routerLink="/bookings">{{ 'nav.bookings' | translate }}</a>
      </form>
      <p class="success-message" role="status" *ngIf="success">{{ success }}</p>
    </section>
  `
})
export class BookingCreatePageComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  service: ServiceCard | null = null;
  scheduledAt = '';
  minDate = '';
  loading = true;
  busy = false;
  error = '';
  success = '';

  ngOnInit(): void {
    this.minDate = this.toLocalInput(new Date(Date.now() + 60 * 60 * 1000));
    this.scheduledAt = this.toLocalInput(new Date(Date.now() + 24 * 60 * 60 * 1000));
    const id = this.route.snapshot.paramMap.get('serviceId');
    if (!id) {
      this.error = 'errors.serviceIdMissing';
      this.loading = false;
      return;
    }
    this.api.getService(id).subscribe({
      next: service => {
        this.service = service;
        this.loading = false;
      },
      error: error => {
        this.error = errorTranslationKey(error, 'errors.serviceLoad');
        this.loading = false;
      }
    });
  }

  submit(): void {
    if (!this.service || !this.scheduledAt || new Date(this.scheduledAt).getTime() <= Date.now()) {
      this.error = 'errors.bookingDateInvalid';
      return;
    }
    this.busy = true;
    this.error = '';
    this.api.createAppointment(this.service.id, new Date(this.scheduledAt).toISOString()).subscribe({
      next: appointment => {
        this.busy = false;
        void this.router.navigate(['/bookings', appointment.id]);
      },
      error: error => {
        this.error = errorTranslationKey(error, 'errors.bookingCreate');
        this.busy = false;
      }
    });
  }

  private toLocalInput(date: Date): string {
    return new Date(date.getTime() - date.getTimezoneOffset() * 60000).toISOString().slice(0, 16);
  }
}
