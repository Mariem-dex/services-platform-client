import { errorTranslationKey } from '../core/error-translation';
import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { ApiService } from '../core/api.service';

type ReportTarget = 'PROVIDER' | 'REVIEW' | 'USER' | 'APPOINTMENT';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, TranslatePipe],
  template: `
    <section class="page-wrap">
      <header class="page-heading"><p class="eyebrow">{{ 'report.eyebrow' | translate }}</p><h1>{{ 'report.title' | translate }}</h1></header>
      <form class="profile-card" *ngIf="targetType && targetId" (ngSubmit)="submit()">
        <p>{{ 'report.target' | translate }}: {{ targetType }} · {{ targetId }}</p>
        <div class="field">
          <label for="details">{{ 'report.details' | translate }}</label>
          <textarea id="details" name="details" [(ngModel)]="details" required maxlength="1000"
            #detailsField="ngModel"></textarea>
          <small class="error-message" *ngIf="detailsField.invalid && detailsField.touched">{{ 'report.required' | translate }}</small>
        </div>
        <p class="error-message" role="alert" *ngIf="error">{{ error | translate }}</p>
        <p class="success-message" role="status" *ngIf="message">{{ message }}</p>
        <button class="button button-primary" type="submit" [disabled]="busy || !details.trim()">
          {{ 'report.submit' | translate }}
        </button>
      </form>
      <p class="error-message" *ngIf="!targetType || !targetId">{{ 'report.invalidTarget' | translate }}</p>
      <a routerLink="/profile">{{ 'nav.profile' | translate }}</a>
    </section>
  `
})
export class ReportPageComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly route = inject(ActivatedRoute);
  targetType: ReportTarget | null = null;
  targetId = '';
  details = '';
  busy = false;
  error = '';
  message = '';

  ngOnInit(): void {
    const targetType = this.route.snapshot.paramMap.get('targetType');
    const allowed: ReportTarget[] = ['PROVIDER', 'REVIEW', 'USER', 'APPOINTMENT'];
    this.targetType = allowed.find(item => item === targetType) ?? null;
    this.targetId = this.route.snapshot.paramMap.get('targetId') ?? '';
  }

  submit(): void {
    if (!this.targetType || !this.targetId || !this.details.trim()) return;
    this.busy = true;
    this.error = '';
    this.api.reportModerationTarget(this.targetType, this.targetId, this.details.trim()).subscribe({
      next: result => {
        this.message = result.message;
        this.busy = false;
      },
      error: error => {
        this.error = errorTranslationKey(error, 'errors.reportSubmit');
        this.busy = false;
      }
    });
  }
}
