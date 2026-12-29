import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { describe, expect, it, vi } from 'vitest';
import { throwError } from 'rxjs';
import { HttpErrorResponse } from '@angular/common/http';

import { RegisterPage } from './register-page';
import { AuthService } from '../../services/auth.service';

describe('RegisterPage', () => {
  it('displays a friendly message when registration returns HTTP 409', async () => {
    const registerMock = vi.fn().mockReturnValue(
      throwError(() => new HttpErrorResponse({
        status: 409,
        statusText: 'Conflict'
      }))
    );

    await TestBed.configureTestingModule({
      imports: [RegisterPage],
      providers: [
        provideRouter([]),
        {
          provide: AuthService,
          useValue: { register: registerMock }
        }
      ]
    }).compileComponents();

    const fixture = TestBed.createComponent(RegisterPage);
    fixture.detectChanges();

    const component = fixture.componentInstance;

    component.form.setValue({
      email: 'existing@example.com',
      password: 'Password123!'
    });

    component.submit();
    fixture.detectChanges();

    expect(registerMock).toHaveBeenCalledWith({
      email: 'existing@example.com',
      password: 'Password123!'
    });

    expect(component.error()).toBe(
      'An account with this email already exists.'
    );

    expect(
      fixture.nativeElement.querySelector('[role="alert"]')?.textContent
    ).toContain('An account with this email already exists.');

    expect(component.loading()).toBe(false);
  });
});
