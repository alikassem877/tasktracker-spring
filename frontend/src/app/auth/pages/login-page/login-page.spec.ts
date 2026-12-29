
import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, Router } from '@angular/router';
import { describe, expect, it, vi } from 'vitest';
import { of } from 'rxjs';

import { LoginPage } from './login-page';
import { AuthService } from '../../services/auth.service';

describe('LoginPage', () => {
  async function createComponent(returnUrl: string | null) {
    const loginMock = vi.fn().mockReturnValue(of({}));
    const navigateByUrlMock = vi.fn();

    await TestBed.configureTestingModule({
      imports: [LoginPage],
      providers: [
        {
          provide: ActivatedRoute,
          useValue: {
            snapshot: {
              queryParamMap: {
                get: (key: string) =>
                  key === 'returnUrl' ? returnUrl : null,
              },
            },
          },
        },
        {
          provide: Router,
          useValue: { navigateByUrl: navigateByUrlMock },
        },
        {
          provide: AuthService,
          useValue: { login: loginMock },
        },
      ],
    }).compileComponents();

    const fixture = TestBed.createComponent(LoginPage);
    const component = fixture.componentInstance;

    component.form.setValue({
      email: 'test@example.com',
      password: 'Password123!',
    });

    component.submit();

    return { fixture, component, navigateByUrlMock };
  }

  it('should create', async () => {
    const { component } = await createComponent(null);
    expect(component).toBeTruthy();
  });

  it('should navigate to a valid internal returnUrl', async () => {
    const { navigateByUrlMock } =
      await createComponent('/tasks?filter=active');

    expect(navigateByUrlMock).toHaveBeenCalledWith(
      '/tasks?filter=active',
    );
  });

  it.each([
    '//evil.com',
    'https://evil.com',
    '/login',
    '/login/reset',
    '/\\evil.com',
  ])('should reject unsafe returnUrl: %s', async (returnUrl) => {
    const { navigateByUrlMock } = await createComponent(returnUrl);

    expect(navigateByUrlMock).toHaveBeenCalledWith('/');
  });

  it('should show the session expired message', async () => {
  const loginMock = vi.fn().mockReturnValue(of({}));
  const navigateByUrlMock = vi.fn();

  await TestBed.configureTestingModule({
    imports: [LoginPage],
    providers: [
      {
        provide: ActivatedRoute,
        useValue: {
          snapshot: {
            queryParamMap: {
              get: (key: string) =>
                key === 'sessionExpired' ? 'true' : null,
            },
          },
        },
      },
      { provide: Router, useValue: { navigateByUrl: navigateByUrlMock } },
      { provide: AuthService, useValue: { login: loginMock } },
    ],
  }).compileComponents();

  const fixture = TestBed.createComponent(LoginPage);
  fixture.detectChanges();

  expect(fixture.nativeElement.textContent).toContain(
    'Your session has expired. Please log in again.',
  );
});
});
