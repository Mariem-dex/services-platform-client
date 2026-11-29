import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { ApiService } from './api.service';
import { AuthResponse, CurrentUser } from './models';

const TOKEN_KEY = 'services.access-token';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly api = inject(ApiService);
  private readonly router = inject(Router);
  private readonly tokenSignal = signal<string | null>(sessionStorage.getItem(TOKEN_KEY));
  private readonly userSignal = signal<CurrentUser | null>(null);

  readonly isAuthenticated = computed(() => this.tokenSignal() !== null);
  readonly currentUser = this.userSignal.asReadonly();
  readonly logoutError = signal('');

  accessToken(): string | null {
    return this.tokenSignal();
  }

  login(identifier: string, password: string): Observable<AuthResponse> {
    return this.api.login(identifier, password).pipe(
      tap(response => {
        sessionStorage.setItem(TOKEN_KEY, response.accessToken);
        this.tokenSignal.set(response.accessToken);
      })
    );
  }

  loadCurrentUser(): Observable<CurrentUser> {
    return this.api.getCurrentUser().pipe(tap(user => this.userSignal.set(user)));
  }

  logout(navigate = true, revokeServerToken = true): void {
    const token = this.tokenSignal();
    if (revokeServerToken && token) {
      this.logoutError.set('');
      this.api.logout().subscribe({
        next: () => this.clearLocalSession(navigate),
        error: () => {
          this.logoutError.set('errors.logoutFailed');
          this.clearLocalSession(navigate);
        }
      });
      return;
    }
    this.clearLocalSession(navigate);
  }

  private clearLocalSession(navigate: boolean): void {
    sessionStorage.removeItem(TOKEN_KEY);
    this.tokenSignal.set(null);
    this.userSignal.set(null);
    if (navigate) void this.router.navigateByUrl('/');
  }
}
