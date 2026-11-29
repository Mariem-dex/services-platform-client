import { CommonModule } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { AuthService } from './core/auth.service';

@Component({
  selector: 'app-root',
  imports: [CommonModule, RouterOutlet, RouterLink, RouterLinkActive, TranslatePipe],
  templateUrl: './app.html',
  styleUrl: './app.scss',
  standalone: true
})
export class App {
  readonly auth = inject(AuthService);
  private readonly translate = inject(TranslateService);
  readonly language = signal<'fr' | 'ar'>(
    localStorage.getItem('merghni.language') === 'ar' ? 'ar' : 'fr'
  );
  readonly isDark = signal(localStorage.getItem('merghni.theme') === 'dark');
  readonly sessionWarning = signal('');

  constructor() {
    this.applyLanguage(this.language());
    this.applyTheme(this.isDark());
    if (this.auth.isAuthenticated()) {
      this.auth.loadCurrentUser().subscribe({
        error: () => this.sessionWarning.set('Unable to verify your session. Some actions may require signing in again.')
      });
    }
  }

  toggleLanguage(): void {
    this.language.set(this.language() === 'fr' ? 'ar' : 'fr');
    localStorage.setItem('merghni.language', this.language());
    this.applyLanguage(this.language());
  }

  toggleTheme(): void {
    this.isDark.update(value => !value);
    localStorage.setItem('merghni.theme', this.isDark() ? 'dark' : 'light');
    this.applyTheme(this.isDark());
  }

  private applyLanguage(language: 'fr' | 'ar'): void {
    void this.translate.use(language).subscribe({
      next: () => {
        document.documentElement.lang = language;
        document.documentElement.dir = language === 'ar' ? 'rtl' : 'ltr';
      }
    });
  }

  private applyTheme(dark: boolean): void {
    document.documentElement.dataset['theme'] = dark ? 'dark' : 'light';
  }
}
