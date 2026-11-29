import { errorTranslationKey } from '../core/error-translation';
import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { ApiService } from '../core/api.service';
import { ClientProfile } from '../core/models';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink, TranslatePipe],
  template: `
    <section class="page-wrap">
      <header class="page-heading"><p class="eyebrow">{{ 'profile.eyebrow' | translate }}</p><h1>{{ 'profile.editTitle' | translate }}</h1></header>
      <p class="muted" *ngIf="loading">{{ 'common.loading' | translate }}</p>
      <p class="error-message" role="alert" *ngIf="error">{{ error | translate }}</p>
      <p class="success-message" role="status" *ngIf="success">{{ success }}</p>
      <form class="profile-card edit-profile-form" *ngIf="profile" (ngSubmit)="save()">
        <div class="field"><label for="name">{{ 'auth.fullName' | translate }}</label><input id="name" name="name" [(ngModel)]="profile.name" required maxlength="120" #nameField="ngModel"><small class="error-message" *ngIf="nameField.invalid && nameField.touched">{{ 'profile.nameRequired' | translate }}</small></div>
        <div class="field"><label for="email">{{ 'auth.email' | translate }}</label><input id="email" name="email" [(ngModel)]="profile.email" type="email" maxlength="254"></div>
        <div class="field"><label for="phone">{{ 'auth.phone' | translate }}</label><input id="phone" name="phone" [(ngModel)]="profile.phone" type="tel" maxlength="30"></div>
        <div class="field"><label for="address">{{ 'auth.address' | translate }}</label><input id="address" name="address" [(ngModel)]="profile.address" maxlength="255"></div>
        <div class="field"><label for="language">{{ 'profile.language' | translate }}</label><select id="language" name="language" [(ngModel)]="profile.preferredLanguage"><option value="fr">Français</option><option value="ar">العربية</option></select></div>
        <div class="field"><label for="theme">{{ 'profile.theme' | translate }}</label><select id="theme" name="theme" [(ngModel)]="profile.theme"><option value="system">{{ 'profile.themeSystem' | translate }}</option><option value="light">{{ 'profile.themeLight' | translate }}</option><option value="dark">{{ 'profile.themeDark' | translate }}</option></select></div>
        <label class="check-row"><input type="checkbox" name="appointmentReminders" [(ngModel)]="profile.appointmentReminders"><span>{{ 'profile.reminders' | translate }}</span></label>
        <div class="form-actions"><a class="button button-outline" routerLink="/profile">{{ 'profile.title' | translate }}</a><button class="button button-primary" type="submit" [disabled]="saving || !profile.name.trim()">{{ 'profile.save' | translate }}</button></div>
      </form>
    </section>
  `,
  styles: [`
    .edit-profile-form { display:grid; gap:1rem; grid-template-columns:repeat(auto-fit,minmax(15rem,1fr)); }
    .edit-profile-form .form-actions, .edit-profile-form .check-row { grid-column:1/-1; }
  `]
})
export class ProfileEditPageComponent implements OnInit {
  private readonly api = inject(ApiService);
  private readonly translate = inject(TranslateService);
  profile: ClientProfile | null = null;
  loading = true;
  saving = false;
  error = '';
  success = '';

  ngOnInit(): void {
    this.api.getProfile().subscribe({
      next: profile => {
        this.profile = profile;
        this.loading = false;
      },
      error: error => {
        this.error = errorTranslationKey(error, 'errors.profileLoad');
        this.loading = false;
      }
    });
  }

  save(): void {
    if (!this.profile || !this.profile.name.trim()) return;
    const { name, email, phone, address, preferredLanguage, theme, appointmentReminders } = this.profile;
    this.saving = true;
    this.error = '';
    this.api.updateProfile({ name: name.trim(), email, phone, address, preferredLanguage, theme, appointmentReminders })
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
}
