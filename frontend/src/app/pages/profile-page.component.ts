import { errorTranslationKey } from '../core/error-translation';
import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { ApiService } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { ClientProfile } from '../core/models';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, TranslatePipe],
  template: `
    <section class="page-wrap">
      <header class="page-heading">
        <p class="eyebrow">{{ 'profile.eyebrow' | translate }}</p>
        <h1>{{ 'profile.title' | translate }}</h1>
        <p class="muted">{{ 'profile.description' | translate }}</p>
      </header>
      <p class="error-message" role="alert" *ngIf="error">{{ error | translate }}</p>
      <p class="success-message" role="status" *ngIf="success">{{ success }}</p>
      <a class="button button-outline" routerLink="/profile/edit">{{ 'profile.editTitle' | translate }}</a>
      <form class="profile-card" *ngIf="profile" (ngSubmit)="save()">
        <div class="profile-avatar">{{ profile.name.charAt(0) }}</div>
        <div class="profile-fields">
          <div class="field">
            <label for="name">{{ 'auth.fullName' | translate }}</label>
            <input id="name" name="name" [(ngModel)]="profile.name" required>
          </div>
          <div class="field">
            <label for="email">{{ 'auth.email' | translate }}</label>
            <input id="email" name="email" [(ngModel)]="profile.email" type="email">
          </div>
          <div class="field">
            <label for="phone">{{ 'auth.phone' | translate }}</label>
            <input id="phone" name="phone" [(ngModel)]="profile.phone" type="tel">
          </div>
          <div class="field">
            <label for="address">{{ 'auth.address' | translate }}</label>
            <input id="address" name="address" [(ngModel)]="profile.address">
          </div>
          <div class="field">
            <label for="language">{{ 'profile.language' | translate }}</label>
            <select id="language" name="language" [(ngModel)]="profile.preferredLanguage">
              <option value="fr">Français</option>
              <option value="ar">العربية</option>
            </select>
          </div>
          <div class="field">
            <label for="theme">{{ 'profile.theme' | translate }}</label>
            <select id="theme" name="theme" [(ngModel)]="profile.theme">
              <option value="system">{{ 'profile.themeSystem' | translate }}</option>
              <option value="light">{{ 'profile.themeLight' | translate }}</option>
              <option value="dark">{{ 'profile.themeDark' | translate }}</option>
            </select>
          </div>
          <label class="check-row">
            <input type="checkbox" name="appointmentReminders" [(ngModel)]="profile.appointmentReminders">
            <span>{{ 'profile.reminders' | translate }}</span>
          </label>
          <div class="form-actions">
            <button type="button" class="button button-outline" (click)="logout()">{{ 'nav.logout' | translate }}</button>
            <button type="submit" class="button button-primary" [disabled]="saving">{{ 'profile.save' | translate }}</button>
          </div>
        </div>
      </form>
      <form class="profile-card password-card" *ngIf="profile" (ngSubmit)="changePassword()">
        <div class="profile-fields">
          <h2>{{ 'profile.changePassword' | translate }}</h2>
          <div class="field">
            <label for="currentPassword">{{ 'auth.password' | translate }}</label>
            <input id="currentPassword" name="currentPassword" type="password"
              [(ngModel)]="currentPassword" required autocomplete="current-password">
          </div>
          <div class="field">
            <label for="newPassword">{{ 'auth.newPassword' | translate }}</label>
            <input id="newPassword" name="newPassword" type="password"
              [(ngModel)]="newPassword" required minlength="8" maxlength="72" autocomplete="new-password">
          </div>
          <div class="field">
            <label for="confirmNewPassword">{{ 'auth.confirmPassword' | translate }}</label>
            <input id="confirmNewPassword" name="confirmNewPassword" type="password"
              [(ngModel)]="confirmNewPassword" required minlength="8" maxlength="72" autocomplete="new-password">
          </div>
          <button type="submit" class="button button-outline" [disabled]="changingPassword">
            {{ 'profile.changePassword' | translate }}
          </button>
        </div>
      </form>
      <p class="muted" *ngIf="!profile && !error">{{ 'common.loading' | translate }}</p>
    </section>
  `,
  styleUrl: './profile-page.component.scss'
})
export class ProfilePageComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly auth = inject(AuthService);
  private readonly translate = inject(TranslateService);
  profile: ClientProfile | null = null;
  error = '';
  success = '';
  saving = false;
  changingPassword = false;
  currentPassword = '';
  newPassword = '';
  confirmNewPassword = '';

  ngOnInit(): void {
    this.api.getProfile().subscribe({
      next: profile => this.profile = profile,
      error: error => this.error = errorTranslationKey(error, 'errors.profileLoad')
    });
  }

  save(): void {
    if (!this.profile) return;
    this.saving = true;
    this.error = '';
    this.success = '';
    const { name, email, phone, address, preferredLanguage, theme, appointmentReminders } = this.profile;
    this.api.updateProfile({ name, email, phone, address, preferredLanguage, theme, appointmentReminders })
      .subscribe({
        next: profile => {
          this.profile = profile;
          localStorage.setItem('services.language', profile.preferredLanguage);
          void this.translate.use(profile.preferredLanguage).subscribe({
            next: () => {
              document.documentElement.lang = profile.preferredLanguage;
              document.documentElement.dir = profile.preferredLanguage === 'ar' ? 'rtl' : 'ltr';
            }
          });
          localStorage.setItem('services.theme', profile.theme);
          const dark = profile.theme === 'dark'
              || (profile.theme === 'system' && window.matchMedia('(prefers-color-scheme: dark)').matches);
          document.documentElement.dataset['theme'] = dark ? 'dark' : 'light';
          this.success = 'Your profile was saved.';
          this.saving = false;
        },
        error: error => {
          this.error = errorTranslationKey(error, 'errors.profileSave');
          this.saving = false;
        }
      });
  }

  changePassword(): void {
    this.error = '';
    this.success = '';
    if (this.newPassword !== this.confirmNewPassword) {
      this.error = 'errors.passwordMismatch';
      return;
    }
    this.changingPassword = true;
    this.api.changePassword(this.currentPassword, this.newPassword).subscribe({
      next: () => {
        this.success = 'Your password was changed. Please sign in again.';
        this.currentPassword = '';
        this.newPassword = '';
        this.confirmNewPassword = '';
        this.changingPassword = false;
        window.setTimeout(() => this.auth.logout(true, false), 2500);
      },
      error: error => {
        this.error = errorTranslationKey(error, 'errors.passwordChange');
        this.changingPassword = false;
      }
    });
  }

  logout(): void {
    this.auth.logout();
  }
}
