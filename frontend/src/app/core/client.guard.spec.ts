import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, Router, RouterStateSnapshot, UrlTree, provideRouter } from '@angular/router';
import { Observable, of, throwError } from 'rxjs';
import { AuthService } from './auth.service';
import { clientGuard } from './client.guard';
import { CurrentUser } from './models';

describe('clientGuard', () => {
  let auth: {
    isAuthenticated: jasmine.Spy;
    currentUser: jasmine.Spy;
    loadCurrentUser: jasmine.Spy;
  };
  let router: Router;

  beforeEach(() => {
    auth = {
      isAuthenticated: jasmine.createSpy().and.returnValue(false),
      currentUser: jasmine.createSpy().and.returnValue(null),
      loadCurrentUser: jasmine.createSpy()
    };
    TestBed.configureTestingModule({
      providers: [provideRouter([]), { provide: AuthService, useValue: auth }]
    });
    router = TestBed.inject(Router);
  });

  it('redirects visitors to login', () => {
    const result = TestBed.runInInjectionContext(() => clientGuard({} as ActivatedRouteSnapshot, {} as RouterStateSnapshot));
    expect(router.serializeUrl(result as UrlTree)).toBe('/login');
  });

  it('rejects authenticated non-client roles', () => {
    auth.isAuthenticated.and.returnValue(true);
    auth.currentUser.and.returnValue(currentUser('PROVIDER'));

    const result = TestBed.runInInjectionContext(() => clientGuard({} as ActivatedRouteSnapshot, {} as RouterStateSnapshot));

    expect(router.serializeUrl(result as UrlTree)).toBe('/');
  });

  it('allows a client whose role is known', () => {
    auth.isAuthenticated.and.returnValue(true);
    auth.currentUser.and.returnValue(currentUser('CLIENT'));

    expect(TestBed.runInInjectionContext(() => clientGuard({} as ActivatedRouteSnapshot, {} as RouterStateSnapshot))).toBeTrue();
  });

  it('loads the role before allowing an uncached authenticated session', done => {
    auth.isAuthenticated.and.returnValue(true);
    auth.loadCurrentUser.and.returnValue(of(currentUser('CLIENT')));

    const result = TestBed.runInInjectionContext(() => clientGuard({} as ActivatedRouteSnapshot, {} as RouterStateSnapshot));

    (result as Observable<boolean | UrlTree>).subscribe(value => {
      expect(value).toBeTrue();
      done();
    });
  });

  it('redirects to login when the current session cannot be verified', done => {
    auth.isAuthenticated.and.returnValue(true);
    auth.loadCurrentUser.and.returnValue(throwError(() => new Error('expired')));

    const result = TestBed.runInInjectionContext(() => clientGuard({} as ActivatedRouteSnapshot, {} as RouterStateSnapshot));

    (result as Observable<boolean | UrlTree>).subscribe(value => {
      expect(router.serializeUrl(value as UrlTree)).toBe('/login');
      done();
    });
  });

  function currentUser(role: CurrentUser['role']): CurrentUser {
    return { id: 'user-id', name: 'Test', email: null, phone: null, role, status: 'APPROVED' };
  }
});
