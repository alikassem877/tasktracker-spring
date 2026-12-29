import { inject } from '@angular/core';
import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';

import { environment } from '../../../environments/environment';
import { AuthService } from '../services/auth.service';

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  const apiBaseUrl = new URL(environment.apiUrl, window.location.origin);
  const requestUrl = new URL(req.url, window.location.origin);

  const apiPath = `${apiBaseUrl.pathname.replace(/\/$/, '')}/api`;
  const isApiRequest =
    requestUrl.origin === apiBaseUrl.origin && requestUrl.pathname.startsWith(`${apiPath}/`);

  const isAuthRequest = isApiRequest && requestUrl.pathname.startsWith(`${apiPath}/auth/`);

  const token = authService.token();

  const authReq =
    token && isApiRequest && !isAuthRequest
      ? req.clone({
          setHeaders: {
            Authorization: `Bearer ${token}`,
          },
        })
      : req;

  return next(authReq).pipe(
    catchError((error: HttpErrorResponse) => {
      if (error.status === 401 && isApiRequest && !isAuthRequest) {
        authService.logout();

        if (!router.url.startsWith('/login')) {
          void router.navigate(['/login'], {
            queryParams: {
              returnUrl: router.url,
              sessionExpired: true,
            },
          });
        }
      }

      return throwError(() => error);
    }),
  );
};
