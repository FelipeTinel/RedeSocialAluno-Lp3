import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';

// envia cookies e trata 401
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const router = inject(Router);

  // inclui credenciais na requisição
  const sessionRequest = req.clone({
    withCredentials: true,
  });

  return next(sessionRequest).pipe(
    catchError((error: unknown) => {
      // limpa sessão ao receber 401
      if (error instanceof HttpErrorResponse && error.status === 401) {
        authService.clearSession();

        const isAuthEndpoint =
          req.url.includes('/auth/login') ||
          req.url.includes('/auth/register') ||
          req.url.includes('/auth/me');

        // redireciona para login fora de auth
        if (!isAuthEndpoint && router.url !== '/login') {
          void router.navigate(['/login']);
        }
      }

      return throwError(() => error);
    }),
  );
};