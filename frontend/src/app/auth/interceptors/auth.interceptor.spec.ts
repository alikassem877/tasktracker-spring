import { TestBed } from '@angular/core/testing';
import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { Router } from '@angular/router';
import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest';

import { authInterceptor } from './auth.interceptor';
import { AuthService } from '../services/auth.service';

describe('authInterceptor', () => {
  let http: HttpClient;
  let httpTesting: HttpTestingController;

  const authServiceMock = {
    token: () => 'test-jwt-token',
    logout: vi.fn(),
  };

  const routerMock = {
    url: '/tasks?filter=open',
    navigate: vi.fn(),
  };

  beforeEach(() => {
    vi.clearAllMocks();

    TestBed.configureTestingModule({
      providers: [
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
        {
          provide: AuthService,
          useValue: authServiceMock,
        },
        {
          provide: Router,
          useValue: routerMock,
        },
      ],
    });

    http = TestBed.inject(HttpClient);
    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTesting.verify();
  });

  it('adds the bearer token to protected API requests', () => {
    http.get('http://localhost:8082/api/tasks').subscribe();

    const request = httpTesting.expectOne('http://localhost:8082/api/tasks');

    expect(request.request.headers.get('Authorization')).toBe('Bearer test-jwt-token');

    request.flush([]);
  });

  it('does not add the bearer token to authentication requests', () => {
    http.post('http://localhost:8082/api/auth/login', {}).subscribe();

    const request = httpTesting.expectOne('http://localhost:8082/api/auth/login');

    expect(request.request.headers.has('Authorization')).toBe(false);

    request.flush({});
  });

  it('does not add the bearer token to external requests', () => {
    http.get('https://example.com/api/tasks').subscribe();

    const request = httpTesting.expectOne('https://example.com/api/tasks');

    expect(request.request.headers.has('Authorization')).toBe(false);

    request.flush([]);
  });

  it('does not log out or redirect after a failed login', () => {
    http.post('http://localhost:8082/api/auth/login', {}).subscribe({
      error: () => {
        expect(true).toBe(true);
      },
    });

    const request = httpTesting.expectOne('http://localhost:8082/api/auth/login');

    request.flush({ title: 'Unauthorized' }, { status: 401, statusText: 'Unauthorized' });

    expect(authServiceMock.logout).not.toHaveBeenCalled();
    expect(routerMock.navigate).not.toHaveBeenCalled();
  });

  it('logs out and preserves the current route after a protected API 401', () => {
    http.get('http://localhost:8082/api/tasks').subscribe({
      error: () => {
        expect(true).toBe(true);
      },
    });

    const request = httpTesting.expectOne('http://localhost:8082/api/tasks');

    request.flush({ title: 'Unauthorized' }, { status: 401, statusText: 'Unauthorized' });

    expect(authServiceMock.logout).toHaveBeenCalledOnce();

    expect(routerMock.navigate).toHaveBeenCalledWith(['/login'], {
      queryParams: {
        returnUrl: '/tasks?filter=open',
        sessionExpired: true,
      },
    });
  });
});
