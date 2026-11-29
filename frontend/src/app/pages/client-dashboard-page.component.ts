import { errorTranslationKey } from '../core/error-translation';
import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { forkJoin } from 'rxjs';
import { ApiService } from '../core/api.service';
import { Appointment, NotificationItem } from '../core/models';

@Component({
  standalone: true,
  imports: [CommonModule, RouterLink, TranslatePipe],
  template: `
    <section class="page-wrap">
      <header class="page-heading">
        <p class="eyebrow">{{ 'dashboard.eyebrow' | translate }}</p>
        <h1>{{ 'dashboard.title' | translate }}</h1>
      </header>
      <p class="error-message" role="alert" *ngIf="error">{{ error | translate }}</p>
      <p class="muted" *ngIf="loading">{{ 'common.loading' | translate }}</p>
      <ng-container *ngIf="!loading && !error">
        <div class="dashboard-grid">
          <a class="dashboard-tile" routerLink="/bookings">
            <strong>{{ pendingCount }}</strong><span>{{ 'dashboard.openBookings' | translate }}</span>
          </a>
          <a class="dashboard-tile" routerLink="/notifications">
            <strong>{{ unreadCount }}</strong><span>{{ 'dashboard.unreadNotifications' | translate }}</span>
          </a>
        </div>
        <section class="profile-card">
          <h2>{{ 'dashboard.recentBookings' | translate }}</h2>
          <p class="muted" *ngIf="appointments.length === 0">{{ 'dashboard.noBookings' | translate }}</p>
          <article class="dashboard-row" *ngFor="let booking of appointments.slice(0, 3)">
            <span>{{ booking.serviceTitle }} · {{ booking.scheduledAt | date:'mediumDate' }}</span>
            <a [routerLink]="['/bookings', booking.id]">{{ 'dashboard.view' | translate }}</a>
          </article>
        </section>
      </ng-container>
    </section>
  `,
  styles: [`
    .dashboard-grid { display:grid; gap:1rem; grid-template-columns:repeat(auto-fit,minmax(12rem,1fr)); margin-block:1.5rem; }
    .dashboard-tile { background:var(--surface); border:1px solid var(--border); border-radius:1rem; color:var(--ink); display:grid; gap:.4rem; padding:1.4rem; text-decoration:none; }
    .dashboard-tile strong { color:var(--accent); font-size:2rem; }
    .dashboard-row { align-items:center; border-top:1px solid var(--border); display:flex; justify-content:space-between; padding:.9rem 0; }
  `]
})
export class ClientDashboardPageComponent implements OnInit {
  private readonly api = inject(ApiService);
  appointments: Appointment[] = [];
  notifications: NotificationItem[] = [];
  loading = true;
  error = '';

  get pendingCount(): number {
    return this.appointments.filter(item => item.status === 'PENDING' || item.status === 'ACCEPTED').length;
  }

  get unreadCount(): number {
    return this.notifications.filter(item => !item.read).length;
  }

  ngOnInit(): void {
    forkJoin({ appointments: this.api.getAppointments(), notifications: this.api.getNotifications() })
      .subscribe({
        next: result => {
          this.appointments = result.appointments;
          this.notifications = result.notifications;
          this.loading = false;
        },
        error: error => {
          this.error = errorTranslationKey(error, 'errors.dashboardLoad');
          this.loading = false;
        }
      });
  }
}
