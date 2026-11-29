import { ComponentFixture, TestBed } from '@angular/core/testing';
import { By } from '@angular/platform-browser';
import { NgForm, NgModel } from '@angular/forms';
import { ActivatedRoute, provideRouter } from '@angular/router';
import { provideTranslateService } from '@ngx-translate/core';
import { of } from 'rxjs';
import { ApiService } from '../core/api.service';
import { AuthService } from '../core/auth.service';
import { AuthPageComponent } from './auth-page.component';

describe('AuthPageComponent form validation', () => {
  let fixture: ComponentFixture<AuthPageComponent>;
  let register: jasmine.Spy;

  beforeEach(() => {
    register = jasmine.createSpy().and.returnValue(of({
      userId: 'client-id',
      status: 'PENDING_APPROVAL',
      message: 'Submitted'
    }));
    TestBed.configureTestingModule({
      imports: [AuthPageComponent],
      providers: [
        provideRouter([]),
        provideTranslateService(),
        {
          provide: ActivatedRoute,
          useValue: { snapshot: { routeConfig: { path: 'register' } } }
        },
        { provide: ApiService, useValue: { register } },
        { provide: AuthService, useValue: { login: jasmine.createSpy() } }
      ]
    });
    fixture = TestBed.createComponent(AuthPageComponent);
    fixture.detectChanges();
  });

  it('keeps registration disabled until required client fields are valid', async () => {
    expect(submitButton().disabled).toBeTrue();

    setInputValue('name', 'Client Test');
    setInputValue('identifier', 'not-an-email');
    setInputValue('password', 'short');
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
    expect(submitButton().disabled).toBeTrue();

    setInputValue('identifier', 'client@example.org');
    setInputValue('password', 'ClientPass123!');
    fixture.detectChanges();
    await fixture.whenStable();
    fixture.detectChanges();
    const form = fixture.debugElement.query(By.directive(NgForm)).injector.get(NgForm);
    expect(fixture.componentInstance.name).toBe('Client Test');
    expect(fixture.componentInstance.identifier).toBe('client@example.org');
    expect(fixture.componentInstance.password).toBe('ClientPass123!');
    expect(form.valid).withContext(JSON.stringify(
      Object.fromEntries(Object.entries(form.controls).map(([name, control]) => [name, control.errors]))
    )).toBeTrue();
    expect(submitButton().disabled).toBeFalse();
  });

  function submitButton(): HTMLButtonElement {
    return fixture.nativeElement.querySelector('button[type="submit"]') as HTMLButtonElement;
  }

  function setInputValue(name: string, value: string): void {
    const model = fixture.debugElement.queryAll(By.directive(NgModel))
      .map(debugElement => debugElement.injector.get(NgModel))
      .find(control => control.name === name);
    if (!model) throw new Error(`Missing form control: ${name}`);
    model.control.setValue(value);

    if (name === 'name') fixture.componentInstance.name = value;
    if (name === 'identifier') fixture.componentInstance.identifier = value;
    if (name === 'password') fixture.componentInstance.password = value;
  }
});
