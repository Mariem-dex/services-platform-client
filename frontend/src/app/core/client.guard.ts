import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, map, of } from 'rxjs';
import { AuthService } from './auth.service';

export const clientGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (!auth.isAuthenticated()) return router.createUrlTree(['/login']);
  const currentUser = auth.currentUser();
  if (currentUser) {
    return currentUser.role === 'CLIENT' ? true : router.createUrlTree(['/']);
  }
  return auth.loadCurrentUser().pipe(
    map(user => user.role === 'CLIENT' ? true : router.createUrlTree(['/'])),
    catchError(() => of(router.createUrlTree(['/login'])))
  );
};
