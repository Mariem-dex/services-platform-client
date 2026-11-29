import { errorTranslationKey } from '../core/error-translation';
import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { ApiService } from '../core/api.service';
import { Appointment } from '../core/models';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, TranslatePipe],
  template: `
    <section class="page-wrap">
      <header class="page-heading"><p class="eyebrow">{{ 'review.eyebrow' | translate }}</p><h1>{{ 'review.createTitle' | translate }}</h1></header>
      <p class="muted" *ngIf="loading">{{ 'common.loading' | translate }}</p>
      <p class="error-message" role="alert" *ngIf="error">{{ error | translate }}</p>
      <form class="profile-card" *ngIf="appointment?.status === 'COMPLETED'" (ngSubmit)="submit()">
        <p>{{ appointment?.serviceTitle }} · {{ appointment?.providerName }}</p>
        <div class="field">
          <label for="rating">{{ 'review.rating' | translate }}</label>
          <select id="rating" name="rating" [(ngModel)]="rating" required>
            <option [ngValue]="5">5</option><option [ngValue]="4">4</option><option [ngValue]="3">3</option>
            <option [ngValue]="2">2</option><option [ngValue]="1">1</option>
          </select>
        </div>
        <div class="field">
          <label for="comment">{{ 'review.comment' | translate }}</label>
          <textarea id="comment" name="comment" [(ngModel)]="comment" required maxlength="2000"
            #commentField="ngModel"></textarea>
          <small class="error-message" *ngIf="commentField.invalid && commentField.touched">{{ 'review.commentRequired' | translate }}</small>
        </div>
        <button class="button button-primary" type="submit" [disabled]="busy || !comment.trim()">
          {{ 'review.submit' | translate }}
        </button>
      </form>
      <p class="success-message" role="status" *ngIf="success">{{ success }}</p>
      <a routerLink="/bookings">{{ 'bookings.title' | translate }}</a>
    </section>
  `
})
export class ReviewCreatePageComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  appointment: Appointment | null = null;
  rating = 5;
  comment = '';
  loading = true;
  busy = false;
  error = '';
  success = '';

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('appointmentId');
    if (!id) {
      this.error = 'errors.bookingIdMissing';
      this.loading = false;
      return;
    }
    this.api.getAppointment(id).subscribe({
      next: appointment => {
        this.appointment = appointment;
        this.loading = false;
        if (appointment.status !== 'COMPLETED') this.error = 'errors.bookingNotCompleted';
      },
      error: error => {
        this.error = errorTranslationKey(error, 'errors.bookingLoad');
        this.loading = false;
      }
    });
  }

  submit(): void {
    if (!this.appointment || this.appointment.status !== 'COMPLETED' || !this.comment.trim()) return;
    this.busy = true;
    this.api.createReview(this.appointment.id, this.rating, this.comment.trim()).subscribe({
      next: result => {
        this.success = result.message;
        this.busy = false;
        if (result.published) void this.router.navigate(['/reviews']);
      },
      error: error => {
        this.error = errorTranslationKey(error, 'errors.reviewSubmit');
        this.busy = false;
      }
    });
  }
}
