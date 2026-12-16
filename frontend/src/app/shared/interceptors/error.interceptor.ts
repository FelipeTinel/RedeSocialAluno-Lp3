import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError } from 'rxjs';
import { GlobalErrorService } from '../services/global-error.service';
import { extractApiErrorMessage } from '../utils/http-error.util';

// exibe erros HTTP globalmente
export const errorInterceptor: HttpInterceptorFn = (req, next) => {
  const globalErrorService = inject(GlobalErrorService);

  return next(req).pipe(
    catchError((error: unknown) => {
      if (error instanceof HttpErrorResponse) {
        // ignora 401 na checagem de sessão
        const isSilentSessionCheck = req.url.includes('/auth/me') && error.status === 401;

        if (!isSilentSessionCheck) {
          const message = extractApiErrorMessage(
            error,
            'Ocorreu um erro inesperado ao comunicar com o servidor.'
          );
          // dispara alerta de erro global
          globalErrorService.show(message);
        }
      }

      return throwError(() => error);
    })
  );
};
