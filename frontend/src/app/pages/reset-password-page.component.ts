import { errorTranslationKey } from '../core/error-translation';
import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { ApiService } from '../core/api.service';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, TranslatePipe],
  template: `
    <section class="reset-page">
      <div class="reset-card">
        <span class="reset-icon" aria-hidden="true">↻</span>
        <p class="eyebrow">{{ 'auth.security' | translate }}</p>
        <h1>{{ (token ? 'reset.newTitle' : 'reset.title') | translate }}</h1>
        <p class="muted">{{ (token ? 'reset.newDescription' : 'reset.description') | translate }}</p>
        <p class="error-message" role="alert" *ngIf="error">{{ error | translate }}</p>
        <p class="success-message" role="status" *ngIf="success">{{ success }}</p>
        <form (ngSubmit)="submit()" *ngIf="!success">
          <div class="field" *ngIf="!token">
            <label for="email">{{ 'auth.email' | translate }}</label>
            <input id="email" name="email" type="email" [(ngModel)]="email" required autocomplete="email">
          </div>
          <ng-container *ngIf="token">
            <div class="field">
              <label for="password">{{ 'auth.newPassword' | translate }}</label>
              <input id="password" name="password" type="password" [(ngModel)]="password" minlength="8" required autocomplete="new-password">
            </div>
            <div class="field">
              <label for="confirm">{{ 'auth.confirmPassword' | translate }}</label>
              <input id="confirm" name="confirm" type="password" [(ngModel)]="confirmPassword" minlength="8" required autocomplete="new-password">
            </div>
          </ng-container>
          <button type="submit" class="button button-primary" [disabled]="busy">
            {{ (token ? 'reset.update' : 'reset.send') | translate }}
          </button>
        </form>
        <a routerLink="/login" class="back-link">{{ 'reset.backToLogin' | translate }}</a>
      </div>
    </section>
  `,
  styleUrl: './reset-password-page.component.scss'
})
export class ResetPasswordPageComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly route = inject(ActivatedRoute);
  token = '';
  email = '';
  password = '';
  confirmPassword = '';
  error = '';
  success = '';
  busy = false;

  ngOnInit(): void {
    this.token = this.route.snapshot.queryParamMap.get('token') ?? '';
  }

  submit(): void {
    this.error = '';
    this.success = '';
    if (this.token && this.password !== this.confirmPassword) {
      this.error = 'errors.passwordMismatch';
      return;
    }
    this.busy = true;
    const request = this.token
      ? this.api.confirmPasswordReset(this.token, this.password)
      : this.api.requestPasswordReset(this.email.trim());
    request.subscribe({
      next: () => {
        this.success = this.token
          ? 'Your password was updated. You can now sign in.'
          : 'If the account exists, password recovery instructions were sent to its email address.';
        this.busy = false;
      },
      error: error => {
        this.error = errorTranslationKey(error, 'errors.passwordRecovery');
        this.busy = false;
      }
    });
  }
}
