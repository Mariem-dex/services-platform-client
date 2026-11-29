import { errorTranslationKey } from '../core/error-translation';
import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { TranslatePipe } from '@ngx-translate/core';
import { ApiService } from '../core/api.service';
import { AuthService } from '../core/auth.service';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, TranslatePipe],
  template: `
    <section class="auth-layout">
      <div class="auth-aside">
        <a class="brand" routerLink="/"><span class="brand-mark">S</span><span>Services</span></a>
        <div class="aside-copy">
          <span class="aside-icon" aria-hidden="true">⌂</span>
          <h1>{{ (isRegister ? 'auth.registerTitle' : 'auth.loginTitle') | translate }}</h1>
          <p>{{ (isRegister ? 'auth.registerText' : 'auth.loginText') | translate }}</p>
        </div>
        <span class="aside-decoration decor-one"></span><span class="aside-decoration decor-two"></span>
      </div>
      <div class="auth-content">
        <div class="auth-card">
          <p class="eyebrow">{{ isRegister ? ('auth.newHere' | translate) : ('auth.welcomeBack' | translate) }}</p>
          <h2>{{ (isRegister ? 'auth.createAccount' : 'auth.signIn') | translate }}</h2>
          <div class="tabs" role="tablist" *ngIf="isRegister">
            <button type="button" [class.selected]="accountType === 'CLIENT'" (click)="accountType = 'CLIENT'">
              {{ 'auth.client' | translate }}
            </button>
            <button type="button" [class.selected]="accountType === 'PROVIDER'" (click)="accountType = 'PROVIDER'">
              {{ 'auth.provider' | translate }}
            </button>
          </div>
          <p class="error-message" role="alert" *ngIf="error">{{ error | translate }}</p>
          <p class="success-message" role="status" *ngIf="success">{{ success }}</p>
          <form (ngSubmit)="submit()" #authForm="ngForm">
            <div class="field" *ngIf="isRegister">
              <label for="name">{{ 'auth.fullName' | translate }}</label>
              <input id="name" name="name" [(ngModel)]="name" required autocomplete="name">
            </div>
            <div class="field">
              <label for="identifier">{{ (isRegister ? 'auth.email' : 'auth.identifier') | translate }}</label>
              <input id="identifier" name="identifier" [(ngModel)]="identifier"
                [type]="isRegister ? 'email' : 'text'" [required]="!phone" autocomplete="username">
            </div>
            <div class="field" *ngIf="isRegister">
              <label for="phone">{{ 'auth.phone' | translate }}</label>
              <input id="phone" name="phone" [(ngModel)]="phone" type="tel" autocomplete="tel">
              <small class="muted">{{ 'auth.contactHint' | translate }}</small>
            </div>
            <div class="field" *ngIf="isRegister && accountType === 'CLIENT'">
              <label for="address">{{ 'auth.address' | translate }}</label>
              <input id="address" name="address" [(ngModel)]="address" autocomplete="street-address">
            </div>
            <ng-container *ngIf="isRegister && accountType === 'PROVIDER'">
              <div class="field">
                <label for="domain">{{ 'auth.domain' | translate }}</label>
                <input id="domain" name="domain" [(ngModel)]="domain" required>
              </div>
              <div class="field">
                <label for="zone">{{ 'auth.zone' | translate }}</label>
                <input id="zone" name="zone" [(ngModel)]="zone" required>
              </div>
            </ng-container>
            <div class="field">
              <label for="password">{{ 'auth.password' | translate }}</label>
              <input id="password" name="password" [(ngModel)]="password" type="password"
                [minlength]="isRegister ? 8 : 1" required autocomplete="current-password">
            </div>
            <a class="forgot-link" routerLink="/reset-password" *ngIf="!isRegister">{{ 'auth.forgotPassword' | translate }}</a>
            <button class="button button-primary submit-button" type="submit"
              [disabled]="authForm.invalid || busy || (isRegister && !identifier && !phone)">
              {{ (isRegister ? 'auth.createAccount' : 'auth.signIn') | translate }}
            </button>
          </form>
          <p class="switch-link">
            {{ (isRegister ? 'auth.hasAccount' : 'auth.noAccount') | translate }}
            <a [routerLink]="isRegister ? '/login' : '/register'">
              {{ (isRegister ? 'auth.signIn' : 'auth.register') | translate }}
            </a>
          </p>
          <p class="approval-note" *ngIf="isRegister">{{ 'auth.approvalNote' | translate }}</p>
        </div>
      </div>
    </section>
  `,
  styleUrl: './auth-page.component.scss'
})
export class AuthPageComponent {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly api = inject(ApiService);
  private readonly auth = inject(AuthService);

  readonly isRegister = this.route.snapshot.routeConfig?.path === 'register';
  accountType: 'CLIENT' | 'PROVIDER' = 'CLIENT';
  name = '';
  identifier = '';
  phone = '';
  password = '';
  address = '';
  domain = '';
  zone = '';
  busy = false;
  error = '';
  success = '';

  submit(): void {
    this.error = '';
    this.success = '';
    this.busy = true;
    if (this.isRegister) {
      this.api.register({
        name: this.name,
        email: this.identifier.trim() || null,
        phone: this.phone.trim() || null,
        password: this.password,
        accountType: this.accountType,
        address: this.address,
        domain: this.domain,
        zone: this.zone
      }).subscribe({
        next: response => {
          this.success = response.message;
          this.busy = false;
        },
        error: error => {
          this.error = errorTranslationKey(error, 'errors.registrationFailed');
          this.busy = false;
        }
      });
      return;
    }

    this.auth.login(this.identifier, this.password).subscribe({
      next: () => {
        this.auth.loadCurrentUser().subscribe({
          next: user => {
            this.busy = false;
            void this.router.navigateByUrl(user.role === 'CLIENT' ? '/dashboard' : '/');
          },
          error: error => {
            this.auth.logout(false);
            this.error = errorTranslationKey(error, 'errors.accountVerify');
            this.busy = false;
          }
        });
      },
      error: error => {
        this.error = errorTranslationKey(error, 'errors.signInFailed');
        this.busy = false;
      }
    });
  }
}
